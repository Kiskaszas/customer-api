package com.example.customerapi.controller;

import com.example.customerapi.dto.CustomerRequest;
import com.example.customerapi.dto.CustomerResponse;
import com.example.customerapi.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;

@RestController // Marks this class as a REST controller. Methods return JSON responses.
@RequestMapping("/api/customers") // Base URL for all customer endpoints.
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        // Constructor injection for the service dependency.
        this.customerService = customerService;
    }

    @PostMapping
    @PreAuthorize("hasRole('customer-admin')") // Only admins can create customers.
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody final CustomerRequest request) {
        // Validates the request body, creates the customer, and returns 201 Created.
        CustomerResponse response = customerService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('customer-reader', 'customer-admin')") // Readers and admins can read.
    public ResponseEntity<CustomerResponse> findById(
            @PathVariable final Long id,
            final JwtAuthenticationToken authentication
    ) {
        // Loads the customer and checks department access for reader users.
        CustomerResponse customer = customerService.findById(id);
        checkDepartmentAccess(authentication, customer.department());
        return ResponseEntity.ok(customer);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('customer-reader', 'customer-admin')") // Readers and admins can list customers.
    public ResponseEntity<List<CustomerResponse>> findAll(final JwtAuthenticationToken authentication) {
        // Admins can see all customers. Readers only see their own department.
        if (isAdmin(authentication)) {
            return ResponseEntity.ok(customerService.findAll());
        }
        String userDepartment = extractDepartment(authentication);
        return ResponseEntity.ok(customerService.findByDepartment(userDepartment));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('customer-admin')") // Only admins can update customers.
    public ResponseEntity<CustomerResponse> update(
            @PathVariable final Long id,
            @Valid @RequestBody final CustomerRequest request
    ) {
        // Updates an existing customer and returns 200 OK.
        return ResponseEntity.ok(customerService.update(id, request));
    }

    @DeleteMapping("/{id}") // DELETE /api/customers/{id}
    @PreAuthorize("hasRole('customer-admin')") // Only admins can delete customers.
    public ResponseEntity<Void> delete(@PathVariable final Long id) {
        // Deletes the customer and returns 204 No Content.
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private void checkDepartmentAccess(
            final JwtAuthenticationToken authentication,
            final String customerDepartment
    ) {
        // Admins are not restricted by department.
        if (isAdmin(authentication)) {
            return;
        }

        // Readers can only access customers from their own department claim.
        String userDepartment = extractDepartment(authentication);
        if (!customerDepartment.equalsIgnoreCase(userDepartment)) {
            throw new AccessDeniedException(
                    "You do not have access to customers in department: " + customerDepartment);
        }
    }

    private boolean isAdmin(final JwtAuthenticationToken authentication) {
        // Checks whether the authenticated user has the admin role.
        return authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_customer-admin"));
    }

    private String extractDepartment(final JwtAuthenticationToken authentication) {
        // Reads the custom department claim from the JWT token.
        return authentication.getToken().getClaimAsString("department");
    }
}