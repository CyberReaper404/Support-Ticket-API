# Segurança

## Modelo adotado

A aplicação utiliza autenticação baseada em JWT, sem sessão em servidor. Cada requisição autenticada deve enviar o token no cabeçalho `Authorization`.

Formato:

```text
Authorization: Bearer <token>
```

## Papéis

- `USER`
- `TECHNICIAN`
- `ADMIN`

## Permissões principais

O controle de acesso combina papel e permissão. Algumas permissões relevantes são:

- `auth:self:read`
- `ticket:create`
- `ticket:own:read`
- `ticket:queue:read`
- `ticket:status:update`
- `ticket:priority:update`
- `ticket:assign`
- `ticket:comment:public`
- `ticket:comment:internal`
- `ticket:attachment:public`
- `ticket:attachment:internal`
- `dashboard:read`
- `user:read`
- `user:manage`

## Matriz resumida

### USER

Pode:

- abrir chamados
- consultar os próprios chamados
- adicionar comentários públicos
- enviar anexos públicos
- consultar `/api/auth/me`

Não pode:

- atuar na fila geral
- alterar status
- alterar prioridade
- atribuir responsável
- criar técnicos
- administrar usuários
- acessar dashboard

### TECHNICIAN

Pode:

- consultar a fila completa
- alterar status
- alterar prioridade
- atribuir responsável
- registrar comentários internos
- enviar anexos internos
- acessar o dashboard

Não pode:

- alterar papel de usuários
- ativar ou desativar usuários
- cadastrar técnicos

### ADMIN

Pode:

- tudo o que o técnico pode
- listar usuários
- consultar usuário por ID
- alterar papel
- ativar ou desativar usuários
- cadastrar técnicos

## Endpoints públicos

- `POST /api/auth/login`
- `POST /api/auth/register`
- `GET /swagger-ui.html`
- `GET /swagger-ui/**`
- `GET /v3/api-docs/**`
- `GET /actuator/health`
- `GET /h2-console/**`

## Endpoints autenticados de observabilidade

- `GET /actuator/info`
- `GET /actuator/metrics`

## Autorização contextual

Nem todo controle de acesso está concentrado apenas em anotações. Algumas regras dependem do dado acessado:

- usuário comum só acessa chamados próprios
- dados internos de histórico e anexo são filtrados conforme a permissão
- download de anexo interno pode ser bloqueado mesmo para quem consegue ver o chamado

## Tratamento de erros de segurança

- falha de autenticação: `401`
- acesso proibido: `403`

Mensagens padronizadas:

- `Autenticação obrigatória para acessar este recurso.`
- `Acesso negado para este recurso.`
