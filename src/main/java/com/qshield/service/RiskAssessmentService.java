package com.qshield.service;

import com.qshield.model.AlgorithmFamily;
import com.qshield.model.AppSettings;
import com.qshield.model.AssetType;
import com.qshield.model.CryptoAlgorithm;
import com.qshield.model.CryptoAsset;
import com.qshield.model.ExposureLevel;
import com.qshield.model.QuantumThreatCategory;
import com.qshield.model.RiskAssessment;
import com.qshield.model.RiskLevel;
import com.qshield.model.SensitivityLevel;
import com.qshield.repository.AssessmentHistoryRepository;
import com.qshield.repository.AssetRepository;
import com.qshield.repository.RiskAssessmentRepository;
import com.qshield.repository.SettingsRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * Module 3: Explainable Quantum Risk Assessment Engine.
 *
 * <p>Calculates a transparent 0-100 risk prioritization score based on algorithm
 * family, quantum threat model, key size margin, data sensitivity, data lifetime,
 * exposure, and Harvest-Now-Decrypt-Later (HNDL) urgency. Numerical scores model
 * relative migration urgency and do NOT represent real-world attack probabilities
 * or predict when a quantum computer will break a specific system.</p>
 */
public class RiskAssessmentService {

    private final RiskAssessmentRepository riskRepository;
    private final AssetRepository assetRepository;
    private final AlgorithmClassificationService classificationService;
    private final SettingsRepository settingsRepository;
    private final AssessmentHistoryRepository historyRepository;

    public RiskAssessmentService(
            RiskAssessmentRepository riskRepository,
            AssetRepository assetRepository,
            AlgorithmClassificationService classificationService,
            SettingsRepository settingsRepository,
            AssessmentHistoryRepository historyRepository
    ) {
        this.riskRepository = riskRepository;
        this.assetRepository = assetRepository;
        this.classificationService = classificationService;
        this.settingsRepository = settingsRepository;
        this.historyRepository = historyRepository;
    }

    public List<RiskAssessment> getAllAssessments() {
        return riskRepository.findAllOrderByScoreDesc();
    }

    /**
     * Evaluates and persists the risk assessment for a single asset.
     */
    public RiskAssessment assessAndPersist(CryptoAsset asset, boolean recordHistory) {
        AppSettings settings = settingsRepository.loadSettings();
        RiskAssessment assessment = evaluate(asset, settings.getQuantumHorizonYears());
        riskRepository.upsert(assessment);
        if (recordHistory) {
            historyRepository.recordEvent(
                    asset.getId(),
                    asset.getAssetName(),
                    "RISK_ASSESSED",
                    String.format("Score %d/100 (%s) — %s",
                            assessment.getTotalScore(),
                            assessment.getRiskLevel().getDisplayName(),
                            assessment.getQuantumThreatCategory().getDisplayName()),
                    assessment.getTotalScore()
            );
        }
        return assessment;
    }

    /**
     * Evaluates and persists risk scores for every asset currently in inventory.
     */
    public List<RiskAssessment> assessAllAssets() {
        List<CryptoAsset> assets = assetRepository.findAll();
        AppSettings settings = settingsRepository.loadSettings();
        int horizon = settings.getQuantumHorizonYears();

        for (CryptoAsset asset : assets) {
            RiskAssessment assessment = evaluate(asset, horizon);
            riskRepository.upsert(assessment);
        }
        historyRepository.recordEvent(
                null,
                "All Assets (" + assets.size() + ")",
                "BATCH_ASSESSMENT",
                "Completed full quantum risk assessment across " + assets.size() + " inventory assets",
                null
        );
        return riskRepository.findAllOrderByScoreDesc();
    }

    /**
     * Computes a pure, side-effect-free risk evaluation for an asset and quantum horizon.
     */
    public RiskAssessment evaluate(CryptoAsset asset, int quantumHorizonYears) {
        CryptoAlgorithm alg = classificationService.classify(asset.getAlgorithm(), asset.getKeySize());
        QuantumThreatCategory threat = alg.getQuantumThreatCategory();

        int algorithmBase = switch (threat) {
            case SHOR_VULNERABLE -> 42;
            case UNASSESSED -> 30;
            case GROVER_IMPACTED -> 12;
            case NIST_PQC_STANDARDIZED -> 4;
        };

        int keyAdjustment = computeKeySizeAdjustment(alg, asset.getAlgorithm(), asset.getKeySize());
        int rawSensitivity = mapSensitivityPoints(asset.getDataSensitivity());
        int rawLifetime = mapLifetimePoints(asset.getDataLifetimeYears());
        int rawExposure = mapExposurePoints(asset.getExposureLevel());

        // For standardized PQC, quantum-algorithmic risk is mitigated; business impact
        // still contributes at a 0.6x weight to reflect implementation/agility oversight.
        int sensitivityScore = threat == QuantumThreatCategory.NIST_PQC_STANDARDIZED
                ? (int) Math.round(rawSensitivity * 0.6) : rawSensitivity;
        int lifetimeScore = threat == QuantumThreatCategory.NIST_PQC_STANDARDIZED
                ? (int) Math.round(rawLifetime * 0.6) : rawLifetime;
        int exposureScore = threat == QuantumThreatCategory.NIST_PQC_STANDARDIZED
                ? (int) Math.round(rawExposure * 0.6) : rawExposure;

        int hndlBonus = computeHndlBonus(threat, asset, quantumHorizonYears);

        int rawTotal = algorithmBase + keyAdjustment + sensitivityScore + lifetimeScore + exposureScore + hndlBonus;
        int totalScore = Math.max(0, Math.min(100, rawTotal));
        RiskLevel level = RiskLevel.fromScore(totalScore);
        String urgency = deriveMigrationUrgency(threat, level, hndlBonus);

        RiskAssessment result = new RiskAssessment();
        result.setAssetId(asset.getId());
        result.setAssetCode(asset.getAssetCode());
        result.setAssetName(asset.getAssetName());
        result.setAlgorithm(asset.getAlgorithm());
        result.setAlgorithmFamily(alg.getFamily());
        result.setQuantumThreatCategory(threat);
        result.setAlgorithmBaseScore(algorithmBase);
        result.setKeySizeAdjustment(keyAdjustment);
        result.setSensitivityScore(sensitivityScore);
        result.setLifetimeScore(lifetimeScore);
        result.setExposureScore(exposureScore);
        result.setHndlBonusScore(hndlBonus);
        result.setTotalScore(totalScore);
        result.setRiskLevel(level);
        result.setMigrationUrgency(urgency);
        result.setExplanation(buildExplanation(asset, alg, result, quantumHorizonYears));
        result.setAssessedAt(LocalDateTime.now());
        return result;
    }

    /**
     * Simulates the post-migration risk score if the asset transitions to a target algorithm
     * (used for before/after risk comparison charts).
     */
    public int simulatePostMigrationScore(CryptoAsset asset, String targetAlgorithm, int horizonYears) {
        CryptoAsset simulated = new CryptoAsset(
                asset.getId(), asset.getAssetCode(), asset.getAssetName(), asset.getAssetType(),
                targetAlgorithm, inferTargetKeySize(targetAlgorithm, asset.getKeySize()),
                asset.getUsage(), asset.getDataSensitivity(), asset.getDataLifetimeYears(),
                asset.getExposureLevel(), asset.getOwnerDepartment(), asset.getDateAdded(), asset.getNotes()
        );
        return evaluate(simulated, horizonYears).getTotalScore();
    }

    private int computeKeySizeAdjustment(CryptoAlgorithm alg, String rawAlgName, int keySize) {
        String name = rawAlgName == null ? "" : rawAlgName.toUpperCase(Locale.ROOT);
        AlgorithmFamily family = alg.getFamily();

        if (family == AlgorithmFamily.RSA) {
            if (keySize < 2048) {
                return 8;
            }
            if (keySize == 2048) {
                return 3;
            }
            return 0;
        }
        if (family == AlgorithmFamily.ECC) {
            return keySize < 224 ? 8 : 0;
        }
        if (family == AlgorithmFamily.SYMMETRIC) {
            if (keySize < 128) {
                return 10;
            }
            if (keySize == 128 || name.contains("128")) {
                return 6;
            }
            return -2;
        }
        if (family == AlgorithmFamily.HASH) {
            if (keySize < 256) {
                return 8;
            }
            if (keySize == 256) {
                return 2;
            }
            return -2;
        }
        if (family == AlgorithmFamily.LATTICE_KEM || family == AlgorithmFamily.LATTICE_SIGNATURE) {
            return (name.contains("512") || name.contains("44")) ? 1 : 0;
        }
        return 0;
    }

    private int mapSensitivityPoints(SensitivityLevel level) {
        return switch (level) {
            case LOW -> 4;
            case MEDIUM -> 9;
            case HIGH -> 15;
            case CRITICAL -> 20;
        };
    }

    private int mapLifetimePoints(int years) {
        if (years <= 2) {
            return 2;
        }
        if (years <= 5) {
            return 5;
        }
        if (years <= 10) {
            return 9;
        }
        if (years <= 15) {
            return 12;
        }
        return 14;
    }

    private int mapExposurePoints(ExposureLevel exposure) {
        return switch (exposure) {
            case INTERNAL -> 3;
            case PARTNER -> 8;
            case PUBLIC -> 13;
        };
    }

    private int computeHndlBonus(QuantumThreatCategory threat, CryptoAsset asset, int horizonYears) {
        if (threat != QuantumThreatCategory.SHOR_VULNERABLE && threat != QuantumThreatCategory.UNASSESSED) {
            return 0;
        }
        boolean longLifetime = asset.getDataLifetimeYears() >= horizonYears;
        boolean externalExposure = asset.getExposureLevel() == ExposureLevel.PUBLIC;
        boolean confidentialityOrTransport = asset.getAssetType() == AssetType.TLS
                || asset.getAssetType() == AssetType.VPN
                || asset.getAssetType() == AssetType.KEY_EXCHANGE
                || asset.getAssetType() == AssetType.ENCRYPTION
                || asset.getAssetType() == AssetType.DATABASE
                || asset.getAssetType() == AssetType.CLOUD;

        int bonus = 0;
        if (longLifetime) {
            bonus += 4;
        }
        if (externalExposure) {
            bonus += confidentialityOrTransport ? 4 : 2;
        }
        return Math.min(8, bonus);
    }

    private String deriveMigrationUrgency(QuantumThreatCategory threat, RiskLevel level, int hndlBonus) {
        if (threat == QuantumThreatCategory.NIST_PQC_STANDARDIZED) {
            return "Monitor & Maintain Agility";
        }
        if (level == RiskLevel.CRITICAL || (threat == QuantumThreatCategory.SHOR_VULNERABLE && hndlBonus >= 6)) {
            return "Immediate Priority (HNDL / High Exposure)";
        }
        if (level == RiskLevel.HIGH) {
            return "Near-Term PQC Planning";
        }
        if (level == RiskLevel.MODERATE) {
            return "Scheduled Transition / Evaluation";
        }
        return "Routine Periodic Review";
    }

    private String buildExplanation(CryptoAsset asset, CryptoAlgorithm alg, RiskAssessment r, int horizonYears) {
        return String.format(
                "Asset '%s' uses %s (%s, %d-bit/param). Classification: %s. "
                        + "Score breakdown = Algorithm Base (%d) + Key Margin Adj (%+d) + Sensitivity [%s] (%d) "
                        + "+ Data Lifetime [%d yr vs %d yr horizon] (%d) + Exposure [%s] (%d) + HNDL Urgency (%d) = %d/100 (%s). "
                        + "Disclaimer: This score prioritizes PQC transition effort and is not a probability of attack.",
                asset.getAssetName(),
                asset.getAlgorithm(),
                alg.getFamily().getDisplayName(),
                asset.getKeySize(),
                r.getQuantumThreatCategory().getDisplayName(),
                r.getAlgorithmBaseScore(),
                r.getKeySizeAdjustment(),
                asset.getDataSensitivity().getDisplayName(),
                r.getSensitivityScore(),
                asset.getDataLifetimeYears(),
                horizonYears,
                r.getLifetimeScore(),
                asset.getExposureLevel().getDisplayName(),
                r.getExposureScore(),
                r.getHndlBonusScore(),
                r.getTotalScore(),
                r.getRiskLevel().getDisplayName()
        );
    }

    private int inferTargetKeySize(String targetAlg, int fallback) {
        return classificationService.classify(targetAlg, fallback).getDefaultKeyOrParamSize();
    }
}
