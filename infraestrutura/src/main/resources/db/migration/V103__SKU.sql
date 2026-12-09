-- Catálogo: Sku (Gerenciar Produtos). O id é o GTIN, atribuído pelo domínio (D75).
create table SKU (
    ID varchar(14) not null primary key,
    DESCRICAO varchar(120) not null,
    NCM varchar(8) not null,             -- INV-SKU-4: 8 dígitos
    CEST varchar(7),                     -- INV-SKU-4: opcional, 7 dígitos
    UNIDADE_DE_MEDIDA varchar(2) not null,
    PRECO_DE_VENDA decimal(10, 2) not null,
    CATEGORIA_ID varchar(20) not null references CATEGORIA (ID),
    SITUACAO varchar(10) not null        -- ATIVO ou INATIVO (INV-SKU-1)
);

-- Tags do SKU por id (D78), na ordem informada. Sem FK: o agregado Tag é do William.
create table SKU_TAG (
    SKU_ID varchar(14) not null references SKU (ID),
    ORDEM int not null,
    TAG_ID varchar(36) not null,
    primary key (SKU_ID, ORDEM)
);
