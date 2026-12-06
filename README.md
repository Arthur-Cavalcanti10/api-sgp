# SGP API — Sistema de Gestão de Projetos

API REST em **Java 17 + Spring Boot** que gerencia **usuários**, **projetos** e **tarefas**. É o back-end do front-end React [Frond-End-Gestao-de-Projetos-React](https://github.com/Arthur-Cavalcanti10/Frond-End-Gestao-de-Projetos-React).

## Tecnologias

- Java 17 e Spring Boot 4 (Spring Web MVC)
- Spring Data JPA (Hibernate) com **MySQL**
- Bean Validation (`@NotBlank`, `@NotNull`, `@Valid`)
- Spring Security com autenticação **JWT** (HS256) e senhas com **BCrypt**
- Lombok
- Maven (wrapper incluso)

## Pré-requisitos

- JDK 17+
- MySQL em `localhost:3306` com o banco `bd_sgp` criado:

```sql
CREATE DATABASE bd_sgp;
```

## Configuração

As credenciais ficam em `src/main/resources/application.properties` (`spring.datasource.username` e `spring.datasource.password`). As tabelas são criadas e atualizadas automaticamente (`ddl-auto=update`).

## Segurança (login)

- `POST /auth/login` recebe `{ "email": "...", "senha": "..." }` e devolve `{ token, tipo, id, nome, email }`.
- Todas as outras rotas exigem o cabeçalho `Authorization: Bearer <token>`. O token vale 8 horas.
- Só usuários com status `ATIVO` conseguem entrar.
- As senhas ficam no banco como hash BCrypt e nunca aparecem nas respostas da API.
- **Usuários antigos** (senha em texto puro) continuam entrando: na primeira vez, a senha é convertida para hash automaticamente.
- A chave de assinatura vem da variável de ambiente `SGP_JWT_SECRET` (mínimo 32 caracteres). Sem ela, uma chave aleatória é gerada a cada start, e todos precisam logar de novo ao reiniciar a API. Em produção, sempre defina.

### Migração obrigatória do banco (uma vez)

O hash BCrypt tem 60 caracteres, e a coluna `senha` foi criada com 19. O `ddl-auto=update` não altera colunas existentes, então rode no MySQL:

```sql
USE bd_sgp;
ALTER TABLE usuarios MODIFY senha VARCHAR(60) NOT NULL;
```

## Como rodar

```bash
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. O CORS está liberado para o front em `http://localhost:5173` (veja `config/CorsConfig.java`).

Para definir a chave do JWT no Windows (PowerShell): `$env:SGP_JWT_SECRET="uma-chave-longa-com-no-minimo-32-caracteres"; ./mvnw spring-boot:run`

## Endpoints

Todos exigem token, exceto `POST /auth/login`.

### Autenticação — `/auth`

| Método | Rota | Descrição |
|---|---|---|
| POST | `/auth/login` | Autentica e devolve o token JWT |

### Usuários — `/usuarios`

| Método | Rota | Descrição |
|---|---|---|
| GET | `/usuarios` | Lista todos |
| GET | `/usuarios/{id}` | Busca por id |
| GET | `/usuarios/busca/cpf?cpf=` | Busca por CPF |
| GET | `/usuarios/busca/email?email=` | Busca por e-mail |
| POST | `/usuarios/cadastrar` | Cadastra |
| PUT | `/usuarios/{id}` | Atualiza |
| DELETE | `/usuarios/{id}` | Exclui |

### Projetos — `/projetos`

| Método | Rota | Descrição |
|---|---|---|
| GET | `/projetos` | Lista todos |
| GET | `/projetos/{id}` | Busca por id |
| GET | `/projetos/busca/status?status=` | Filtra por status |
| GET | `/projetos/busca/dataconclusao?dataConclusao=` | Busca por data de conclusão |
| POST | `/projetos/cadastrar` | Cadastra |
| PUT | `/projetos/{id}` | Atualiza |
| DELETE | `/projetos/{id}` | Exclui |

### Tarefas — `/tarefas`

| Método | Rota | Descrição |
|---|---|---|
| GET | `/tarefas` | Lista todas |
| GET | `/tarefas/{id}` | Busca por id |
| GET | `/tarefas/busca/status?status=` | Filtra por status |
| GET | `/tarefas/busca/prioridade?prioridade=` | Filtra por prioridade |
| POST | `/tarefas/cadastrar` | Cadastra |
| PUT | `/tarefas/{id}` | Atualiza |
| DELETE | `/tarefas/{id}` | Exclui |

### Valores aceitos (enums)

- **Status do projeto:** `ATIVO`, `CONCLUIDO`, `CANCELADO`
- **Status da tarefa:** `PENDENTE`, `FAZENDO`, `CONCLUIDA`
- **Prioridade da tarefa:** `BAIXA`, `MEDIA`, `ALTA`
- **Status do usuário:** `ATIVO`, `INATIVO`

### Erros

- `400`: dados inválidos (lista de mensagens de validação)
- `401`: sem token, token inválido ou vencido, ou e-mail/senha incorretos
- `403`: usuário inativo
- `404`: registro não encontrado
- `409`: exclusão bloqueada por vínculos (ex.: projeto que ainda tem tarefas)

## Estrutura

```
src/main/java/br/com/sgp/api/
├── config/       # segurança (JWT, BCrypt) e CORS
├── controller/   # endpoints REST
├── service/      # regras de negócio
├── repository/   # Spring Data JPA
├── model/        # entidades (Usuario, Projeto, Tarefa)
├── enums/        # status e prioridade
└── exception/    # tratamento global de erros
```

## Autor

**Arthur Cavalcanti** — [@Arthur-Cavalcanti10](https://github.com/Arthur-Cavalcanti10)
