# Target architecture

## Confirmed by the professor's repo (profsauloaraujo/sgb-2025-01)
- Modules: `pai`, `dominio-compartilhado`, `dominio-<contexto>`, `aplicacao`, `infraestrutura`, `apresentacao-backend`, `apresentacao-frontend` (Angular, built by Maven) and `apresentacao-vaadin` (alternative). `sgb.cml` at the root.
- `aplicacao` (L11), package `aplicacao.<bc>.<agregado>`. Per aggregate: `<X>ServicoAplicacao` (plain class, `notNull` deps, wired by `@Bean`) + `<X>RepositorioAplicacao` (query interface) + `<X>Resumo` / `<X>ResumoExpandido` (interfaces of getters = projections).
- **Commands**: controller → `<X>ServicoAplicacao` (`@Transactional`, Spring's) → domain service (`LivroServico.salvar`, `EmprestimoServico.realizarEmprestimo`).
- **Queries**: controller → `<X>ServicoAplicacao` → `<X>RepositorioAplicacao`, returning `<X>Resumo` projections, never aggregates.
- Cross-BC reactions: an application-side observer subscribes with `EventoBarramento.adicionar(this::tratarX)` (Observer, L11).
- `infraestrutura`: `<X>Jpa` entities separate from the domain + `JpaMapeador` (ModelMapper), Spring Data repositories implementing both domain and application repository interfaces, `EventoBarramentoImpl` (Spring `ApplicationEventPublisher`), Flyway `db/migration/V1__*.sql`, `V2__DADOS.sql`.
- `apresentacao-backend`: `@RestController @RequestMapping("backend/<agregado>")`, endpoints `pesquisa`, `criacao`, `salvar`, `{id}/edicao`, `{id}/salvar`, `{id}/<acao>`; DTO + `<X>Formulario`; `BackendMapeador` (ModelMapper); springdoc (Swagger UI).
- DB: PostgreSQL via `docker-compose.yml` (H2 config commented out). Libraries: commons-lang3, commons-validator, modelmapper, springdoc.

Derived from lesson 5 (SGB example: Maven multi-module, one module per bounded context, shared kernel, parent pom) + project requirements (clean architecture, JPA, web). Items marked **(inferred)** are not yet confirmed by a lesson; revise when the lesson arrives.

## Maven modules
```text
<projeto>/                              aggregator pom (packaging pom) + README.md
├── modelagem/lotetag.cml               Context Mapper model (strategic + tactical), existing file
├── docs/
├── pai/                                parent pom: Java 17, versions, commons-lang3, junit, cucumber, mockito
├── dominio-compartilhado/              shared kernel: shared IDs/VOs, events, EventoBarramento
├── dominio-<subdominio>/               one per bounded context: pure Java domain + unit tests + BDD (Cucumber)
├── aplicacao/                          application services + read-side queries (group's docs/arquitetura.md)
├── infraestrutura/                     JPA entities (separate from domain), Spring Data repos, adapters implementing domain repository interfaces, event bus impl
├── apresentacao-backend/               Spring Boot REST controllers (`/api/...`) + DTOs + main class (assembles everything)
└── apresentacao-frontend/              static HTML/CSS/JS pages (D11), packaged as a jar served by Spring Boot
```

## Dependency rule (clean architecture)
```mermaid
flowchart LR
  FE["apresentacao-frontend (HTML+JS)"] -->|HTTP/JSON| AP["apresentacao-backend (REST)"]
  AP --> APL["aplicacao"]
  INF["infraestrutura"] --> APL
  INF --> DOM["dominio-*"]
  APL --> DOM
  DOM --> SK["dominio-compartilhado"]
```
- `dominio-*`: no Spring, no JPA, no web. Only Java + commons-lang3.
- Domain declares repository interfaces; infrastructure implements them (dependency inversion).
- Spring wiring (`@Configuration`/`@Bean`) lives in outer modules, never in the domain.

## Web layer (D11): static pages split from the prototype
No Angular, no npm, no build step. Spring Boot serves any `classpath:/static/**` file, including from a dependency jar.
```text
apresentacao-frontend/src/main/resources/static/
├── index.html            login + menu (prototype's shell/login views)
├── css/app.css           the prototype's <style>, extracted ONCE, shared by all pages
├── js/api.js             fetch wrapper: JSON in/out, shows the backend error message
├── produtos.html  + js/produtos.js
├── lotes.html     + js/lotes.js
└── ...                   one page + one script per feature
```
`apresentacao-backend` depends on `apresentacao-frontend`, so `http://localhost:8080/produtos.html` works with `mvn spring-boot:run`.

Per feature (done inside the feature's session, never all at once):
1. Copy only that feature's view from `prototipo/prototipo-lotes.html` into `<feature>.html`; link `css/app.css` and `js/api.js`.
2. Replace the prototype's fake data and fake rules with `fetch` calls to `/api/<recurso>`.
3. Business rules live ONLY in the domain; the page shows the domain exception message returned by the API (HTTP 400/409 + `{ "mensagem": "..." }`), which is the same text as in the `.feature`.
4. Login/profile (Gerente/Caixa) stays a simple page choice stored in `sessionStorage` unless the group decides otherwise.

## Packages
`<base>.dominio.<subdominio>.<agregado>` for domain (lesson 5), e.g. `dev.grupo.app.dominio.acervo.exemplar`.
Outer modules mirror it: `<base>.aplicacao.<subdominio>`, `<base>.infraestrutura.persistencia.jpa`, `<base>.apresentacao...`.

## Persistence (JPA) — see DP-11
Default proposal: separate JPA classes (`ExemplarJpa`) + mapper to domain objects, so the domain keeps final fields and no empty constructors (lesson 5 rules).
Dev DB: H2 (inferred). Production-like DB: see DP-20.

## Design patterns — natural fits in this architecture (choose ≥4, record in `requirements.md`)
| Pattern | Natural place | Lesson support |
|---------|---------------|----------------|
| Observer | Domain events: entity returns event, service posts to `EventoBarramento`, listeners react | Lesson 5 (already used) |
| Strategy | Swappable domain policy behind an interface (e.g. `TabelaIrpf` per year; loan period; pricing) | Lesson 4 (IRPF) |
| Template Method | Abstract class fixing an algorithm's steps, subclasses fill steps (e.g. base BDD step class, base use case with validate→execute→publish) | (inferred) |
| Decorator | Wrap a repository/service with the same interface adding behavior (logging, cache, audit) | (inferred) |
| Proxy | Same interface controlling access (authorization, lazy load, cache) to a repository/service | (inferred) |
| Iterator | Aggregate exposing traversal of an internal structure (e.g. category tree) without exposing it | (inferred) |
Rule: a pattern counts only if it solves a real need in a feature. Name the classes after the pattern role in a comment (`// Pattern: Decorator`) and list it in `requirements.md`.

## Testing per layer
| Layer | Tests |
|-------|-------|
| dominio | JUnit unit tests (VOs, entities, Mockito where collaborators exist) + Cucumber BDD with in-memory repository |
| infraestrutura | integration tests with H2 (inferred) |
| apresentacao-backend | controller tests optional (inferred) |
| apresentacao-frontend | manual check against the prototype |
