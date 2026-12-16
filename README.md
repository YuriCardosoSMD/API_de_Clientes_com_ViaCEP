# API de Clientes com ViaCEP & BrasilAPI — Design Patterns (GoF) e Spring Boot

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-brightgreen?style=flat-square&logo=springboot)
![Spring Cloud OpenFeign](https://img.shields.io/badge/OpenFeign-2025.0.2-blue?style=flat-square)
![H2 Database](https://img.shields.io/badge/H2-In--Memory-lightgrey?style=flat-square)

API REST e interface web para gerenciamento de clientes com preenchimento automático de endereço por CEP, aplicando cache local em H2 e fallback automático entre **ViaCEP** e **BrasilAPI**.

Projeto originalmente desenvolvido no **Itaú: Bootcamp Java com Inteligência Artificial** e evoluído para portfólio com Spring Boot 3.5, DTOs (`record`), Bean Validation, `ProblemDetail` (RFC 7807), testes com WireMock, cobertura JaCoCo, front-end responsivo, Docker e CI no GitHub Actions.

---

## Destaques Técnicos e Arquitetura

- **Padrões de Projeto (GoF) no Spring:**
  - **Singleton:** beans gerenciados pelo container IoC do Spring (`@Service`, `@RestController`, `@Repository`, `@Component`) com injeção via construtor.
  - **Facade:** `ClienteServiceImpl` e `EnderecoResolver` abstraem a orquestração entre transações JPA, cache local e consulta externa de CEP.
  - **Proxy (OpenFeign):** `ViaCepService` e `BrasilApiService` geram proxies dinâmicos declarativos para chamadas HTTP com timeouts configuráveis.
  - **Strategy (`CepProvider`):** `ViaCepProvider` e `BrasilApiProvider` implementam `CepProvider`, executados em cadeia ordenada pelo `CepProviderChain` (`cep.providers=viacep,brasilapi`).
- **Transação curta e proteção contra corrida:** a consulta HTTP aos provedores ocorre fora de `@Transactional` no `EnderecoResolver`; em caso de *cache miss* simultâneo (`DataIntegrityViolationException`), o endereço já persistido é recuperado via `findById`.
- **Eliminação de N+1 e isolamento de domínio:** `ClienteRepository.findAll()` usa `@EntityGraph(attributePaths = "endereco")` e a API expõe apenas DTOs imutáveis em `record`.
- **Erros padronizados (RFC 7807):** `GlobalExceptionHandler` retorna `ProblemDetail` com `timestamp` para validação (`400`), parâmetro inválido (`400`), recurso não encontrado (`404`), falha nos provedores (`502`) e erro interno neutro (`500`).

```mermaid
flowchart LR
    UI[Interface Web / Cliente HTTP] --> CTRL[Controllers REST]
    CTRL --> SRV[ClienteServiceImpl - Facade]
    CTRL --> RES[EnderecoResolver]
    SRV --> RES
    SRV -->|TransactionOperations| C_REPO[(ClienteRepository / H2)]
    RES -->|1. Cache por CEP| E_REPO[(EnderecoRepository / H2)]
    RES -->|2. Cache Miss fora de tx| CHAIN[CepProviderChain]
    CHAIN -->|Strategy 1| VIACEP[ViaCepProvider / OpenFeign]
    CHAIN -->|Fallback Strategy 2| BRASIL[BrasilApiProvider / OpenFeign]
```

---

## Interface Web

A aplicação inclui um painel web em HTML/CSS/JS puro servido pelo próprio Spring Boot em `http://localhost:8080/`, com tema claro/escuro, máscara e pré-visualização automática de CEP (debounce de 400ms), busca local, edição inline, modal acessível de exclusão e leitura de erros `ProblemDetail`.

### Tema Claro
![Interface Web — Tema Claro](docs/screenshot.png)

### Tema Escuro
![Interface Web — Tema Escuro](docs/screenshot-dark.png)

---

## Stack Utilizada

| Tecnologia | Versão / Artefato | Papel no projeto |
| :--- | :--- | :--- |
| **Java** | 17 | Linguagem base (`record`, APIs modernas) |
| **Spring Boot** | 3.5.16 | Web, Data JPA, Validation e Test |
| **Spring Cloud OpenFeign** | 2025.0.2 | Clientes HTTP declarativos (ViaCEP e BrasilAPI) |
| **H2 Database** | Runtime | Banco relacional em memória (`clientesdb`) |
| **Springdoc OpenAPI** | 2.8.8 | Documentação interativa Swagger UI |
| **WireMock** | 3.13.2 | Testes de integração de fallback, timeout e erros HTTP |
| **JaCoCo** | 0.8.16 | Relatório e gate de cobertura (>= 80% no pacote `service`) |

---

## Estrutura do Projeto

```text
├── .github/workflows/ci.yml           # Pipeline CI com mvn -B verify e artefato JaCoCo
├── Dockerfile                         # Build multi-stage com runtime JRE 17 não-root
├── docker-compose.yml                 # Orquestração local da aplicação na porta 8080
└── src/
    ├── main/
    │   ├── java/one/digitalinnovation/gof/
    │   │   ├── config/                # OpenAPI e @EnableFeignClients
    │   │   ├── controller/            # Endpoints REST (/clientes e /enderecos/{cep})
    │   │   ├── dto/                   # Records de entrada, saída e respostas externas
    │   │   ├── exception/             # Exceções de domínio e GlobalExceptionHandler
    │   │   ├── model/                 # Entidades JPA (Cliente e Endereco)
    │   │   ├── repository/            # Repositórios Spring Data JPA (@EntityGraph)
    │   │   └── service/               # Strategy CepProvider, Chain, Resolver e Facade
    │   └── resources/
    │       ├── static/                # Interface web (index.html, css/, js/)
    │       ├── application.properties # Configuração padrão (H2 console desligado, timeouts Feign)
    │       └── application-dev.properties # Perfil dev (H2 console ligado, show-sql, Feign BASIC)
    └── test/                          # Testes unitários, @WebMvcTest, @DataJpaTest e WireMock
```

---

## Como Executar Localmente

### Pré-requisitos
- **JDK 17** e **Maven 3.9+** (para execução local)
- **Docker** (opcional, para execução em container)

### Perfis disponíveis
- **Padrão (`default`):** `spring.h2.console.enabled=false`, timeouts de Feign (`connectTimeout=2000ms`, `readTimeout=3000ms`) e cadeia `cep.providers=viacep,brasilapi`.
- **Desenvolvimento (`dev`):** habilita o H2 Console em `/h2-console`, `spring.jpa.show-sql=true` e `loggerLevel=BASIC` nos clientes Feign.

### Executando com Maven

```bash
# Subir com perfil dev
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Rodar todos os testes e verificação de cobertura JaCoCo
mvn clean verify
```

### Executando com Docker

```bash
docker compose up --build
```

Após subir a aplicação:
- **Interface Web:** `http://localhost:8080/`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **H2 Console (perfil `dev`):** `http://localhost:8080/h2-console` (`jdbc:h2:mem:clientesdb`, usuário `sa`, senha vazia)

---

## Exemplos de Uso

### Endpoints

| Método | Rota | Descrição | Status de sucesso |
| :--- | :--- | :--- | :--- |
| `GET` | `/clientes` | Lista todos os clientes cadastrados | `200 OK` |
| `GET` | `/clientes/{id}` | Busca um cliente pelo ID | `200 OK` |
| `POST` | `/clientes` | Cadastra cliente e resolve o endereço pelo CEP | `201 Created` |
| `PUT` | `/clientes/{id}` | Atualiza nome e endereço de um cliente | `200 OK` |
| `DELETE` | `/clientes/{id}` | Remove um cliente pelo ID | `204 No Content` |
| `GET` | `/enderecos/{cep}` | Consulta/pré-visualiza um endereço pelo CEP | `200 OK` |

### Consultar endereço por CEP (`GET /enderecos/{cep}`)

```bash
curl http://localhost:8080/enderecos/60440-900
```

### Cadastrar cliente (`POST /clientes`)

```bash
curl -i -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Yuri Cardoso",
    "cep": "60440-900"
  }'
```

**Resposta (`201 Created`):**

```json
{
  "id": 1,
  "nome": "Yuri Cardoso",
  "endereco": {
    "cep": "60440900",
    "logradouro": "Avenida da Universidade",
    "complemento": "",
    "bairro": "Benfica",
    "localidade": "Fortaleza",
    "uf": "CE",
    "ibge": "2304400",
    "gia": "",
    "ddd": "85",
    "siafi": "1389"
  }
}
```

### Exemplo de erro de validação (`400 Bad Request` — `ProblemDetail`)

```json
{
  "type": "about:blank",
  "title": "Erro de validação",
  "status": 400,
  "detail": "Um ou mais campos estão inválidos.",
  "instance": "/clientes",
  "timestamp": "2026-12-16T18:00:00Z",
  "campos": {
    "nome": "O nome é obrigatório",
    "cep": "CEP deve estar no formato 00000000 ou 00000-000"
  }
}
```

---

## Possíveis Evoluções (Roadmap)

- **Banco relacional persistente e migrations:** suporte a PostgreSQL e versionamento de schema com Flyway.
- **Paginação e filtros na API:** evoluir `GET /clientes` para `Page<ClienteResponse>` com `Pageable` e filtros por nome ou UF.
- **Cache distribuído com TTL:** adotar Spring Cache (Caffeine ou Redis) para expiração controlada dos CEPs consultados.
