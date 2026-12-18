package com.example.demo.jdbcCrud;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.example.demo.entity.Employee;

public interface EmployeeRepo extends CrudRepository<Employee, Integer> {

	// Derived query: Spring Data JPA builds "WHERE salary > ?" from the method name.
	List<Employee> findBySalaryGreaterThan(int sal);
}
