package com.traveldesk.service;

import com.traveldesk.dao.EmployeeDAO;
import com.traveldesk.dao.TravelRequestDAO;
import com.traveldesk.exception.BudgetExceededException;
import com.traveldesk.exception.OverlappingTravelException;
import com.traveldesk.model.Employee;
import com.traveldesk.model.TravelRequest;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TravelService {
    private final EmployeeDAO empDao = new EmployeeDAO();
    private final TravelRequestDAO reqDao = new TravelRequestDAO();

    private final Map<String, Employee> employeeMap = new HashMap<>();
    private final List<TravelRequest> requestList = new ArrayList<>();

    public TravelService() {
        refreshCache();
    }

    public void refreshCache() {
        employeeMap.clear();
        requestList.clear();
        for (Employee e : empDao.fetchAllEmployees()) {
            employeeMap.put(e.getEmpId().toUpperCase(), e);
        }
        requestList.addAll(reqDao.fetchAllRequests());
    }

    public void registerEmployee(String empId, String name, String dept, String category) {
        String id = empId.trim().toUpperCase();
        if (employeeMap.containsKey(id)) {
            System.out.println("[ALERT] Employee ID " + id + " already exists.");
            return;
        }
        String cat = category.trim().toUpperCase();
        double limit;
        switch (cat) {
            case "STANDARD":  limit = 20000.00; break;
            case "SENIOR":    limit = 35000.00; break;
            case "EXECUTIVE": limit = 50000.00; break;
            default:          limit = -1;
        }
        if (limit < 0) {
            System.out.println("[INVALID] Category must be STANDARD, SENIOR, or EXECUTIVE.");
            return;
        }
        if (empDao.insertEmployee(new Employee(id, name.trim(), dept.trim(), cat, limit))) {
            refreshCache();
            System.out.printf("[SUCCESS] Employee %s registered (%s | Limit: Rs.%.2f)%n", id, cat, limit);
        }
    }

    public void viewEmployees() {
        System.out.println("\n--- REGISTERED EMPLOYEES & LIMITS ---");
        employeeMap.values().forEach(System.out::println);
    }

    public void submitTravelRequest(String empId, String dest, LocalDate start, LocalDate end, String purpose, double budget)
            throws BudgetExceededException, OverlappingTravelException {
        String id = empId.trim().toUpperCase();
        Employee emp = employeeMap.get(id);
        if (emp == null) {
            System.out.println("[ERROR] Unregistered Employee ID! Register employee first (Option 1).");
            return;
        }
        if (end.isBefore(start)) {
            System.out.println("[DATE ERROR] End date cannot be before start date.");
            return;
        }
        if (budget > emp.getExpenseLimit()) {
            throw new BudgetExceededException(String.format(
                "Budget Rs.%.2f exceeds %s (%s) limit of Rs.%.2f",
                budget, emp.getEmpName(), emp.getEligibilityCategory(), emp.getExpenseLimit()
            ));
        }
        boolean overlaps = requestList.stream()
                .filter(r -> r.getEmpId().equals(id) && !r.getStatus().equals("REJECTED"))
                .anyMatch(r -> !end.isBefore(r.getStartDate()) && !start.isAfter(r.getEndDate()));
        if (overlaps) {
            throw new OverlappingTravelException("Overlapping travel dates detected for employee " + id);
        }

        TravelRequest req = new TravelRequest(0, id, emp.getEmpName(), emp.getDepartment(),
                dest.trim(), start, end, purpose.trim(), budget, "SUBMITTED", "Awaiting Manager Review");
        if (reqDao.insertRequest(req)) {
            refreshCache();
            System.out.println("[SUCCESS] Travel Request saved with stage: SUBMITTED");
        }
    }

    public void viewAllRequests() {
        System.out.println("\n--- ALL TRAVEL REQUESTS ---");
        requestList.forEach(System.out::println);
    }

    public void updateRequestStage(int reqId, String stage, String remark) {
        String st = stage.trim().toUpperCase();
        List<String> allowed = Arrays.asList("SUBMITTED", "MANAGER_APPROVED", "REJECTED", "COMPLETED");
        if (!allowed.contains(st)) {
            System.out.println("[INVALID] Allowed stages: " + allowed);
            return;
        }
        if (reqDao.updateStage(reqId, st, remark.trim())) {
            refreshCache();
            System.out.println("[UPDATED] Request ID " + reqId + " -> " + st);
        } else {
            System.out.println("[NOT FOUND] Invalid Request ID.");
        }
    }

    public void generateReports() {
        System.out.println("\n=======================================================");
        System.out.println("         TRAVEL GOVERNANCE & ANALYTICS REPORT          ");
        System.out.println("=======================================================");

        long pending = requestList.stream().filter(r -> r.getStatus().equals("SUBMITTED")).count();
        System.out.println("Pending Approvals (SUBMITTED) : " + pending);
        System.out.println("Total Employee Objects        : " + Employee.getTotalEmployees());
        System.out.println("Total TravelRequest Objects   : " + TravelRequest.getTotalRequestsCreated());

        System.out.println("\n1) Department-Wise Approved/Completed Expenses:");
        Map<String, Double> deptExpenses = requestList.stream()
                .filter(r -> r.getStatus().equals("MANAGER_APPROVED") || r.getStatus().equals("COMPLETED"))
                .collect(Collectors.groupingBy(
                        TravelRequest::getDepartment,
                        Collectors.summingDouble(TravelRequest::getEstimatedBudget)
                ));
        deptExpenses.forEach((dept, sum) -> System.out.printf("   * %-16s : Rs. %.2f%n", dept, sum));
        System.out.println("=======================================================");
    }

    public void viewEmployeeHistory(String empId) {
        String id = empId.trim().toUpperCase();
        List<TravelRequest> history = requestList.stream()
                .filter(r -> r.getEmpId().equals(id))
                .sorted(Comparator.comparing(TravelRequest::getStartDate).reversed())
                .collect(Collectors.toList());
        System.out.println("\n--- TRAVEL HISTORY FOR " + id + " ---");
        if (history.isEmpty()) {
            System.out.println("No travel records found.");
        } else {
            history.forEach(System.out::println);
        }
    }
}