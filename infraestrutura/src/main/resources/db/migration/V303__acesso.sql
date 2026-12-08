-- Contexto Acesso (Tomás): usuários e perfis. A senha fica só como hash PBKDF2 + sal.
CREATE TABLE USUARIO (
    ID         VARCHAR(40)  PRIMARY KEY,
    LOGIN      VARCHAR(30)  NOT NULL UNIQUE,
    NOME       VARCHAR(100) NOT NULL,
    PERFIL     VARCHAR(20)  NOT NULL,
    SENHA_HASH VARCHAR(100) NOT NULL,
    SENHA_SAL  VARCHAR(50)  NOT NULL,
    ATIVO      BOOLEAN      NOT NULL
);
