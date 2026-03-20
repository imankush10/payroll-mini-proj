package org.ankush.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.ankush.exception.DataAccessException;
import org.ankush.model.Department;
import org.ankush.model.Employee;
import org.ankush.model.HourlyEmployee;
import org.ankush.model.SalariedEmployee;
import org.ankush.model.Salary;
import org.ankush.util.DatabaseConnection;

public class PostgresDAO implements EmployeeDAO{

    @Override
    public void save(Employee e) {
        String sql = "INSERT INTO emp(eid, name, dept, type, base_salary, bonus, deductions, hourly_rate, hours_worked) VALUES(?,?,?,?,?,?,?,?,?)";
        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setString(1,e.getEid());
            preparedStatement.setString(2,e.getName());
            preparedStatement.setString(3,e.getDept().name());

            if(e instanceof SalariedEmployee se) {
                preparedStatement.setString(4,"SALARIED");
                preparedStatement.setDouble(5,se.getSalary().getBase());
                preparedStatement.setDouble(6,se.getSalary().getBonus());
                preparedStatement.setDouble(7,se.getSalary().getDeductions());
                preparedStatement.setNull(8, Types.DOUBLE);
                preparedStatement.setNull(9,Types.DOUBLE);
            }
            else if(e instanceof HourlyEmployee he) {
                preparedStatement.setString(4,"HOURLY");
                preparedStatement.setNull(5,Types.DOUBLE);
                preparedStatement.setNull(6,Types.DOUBLE);
                preparedStatement.setNull(7,Types.DOUBLE);
                preparedStatement.setDouble(8,he.getHourlyRate());
                preparedStatement.setDouble(9,he.getHoursWorked());
            }
            else {
                throw new IllegalArgumentException("Unsupported employee type");
            }

            preparedStatement.executeUpdate();  
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to save employee", ex);
        }
    }

    @Override
    public Optional<Employee> getById(String eid) {
        if (eid == null || eid.trim().isEmpty()) {
            throw new IllegalArgumentException("EID can not be null or empty");
        }

        String sql = "SELECT * FROM emp WHERE eid = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, eid.trim());
            try (ResultSet rs = preparedStatement.executeQuery()) {
                if(rs.next()) return Optional.of(mapToEmployee(rs));
                else return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch employee by id", ex);
        }
    }

    @Override
    public List<Employee> getAll() {
        String sql = "SELECT * FROM emp";
        List<Employee> employees = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                employees.add(mapToEmployee(resultSet));
            }
            return employees;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch all employees", ex);
        }
    }

    @Override
    public void update(Employee e) {
        if (e == null) {
            throw new IllegalArgumentException("Employee can not be null");
        }

        String sql = "UPDATE emp SET name = ?, dept = ?, type = ?, base_salary = ?, bonus = ?, deductions = ?, hourly_rate = ?, hours_worked = ? WHERE eid = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, e.getName());
            preparedStatement.setString(2, e.getDept().name());

            if (e instanceof SalariedEmployee se) {
                preparedStatement.setString(3, "SALARIED");
                preparedStatement.setDouble(4, se.getSalary().getBase());
                preparedStatement.setDouble(5, se.getSalary().getBonus());
                preparedStatement.setDouble(6, se.getSalary().getDeductions());
                preparedStatement.setNull(7, Types.DOUBLE);
                preparedStatement.setNull(8, Types.DOUBLE);
            } else if (e instanceof HourlyEmployee he) {
                preparedStatement.setString(3, "HOURLY");
                preparedStatement.setNull(4, Types.DOUBLE);
                preparedStatement.setNull(5, Types.DOUBLE);
                preparedStatement.setNull(6, Types.DOUBLE);
                preparedStatement.setDouble(7, he.getHourlyRate());
                preparedStatement.setDouble(8, he.getHoursWorked());
            } else {
                throw new IllegalArgumentException("Unsupported employee type");
            }

            preparedStatement.setString(9, e.getEid());
            preparedStatement.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update employee", ex);
        }

    }

    @Override
    public void delete(String eid) {
        if (eid == null || eid.trim().isEmpty()) {
            throw new IllegalArgumentException("EID can not be null or empty");
        }

        String sql = "DELETE FROM emp WHERE eid = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, eid.trim());
            preparedStatement.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete employee", ex);
        }

    }

    private Employee mapToEmployee(ResultSet resultSet) throws SQLException {
        String name = resultSet.getString("name");
        String eid = resultSet.getString("eid");
        Department department = Department.valueOf(resultSet.getString("dept"));
        String type = resultSet.getString("type");

        if ("SALARIED".equalsIgnoreCase(type)) {
            Salary salary = new Salary(
                    resultSet.getDouble("base_salary"),
                    resultSet.getDouble("bonus"),
                    resultSet.getDouble("deductions")
            );
            return new SalariedEmployee(name, eid, department, salary);
        }

        if ("HOURLY".equalsIgnoreCase(type)) {
            return new HourlyEmployee(
                    name,
                    eid,
                    department,
                    resultSet.getDouble("hourly_rate"),
                    resultSet.getDouble("hours_worked")
            );
        }

        throw new IllegalArgumentException("Unsupported employee type in database: " + type);
    }
}
