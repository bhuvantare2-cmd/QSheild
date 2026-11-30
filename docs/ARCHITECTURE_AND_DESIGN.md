# QShield — Architecture, Database Schema, Risk Formula & Scope

## 1. Software Architecture

QShield uses a clean layered MVC architecture separating presentation, business rules, persistence, reporting, and security configuration:

```text
src/main/java/com/qshield/
├── Main.java                       # IDE-friendly classpath launcher
├── QShieldApp.java                 # JavaFX Application lifecycle
├── controller/                     # JavaFX FXML controllers (UI presentation layer)
│   ├── MainController.java
│   ├── DashboardController.java
│   ├── InventoryController.java
│   ├── AssetDialog.java
│   ├── RiskAssessmentController.java
│   ├── PqcMigrationController.java
│   ├── MigrationPlannerController.java
│   ├── ReportsController.java
│   ├── ReferenceController.java
│   ├── SettingsController.java
│   └── RefreshableView.java
├── model/                          # Immutable/domain POJOs and typed enums
├── service/                        # Business logic, validation, scoring, recommendations, analytics
│   ├── AppContext.java             # Dependency wiring & non-destructive initial seeding
│   ├── AssetService.java
│   ├── AssetValidationService.java
│   ├── AlgorithmClassificationService.java
│   ├── RiskAssessmentService.java
│   ├── PqcRecommendationService.java
│   ├── MigrationPlannerService.java
│   └── DashboardAnalyticsService.java
├── repository/                     # JDBC PreparedStatement data access objects
├── database/                       # SQLite connection lifecycle & baseline seed definitions
├── report/                         # CSV & OpenPDF report builders
├── security/                       # JCA / Bouncy Castle provider registration
└── util/                           # Application paths, constants, and ViewManager routing
```

---

## 2. Database Schema Explanation

QShield persists all state in a local SQLite database located at `%USERPROFILE%\.qshield\qshield.db`. The schema is initialized via `CREATE TABLE IF NOT EXISTS` in `src/main/resources/database/schema.sql`, ensuring existing data is **never** reset across application launches.

| Table | Purpose | Key Relationships |
|---|---|---|
| `algorithms` | Reference catalog of 24 classical & NIST PQC algorithms | Primary key `name` |
| `assets` | Cryptographic asset inventory (ID, type, algorithm, key size, sensitivity, lifetime, exposure, owner, date, notes) | Primary key `id`, unique `asset_code` |
| `risk_assessments` | Persisted factor-by-factor risk scores (0–100) and explanations | Unique FK `asset_id → assets(id) ON DELETE CASCADE` |
| `migration_plans` | Migration priority, status (`Not Started` to `Completed`), target PQC algorithm, deadline, notes | Unique FK `asset_id → assets(id) ON DELETE CASCADE` |
| `assessment_history` | Timestamped audit/activity log for dashboard feed | Optional `asset_id`, ordered by `id DESC` |
| `app_settings` | Key-value persistent configuration (`organization_name`, `quantum_horizon_years`, `auto_assess_on_save`, `default_report_directory`, `initial_seed_completed`) | Primary key `setting_key` |

All queries use parameterized `PreparedStatement` calls and `PRAGMA foreign_keys = ON`.

---

## 3. Explainable Risk Scoring Formula (0–100)

Each asset receives a transparent composite score clamped to `[0, 100]`:

$$\text{Score} = \text{clamp}_{0}^{100}(\text{Base} + \text{KeyAdj} + \text{Sensitivity} + \text{Lifetime} + \text{Exposure} + \text{HNDL})$$

1. **Algorithm Quantum Threat Base:**
   - `SHOR_VULNERABLE` (RSA, ECC, ECDSA, ECDH, X25519, Ed25519): **+42**
   - `UNASSESSED` (custom or unrecognized primitives): **+30**
   - `GROVER_IMPACTED` (AES, SHA-2): **+12**
   - `NIST_PQC_STANDARDIZED` (ML-KEM, ML-DSA, SLH-DSA): **+4**
2. **Key Size / Margin Adjustment (`-2` to `+10`):**
   - Legacy/weak key sizes (`RSA < 2048`, `ECC < 224`, `AES < 128`, `SHA < 256`): **+8 to +10**
   - `AES-128`: **+6** (reflects 64-bit Grover brute-force margin)
   - `RSA-2048`: **+3** (112-bit classical strength; deprecated post-2030 per NIST IR 8547)
   - `SHA-256`: **+2**
   - `ML-KEM-512` / `ML-DSA-44`: **+1**
   - `AES-256`, `SHA-384`, `SHA-512`: **-2**
3. **Data Sensitivity (`Low` = +4, `Medium` = +9, `High` = +15, `Critical` = +20)**
4. **Data Lifetime (`<=2 yr` = +2, `3–5 yr` = +5, `6–10 yr` = +9, `11–15 yr` = +12, `16+ yr` = +14)**
5. **Exposure Level (`Internal` = +3, `Partner` = +8, `Public` = +13)**
   *(Note: For `NIST_PQC_STANDARDIZED` assets, Sensitivity, Lifetime, and Exposure weights are scaled by `0.6x` to capture residual implementation/agility oversight rather than Shor break risk.)*
6. **Harvest Now, Decrypt Later (HNDL) Bonus (`0` to `+8`):**
   - Applies to `SHOR_VULNERABLE` and `UNASSESSED` assets: **+4** when `dataLifetimeYears >= quantumHorizonYears`, plus **+4** for `PUBLIC` confidentiality/transport assets (or **+2** for `PUBLIC` signature-only assets).

**Risk Bands:**
- **0–29:** Low
- **30–54:** Moderate
- **55–79:** High
- **80–100:** Critical

---

## 4. Limitations and Assumptions

- **No Live Network Scanning:** QShield evaluates user-registered asset metadata; it does not passively sniff network traffic or perform active vulnerability exploitation.
- **No Quantum Timeline Prediction:** Scores represent relative migration urgency under conservative threat modeling, not probabilities or dates for Cryptographically Relevant Quantum Computers (CRQCs).
- **No Absolute Security Guarantees:** Adopting NIST FIPS 203/204/205 reduces known Shor-class algorithmic risk, but does not make systems immune to side-channel leaks, implementation bugs, misconfigurations, or future cryptanalytic advances.
- **Purpose Separation:** Asymmetric key establishment (`ML-KEM`) and digital signatures (`ML-DSA`, `SLH-DSA`) serve distinct cryptographic roles and are never treated as interchangeable.

---

## 5. Future Enhancements

- **Passive Certificate & TLS Inspector:** Read X.509 certificate chains and local Java KeyStores (`.p12` / `.jks`) via JCA/Bouncy Castle to auto-import cryptographic assets.
- **CBOM (Cryptography Bill of Materials) Import/Export:** Support CycloneDX CBOM JSON ingestion and export.
- **Hybrid Protocol Benchmarking:** Add interactive JCA/Bouncy Castle latency and key/signature byte-size benchmarks comparing `RSA/ECDSA/X25519` vs. `ML-KEM/ML-DSA/SLH-DSA`.
- **Multi-Organization Profiles & RBAC:** Support switching between multiple organization workspaces and role-based audit trails.
