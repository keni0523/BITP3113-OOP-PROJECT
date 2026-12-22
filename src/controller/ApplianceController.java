package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Appliance;

public class ApplianceController {

    public List<Appliance> searchAppliances(String userId, String keyword, String roomId, boolean showDeletedOnly) {
        List<Appliance> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT a.*, r.room_name FROM appliances a " +
            "LEFT JOIN rooms r ON a.room_id = r.room_id " +
            "WHERE a.user_id = ? AND a.is_deleted = ? "
        );
        List<Object> params = new ArrayList<>();
        params.add(userId);
        params.add(showDeletedOnly ? 1 : 0);

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND LOWER(a.appliance_name) LIKE ? ");
            params.add("%" + keyword.trim().toLowerCase() + "%");
        }
        if (roomId != null && !roomId.isEmpty() && !"ALL".equals(roomId)) {
            sql.append("AND a.room_id = ? ");
            params.add(roomId);
        }
        sql.append("ORDER BY a.appliance_id");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Appliance a = new Appliance(
                        rs.getString("appliance_id"),
                        rs.getString("user_id"),
                        rs.getString("room_id"),
                        rs.getString("appliance_name"),
                        rs.getDouble("wattage"),
                        rs.getDouble("daily_hours"),
                        rs.getInt("quantity"),
                        rs.getInt("is_deleted")
                    );
                    a.setRoomName(rs.getString("room_name"));
                    list.add(a);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addAppliance(Appliance a) {
        if (a == null || a.getApplianceName() == null || a.getApplianceName().trim().isEmpty()
                || a.getWattage() <= 0 || a.getDailyHours() < 0) {
            return false;
        }
        String newId = DBConnection.generateNextId("appliances", "appliance_id", "A");
        String sql = "INSERT INTO appliances " +
                     "(appliance_id, user_id, room_id, appliance_name, wattage, daily_hours, quantity, is_deleted) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, 0)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newId);
            pstmt.setString(2, a.getUserId());
            pstmt.setString(3, a.getRoomId());
            pstmt.setString(4, a.getApplianceName().trim());
            pstmt.setDouble(5, a.getWattage());
            pstmt.setDouble(6, a.getDailyHours());
            pstmt.setInt(7, Math.max(1, a.getQuantity()));
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateAppliance(Appliance a) {
        if (a == null || a.getApplianceId() == null || a.getApplianceName() == null
                || a.getApplianceName().trim().isEmpty() || a.getWattage() <= 0 || a.getDailyHours() < 0) {
            return false;
        }
        String sql = "UPDATE appliances SET room_id = ?, appliance_name = ?, wattage = ?, " +
                     "daily_hours = ?, quantity = ? WHERE appliance_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, a.getRoomId());
            pstmt.setString(2, a.getApplianceName().trim());
            pstmt.setDouble(3, a.getWattage());
            pstmt.setDouble(4, a.getDailyHours());
            pstmt.setInt(5, Math.max(1, a.getQuantity()));
            pstmt.setString(6, a.getApplianceId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean setDeletedStatus(String applianceId, int isDeleted) {
        String sql = "UPDATE appliances SET is_deleted = ? WHERE appliance_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, isDeleted);
            pstmt.setString(2, applianceId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean softDeleteAppliance(String applianceId) {
        return setDeletedStatus(applianceId, 1);
    }

    public boolean restoreAppliance(String applianceId) {
        return setDeletedStatus(applianceId, 0);
    }
}
