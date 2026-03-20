package org.ankush.model;

public class SalariedEmployee extends Employee implements Taxable{
    private final Salary salary;

    public SalariedEmployee(String name, String eid, Department dept, Salary salary){
        super(name,eid,dept);
        if(salary==null) throw  new IllegalArgumentException("Salary can't be null");
        this.salary=salary;
    }

    @Override
    public double calculatePay() {
        double monthly = salary.getBase() + salary.getBonus();
        double annual = monthly*12;

        double annualTax = calculateTax(annual);
        double monthlyTax = annualTax/12.0;

        return monthly-monthlyTax-salary.getDeductions();
    }

    @Override
    public double calculateTax(double annualIncome) {
        if (annualIncome <= 700000) {
            return 0.0;
        }
        double tax = 0.0;
        if (annualIncome > 300000) {
            tax += (Math.min(annualIncome, 700000) - 300000) * 0.05;
        }
        if (annualIncome > 700000) {
            tax += (Math.min(annualIncome, 1000000) - 700000) * 0.10;
        }
        if (annualIncome > 1000000) {
            tax += (Math.min(annualIncome, 1200000) - 1000000) * 0.15;
        }
        if (annualIncome > 1200000) {
            tax += (Math.min(annualIncome, 1500000) - 1200000) * 0.20;
        }
        if (annualIncome > 1500000) {
            tax += (annualIncome - 1500000) * 0.30;
        }

        return tax * 1.04; // cess
    }

    public Salary getSalary() {
        return salary;
    }

    @Override
    public String toString() {
        return super.toString() + "\nPay Type: Salaried\nNet Pay: " + calculatePay();
    }

}
