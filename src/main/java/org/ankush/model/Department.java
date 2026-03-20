package org.ankush.model;

public enum Department {
    HR("Human Resources"),
    FINANCE("Finance"),
    IT("Information Technology"),
    SALES("Sales"),
    OPERATIONS("Operations");

    private final String displayName;

    Department(String displayName){
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
