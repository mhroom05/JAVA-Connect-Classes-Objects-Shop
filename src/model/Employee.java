package model;

import main.Logable;

public class Employee extends Person implements Logable {

    private int employeeId;
    private String password;

    public static final int EMPLOYEE_ID = 123;
    public static final String PASSWORD = "test";
    public static final String EMPLOYEE_NAME = "test";

    public Employee(String name, int employeeId, String password) {
        super(name);
        this.employeeId = employeeId;
        this.password = password;
    }

    @Override
    public boolean login(int user, String password) {
        return user == EMPLOYEE_ID && PASSWORD.equals(password);
    }

    public int getEmployeeId() { return employeeId; }
}
