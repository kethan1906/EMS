package com.example.demo.controller;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.EmployeeDTO;
import com.example.demo.entity.Employee;
import com.example.demo.service.EmployeeService;

import jakarta.validation.Valid;

@RestController // @Controller + @ResponseBody
@RequestMapping("/employee")
public class EmployeeController {

	private final EmployeeService service;

	public EmployeeController(EmployeeService service) {
		this.service = service;
	}

	@PostMapping("/add")
	public ResponseEntity<Employee> addEmployee(@Valid @RequestBody EmployeeDTO employee) {
		return new ResponseEntity<>(service.addEmployee(employee), HttpStatus.CREATED);
	}

	@GetMapping("/get/{empid}")
	public ResponseEntity<Employee> getEmployee(@PathVariable("empid") int empId) {
		return ResponseEntity.ok(service.getEmployee(empId));
	}

	@GetMapping("/getBySalGt/{sal}")
	public ResponseEntity<List<Employee>> getBySalaryGreaterThan(@PathVariable("sal") int salary) {
		return ResponseEntity.ok(service.findBySalaryGreaterThan(salary));
	}

	@PutMapping("/update")
	public ResponseEntity<Employee> updateEmployee(@Valid @RequestBody Employee updatedEmployee) {
		if (updatedEmployee.getEmpid() <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Field 'empid' is required and must identify an existing employee.");
		}
		return ResponseEntity.ok(service.updateEmployee(updatedEmployee));
	}

	@DeleteMapping("/delete")
	public ResponseEntity<Map<String, String>> deleteEmployee(@RequestParam("empid") int empId) {
		service.deleteEmployee(empId);
		return ResponseEntity.ok(Map.of("message", "Employee with id " + empId + " was deleted."));
	}

	/** Spring MVC completes the response when the @Async service call finishes. */
	@GetMapping("/all")
	public CompletableFuture<ResponseEntity<List<Employee>>> getAllEmployees() {
		return service.getAllEmployees().thenApply(ResponseEntity::ok);
	}
}
