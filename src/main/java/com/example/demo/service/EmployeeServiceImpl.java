package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.EmployeeDTO;
import com.example.demo.entity.Employee;
import com.example.demo.jdbcCrud.EmployeeRepo;

import jakarta.transaction.Transactional;

@Service
public class EmployeeServiceImpl implements EmployeeService {

	@Autowired
	EmployeeRepo repo;

	@Override
	public Employee addEmployee(EmployeeDTO empDto) {
		Employee emp = new Employee();
		emp.setName(empDto.getFullName());
		emp.setAge(empDto.getAge());
		emp.setSalary(empDto.getSalary());
		return repo.save(emp);
	}

	@Override
	@Transactional // one transaction, so the first-level cache demo below applies
	public Employee getEmployee(int empId) {
		return testLevel1Cache(empId);
	}

	@Override
	public Employee updateEmployee(Employee updatedEmp) {
		return repo.save(updatedEmp);
	}

	@Override
	public String deleteEmployee(int empId) {
		repo.deleteById(empId);
		return "deleted successfully";
	}

	@Override
	public List<Employee> getAllEmployees() {
		return (List<Employee>) repo.findAll();
	}

	@Override
	public List<Employee> findBySalaryGreaterThan(int sal) {
		return repo.findBySalaryGreaterThan(sal);
	}

	/**
	 * Loads the same employee twice inside one transaction. With
	 * spring.jpa.show-sql=true only the first call prints a SELECT: the second
	 * is served from Hibernate's first-level cache (the persistence context).
	 */
	private Employee testLevel1Cache(int empId) {
		System.out.println(" FIRST DB Call");
		Employee emp1 = findOrThrow(empId);
		System.out.println(emp1.getName());

		System.out.println(" Second DB Call");
		Employee emp2 = findOrThrow(empId);
		System.out.println(emp2.getName());
		return emp2;
	}

	private Employee findOrThrow(int empId) {
		return repo.findById(empId).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee " + empId + " not found"));
	}
}
