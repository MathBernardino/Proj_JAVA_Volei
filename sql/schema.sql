-- ============================================================================
-- Script SQL de criacao do banco de dados - Sistema de Gestao de Volei
-- Banco: SQLite (compativel com JDBC)
-- Estrategia de Heranca: Joined Table Inheritance (membros -> jogadores / tecnicos)
-- ============================================================================

PRAGMA foreign_keys = ON;

-- Tabela base representando a classe abstrata Membro
CREATE TABLE IF NOT EXISTS membros (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tipo TEXT NOT NULL CHECK (tipo IN ('JOGADOR', 'TECNICO')),
    nome TEXT NOT NULL,
    idade INTEGER NOT NULL CHECK (idade >= 12 AND idade <= 90),
    salario REAL NOT NULL CHECK (salario >= 0)
);

-- Tabela da subclasse Tecnico (novos atributos especificos)
CREATE TABLE IF NOT EXISTS tecnicos (
    membro_id INTEGER PRIMARY KEY,
    licenca_cbv TEXT NOT NULL UNIQUE,
    anos_experiencia INTEGER NOT NULL CHECK (anos_experiencia >= 0),
    titulos_conquistados INTEGER NOT NULL DEFAULT 0 CHECK (titulos_conquistados >= 0),
    FOREIGN KEY (membro_id) REFERENCES membros(id) ON DELETE CASCADE
);

-- Tabela representando a classe Equipe (composicao dentro do ClubeVolei)
CREATE TABLE IF NOT EXISTS equipes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE,
    categoria TEXT NOT NULL,
    tecnico_id INTEGER,
    FOREIGN KEY (tecnico_id) REFERENCES tecnicos(membro_id) ON DELETE SET NULL
);

-- Tabela da subclasse Jogador (atributos especificos + ENUM Posicao + vinculo com Equipe)
CREATE TABLE IF NOT EXISTS jogadores (
    membro_id INTEGER PRIMARY KEY,
    numero_camisa INTEGER NOT NULL CHECK (numero_camisa >= 1 AND numero_camisa <= 99),
    altura_cm REAL NOT NULL CHECK (altura_cm >= 140.0 AND altura_cm <= 240.0),
    posicao TEXT NOT NULL CHECK (posicao IN ('LEVANTADOR', 'OPOSTO', 'PONTEIRO', 'CENTRAL', 'LIBERO')),
    pontos_carreira INTEGER NOT NULL DEFAULT 0 CHECK (pontos_carreira >= 0),
    equipe_id INTEGER,
    FOREIGN KEY (membro_id) REFERENCES membros(id) ON DELETE CASCADE,
    FOREIGN KEY (equipe_id) REFERENCES equipes(id) ON DELETE SET NULL
);

-- Indices para otimizar buscas por nome, posicao e equipe
CREATE INDEX IF NOT EXISTS idx_membros_nome ON membros(nome);
CREATE INDEX IF NOT EXISTS idx_jogadores_posicao ON jogadores(posicao);
CREATE INDEX IF NOT EXISTS idx_jogadores_equipe ON jogadores(equipe_id);
