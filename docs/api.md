# API e regras funcionais

## Convenções gerais

- base path principal: `/api`
- autenticação: `Bearer JWT`
- formato padrão: JSON
- upload de anexo: `multipart/form-data`
- paginação baseada em `page` e `size`
- ordenação por `sortBy` e `direction`

## Papéis funcionais

- `USER`: abre chamados, consulta os próprios chamados, adiciona comentários públicos e envia anexos públicos
- `TECHNICIAN`: atua na fila operacional, atualiza status e prioridade, atribui responsável, registra conteúdo interno e consulta dashboard
- `ADMIN`: administra usuários e herda a capacidade operacional dos técnicos

## Autenticação

### `POST /api/auth/login`

Autentica um usuário e retorna o token JWT.

Exemplo de body:

```json
{
  "email": "user@support.local",
  "password": "User@123"
}
```

### `POST /api/auth/register`

Cria um usuário comum.

### `POST /api/auth/register-technician`

Cria um técnico. Exige permissão administrativa.

### `GET /api/auth/me`

Retorna os dados do usuário autenticado.

## Gerenciamento de usuários

### `GET /api/users`

Lista usuários com filtros opcionais:

- `role`
- `active`
- `search`
- `page`
- `size`
- `direction`

### `GET /api/users/{id}`

Busca um usuário específico.

### `PATCH /api/users/{id}/role`

Atualiza o papel do usuário.

### `PATCH /api/users/{id}/status`

Ativa ou desativa o usuário.

## Chamados

### `POST /api/tickets`

Cria um chamado.

Regras:

- status inicial `OPEN`
- prioridade inicial `MEDIUM`
- SLA calculado conforme a prioridade
- comentário automático de criação
- quando um técnico abre o chamado em nome de outra pessoa, o solicitante já deve existir na base

Exemplo de body:

```json
{
  "title": "Falha de acesso ao ERP",
  "description": "Usuário não consegue acessar o módulo financeiro.",
  "requesterName": "Maria Silva",
  "requesterEmail": "maria@empresa.com",
  "category": "ACCESS",
  "assignee": null
}
```

### `GET /api/tickets`

Lista chamados com filtros, paginação e ordenação.

Filtros disponíveis:

- `status`
- `priority`
- `category`
- `assigneeEmail`
- `createdFrom`
- `createdTo`
- `overdue`
- `search`

Ordenação:

- `createdAt`
- `updatedAt`
- `priority`
- `status`
- `slaDueAt`
- `title`

### `GET /api/tickets/{id}`

Retorna o detalhamento do chamado.

Regras:

- usuários comuns só enxergam os próprios chamados
- dados internos são ocultados para usuários sem permissão
- a resposta traz `allowedNextStatuses`

### `GET /api/tickets/workflow/transitions`

Retorna o fluxo oficial de transições de status.

### `PATCH /api/tickets/{id}/status`

Atualiza o status do chamado.

Regras:

- exige permissão `ticket:status:update`
- não permite repetir o status atual
- valida a transição conforme o fluxo configurado
- gera histórico automático
- ajusta `resolvedAt` quando aplicável

Exemplo:

```json
{
  "status": "IN_PROGRESS",
  "note": "Análise iniciada"
}
```

### `PATCH /api/tickets/{id}/priority`

Atualiza a prioridade do chamado.

Regras:

- exige permissão `ticket:priority:update`
- não permite repetir a prioridade atual
- recalcula o SLA enquanto o chamado estiver em aberto
- gera histórico automático interno

### `PATCH /api/tickets/{id}/assignee`

Altera o responsável do chamado.

Regras:

- exige permissão `ticket:assign`
- não permite repetir o responsável atual
- gera histórico automático interno

### `POST /api/tickets/{id}/history`

Adiciona comentário ao chamado.

Regras:

- `PUBLIC` pode ser usado por quem tem acesso ao chamado
- `INTERNAL` exige permissão operacional

Exemplo:

```json
{
  "message": "Usuário informou que o erro ocorre desde ontem.",
  "visibility": "PUBLIC"
}
```

### `POST /api/tickets/{id}/attachments`

Envia um anexo para o chamado.

Regras:

- `PUBLIC` pode ser usado por quem tem acesso ao chamado
- `INTERNAL` exige permissão operacional
- o arquivo é armazenado conforme o provedor configurado

### `GET /api/tickets/{ticketId}/attachments/{attachmentId}`

Baixa um anexo.

Regras:

- anexos internos não podem ser baixados por usuários sem permissão

## Fluxo oficial de status

- `OPEN` -> `IN_PROGRESS`, `WAITING_CUSTOMER`, `CANCELLED`
- `IN_PROGRESS` -> `WAITING_CUSTOMER`, `RESOLVED`, `CANCELLED`
- `WAITING_CUSTOMER` -> `IN_PROGRESS`, `RESOLVED`, `CANCELLED`
- `RESOLVED` -> `CLOSED`, `IN_PROGRESS`
- `CLOSED` -> nenhuma
- `CANCELLED` -> nenhuma

## Dashboard

### `GET /api/dashboard/metrics`

Retorna métricas consolidadas para a operação.

O endpoint exige permissão `dashboard:read`.

## Observabilidade

### `GET /actuator/health`

Disponível sem autenticação. Exibe apenas o estado geral de saúde da aplicação.

### `GET /actuator/info`

Exige autenticação. Exibe informações da aplicação, de segurança, de armazenamento e de fluxo.

### `GET /actuator/metrics`

Exige autenticação. Exibe métricas do Micrometer.

## Contrato de erro

Os erros seguem o contrato abaixo:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Erro de validação nos dados enviados.",
  "path": "/api/tickets",
  "timestamp": "2026-03-22T10:15:30",
  "details": [
    "title: O título é obrigatório"
  ]
}
```

## Códigos mais comuns

- `200`: operação concluída com sucesso
- `201`: recurso criado
- `400`: requisição inválida ou regra de negócio violada
- `401`: autenticação obrigatória ou credenciais inválidas
- `403`: acesso proibido
- `404`: recurso não encontrado
- `409`: conflito de cadastro
- `500`: erro interno inesperado
