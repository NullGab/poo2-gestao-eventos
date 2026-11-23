-- 1. TABELA DE USUÁRIOS
CREATE TABLE IF NOT EXISTS usuarios (
    id VARCHAR(36) PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    senha_hash VARCHAR(255) NOT NULL,
    funcao VARCHAR(30) NOT NULL DEFAULT 'PARTICIPANTE'
);

-- 2. TABELA DE EVENTOS
CREATE TABLE IF NOT EXISTS eventos (
    id VARCHAR(36) PRIMARY KEY,
    organizador_id VARCHAR(36) NOT NULL REFERENCES usuarios(id) ON DELETE RESTRICT,
    titulo VARCHAR(200) NOT NULL,
    descricao TEXT,
    tipo VARCHAR(50) NOT NULL,
    modalidade VARCHAR(50) NOT NULL,
    endereco VARCHAR(255),
    data_inicio TIMESTAMPTZ NOT NULL,
    data_fim TIMESTAMPTZ NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'RASCUNHO'
);

-- 3. TABELA DE ATIVIDADES (Alinhada com Local: id, nome, capacidade)
CREATE TABLE IF NOT EXISTS atividades (
    id VARCHAR(36) PRIMARY KEY,
    evento_id VARCHAR(36) NOT NULL REFERENCES eventos(id) ON DELETE CASCADE,
    titulo VARCHAR(200) NOT NULL,
    descricao TEXT,
    tipo VARCHAR(50) NOT NULL,
    data_inicio TIMESTAMPTZ NOT NULL,
    data_fim TIMESTAMPTZ NOT NULL,
    local_id VARCHAR(36) NOT NULL,
    local_nome VARCHAR(150) NOT NULL,
    local_capacidade INTEGER,
    percentual_minimo_presenca NUMERIC(5,2) DEFAULT 75.00
);

-- 4. TABELA DE VÍNCULO PESSOA <-> ATIVIDADE
CREATE TABLE IF NOT EXISTS vinculos_pessoa_atividade (
    id VARCHAR(36) PRIMARY KEY,
    evento_id VARCHAR(36) NOT NULL REFERENCES eventos(id) ON DELETE CASCADE,
    atividade_id VARCHAR(36) NOT NULL REFERENCES atividades(id) ON DELETE CASCADE,
    usuario_id VARCHAR(36) NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    papel VARCHAR(50) NOT NULL,
    carga_horaria INTEGER NOT NULL DEFAULT 0,
    UNIQUE (atividade_id, usuario_id, papel)
);

-- 5. TABELA DE INSCRIÇÕES NO EVENTO
CREATE TABLE IF NOT EXISTS inscricoes (
    id VARCHAR(36) PRIMARY KEY,
    usuario_id VARCHAR(36) NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    evento_id VARCHAR(36) NOT NULL REFERENCES eventos(id) ON DELETE CASCADE,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDENTE',
    data_hora_registro TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (usuario_id, evento_id)
);

-- 6. TABELA DE AGENDA DO PARTICIPANTE
CREATE TABLE IF NOT EXISTS inscricao_atividades (
    inscricao_id VARCHAR(36) NOT NULL REFERENCES inscricoes(id) ON DELETE CASCADE,
    atividade_id VARCHAR(36) NOT NULL REFERENCES atividades(id) ON DELETE CASCADE,
    data_selecao TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (inscricao_id, atividade_id)
);

-- 7. TABELA DE REGISTROS DE FREQUÊNCIA
CREATE TABLE IF NOT EXISTS registros_frequencia (
    id VARCHAR(36) PRIMARY KEY,
    participante_id VARCHAR(36) NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    atividade_id VARCHAR(36) NOT NULL REFERENCES atividades(id) ON DELETE CASCADE,
    inscricao_id VARCHAR(36) REFERENCES inscricoes(id) ON DELETE SET NULL,
    responsavel_id VARCHAR(36) REFERENCES usuarios(id) ON DELETE SET NULL,
    metodo VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PRESENTE',
    data_hora_registro TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 8. TABELA DE CERTIFICADOS
CREATE TABLE IF NOT EXISTS certificados (
    id VARCHAR(36) PRIMARY KEY,
    inscricao_id VARCHAR(36) NOT NULL UNIQUE REFERENCES inscricoes(id) ON DELETE CASCADE,
    codigo_validacao VARCHAR(64) NOT NULL UNIQUE,
    carga_horaria INTEGER NOT NULL,
    data_emissao TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 9. TABELAS DE QUESTIONÁRIOS E RESPOSTAS
CREATE TABLE IF NOT EXISTS questionarios (
    id VARCHAR(36) PRIMARY KEY,
    evento_id VARCHAR(36) NOT NULL REFERENCES eventos(id) ON DELETE CASCADE,
    titulo VARCHAR(200) NOT NULL
);

CREATE TABLE IF NOT EXISTS perguntas_questionario (
    id VARCHAR(36) PRIMARY KEY,
    questionario_id VARCHAR(36) NOT NULL REFERENCES questionarios(id) ON DELETE CASCADE,
    enunciado TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS respostas_questionario (
    id VARCHAR(36) PRIMARY KEY,
    questionario_id VARCHAR(36) NOT NULL REFERENCES questionarios(id) ON DELETE CASCADE,
    inscricao_id VARCHAR(36) NOT NULL REFERENCES inscricoes(id) ON DELETE CASCADE,
    UNIQUE (questionario_id, inscricao_id)
);

CREATE TABLE IF NOT EXISTS itens_resposta_questionario (
    resposta_id VARCHAR(36) NOT NULL REFERENCES respostas_questionario(id) ON DELETE CASCADE,
    pergunta_id VARCHAR(36) NOT NULL REFERENCES perguntas_questionario(id) ON DELETE CASCADE,
    valor_resposta TEXT NOT NULL,
    PRIMARY KEY (resposta_id, pergunta_id)
);

CREATE INDEX IF NOT EXISTS idx_eventos_organizador ON eventos(organizador_id);
CREATE INDEX IF NOT EXISTS idx_atividades_evento ON atividades(evento_id);
CREATE INDEX IF NOT EXISTS idx_inscricoes_evento ON inscricoes(evento_id);
CREATE INDEX IF NOT EXISTS idx_inscricoes_usuario ON inscricoes(usuario_id);
CREATE INDEX IF NOT EXISTS idx_frequencia_part_ativ ON registros_frequencia(participante_id, atividade_id);

-- TABELA DE LOCAIS DISPONÍVEIS NO EVENTO
CREATE TABLE IF NOT EXISTS evento_locais (
    id VARCHAR(36) PRIMARY KEY,
    evento_id VARCHAR(36) NOT NULL REFERENCES eventos(id) ON DELETE CASCADE,
    nome VARCHAR(150) NOT NULL,
    capacidade INTEGER
);
