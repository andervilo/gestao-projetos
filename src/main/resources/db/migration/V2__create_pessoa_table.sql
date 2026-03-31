CREATE TABLE pessoas (
    id              BIGSERIAL       PRIMARY KEY,
    nome            VARCHAR(200)    NOT NULL,
    data_nascimento DATE,
    cpf             VARCHAR(14)     UNIQUE,
    funcionario     BOOLEAN         NOT NULL DEFAULT FALSE,
    atribuicao      VARCHAR(100)
);

CREATE INDEX idx_pessoas_nome ON pessoas (nome);
CREATE INDEX idx_pessoas_cpf ON pessoas (cpf);
