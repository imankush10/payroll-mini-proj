package org.ankush.ui;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

import org.ankush.exception.DataAccessException;
import org.ankush.factory.EmployeeFactory;
import org.ankush.model.Department;
import org.ankush.model.Employee;
import org.ankush.service.PayrollService;
import org.ankush.util.BackupTask;

public class ConsoleUI {
    private final PayrollService payrollService;
    private final Thread backupThread;
    private final BackupTask backupTask;
    private final EmployeeFactory employeeFactory;
    private final Scanner scanner;

    public ConsoleUI(PayrollService payrollService, Thread backupThread, BackupTask backupTask) {
        if (payrollService == null) {
            throw new IllegalArgumentException("PayrollService can not be null");
        }
        if (backupThread == null) {
            throw new IllegalArgumentException("Backup thread can not be null");
        }
        if (backupTask == null) {
            throw new IllegalArgumentException("Backup task can not be null");
        }
        this.payrollService = payrollService;
        this.backupThread = backupThread;
        this.backupTask = backupTask;
        this.employeeFactory = new EmployeeFactory();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("Payroll Console Started");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose option: ");
            try {
                switch (choice) {
                    case 1 -> addEmployeeFlow();
                    case 2 -> findEmployeeFlow();
                    case 3 -> listEmployeesFlow();
                    case 4 -> updateEmployeeFlow();
                    case 5 -> deleteEmployeeFlow();
                    case 6 -> showTotalPayrollFlow();
                    case 7 -> showTopEarnerFlow();
                    case 8 -> showBackupStatusFlow();
                    case 9 -> toggleBackupFlow();
                    case 0 -> {
                        running = false;
                        System.out.println("Exiting payroll console.");
                    }
                    default -> System.out.println("Invalid option. Try again.");
                }
            } catch (DataAccessException ex) {
                Throwable root = ex.getCause();
                String rootCause = root != null ? root.toString() : "unknown";
                System.out.println("Database error: " + ex.getMessage() + " | cause: " + rootCause);
            } catch (IllegalArgumentException ex) {
                System.out.println("Input error: " + ex.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n===== Payroll Menu =====");
        System.out.println("1. Add Employee");
        System.out.println("2. Find Employee By ID");
        System.out.println("3. List All Employees");
        System.out.println("4. Update Employee");
        System.out.println("5. Delete Employee");
        System.out.println("6. Calculate Total Payroll");
        System.out.println("7. Show Top Earner");
        System.out.println("8. Show Backup Status");
        System.out.println("9. Toggle Backup On/Off");
        System.out.println("0. Exit");
    }

    private void addEmployeeFlow() {
        Employee employee = readEmployeeDetails(false, null);
        payrollService.addEmployee(employee);
        System.out.println("Employee added successfully.");
    }

    private void findEmployeeFlow() {
        String eid = readRequiredString("Enter Employee ID: ");
        Optional<Employee> employee = payrollService.findEmployee(eid);
        if (employee.isPresent()) {
            System.out.println(employee.get());
        } else {
            System.out.println("Employee not found.");
        }
    }

    private void listEmployeesFlow() {
        List<Employee> employees = payrollService.getAllEmployees();
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        employees.forEach(e -> {
            System.out.println("----------------");
            System.out.println(e);
        });
    }

    private void updateEmployeeFlow() {
        String eid = readRequiredString("Enter Employee ID to update: ");
        if (payrollService.findEmployee(eid).isEmpty()) {
            System.out.println("Employee not found.");
            return;
        }

        Employee updatedEmployee = readEmployeeDetails(true, eid);
        payrollService.updateEmployee(updatedEmployee);
        System.out.println("Employee updated successfully.");
    }

    private void deleteEmployeeFlow() {
        String eid = readRequiredString("Enter Employee ID to delete: ");
        payrollService.removeEmployee(eid);
        System.out.println("Employee deleted if present.");
    }

    private void showTotalPayrollFlow() {
        double total = payrollService.calculateTotalPayroll();
        System.out.printf(Locale.US, "Total Payroll: %.2f%n", total);
    }

    private void showTopEarnerFlow() {
        Optional<Employee> topEarner = payrollService.getTopEarner();
        if (topEarner.isPresent()) {
            System.out.println("Top Earner:");
            System.out.println(topEarner.get());
        } else {
            System.out.println("No employees found.");
        }
    }


    private void showBackupStatusFlow() {
        System.out.println("Backup Thread: " + backupThread.getName());
        System.out.println("Daemon: " + backupThread.isDaemon());
        System.out.println("Alive: " + backupThread.isAlive());
        System.out.println("Enabled: " + backupTask.isBackupEnabled());
        System.out.println("Backup File: payroll_backup.csv");
        System.out.println("Interval: 30 seconds");
    }

    private void toggleBackupFlow() {
        boolean current = backupTask.isBackupEnabled();
        backupTask.setBackupEnabled(!current);
        System.out.println("Background backup is now " + (!current ? "ON" : "OFF") + ".");
    }

    private Employee readEmployeeDetails(boolean isUpdate, String fixedEid) {
        String name = readRequiredString("Enter name: ");
        String eid = isUpdate ? fixedEid : readRequiredString("Enter employee ID: ");
        Department department = readDepartment("Enter department (HR, FINANCE, IT, SALES, OPERATIONS): ");

        int typeChoice = readInt("Choose type (1 = SALARIED, 2 = HOURLY): ");
        if (typeChoice == 1) {
            double base = readNonNegativeDouble("Enter base salary: ");
            double bonus = readNonNegativeDouble("Enter bonus: ");
            double deductions = readNonNegativeDouble("Enter deductions: ");
            return employeeFactory.createSalariedEmployee(name, eid, department, base, bonus, deductions);
        }
        if (typeChoice == 2) {
            double hourlyRate = readPositiveDouble("Enter hourly rate: ");
            double hoursWorked = readNonNegativeDouble("Enter hours worked: ");
            return employeeFactory.createHourlyEmployee(name, eid, department, hourlyRate, hoursWorked);
        }

        throw new IllegalArgumentException("Employee type must be 1 or 2");
    }

    private String readRequiredString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine();
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
            System.out.println("Value can not be empty.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine();
            try {
                return Integer.parseInt(raw.trim());
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private double readPositiveDouble(String prompt) {
        while (true) {
            double value = readDouble(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Value must be greater than zero.");
        }
    }

    private double readNonNegativeDouble(String prompt) {
        while (true) {
            double value = readDouble(prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("Value can not be negative.");
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine();
            try {
                return Double.parseDouble(raw.trim());
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private Department readDepartment(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine();
            try {
                return Department.valueOf(raw.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                System.out.println("Invalid department. Allowed: HR, FINANCE, IT, SALES, OPERATIONS");
            }
        }
    }
}
