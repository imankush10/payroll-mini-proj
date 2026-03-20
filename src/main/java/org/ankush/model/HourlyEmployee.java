package org.ankush.model;

public class HourlyEmployee extends Employee{

    private double hourlyRate;
    private double hoursWorked;

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        if(hourlyRate<=0) throw new IllegalArgumentException("Invalid hourly rates");
        this.hourlyRate = hourlyRate;
    }

    public double getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(double hoursWorked) {
        if(hoursWorked<0) throw new IllegalArgumentException("Invalid hours worked");
        this.hoursWorked = hoursWorked;
    }

    public HourlyEmployee(String name, String eid, Department dept, double hourlyRate, double hoursWorked){
        super(name,eid,dept);
        setHourlyRate(hourlyRate);
        setHoursWorked(hoursWorked);
    }

    @Override
    public double calculatePay() {
        return hoursWorked*hourlyRate;
    }
    @Override
    public String toString() {
        return super.toString() + "\nPay Type: Hourly\nNet Pay: " + calculatePay();
    }
}
