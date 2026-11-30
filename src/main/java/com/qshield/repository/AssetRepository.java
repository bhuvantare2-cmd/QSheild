package com.qshield.repository;

import com.qshield.database.DataAccessException;
import com.qshield.database.DatabaseManager;
import com.qshield.model.AssetType;
import com.qshield.model.CryptoAsset;
import com.qshield.model.ExposureLevel;
import com.qshield.model.MigrationStatus;
import com.qshield.model.RiskLevel;
import com.qshield.model.SensitivityLevel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository providing full CRUD, search, and multi-criteria filtering for {@link CryptoAsset}.
 */
public class AssetRepository {

    private static final String BASE_SELECT = """
            SELECT a.id, a.asset_code, a.asset_name, a.asset_type, a.algorithm, a.key_size,
                   a.usage, a.data_sensitivity, a.data_lifetime_years, a.exposure_level,
                   a.owner_department, a.date_added, a.notes,
                   r.total_score AS risk_score, r.risk_level AS risk_level,
                   m.status AS migration_status
            FROM assets a
            LEFT JOIN risk_assessments r ON r.asset_id = a.id
            LEFT JOIN migration_plans m ON m.asset_id = a.id
            """;

    private final DatabaseManager dbManager;

    public AssetRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public List<CryptoAsset> findAll() {
        return searchAndFilter(null, null, null, null);
    }

    public Optional<CryptoAsset> findById(long id) {
        String sql = BASE_SELECT + " WHERE a.id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch asset by id: " + id, e);
        }
    }

    /**
     * Searches and filters assets using parameterized SQL predicates.
     */
    public List<CryptoAsset> searchAndFilter(
            String searchText,
            AssetType categoryFilter,
            String algorithmFilter,
            RiskLevel riskFilter
    ) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (searchText != null && !searchText.isBlank()) {
            sql.append(" AND (LOWER(a.asset_code) LIKE ? OR LOWER(a.asset_name) LIKE ? "
                    + "OR LOWER(a.algorithm) LIKE ? OR LOWER(a.owner_department) LIKE ? "
                    + "OR LOWER(a.usage) LIKE ? OR LOWER(COALESCE(a.notes, '')) LIKE ?)");
            String pattern = "%" + searchText.trim().toLowerCase() + "%";
            for (int i = 0; i < 6; i++) {
                params.add(pattern);
            }
        }

        if (categoryFilter != null) {
            sql.append(" AND a.asset_type = ?");
            params.add(categoryFilter.name());
        }

        if (algorithmFilter != null && !algorithmFilter.isBlank() && !"All".equalsIgnoreCase(algorithmFilter)) {
            sql.append(" AND LOWER(a.algorithm) = ?");
            params.add(algorithmFilter.trim().toLowerCase());
        }

        if (riskFilter != null) {
            sql.append(" AND r.risk_level = ?");
            params.add(riskFilter.name());
        }

        sql.append(" ORDER BY a.id ASC");

        List<CryptoAsset> results = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to query cryptographic assets", e);
        }
        return results;
    }

    public CryptoAsset insert(CryptoAsset asset) {
        String sql = """
                INSERT INTO assets (
                    asset_code, asset_name, asset_type, algorithm, key_size,
                    usage, data_sensitivity, data_lifetime_years, exposure_level,
                    owner_department, date_added, notes
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindAssetParameters(ps, asset);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    asset.setId(keys.getLong(1));
                }
            }
            return asset;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert asset: " + asset.getAssetName(), e);
        }
    }

    public void update(CryptoAsset asset) {
        String sql = """
                UPDATE assets SET
                    asset_code = ?, asset_name = ?, asset_type = ?, algorithm = ?, key_size = ?,
                    usage = ?, data_sensitivity = ?, data_lifetime_years = ?, exposure_level = ?,
                    owner_department = ?, date_added = ?, notes = ?
                WHERE id = ?
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindAssetParameters(ps, asset);
            ps.setLong(13, asset.getId());
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new DataAccessException("Asset not found for update, id=" + asset.getId());
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update asset id=" + asset.getId(), e);
        }
    }

    public boolean deleteById(long id) {
        String sql = "DELETE FROM assets WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete asset id=" + id, e);
        }
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM assets";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count assets", e);
        }
    }

    public String generateNextAssetCode() {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 FROM assets";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            long nextNum = rs.next() ? rs.getLong(1) : 1;
            String candidate = String.format("AST-%04d", nextNum);
            while (existsByAssetCode(conn, candidate)) {
                nextNum++;
                candidate = String.format("AST-%04d", nextNum);
            }
            return candidate;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to generate next asset code", e);
        }
    }

    private boolean existsByAssetCode(Connection conn, String code) throws SQLException {
        String sql = "SELECT 1 FROM assets WHERE asset_code = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static void bindAssetParameters(PreparedStatement ps, CryptoAsset asset) throws SQLException {
        ps.setString(1, asset.getAssetCode());
        ps.setString(2, asset.getAssetName());
        ps.setString(3, asset.getAssetType().name());
        ps.setString(4, asset.getAlgorithm());
        ps.setInt(5, asset.getKeySize());
        ps.setString(6, asset.getUsage());
        ps.setString(7, asset.getDataSensitivity().name());
        ps.setInt(8, asset.getDataLifetimeYears());
        ps.setString(9, asset.getExposureLevel().name());
        ps.setString(10, asset.getOwnerDepartment());
        ps.setString(11, (asset.getDateAdded() != null ? asset.getDateAdded() : LocalDate.now()).toString());
        ps.setString(12, asset.getNotes() != null ? asset.getNotes() : "");
    }

    private static CryptoAsset mapRow(ResultSet rs) throws SQLException {
        CryptoAsset asset = new CryptoAsset(
                rs.getLong("id"),
                rs.getString("asset_code"),
                rs.getString("asset_name"),
                AssetType.fromString(rs.getString("asset_type")),
                rs.getString("algorithm"),
                rs.getInt("key_size"),
                rs.getString("usage"),
                SensitivityLevel.fromString(rs.getString("data_sensitivity")),
                rs.getInt("data_lifetime_years"),
                ExposureLevel.fromString(rs.getString("exposure_level")),
                rs.getString("owner_department"),
                LocalDate.parse(rs.getString("date_added")),
                rs.getString("notes")
        );

        int rawScore = rs.getInt("risk_score");
        if (!rs.wasNull()) {
            asset.setLatestRiskScore(rawScore);
        }
        String riskLevelStr = rs.getString("risk_level");
        if (riskLevelStr != null) {
            asset.setLatestRiskLevel(RiskLevel.fromString(riskLevelStr));
        }
        String migrationStatusStr = rs.getString("migration_status");
        if (migrationStatusStr != null) {
            asset.setMigrationStatus(MigrationStatus.fromString(migrationStatusStr));
        }
        return asset;
    }
}
