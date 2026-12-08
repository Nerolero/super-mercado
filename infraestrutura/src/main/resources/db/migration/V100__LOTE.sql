-- Rastreabilidade: Lote (Gerenciar Lotes). Id atribuído pelo domínio (UUID), nunca gerado pelo banco.
create table LOTE (
    ID varchar(36) not null primary key,
    NUMERO varchar(50) not null,
    SKU_ID varchar(36) not null,
    VALIDADE date not null,
    QUANTIDADE int not null,
    -- INV-LOTE-8: número do lote é único por SKU
    constraint UK_LOTE_NUMERO_SKU unique (NUMERO, SKU_ID)
);
