# 2026-12-08 — Claude Code (Opus 5.5): Gerenciar Lotes de ponta a ponta

Pedido (Luís): implementar "Gerenciar Lotes" (escopo P2a de `docs/dominio.md`): cadastro manual do lote (SKU, número,
validade, quantidade), listagem dos lotes ativos do SKU em ordem FEFO, situação ATIVO/VENCIDO/ESGOTADO calculada com o
`Clock` injetado (data de referência 18/11/2026). Padrão Iterator em `OrdemDeSaida`.

## Perguntas feitas pela IA e respostas de Luís (registradas em docs/decisoes.md D69–D72)
- Como a listagem obtém a situação? → duas leituras: projeção `LoteResumo` (JPQL com `CASE`) e ordem de saída pelo domínio (Iterator).
- Validade igual a hoje → ATIVO; quantidade 0 → ESGOTADO mesmo se vencido.
- Número repetido no mesmo SKU → recusado ("Já existe um lote com este número para o SKU").
- Empate de validade na FEFO → menor número primeiro.
- Os cenários do `.feature` foram mostrados a Luís antes da automação e aprovados ("ok").

## O que foi feito
1. CML (`modelagem/lotetag.cml`): invariantes INV-LOTE-6..9, situação calculada, `LoteServico`, `OrdemDeSaida` com `List<@Lote>`.
2. `gerenciar_lotes.feature` (13 cenários) no pacote `rastreabilidade/lote`; o antigo `features/lotes.feature` (obsoleto) foi apagado. RED confirmado.
3. Domínio: `Lote`, `SituacaoLote`, `LoteRepositorio`, `LoteServico`, `OrdemDeSaida` + `OrdemDeSaidaIterator` (`// Pattern: Iterator`); passos Cucumber com repositório em memória. GREEN.
4. Infra: `LoteJpa.java` (entidade, Spring Data, `LoteRepositorioImpl`), `JpaMapeador`, `JpaConfiguracao`, `V100__LOTE.sql`; propriedades `jakarta.persistence.schema-generation.*`.
5. Aplicação: `LoteResumo`, `LoteRepositorioAplicacao`, `LoteServicoAplicacao` (`@Transactional registrar`).
6. REST: `LoteControlador` (`backend/lote`: `pesquisa`, `ordem-de-saida`, `criacao`, `registrar`), `LoteFormulario`, `BackendMapeador`, beans em `BackendAplicacao`; teste de integração `LoteControladorTest`.
7. Tela `lotes.html` + `js/lotes.js` (visões p07/p08 do protótipo).

Verificação: `mvnw test` verde no projeto todo; aplicação empacotada executada e endpoints/tela conferidos.
