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
- D14 [DONE] Which ≥4 design patterns, in which features — Luís: Iterator (OrdemDeSaida, Gerenciar Lotes) and Template Method (MovimentacaoDeLote, Controle de Inventário); William: Strategy, Decorator, Observer (Luís, 2026-12-08; decisoes D56)
- D15 [DONE] `aplicacao` module — commands: controller → `XServicoAplicacao` (`@Transactional`) → domain service; queries: `XServicoAplicacao` → `XRepositorioAplicacao` with `XResumo` projections (L11/L12; Luís, 2026-12-08, replaces "writes call domain services directly"; decisoes D55)

## Open — conflicts between lesson rules and lesson code (ask once, apply everywhere)
- D16 [DONE] Entity ID — always given at construction (`notNull(id, ...)`); services generate IDs (Luís, 2026-12-08; decisoes D48)
- D17 [DONE] Time — inject `java.time.Clock` (services/entities receive it); tests fix it at 2026-11-18 (Luís, 2026-12-08; decisoes D49)
- D18 [DONE] Rejection assertions — assert exception type + exact message (Luís, 2026-12-08; decisoes D50)
- D19 [DONE] Missing aggregate — repository `obter` returns `Optional`; service rejects with a domain message (Luís, 2026-12-08; decisoes D51)
- D20 [DONE] No pass-through services: services only for real domain behavior (Luís, 2026-12-08; decisoes D52). Scope: bans *domain* services that only mirror a repository; *application* services (`XServicoAplicacao`) are required by the lessons (L11) and are not pass-through in this sense (clarified 2026-12-08)
- D21 [DONE] Test doubles — Mockito (Luís, 2026-12-08; decisoes D53)
- D22 [DONE] JPA — separate `<X>Jpa` classes + mapper in `infraestrutura`; domain keeps final fields, no empty constructors (Luís, 2026-12-08; decisoes D54)
- D23 [DONE] External integrations — only GTIN check digit validated; CCG, NF-e XML, GS1 behind interfaces with simple impl (Luís, 2026-12-08; decisoes D42)
- D24 [DONE] Lote quantity ownership — Rastreabilidade; Estoque context absorbed, saldo = sum of active lots (Luís, 2026-12-08; decisoes D35)
- D25 [DONE] Source of truth for the domain — `docs/dominio.md` (NEW model, everything from the CD). Its open items P1–P10 are decisions too: ask before relying on any of them
- D26 [DONE] Design patterns — proposal in `docs/dominio.md` §7 (Observer, Strategy, Decorator, Iterator, Template Method); owners confirmed — covered by D14 (2026-12-08)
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
- D40 [DONE] Lot reads — `backend/lote/pesquisa` = `LoteResumo` projection with JPQL `CASE` on `:hoje` (situação rule repeated once, read side only); `backend/lote/ordem-de-saida` = app → domain `OrdemDeSaida` (Iterator) → `LoteResumo` list (Luís, 2026-12-08; decisoes D69)
- D41 [DONE] Situação do lote — quantidade 0 → ESGOTADO (wins over VENCIDO); validade < hoje → VENCIDO; validade == hoje → ATIVO; registration accepts validade == hoje (Luís, 2026-12-08; decisoes D70)
- D42 [DONE] Lot number unique per SKU — "Já existe um lote com este número para o SKU" + SQL UNIQUE(NUMERO, SKU_ID) (Luís, 2026-12-08; decisoes D71)
- D43 [DONE] FEFO tie (same validade) → ascending lot number (Luís, 2026-12-08; decisoes D72)
- D44 [DONE] Flyway migration numbers per member: Luís uses V100–V199 (group convention); Lote migration is `V100__LOTE.sql` (Luís, 2026-12-08; decisoes D73)
- D45 [DONE] P1a — Relatórios and Auditoria read-only; Autenticação e Perfis writes (manager registers, edits, resets password, deactivates/reactivates users) (Tomás, 2026-12-08; decisoes D57)
- D46 [DONE] Login — simple: PBKDF2 hash + salt, min 6 chars; profile in sessionStorage only drives menu/pages (API not protected); first manager seeded from `acesso.properties` when DB has no users; at least one active manager (Tomás, 2026-12-08; decisoes D58)
- D47 [DONE] P2c — Recall only picks DestinoFinal; Devolução ao CD issues the guia on send and publishes `DevolucaoAoCdEnviada`; Rastreabilidade (Luís) observes and changes the lot (Tomás, 2026-12-08; decisoes D59)
- D48 [DONE] SituacaoLote confirmed for Tomás's flows: recall → EM_QUARENTENA; DESTRUICAO → DESCARTADO; DC return sent → stock down, DEVOLVIDO at zero; customer return RETORNAR_AO_ESTOQUE adds back (Tomás, 2026-12-08; decisoes D60) — closes D30
- D49 [DONE] P6/P7 — `SellOutRegistrado(venda, itens[sku, lote, quantidade], ocorreuEm)` on closing the sale; term "Venda" (Tomás, 2026-12-08; decisoes D61)
- D50 [DONE] Tomás's events live in `dominio-compartilhado`: SellOutRegistrado, RecallRegistrado(recall, sku, lotes, ocorreuEm), RecallEncerrado(recall, lotes, destinoFinal, ocorreuEm), DevolucaoDeClienteDestinada, DevolucaoAoCdEnviada; DestinoFinal, DestinacaoDevolucao, VendaId, UsuarioId shared too; recall number as String (Tomás, 2026-12-08; decisoes D62)
- D51 [DONE] P9c — payment methods per D24; customer return window 7 days; destinations RETORNAR_AO_ESTOQUE/AVARIA; reasons DEFEITO/ARREPENDIMENTO; qty ≤ sold − already returned for that lot; only completed sales (Tomás, 2026-12-08; decisoes D63)
- D52 [DONE] Recall — origin ANVISA/FABRICANTE; EtapaRecall EM_QUARENTENA → RECOLHENDO → ENCERRADO; id = notice number; one TarefaDeRecolhimento per lot; closing needs all collected + destination (Tomás, 2026-12-08; decisoes D64)
- D53 [DONE] Venda — ABERTA/CONCLUIDA/CANCELADA; `operador: UsuarioId`; quantity split across lots by FEFO; item keeps `precoFinal` from port `ConsultaDePrecoFinal`; closing needs ≥1 item + payment and issues the Cupom (Tomás, 2026-12-08; decisoes D65)
- D54 [DONE] Devolução ao CD — ABERTA → ENVIADA_AO_CD → CONCLUIDA; only quarantined lots; qty ≤ lot; a lot in at most one open DC return; guia `GD-<id>` (Tomás, 2026-12-08; decisoes D66)
- D55 [DONE, provisional] In-memory adapters in `infraestrutura/.../provisorio/` (CatalogoEmMemoria, LotesEmMemoria, AuditoriaEmMemoria) until Luís/William deliver; delete the class to switch to the real one (Tomás, 2026-12-08; decisoes D67)
- D56 [DONE] Shared infra: `EventoBarramentoImpl` + `InfraestruturaConfiguracao` (`@AutoConfigurationPackage`); Tomás's Flyway range V300–V399; Tomás's application services without `@Transactional` until `aplicacao/pom.xml` gets spring-tx (Tomás, 2026-12-08; decisoes D68)
- D57 [DONE] Spring wiring — one `@Configuration` per context in `apresentacao.<contexto>` (Recall beans in `RastreabilidadeConfiguracao`, controller in `apresentacao.rastreabilidade.recall`); single `Clock` bean from `ConfiguracaoGeral` injected everywhere (D17); JPA found only via `InfraestruturaConfiguracao`, `JpaConfiguracao` deleted (Luís, 2026-12-08; decisoes D80)
- D58 [DONE] Inventory movements — `MovimentacaoDeLote` stores tipo + quantidade + motivo (baixa only), recorded in the Lote in order (`MOVIMENTACAO_LOTE`, V101); baixa ≤ 0 rejected "A quantidade da baixa deve ser maior que zero"; lot detail lists movements (Luís, 2026-12-08; decisoes D74)
- D59 [DONE] GTIN — GTIN-8/12/13/14, digits only, GS1 check digit; `SkuId.valor` = GTIN (like Livro/Isbn); GTIN fixed after cadastro; messages as in `gerenciar_produtos.feature` (Luís, 2026-12-08; decisoes D75)
- D60 [DONE] NCM required, 8 digits; CEST optional, 7 digits if present; digits only (Luís, 2026-12-08; decisoes D76)
- D61 [DONE] Inactive SKU — not editable ("SKU inativo não pode ser editado"); inativar twice rejected ("O SKU já está inativo"); `reativar` command + endpoint ("O SKU já está ativo") (Luís, 2026-12-08; decisoes D77)
- D62 [DONE] Tags — `Sku` keeps `List<TagId>` without existence check; `TagId` in `dominio.catalogo.tag` (William adds Tag there) (Luís, 2026-12-08; decisoes D78)
- D63 [DONE] Categorias — fixed list in `V102__CATEGORIA.sql`: LATICINIOS, GRAOS, CONGELADOS, HORTIFRUTI, LIMPEZA, BEBIDAS (Luís, 2026-12-08; decisoes D79)
- D64 [DONE] Lote ↔ Tomás integration — adapters in `aplicacao` (`LoteParaVendaAdaptador`/`LoteDoSkuAdaptador` over `OrdemDeSaida`, `LoteParaDevolucaoAdaptador` over new `LoteRepositorio.pesquisarEmQuarentena`, `SkuParaVendaAdaptador` with `SkuId` = GTIN); `LotesEmMemoria` + SKU part of `CatalogoEmMemoria` deleted; price stays provisional (`PrecoFinalProvisorio` = `Sku.precoDeVenda`) for William. Lote stores `situacaoRegistrada` (V104) and reacts per D60: recall → quarantine; DESTRUICAO → qty 0 + DESCARTADO; DEVOLUCAO_AO_CD → stays quarantined until DC send; DC send → write-off, DEVOLVIDO at zero; RETORNAR_AO_ESTOQUE → back to the lot, AVARIA → nothing. `ativo` renamed `disponivelParaVenda` (Luís, 2026-12-08; decisoes D81) — partly replaces D55
- D65 [DONE] Event reactions recorded as movements (Template Method subclasses): VENDA, DEVOLUCAO_AO_CD, RETORNO_DE_CLIENTE, DESCARTE (Luís, 2026-12-08; decisoes D82)
- D66 [DONE] Transactions — Lote observers run in the publisher's transaction (sync bus, `this::` bypasses Spring's proxy), so Tomás's Venda/Recall/Devolucoes command methods got Spring's `@Transactional` (Luís, 2026-12-08; decisoes D83) — replaces the "no @Transactional" part of D56
- D67 [DONE] One `Gtin` in `dominio-compartilhado` (GS1 check digit) for Catálogo and PDV; Vendas copy deleted; sample GTINs fixed (Luís, 2026-12-08; decisoes D84)
- D68 [DONE] Lot registration requires an existing ATIVO SKU ("SKU não encontrado" / "SKU inativo"): `LoteServicoAplicacao` checks port `ConsultaDeSkuExistente` (aplicacao), implemented in infraestrutura over `SkuRepositorio` (INV-LOTE-18) (Luís, 2026-12-09; decisoes D85)
- D69 [DONE] Tags — id = name (same `TagId` the SKU keeps), immutable; edit changes description only; name `[A-Z0-9_]{1,30}`, unique; base tags PERECIVEL, ALTO_GIRO in V200; base tag not editable/deletable; tag used by a SKU not deletable (William, 2026-12-09; decisoes D86–D88)
- D70 [DONE] Promoções — teto 50% (`TetoDeDesconto`); alvo SKU/LOTE; ≤1 active promo per alvo with overlapping vigência; ATIVA/ENCERRADA; old `features/promocoes.feature` (LoteTag model) deleted and rewritten as `promocao/gerenciar_promocoes.feature` (William, 2026-12-09; decisoes D89–D90)
- D71 [DONE] Decorator `Preco` → `PrecoBase` → SKU promo → lot promo, HALF_UP to cents per layer; `PrecoFinalAdaptador` implements `ConsultaDePrecoFinal`; `PrecoFinalProvisorio` deleted (William, 2026-12-09; decisoes D91, D95)
- D72 [DONE] Motor EDR — fixed-field conditions (TAG / ESTOQUE_DISPONIVEL / DIAS_PARA_VENCER, AND); Strategy consequences NotificarGerente, SugerirPromocao, CriarSugestaoDeReposicao (all write a `Notificacao`); `POST backend/regra-edr/{id}/testar` uses the strategy's `descrever` without executing; SellOutRegistrado observer evaluates active rules and records `ExecucaoDeRegra`; `AuditoriaEmMemoria` deleted (William, 2026-12-09; decisoes D92–D95)
- D73 [DONE] P11 — group stays at 3 members (William, Luís, Tomás) (Luís, 2026-12-09; decisoes D96)
