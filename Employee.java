package com.example.demo.entity;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * JPA entity stored in the {@code emp_table} table.
 *
 * <p>JSON shape (unchanged from the original API): {@code empid}, {@code name},
 * {@code age}, {@code salary}. Validation constraints sit on the getters so
 * error messages use those same JSON names.
 */
@Entity(name = "emp_table")
@Cacheable // standard JPA marker: this entity may use the second-level cache
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Employee {

	public static final int MIN_AGE = 18;
	public static final int MAX_AGE = 100;
	public static final int MAX_NAME_LENGTH = 100;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int empId;

	private String fullName;
	private int age;
	private Integer salary; // Integer, not int: a missing salary must be reported, not stored as 0

	/** Example of a field that is NOT persisted (@Transient) and not part of the JSON. */
	@Transient
	private int bonusRating;

	public Employee() {
		// required by JPA and Jackson
	}

	public Employee(int empId, String name, int age, Integer salary) {
		this.empId = empId;
		this.fullName = name;
		this.age = age;
		this.salary = salary;
	}

	public int getEmpid() {
		return empId;
	}

	public void setEmpid(int empId) {
		this.empId = empId;
	}

	@NotBlank(message = "must not be blank")
	@Size(max = MAX_NAME_LENGTH, message = "must be at most " + MAX_NAME_LENGTH + " characters")
	public String getName() {
		return fullName;
	}

	public void setName(String name) {
		this.fullName = name;
	}

	@Min(value = MIN_AGE, message = "must be at least " + MIN_AGE)
	@Max(value = MAX_AGE, message = "must be at most " + MAX_AGE)
	public int getAge() {
		return age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	@NotNull(message = "is required")
	@Min(value = 0, message = "must not be negative")
	public Integer getSalary() {
		return salary;
	}

	@JsonDeserialize(using = WholeNumberDeserializer.class)
	public void setSalary(Integer salary) {
		this.salary = salary;
	}

	@Override
	public String toString() {
		return "Employee [empid=" + empId + ", name=" + fullName + ", age=" + age + ", salary=" + salary + "]";
	}
}
