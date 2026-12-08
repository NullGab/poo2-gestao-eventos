package br.ueg.eventos;

import br.ueg.eventos.application.port.in.*;
import br.ueg.eventos.application.port.out.*;
import br.ueg.eventos.application.usecase.*;
import br.ueg.eventos.domain.model.PoliticaFrequencia;
import br.ueg.eventos.infrastructure.adapter.in.web.*;
import br.ueg.eventos.infrastructure.adapter.out.postgres.*;
import br.ueg.eventos.infrastructure.adapter.out.security.PasswordEncoderAdapter;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;

public class Main {

  public static void main(String[] args) {
    String dbUrl = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/gestao_eventos");
    String dbUser = System.getenv().getOrDefault("DB_USER", "postgres");
    String dbPass = System.getenv().getOrDefault("DB_PASS", "postgres");

    PoliticaFrequencia politicaPadrao = PoliticaFrequencia.checkInUnico();

    PasswordEncoderPort passwordEncoder = new PasswordEncoderAdapter();
    UsuarioRepositoryPort usuarioRepository = new UsuarioRepositoryPostgres(dbUrl, dbUser, dbPass);
    EventoRepositoryPort eventoRepository = new EventoRepositoryPostgres(dbUrl, dbUser, dbPass);
    AtividadeRepositoryPort atividadeRepository = new AtividadeRepositoryPostgres(dbUrl, dbUser, dbPass, politicaPadrao);
    InscricaoRepositoryPort inscricaoRepository = new InscricaoRepositoryPostgres(dbUrl, dbUser, dbPass);
    FrequenciaRepositoryPort frequenciaRepository = new FrequenciaRepositoryPostgres(dbUrl, dbUser, dbPass);

    RegistrarUsuarioPort registrarUsuarioUC = new RegistrarUsuarioUseCase(usuarioRepository, passwordEncoder);
    AutenticarUsuarioPort autenticarUsuarioUC = new AutenticarUsuarioUseCase(usuarioRepository, passwordEncoder);
    AtualizarDadosUsuarioPort atualizarDadosUsuarioUC = new AtualizarDadosUsuarioUseCase(usuarioRepository);

    CriarEventoPort criarEventoUC = new CriarEventoUseCase(eventoRepository, usuarioRepository);
    PublicarEventoPort publicarEventoUC = new PublicarEventoUseCase(eventoRepository);
    CadastrarAtividadePort cadastrarAtividadeUC = new CadastrarAtividadeUseCase(eventoRepository);
    ListarEventosPort listarEventosUC = new ListarEventosUseCase(eventoRepository);
    VincularPessoaAtividadePort vincularPessoaUC = new VincularPessoaAtividadeUseCase(eventoRepository, usuarioRepository);

    RealizarInscricaoPort realizarInscricaoUC = new RealizarInscricaoUseCase(inscricaoRepository, usuarioRepository, eventoRepository);
    ConfirmarInscricaoPort confirmarInscricaoUC = new ConfirmarInscricaoUseCase(inscricaoRepository);
    CancelarInscricaoPort cancelarInscricaoUC = new CancelarInscricaoUseCase(inscricaoRepository);
    SelecionarAtividadePort selecionarAtividadeUC = new SelecionarAtividadeUseCase(inscricaoRepository, atividadeRepository);
    ConsultarAgendaPort consultarAgendaUC = new ConsultarAgendaUseCase(inscricaoRepository);

    RegistrarFrequenciaManualPort registrarFreqManualUC = new RegistrarFrequenciaManualUseCase(frequenciaRepository, inscricaoRepository);
    RegistrarFrequenciaQRCodePort registrarFreqQRCodeUC = new RegistrarFrequenciaQRCodeUseCase(frequenciaRepository, inscricaoRepository);
    CalcularSituacaoPresencaPort calcularPresencaUC = new CalcularSituacaoPresencaUseCase(frequenciaRepository, atividadeRepository);

    GerarRelatorioFrequenciaPort relatorioFreqUC = new GerarRelatorioFrequenciaUseCase(inscricaoRepository, frequenciaRepository, calcularPresencaUC);
    GerarRelatorioInscritosPort relatorioInscritosUC = new GerarRelatorioInscritosUseCase(eventoRepository, inscricaoRepository);

    UsuarioController usuarioController = new UsuarioController(registrarUsuarioUC, autenticarUsuarioUC, atualizarDadosUsuarioUC, usuarioRepository);
    EventoController eventoController = new EventoController(criarEventoUC, publicarEventoUC, cadastrarAtividadeUC, listarEventosUC, vincularPessoaUC, eventoRepository);
    InscricaoController inscricaoController = new InscricaoController(
        realizarInscricaoUC,
        confirmarInscricaoUC,
        cancelarInscricaoUC,
        selecionarAtividadeUC,
        consultarAgendaUC,
        inscricaoRepository
        );
    FrequenciaController frequenciaController = new FrequenciaController(registrarFreqManualUC, registrarFreqQRCodeUC, calcularPresencaUC);
    RelatorioController relatorioController = new RelatorioController(relatorioFreqUC, relatorioInscritosUC);

    Javalin app = Javalin.create(config -> {
      config.jsonMapper(new JavalinJackson().updateMapper(mapper -> {
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
      }));
      config.bundledPlugins.enableCors(cors -> {
        cors.addRule(it -> it.anyHost());
      });
    }).start(8080);

    System.out.println("==========================================================");
    System.out.println(" Servidor Javalin iniciado em: http://localhost:8080");
    System.out.println("==========================================================");

    app.get("/api/usuarios", usuarioController::listarTodos);
    app.post("/api/usuarios/registrar", usuarioController::registrar);
    app.post("/api/usuarios/login", usuarioController::login);
    app.put("/api/usuarios/{id}", usuarioController::atualizar);
    app.put("/api/usuarios/{id}/papel", usuarioController::designarPapel);

    app.get("/api/eventos", eventoController::listar);
    app.post("/api/eventos", eventoController::criar);
    app.put("/api/eventos/{id}/publicar", eventoController::publicar);
    app.get("/api/eventos/{id}/locais", eventoController::listarLocaisDoEvento);
    app.post("/api/eventos/{id}/locais", eventoController::cadastrarLocalNoEvento);
    app.delete("/api/eventos/{id}/locais/{localId}", eventoController::excluirLocalDoEvento);
    app.get("/api/eventos/{id}/atividades", eventoController::listarAtividadesDoEvento);
    app.post("/api/eventos/{id}/atividades", eventoController::cadastrarAtividade);
    app.post("/api/eventos/{idEvento}/atividades/{idAtividade}/vinculos", eventoController::vincularPessoaAtividade);

    app.post("/api/inscricoes", inscricaoController::realizarInscricao);
    app.put("/api/inscricoes/{id}/confirmar", inscricaoController::confirmar);
    app.put("/api/inscricoes/{id}/cancelar", inscricaoController::cancelar);
    app.post("/api/inscricoes/{id}/atividades", inscricaoController::selecionarAtividade);
    app.get("/api/inscricoes/{id}/agenda", inscricaoController::consultarAgenda);
    app.get("/api/usuarios/{id}/inscricoes", inscricaoController::listarPorUsuario);

    app.post("/api/frequencia/manual", frequenciaController::registrarManual);
    app.post("/api/frequencia/qrcode", frequenciaController::registrarPorQRCode);
    app.get("/api/frequencia/situacao", frequenciaController::consultarSituacao);

    app.get("/api/relatorios/frequencia/{atividade}", relatorioController::gerarRelatorioFrequencia);
    app.get("/api/relatorios/inscritos/{eventoId}", relatorioController::gerarRelatorioInscritos);
  }
}
