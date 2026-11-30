package com.qshield.repository;

import com.qshield.database.DataAccessException;
import com.qshield.database.DatabaseManager;
import com.qshield.model.AssessmentEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC repository for recording and querying assessment activity history.
 */
public class AssessmentHistoryRepository {

    private final DatabaseManager dbManager;

    public AssessmentHistoryRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public void recordEvent(Long assetId, String assetName, String eventType, String summary, Integer scoreSnapshot) {
        String sql = """
                INSERT INTO assessment_history (asset_id, asset_name, event_type, summary, score_snapshot, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (assetId == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setLong(1, assetId);
            }
            ps.setString(2, assetName);
            ps.setString(3, eventType);
            ps.setString(4, summary);
            if (scoreSnapshot == null) {
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(5, scoreSnapshot);
            }
            ps.setString(6, LocalDateTime.now().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to record assessment history event", e);
        }
    }

    public List<AssessmentEvent> findRecent(int limit) {
        String sql = """
                SELECT id, asset_id, asset_name, event_type, summary, score_snapshot, created_at
                FROM assessment_history
                ORDER BY id DESC
                LIMIT ?
                """;
        List<AssessmentEvent> events = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long rawAssetId = rs.getLong("asset_id");
                    Long assetId = rs.wasNull() ? null : rawAssetId;
                    int rawScore = rs.getInt("score_snapshot");
                    Integer score = rs.wasNull() ? null : rawScore;
                    events.add(new AssessmentEvent(
                            rs.getLong("id"),
                            assetId,
                            rs.getString("asset_name"),
                            rs.getString("event_type"),
                            rs.getString("summary"),
                            score,
                            LocalDateTime.parse(rs.getString("created_at"))
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load recent assessment history", e);
        }
        return events;
    }
}
