package com.traveldesk.dao;

import com.traveldesk.model.Employee;
import com.traveldesk.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public List<Employee> fetchAllEmployees() {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM employees ORDER BY emp_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Employee(
                        rs.getString("emp_id"),
                        rs.getString("emp_name"),
                        rs.getString("department"),
                        rs.getString("eligibility_category"),
                        rs.getDouble("expense_limit")
                ));
            }
        } catch (SQLException e) {
            System.out.println("[DB ERROR] " + e.getMessage());
        }
        return list;
    }

    public boolean insertEmployee(Employee emp) {
        String sql = "INSERT INTO employees (emp_id, emp_name, department, eligibility_category, expense_limit) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getEmpId());
            ps.setString(2, emp.getEmpName());
            ps.setString(3, emp.getDepartment());
            ps.setString(4, emp.getEligibilityCategory());
            ps.setDouble(5, emp.getExpenseLimit());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("[DB ERROR] " + e.getMessage());
            return false;
        }
    }
}