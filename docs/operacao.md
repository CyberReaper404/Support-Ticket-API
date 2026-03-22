# Operação e execução

## Objetivo

Este documento descreve como executar, configurar e operar a aplicação localmente, incluindo banco, armazenamento, observabilidade e testes de integração.

## Perfis disponíveis

- `h2`: desenvolvimento local rápido
- `mysql`: execução com MySQL compatível, local ou publicada

## Banco de dados

### H2

Uso recomendado para:

- desenvolvimento diário
- validações rápidas
- maior parte dos testes automatizados

### MySQL

Uso recomendado para:

- validação mais próxima de ambiente real
- testes de integração específicos
- preparação para publicação

## Subida local com H2

```bash
mvn spring-boot:run
```

Recursos disponíveis:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- H2 Console: `http://localhost:8080/h2-console`
- Saúde da aplicação: `http://localhost:8080/actuator/health`

## Subida local com MySQL

### 1. Subir o banco

```bash
docker compose up -d
```

### 2. Definir o segredo JWT

```bash
$env:APP_SECURITY_JWT_SECRET='defina-um-segredo-forte-aqui'
```

### 3. Subir a aplicação

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

## Variáveis úteis

### Segurança

- `APP_SECURITY_JWT_SECRET`

### Banco

- `MYSQL_USERNAME`
- `MYSQL_PASSWORD`
- `MYSQL_URL`
- `APP_DEMO_SEED_ENABLED`
- `APP_SHOW_SQL`
- `MYSQL_TEST_URL`
- `MYSQL_TEST_USERNAME`
- `MYSQL_TEST_PASSWORD`
- `MYSQL_IT_ENABLED`

### Armazenamento

- `APP_STORAGE_PROVIDER`
- `APP_STORAGE_ATTACHMENTS_ROOT`
- `APP_STORAGE_BUCKET`
- `APP_STORAGE_REGION`
- `APP_STORAGE_ENDPOINT`
- `APP_STORAGE_ACCESS_KEY`
- `APP_STORAGE_SECRET_KEY`
- `APP_STORAGE_PATH_STYLE_ACCESS`

## Migrações

O esquema do banco é controlado por Flyway.

Scripts versionados:

- `src/main/resources/db/migration/h2`
- `src/main/resources/db/migration/mysql`

Regras práticas:

- toda mudança estrutural deve gerar nova migração
- o banco não deve depender apenas do auto DDL do Hibernate

## Armazenamento de anexos

### Filesystem

Configuração padrão:

- `app.storage.provider=FILESYSTEM`
- `app.storage.attachments-root=./storage/attachments`

Uso indicado para desenvolvimento local.

### S3

Configuração esperada:

- `app.storage.provider=S3`
- `app.storage.bucket=<bucket>`
- `app.storage.region=<regiao>`
- `app.storage.endpoint=<endpoint opcional>`
- `app.storage.access-key=<chave>`
- `app.storage.secret-key=<segredo>`
- `app.storage.path-style-access=<true|false>`

Uso indicado para ambientes compartilhados ou publicação.

## Observabilidade

### Logs

Cada requisição recebe ou reaproveita um `X-Correlation-Id`. Esse valor aparece:

- no cabeçalho de resposta
- no MDC do log
- na linha resumida de requisição

### Endpoints Actuator

- `GET /actuator/health`: público
- `GET /actuator/info`: autenticado
- `GET /actuator/metrics`: autenticado

### Saúde do armazenamento

O health check público expõe apenas o estado geral da aplicação. Os detalhes completos ficam restritos ao contexto autorizado.

## Integração contínua

O workflow do GitHub Actions executa:

- suíte principal com H2
- integração com MySQL provisionado no pipeline

## Deploy

Arquivos preparados:

- `Dockerfile`
- `render.yaml`

### Publicação com Render

O blueprint atual foi preparado para uma publicação mais próxima de um ambiente real. Ele assume:

- perfil `mysql`
- `APP_DEMO_SEED_ENABLED=false`
- segredo JWT sem fallback
- banco externo configurado por `MYSQL_URL`
- anexos armazenados em bucket S3

Variáveis mínimas para o ambiente publicado:

- `APP_SECURITY_JWT_SECRET`
- `MYSQL_URL`
- `MYSQL_USERNAME`
- `MYSQL_PASSWORD`
- `APP_STORAGE_BUCKET`
- `APP_STORAGE_REGION`
- `APP_STORAGE_ACCESS_KEY`
- `APP_STORAGE_SECRET_KEY`

O ambiente publicado não deve usar H2 em memória nem armazenamento local de anexos.

## Limitações operacionais atuais

- ainda não existe URL pública ativa neste workspace
- ainda não há rastreamento distribuído
- downloads de S3 ainda não usam presigned URL

## Troubleshooting rápido

### A aplicação não sobe

Verifique:

- Java 21
- Maven disponível
- perfil correto
- porta `8080` livre

### Erro de banco no perfil MySQL

Verifique:

- container MySQL em execução
- credenciais do datasource
- URL do banco

### O teste MySQL não executa

Verifique:

- `MYSQL_IT_ENABLED=true`
- URL, usuário e senha do teste configurados

### O armazenamento em S3 falha no upload

Verifique:

- bucket configurado
- credenciais válidas
- conectividade com o endpoint
- região correta
