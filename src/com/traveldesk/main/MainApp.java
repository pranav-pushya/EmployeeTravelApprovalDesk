package com.traveldesk.main;

import com.traveldesk.exception.*;
import com.traveldesk.service.TravelService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class MainApp {
    public static void main(String[] args) {
        TravelService service = new TravelService();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== EMPLOYEE TRAVEL APPROVAL DESK ===");
            System.out.println("1. Register Employee & Eligibility Category");
            System.out.println("2. View Registered Employees & Limits");
            System.out.println("3. Submit Business Travel Request");
            System.out.println("4. View All Travel Requests");
            System.out.println("5. Update Approval Stage & Decision Remark");
            System.out.println("6. Department Expenses & Pending Approvals Report");
            System.out.println("7. Employee Travel History Report");
            System.out.println("8. Exit");
            System.out.print("Enter choice: ");

            try {
                int ch = Integer.parseInt(sc.nextLine().trim());
                switch (ch) {
                    case 1:
                        System.out.print("Employee ID (e.g., EMP105): ");
                        String id = sc.nextLine();
                        System.out.print("Employee Name: ");
                        String name = sc.nextLine();
                        System.out.print("Department: ");
                        String dept = sc.nextLine();
                        System.out.print("Category (STANDARD / SENIOR / EXECUTIVE): ");
                        String cat = sc.nextLine();
                        
                        service.registerEmployee(id, name, dept, cat);
                        break;
                    case 2:
                        service.viewEmployees();
                        break;
                    case 3:
                        System.out.print("Employee ID: ");
                        String empId = sc.nextLine();
                        System.out.print("Destination: ");
                        String dest = sc.nextLine();
                        System.out.print("Start Date (YYYY-MM-DD): ");
                        LocalDate s = LocalDate.parse(sc.nextLine().trim());
                        System.out.print("End Date (YYYY-MM-DD): ");
                        LocalDate e = LocalDate.parse(sc.nextLine().trim());
                        System.out.print("Purpose: ");
                        String purp = sc.nextLine();
                        System.out.print("Estimated Budget (INR): ");
                        double b = Double.parseDouble(sc.nextLine().trim());
                        service.submitTravelRequest(empId, dest, s, e, purp, b);
                        break;
                    case 4:
                        service.viewAllRequests();
                        break;
                    case 5:
                        service.viewAllRequests();
                        System.out.print("Request ID: ");
                        int rId = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Stage (SUBMITTED / MANAGER_APPROVED / REJECTED / COMPLETED): ");
                        String st = sc.nextLine();
                        System.out.print("Decision Remark: ");
                        String rem = sc.nextLine();
                        service.updateRequestStage(rId, st, rem);
                        break;
                    case 6:
                        service.generateReports();
                        break;
                    case 7:
                        System.out.print("Enter Employee ID for History: ");
                        service.viewEmployeeHistory(sc.nextLine());
                        break;
                    case 8:
                        System.out.println("Exiting...");
                        System.out.println("Exited Employee Travel Approval Desk. Goodbye!");
                        sc.close();
                        return;
                    default:
                        System.out.println("[INVALID] Choose 1-8.");
                }
            } catch (BudgetExceededException | OverlappingTravelException e) {
                System.out.println("[POLICY ALERT] " + e.getMessage());
            } catch (NumberFormatException | DateTimeParseException e) {
                System.out.println("[INPUT ERROR] Invalid number or date (YYYY-MM-DD).");
            }
        }
    }
}