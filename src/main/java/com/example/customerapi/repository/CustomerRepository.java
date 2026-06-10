package com.example.customerapi.repository;

import com.example.customerapi.entity.Customer;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

/**
 * Repository layer for Customer database operations.
 */
public interface CustomerRepository extends CrudRepository<Customer, Long> {

    /**
     * Finds all customers that belong to the given department.
     *
     * Spring Data JPA creates the query automatically based on the method name:
     * findByDepartment -> WHERE department = ?
     *
     * This method is used for claim-based access control:
     * a reader should only see customers from the same department
     * as the department claim in their JWT token.
     *
     * Note for why
     * I used CrudRepository because the assignment only required basic CRUD operations.
     * In a production system, I would probably use JpaRepository
     * because it provides paging, sorting, and List-based findAll methods.
     */
    List<Customer> findByDepartment(String department);
}