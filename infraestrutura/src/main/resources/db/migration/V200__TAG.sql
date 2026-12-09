-- Catálogo: Tag (Gerenciar Tags, William). O id é o nome da tag, o mesmo que o SKU guarda em SKU_TAG.TAG_ID (D78).
-- Faixa de migrações do William: V200–V299.
create table TAG (
    ID varchar(36) not null primary key,
    DESCRICAO varchar(120) not null,
    BASE boolean not null                -- tag base: não pode ser editada nem apagada (regra 5)
);

-- Tags base do sistema (D86)
insert into TAG (ID, DESCRICAO, BASE) values
    ('PERECIVEL', 'Produto com validade curta', true),
    ('ALTO_GIRO', 'Produto que vende muito rápido', true);
