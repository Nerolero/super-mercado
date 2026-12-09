-- Catálogo: Categoria. Lista fixa, só leitura (D41/D79); não há funcionalidade de categorias.
create table CATEGORIA (
    ID varchar(20) not null primary key,
    NOME varchar(60) not null unique
);

insert into CATEGORIA (ID, NOME) values
    ('LATICINIOS', 'Laticínios'),
    ('GRAOS', 'Grãos'),
    ('CONGELADOS', 'Congelados'),
    ('HORTIFRUTI', 'Hortifrúti'),
    ('LIMPEZA', 'Limpeza'),
    ('BEBIDAS', 'Bebidas');
