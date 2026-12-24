package com.example.demo.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.example.demo.repository.EmployeeRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Full HTTP -> controller -> service -> repository -> H2 round trips. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private EmployeeRepository repository;

	@Autowired
	private ObjectMapper objectMapper;

	@BeforeEach
	void cleanDatabase() {
		repository.deleteAll();
	}

	private int create(String name, int age, int salary) throws Exception {
		String body = "{\"fullName\":\"%s\",\"age\":%d,\"salary\":%d}".formatted(name, age, salary);
		MvcResult result = mockMvc.perform(post("/employee/add")
				.contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated())
				.andReturn();
		JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
		return json.get("empid").asInt();
	}

	@Test
	void createReturns201WithTheGeneratedId() throws Exception {
		mockMvc.perform(post("/employee/add").contentType(MediaType.APPLICATION_JSON)
				.content("{\"fullName\":\"Asha Rao\",\"age\":29,\"salary\":65000}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.empid").isNumber())
				.andExpect(jsonPath("$.name").value("Asha Rao"))
				.andExpect(jsonPath("$.age").value(29))
				.andExpect(jsonPath("$.salary").value(65000));
		assertThat(repository.count()).isEqualTo(1);
	}

	@Test
	void getReturnsTheRequestedEmployee() throws Exception {
		create("First Person", 30, 40000);
		int secondId = create("Second Person", 40, 70000);

		mockMvc.perform(get("/employee/get/{id}", secondId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.empid").value(secondId))
				.andExpect(jsonPath("$.name").value("Second Person"));
	}

	@Test
	void getUnknownIdIs404ProblemDetail() throws Exception {
		mockMvc.perform(get("/employee/get/{id}", 987654))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.title").value("Employee not found"))
				.andExpect(jsonPath("$.detail").value(containsString("987654")));
	}

	@Test
	void nonNumericIdIs400() throws Exception {
		mockMvc.perform(get("/employee/get/abc")).andExpect(status().isBadRequest());
	}

	@Test
	void invalidCreateIs400WithFieldErrorsAndStoresNothing() throws Exception {
		mockMvc.perform(post("/employee/add").contentType(MediaType.APPLICATION_JSON)
				.content("{\"fullName\":\"  \",\"age\":12,\"salary\":-5}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("Validation failed"))
				.andExpect(jsonPath("$.errors.fullName").exists())
				.andExpect(jsonPath("$.errors.age").value("must be at least 18"))
				.andExpect(jsonPath("$.errors.salary").value("must not be negative"));
		assertThat(repository.count()).isZero();
	}

	@Test
	void malformedJsonIs400() throws Exception {
		mockMvc.perform(post("/employee/add").contentType(MediaType.APPLICATION_JSON).content("{not json"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void updateChangesAnExistingEmployee() throws Exception {
		int id = create("Kiran", 30, 50000);

		mockMvc.perform(put("/employee/update").contentType(MediaType.APPLICATION_JSON)
				.content("{\"empid\":%d,\"name\":\"Kiran Kumar\",\"age\":31,\"salary\":55000}".formatted(id)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Kiran Kumar"));

		assertThat(repository.findById(id)).get()
				.extracting(e -> e.getName(), e -> e.getAge(), e -> e.getSalary())
				.containsExactly("Kiran Kumar", 31, 55000);
	}

	@Test
	void updateOfUnknownIdIs404AndDoesNotInsert() throws Exception {
		mockMvc.perform(put("/employee/update").contentType(MediaType.APPLICATION_JSON)
				.content("{\"empid\":555,\"name\":\"Nobody\",\"age\":30,\"salary\":1}"))
				.andExpect(status().isNotFound());
		assertThat(repository.count()).isZero();
	}

	@Test
	void updateWithoutIdIs400() throws Exception {
		mockMvc.perform(put("/employee/update").contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"No Id\",\"age\":30,\"salary\":1}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void invalidUpdateIs400() throws Exception {
		int id = create("Valid", 30, 1);
		mockMvc.perform(put("/employee/update").contentType(MediaType.APPLICATION_JSON)
				.content("{\"empid\":%d,\"name\":\"\",\"age\":150,\"salary\":1}".formatted(id)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").exists())
				.andExpect(jsonPath("$.errors.age").value("must be at most 100"));
	}

	@Test
	void deleteRemovesTheEmployeeAndUnknownIdIs404() throws Exception {
		int id = create("To Delete", 45, 30000);

		mockMvc.perform(delete("/employee/delete").param("empid", String.valueOf(id)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message").value(containsString(String.valueOf(id))));
		mockMvc.perform(get("/employee/get/{id}", id)).andExpect(status().isNotFound());
		mockMvc.perform(delete("/employee/delete").param("empid", String.valueOf(id)))
				.andExpect(status().isNotFound());
	}

	@Test
	void deleteWithoutParameterIs400() throws Exception {
		mockMvc.perform(delete("/employee/delete")).andExpect(status().isBadRequest());
	}

	@Test
	void salaryFilterReturnsOnlyHigherSalaries() throws Exception {
		create("Low", 30, 30000);
		create("High", 30, 90000);

		mockMvc.perform(get("/employee/getBySalGt/{sal}", 50000))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].name").value("High"));
	}

	@Test
	void allIsServedAsynchronouslyAndReturnsEveryEmployee() throws Exception {
		create("One", 30, 1);
		create("Two", 31, 2);

		MvcResult pending = mockMvc.perform(get("/employee/all"))
				.andExpect(request().asyncStarted())
				.andReturn();

		mockMvc.perform(asyncDispatch(pending))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[*].name").value(org.hamcrest.Matchers.containsInAnyOrder("One", "Two")));
	}
}
