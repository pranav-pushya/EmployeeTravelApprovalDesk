package com.traveldesk.model;

import java.time.LocalDate;

public class TravelRequest {
    private int requestId;
    private String empId;
    private String empName;
    private String department;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    private String purpose;
    private double estimatedBudget;
    private String status;
    private String decisionRemark;

    private static int totalRequestsCreated = 0;

    public TravelRequest(int requestId, String empId, String empName, String department,
                         String destination, LocalDate startDate, LocalDate endDate,
                         String purpose, double estimatedBudget, String status, String decisionRemark) {
        this.requestId = requestId;
        this.empId = empId;
        this.empName = empName;
        this.department = department;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.purpose = purpose;
        this.estimatedBudget = estimatedBudget;
        this.status = status;
        this.decisionRemark = decisionRemark;
        totalRequestsCreated++;
    }

    public static int getTotalRequestsCreated() { return totalRequestsCreated; }

    public int getRequestId() { return requestId; }
    public String getEmpId() { return empId; }
    public String getEmpName() { return empName; }
    public String getDepartment() { return department; }
    public String getDestination() { return destination; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getPurpose() { return purpose; }
    public double getEstimatedBudget() { return estimatedBudget; }
    public String getStatus() { return status; }
    public String getDecisionRemark() { return decisionRemark; }

    @Override
    public String toString() {
        return String.format("ID:%-2d | %-6s (%-12s) | %-10s | %s to %s | Rs.%8.2f | [%-16s] | Note: %s",
                requestId, empId, empName, destination, startDate, endDate, estimatedBudget, status, decisionRemark);
    }
}