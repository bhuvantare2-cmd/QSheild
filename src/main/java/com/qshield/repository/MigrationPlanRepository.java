package com.qshield.repository;

import com.qshield.database.DataAccessException;
import com.qshield.database.DatabaseManager;
import com.qshield.model.MigrationPlan;
import com.qshield.model.MigrationPriority;
import com.qshield.model.MigrationStatus;
import com.qshield.model.RiskLevel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository for PQC migration plans stored in {@code migration_plans}.
 */
public class MigrationPlanRepository {

    private static final String BASE_SELECT = """
            SELECT m.id, m.asset_id, a.asset_code, a.asset_name, a.algorithm,
                   r.total_score AS risk_score, r.risk_level AS risk_level,
                   m.priority, m.status, m.target_algorithm, m.deadline,
                   m.implementation_notes, m.updated_at
            FROM migration_plans m
            INNER JOIN assets a ON a.id = m.asset_id
            LEFT JOIN risk_assessments r ON r.asset_id = a.id
            """;

    private final DatabaseManager dbManager;

    public MigrationPlanRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public void upsert(MigrationPlan plan) {
        String sql = """
                INSERT INTO migration_plans (
                    asset_id, priority, status, target_algorithm, deadline, implementation_notes, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(asset_id) DO UPDATE SET
                    priority = excluded.priority,
                    status = excluded.status,
                    target_algorithm = excluded.target_algorithm,
                    deadline = excluded.deadline,
                    implementation_notes = excluded.implementation_notes,
                    updated_at = excluded.updated_at
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, plan.getAssetId());
            ps.setString(2, plan.getPriority().name());
            ps.setString(3, plan.getStatus().name());
            ps.setString(4, plan.getTargetAlgorithm() != null ? plan.getTargetAlgorithm() : "");
            ps.setString(5, plan.getDeadline() != null ? plan.getDeadline().toString() : null);
            ps.setString(6, plan.getImplementationNotes() != null ? plan.getImplementationNotes() : "");
            ps.setString(7, LocalDateTime.now().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to save migration plan for assetId=" + plan.getAssetId(), e);
        }
    }

    public List<MigrationPlan> findAll() {
        String sql = BASE_SELECT + " ORDER BY COALESCE(r.total_score, 0) DESC, a.asset_code ASC";
        List<MigrationPlan> plans = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                plans.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load migration plans", e);
        }
        return plans;
    }

    public Optional<MigrationPlan> findByAssetId(long assetId) {
        String sql = BASE_SELECT + " WHERE m.asset_id = ?";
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
            throw new DataAccessException("Failed to load migration plan for assetId=" + assetId, e);
        }
    }

    public boolean deleteByAssetId(long assetId) {
        String sql = "DELETE FROM migration_plans WHERE asset_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, assetId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete migration plan for assetId=" + assetId, e);
        }
    }

    private static MigrationPlan mapRow(ResultSet rs) throws SQLException {
        MigrationPlan plan = new MigrationPlan();
        plan.setId(rs.getLong("id"));
        plan.setAssetId(rs.getLong("asset_id"));
        plan.setAssetCode(rs.getString("asset_code"));
        plan.setAssetName(rs.getString("asset_name"));
        plan.setCurrentAlgorithm(rs.getString("algorithm"));

        int rawScore = rs.getInt("risk_score");
        if (!rs.wasNull()) {
            plan.setRiskScore(rawScore);
        }
        String riskStr = rs.getString("risk_level");
        if (riskStr != null) {
            plan.setRiskLevel(RiskLevel.fromString(riskStr));
        }

        plan.setPriority(MigrationPriority.fromString(rs.getString("priority")));
        plan.setStatus(MigrationStatus.fromString(rs.getString("status")));
        plan.setTargetAlgorithm(rs.getString("target_algorithm"));

        String deadlineStr = rs.getString("deadline");
        if (deadlineStr != null && !deadlineStr.isBlank()) {
            plan.setDeadline(LocalDate.parse(deadlineStr));
        }
        plan.setImplementationNotes(rs.getString("implementation_notes"));
        plan.setUpdatedAt(LocalDateTime.parse(rs.getString("updated_at")));
        return plan;
    }
}
