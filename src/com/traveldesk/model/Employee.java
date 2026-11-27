package com.traveldesk.model;

public class Employee {
    private String empId;
    private String empName;
    private String department;
    private String eligibilityCategory;
    private double expenseLimit;

    private static int totalEmployees = 0;

    public Employee(String empId, String empName, String department, String eligibilityCategory, double expenseLimit) {
        this.empId = empId;
        this.empName = empName;
        this.department = department;
        this.eligibilityCategory = eligibilityCategory;
        this.expenseLimit = expenseLimit;
        totalEmployees++;
    }

    public static int getTotalEmployees() {
        return totalEmployees;
    }

    public String getEmpId() { return empId; }
    public String getEmpName() { return empName; }
    public String getDepartment() { return department; }
    public String getEligibilityCategory() { return eligibilityCategory; }
    public double getExpenseLimit() { return expenseLimit; }

    @Override
    public String toString() {
        return String.format("%-6s | %-14s | Dept: %-13s | Cat: %-9s | Limit: Rs.%8.2f",
                empId, empName, department, eligibilityCategory, expenseLimit);
    }
}