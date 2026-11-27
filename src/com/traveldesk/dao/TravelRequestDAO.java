package com.traveldesk.dao;

import com.traveldesk.model.TravelRequest;
import com.traveldesk.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TravelRequestDAO {

    public List<TravelRequest> fetchAllRequests() {
        List<TravelRequest> list = new ArrayList<>();
        String sql = "SELECT t.*, e.emp_name, e.department FROM travel_requests t " +
                     "JOIN employees e ON t.emp_id = e.emp_id ORDER BY t.request_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new TravelRequest(
                        rs.getInt("request_id"),
                        rs.getString("emp_id"),
                        rs.getString("emp_name"),
                        rs.getString("department"),
                        rs.getString("destination"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getString("purpose"),
                        rs.getDouble("estimated_budget"),
                        rs.getString("status"),
                        rs.getString("decision_remark")
                ));
            }
        } catch (SQLException e) {
            System.out.println("[DB ERROR] " + e.getMessage());
        }
        return list;
    }

    public boolean insertRequest(TravelRequest req) {
        String sql = "INSERT INTO travel_requests (emp_id, destination, start_date, end_date, purpose, estimated_budget, status, decision_remark) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, req.getEmpId());
            ps.setString(2, req.getDestination());
            ps.setDate(3, Date.valueOf(req.getStartDate()));
            ps.setDate(4, Date.valueOf(req.getEndDate()));
            ps.setString(5, req.getPurpose());
            ps.setDouble(6, req.getEstimatedBudget());
            ps.setString(7, req.getStatus());
            ps.setString(8, req.getDecisionRemark());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("[DB ERROR] " + e.getMessage());
            return false;
        }
    }

    public boolean updateStage(int requestId, String newStatus, String remark) {
        String sql = "UPDATE travel_requests SET status = ?, decision_remark = ? WHERE request_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setString(2, remark);
            ps.setInt(3, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("[DB ERROR] " + e.getMessage());
            return false;
        }
    }
}