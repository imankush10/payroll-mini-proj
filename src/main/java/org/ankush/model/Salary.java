package org.ankush.model;

import java.util.Objects;

public class Salary {
    private final double base;
    private final double bonus;
    private final double deductions;

    public Salary(double base, double bonus, double deductions) {
        if(base < 0) throw new IllegalArgumentException("Base can't be negative");
        if(bonus < 0) throw new IllegalArgumentException("Bonus can't be negative");
        if(deductions < 0 || deductions > base) throw new IllegalArgumentException("Deductions invalid");

        this.base = base;
        this.bonus = bonus;
        this.deductions = deductions;
    }

    public double getBase() {
        return base;
    }

    public double getBonus() {
        return bonus;
    }

    public double getDeductions() {
        return deductions;
    }

    @Override
    public boolean equals(Object o) {
        if(this==o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Salary salary = (Salary) o;
        return Double.compare(base, salary.base) == 0 && Double.compare(bonus, salary.bonus) == 0 && Double.compare(deductions, salary.deductions) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(base,bonus,deductions);
    }
}
