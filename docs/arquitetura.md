# Arquitetura

## Objetivo arquitetural

A API foi desenhada para representar um backend de service desk interno com fronteiras claras entre HTTP, regras de negócio, persistência, segurança e infraestrutura. A intenção foi manter o código simples de navegar, sem abrir mão de características reais de um ambiente corporativo.

## Estrutura principal

- `controller`: camada HTTP e orquestração da entrada e da saída
- `service`: casos de uso, regras de negócio, fluxo de status, SLA e autorização contextual
- `repository`: persistência com Spring Data JPA
- `dto`: contratos de entrada e saída
- `mapper`: conversão de entidades para respostas da API
- `security`: JWT, filtros, usuários autenticados e handlers de acesso
- `specification`: filtros dinâmicos para consultas
- `storage`: abstração de armazenamento de anexos
- `observability`: logs com ID de correlação, métricas e informações operacionais

## Domínio

Entidades centrais:

- `AppUser`
- `Ticket`
- `TicketHistory`
- `TicketAttachment`

`Ticket` é o agregado principal. Históricos e anexos são subordinados ao chamado e existem para fornecer rastreabilidade, colaboração e contexto operacional.

## Decisões técnicas principais

### 1. Entidades não são expostas diretamente

A API usa DTOs para evitar acoplamento entre o contrato HTTP e o modelo relacional. Isso protege a evolução do esquema do banco e ajuda a separar responsabilidades.

### 2. Segurança em duas camadas

A segurança combina:

- autenticação JWT sem sessão em servidor
- autorização declarativa por permissão
- autorização contextual no service, quando a regra depende do ticket ou da visibilidade do dado

### 3. Fluxo formal de status

O fluxo de status foi isolado em `TicketWorkflowService` para centralizar as transições permitidas e evitar regras espalhadas pela aplicação.

### 4. Armazenamento desacoplado

Os anexos não dependem de um único mecanismo de armazenamento. A interface `AttachmentStorageService` permite alternar entre sistema de arquivos local e S3 sem alterar a regra de negócio.

### 5. Observabilidade mínima embutida

O projeto inclui o mínimo esperado para operação:

- logs com ID de correlação
- endpoints Actuator
- métricas de negócio e de aplicação
- `HealthIndicator` para o armazenamento

### 6. Banco controlado por migração

O esquema do banco é versionado com Flyway para H2 e MySQL. Isso reduz dependência do auto DDL do Hibernate e melhora a reprodutibilidade.

## Fluxo técnico resumido

1. O cliente autentica e recebe um JWT.
2. O filtro JWT monta o principal autenticado com papel e permissões.
3. O controller valida a entrada e delega o caso de uso.
4. O service aplica regra de negócio, autorização contextual e fluxo de status.
5. O repository persiste o estado.
6. O mapper gera a resposta sem expor entidades JPA.
7. A observabilidade registra logs e métricas da operação.

## Trade-offs assumidos

- O projeto prioriza clareza e demonstração de arquitetura em vez de sofisticação excessiva.
- O dashboard é operacional, não analítico.
- O armazenamento em S3 foi desenhado para integração profissional, mas ainda sem presigned URLs nesta iteração.
- Não há frontend embutido; a demonstração foi resolvida por Swagger e coleção Postman.
