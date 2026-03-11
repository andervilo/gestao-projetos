CREATE TABLE projetos (
    id              BIGSERIAL       PRIMARY KEY,
    nome            VARCHAR(255)    NOT NULL,
    data_inicio     DATE            NOT NULL,
    previsao_termino DATE           NOT NULL,
    data_real_termino DATE,
    orcamento_total NUMERIC(19,2)   NOT NULL,
    descricao       TEXT,
    gerente_responsavel_id BIGINT   NOT NULL,
    status          VARCHAR(30)     NOT NULL DEFAULT 'EM_ANALISE'
);

CREATE INDEX idx_projetos_status ON projetos (status);
CREATE INDEX idx_projetos_nome ON projetos (nome);

CREATE TABLE projeto_membros (
    id          BIGSERIAL   PRIMARY KEY,
    projeto_id  BIGINT      NOT NULL REFERENCES projetos(id) ON DELETE CASCADE,
    membro_id   BIGINT      NOT NULL,
    CONSTRAINT uk_projeto_membro UNIQUE (projeto_id, membro_id)
);

CREATE INDEX idx_projeto_membros_membro ON projeto_membros (membro_id);
