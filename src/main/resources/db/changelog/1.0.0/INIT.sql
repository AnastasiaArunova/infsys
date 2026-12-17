CREATE SCHEMA IF NOT EXISTS context_gate;

-- Шаблоны контекста с версионированием (З-3)
CREATE TABLE context_gate.context_template (
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    content      TEXT NOT NULL,
    tags         VARCHAR(500),
    version      INTEGER NOT NULL DEFAULT 1,
    created_by   VARCHAR(255) NOT NULL,
    active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Только одна активная версия шаблона с одним именем (правило З-3)
CREATE UNIQUE INDEX uq_template_name_active
    ON context_gate.context_template (name)
    WHERE active = TRUE;

-- Артефакты знаний
CREATE TABLE context_gate.knowledge_artifact (
    id              BIGSERIAL PRIMARY KEY,
    type            VARCHAR(50) NOT NULL,
    content         TEXT NOT NULL,
    relevance_tags  VARCHAR(500),
    version         INTEGER NOT NULL DEFAULT 1,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    active          BOOLEAN NOT NULL DEFAULT TRUE
);

-- Пользователи системы
CREATE TABLE context_gate.app_user (
    id         BIGSERIAL PRIMARY KEY,
    login      VARCHAR(255) NOT NULL,
    role       VARCHAR(50) NOT NULL,
    department VARCHAR(255),
    active     BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_user_login UNIQUE (login)
);

-- Запросы к AI: rawQuery хранится только как хеш SHA-256 (Т-6, У-5)
CREATE TABLE context_gate.ai_request (
    id                   BIGSERIAL PRIMARY KEY,
    user_id              VARCHAR(255) NOT NULL,
    raw_query_hash       VARCHAR(64),
    enriched_query       TEXT,
    ai_response          TEXT,
    filtered_sensitive   BOOLEAN NOT NULL DEFAULT FALSE,
    duration_ms          BIGINT,
    applied_template_id  BIGINT REFERENCES context_gate.context_template(id),
    timestamp            TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Аудит-журнал: INSERT-only семантика (З-4, У-5)
CREATE TABLE context_gate.audit_record (
    id                 BIGSERIAL PRIMARY KEY,
    request_id         BIGINT REFERENCES context_gate.ai_request(id),
    user_id            VARCHAR(255) NOT NULL,
    action             VARCHAR(100) NOT NULL,
    filtered_sensitive BOOLEAN NOT NULL DEFAULT FALSE,
    details            TEXT,
    timestamp          TIMESTAMP NOT NULL DEFAULT NOW()
);
