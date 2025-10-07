package com.customer_service.repository;

import com.customer_service.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA Repository for Customer entities.
 * Extends JpaRepository to inherit all standard CRUD operations 
 * (save, findById, findAll, delete, etc.) for the Customer entity 
 * using Long as the primary key type.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    // No implementation needed here; Spring Data JPA provides it automatically.
}

