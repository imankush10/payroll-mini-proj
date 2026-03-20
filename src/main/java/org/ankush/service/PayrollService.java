package org.ankush.service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.ankush.dao.EmployeeDAO;
import org.ankush.model.Employee;

public class PayrollService {
    private final EmployeeDAO employeeDAO;

    public PayrollService(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
    }

    public void addEmployee(Employee e){
        if(e==null) throw new IllegalArgumentException("Invalid argument");
        employeeDAO.save(e);
    }

    public Optional<Employee> findEmployee(String eid){
        if(eid == null || eid.trim().isEmpty()) throw new IllegalArgumentException("Invalid argument");
        return employeeDAO.getById(eid.trim());
    }

    public List<Employee> getAllEmployees() {
        return employeeDAO.getAll();
    }

    public void updateEmployee(Employee e) {
        if (e == null) throw new IllegalArgumentException("Invalid argument");
        employeeDAO.update(e);
    }

    public void removeEmployee(String eid){
        if(eid == null || eid.trim().isEmpty()) throw new IllegalArgumentException("Invalid argument");
        employeeDAO.delete(eid.trim());
    }

    public double calculateTotalPayroll(){
        return employeeDAO.getAll().stream()
                .mapToDouble(Employee::calculatePay)
                .sum();
    }

    public Optional<Employee> getTopEarner(){
        return employeeDAO.getAll().stream().max(Comparator.comparing(Employee::calculatePay));
    }
}
