# Testes

## Estratégia

A API combina testes unitários, de repositório e de integração. O objetivo é proteger a regra de negócio, a segurança, a persistência, a observabilidade mínima e o comportamento HTTP relevante.

## Suítes existentes

### Unitários e de service

Cobrem:

- autenticação
- JWT
- autorização contextual
- cálculo de SLA

### Repository

Cobrem:

- mapeamento JPA
- relacionamento entre ticket, histórico e anexo
- persistência com H2

### Integração

Cobrem:

- autenticação e cadastro
- fluxo principal de chamados
- fluxo de status
- validações HTTP
- segurança por papel e permissão
- gerenciamento de usuários
- dashboard
- observabilidade básica
- MySQL real quando habilitado

## Execução

### Suíte principal

```bash
mvn test
```

### Apenas o teste MySQL real

```bash
$env:APP_SECURITY_JWT_SECRET='defina-um-segredo-forte-aqui'
$env:MYSQL_IT_ENABLED='true'
$env:MYSQL_TEST_URL='jdbc:mysql://127.0.0.1:3306/support_ticket_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
$env:MYSQL_TEST_USERNAME='support'
$env:MYSQL_TEST_PASSWORD='support'
mvn -Dtest=MySqlIntegrationTest test
```

## O que a suíte protege hoje

- defaults de criação
- validação de payloads
- regras de permissão
- fluxo formal de status
- comentários e anexos públicos e internos
- filtros, paginação e ordenação
- dashboard operacional
- gerenciamento de usuários
- health e info básicos
- integração com MySQL em ambiente habilitado

## Observações

- o teste de MySQL real pode ser ignorado localmente quando as variáveis não estiverem configuradas
- a suíte principal roda com H2 e não depende de infraestrutura externa

## Evoluções naturais

- testes de contrato OpenAPI
- testes de performance
- testes de presigned URL para armazenamento externo
- testes de séries temporais do dashboard
