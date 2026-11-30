package com.qshield.repository;

import com.qshield.database.DataAccessException;
import com.qshield.database.DatabaseManager;
import com.qshield.model.AlgorithmFamily;
import com.qshield.model.QuantumThreatCategory;
import com.qshield.model.RiskAssessment;
import com.qshield.model.RiskLevel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository for persisted risk assessments in {@code risk_assessments}.
 */
public class RiskAssessmentRepository {

    private static final String BASE_SELECT = """
            SELECT r.id, r.asset_id, a.asset_code, a.asset_name, a.algorithm,
                   r.algorithm_family, r.quantum_threat_category,
                   r.algorithm_base_score, r.key_size_adjustment,
                   r.sensitivity_score, r.lifetime_score, r.exposure_score, r.hndl_bonus_score,
                   r.total_score, r.risk_level, r.migration_urgency, r.explanation, r.assessed_at
            FROM risk_assessments r
            INNER JOIN assets a ON a.id = r.asset_id
            """;

    private final DatabaseManager dbManager;

    public RiskAssessmentRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public void upsert(RiskAssessment assessment) {
        String sql = """
                INSERT INTO risk_assessments (
                    asset_id, algorithm_family, quantum_threat_category,
                    algorithm_base_score, key_size_adjustment,
                    sensitivity_score, lifetime_score, exposure_score, hndl_bonus_score,
                    total_score, risk_level, migration_urgency, explanation, assessed_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(asset_id) DO UPDATE SET
                    algorithm_family = excluded.algorithm_family,
                    quantum_threat_category = excluded.quantum_threat_category,
                    algorithm_base_score = excluded.algorithm_base_score,
                    key_size_adjustment = excluded.key_size_adjustment,
                    sensitivity_score = excluded.sensitivity_score,
                    lifetime_score = excluded.lifetime_score,
                    exposure_score = excluded.exposure_score,
                    hndl_bonus_score = excluded.hndl_bonus_score,
                    total_score = excluded.total_score,
                    risk_level = excluded.risk_level,
                    migration_urgency = excluded.migration_urgency,
                    explanation = excluded.explanation,
                    assessed_at = excluded.assessed_at
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, assessment.getAssetId());
            ps.setString(2, assessment.getAlgorithmFamily().name());
            ps.setString(3, assessment.getQuantumThreatCategory().name());
            ps.setInt(4, assessment.getAlgorithmBaseScore());
            ps.setInt(5, assessment.getKeySizeAdjustment());
            ps.setInt(6, assessment.getSensitivityScore());
            ps.setInt(7, assessment.getLifetimeScore());
            ps.setInt(8, assessment.getExposureScore());
            ps.setInt(9, assessment.getHndlBonusScore());
            ps.setInt(10, assessment.getTotalScore());
            ps.setString(11, assessment.getRiskLevel().name());
            ps.setString(12, assessment.getMigrationUrgency());
            ps.setString(13, assessment.getExplanation());
            ps.setString(14, assessment.getAssessedAt().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to persist risk assessment for assetId=" + assessment.getAssetId(), e);
        }
    }

    public List<RiskAssessment> findAllOrderByScoreDesc() {
        String sql = BASE_SELECT + " ORDER BY r.total_score DESC, a.asset_code ASC";
        List<RiskAssessment> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch risk assessments", e);
        }
        return list;
    }

    public Optional<RiskAssessment> findByAssetId(long assetId) {
        String sql = BASE_SELECT + " WHERE r.asset_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, assetId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch risk assessment for assetId=" + assetId, e);
        }
    }

    private static RiskAssessment mapRow(ResultSet rs) throws SQLException {
        RiskAssessment r = new RiskAssessment();
        r.setId(rs.getLong("id"));
        r.setAssetId(rs.getLong("asset_id"));
        r.setAssetCode(rs.getString("asset_code"));
        r.setAssetName(rs.getString("asset_name"));
        r.setAlgorithm(rs.getString("algorithm"));
        r.setAlgorithmFamily(AlgorithmFamily.fromString(rs.getString("algorithm_family")));
        r.setQuantumThreatCategory(QuantumThreatCategory.fromString(rs.getString("quantum_threat_category")));
        r.setAlgorithmBaseScore(rs.getInt("algorithm_base_score"));
        r.setKeySizeAdjustment(rs.getInt("key_size_adjustment"));
        r.setSensitivityScore(rs.getInt("sensitivity_score"));
        r.setLifetimeScore(rs.getInt("lifetime_score"));
        r.setExposureScore(rs.getInt("exposure_score"));
        r.setHndlBonusScore(rs.getInt("hndl_bonus_score"));
        r.setTotalScore(rs.getInt("total_score"));
        r.setRiskLevel(RiskLevel.fromString(rs.getString("risk_level")));
        r.setMigrationUrgency(rs.getString("migration_urgency"));
        r.setExplanation(rs.getString("explanation"));
        r.setAssessedAt(LocalDateTime.parse(rs.getString("assessed_at")));
        return r;
    }
}
