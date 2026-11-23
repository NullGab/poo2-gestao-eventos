package br.ueg.eventos.infrastructure.adapter.in.web;

import br.ueg.eventos.application.dto.CadastrarAtividadeDTO;
import br.ueg.eventos.application.dto.EventoDTO;
import br.ueg.eventos.application.dto.EventoResumoDTO;
import br.ueg.eventos.application.dto.LocalDTO;
import br.ueg.eventos.application.dto.PublicarEventoDTO;
import br.ueg.eventos.application.dto.VincularPessoaAtividadeDTO;
import br.ueg.eventos.application.port.in.CadastrarAtividadePort;
import br.ueg.eventos.application.port.in.CriarEventoPort;
import br.ueg.eventos.application.port.in.ListarEventosPort;
import br.ueg.eventos.application.port.in.PublicarEventoPort;
import br.ueg.eventos.application.port.in.VincularPessoaAtividadePort;
import br.ueg.eventos.application.port.out.EventoRepositoryPort;
import br.ueg.eventos.domain.exception.DomainRuleException;
import br.ueg.eventos.domain.model.Atividade;
import br.ueg.eventos.domain.model.Evento;
import br.ueg.eventos.domain.model.Local;
import io.javalin.http.Context;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class EventoController {

    private final CriarEventoPort criarEventoPort;
    private final PublicarEventoPort publicarEventoPort;
    private final CadastrarAtividadePort cadastrarAtividadePort;
    private final ListarEventosPort listarEventosPort;
    private final VincularPessoaAtividadePort vincularPessoaAtividadePort;
    private final EventoRepositoryPort eventoRepository;

    public EventoController(CriarEventoPort criarEventoPort,
                            PublicarEventoPort publicarEventoPort,
                            CadastrarAtividadePort cadastrarAtividadePort,
                            ListarEventosPort listarEventosPort,
                            VincularPessoaAtividadePort vincularPessoaAtividadePort,
                            EventoRepositoryPort eventoRepository) {
        this.criarEventoPort = criarEventoPort;
        this.publicarEventoPort = publicarEventoPort;
        this.cadastrarAtividadePort = cadastrarAtividadePort;
        this.listarEventosPort = listarEventosPort;
        this.vincularPessoaAtividadePort = vincularPessoaAtividadePort;
        this.eventoRepository = eventoRepository;
    }

    public EventoController(CriarEventoPort criarEventoPort,
                            PublicarEventoPort publicarEventoPort,
                            CadastrarAtividadePort cadastrarAtividadePort,
                            ListarEventosPort listarEventosPort,
                            VincularPessoaAtividadePort vincularPessoaAtividadePort) {
        this(criarEventoPort, publicarEventoPort, cadastrarAtividadePort, listarEventosPort, vincularPessoaAtividadePort, null);
    }

    public void listar(Context ctx) {
        try {
            List<EventoResumoDTO> eventos = listarEventosPort.executar();
            ctx.status(200).json(eventos);
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao listar eventos: " + e.getMessage());
        }
    }

    public void criar(Context ctx) {
        try {
            EventoDTO dto = ctx.bodyAsClass(EventoDTO.class);
            Evento eventoCriado = criarEventoPort.executar(dto);

            ctx.status(201).json(Map.of(
                "mensagem", "Evento criado com sucesso!",
                "id", eventoCriado.getId()
            ));
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao criar evento: " + e.getMessage());
        }
    }

    public void publicar(Context ctx) {
        try {
            String idEvento = ctx.pathParam("id");
            PublicarEventoDTO dto = ctx.bodyAsClass(PublicarEventoDTO.class);

            Evento eventoPublicado = publicarEventoPort.executar(idEvento, dto.getIdOrganizador());

            ctx.status(200).json(Map.of(
                "mensagem", "Evento publicado com sucesso!",
                "id", eventoPublicado.getId(),
                "status", eventoPublicado.getSituacao() != null ? eventoPublicado.getSituacao().name() : "PUBLICADO"
            ));
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao publicar evento: " + e.getMessage());
        }
    }

    public void cadastrarLocalNoEvento(Context ctx) {
        try {
            if (eventoRepository == null) {
                throw new DomainRuleException("Repositório de eventos não configurado no controller.");
            }
            String idEvento = ctx.pathParam("id");
            LocalDTO dto = ctx.bodyAsClass(LocalDTO.class);

            Evento evento = eventoRepository.buscarPorId(idEvento)
                    .orElseThrow(() -> new DomainRuleException("Evento não encontrado."));

            String localId = (dto.getId() != null && !dto.getId().isBlank())
                    ? dto.getId()
                    : UUID.randomUUID().toString();

            Local novoLocal = new Local(localId, dto.getNome(), dto.getCapacidade());
            evento.cadastrarLocal(novoLocal);
            eventoRepository.salvar(evento);

            ctx.status(201).json(new LocalDTO(novoLocal.getId(), novoLocal.getNome(), novoLocal.getCapacidade()));
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao cadastrar local no evento: " + e.getMessage());
        }
    }
    public void excluirLocalDoEvento(Context ctx) {
      try {
        String idEvento = ctx.pathParam("id");
        String idLocal = ctx.pathParam("localId");

        if (eventoRepository instanceof br.ueg.eventos.infrastructure.adapter.out.postgres.EventoRepositoryPostgres repoPg) {
          repoPg.excluirLocalDoEvento(idEvento, idLocal);
        } else {
          throw new DomainRuleException("Operação de exclusão de local não suportada pelo repositório atual.");
        }

        ctx.status(200).json(Map.of("mensagem", "Local desvinculado com sucesso!"));
      } catch (IllegalArgumentException | DomainRuleException e) {
        ctx.status(400).result(e.getMessage());
      } catch (Exception e) {
        ctx.status(500).result("Erro ao excluir local do evento: " + e.getMessage());
      }
    }

    public void listarAtividadesDoEvento(Context ctx) {
      try {
        if (eventoRepository == null) {
          ctx.status(200).json(List.of());
          return;
        }
        String idEvento = ctx.pathParam("id");
        Evento evento = eventoRepository.buscarPorId(idEvento)
          .orElseThrow(() -> new DomainRuleException("Evento não encontrado."));

        List<br.ueg.eventos.application.dto.AtividadeResumoDTO> lista = evento.getAtividades().stream()
          .map(a -> new br.ueg.eventos.application.dto.AtividadeResumoDTO(
                a.getId(),
                a.getTitulo(),
                a.getDescricao(),
                a.getTipo().name(),
                a.getDataInicio(),
                a.getDataFim(),
                a.getLocal() != null ? a.getLocal().getNome() : ""
                ))
          .collect(Collectors.toList());

        ctx.status(200).json(lista);
      } catch (IllegalArgumentException | DomainRuleException e) {
        ctx.status(400).result(e.getMessage());
      } catch (Exception e) {
        ctx.status(500).result("Erro ao listar atividades do evento: " + e.getMessage());
      }
    }

    public void listarLocaisDoEvento(Context ctx) {
        try {
            if (eventoRepository == null) {
                ctx.status(200).json(List.of());
                return;
            }
            String idEvento = ctx.pathParam("id");
            Evento evento = eventoRepository.buscarPorId(idEvento)
                    .orElseThrow(() -> new DomainRuleException("Evento não encontrado."));

            List<LocalDTO> locais = evento.getLocaisDisponiveis().stream()
                    .map(l -> new LocalDTO(l.getId(), l.getNome(), l.getCapacidade()))
                    .collect(Collectors.toList());

            ctx.status(200).json(locais);
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro ao listar locais do evento: " + e.getMessage());
        }
    }

    public void cadastrarAtividade(Context ctx) {
        try {
            String idEvento = ctx.pathParam("id");
            CadastrarAtividadeDTO dto = ctx.bodyAsClass(CadastrarAtividadeDTO.class);

            Atividade atividadeCriada = cadastrarAtividadePort.executar(
                    idEvento,
                    dto.getTitulo(),
                    dto.getDescricao(),
                    dto.getTipo(),
                    dto.getDataInicio(),
                    dto.getDataFim(),
                    dto.getLocal()
            );

            ctx.status(201).json(Map.of(
                "mensagem", "Atividade cadastrada com sucesso!",
                "id", atividadeCriada.getId()
            ));
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao cadastrar atividade: " + e.getMessage());
        }
    }

    public void vincularPessoaAtividade(Context ctx) {
        try {
            String idEvento = ctx.pathParam("idEvento");
            String idAtividade = ctx.pathParam("idAtividade");
            VincularPessoaAtividadeDTO dto = ctx.bodyAsClass(VincularPessoaAtividadeDTO.class);

            vincularPessoaAtividadePort.executar(
                    idEvento,
                    idAtividade,
                    dto.getIdUsuario(),
                    dto.getPapelNaAtividade(),
                    dto.getCargaHoraria()
            );

            ctx.status(200).json(Map.of("mensagem", "Pessoa vinculada à atividade com sucesso!"));
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao vincular pessoa: " + e.getMessage());
        }
    }
}
