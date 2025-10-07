package com.customer_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

/**
 * JPA Entity representing a Customer, with explicit column mapping to ensure 
 * fields match the 't_customer' table's snake_case column names.
 */
@Entity
@Table(name = "t_customer")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Customer {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    // Maps firstName (Java) to first_name (SQL)
    @Column(name = "first_name", nullable = false)
    private String firstName;
    
    // Maps lastName (Java) to last_name (SQL)
    @Column(name = "last_name", nullable = false)
    private String lastName;

    private String phone;
    
    // Maps createdAt (Java) to created_at (SQL)
    @Column(name = "created_at")
    private Instant createdAt;

    // Maps updatedAt (Java) to updated_at (SQL)
    @Column(name = "updated_at")
    private Instant updatedAt;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Instant updatedAt) {
		this.updatedAt = updatedAt;
	}

	public Customer(Long id, String email, String firstName, String lastName, String phone, Instant createdAt,
			Instant updatedAt) {
		this.id = id;
		this.email = email;
		this.firstName = firstName;
		this.lastName = lastName;
		this.phone = phone;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	public Customer() {
	}
	
    
}
