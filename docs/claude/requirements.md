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
| A1 | Domain description using the ubiquitous language | `docs/dominio.md` | Claude drafts, group reviews | [x] |
| A2 | User story map | `docs/mapa-historias.pdf` (official map; old `mapa-historias.html` deleted) | Group | [x] |
| A3 | High-fidelity prototypes | `docs/prototipos/` (Figma export/link) | Group (outside Claude) | [ ] |
| A4 | Subdomain model(s) in Context Mapper | `modelagem/lotetag.cml` | Claude | [ ] Comercial and Motor EDR sections out of date (William) |
| A5 | BDD test scenarios | `**/src/test/resources/**/*.feature` | Claude, examples from group | [x] |
| A6 | Cucumber automation of the scenarios | `**/src/test/java/**` | Claude | [x] `mvnw.cmd test` green, 0 skipped (2026-12-09) |

## Architecture
- [ ] DDD levels adopted and visible:
  - **Preliminary** → `docs/dominio.md` (domain description, glossary) [?] exact meaning confirmed by a lesson
  - **Strategic** → subdomains (core/support/generic) + ContextMap in `modelagem/lotetag.cml`
  - **Tactical** → aggregates, entities, VOs, services, repositories, events in `modelagem/lotetag.cml`
  - **Operational** → domain code mirroring the CML (lesson 5)
- [ ] Clean architecture (dependency rule, see `architecture.md`)
- [x] **4 or more** of: Iterator, Decorator, Observer, Proxy, Strategy, Template Method — each one documented in the table below
- [ ] Persistence layer with object-relational mapping (JPA)
- [ ] Web presentation layer

## Design patterns used
| Pattern | Class(es) | Feature | Why it fits |
|---------|-----------|---------|-------------|
| Observer | `EventoBarramento`, `EventoObservador` (`dominio-compartilhado`), `EventoBarramentoImpl` (infra); publishers `VendaServico`, `RecallServico`, `DevolucaoDeClienteServico`, `DevolucaoAoCdServico` (Tomás); observer `LoteServicoAplicacao` with `adicionar(this::tratarX)` (Luís) | PDV, Gerenciar Recall, Devoluções (Tomás) → Gerenciar Lotes (Luís) | Vendas, Recall and Devoluções change stock without knowing `Lote`: they publish an event and Rastreabilidade reacts (sale write-off, quarantine, discard, DC return, back to stock); new subscribers don't change the publisher |
| Strategy | `Consequencia` (interface) + `NotificarGerente`, `SugerirPromocao`, `CriarSugestaoDeReposicao` (base `ConsequenciaComNotificacao`); context `RegraEdrServico` picks the strategy by `TipoConsequencia` (`dominio-motor-edr`, `regra`) | Motor EDR / Regras (William): `POST backend/regra-edr/{id}/testar` (`descrever`, no execution) and the `SellOutRegistrado` observer in `RegraEdrServicoAplicacao` (`executar`) | Each consequence is a separate algorithm behind one interface; the engine evaluates trigger and conditions the same way and swaps only the action, so a new consequence is one new class |
| Template Method | `MovimentacaoDeLote` (abstract, `final aplicar(Lote)`) + `AjusteDeInventario`, `BaixaPorPerda`, `BaixaPorVenda`, `BaixaPorDevolucaoAoCd`, `RetornoDeCliente`, `Descarte` (`dominio-rastreabilidade`, `lote`) | Controle de Inventário (Luís); event reactions reuse it | Every inventory movement follows the same fixed skeleton (validate → change quantity → record itself in the lot); subclasses only supply `validar` and `novaQuantidade`, so no movement can skip validation or the record |
| Iterator | `OrdemDeSaida` (Iterable) + `OrdemDeSaidaIterator` (`dominio-rastreabilidade`, `lote`) | Gerenciar Lotes (Luís): `GET backend/lote/ordem-de-saida`; PDV and Recall via `LoteParaVendaAdaptador`, `LoteDoSkuAdaptador` | Hides the FEFO ordering and the internal array of available lots; clients (app service, adapters, BDD) only use for-each |
| Decorator | `Preco` (interface) → `PrecoBase` (SKU's `precoDeVenda` via port `ConsultaDePrecoDeVenda`) → `PrecoComPromocao` (wraps a `Preco`, applies one promotion); assembled by `PrecoServico.precoFinal(sku, lote, dia)` (`dominio-comercial`, `preco`); `PrecoFinalAdaptador` (aplicacao) answers the PDV's `ConsultaDePrecoFinal` | Gerenciar Promoções (William) → PDV (Tomás): `GET backend/promocao/preco-final`, sale items | Discounts stack in layers (SKU promo, then lot promo, HALF_UP to cents each layer, D91) without subclasses for each combination; the PDV only sees `Preco` |

## Features
| Member | Feature | Complexity | Writes data? | CML | .feature | Domain | JPA | Web | Pattern |
|--------|---------|------------|--------------|-----|----------|--------|-----|-----|---------|
| Luís | Gerenciar Lotes — DONE | Medium | Yes (`POST backend/lote/registrar`) | [x] | [x] `gerenciar_lotes.feature` (13 scenarios) | [x] | [x] `V100__LOTE.sql` | [x] `lotes.html` | Iterator |
| Luís | Controle de Inventário — DONE | Low | Yes (`POST backend/lote/{id}/ajustar-quantidade`, `{id}/baixar-por-perda`) | [x] | [x] `controle_de_inventario.feature` (10 scenarios) | [x] | [x] `V101__MOVIMENTACAO_LOTE.sql` | [x] `lotes.html` (detail) | Template Method |
| Luís | Gerenciar Produtos — DONE | Low | Yes (`POST backend/sku/cadastrar`, `{id}/salvar`, `{id}/inativar`, `{id}/reativar`) | [x] | [x] `gerenciar_produtos.feature` (12 scenarios / 22 examples) | [x] | [x] `V102__CATEGORIA.sql`, `V103__SKU.sql` | [x] `produtos.html` | — (none of the group's 4) |
| Luís + Tomás | Integração Lote ↔ Vendas/Recall/Devoluções (D81–D84) — DONE | — | Yes (events change stock and situação) | [x] INV-LOTE-13..17 | [x] `situacao_do_lote.feature` (12 scenarios); `IntegracaoDoLoteTest` (3) | [x] | [x] `V104__SITUACAO_LOTE.sql` | [x] `lotes.html` (situação, movements) | Observer, Template Method, Iterator |
| William | Gerenciar Tags — DONE | Low | Yes (`POST backend/tag/criacao`, `{id}/salvar`, `{id}/apagar`) | [ ] CML out of date | [x] `gerenciar_tags.feature` (10 scenarios) | [x] | [x] `V200__TAG.sql` | [x] `tags.html` | — |
| William | Gerenciar Promoções — DONE | Low | Yes (`POST backend/promocao/criacao`, `{id}/salvar`, `{id}/encerrar`) | [ ] CML out of date | [x] `gerenciar_promocoes.feature` (19 scenarios/examples) | [x] | [x] `V201__PROMOCAO.sql` | [x] `promocoes.html` | Decorator |
| William | Motor EDR / Regras — DONE | Medium | Yes (`POST backend/regra-edr/criacao`, `{id}/salvar`, `{id}/ativar`, `{id}/desativar`, `{id}/testar`) | [ ] CML out of date | [x] `gerenciar_regras.feature` (16 scenarios/examples) | [x] | [x] `V202__MOTOR_EDR.sql` | [x] `regras.html` | Strategy (+ Observer of `SellOutRegistrado`) |
| Tomás | PDV Frente de Caixa | High | Yes (`POST backend/venda/abertura`, `{id}/item`, `{id}/fechamento`, `{id}/cancelamento`) | [x] | [x] `vendas.feature` | [x] | [x] `V300__vendas.sql` | [x] `pdv.html` | Observer (publishes `SellOutRegistrado`) |
| Tomás | Devoluções de Cliente (B2C) | Medium | Yes (`POST backend/devolucao-de-cliente/criacao`, `{id}/destinacao`) | [x] | [x] `devolucoes-de-cliente.feature` | [x] | [x] `V301__devolucoes.sql` | [x] `devolucoes-cliente.html` | Observer (publishes `DevolucaoDeClienteDestinada`) |
| Tomás | Gerenciar Recall | Low | Yes (`POST backend/recall/criacao`, `{id}/recolhimento`, `{id}/destino`, `{id}/encerramento`) | [x] | [x] `recall.feature` | [x] | [x] `V302__recall.sql` | [x] `recall.html` | Observer (publishes `RecallRegistrado`, `RecallEncerrado`) |
| Tomás | Devoluções ao CD (B2B) | Low | Yes (`POST backend/devolucao-ao-cd/criacao`, `{id}/envio`, `{id}/conclusao`) | [x] | [x] `devolucoes-ao-cd.feature` | [x] | [x] `V301__devolucoes.sql` | [x] `devolucoes-cd.html` | Observer (publishes `DevolucaoAoCdEnviada`) |
| Tomás | Autenticação e Perfis | Low | Yes (`POST backend/usuario/criacao`, `{id}/salvar`, `{id}/senha`, `{id}/inativacao`, `{id}/reativacao`) | [x] | [x] `autenticacao-e-perfis.feature` | [x] | [x] `V303__acesso.sql` | [x] `perfis.html`, `index.html` | — |
| Tomás | Auditoria do EDR, Consultar Relatórios | Read-only (outside the quota, P1a) | No | — | — | — | — | [x] `auditoria.html`, `relatorios.html` | — |
