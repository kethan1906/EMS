package com.example.demo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.demo.entity.Employee;
import com.example.demo.repository.EmployeeRepository;

/** @Async must really move the work to the task executor (it did not before @EnableAsync). */
@SpringBootTest
@ActiveProfiles("test")
class EmployeeAsyncTest {

	@MockitoBean
	private EmployeeRepository repository;

	@Autowired
	private EmployeeService service;

	@Test
	void getAllEmployeesRunsOnTheAsyncExecutor() throws Exception {
		AtomicReference<String> workerThread = new AtomicReference<>();
		when(repository.findAll()).thenAnswer(invocation -> {
			workerThread.set(Thread.currentThread().getName());
			return List.of(new Employee(1, "Async", 30, 1000));
		});

		List<Employee> result = service.getAllEmployees().get(5, TimeUnit.SECONDS);

		assertThat(result).extracting(Employee::getName).containsExactly("Async");
		assertThat(workerThread.get())
				.startsWith("emp-async-")
				.isNotEqualTo(Thread.currentThread().getName());
	}
}
