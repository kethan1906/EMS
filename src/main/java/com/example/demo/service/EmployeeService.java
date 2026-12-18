package com.example.demo.service;

import java.util.List;

import com.example.demo.dto.EmployeeDTO;
import com.example.demo.entity.Employee;

public interface EmployeeService {

	Employee addEmployee(EmployeeDTO emp);

	Employee getEmployee(int empId);

	Employee updateEmployee(Employee updatedEmp);

	String deleteEmployee(int empId);

	List<Employee> getAllEmployees();

	List<Employee> findBySalaryGreaterThan(int sal);
}
