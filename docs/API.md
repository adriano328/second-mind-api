# Contrato da API

Base URL: `/api/v1`

Datas usam ISO 8601:

- Data: `2026-06-14`
- Hora: `16:30`
- Data e hora local: `2026-06-14T16:30:00`
- Instantes de sessão/token: UTC com offset, como `2026-06-14T20:30:00Z`

## Enums

- Categoria: `WORK`, `PERSONAL`, `STUDY`
- Prioridade: `LOW`, `MEDIUM`, `HIGH`
- Status de tarefa: `TODO`, `IN_PROGRESS`, `DONE`
- Status de projeto: `ACTIVE`, `COMPLETED`, `ARCHIVED`
- Provedor social: `GOOGLE`, `APPLE`

## Autenticação

| Método | Endpoint | Uso |
|---|---|---|
| POST | `/auth/register` | Cria conta local e retorna tokens |
| POST | `/auth/login` | Login com e-mail e senha |
| POST | `/auth/social` | Troca `id_token` Google/Apple por tokens da API |
| POST | `/auth/refresh` | Rotaciona o refresh token |
| POST | `/auth/logout` | Revoga o refresh token |
| GET | `/auth/me` | Usuário autenticado |
| POST | `/auth/forgot-password` | Solicita recuperação |
| POST | `/auth/reset-password` | Define a nova senha |

Cadastro:

```json
{
  "name": "Lucas Silva",
  "email": "lucas@example.com",
  "password": "senha-com-8-ou-mais"
}
```

Login:

```json
{
  "email": "lucas@example.com",
  "password": "senha-com-8-ou-mais",
  "rememberMe": true
}
```

Resposta:

```json
{
  "accessToken": "jwt",
  "refreshToken": "token-opaco",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "user": {
    "id": 1,
    "name": "Lucas Silva",
    "email": "lucas@example.com",
    "initials": "LS"
  }
}
```

## Dashboard

`GET /dashboard`

Retorna resumo numérico, cinco prioridades, quatro compromissos do dia e quatro projetos ativos.

## Tarefas

| Método | Endpoint |
|---|---|
| GET | `/tasks?filter=today` |
| GET | `/tasks?projectId=10&filter=today` |
| POST | `/tasks` |
| PUT | `/tasks/{id}` |
| PATCH | `/tasks/{id}/status` |
| POST | `/tasks/{id}/toggle` |
| DELETE | `/tasks/{id}` |

Filtros aceitos: `today`, `tomorrow`, `week`, `overdue` e `all`.

Quando `projectId` for informado, a lista retorna apenas tarefas daquele projeto. O endpoint `/tasks` usa `filter=today` como padrao.

Criação/edição:

```json
{
  "title": "Preparar apresentação",
  "description": "Revisar os slides",
  "category": "WORK",
  "priority": "HIGH",
  "dueDate": "2026-06-15",
  "dueTime": "09:30",
  "projectId": 10,
  "focusEnabled": true
}
```

Mudança de status:

```json
{"status": "IN_PROGRESS"}
```

## Projetos

| Método | Endpoint |
|---|---|
| GET | `/projects?status=ACTIVE` |
| GET | `/projects/{id}/tasks` |
| GET | `/projects/{id}/tasks?filter=week` |
| POST | `/projects` |
| PUT | `/projects/{id}` |
| PATCH | `/projects/{id}/status` |
| DELETE | `/projects/{id}` |

```json
{
  "name": "Lançamento do aplicativo",
  "description": "Primeira versão pública",
  "color": "#2563EB",
  "deadline": "2026-08-01"
}
```

O progresso é calculado por `tarefas concluídas / tarefas totais`.

`GET /projects/{id}/tasks` retorna as tarefas do projeto e usa `filter=all` como padrao. Tambem aceita `today`, `tomorrow`, `week` e `overdue`.

## Agenda

| Método | Endpoint |
|---|---|
| GET | `/appointments?view=week&date=2026-06-14` |
| POST | `/appointments` |
| PUT | `/appointments/{id}` |
| DELETE | `/appointments/{id}` |

```json
{
  "title": "Mentoria",
  "startsAt": "2026-06-15T14:00",
  "endsAt": "2026-06-15T15:00",
  "location": "Sala 3",
  "meetingUrl": "https://meet.example.com/room",
  "category": "WORK"
}
```

## Notas

`GET /notes`, `POST /notes`, `PUT /notes/{id}` e `DELETE /notes/{id}`.

```json
{
  "title": "Ideias",
  "content": "Conteúdo da nota"
}
```

## Captura rápida

`POST /capture`

```json
{
  "type": "task",
  "title": "Enviar relatório",
  "content": "Anexar os indicadores",
  "category": "WORK",
  "priority": "HIGH",
  "date": "2026-06-14",
  "time": "17:00"
}
```

Use `"type": "note"` para criar uma nota.

## Alarmes

O backend salva, sincroniza e audita alarmes. O React Native deve agendar a notificacao local no aparelho usando `nextFireAt`.

| Metodo | Endpoint |
|---|---|
| GET | `/alarms` |
| GET | `/alarms?enabled=true` |
| GET | `/alarms/{id}` |
| POST | `/alarms` |
| PUT | `/alarms/{id}` |
| PATCH | `/alarms/{id}/enable` |
| PATCH | `/alarms/{id}/disable` |
| POST | `/alarms/{id}/triggered` |
| POST | `/alarms/{id}/snooze` |
| POST | `/alarms/{id}/dismiss` |
| GET | `/alarms/{id}/occurrences` |
| DELETE | `/alarms/{id}` |
| GET | `/tasks/{id}/alarms` |
| POST | `/tasks/{id}/alarms` |
| GET | `/projects/{id}/alarms` |
| POST | `/projects/{id}/alarms` |
| GET | `/appointments/{id}/alarms` |
| POST | `/appointments/{id}/alarms` |

Tipos: `ALARM`, `REMINDER`, `TASK_DUE`, `APPOINTMENT`.

Criacao/edicao:

```json
{
  "title": "Acordar",
  "type": "ALARM",
  "scheduledAt": "2026-06-17T07:00:00",
  "timezone": "America/Cuiaba",
  "sound": "default",
  "vibrate": true,
  "snoozeMinutes": 10,
  "maxSnoozes": 3
}
```

Para recorrencia, use `timeOfDay` no lugar de `scheduledAt`:

```json
{
  "title": "Remedio",
  "type": "REMINDER",
  "timeOfDay": "08:30:00",
  "timezone": "America/Cuiaba",
  "repeatRule": "RRULE:FREQ=WEEKLY;BYDAY=MO,WE,FR",
  "weekDays": ["MONDAY", "WEDNESDAY", "FRIDAY"],
  "vibrate": true,
  "snoozeMinutes": 5,
  "maxSnoozes": 2
}
```

Para vincular pelo endpoint generico:

```json
{
  "title": "Avisar tarefa",
  "type": "TASK_DUE",
  "scheduledAt": "2026-06-17T09:00:00",
  "timezone": "America/Cuiaba",
  "linkedTaskId": 25,
  "vibrate": true,
  "snoozeMinutes": 10,
  "maxSnoozes": 3
}
```

Soneca:

```json
{
  "minutes": 10,
  "deviceId": "iphone-lucas"
}
```

Disparo ou desligamento:

```json
{
  "occurredAt": "2026-06-17T13:00:00Z",
  "deviceId": "iphone-lucas"
}
```

## Foco Pomodoro

| Método | Endpoint |
|---|---|
| GET | `/focus-sessions` |
| POST | `/focus-sessions` |
| POST | `/focus-sessions/{id}/complete` |
| POST | `/focus-sessions/{id}/cancel` |

```json
{
  "taskId": 25,
  "plannedMinutes": 25
}
```

A duração aceita é de 5 a 90 minutos. Se omitida, usa 25 minutos. Um usuário só pode ter uma sessão em andamento.

## Erros

Erros de negócio e validação seguem o formato:

```json
{
  "timestamp": "2026-06-14T20:00:00Z",
  "status": 422,
  "code": "VALIDATION_ERROR",
  "message": "Revise os campos informados.",
  "fieldErrors": {
    "title": "não deve estar em branco"
  },
  "path": "/api/v1/tasks"
}
```
