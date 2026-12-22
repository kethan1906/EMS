package com.example.demo.dto;

import com.example.demo.entity.Employee;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request body for creating an employee: {@code {"fullName": "...", "age": 30, "salary": 50000}}. */
public class EmployeeDTO {

	@NotBlank(message = "must not be blank")
	@Size(max = Employee.MAX_NAME_LENGTH, message = "must be at most " + Employee.MAX_NAME_LENGTH + " characters")
	private String fullName;

	@Min(value = Employee.MIN_AGE, message = "must be at least " + Employee.MIN_AGE)
	@Max(value = Employee.MAX_AGE, message = "must be at most " + Employee.MAX_AGE)
	private int age;

	@Min(value = 0, message = "must not be negative")
	private int salary;

	public EmployeeDTO() {
	}

	public EmployeeDTO(String fullName, int age, int salary) {
		this.fullName = fullName;
		this.age = age;
		this.salary = salary;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public int getAge() {
		return age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	public int getSalary() {
		return salary;
	}

	public void setSalary(int salary) {
		this.salary = salary;
	}
}
