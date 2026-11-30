-- QShield SQLite Database Schema
-- Non-destructive initialization: preserves persisted user data across application restarts.

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS algorithms (
    name TEXT PRIMARY KEY,
    family TEXT NOT NULL,
    purpose TEXT NOT NULL,
    default_key_size INTEGER NOT NULL,
    classical_security_bits INTEGER NOT NULL,
    classical_security_summary TEXT NOT NULL,
    quantum_threat_category TEXT NOT NULL,
    recommended_migration_action TEXT NOT NULL,
    standardization_status TEXT NOT NULL,
    technical_explanation TEXT NOT NULL,
    reference_source TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS assets (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    asset_code TEXT NOT NULL UNIQUE,
    asset_name TEXT NOT NULL,
    asset_type TEXT NOT NULL,
    algorithm TEXT NOT NULL,
    key_size INTEGER NOT NULL,
    usage TEXT NOT NULL,
    data_sensitivity TEXT NOT NULL,
    data_lifetime_years INTEGER NOT NULL,
    exposure_level TEXT NOT NULL,
    owner_department TEXT NOT NULL,
    date_added TEXT NOT NULL,
    notes TEXT
);

CREATE TABLE IF NOT EXISTS risk_assessments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    asset_id INTEGER NOT NULL UNIQUE,
    algorithm_family TEXT NOT NULL,
    quantum_threat_category TEXT NOT NULL,
    algorithm_base_score INTEGER NOT NULL,
    key_size_adjustment INTEGER NOT NULL,
    sensitivity_score INTEGER NOT NULL,
    lifetime_score INTEGER NOT NULL,
    exposure_score INTEGER NOT NULL,
    hndl_bonus_score INTEGER NOT NULL,
    total_score INTEGER NOT NULL,
    risk_level TEXT NOT NULL,
    migration_urgency TEXT NOT NULL,
    explanation TEXT NOT NULL,
    assessed_at TEXT NOT NULL,
    FOREIGN KEY (asset_id) REFERENCES assets(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS migration_plans (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    asset_id INTEGER NOT NULL UNIQUE,
    priority TEXT NOT NULL,
    status TEXT NOT NULL,
    target_algorithm TEXT NOT NULL,
    deadline TEXT,
    implementation_notes TEXT,
    updated_at TEXT NOT NULL,
    FOREIGN KEY (asset_id) REFERENCES assets(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS assessment_history (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    asset_id INTEGER,
    asset_name TEXT NOT NULL,
    event_type TEXT NOT NULL,
    summary TEXT NOT NULL,
    score_snapshot INTEGER,
    created_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS app_settings (
    setting_key TEXT PRIMARY KEY,
    setting_value TEXT NOT NULL
);
