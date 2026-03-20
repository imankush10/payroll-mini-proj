package org.ankush.model;

import java.util.Objects;

public abstract class Employee {
    private String name;
    private String eid;
    private Department dept;

    public Employee(String name, String eid, Department dept) {
       setName(name);
       setDept(dept);
       setEid(eid);
    }

    public String getName(){
        return name;
    }

    public void setName(String name) {
        if(name==null || name.trim().isEmpty()){
            throw new IllegalArgumentException(("Name can not be null or empty"));
        }
        this.name = name.trim();
    }

    public String getEid() {
        return eid;
    }

    public void setEid(String eid) {
        if(eid==null || eid.trim().isEmpty()){
            throw new IllegalArgumentException(("EID can not be null or empty"));
        }
        this.eid = eid.trim();
    }

    public Department getDept() {
        return dept;
    }

    public void setDept(Department dept) {
        if(dept==null){
            throw new IllegalArgumentException("Department can not be null");
        }
        this.dept = dept;
    }
    public abstract double calculatePay();

    @Override
    public String toString(){
        return "Employee name: " + this.name + "\nEmployee eid: " + this.eid + "\nEmployee dept: " + this.dept;
    }

    @Override
    public boolean equals(Object o){
        if(this==o) return true;
        if(o==null || getClass()!=o.getClass()) return false;
        Employee e = (Employee) o;
        return eid.equals(e.eid);
    }
    @Override
    public int hashCode(){
        return Objects.hash(eid);
    }
}
