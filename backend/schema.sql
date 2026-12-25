CREATE TABLE IF NOT EXISTS homework_overrides (
    class_key TEXT NOT NULL,
    hw_key TEXT NOT NULL,
    text TEXT NOT NULL,
    author_name TEXT NOT NULL DEFAULT '',
    updated_at INTEGER NOT NULL,
    PRIMARY KEY (class_key, hw_key)
);

CREATE INDEX IF NOT EXISTS idx_hw_class_key ON homework_overrides(class_key);

CREATE TABLE IF NOT EXISTS ota_releases (
    id INTEGER PRIMARY KEY CHECK (id = 1),
    version_code INTEGER NOT NULL,
    version_name TEXT NOT NULL,
    changelog TEXT NOT NULL DEFAULT '',
    total_chunks INTEGER NOT NULL,
    size_bytes INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS ota_chunks (
    version_code INTEGER NOT NULL,
    chunk_index INTEGER NOT NULL,
    data_b64 TEXT NOT NULL,
    PRIMARY KEY (version_code, chunk_index)
);
