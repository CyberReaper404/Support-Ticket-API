# Demonstração

## Objetivo

Este documento orienta uma demonstração rápida da API sem a necessidade de montar um frontend. A estratégia recomendada para apresentação é usar o Swagger para navegação e a coleção Postman para um fluxo guiado.

## Arquivos de apoio

- `docs/postman/support-ticket-api.postman_collection.json`
- `docs/postman/support-ticket-api.postman_environment.json`

## Variáveis principais da coleção

- `baseUrl`
- `jwtToken`
- `ticketId`
- `attachmentId`
- `adminUserId`

## Fluxo sugerido de demonstração

1. Fazer login como `admin@support.local`
2. Consultar `/api/auth/me`
3. Criar um chamado
4. Consultar o fluxo em `/api/tickets/workflow/transitions`
5. Mover o chamado para `IN_PROGRESS`
6. Atribuir responsável
7. Alterar prioridade
8. Adicionar comentário interno
9. Consultar o dashboard
10. Listar usuários
11. Alterar o papel de um usuário

## Ordem recomendada no Postman

- `Auth / Login admin`
- `Auth / Meu usuário`
- `Tickets / Criar chamado`
- `Tickets / Consultar workflow`
- `Tickets / Buscar chamado por id`
- `Tickets / Atualizar status para IN_PROGRESS`
- `Tickets / Atualizar prioridade`
- `Tickets / Atribuir responsável`
- `Tickets / Adicionar comentário interno`
- `Dashboard / Métricas`
- `Users / Listar usuários`
- `Observabilidade / Health`
- `Observabilidade / Info`
- `Observabilidade / Métricas JVM`

## Dica de apresentação

Se a demonstração for técnica, mostre também:

- `allowedNextStatuses` na resposta do ticket
- `X-Correlation-Id` nas respostas
- `storageProvider` na resposta dos anexos
- `actuator/info` com dados de fluxo e armazenamento
