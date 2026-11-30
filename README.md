# Conecta GAB

**Plataforma de gestão de inovação para o Grupo Águia Branca.** Desenvolvida no FIAP Challenge 2026 (ADS) a partir de um desafio real proposto pela empresa e apresentada ao Grupo Águia Branca ao final.

API REST em **Java 21 + Spring Boot 3 + Oracle** com migrações versionadas (**Flyway**) e app nativo **Android (Kotlin + Jetpack Compose)** consumindo a API via **Retrofit**.

![Java](https://img.shields.io/badge/Java_21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_3-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Oracle](https://img.shields.io/badge/Oracle-F80000?style=flat-square&logo=oracle&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-CC0200?style=flat-square&logo=flyway&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)

---

## O problema

Num grupo empresarial grande, as boas ideias de quem está na operação raramente chegam a quem decide, e quando chegam não há como saber o que aconteceu com elas. A liderança define metas estratégicas, mas não tem um canal estruturado para receber propostas alinhadas a essas metas, nem para medir o retorno do que foi executado.

## A solução

O Conecta GAB conecta três papéis num único fluxo rastreável, da meta estratégica até o projeto com orçamento:

```mermaid
flowchart LR
    G["Empresa publica<br/>uma Diretriz estratégica"] --> C["Colaborador envia<br/>uma Ideia vinculada"]
    C --> L["Gestor aprova e cria<br/>um Projeto (orçamento + status)"]
    L --> D["Liderança acompanha<br/>investimento × retorno"]
    C -. "ações registradas" .-> A[("Auditoria")]
    L -.-> A
```

| Perfil | O que faz no app |
|---|---|
| **Operador (colaborador)** | Registra ideias vinculadas a uma diretriz, acompanha o status das próprias ideias, consulta as orientações e o perfil |
| **Gestor** | Aprova ou reprova as ideias recebidas e cria/edita projetos com orçamento estimado, retorno financeiro e status |
| **Liderança** | Acompanha os projetos e o dashboard financeiro (investido × retorno, ROI por projeto) |

---

## Arquitetura

```mermaid
flowchart LR
    subgraph Android["App Android (Kotlin + Compose)"]
        UI["Telas por perfil<br/>(Operador / Gestor / Liderança)"] --> R["Repositories"]
        R --> API["ApiService<br/>(Retrofit + OkHttp)"]
    end
    API -- "HTTP / JSON" --> C
    subgraph Backend["API REST (Spring Boot 3)"]
        C["Controllers"] --> S["Services<br/>(regras e validações)"]
        S --> J["Repositories<br/>(Spring Data JPA)"]
        S --> DTO["DTOs (records)"]
    end
    J --> DB[("Oracle<br/>migrações Flyway V1–V6")]
```

O backend segue camadas clássicas (controller → service → repository) com DTOs em `record` para controlar o que sai da API. O app replica a separação: telas Compose não falam com a rede diretamente, passam por repositories.

### Modelo de dados

```mermaid
erDiagram
    TB_USUARIO ||--o{ TB_GAB_IDEIA : "envia"
    TB_GAB_DIRETRIZ ||--o{ TB_GAB_IDEIA : "orienta"
    TB_GAB_IDEIA ||--o| TB_GAB_PROJETO : "vira"
    TB_USUARIO ||--o{ TB_GAB_PROJETO : "gere"
    TB_USUARIO ||--o{ TB_GAB_AUDITORIA : "executa"
    TB_GAB_IDEIA ||--o{ TB_GAB_AUDITORIA : "registra"

    TB_USUARIO {
        number id_usuario PK
        varchar nome
        varchar numero_mat UK "login"
        varchar cargo
        varchar perfil_acesso
        varchar pontuacao
    }
    TB_GAB_DIRETRIZ {
        number id_diretriz PK
        varchar titulo
        varchar diretriz
        date data_publicacao
        date data_encerramento
    }
    TB_GAB_IDEIA {
        number id_ideia PK
        varchar titulo
        varchar descricao
        varchar divisao
        varchar status
        date data_envio
        number id_usuario FK
        number id_diretriz FK
    }
    TB_GAB_PROJETO {
        number id_projeto PK
        varchar status_projeto
        number orcamento_estimado
        number retorno_financeiro
        date data_inicio
        number id_gestor FK
        number TB_GAB_ID_IDEIA FK
    }
    TB_GAB_AUDITORIA {
        number id_log PK
        varchar acao
        varchar descricao
        date data_hora
        number id_usuario FK
        number TB_GAB_IDEIA_ID_IDEIA FK
    }
```

O schema é versionado com **Flyway** em 6 migrações (`backend/src/main/resources/db/migration`). A V5 é um bom exemplo de evolução de schema sem recriar o banco: corrige o tipo de `id_gestor` de `VARCHAR2` para `NUMBER` e só então cria a chave estrangeira para `TB_USUARIO`.

---

## API

Base: `/api`

| Recurso | Endpoints |
|---|---|
| Usuários | `POST /usuario` · `GET /usuario` · `GET /usuario/{id}` · `PUT /usuario/{id}` · `DELETE /usuario/{id}` |
| Diretrizes | `POST /diretriz` · `GET /diretriz` · `GET /diretriz/{id}` · `PUT /diretriz` · `DELETE /diretriz/{id}` |
| Ideias | `POST /ideia` · `GET /ideia` · `GET /ideia/{id}` · `PUT /ideia` · `DELETE /ideia/{id}` |
| Projetos | `POST /projeto` · `GET /projeto` · `GET /projeto/{id}` · `PUT /projeto` · `DELETE /projeto/{id}` |
| Auditoria | `POST /auditoria` · `GET /auditoria` · `GET /auditoria/{id}` |

Regras de negócio que ficam no service, não no controller:

- Uma **ideia** só é salva se o usuário e a diretriz existirem (as entidades são recarregadas do banco antes de persistir).
- Um **projeto** só é criado a partir de uma ideia existente e de um gestor válido; a relação ideia → projeto é 1:1.
- Todo **log de auditoria** valida usuário e ideia e recebe a data do servidor quando o cliente não envia.
- As listagens de ideias e usuários saem como **DTOs** (`IdeiaExibirDTO`, `UsuarioExibirDTO`), sem expor o grafo JPA inteiro.

### Exemplo

```http
POST /api/ideia
Content-Type: application/json

{
  "titulo": "Roteirização dinâmica das linhas urbanas",
  "descricao": "Usar dados de lotação por horário para redistribuir a frota nos picos.",
  "divisao": "Transporte de Passageiros",
  "status": "Em análise",
  "dataEnvio": "2026-05-20",
  "usuario":  { "usuarioId": 3 },
  "diretriz": { "diretrizId": 1 }
}
```

---

## Stack

| Camada | Tecnologias |
|---|---|
| Backend | Java 21, Spring Boot 3 (Web MVC, Data JPA, Validation), Lombok |
| Banco | Oracle Database, Flyway (6 migrações versionadas), sequences por tabela |
| Mobile | Kotlin, Jetpack Compose, Navigation Compose, Retrofit 2 + OkHttp, coroutines |
| Testes | JUnit (unidade e Compose UI test no app), Insomnia para a API |

---

## Minha contribuição

Projeto em grupo. Minha parte:

- **App Android completo** (Sprint 1: 86 arquivos, ~3,6 mil linhas de Kotlin): login, navegação por perfil, telas de Operador, Gestor e Liderança, dashboard financeiro, tema visual e testes de unidade e de UI.
- **Camada de integração** com a API: `ApiService` (Retrofit), `RetrofitClient` e repositories por recurso, mais os ajustes de contrato para o app falar com o backend.
- **Desenho do backend**: participei da modelagem das entidades e relacionamentos (Usuário, Diretriz, Ideia, Projeto, Auditoria) e da definição dos contratos da API que o app consome.

O código Java da API foi escrito principalmente por **Dhara Rei** e **Leonardo Lisboa**.

### Equipe

- Rafhael Corsini: app Android, integração e modelagem
- [Dhara Rei](https://github.com/DharaRei): API Spring Boot e banco
- Leonardo Lisboa: API Spring Boot e integração front ↔ back

---

## Como rodar

**Backend** (precisa de um Oracle acessível):

```bash
cd backend
export DB_URL="jdbc:oracle:thin:@localhost:1521:ORCL"
export DB_USER="seu_usuario"
export DB_PASSWORD="sua_senha"
./mvnw spring-boot:run          # Flyway aplica as migrações na subida
```

**App Android**: abra a pasta `android/` no Android Studio e rode no emulador. O app aponta para `http://10.0.2.2:8080/api/`, que é o `localhost` da sua máquina visto de dentro do emulador (ajuste em `RetrofitClient.kt` para um aparelho físico).

---

## Limitações conhecidas e o que eu faria na v2

Este é o estado em que o projeto foi entregue. Listar o que falta faz parte do trabalho:

| Hoje | Na v2 |
|---|---|
| O login é validado no app: ele baixa os usuários e compara matrícula e senha no cliente | `POST /auth/login` no servidor, senha com **BCrypt** e sessão com **JWT** via Spring Security |
| A senha é guardada em texto puro e volta em `UsuarioExibirDTO` | Hash na escrita e DTO de saída sem nenhum campo sensível |
| Erros viram `RuntimeException` (HTTP 500) | `@RestControllerAdvice` com 404/422 e corpo de erro padronizado; `@Valid` nos DTOs de entrada |
| Endpoints recebem e devolvem entidades JPA em alguns casos | DTOs de entrada e saída em todos os recursos |
| O dashboard financeiro usa dados de demonstração | Endpoint agregado de investido × retorno calculado no banco |
| Auditoria grava só a data (`LocalDate`) | `LocalDateTime`/`Instant` e log gerado automaticamente por evento, não pelo cliente |
| Sem testes de integração da API | Testcontainers (Oracle) + MockMvc nos fluxos principais |

### Próximo passo com IA

O fluxo gera exatamente o tipo de dado em que um LLM ajuda a liderança a decidir mais rápido:

- **Ideias duplicadas**: embeddings de título + descrição para avisar quando uma ideia nova é parecida com uma já enviada.
- **Aderência à diretriz**: classificar automaticamente o quanto cada ideia atende à diretriz a que foi vinculada, com o trecho que justifica.
- **Resumo para a liderança**: um resumo semanal por diretriz, com as ideias mais citadas e os temas recorrentes.

---

## Aprendizados

- Modelar o domínio com a empresa (diretriz → ideia → projeto) antes de escrever código evitou retrabalho nas telas e na API.
- Migrações versionadas pagam a conta cedo: corrigir um tipo de coluna (V5) virou um arquivo SQL revisável, não um "dropa e recria".
- Contrato de API combinado entre front e back é o que mais trava um time pequeno; vale escrever o contrato antes da primeira linha.

---

<sub>Projeto acadêmico do FIAP Challenge 2026 em parceria com o Grupo Águia Branca. Este repositório não é um produto oficial da empresa. As credenciais de banco foram removidas e agora vêm de variáveis de ambiente.</sub>
