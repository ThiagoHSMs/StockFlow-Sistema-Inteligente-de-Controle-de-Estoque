# 📦 StockFlow — Sistema Inteligente de Controle de Estoque

API REST corporativa para gestão de produtos, controle de movimentações de estoque, alertas de reposição e dashboard gerencial — construída com **Java 21** e **Spring Boot 3**, seguindo arquitetura em camadas, boas práticas de Clean Code e autenticação stateless via **JWT**.

> Projeto desenvolvido para fins de portfólio, demonstrando domínio prático do ecossistema Spring e de práticas profissionais de desenvolvimento backend.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen?logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?logo=postgresql)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

---

## 📑 Índice

- [Visão geral](#-visão-geral)
- [Tecnologias](#-tecnologias)
- [Arquitetura](#-arquitetura)
- [Modelo de dados](#-modelo-de-dados)
- [Regras de negócio](#-regras-de-negócio)
- [Fluxo de uma movimentação](#-fluxo-de-uma-movimentação)
- [Endpoints da API](#-endpoints-da-api)
- [Segurança](#-segurança)
- [Como executar](#-como-executar)
- [Testes e cobertura](#-testes-e-cobertura)
- [Estrutura do projeto](#-estrutura-do-projeto)
- [Diferenciais implementados](#-diferenciais-implementados)
- [Padrão de commits](#-padrão-de-commits)
- [Roadmap futuro](#-roadmap-futuro)

---

## 🔍 Visão geral

O **StockFlow** permite que uma empresa controle seu estoque de ponta a ponta:

- 📋 Cadastro completo de produtos (SKU, categoria, preços, estoque mínimo);
- 🔄 Registro de entradas, saídas e ajustes manuais de estoque, com validação de saldo;
- 🚨 Identificação automática de produtos abaixo do estoque mínimo;
- 📊 Dashboard com indicadores gerenciais (valor total em estoque, produtos mais movimentados etc.);
- 🔐 Controle de acesso por perfil (`ADMIN` com controle total, `OPERADOR` restrito à movimentação e consulta);
- 📤 Exportação do catálogo em **CSV** e **PDF**.

---

## 🛠 Tecnologias

| Categoria          | Tecnologias                                                            |
|---------------------|-------------------------------------------------------------------------|
| Linguagem/Runtime   | Java 21                                                                  |
| Framework           | Spring Boot 3.3 (Web, Data JPA, Validation, Security, Actuator)         |
| ORM                 | Hibernate                                                                |
| Banco de dados      | PostgreSQL 16                                                            |
| Build               | Maven                                                                    |
| Autenticação        | Spring Security + JWT (`jjwt`)                                          |
| Documentação        | springdoc-openapi (Swagger UI)                                          |
| Testes              | JUnit 5, Mockito, AssertJ, MockMvc, JaCoCo                              |
| Exportação           | OpenPDF (PDF), geração nativa de CSV                                    |
| Containerização     | Docker e Docker Compose                                                 |
| Outros              | Lombok, Bean Validation, SLF4J                                          |

---

## 🏗 Arquitetura

Arquitetura em camadas (*layered architecture*), com separação clara de responsabilidades e baixo acoplamento via injeção de dependência:

```mermaid
flowchart TB
    Client["Cliente HTTP\n(Swagger UI / Frontend / Postman)"]

    subgraph API["StockFlow API"]
        direction TB
        SEC["Security\nJWT Filter + Spring Security"]
        CTRL["Controller\n@RestController"]
        SVC["Service\nRegras de negócio"]
        MAP["Mapper\nEntity ↔ DTO"]
        REPO["Repository\nSpring Data JPA"]
        EXC["GlobalExceptionHandler\n@RestControllerAdvice"]
    end

    DB[(PostgreSQL)]

    Client -->|"JWT Bearer Token"| SEC
    SEC --> CTRL
    CTRL --> SVC
    SVC --> MAP
    SVC --> REPO
    REPO --> DB
    CTRL -.erros.-> EXC
    SVC -.erros.-> EXC
    EXC -.resposta padronizada.-> Client
```

**Camadas:**

- **`controller`** — expõe os endpoints REST, valida entrada (`@Valid`) e delega para a camada de serviço.
- **`service`** — contém toda a regra de negócio (entrada/saída/ajuste de estoque, alertas, dashboard).
- **`repository`** — abstrai o acesso a dados via Spring Data JPA + `Specification` para filtros dinâmicos.
- **`entity`** — modelo de domínio persistente (JPA).
- **`dto`** — objetos de transporte (request/response), desacoplando a API do modelo interno.
- **`mapper`** — conversão explícita entre `entity` e `dto` (Mapper Pattern).
- **`exception`** — exceções de negócio + tratamento global centralizado.
- **`security`** — autenticação JWT e regras de autorização (RBAC).
- **`config`** — configurações transversais (Swagger, auditoria JPA).

---

## 🗃 Modelo de dados

```mermaid
erDiagram
    USUARIOS ||--o{ MOVIMENTACOES : "registra"
    PRODUTOS ||--o{ MOVIMENTACOES : "sofre"

    USUARIOS {
        bigint id PK
        varchar username UK
        varchar password
        varchar nome
        varchar email UK
        varchar perfil "ADMIN | OPERADOR"
        boolean ativo
    }

    PRODUTOS {
        bigint id PK
        varchar sku UK
        varchar nome
        varchar descricao
        varchar categoria
        numeric preco_compra
        numeric preco_venda
        int quantidade_atual
        int estoque_minimo
        timestamp criado_em
    }

    MOVIMENTACOES {
        bigint id PK
        bigint produto_id FK
        bigint usuario_id FK
        varchar tipo "ENTRADA | SAIDA | AJUSTE"
        int quantidade
        timestamp data
        varchar observacao
    }
```

O script DDL completo (com `CHECK` constraints, índices e chaves estrangeiras) está em [`sql/schema.sql`](sql/schema.sql), e dados de exemplo em [`sql/data.sql`](sql/data.sql).

---

## ⚙️ Regras de negócio

| Operação  | Regra aplicada |
|-----------|-----------------|
| **Entrada**  | `quantidadeAtual += quantidadeEntrada` |
| **Saída**    | Valida `quantidadeSaida <= quantidadeAtual`; caso contrário lança `EstoqueInsuficienteException` (HTTP 422). Se válido: `quantidadeAtual -= quantidadeSaida` |
| **Ajuste**   | Define `quantidadeAtual` diretamente para o valor informado (uso típico: balanço físico de inventário) |
| **Alerta de estoque baixo** | `quantidadeAtual <= estoqueMinimo` → produto retornado em `/alertas` e contabilizado no dashboard |

> O usuário responsável por uma movimentação **nunca** é informado pelo cliente da API — é resolvido a partir do token JWT autenticado, garantindo integridade da auditoria.

---

## 🔄 Fluxo de uma movimentação

```mermaid
flowchart TD
    A([Início]) --> B["POST /movimentacoes\n{produtoId, tipo, quantidade, observacao}"]
    B --> C{"Produto existe?"}
    C -- Não --> Z1["404 Not Found"]
    C -- Sim --> D{"Tipo da movimentação?"}

    D -- ENTRADA --> E1["quantidadeAtual += quantidade"]
    D -- AJUSTE --> E2["quantidadeAtual = quantidade"]
    D -- SAIDA --> F{"quantidade <= quantidadeAtual?"}

    F -- Não --> Z2["422 EstoqueInsuficienteException"]
    F -- Sim --> E3["quantidadeAtual -= quantidade"]

    E1 --> G["Persiste novo saldo do produto"]
    E2 --> G
    E3 --> G
    G --> H["Registra Movimentacao\n(produto, usuário, tipo, data)"]
    H --> I{"quantidadeAtual <= estoqueMinimo?"}
    I -- Sim --> J["Produto passa a aparecer em /alertas"]
    I -- Não --> K["Sem alerta"]
    J --> L([201 Created])
    K --> L
```

---

## 🌐 Endpoints da API

A documentação interativa completa fica disponível via **Swagger UI** em `/swagger-ui.html` após subir a aplicação. Resumo dos principais endpoints:

### Autenticação
| Método | Endpoint        | Acesso  | Descrição                  |
|--------|-----------------|---------|------------------------------|
| POST   | `/auth/login`   | Público | Autentica e retorna o token JWT |

### Produtos
| Método | Endpoint              | Acesso            | Descrição                                  |
|--------|------------------------|--------------------|----------------------------------------------|
| POST   | `/produtos`             | ADMIN              | Cadastrar produto                             |
| GET    | `/produtos`             | ADMIN, OPERADOR    | Listar produtos (paginado, filtros: `nome`, `codigo`, `categoria`) |
| GET    | `/produtos/{id}`        | ADMIN, OPERADOR    | Buscar produto por ID                         |
| PUT    | `/produtos/{id}`        | ADMIN              | Atualizar produto                             |
| DELETE | `/produtos/{id}`        | ADMIN              | Excluir produto                               |
| GET    | `/produtos/exportar/csv`| ADMIN, OPERADOR    | Exportar catálogo em CSV                      |
| GET    | `/produtos/exportar/pdf`| ADMIN, OPERADOR    | Exportar catálogo em PDF                      |

### Movimentações
| Método | Endpoint          | Acesso          | Descrição                                                   |
|--------|---------------------|------------------|-----------------------------------------------------------------|
| POST   | `/movimentacoes`     | ADMIN, OPERADOR | Registrar entrada, saída ou ajuste                              |
| GET    | `/movimentacoes`     | ADMIN, OPERADOR | Listar movimentações (paginado, filtros: `produtoId`, `tipo`)   |

### Alertas e Dashboard
| Método | Endpoint     | Acesso          | Descrição                                                                 |
|--------|---------------|------------------|------------------------------------------------------------------------------|
| GET    | `/alertas`    | ADMIN, OPERADOR | Produtos com estoque abaixo do mínimo                                        |
| GET    | `/dashboard`  | ADMIN, OPERADOR | Total de produtos, estoque baixo, valor total do estoque, mais movimentados |

### Usuários
| Método | Endpoint      | Acesso | Descrição                  |
|--------|----------------|--------|------------------------------|
| POST   | `/usuarios`    | ADMIN  | Cadastrar usuário (ADMIN/OPERADOR) |
| GET    | `/usuarios`    | ADMIN  | Listar usuários              |

---

## 🔐 Segurança

- Autenticação **stateless** via **JWT** (`Authorization: Bearer <token>`), sem sessões no servidor.
- Senhas armazenadas com hash **BCrypt**.
- Autorização baseada em perfis (`hasRole`/`hasAnyRole`) configurada centralmente em `SecurityConfig`:
  - `ADMIN` → controle total (CRUD de produtos, gestão de usuários, movimentações, dashboard, alertas);
  - `OPERADOR` → apenas registro/consulta de movimentações e consultas de produtos, dashboard e alertas.
- CORS configurado para permitir integração com frontends externos.

**Usuários de exemplo** (criados via `sql/data.sql`):

| Username  | Senha         | Perfil   |
|-----------|---------------|----------|
| `admin`     | `admin123`     | ADMIN    |
| `operador`  | `operador123`  | OPERADOR |

---

## 🚀 Como executar

### Opção 1 — Docker Compose (recomendado)

Sobe a aplicação **e** o PostgreSQL com um único comando:

```bash
docker compose up --build
```

A API estará disponível em `http://localhost:8080` e o Swagger UI em `http://localhost:8080/swagger-ui.html`.

Para popular o banco com os usuários e produtos de exemplo, execute o seed após o primeiro start:

```bash
docker exec -i stockflow-db psql -U stockflow -d stockflow < sql/data.sql
```

### Opção 2 — Ambiente local

Pré-requisitos: Java 21, Maven 3.9+, PostgreSQL 16 rodando localmente.

```bash
# 1. Criar o banco
createdb stockflow

# 2. Configurar variáveis de ambiente (ou usar os defaults em application.yml)
export DB_USER=stockflow
export DB_PASSWORD=stockflow

# 3. Rodar a aplicação
mvn spring-boot:run
```

### Login de teste

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'
```

A resposta traz o `token` JWT a ser usado no header `Authorization: Bearer <token>` das demais requisições.

---

## ✅ Testes e cobertura

```bash
mvn test
mvn verify   # roda os testes + gera relatório de cobertura com JaCoCo
```

O relatório HTML de cobertura é gerado em `target/site/jacoco/index.html`. O build está configurado com um *gate* de cobertura mínima de **80% de linhas** (`jacoco-maven-plugin`).

A suíte cobre:

- **Camada de serviço** (`ProdutoServiceTest`, `MovimentacaoServiceTest`, `AlertaServiceTest`): regras de negócio de entrada/saída/ajuste, validação de estoque insuficiente, identificação de estoque baixo, duplicidade de SKU.
- **Camada de controller** (`ProdutoControllerTest`): contrato HTTP, validação de payload (Bean Validation) e mapeamento de exceções para status code via `MockMvc`.

> 💡 A suíte fornecida cobre os fluxos centrais do domínio. Para elevar a cobertura agregada do projeto acima de 80%, replique o mesmo padrão (`@ExtendWith(MockitoExtension.class)` para services e `@WebMvcTest` para controllers) para `MovimentacaoController`, `DashboardService`, `AuthService` e `ExportService`.

---

## 📂 Estrutura do projeto

```
stockflow/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── sql/
│   ├── schema.sql
│   └── data.sql
└── src/
    ├── main/
    │   ├── java/com/stockflow/
    │   │   ├── controller/      # Endpoints REST
    │   │   ├── service/         # Regras de negócio
    │   │   ├── repository/      # Spring Data JPA + Specifications
    │   │   ├── entity/          # Entidades JPA
    │   │   ├── dto/             # Request/Response DTOs
    │   │   ├── mapper/          # Entity ↔ DTO
    │   │   ├── exception/       # Exceções de negócio + handler global
    │   │   ├── security/        # JWT + Spring Security
    │   │   └── config/          # Swagger, auditoria JPA
    │   └── resources/
    │       └── application.yml
    └── test/
        └── java/com/stockflow/
            ├── service/
            └── controller/
```

---

## ⭐ Diferenciais implementados

- ✅ **Paginação** nativa (`Pageable`) em produtos e movimentações;
- ✅ **Filtros dinâmicos** via JPA `Specification` (nome, código, categoria);
- ✅ **Auditoria de alterações** (`criadoEm`, `atualizadoEm`, `criadoPor`, `atualizadoPor`) via Spring Data JPA Auditing;
- ✅ **Exportação CSV** e **PDF** do catálogo de produtos;
- ✅ **Logs estruturados** com SLF4J em todas as operações de negócio relevantes;
- ✅ **Tratamento global de exceções** (`@RestControllerAdvice`) com payload de erro padronizado;
- ✅ **DTO Pattern** (records imutáveis com Bean Validation);
- ✅ **Mapper Pattern** (conversão explícita Entity ↔ DTO, sem vazar entidades JPA na API).

---

## 📝 Padrão de commits

O histórico de commits segue a convenção [Conventional Commits](https://www.conventionalcommits.org/):

```
feat: cadastro de produtos
feat: controle de movimentação
feat: autenticação JWT
test: testes da camada service
docs: atualização do README
fix: corrige cálculo de estoque baixo
refactor: extrai specification de filtros de produto
```

---

## 🔭 Roadmap futuro

- [ ] Refresh tokens e revogação de JWT;
- [ ] Cache de consultas do dashboard (Redis);
- [ ] Eventos assíncronos para notificação de estoque baixo (e-mail/webhook);
- [ ] Multi-tenant (múltiplos depósitos/filiais);
- [ ] Pipeline CI/CD (GitHub Actions) rodando testes + build da imagem Docker a cada push.

---

## 📄 Licença

Este projeto está sob a licença MIT — sinta-se livre para utilizá-lo como referência de estudo ou base para seus próprios projetos.
