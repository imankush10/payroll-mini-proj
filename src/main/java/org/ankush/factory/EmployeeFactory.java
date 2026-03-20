package org.ankush.factory;

import org.ankush.model.*;

public class EmployeeFactory {
    public Employee createSalariedEmployee(String name,String eid, Department dept, double base, double bonus, double deductions){
        Salary salary = new Salary(base,bonus,deductions);
        return new SalariedEmployee(name,eid,dept, salary);
    }
    public Employee createHourlyEmployee(String name, String eid, Department dept, double hourlyRate, double hoursWorked){
        return new HourlyEmployee(name,eid,dept,hourlyRate,hoursWorked);
    }
}
