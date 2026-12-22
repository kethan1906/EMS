package com.example.demo.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.example.demo.entity.Employee;

/**
 * Spring Data JPA repository. CRUD methods come from {@link CrudRepository};
 * {@link #findBySalaryGreaterThan(int)} is a derived query method.
 */
public interface EmployeeRepository extends CrudRepository<Employee, Integer> {

	List<Employee> findBySalaryGreaterThan(int salary);

	// The same query written by hand, for reference:
	//   JPQL   : @Query("select e from emp_table e where e.salary > ?1")
	//   Native : @NativeQuery("select * from emp_table where salary > ?1")
}
