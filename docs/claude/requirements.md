# Project requirements (grading checklist)

Source: professor's slide "Trabalho em grupo". Tick items as they are delivered. `[?]` = needs clarification (see `decisions.md`).

## Scope
- [ ] Web system that stores data in a **relational database**
- [ ] Group of 4–6 members; each member delivers ONE of:
  - 2 high-complexity features, or
  - 1 medium + 2 low, or
  - 4 low
- [ ] Every feature is **complete** (end to end: screen → application → domain → database) and **not read-only** (it must create, change or remove data)

## Repository
- [ ] All artifacts (code, docs, models) on GitHub, public OR private with access for `@profsauloaraujo`
- [ ] Java. Suggested: Spring Boot, JPA, Angular or Vaadin

## Artifacts
| # | Artifact | Location | Who makes it | Done |
|---|----------|----------|--------------|------|
| A1 | Domain description using the ubiquitous language | `docs/dominio.md` | Claude drafts, group reviews | [ ] |
| A2 | User story map | `docs/mapa-historias.pdf` (official map; old `mapa-historias.html` deleted) | Group | [x] |
| A3 | High-fidelity prototypes | `docs/prototipos/` (Figma export/link) | Group (outside Claude) | [ ] |
| A4 | Subdomain model(s) in Context Mapper | `model/*.cml` | Claude | [ ] |
| A5 | BDD test scenarios | `**/src/test/resources/**/*.feature` | Claude, examples from group | [ ] |
| A6 | Cucumber automation of the scenarios | `**/src/test/java/**` | Claude | [ ] |

## Architecture
- [ ] DDD levels adopted and visible:
  - **Preliminary** → `docs/dominio.md` (domain description, glossary) [?] exact meaning confirmed by a lesson
  - **Strategic** → subdomains (core/support/generic) + ContextMap in `model/*.cml`
  - **Tactical** → aggregates, entities, VOs, services, repositories, events in `model/*.cml`
  - **Operational** → domain code mirroring the CML (lesson 5)
- [ ] Clean architecture (dependency rule, see `architecture.md`)
- [ ] **4 or more** of: Iterator, Decorator, Observer, Proxy, Strategy, Template Method — each one documented in the table below
- [ ] Persistence layer with object-relational mapping (JPA)
- [ ] Web presentation layer

## Design patterns used
| Pattern | Class(es) | Feature | Why it fits |
|---------|-----------|---------|-------------|
| Observer | `EventoBarramento`, `EventoObservador` (`dominio-compartilhado`), `EventoBarramentoImpl` (infra); publishers `VendaServico`, `RecallServico`, `DevolucaoDeClienteServico`, `DevolucaoAoCdServico` (Tomás); observer `LoteServicoAplicacao` with `adicionar(this::tratarX)` (Luís) | PDV, Gerenciar Recall, Devoluções (Tomás) → Gerenciar Lotes (Luís) | Vendas, Recall and Devoluções change stock without knowing `Lote`: they publish an event and Rastreabilidade reacts (sale write-off, quarantine, discard, DC return, back to stock); new subscribers don't change the publisher |
| Strategy | _William, to do_ | | |
| Template Method | `MovimentacaoDeLote` (abstract, `final aplicar(Lote)`) + `AjusteDeInventario`, `BaixaPorPerda`, `BaixaPorVenda`, `BaixaPorDevolucaoAoCd`, `RetornoDeCliente`, `Descarte` (`dominio-rastreabilidade`, `lote`) | Controle de Inventário (Luís); event reactions reuse it | Every inventory movement follows the same fixed skeleton (validate → change quantity → record itself in the lot); subclasses only supply `validar` and `novaQuantidade`, so no movement can skip validation or the record |
| Iterator | `OrdemDeSaida` (Iterable) + `OrdemDeSaidaIterator` (`dominio-rastreabilidade`, `lote`) | Gerenciar Lotes (Luís): `GET backend/lote/ordem-de-saida`; PDV and Recall via `LoteParaVendaAdaptador`, `LoteDoSkuAdaptador` | Hides the FEFO ordering and the internal array of available lots; clients (app service, adapters, BDD) only use for-each |
| Decorator / Proxy | _William, to do (`Preco`)_ | | |

## Features
| Member | Feature | Complexity | Writes data? | CML | .feature | Domain | JPA | Web | Pattern |
|--------|---------|------------|--------------|-----|----------|--------|-----|-----|---------|
| Luís | Gerenciar Lotes — DONE | Medium | Yes (`POST backend/lote/registrar`) | [x] | [x] `gerenciar_lotes.feature` (13 scenarios) | [x] | [x] `V100__LOTE.sql` | [x] `lotes.html` | Iterator |
| Luís | Controle de Inventário — DONE | Low | Yes (`POST backend/lote/{id}/ajustar-quantidade`, `{id}/baixar-por-perda`) | [x] | [x] `controle_de_inventario.feature` (10 scenarios) | [x] | [x] `V101__MOVIMENTACAO_LOTE.sql` | [x] `lotes.html` (detail) | Template Method |
| Luís | Gerenciar Produtos — DONE | Low | Yes (`POST backend/sku/cadastrar`, `{id}/salvar`, `{id}/inativar`, `{id}/reativar`) | [x] | [x] `gerenciar_produtos.feature` (12 scenarios / 22 examples) | [x] | [x] `V102__CATEGORIA.sql`, `V103__SKU.sql` | [x] `produtos.html` | — (none of the group's 4) |
| Luís + Tomás | Integração Lote ↔ Vendas/Recall/Devoluções (D81–D84) — DONE | — | Yes (events change stock and situação) | [x] INV-LOTE-13..17 | [x] `situacao_do_lote.feature` (12 scenarios); `IntegracaoDoLoteTest` (3) | [x] | [x] `V104__SITUACAO_LOTE.sql` | [x] `lotes.html` (situação, movements) | Observer, Template Method, Iterator |
| | | | | | | | | | |
