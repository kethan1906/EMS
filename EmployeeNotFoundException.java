package com.example.demo.exception;

/** Thrown when no employee exists with the requested id. Mapped to HTTP 404. */
public class EmployeeNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private final int empId;

	public EmployeeNotFoundException(int empId) {
		super("Employee with id " + empId + " was not found.");
		this.empId = empId;
	}

	public int getEmpId() {
		return empId;
	}
}
