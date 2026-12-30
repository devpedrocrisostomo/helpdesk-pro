# HelpDesk Pro

[![CI](https://github.com/devpedrocrisostomo/helpdesk-pro/actions/workflows/ci.yml/badge.svg)](https://github.com/devpedrocrisostomo/helpdesk-pro/actions/workflows/ci.yml)

Sistema de gestão de chamados técnicos: API REST em Java 21 e Jakarta EE, banco PostgreSQL e frontend web servido pelo WildFly.

![Painel do HelpDesk Pro com totais e chamados recentes](docs/dashboard.png)

## O que o sistema faz

- Abertura, atribuição e acompanhamento de chamados, com prioridade, status e histórico de mudanças.
- Três perfis de acesso (`ADMIN`, `TECHNICIAN` e `CLIENT`), cada um com permissões próprias.
- Comentários por chamado e painel com totais por status e prioridade.
- Autenticação com JWT e senhas protegidas com BCrypt.
- Ambiente completo com Docker Compose.

![Técnico atualizando o status e comentando um chamado](docs/chamado.png)

## Stack

- Java 21
- Jakarta EE 10
- JAX-RS
- JPA com Hibernate
- CDI
- Maven
- PostgreSQL
- JWT
- Docker e Docker Compose

## Estrutura

```text
src/main/java/com/helpdeskpro/
  config/       Aplicação JAX-RS, CORS e configurações por env
  dto/          Contratos de entrada e saída
  exception/    Tratamento global de erros
  model/        Entidades JPA e enums
  repository/   Acesso a dados com EntityManager
  resource/     Controllers REST
  security/     JWT, contexto autenticado e hashing de senha
  service/      Regras de negócio
```

## Rodar com Docker

```bash
cp .env.example .env
docker compose up --build
```

Serviços locais:

- Frontend web: http://localhost:8081
- API: http://localhost:8081/api
- Health check: http://localhost:8081/api/health
- PostgreSQL: `localhost:5433`

O container cria automaticamente um usuário admin inicial quando não houver usuário com o e-mail configurado.

Credenciais padrão de desenvolvimento:

- E-mail: `admin@helpdeskpro.local`
- Senha: `admin123`

Altere esses valores em `.env` antes de usar fora do ambiente local.

## Endpoints iniciais

### Health

```bash
curl http://localhost:8081/api/health
```

### Login

```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"admin@helpdeskpro.local\",\"password\":\"admin123\"}"
```

Resposta:

```json
{
  "token": "jwt",
  "tokenType": "Bearer",
  "expiresAt": "2026-06-09T15:00:00Z",
  "user": {
    "id": 1,
    "name": "HelpDesk Admin",
    "email": "admin@helpdeskpro.local",
    "role": "ADMIN",
    "createdAt": "2026-06-09T13:00:00Z"
  }
}
```

### Usuário autenticado

```bash
curl http://localhost:8081/api/auth/me \
  -H "Authorization: Bearer SEU_TOKEN"
```

### Usuários

Todos os endpoints abaixo exigem usuário `ADMIN`.

```bash
curl -X POST http://localhost:8081/api/users \
  -H "Authorization: Bearer SEU_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Tecnico 1\",\"email\":\"tecnico@example.com\",\"password\":\"tecnico123\",\"role\":\"TECHNICIAN\"}"
```

Endpoints:

- `GET /api/users`
- `POST /api/users`
- `GET /api/users/{id}`
- `PUT /api/users/{id}`
- `DELETE /api/users/{id}`

### Clientes

Todos os endpoints abaixo exigem `Authorization: Bearer SEU_TOKEN`.

```bash
curl -X POST http://localhost:8081/api/clients \
  -H "Authorization: Bearer SEU_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Cliente Teste\",\"email\":\"cliente@example.com\",\"phone\":\"11999999999\",\"document\":\"DOC-001\"}"
```

Endpoints:

- `GET /api/clients`
- `POST /api/clients`
- `GET /api/clients/{id}`
- `PUT /api/clients/{id}`
- `DELETE /api/clients/{id}`

### Chamados

Todos os endpoints abaixo exigem `Authorization: Bearer SEU_TOKEN`.

```bash
curl -X POST http://localhost:8081/api/tickets \
  -H "Authorization: Bearer SEU_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"Falha no notebook\",\"description\":\"Notebook nao liga.\",\"priority\":\"HIGH\",\"clientId\":1,\"assignedTechnicianId\":1}"
```

Endpoints:

- `GET /api/tickets`
- `POST /api/tickets`
- `GET /api/tickets/{id}`
- `PUT /api/tickets/{id}`
- `PATCH /api/tickets/{id}/status`
- `PATCH /api/tickets/{id}/assignment`
- `DELETE /api/tickets/{id}`
- `GET /api/tickets/dashboard`

### Comentários

Todos os endpoints abaixo exigem `Authorization: Bearer SEU_TOKEN`.

```bash
curl -X POST http://localhost:8081/api/tickets/1/comments \
  -H "Authorization: Bearer SEU_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"message\":\"Cliente informou que o problema continua.\"}"
```

Endpoints:

- `GET /api/tickets/{ticketId}/comments`
- `POST /api/tickets/{ticketId}/comments`
- `DELETE /api/tickets/{ticketId}/comments/{commentId}`

## Permissões por perfil

Perfis disponíveis:

- `ADMIN`: acesso completo a usuários, clientes, chamados, atribuições, status e comentários.
- `TECHNICIAN`: visualiza clientes em modo leitura e atua somente nos chamados atribuídos a ele.
- `CLIENT`: visualiza o próprio cadastro de cliente, abre chamados para si mesmo e comenta apenas nos próprios chamados.

Regras principais:

- Apenas `ADMIN` gerencia usuários.
- Apenas `ADMIN` cria, edita ou remove clientes.
- `TECHNICIAN` não acessa CRUD de usuários e não remove chamados.
- `CLIENT` não acessa usuários, não altera status e não visualiza chamados de outros clientes.
- Ao criar um usuário `CLIENT`, o sistema cria automaticamente um cadastro de cliente vinculado ao mesmo e-mail.

## Variáveis de ambiente

- `JWT_SECRET`: segredo HMAC para assinar tokens. Use pelo menos 32 bytes.
- `JWT_EXPIRATION_MINUTES`: tempo de expiração do token.
- `ADMIN_NAME`: nome do admin inicial.
- `ADMIN_EMAIL`: e-mail do admin inicial.
- `ADMIN_PASSWORD`: senha do admin inicial.
- `CORS_ALLOWED_ORIGINS`: origem permitida para chamadas do frontend.
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`: conexão usada pelo datasource do WildFly.

## Próximos passos

- Filtros e paginação nas listagens.
- Testes automatizados da API e das permissões por perfil.

## Testes

```bash
mvn verify
```

Os testes atuais cobrem a geração e a validação de tokens JWT e o hash de senhas. Eles rodam a cada push e pull request pelo GitHub Actions.

## Autor

Pedro Crisóstomo · [LinkedIn](https://www.linkedin.com/in/pedro-cris%C3%B3stomo-190191326) · [GitHub](https://github.com/devpedrocrisostomo)
