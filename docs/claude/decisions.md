# Decisions

Format: `D<n> [OPEN|DONE] topic — answer (source)`. OPEN = ask the user before acting on it. When answered, change to DONE and write the answer + date.

## Decided by the lessons (follow without asking)
- D1 [DONE] Validation — `org.apache.commons.lang3.Validate` (`notNull`, `isTrue`) with Portuguese messages (L5)
- D2 [DONE] Modules — Maven multi-module: one per bounded context + `dominio-compartilhado` + `pai`; one package per aggregate (L5)
- D3 [DONE] Events — entity behavior returns an event; domain service posts it to `EventoBarramento` (L5) = Observer pattern
- D4 [DONE] Cross-aggregate rules — domain service checks domain state via repository queries (L5)
- D5 [DONE] Gherkin — `# language: pt` (Funcionalidade/Cenário/Dado/Quando/Então): group's 59 existing scenarios use it; professor's examples use English keywords, both run on Cucumber
- D6 [DONE] BDD wiring — in-memory `Repositorio` in `src/test` implementing all repo interfaces; base step class builds services and implements `EventoBarramento` (L5)
- D7 [DONE] Identifiers — domain terms in Portuguese in code (L3–L5)
- D8 [DONE] Money — `BigDecimal`, never `double`; `setScale` always with a `RoundingMode` (L4 example bug)
- D9 [DONE] Many-to-one navigation by default; inverse navigation via repository query (L3)

## Open — project
- D10 [DONE] Domain — Supermercado Cooperado (EDR); contexts in `projeto.md`
- D11 [DONE] Web — static HTML/CSS/JS pages split from the prototype, served by Spring Boot, calling the REST API (no Angular). See `architecture.md` > Web layer
- D12 [DONE] I am Pessoa 2: quota = Lotes (M) + Produtos (B) + Inventário (B); extras in `projeto.md` (`dominio.md` §8)
- D13 [DONE] Database — H2 file mode + Flyway now (no Docker on Luís's machine); PostgreSQL profile optional later. Java 21, Maven Wrapper
- D14 [OPEN] Which ≥4 design patterns, in which features
- D15 [DONE] `aplicacao` module = read side (Resumo projections), writes call domain services directly (professor's repo)

## Open — conflicts between lesson rules and lesson code (ask once, apply everywhere)
- D16 [OPEN] Entity ID — always given at construction (L3 rule "identity immutable") vs constructor without ID, assigned by persistence (L5 code `id = null`)
- D17 [OPEN] Time/constants in entities — `LocalDate.now()` + constant inside entity (L5 code) vs date passed by service / injected `Clock`
- D18 [OPEN] Rejection assertions in BDD — exact message vs only `assertNotNull(excecao)` (L5 code)
- D19 [OPEN] Missing aggregate on `obter` — `Optional.get()` / `NoSuchElementException` (L5) vs `Optional` return + domain message
- D20 [OPEN] Thin services that only mirror the repository — allowed (L3 exercise) vs only real domain behavior (L3 rule)
- D21 [OPEN] Test doubles — hand-written stubs (L4 code) vs Mockito (L4 slide + pom)
- D22 [OPEN] JPA vs domain purity — separate JPA classes + mapper vs JPA annotations on domain classes with protected empty constructor (conflicts with L5 "avoid empty constructors")
- D23 [DONE] External integrations — only GTIN check digit validated; CCG, NF-e XML, GS1 behind interfaces with simple impl (Luís, 2026-12-08; decisoes D42)
- D24 [DONE] Lote quantity ownership — Rastreabilidade; Estoque context absorbed, saldo = sum of active lots (Luís, 2026-12-08; decisoes D35)
- D25 [DONE] Source of truth for the domain — `docs/dominio.md` (NEW model, everything from the CD). Its open items P1–P10 are decisions too: ask before relying on any of them
- D26 [OPEN] Design patterns — proposal in `docs/dominio.md` §7 (Observer, Strategy, Decorator, Iterator, Template Method); confirm owners
- D27 [DONE] Old LoteTag docs removed/marked obsolete; dominio.md is the only domain source (2026-12-08; decisoes D33)
- D28 [DONE] Subdomain types — core: Motor EDR, Rastreabilidade; supporting: Reposição, Comercial, Catálogo, Devoluções; generic: Vendas, Acesso (2026-12-08; decisoes D34)
- D29 [DONE] Validade próxima N = 7 days (2026-12-08; decisoes D36)
- D30 [DONE, provisional] SituacaoLote = ATIVO, EM_QUARENTENA, ESGOTADO, VENCIDO, DEVOLVIDO, DESCARTADO; Tomás to confirm (2026-12-08; decisoes D37)
- D31 [DONE] MotivoPerda = AVARIA, QUEBRA, FURTO, VENCIMENTO (2026-12-08; decisoes D38)
- D32 [DONE] Dashboard is read-only, not in quota (2026-12-08; decisoes D39)
- D33 [DONE] P2a overlaps: XML/GS1 → Recebimento de Carga; ajuste/baixa → Inventário; alerta → Dashboard + ValidadeProxima; Lotes = cadastro manual, FEFO, listagem (2026-12-08; decisoes D40)
- D34 [DONE] Categorias = fixed list via SQL migration, no feature (2026-12-08; decisoes D41)
- D35 [OPEN] Giro diário period and Sugestão de Reposição formula — TODO, Reposição not in quota (decisoes D43)
- D36 [DONE] Inventory adjustment and loss write-off are Lote behaviors (`ajustarQuantidade`, `baixarPorPerda`), not separate aggregates (Luís, 2026-12-08; decisoes D44)
- D37 [DONE] `precoDeVenda` on `Sku` (Catálogo); Comercial reads it by SkuId — overrides dominio.md §4.1 context column (Luís, 2026-12-08; decisoes D45)
- D38 [DONE] Event fields ValidadeProxima(lote, sku, validade), EstoqueBaixo(sku, saldo), StatusDoLoteAlterado(lote, anterior, nova, alteradoEm); UnidadeDeMedida = UN, KG, L (Luís, 2026-12-08; decisoes D46)
- D39 [DONE] Unimplemented `.feature` files stay in the owning module's `src/test/resources/features/` (outside the runner's package) so the build stays green; in the feature's session, rewrite it and move it to `src/test/resources/br/edu/cesar/supermercado/dominio/<ctx>/` to confirm RED (Luís, 2026-12-08; decisoes D47)
