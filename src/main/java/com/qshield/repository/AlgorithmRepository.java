package com.qshield.repository;

import com.qshield.database.DataAccessException;
import com.qshield.database.DatabaseManager;
import com.qshield.model.AlgorithmFamily;
import com.qshield.model.CryptoAlgorithm;
import com.qshield.model.CryptoPurpose;
import com.qshield.model.QuantumThreatCategory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository for QShield's cryptographic algorithm classification catalog.
 */
public class AlgorithmRepository {

    private final DatabaseManager dbManager;

    public AlgorithmRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public void upsertAll(List<CryptoAlgorithm> algorithms) {
        String sql = """
                INSERT INTO algorithms (
                    name, family, purpose, default_key_size, classical_security_bits,
                    classical_security_summary, quantum_threat_category,
                    recommended_migration_action, standardization_status,
                    technical_explanation, reference_source
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(name) DO UPDATE SET
                    family = excluded.family,
                    purpose = excluded.purpose,
                    default_key_size = excluded.default_key_size,
                    classical_security_bits = excluded.classical_security_bits,
                    classical_security_summary = excluded.classical_security_summary,
                    quantum_threat_category = excluded.quantum_threat_category,
                    recommended_migration_action = excluded.recommended_migration_action,
                    standardization_status = excluded.standardization_status,
                    technical_explanation = excluded.technical_explanation,
                    reference_source = excluded.reference_source
                """;
        try (Connection conn = dbManager.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (CryptoAlgorithm alg : algorithms) {
                    ps.setString(1, alg.getName());
                    ps.setString(2, alg.getFamily().name());
                    ps.setString(3, alg.getPurpose().name());
                    ps.setInt(4, alg.getDefaultKeyOrParamSize());
                    ps.setInt(5, alg.getClassicalSecurityBits());
                    ps.setString(6, alg.getClassicalSecuritySummary());
                    ps.setString(7, alg.getQuantumThreatCategory().name());
                    ps.setString(8, alg.getRecommendedMigrationAction());
                    ps.setString(9, alg.getStandardizationStatus());
                    ps.setString(10, alg.getTechnicalExplanation());
                    ps.setString(11, alg.getReferenceSource());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to seed algorithm catalog", e);
        }
    }

    public List<CryptoAlgorithm> findAll() {
        String sql = "SELECT * FROM algorithms ORDER BY name ASC";
        List<CryptoAlgorithm> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load algorithms", e);
        }
        return list;
    }

    public Optional<CryptoAlgorithm> findByNameIgnoreCase(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT * FROM algorithms WHERE LOWER(name) = LOWER(?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to look up algorithm: " + name, e);
        }
    }

    public List<CryptoAlgorithm> findByThreatCategory(QuantumThreatCategory category) {
        String sql = "SELECT * FROM algorithms WHERE quantum_threat_category = ? ORDER BY name ASC";
        List<CryptoAlgorithm> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to filter algorithms by threat category", e);
        }
        return list;
    }

    private static CryptoAlgorithm mapRow(ResultSet rs) throws SQLException {
        return new CryptoAlgorithm(
                rs.getString("name"),
                AlgorithmFamily.fromString(rs.getString("family")),
                CryptoPurpose.fromString(rs.getString("purpose")),
                rs.getInt("default_key_size"),
                rs.getInt("classical_security_bits"),
                rs.getString("classical_security_summary"),
                QuantumThreatCategory.fromString(rs.getString("quantum_threat_category")),
                rs.getString("recommended_migration_action"),
                rs.getString("standardization_status"),
                rs.getString("technical_explanation"),
                rs.getString("reference_source")
        );
    }
}
