# 2026-12-08 — Claude Code (Opus 5.5): integração do Lote com Vendas, Recall e Devoluções + documentação final

Pedido (Luís): (1) implementar as portas do Tomás sobre os repositórios reais de Lote e SKU e apagar os provisórios;
(2) unificar o `Gtin`; (3) observadores do Lote para os eventos do Tomás (D60/D62), com os comportamentos que faltavam
no CML e cenários; (4–5) seção "Padrões de projeto" no README e `docs/padroes.md` reescrito a partir do código;
(6) mapa de histórias oficial em PDF; (7) checklist, decisões e este registro. Antes, a IA fez uma revisão só de
leitura do trabalho do Tomás (cota completa; faltavam `@Transactional` e a integração com o Lote real).

## Perguntas feitas pela IA e respostas de Luís (docs/decisoes.md D81–D84)
- Recall encerrado com DEVOLUCAO_AO_CD: o pedido dizia "DEVOLVIDO", mas D60, D47 e o teste do Tomás exigem o lote em
  quarentena até a devolução ao CD ser enviada. → seguir D60 (continua em quarentena; DESTRUICAO descarta).
- As reações (venda, devolução ao CD, retorno de cliente, descarte) entram no histórico do lote? → sim, como
  movimentações (Template Method).
- `adicionar(this::tratarX)` não passa pelo proxy do Spring, então `@Transactional` no tratador não vale. → pôr o
  `@Transactional` do Spring também nos comandos do Tomás (venda e baixa na mesma transação).
- Caminho do PDF do mapa de histórias: o caminho informado não existe e há várias versões em Downloads → sem resposta;
  a cópia ficou para o Luís.
- O plano e os cenários novos (`situacao_do_lote.feature`, com as mensagens de recusa) foram mostrados antes da
  implementação.

## O que foi feito
1. `Gtin` movido para `dominio-compartilhado` (com `GtinTest`); a cópia de Vendas e os 2 testes dela foram apagados;
   GTINs com dígito verificador inválido corrigidos em `vendas.feature` e `pdv.js`.
2. Domínio: `Lote.situacaoRegistrada`, `darBaixa`, `colocarEmQuarentena`, `retirarDaQuarentena`, `descartar`,
   `devolverAoCd`, `retornarAoEstoque`, `disponivelParaVenda` (substitui `ativo`); movimentações `BaixaPorVenda`,
   `BaixaPorDevolucaoAoCd`, `RetornoDeCliente`, `Descarte` com o passo comum `validarSaida`; `LoteServico` com as
   mesmas operações; `LoteRepositorio.pesquisarEmQuarentena`. CML atualizado (INV-LOTE-13..17).
3. `situacao_do_lote.feature` (12 cenários), passos em `ControleDeInventarioFuncionalidade` (o mesmo estado do
   Contexto; textos diferentes dos passos do Recall).
4. Aplicação: adaptadores `LoteParaVendaAdaptador`, `LoteDoSkuAdaptador`, `LoteParaDevolucaoAdaptador`,
   `SkuParaVendaAdaptador`; observadores em `LoteServicoAplicacao`; `@Transactional` nos comandos de Venda, Recall
   e Devoluções.
5. Infra: `V104__SITUACAO_LOTE.sql`, `LoteJpa.situacao`, JPQL da pesquisa com a situação registrada, `JpaMapeador`
   com os novos tipos; `LotesEmMemoria` e `CatalogoEmMemoria` apagados; `PrecoFinalProvisorio` (preço do SKU) até
   o William.
6. Testes: `FuncionalidadesDoTomasTest` passou a criar SKU e lotes reais (só a preparação mudou; as verificações são
   as mesmas); novo `IntegracaoDoLoteTest` (venda + retorno, recall com destruição, recall com devolução ao CD).
7. Tela de lotes com selos para EM_QUARENTENA, DEVOLVIDO e DESCARTADO.
8. Documentação: README (padrões), `docs/padroes.md`, `docs/claude/requirements.md`, `docs/mapa-historias.html` apagado.

Verificação: `mvnw -q clean test` verde no projeto todo.
