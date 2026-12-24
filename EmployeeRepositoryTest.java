package com.example.demo.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.demo.entity.Employee;

/** Repository against a real (in-memory H2) database. Each test is rolled back. */
@DataJpaTest
@ActiveProfiles("test")
class EmployeeRepositoryTest {

	@Autowired
	private EmployeeRepository repository;

	@Test
	void saveGeneratesAnIdAndFindByIdReturnsTheRow() {
		Employee saved = repository.save(new Employee(0, "Meera", 28, 52000));

		assertThat(saved.getEmpid()).isPositive();
		assertThat(repository.findById(saved.getEmpid())).get()
				.extracting(Employee::getName, Employee::getAge, Employee::getSalary)
				.containsExactly("Meera", 28, 52000);
	}

	@Test
	void findBySalaryGreaterThanIsStrictlyGreater() {
		repository.save(new Employee(0, "Low", 30, 30000));
		repository.save(new Employee(0, "Exact", 30, 50000));
		repository.save(new Employee(0, "High", 30, 90000));

		assertThat(repository.findBySalaryGreaterThan(50000))
				.extracting(Employee::getName)
				.containsExactly("High");
	}

	@Test
	void deleteByIdRemovesTheRow() {
		Employee saved = repository.save(new Employee(0, "Temp", 40, 10000));

		repository.deleteById(saved.getEmpid());

		assertThat(repository.existsById(saved.getEmpid())).isFalse();
	}
}
