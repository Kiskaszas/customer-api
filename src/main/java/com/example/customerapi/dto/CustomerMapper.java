package com.example.customerapi.dto;

import com.example.customerapi.entity.Customer;
import com.example.customerapi.entity.CustomerStatus;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public Customer toEntity(final CustomerRequest request) {
        return new Customer(
                request.firstName(),
                request.lastName(),
                request.email(),
                CustomerStatus.valueOf(request.status().toUpperCase()),
                request.department()
        );
    }

    public CustomerResponse toResponse(final Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getStatus().name(),
                customer.getDepartment()
        );
    }

    public void updateEntity(final Customer customer, final CustomerRequest request) {
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setEmail(request.email());
        customer.setStatus(CustomerStatus.valueOf(
                request.status().toUpperCase()
        ));
        customer.setDepartment(request.department());
    }
}