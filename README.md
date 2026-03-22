# support-ticket-api

![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.4-6DB33F?logo=springboot&logoColor=white)
![Security/JWT](https://img.shields.io/badge/Security-JWT-111111?logo=jsonwebtokens&logoColor=white)
![MySQL + H2](https://img.shields.io/badge/Database-MySQL%20%2B%20H2-4479A1?logo=mysql&logoColor=white)
![Tests](https://img.shields.io/badge/Tests-Automated-25A162?logo=junit5&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Enabled-2496ED?logo=docker&logoColor=white)
![CI](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?logo=githubactions&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-Versioned%20Migrations-CC0200?logo=flyway&logoColor=white)
![Swagger/OpenAPI](https://img.shields.io/badge/Swagger-OpenAPI-85EA2D?logo=swagger&logoColor=black)

API REST para gestão de chamados técnicos internos, desenvolvida com Java 21 e Spring Boot. O projeto representa um backend de service desk com autenticação JWT, autorização por papéis (roles) e permissões, fluxo formal de status, histórico auditável, anexos com visibilidade controlada, documentação OpenAPI e suíte de testes automatizados.

## Início rápido

### Rodando com MySQL

```bash
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

### Rodando com H2

```bash
mvn spring-boot:run
```

Links úteis:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Saúde da aplicação: `http://localhost:8080/actuator/health`
- H2 Console: `http://localhost:8080/h2-console`

## Visão geral

A API permite abrir, consultar e operar chamados técnicos com regras de negócio reais. O foco do projeto está em organização arquitetural, segurança, rastreabilidade, observabilidade mínima e facilidade de evolução.

O sistema inclui:

- autenticação JWT sem sessão em servidor
- papéis (roles) `USER`, `TECHNICIAN` e `ADMIN`
- permissões granulares por operação
- gestão de chamados com filtros, paginação e ordenação
- fluxo formal de transição de status
- comentários e anexos `PUBLIC` e `INTERNAL`
- histórico automático para eventos relevantes
- SLA calculado por prioridade
- armazenamento de anexos em sistema de arquivos ou S3
- observabilidade com ID de correlação e Actuator
- execução local com H2 e MySQL por perfil
- migrações versionadas com Flyway
- documentação Swagger/OpenAPI
- integração contínua com GitHub Actions

## Contexto do projeto

Este projeto também representa uma etapa de aprofundamento em Java. Com base prévia em backend, APIs REST, automação e integração contínua, a proposta foi aplicar de forma prática conceitos intermediários estudados recentemente e ampliar o repertório com pesquisa em temas complementares, como segurança, persistência, testes, documentação e deploy.

## Funcionalidades

### Autenticação e usuários

- login com JWT
- cadastro de usuário comum
- cadastro de técnico com permissão administrativa
- consulta do usuário autenticado
- listagem de usuários
- alteração de papel (role)
- ativação e desativação de usuários

### Chamados

- criação de chamado com status inicial `OPEN`
- prioridade inicial `MEDIUM`
- listagem com filtros por status, prioridade, categoria, responsável, período e atraso de SLA
- ordenação por `createdAt`, `updatedAt`, `priority`, `status`, `slaDueAt` e `title`
- consulta detalhada por ID
- atualização de status
- atualização de prioridade
- atribuição de responsável
- adição de comentários
- upload e download de anexos

### Regras de negócio

- cálculo de SLA por prioridade
- histórico automático em alterações relevantes
- separação entre conteúdo público e interno
- autorização contextual para acesso a chamados e anexos
- fluxo formal de status

Transições permitidas:

- `OPEN` -> `IN_PROGRESS`, `WAITING_CUSTOMER`, `CANCELLED`
- `IN_PROGRESS` -> `WAITING_CUSTOMER`, `RESOLVED`, `CANCELLED`
- `WAITING_CUSTOMER` -> `IN_PROGRESS`, `RESOLVED`, `CANCELLED`
- `RESOLVED` -> `CLOSED`, `IN_PROGRESS`
- `CLOSED` -> nenhuma transição
- `CANCELLED` -> nenhuma transição

### Observabilidade

- `X-Correlation-Id` nas respostas
- logs com correlação por requisição
- `GET /actuator/health`
- `GET /actuator/info`
- `GET /actuator/metrics`

## Arquitetura

O projeto foi organizado em camadas para separar responsabilidades com clareza:

- `controller`: expõe os endpoints HTTP
- `service`: concentra regras de negócio e autorização contextual
- `repository`: encapsula o acesso ao banco via Spring Data JPA
- `dto`: define contratos de entrada e saída
- `mapper`: transforma entidades em respostas da API
- `security`: concentra autenticação e autorização
- `specification`: implementa filtros dinâmicos de consulta
- `storage`: abstrai o armazenamento de anexos
- `observability`: concentra logs e métricas da aplicação

Entidades centrais:

- `AppUser`
- `Ticket`
- `TicketHistory`
- `TicketAttachment`

## Estrutura do projeto

```text
support-ticket-api/
|-- .github/
|   `-- workflows/
|       `-- ci.yml
|-- docs/
|   |-- README.md
|   |-- arquitetura.md
|   |-- api.md
|   |-- seguranca.md
|   |-- operacao.md
|   |-- testes.md
|   |-- demo.md
|   `-- postman/
|-- src/
|   |-- main/
|   |   |-- java/
|   |   `-- resources/
|   `-- test/
|-- storage/
|-- Dockerfile
|-- docker-compose.yml
|-- pom.xml
|-- render.yaml
`-- README.md
```

## Stack

- Java 21
- Spring Boot 3.4.4
- Spring Web
- Spring Security
- JWT (`jjwt`)
- Spring Data JPA
- Spring Validation
- Spring Boot Actuator
- Micrometer
- Flyway
- Lombok
- H2
- MySQL 8
- AWS SDK for S3
- Springdoc OpenAPI / Swagger
- JUnit 5
- Mockito
- MockMvc
- Docker / Docker Compose
- GitHub Actions

## Perfis de execução e configuração

Perfis disponíveis:

- `h2`: ambiente local rápido para desenvolvimento
- `mysql`: ambiente local ou publicado com MySQL compatível

Configurações principais de banco:

- `APP_SECURITY_JWT_SECRET`
- `MYSQL_URL`
- `MYSQL_USERNAME`
- `MYSQL_PASSWORD`
- `APP_DEMO_SEED_ENABLED`
- `APP_SHOW_SQL`
- `MYSQL_TEST_URL`
- `MYSQL_TEST_USERNAME`
- `MYSQL_TEST_PASSWORD`
- `MYSQL_IT_ENABLED`

O projeto suporta dois modos de armazenamento de anexos:

- `FILESYSTEM`: padrão para desenvolvimento local
- `S3`: configuração para bucket externo compatível com AWS S3

Configurações principais de armazenamento:

- `app.storage.provider`
- `app.storage.attachments-root`
- `app.storage.bucket`
- `app.storage.region`
- `app.storage.endpoint`
- `app.storage.access-key`
- `app.storage.secret-key`
- `app.storage.path-style-access`

No modo local, os anexos são salvos em:

- `app.storage.attachments-root=./storage/attachments`

## Usuários de demonstração

Enquanto `app.demo.seed-enabled=true`, a aplicação garante a existência dos seguintes usuários:

- `user@support.local` / `User@123`
- `tech@support.local` / `Tech@123`
- `admin@support.local` / `Admin@123`

## Endpoints principais

### Autenticação

- `POST /api/auth/login`
- `POST /api/auth/register`
- `POST /api/auth/register-technician`
- `GET /api/auth/me`

### Usuários

- `GET /api/users`
- `GET /api/users/{id}`
- `PATCH /api/users/{id}/role`
- `PATCH /api/users/{id}/status`

### Chamados

- `POST /api/tickets`
- `GET /api/tickets`
- `GET /api/tickets/{id}`
- `GET /api/tickets/workflow/transitions`
- `PATCH /api/tickets/{id}/status`
- `PATCH /api/tickets/{id}/priority`
- `PATCH /api/tickets/{id}/assignee`
- `POST /api/tickets/{id}/history`
- `POST /api/tickets/{id}/attachments`
- `GET /api/tickets/{ticketId}/attachments/{attachmentId}`

### Dashboard

- `GET /api/dashboard/metrics`

## Testes

Executar a suíte principal:

```bash
mvn test
```

A suíte cobre:

- autenticação e cadastro
- autorização por papel e permissão
- validação de payloads
- fluxo formal de status
- filtros, paginação e ordenação
- comentários e anexos públicos e internos
- dashboard e gerenciamento de usuários
- observabilidade básica
- repositórios JPA com H2
- serviços de autenticação, autorização e SLA

Executar apenas o teste de integração com MySQL real:

```bash
$env:APP_SECURITY_JWT_SECRET='defina-um-segredo-forte-aqui'
$env:MYSQL_IT_ENABLED='true'
$env:MYSQL_TEST_URL='jdbc:mysql://127.0.0.1:3306/support_ticket_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
$env:MYSQL_TEST_USERNAME='support'
$env:MYSQL_TEST_PASSWORD='support'
mvn -Dtest=MySqlIntegrationTest test
```

## CI e deploy

O workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) executa:

- build com Maven
- suíte principal com H2
- integração com MySQL provisionado no pipeline

Arquivos preparados para deploy:

- `Dockerfile`
- `docker-compose.yml`
- `render.yaml`

O blueprint do Render foi ajustado para um cenário de publicação mais próximo de um ambiente real:

- perfil `mysql`
- seed de demonstração desativado
- segredo JWT obrigatório
- banco MySQL configurado por variável de ambiente
- armazenamento externo via S3 para anexos

Para publicar com credibilidade, o ambiente precisa fornecer:

- `APP_SECURITY_JWT_SECRET`
- `MYSQL_URL`
- `MYSQL_USERNAME`
- `MYSQL_PASSWORD`
- `APP_STORAGE_BUCKET`
- `APP_STORAGE_REGION`
- `APP_STORAGE_ACCESS_KEY`
- `APP_STORAGE_SECRET_KEY`

O ambiente publicado não deve usar H2 em memória nem sistema de arquivos local para anexos.

## Observação de portfólio

Este repositório é mantido como projeto técnico de portfólio e demonstração. A aplicação está preparada para publicação com MySQL e armazenamento externo, mas o foco atual é evidenciar arquitetura, implementação, testes, documentação e prontidão para deploy, sem a necessidade de manter um ambiente público ativo continuamente.

## Demonstração e documentação complementar

Para demonstração rápida, o projeto possui:

- Swagger/OpenAPI com esquema `Bearer JWT`
- coleção Postman em [`docs/postman/support-ticket-api.postman_collection.json`](docs/postman/support-ticket-api.postman_collection.json)
- ambiente Postman em [`docs/postman/support-ticket-api.postman_environment.json`](docs/postman/support-ticket-api.postman_environment.json)

Documentação complementar:

- [`docs/README.md`](docs/README.md)
- [`docs/arquitetura.md`](docs/arquitetura.md)
- [`docs/api.md`](docs/api.md)
- [`docs/seguranca.md`](docs/seguranca.md)
- [`docs/operacao.md`](docs/operacao.md)
- [`docs/testes.md`](docs/testes.md)
- [`docs/demo.md`](docs/demo.md)

## Melhorias futuras

- notificações por e-mail ou webhook
- rastreamento distribuído
- presigned URL para anexos em armazenamento externo
- políticas mais avançadas de administração de usuários
- dashboard histórico com séries temporais

## Licença

Este projeto está licenciado sob a licença MIT. Consulte o arquivo [`LICENSE`](LICENSE) para mais detalhes.
