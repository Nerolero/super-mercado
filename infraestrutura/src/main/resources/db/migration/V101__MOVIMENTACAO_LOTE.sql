-- Rastreabilidade: movimentações de inventário do Lote (Controle de Inventário), na ordem em que foram aplicadas (INV-LOTE-12).
create table MOVIMENTACAO_LOTE (
    LOTE_ID varchar(36) not null references LOTE (ID),
    ORDEM int not null,
    TIPO varchar(10) not null,   -- AJUSTE ou BAIXA
    QUANTIDADE int not null,
    MOTIVO varchar(20),          -- só na BAIXA: AVARIA, QUEBRA, FURTO, VENCIMENTO
    primary key (LOTE_ID, ORDEM)
);
