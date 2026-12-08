# SisEventos UEG — Sistema de Gestão de Eventos Acadêmicos

Aplicação full-stack para planejamento, operação e auditoria de eventos acadêmicos (simpósios, congressos, workshops e seminários), construída em **Java** seguindo os princípios da **Arquitetura Hexagonal (Ports & Adapters)**.

O ecossistema é dividido em uma **API REST (Javalin + PostgreSQL)** — que atende tanto o portal web de inscrições quanto o backoffice — e um **Aplicativo Desktop de Gerenciamento (JavaFX)** voltado exclusivamente para a Comissão Organizadora e Administradores.

---

## Principais Funcionalidades

### Backoffice Desktop (JavaFX)
* **Autenticação e Controle de Acesso Hierárquico:**
  * Tela de login e cadastro *split-screen*.
  * Hierarquia de papéis: `ADMINISTRADOR` > `ORGANIZADOR` > `PARTICIPANTE` > `OUVINTE`.
  * **Tela de Aprovação & Papéis:** Permite que membros autenticados aprovem contas e designem papéis de nível igual ou inferior ao seu próprio.
  * *Bootstrap* automático: o primeiro usuário cadastrado no banco vazio recebe automaticamente o papel de `ADMINISTRADOR`.
* **Catálogo e Publicação de Eventos:**
  * Criação de eventos em modo `RASCUNHO` com calendário (`DatePicker`) e seletores separados de hora/minuto.
  * Painel de KPIs, seletor global de **Evento Ativo** sincronizado entre todas as páginas e publicação com um clique.
* **Programação (Locais, Atividades e Equipe):**
  * Cadastro e exclusão de **Locais** vinculados ao evento (`evento_locais`), com bloqueio de exclusão caso o local possua atividades alocadas.
  * Cadastro de atividades (palestras, minicursos, workshops, mesas-redondas, etc.) vinculadas aos locais disponíveis e dentro do período do evento.
  * Vínculo de palestrantes, ministrantes e monitores com busca em tempo real por nome/e-mail e título da atividade (sem digitação manual de UUIDs).
* **Moderação de Inscrições:**
  * Visualização, busca e moderação (`CONFIRMADA` / `CANCELADA`) das inscrições realizadas pelos participantes através do portal web.
* **Credenciamento, Leitor de QR Code e Relatórios:**
  * Lançamento de presença manual e via QR Code.
  * **Suporte a Leitor Óptico USB (HID):** Modo contínuo com *auto-enter* e foco travado para credenciamento rápido em fila.
  * **Suporte a Webcam (Linux):** Integração nativa com `zbarcam` (V4L2) para leitura de QR Codes pela câmera do computador.
  * Consulta de situação de presença individual, relatórios consolidados por atividade e inspetor JSON integrado.
* **Experiência de Uso (UX):**
  * Navegação lateral com ícones vetoriais SVG, tema customizado via CSS (`desktop.css`) e notificações *toast* com dispensação manual e fechamento automático em 5 segundos.
  * **Layout Responsivo com Rolagem:** Área central encapsulada em `ScrollPane` e janela dimensionada automaticamente conforme a resolução útil do monitor (`Screen.getPrimary().getVisualBounds()`), garantindo acesso completo a formulários e botões mesmo em telas de menor altura (ex.: 1366×768).
  * **Launcher Inteligente:** O `JavaFXLauncher` suporta tanto execução local (subindo o servidor Javalin em segundo plano caso a porta `8080` esteja fechada) quanto conexão direta a um servidor remoto via variável `API_URL`.

---

## Tecnologias Utilizadas

* **Linguagem:** Java 21
* **Build e Dependências:** Apache Maven
* **API REST:** Javalin
* **Banco de Dados:** PostgreSQL (JDBC nativo)
* **Interface Desktop:** JavaFX (`javafx-controls`) + CSS customizado
* **Serialização HTTP/JSON:** `java.net.http.HttpClient` + Jackson (`jackson-datatype-jsr310`)
* **Segurança:** Hash SHA-256 (`java.security.MessageDigest`)
* **Infraestrutura em Nuvem (Deploy):** Microsoft Azure VM (Ubuntu 24.04), `systemd` e Nginx (Proxy Reverso)
* **Leitura de QR Code via Câmera (Opcional/Linux):** ZBar (`zbarcam`)

---

## Arquitetura do Projeto

O projeto segue a **Arquitetura Hexagonal**, mantendo as regras de negócio e validações isoladas na camada de domínio:

```text
src/main/
├── java/br/ueg/eventos/
│   ├── Main.java                             # Bootstrap da API Javalin e injeção de dependências
│   ├── domain/
│   │   ├── model/                            # Entidades e Enums (Evento, Atividade, Local, Usuario, Inscricao, etc.)
│   │   ├── exception/                        # Exceções de regra de negócio (DomainRuleException)
│   │   └── util/validator/                   # Validador de domínio desacoplado
│   ├── application/
│   │   ├── dto/                              # Objetos de transferência de dados
│   │   ├── port/in/                          # Portas de entrada (Interfaces dos Casos de Uso)
│   │   ├── port/out/                         # Portas de saída (Repositórios e PasswordEncoder)
│   │   └── usecase/                          # Implementação dos Casos de Uso
│   ├── infrastructure/
│   │   └── adapter/
│   │       ├── in/web/                       # Controllers REST (Javalin)
│   │       └── out/
│   │           ├── postgres/                 # Repositórios JDBC PostgreSQL
│   │           └── security/                 # PasswordEncoderAdapter (SHA-256)
│   └── desktop/
│       ├── JavaFXLauncher.java               # Ponto de entrada (sobe a API local ou conecta via API_URL)
│       ├── JavaFXApp.java                    # Gerenciador de cenas (Login <-> Dashboard) e janela adaptativa
│       ├── ApiClient.java                    # Cliente HTTP + Jackson
│       ├── AppContext.java                   # Estado global da sessão e listas sincronizadas
│       ├── UiComponents.java                 # Fábrica de componentes (SVG, DateTimePicker, Combos pesquisáveis)
│       └── pages/                            # Páginas independentes (MainShellView, Login, Eventos, Programação, Inscrições, Frequência, Aprovação)
└── resources/
    └── desktop.css                           # Folha de estilos da interface desktop
```

---

## Pré-requisitos

* **JDK 21** ou superior
* **Apache Maven 3.8+**
* **PostgreSQL 14+** (nativo ou via Docker — necessário apenas para execução local da API)
* *(Opcional — Linux)* **ZBar** (`zbar`) para leitura de QR Code pela webcam do computador

---

## Configuração do Banco de Dados (Local)

### Opção 1: PostgreSQL Nativo (Linux)
```bash
sudo systemctl start postgresql
sudo -u postgres psql -c "ALTER USER postgres WITH PASSWORD 'postgres';"
sudo -u postgres psql -c "CREATE DATABASE gestao_eventos;"
sudo -u postgres psql -d gestao_eventos < schema.sql
```

### Opção 2: PostgreSQL via Docker
```bash
docker run -d \
  --name postgres-eventos \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=gestao_eventos \
  -p 5432:5432 \
  postgres:16-alpine

# Aguarde alguns segundos e aplique o schema:
docker exec -i postgres-eventos psql -U postgres -d gestao_eventos < schema.sql
```

### Variáveis de Ambiente (Opcional)
Caso utilize credenciais ou endereço diferentes do padrão, configure antes de executar:

| Variável | Valor Padrão | Descrição |
| :--- | :--- | :--- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/gestao_eventos` | String de conexão JDBC |
| `DB_USER` | `postgres` | Usuário do PostgreSQL |
| `DB_PASS` | `postgres` | Senha do PostgreSQL |
| `API_URL` | `http://localhost:8080` | URL base da API consumida pelo Desktop |

---

## Como Executar

### 1. Modo Integrado Local (Backend + Desktop)
O `JavaFXLauncher` detecta automaticamente se o servidor backend já está ativo na porta `8080`. Se não estiver, ele sobe o servidor Javalin em segundo plano e abre o aplicativo Desktop:

```bash
mvn clean compile exec:java -Dexec.mainClass="br.ueg.eventos.desktop.JavaFXLauncher"
```

> **Dica para ambientes Linux com Wayland (Hyprland/Sway/GNOME Wayland):** caso a janela do JavaFX apresente problemas de renderização, force o backend XWayland:
> ```bash
> GDK_BACKEND=x11 mvn clean compile exec:java -Dexec.mainClass="br.ueg.eventos.desktop.JavaFXLauncher"
> ```

### 2. Modo Cliente Remoto (Conectando à API em Nuvem / Azure)
Para conectar o aplicativo Desktop diretamente à instância hospedada em servidor remoto (sem precisar subir banco de dados ou API localmente), informe a variável `API_URL`:

```bash
API_URL="http://http://68.211.72.142" GDK_BACKEND=x11 mvn clean compile exec:java -Dexec.mainClass="br.ueg.eventos.desktop.JavaFXLauncher"
```

### 3. Modo Separado (Backend e Desktop independentes)
**Terminal 1 (API Javalin):**
```bash
mvn compile exec:java -Dexec.mainClass="br.ueg.eventos.Main"
```

**Terminal 2 (Cliente Desktop):**
```bash
mvn exec:java -Dexec.mainClass="br.ueg.eventos.desktop.JavaFXLauncher"
```

---

## Deploy em Nuvem (Azure VM + Systemd + Nginx)

O backend e o portal web podem ser hospedados em uma VM Linux (Ubuntu 24.04) utilizando a seguinte arquitetura:

* **Backend (Javalin + OpenJDK 21):** Compilado com `mvn clean compile dependency:copy-dependencies -DoutputDirectory=target/lib` e executado em segundo plano como serviço gerenciado pelo `systemd` (`/etc/systemd/system/siseventos-api.service`) na porta `8080`.
* **Banco de Dados:** PostgreSQL local na VM (`gestao_eventos`).
* **Proxy Reverso e Frontend Web (Nginx):** Escuta na porta `80`, servindo os arquivos estáticos do portal web em `/` e redirecionando requisições `/api/` para `http://127.0.0.1:8080/api/`.

### Comandos Úteis de Operação no Servidor
* **Verificar status da API:**
  ```bash
  sudo systemctl status siseventos-api --no-pager
  ```
* **Acompanhar logs em tempo real:**
  ```bash
  journalctl -u siseventos-api -f
  ```
* **Atualizar e reiniciar o backend após um `git push`:**
  ```bash
  cd ~/backend && git pull && mvn compile && sudo systemctl restart siseventos-api
  ```

---

## Primeiro Acesso

1. Ao abrir o aplicativo com o banco vazio, clique em **"Criar conta de Organizador"** na tela de login.
2. O **primeiro usuário registrado** receberá automaticamente o papel de `ADMINISTRADOR`.
3. A partir dele, acesse o módulo **Aprovação & Papéis** na barra lateral para promover novos organizadores ou gerenciar permissões.

---

## Principais Endpoints da API REST

| Recurso | Método | Rota | Descrição |
| :--- | :---: | :--- | :--- |
| **Usuários** | `GET` | `/api/usuarios` | Lista todos os usuários cadastrados |
| | `POST` | `/api/usuarios/registrar` | Registra uma nova conta |
| | `POST` | `/api/usuarios/login` | Autentica usuário por e-mail e senha |
| | `PUT` | `/api/usuarios/{id}` | Atualiza nome e e-mail do usuário |
| | `PUT` | `/api/usuarios/{id}/papel` | Designa papel respeitando hierarquia |
| **Eventos** | `GET` | `/api/eventos` | Lista todos os eventos |
| | `POST` | `/api/eventos` | Cria um novo evento (`RASCUNHO`) |
| | `PUT` | `/api/eventos/{id}/publicar` | Publica um evento para inscrições |
| **Locais** | `GET` | `/api/eventos/{id}/locais` | Lista locais vinculados ao evento |
| | `POST` | `/api/eventos/{id}/locais` | Cadastra novo local no evento |
| | `DELETE` | `/api/eventos/{id}/locais/{localId}` | Remove local (se não houver atividades) |
| **Atividades** | `GET` | `/api/eventos/{id}/atividades` | Lista atividades do evento |
| | `POST` | `/api/eventos/{id}/atividades` | Cadastra atividade em um local do evento |
| | `POST` | `/api/eventos/{idEvento}/atividades/{idAtividade}/vinculos` | Vincula palestrante/equipe à atividade |
| **Inscrições** | `POST` | `/api/inscricoes` | Realiza inscrição de participante (Portal Web) |
| | `PUT` | `/api/inscricoes/{id}/confirmar` | Confirma inscrição |
| | `PUT` | `/api/inscricoes/{id}/cancelar` | Cancela inscrição |
| | `POST` | `/api/inscricoes/{id}/atividades` | Adiciona atividade à agenda do participante |
| | `GET` | `/api/inscricoes/{id}/agenda` | Consulta agenda do participante |
| **Frequência** | `POST` | `/api/frequencia/manual` | Registra presença manual pelo organizador |
| | `POST` | `/api/frequencia/qrcode` | Registra presença via leitura de QR Code |
| | `GET` | `/api/frequencia/situacao` | Consulta situação de presença (`?participanteId=&atividadeId=`) |
| **Relatórios** | `GET` | `/api/relatorios/frequencia/{atividade}` | Relatório consolidado de presença da atividade |
| | `GET` | `/api/relatorios/inscritos/{eventoId}` | Relatório geral de inscritos do evento |

---

## Contexto Acadêmico

Projeto desenvolvido para a disciplina de **Programação Orientada a Objetos II (POO II)** — Curso de **Sistemas de Informação**, **Universidade Estadual de Goiás (UEG)**.
