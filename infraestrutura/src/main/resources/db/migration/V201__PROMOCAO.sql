-- Comercial: Promocao (Gerenciar Promoções, William). Id atribuído pelo domínio (UUID).
-- SKU e lote só por id (outros agregados, sem FK entre contextos).
create table PROMOCAO (
    ID varchar(36) not null primary key,
    NOME varchar(80) not null,
    ALVO varchar(4) not null,            -- SKU ou LOTE
    SKU_ID varchar(14) not null,
    LOTE_ID varchar(36),                 -- só quando o alvo é LOTE
    PERCENTUAL decimal(5, 2) not null,   -- até o teto da cooperativa (50%, D89)
    INICIO date not null,
    FIM date not null,
    SITUACAO varchar(10) not null        -- ATIVA ou ENCERRADA
);
