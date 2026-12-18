# Sistema de Ordens de Serviço

Projeto acadêmico da disciplina de Desenvolvimento de Aplicações Web I (DAW I) do IFTM.

Um sistema Web para uma empresa que intermedia serviços de manutenção (elétrica, hidráulica, pintura…). O cliente pede um serviço descrevendo o problema, os prestadores cadastrados enviam orçamentos, e o cliente escolhe um deles. O sistema guarda as solicitações, os orçamentos recebidos, qual foi aceito e a situação de cada serviço, e gera um relatório em PDF por período.

O problema que ele resolve: quando os pedidos chegam por telefone ou mensagem, os orçamentos ficam espalhados. Fica difícil comparar propostas, saber qual prestador foi contratado e o que ainda está em aberto.

## Situação atual

- **Etapa 1** (tema e diagrama de classes): aprovada pelo professor.
- **Etapa 2** (classes do modelo): concluída.
- **Etapa 3** (mapeamento objeto-relacional com JPA e migrações Flyway): concluída.
- **Etapa 4** (CRUD de `Category`): concluída.
- **Etapa 5** (lógica de negócio: solicitações e orçamentos): concluída.
- **Etapa 6** (segurança, cadastro de usuários e HTTPS): concluída.
- **Etapa 7** (relatório PDF com sub-relatório): concluída.

## Modelo de domínio

```mermaid
classDiagram
    direction LR

    class Customer {
        Long id
        String name
        String cpf
        String email
        String phone
        String address
        Status status
        User user
    }
    class Category {
        Long id
        String name
        String description
        Status status
    }
    class ServiceProvider {
        Long id
        String name
        String document
        String email
        String phone
        Status status
        Category category
        User user
    }
    class ServiceRequest {
        Long id
        String title
        String description
        LocalDate requestDate
        LocalDate desiredDate
        LocalTime preferredTime
        RequestStatus status
        Customer customer
        Category category
    }
    class Quote {
        Long id
        BigDecimal amount
        Integer deadlineDays
        LocalDate sendDate
        LocalDate expirationDate
        String notes
        QuoteStatus status
        ServiceRequest serviceRequest
        ServiceProvider serviceProvider
    }
    class User {
        Long id
        String username
        String password
        boolean enabled
        Role role
    }

    ServiceRequest "0..*" --> "1" Customer : customer
    ServiceRequest "0..*" --> "1" Category : category
    ServiceProvider "0..*" --> "1" Category : category
    Quote "0..*" --> "1" ServiceRequest : serviceRequest
    Quote "0..*" --> "1" ServiceProvider : serviceProvider
    Customer "0..1" --> "1" User : user
    ServiceProvider "0..1" --> "1" User : user
```

É um diagrama de classes: cada seta indica que a classe de origem tem um atributo do tipo da classe de destino. Nenhuma classe guarda listas: todas as relações são de N para 1, e as coleções do lado 1 (os orçamentos de uma solicitação, por exemplo) são buscadas pelos repositórios. `Category` e `User` não apontam para nenhuma classe.

| Classe | Atributo | Cardinalidade | Leitura |
| --- | --- | --- | --- |
| `ServiceRequest` | `customer` | 0..* → 1 | Cada solicitação é de um cliente; um cliente tem zero ou mais solicitações |
| `ServiceRequest` | `category` | 0..* → 1 | Cada solicitação é de uma categoria; uma categoria tem zero ou mais solicitações |
| `ServiceProvider` | `category` | 0..* → 1 | Cada prestador atende uma categoria; uma categoria tem zero ou mais prestadores |
| `Quote` | `serviceRequest` | 0..* → 1 | Cada orçamento responde a uma solicitação; uma solicitação recebe zero ou mais orçamentos |
| `Quote` | `serviceProvider` | 0..* → 1 | Cada orçamento é de um prestador; um prestador envia zero ou mais orçamentos |
| `Customer` | `user` | 0..1 → 1 | Cada cliente tem um login; um login pertence a no máximo um cliente |
| `ServiceProvider` | `user` | 0..1 → 1 | Cada prestador tem um login; um login pertence a no máximo um prestador |

O código é escrito em inglês. Os nomes correspondem assim: Cliente = `Customer`, Prestador = `ServiceProvider`, Solicitação = `ServiceRequest`, Orçamento = `Quote`, Categoria = `Category`, Usuário = `User` e Papel = `Role`.

As situações de cada classe:

- `Status`: `ATIVO`, `INATIVO` (cadastros de cliente, prestador e categoria)
- `RequestStatus`: `OPEN`, `HIRED`, `COMPLETED`, `CANCELED`
- `QuoteStatus`: `PENDING`, `ACCEPTED`, `REJECTED`
- `Role`: `ADMIN`, `CUSTOMER`, `PROVIDER` (papel do usuário)

Todos fazem login, e cada usuário tem exatamente um destes papéis:

- `ADMIN`: administra o sistema. Cadastra as categorias e os usuários, criando o cliente ou o prestador junto com o login, consulta todas as solicitações e gera o relatório em PDF.
- `CUSTOMER`: o cliente abre solicitações e vê só as próprias. Aceita um dos orçamentos recebidos e depois conclui ou cancela a solicitação.
- `PROVIDER`: o prestador vê as solicitações abertas da categoria que atende e as que já orçou. Envia orçamentos e vê só os próprios, sem o valor dos concorrentes.

Quem tenta abrir a solicitação de outro dono recebe "não encontrada", como se ela não existisse. Os logins ficam na tabela `app_user`, com a senha cifrada em Argon2.

## Relatório em PDF

O `ADMIN` gera o relatório no menu **Relatórios → Solicitações**, informando a data inicial e a final. O PDF lista as solicitações abertas no período e, embaixo de cada uma, um sub-relatório com os orçamentos recebidos, a quantidade deles e o valor aceito. Nos dados de demonstração, as solicitações vão de 05/10/2026 a 16/12/2026.

Os layouts ficam em `src/main/resources/reports`: `service_requests.jrxml` (mestre) e `service_request_quotes.jrxml` (sub-relatório). Eles são compilados quando a aplicação sobe.

## Tecnologias

Java, Spring Boot, JPA/Hibernate, Spring Data, Flyway, Thymeleaf, htmx, Tailwind CSS, Spring Security com HTTPS e JasperReports, com PostgreSQL.

## Como rodar localmente

Requisitos: JDK 26, Maven e Docker.

### 1. Banco de dados

Com o container `postgresql` criado a partir da imagem da disciplina, inicie-o e crie o usuário e o banco do projeto (só na primeira vez):

```bash
docker start postgresql
docker exec -it postgresql psql -U postgres -c "CREATE USER appspring WITH PASSWORD '12345';"
docker exec -it postgresql psql -U postgres -c "CREATE DATABASE sisos OWNER appspring;"
```

### 2. Aplicação

```bash
mvn spring-boot:run
```

Na primeira execução, as migrações Flyway criam as tabelas e os dados de demonstração.

Acesse https://localhost:8443. O perfil ativo é `dev`, que conecta em `localhost:5432/sisos` e usa um certificado autoassinado (`keystore.p12`), só para desenvolvimento: o navegador mostra um aviso, que pode ser aceito. Quem acessar http://localhost:8080 é redirecionado para o HTTPS.

### 3. Logins de demonstração

Todos usam a senha `12345`.

| Papel | Usuários |
| --- | --- |
| `ADMIN` | `admin` |
| `CUSTOMER` | `ana.ribeiro`, `bruno.lima`, `carla.souza`, `diego.rocha` |
| `PROVIDER` | `eletrosilva` e `marcos.pereira` (Elétrica), `hidrofacil` e `jose.alves` (Hidráulica), `renata.gomes` (Pintura), `paulo.dias` (Alvenaria), `luiz.costa` (Marcenaria), `climafrio` (Ar-condicionado) |
