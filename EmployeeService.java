package com.example.demo.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.example.demo.dto.EmployeeDTO;
import com.example.demo.entity.Employee;

public interface EmployeeService {

	Employee addEmployee(EmployeeDTO employee);

	/** @throws com.example.demo.exception.EmployeeNotFoundException if the id does not exist */
	Employee getEmployee(int empId);

	/** Updates name, age and salary of an existing employee. */
	Employee updateEmployee(Employee updatedEmployee);

	/** @throws com.example.demo.exception.EmployeeNotFoundException if the id does not exist */
	void deleteEmployee(int empId);

	/** Runs on the async task executor; the controller returns the future to Spring MVC. */
	CompletableFuture<List<Employee>> getAllEmployees();

	List<Employee> findBySalaryGreaterThan(int salary);

	/**
	 * Learning example for the Hibernate first-level cache: loads the same
	 * employee twice inside one transaction. Only the first lookup runs SQL;
	 * the second is served from the persistence context.
	 */
	Employee demonstrateFirstLevelCache(int empId);
}
