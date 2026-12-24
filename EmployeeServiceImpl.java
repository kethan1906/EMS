package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.EmployeeDTO;
import com.example.demo.entity.Employee;
import com.example.demo.exception.EmployeeNotFoundException;
import com.example.demo.repository.EmployeeRepository;

@Service
public class EmployeeServiceImpl implements EmployeeService {

	private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);

	private final EmployeeRepository repository;

	public EmployeeServiceImpl(EmployeeRepository repository) {
		this.repository = repository;
	}

	@Override
	@Transactional
	public Employee addEmployee(EmployeeDTO dto) {
		Employee employee = new Employee();
		employee.setName(dto.getFullName().trim());
		employee.setAge(dto.getAge());
		employee.setSalary(dto.getSalary());
		return repository.save(employee);
	}

	@Override
	@Transactional(readOnly = true)
	public Employee getEmployee(int empId) {
		return findOrThrow(empId);
	}

	@Override
	@Transactional
	public Employee updateEmployee(Employee updatedEmployee) {
		// Load the existing row first: saving a detached entity with an unknown id
		// would silently INSERT a new employee instead of reporting the mistake.
		Employee existing = findOrThrow(updatedEmployee.getEmpid());
		existing.setName(updatedEmployee.getName().trim());
		existing.setAge(updatedEmployee.getAge());
		existing.setSalary(updatedEmployee.getSalary());
		return repository.save(existing);
	}

	@Override
	@Transactional
	public void deleteEmployee(int empId) {
		// CrudRepository.deleteById silently ignores unknown ids, so check first.
		if (!repository.existsById(empId)) {
			throw new EmployeeNotFoundException(empId);
		}
		repository.deleteById(empId);
	}

	@Async
	@Override
	public CompletableFuture<List<Employee>> getAllEmployees() {
		log.debug("Loading all employees on thread {}", Thread.currentThread().getName());
		List<Employee> employees = new ArrayList<>();
		repository.findAll().forEach(employees::add);
		return CompletableFuture.completedFuture(employees);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Employee> findBySalaryGreaterThan(int salary) {
		return repository.findBySalaryGreaterThan(salary);
	}

	@Override
	@Transactional(readOnly = true)
	public Employee demonstrateFirstLevelCache(int empId) {
		log.info("First lookup of employee {} (SQL is executed)", empId);
		Employee first = findOrThrow(empId);
		log.info("Second lookup of employee {} (served from the persistence context)", empId);
		Employee second = findOrThrow(empId);
		log.info("Same Java object returned both times: {}", first == second);
		return second;
	}

	private Employee findOrThrow(int empId) {
		return repository.findById(empId).orElseThrow(() -> new EmployeeNotFoundException(empId));
	}
}
