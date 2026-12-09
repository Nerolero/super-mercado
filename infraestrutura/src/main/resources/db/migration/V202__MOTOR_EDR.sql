-- Motor EDR (William): regras, condições, notificações ao gerente e histórico de execuções (Auditoria do EDR).
create table REGRA_EDR (
    ID varchar(36) not null primary key,
    NOME varchar(80) not null,
    GATILHO varchar(30) not null,        -- SELL_OUT_REGISTRADO, VALIDADE_PROXIMA ou ESTOQUE_BAIXO
    CONSEQUENCIA varchar(40) not null,   -- NOTIFICAR_GERENTE, SUGERIR_PROMOCAO ou CRIAR_SUGESTAO_DE_REPOSICAO
    SITUACAO varchar(10) not null        -- ATIVA ou INATIVA
);

-- Condições da regra (campos fixos, D92), ligadas por E, na ordem informada
create table REGRA_EDR_CONDICAO (
    REGRA_ID varchar(36) not null references REGRA_EDR (ID),
    ORDEM int not null,
    CAMPO varchar(30) not null,
    OPERADOR varchar(20) not null,
    VALOR varchar(36) not null,
    primary key (REGRA_ID, ORDEM)
);

create table NOTIFICACAO (
    ID varchar(36) not null primary key,
    TIPO varchar(30) not null,           -- AVISO, SUGESTAO_DE_PROMOCAO ou SUGESTAO_DE_REPOSICAO
    TEXTO varchar(300) not null,
    REGRA_ID varchar(36) not null,
    SKU_ID varchar(14) not null,
    LOTE_ID varchar(36),
    CRIADA_EM timestamp not null
);

create table EXECUCAO_DE_REGRA (
    ID varchar(36) not null primary key,
    REGRA_ID varchar(36) not null,
    NOME_DA_REGRA varchar(80) not null,
    GATILHO varchar(30) not null,
    EVENTO varchar(300) not null,
    CONSEQUENCIA varchar(300) not null,
    DATA_HORA timestamp not null
);
