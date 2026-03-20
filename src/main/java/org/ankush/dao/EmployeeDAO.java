package org.ankush.dao;

import org.ankush.model.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeDAO {
    void save(Employee e);
    Optional<Employee> getById(String eid);
    List<Employee> getAll();
    void update(Employee e);
    void delete(String eid);
}
