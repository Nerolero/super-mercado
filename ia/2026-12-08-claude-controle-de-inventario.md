# 2026-12-08 — Claude Code (Opus 5.5): Controle de Inventário de ponta a ponta

Pedido (Luís): implementar "Controle de Inventário" com as mesmas regras de Gerenciar Lotes. O `Lote` expõe
`ajustarQuantidade(nova)` (não negativa) e `baixarPorPerda(quantidade, motivo)` (motivo obrigatório: AVARIA, QUEBRA,
FURTO, VENCIMENTO; quantidade ≤ atual; ao chegar a 0 o lote fica ESGOTADO). Padrão Template Method: `MovimentacaoDeLote`
abstrata com `aplicar(Lote)` final (valida, muda a quantidade e se registra no lote); `AjusteDeInventario` e `BaixaPorPerda`
só implementam os passos que variam.

## Perguntas feitas pela IA e respostas de Luís (docs/decisoes.md D74)
- O que a movimentação guarda? → tipo + quantidade + motivo (só na baixa).
- Baixa com quantidade 0 ou negativa? → recusada: "A quantidade da baixa deve ser maior que zero".
- O detalhe do lote lista as movimentações? → sim (`GET backend/lote/{id}/movimentacoes`).
- Os cenários foram mostrados a Luís no plano antes da automação e aprovados.

## O que foi feito
1. CML: INV-LOTE-10..12 e mensagens, `Lote.movimentacoes`, `MovimentacaoDeLote` (Template Method), `AjusteDeInventario`, `BaixaPorPerda`, comandos do `LoteServico`.
2. `controle_de_inventario.feature` (10 cenários) no pacote `rastreabilidade/lote`. RED confirmado (passos indefinidos).
3. Domínio: `MotivoPerda`, `MovimentacaoDeLote` (sealed, `// Pattern: Template Method`), `AjusteDeInventario`, `BaixaPorPerda`; `Lote` delega a elas; `LoteServico.ajustarQuantidade/baixarPorPerda` ("Lote não encontrado"). Passos em `ControleDeInventarioFuncionalidade`. GREEN.
4. Aplicação: comandos `@Transactional` em `LoteServicoAplicacao`, consulta `pesquisarMovimentacoes` com a projeção `MovimentacaoDeLoteResumo`.
5. Infra: `@ElementCollection` + `@OrderColumn` (`MovimentacaoDeLoteJpa` `@Embeddable`), JPQL com `INDEX(m)`, `JpaMapeador`, `V101__MOVIMENTACAO_LOTE.sql`; `obter`/`pesquisarPorSku` com `@Transactional` (coleção lazy, L8).
6. REST: `backend/lote/{id}/ajustar-quantidade`, `{id}/baixar-por-perda`, `baixa-por-perda` (formulário com os motivos), `{id}/movimentacoes`; conversor `String → LoteId`; teste de integração `ajustaEDaBaixaPorPerda`.
7. Tela: botões "Ajustar quantidade" e "Registrar baixa por perda" (modal m-desc do protótipo) e tabela de movimentações no detalhe do lote.

Verificação: `mvnw test` verde no projeto todo; aplicação empacotada executada com H2 em memória e endpoints conferidos (ajuste, baixa, recusas, ESGOTADO, lista de movimentações).
