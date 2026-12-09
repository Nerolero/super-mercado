-- Rastreabilidade: situação do lote registrada pelas reações a Recall e Devoluções (D60, D81).
-- Nula = situação calculada (INV-LOTE-9); senão EM_QUARENTENA, DEVOLVIDO ou DESCARTADO.
alter table LOTE add column SITUACAO varchar(15);

-- Novos tipos de movimentação: VENDA, DEVOLUCAO_AO_CD, RETORNO_DE_CLIENTE e DESCARTE (D82).
alter table MOVIMENTACAO_LOTE alter column TIPO set data type varchar(20);
