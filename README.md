# 🎓 Academy Management API

API RESTful para gerenciamento de alunos de uma academia, desenvolvida com Java e Spring Boot. O projeto utiliza arquitetura em camadas, validação de dados, regras de negócio, paginação, tratamento centralizado de exceções e testes automatizados.

## 🛠️ Tecnologias

- Java 17 e Spring Boot 3
- Spring Web, Spring Data JPA e Spring Validation
- PostgreSQL e Flyway
- MapStruct e Lombok
- SpringDoc OpenAPI
- JUnit 5, Mockito, MockMvc, Testcontainers e JaCoCo
- Docker Compose e Maven

## 🏗️ Arquitetura e recursos

- **Camadas e DTOs:** separação entre controllers, serviços e persistência; os contratos HTTP usam DTOs de request e response, sem expor as entidades JPA.
- **Regras de negócio:** validação de CPF e e-mail únicos ao cadastrar e atualizar alunos.
- **Atualização parcial:** o `PATCH` aplica somente os campos informados e preserva as validações de negócio.
- **Tratamento de erros:** respostas JSON padronizadas para validação, violações de regras de negócio e recursos não encontrados.
- **Persistência versionada:** Flyway gerencia as migrações do schema do PostgreSQL.
- **Testes automatizados e cobertura:** testes unitários de regra de negócio (`JUnit 5` + `Mockito`), testes *narrow* da camada Web (`@WebMvcTest` + `MockMvc`), testes de integração *broad* ponta a ponta (`@SpringBootTest` + `Testcontainers` com PostgreSQL real + `Flyway`) e verificação de cobertura com `JaCoCo`.

## 📌 Endpoints

| Método | Rota | Descrição | Sucesso |
|:--|:--|:--|:--|
| `POST` | `/students` | Cadastra um aluno | `201 Created` |
| `GET` | `/students` | Lista alunos com paginação | `200 OK` |
| `GET` | `/students/{id}` | Busca um aluno pelo ID | `200 OK` |
| `PUT` | `/students/{id}` | Substitui os dados do aluno | `200 OK` |
| `PATCH` | `/students/{id}` | Atualiza parcialmente o aluno | `200 OK` |
| `DELETE` | `/students/{id}` | Remove um aluno | `204 No Content` |

A listagem usa, por padrão, página `0`, tamanho `10` e ordenação pelo campo `name`. Os parâmetros de paginação e ordenação do Spring Data também podem ser enviados na query string, por exemplo: `GET /students?page=0&size=20&sort=name,asc`.

Os endpoints de criação e atualização validam os dados recebidos. Em geral, erros de validação retornam `422 Unprocessable Entity`, violações de regras de negócio retornam `400 Bad Request` e IDs inexistentes retornam `404 Not Found`.

## ⚙️ Como executar

### Pré-requisitos

- JDK 17 ou superior
- Docker com Docker Compose
- Git

### Passos

1. Clone o repositório:

   ```bash
   git clone https://github.com/rodrigog10/gestao-academia.git
   cd gestao-academia
   ```

2. Crie o arquivo `.env` na raiz do projeto com base no `.env.example`:

   ```bash
   POSTGRES_DB=gestao_academia
   POSTGRES_USER=postgres
   POSTGRES_PASSWORD=postgres
   POSTGRES_PORT=5432
   ```

3. Suba o banco PostgreSQL com Docker Compose:

   ```bash
   docker compose up -d
   ```

4. Execute a aplicação:

   ```bash
   ./mvnw spring-boot:run
   ```

   *(No Windows PowerShell, utilize `.\mvnw.cmd spring-boot:run`.)*

5. Para rodar toda a suíte de testes e a verificação de cobertura do JaCoCo (requer Docker ativo para o Testcontainers):

   ```bash
   ./mvnw clean verify
   ```

## 🚀 Em andamento

- [x] CRUD completo de alunos com validação, paginação, tratamento global de erros e Flyway
- [x] Testes unitários (`StudentService`), *narrow* (`@WebMvcTest`) e *broad* (`@SpringBootTest` + `Testcontainers`) com `JaCoCo`
- [ ] **Spring Security + JWT** *(em desenvolvimento na branch `feat/spring-security-jwt`)* — autenticação *stateless* com JWT, senhas com `BCrypt` e controle de acesso por perfil (`ADMIN` e `PROFESSOR`)
- [ ] **CI/CD com GitHub Actions** — pipeline automatizado executando `mvn clean verify` a cada push/PR

