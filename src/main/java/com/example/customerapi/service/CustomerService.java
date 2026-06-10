package com.example.customerapi.service;

import com.example.customerapi.dto.CustomerMapper;
import com.example.customerapi.dto.CustomerRequest;
import com.example.customerapi.dto.CustomerResponse;
import com.example.customerapi.entity.Customer;
import com.example.customerapi.entity.CustomerStatus;
import com.example.customerapi.exception.CustomerNotFoundException;
import com.example.customerapi.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.StreamSupport;

@Service // Business layer: contains customer-related business logic.
@Transactional // All public methods run inside a transaction by default.
public class CustomerService {

    private final CustomerRepository repository;
    private final CustomerMapper mapper;

    public CustomerService(CustomerRepository repository, CustomerMapper mapper) {
        // Constructor injection: easier to test and preferred over field injection.
        this.repository = repository;
        this.mapper = mapper;
    }

    public CustomerResponse create(CustomerRequest request) {
        // Converts request DTO to entity, saves it, then returns response DTO.
        Customer customer = mapper.toEntity(request);
        return mapper.toResponse(repository.save(customer));
    }

    @Transactional(readOnly = true)
    public CustomerResponse findById(Long id) {
        // Reads customer by ID or throws 404-style domain exception.
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
        return mapper.toResponse(customer);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> findAll() {
        // CrudRepository.findAll() returns Iterable, I converted to Stream.
        return StreamSupport.stream(repository.findAll().spliterator(), false)
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> findByDepartment(String department) {
        // Used for department-based filtering for reader users.
        return repository.findByDepartment(department).stream()
                .map(mapper::toResponse)
                .toList();
    }

    public CustomerResponse update(Long id, CustomerRequest request) {
        // Only ACTIVE admin customers can be updated: this is a business rule.
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
        if (customer.getStatus() != CustomerStatus.ACTIVE) {
            throw new CustomerNotFoundException(id);
        }
        mapper.updateEntity(customer, request);
        return mapper.toResponse(repository.save(customer));
    }

    public void delete(Long id) {
        // Only existing and ACTIVE admin customers can be deleted.
        var customer = repository.findById(id);
        if (customer.isEmpty()) {
            throw new CustomerNotFoundException(id);
        } else if (!customer.get().getStatus().equals(CustomerStatus.ACTIVE)) {
            throw new IllegalArgumentException();
        }
        repository.deleteById(id);
    }
}