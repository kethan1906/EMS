package com.example.demo.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.example.demo.entity.Employee;
import com.example.demo.repository.EmployeeRepository;

/** Regression tests: a missing, null or decimal salary must never be stored as another number. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeSalaryValidationTest {

	private static final int ORIGINAL_SALARY = 44000;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private EmployeeRepository repository;

	private int existingId;

	@BeforeEach
	void storeOneEmployee() {
		repository.deleteAll();
		existingId = repository.save(new Employee(0, "Existing", 33, ORIGINAL_SALARY)).getEmpid();
	}

	/** @param salaryJson text after the age field, for example {@code ,"salary":1} */
	private ResultActions create(String salaryJson) throws Exception {
		return mockMvc.perform(post("/employee/add").contentType(MediaType.APPLICATION_JSON)
				.content("{\"fullName\":\"New Person\",\"age\":30" + salaryJson + "}"));
	}

	private ResultActions update(String salaryJson) throws Exception {
		return mockMvc.perform(put("/employee/update").contentType(MediaType.APPLICATION_JSON)
				.content("{\"empid\":" + existingId + ",\"name\":\"Changed\",\"age\":34" + salaryJson + "}"));
	}

	private void assertExistingEmployeeIsUntouched() {
		assertThat(repository.findById(existingId)).get()
				.extracting(Employee::getName, Employee::getAge, Employee::getSalary)
				.containsExactly("Existing", 33, ORIGINAL_SALARY);
	}

	@ParameterizedTest
	@ValueSource(strings = { "", ",\"salary\":null", ",\"salary\":\"\"" })
	void createWithoutSalaryIs400AndStoresNothing(String salaryJson) throws Exception {
		create(salaryJson)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("Validation failed"))
				.andExpect(jsonPath("$.errors.salary").value("is required"));
		assertThat(repository.count()).isEqualTo(1);
	}

	@ParameterizedTest
	@ValueSource(strings = { "", ",\"salary\":null", ",\"salary\":\"\"" })
	void updateWithoutSalaryIs400AndKeepsTheStoredSalary(String salaryJson) throws Exception {
		update(salaryJson)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("Validation failed"))
				.andExpect(jsonPath("$.errors.salary").value("is required"));
		assertExistingEmployeeIsUntouched();
	}

	@ParameterizedTest
	@ValueSource(strings = { "50000.99", "0.5", "-0.5", "1e-3", "1e400", "3000000000", "\"abc\"" })
	void createWithSalaryThatIsNotAWholeIntIs400AndStoresNothing(String salary) throws Exception {
		create(",\"salary\":" + salary).andExpect(status().isBadRequest());
		assertThat(repository.count()).isEqualTo(1);
	}

	@ParameterizedTest
	@ValueSource(strings = { "50000.99", "0.5", "-0.5", "1e-3", "1e400", "3000000000", "\"abc\"" })
	void updateWithSalaryThatIsNotAWholeIntIs400AndKeepsTheStoredSalary(String salary) throws Exception {
		update(",\"salary\":" + salary).andExpect(status().isBadRequest());
		assertExistingEmployeeIsUntouched();
	}

	@Test
	void negativeSalaryIsStillRejectedOnUpdate() throws Exception {
		update(",\"salary\":-1")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.salary").value("must not be negative"));
		assertExistingEmployeeIsUntouched();
	}

	/** Values that were valid before the fix stay valid: explicit zero, 50000.0 and numeric strings. */
	@Test
	void wholeNumberSalariesAreStillAccepted() throws Exception {
		create(",\"salary\":0").andExpect(status().isCreated()).andExpect(jsonPath("$.salary").value(0));
		create(",\"salary\":50000.0").andExpect(status().isCreated()).andExpect(jsonPath("$.salary").value(50000));
		create(",\"salary\":\"50000\"").andExpect(status().isCreated()).andExpect(jsonPath("$.salary").value(50000));
		create(",\"salary\":2147483647").andExpect(status().isCreated())
				.andExpect(jsonPath("$.salary").value(Integer.MAX_VALUE));
		update(",\"salary\":0").andExpect(status().isOk()).andExpect(jsonPath("$.salary").value(0));
	}
}
