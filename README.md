# SecondMind API

Backend REST do SecondMind, preparado para consumo por um aplicativo React Native.

## Stack

- Java 17 e Spring Boot 4
- Spring MVC, Security e OAuth2 Resource Server
- JWT HS256 com access token e refresh token rotativo
- Spring Data JPA
- PostgreSQL em desenvolvimento/produção e H2 para execução local isolada
- Bean Validation e testes de integração com MockMvc

## Arquitetura

O código está organizado por responsabilidade:

- `model`: entidades e regras que pertencem ao objeto de domínio.
- `repository`: acesso aos dados com isolamento por usuário.
- `service`: casos de uso, transações e autorização de propriedade.
- `controller`: contratos HTTP versionados em `/api/v1`.
- `dto`: entradas e respostas JSON; entidades JPA não são expostas.
- `config`: segurança stateless, JWT e CORS.

Todo recurso funcional pertence a um `AppUser`. Os services validam essa propriedade antes de atualizar ou excluir dados.

## Executar

Sem profile, a aplicação usa H2 persistente:

```powershell
.\mvnw.cmd spring-boot:run
```

Com o PostgreSQL de desenvolvimento no schema `second-mind`:

```powershell
$env:SPRING_PROFILES_ACTIVE="dev"
$env:DATABASE_PASSWORD="<senha>"
$env:JWT_SECRET="<segredo-base64-com-32-bytes-ou-mais>"
.\mvnw.cmd spring-boot:run
```

O arquivo [.env.example](.env.example) lista todas as variáveis. Segredos não devem ser versionados.

Health check: `GET /actuator/health`

## Autenticação mobile

1. O app chama `POST /api/v1/auth/login` ou `POST /api/v1/auth/register`.
2. Envia `Authorization: Bearer <accessToken>` nos endpoints protegidos.
3. Ao expirar, troca o refresh token em `POST /api/v1/auth/refresh`.
4. O refresh token anterior é revogado a cada troca.
5. No logout, chama `POST /api/v1/auth/logout` e remove os tokens do armazenamento seguro do dispositivo.

Para Google e Apple, o React Native obtém o `id_token` no SDK oficial e o envia a `POST /api/v1/auth/social`. A API valida emissor, assinatura e audiência antes de criar ou vincular a identidade.

## Módulos disponíveis

- Dashboard agregado
- Tarefas com filtros `today`, `tomorrow`, `week`, `overdue` e `all`
- Projetos e progresso calculado pelas tarefas
- Agenda nas visões `day`, `week` e `month`
- Notas
- Captura rápida de tarefa ou nota
- Sessões Pomodoro
- Alarmes, lembretes e eventos de despertador
- Recuperação de senha por token

Os contratos completos estão em [docs/API.md](docs/API.md).

## Testes

```powershell
.\mvnw.cmd test
```

Os testes cobrem cadastro, JWT, criação e consulta de tarefa, dashboard, Pomodoro, refresh token, proteção de rota e erro de JSON.

## Banco

O profile `dev` usa `ddl-auto=update` para evolução rápida do banco de desenvolvimento. O profile `postgres` usa `ddl-auto=validate`, evitando alterações automáticas em produção.

O schema `second-mind` já possuía as tabelas vazias `categoria`, `projeto` e `tarefa` de um modelo anterior. Elas foram preservadas; a API atual utiliza as novas tabelas em inglês.
