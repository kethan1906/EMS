package com.example.demo.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.demo.entity.Employee;
import com.example.demo.repository.EmployeeRepository;

import jakarta.persistence.EntityManagerFactory;

/**
 * Proves the caching configuration by counting SQL statements and cache hits
 * with Hibernate statistics (enabled in application-test.properties).
 */
@SpringBootTest
@ActiveProfiles("test")
class EmployeeCachingTest {

	@Autowired
	private EmployeeService service;

	@Autowired
	private EmployeeRepository repository;

	@Autowired
	private EntityManagerFactory entityManagerFactory;

	private Statistics statistics;
	private int employeeId;

	@BeforeEach
	void setUp() {
		repository.deleteAll();
		employeeId = repository.save(new Employee(0, "Cache Test", 33, 60000)).getEmpid();
		entityManagerFactory.getCache().evictAll(); // start with an empty second-level cache
		statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
		statistics.clear();
	}

	@Test
	void firstLevelCacheServesTheSecondLookupInOneTransaction() {
		Employee employee = service.demonstrateFirstLevelCache(employeeId);

		assertThat(employee.getName()).isEqualTo("Cache Test");
		assertThat(statistics.getPrepareStatementCount())
				.as("two lookups in one transaction run a single SELECT")
				.isEqualTo(1);
	}

	@Test
	void secondLevelCacheServesLookupsAcrossTransactions() {
		service.getEmployee(employeeId); // transaction 1: cache miss, SELECT, cache put
		service.getEmployee(employeeId); // transaction 2: cache hit, no SQL

		assertThat(statistics.getSecondLevelCacheMissCount()).isEqualTo(1);
		assertThat(statistics.getSecondLevelCachePutCount()).isEqualTo(1);
		assertThat(statistics.getSecondLevelCacheHitCount()).isEqualTo(1);
		assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
	}
}
