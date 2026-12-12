# QShield — Quantum-Aware Cybersecurity Risk Assessment & PQC Migration Planner

**QShield** is a desktop cybersecurity risk assessment and Post-Quantum Cryptography (PQC) migration planning application built with **Java 21**, **JavaFX 21**, **SQLite (JDBC)**, **Bouncy Castle (JCA)**, **OpenPDF**, and **JUnit 5**.

> **Educational & Defensive Scope:** QShield models theoretical algorithmic exposure to quantum computing attacks (such as Shor's and Grover's algorithms) and organizational impact factors to prioritize cryptographic migration. Numerical scores do **not** represent real-world attack probabilities, live vulnerability scans, or predictions of when fault-tolerant quantum computers will arrive.

---

## Key Capabilities

1. **Live Cybersecurity Dashboard & Visualizations:** Real-time KPIs (total assets, quantum-vulnerable assets, urgent migrations, NIST PQC adopted, average risk score, weighted migration progress) and 5 interactive JavaFX charts backed directly by SQLite.
2. **Cryptographic Asset Inventory:** Full CRUD management, live search, multi-criteria filtering (category, algorithm, risk band), field validation, and an asset detail inspector.
3. **Explainable Quantum Risk Assessment Engine:** Transparent 0–100 scoring across 6 weighted factors with full per-asset calculation explanations.
4. **NIST-Aligned Algorithm Classification Database:** 24 classical and NIST-standardized PQC algorithms (`ML-KEM`, `ML-DSA`, `SLH-DSA` per FIPS 203/204/205) plus explicit `UNASSESSED` fallback for unrecognized primitives.
5. **PQC Migration Recommendation Engine & 7-Step Roadmap:** Purpose-matched migration guidance explaining non-interchangeability, key/signature size overhead, compatibility, complexity, and a 7-step transition roadmap.
6. **Migration Planner:** Assign priorities, track statuses (`Not Started`, `Planned`, `In Progress`, `Testing`, `Completed`), set deadlines, record implementation notes, and monitor overall progress.
7. **CSV & PDF Assessment Reports:** Export multi-section reports containing assessment date, inventory, risk summary, detailed factor scores, recommendations, and the 7-step roadmap.
8. **Cryptographic Reference Centre:** 10 beginner-friendly educational guides covering quantum threats, Shor's & Grover's algorithms, Harvest Now Decrypt Later (HNDL), cryptographic agility, and NIST PQC standards.

---

## Presentation-Ready Project Description

> *QShield is a Java 21 and JavaFX desktop platform that helps organizations inventory their cryptographic infrastructure, evaluate exposure to future quantum threats such as Shor's and Grover's algorithms, and plan an actionable migration toward NIST-standardized Post-Quantum Cryptography (FIPS 203, 204, and 205). Backed by a persistent SQLite database, an explainable 0–100 risk engine, interactive visualizations, and automated CSV/PDF reporting, QShield bridges theoretical quantum cryptography research with practical defensive engineering.*

---

## Setup Instructions for Windows 10 / 11

### Option A: Download & Run (No Coding Tools Required)

1. Open the [GitHub Releases](https://github.com/bhuvantare2-cmd/QSheild/releases) page.
2. Download **`QShield-Windows-x64.zip`**, extract it, and double-click **`QShield.exe`** (Java is already bundled inside).
3. *(Alternative if Java 21 is installed)* Download **`QShield-Windows.jar`** and run `java -jar QShield-Windows.jar`.

### Option B: Build from Source

#### Prerequisites
- **Java Development Kit (JDK) 21 LTS** (e.g., Eclipse Temurin 21)
- **Apache Maven 3.9+** (or use the included Maven Wrapper `.\mvnw.cmd`)

#### Running from Windows PowerShell

```powershell
cd C:\Users\tarep\.gemini\antigravity\scratch\QShield

# If JAVA_HOME is not set globally, point it to your JDK 21 installation:
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\jdk-21.0.13.1+2"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

# 1. Run all JUnit 5 unit and integration tests
.\mvnw.cmd test

# 2. Package the compiled JAR
.\mvnw.cmd package

# 3. Launch the QShield JavaFX desktop application
.\mvnw.cmd javafx:run
```

---

## Running in IntelliJ IDEA

1. Open IntelliJ IDEA and choose **File → Open...**, then select the `QShield` project folder (`pom.xml`).
2. When prompted, trust the project and allow Maven to import dependencies.
3. Open **File → Project Structure → Project** and set **SDK** to **Java 21** (Eclipse Temurin 21) and **Language level** to **21**.
4. Wait for Maven indexing to finish.
5. To launch the application, either:
   - Run [Main.java](src/main/java/com/qshield/Main.java) directly (no `--module-path` VM options needed), **or**
   - Open the **Maven** tool window → `qshield` → `Plugins` → `javafx` → double-click `javafx:run`.
6. To run all unit tests inside IntelliJ, right-click `src/test/java` and select **Run 'All Tests'**.

---

## Running in VS Code

1. Install the **Extension Pack for Java** (`vscjava.vscode-java-pack`).
2. Open the `QShield` folder in VS Code.
3. Verify the Java Runtime points to JDK 21 (`Java: Configure Java Runtime`).
4. Run `.\mvnw.cmd javafx:run` in the integrated PowerShell terminal or click **Run** above `Main.main()`.

---

## Additional Documentation

See [docs/ARCHITECTURE_AND_DESIGN.md](docs/ARCHITECTURE_AND_DESIGN.md) for:
- Layered software architecture explanation
- SQLite database schema and entity relationships
- Risk scoring formula and factor weights
- Limitations, assumptions, and future enhancements
