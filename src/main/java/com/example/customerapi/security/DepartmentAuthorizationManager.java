package com.example.customerapi.security;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Dedicated component for department-based authorization logic.
 * Registered as a Spring bean so it can be referenced in @PreAuthorize SpEL expressions.
 *
 * Usage in controller:
 *   @PreAuthorize("@departmentAuth.canAccess(authentication, #department)")
 */
@Component("departmentAuth")
public class DepartmentAuthorizationManager {

    /**
     * Returns true if:
     *  - the user has the customer-admin role (can access any department), OR
     *  - the user's JWT "department" claim matches the requested department.
     */
    public boolean canAccess(final JwtAuthenticationToken authentication, final String department) {
        if (hasRole(authentication, "ROLE_customer-admin")) {
            return true;
        }
        String userDepartment = extractDepartment(authentication);
        return department != null && department.equalsIgnoreCase(userDepartment);
    }

    /**
     * Returns true if:
     *  - the user is admin, OR
     *  - the customer's department matches the user's JWT department claim.
     */
    public boolean canAccessCustomer(final JwtAuthenticationToken authentication, final String customerDepartment) {
        return canAccess(authentication, customerDepartment);
    }

    public String extractDepartment(final JwtAuthenticationToken authentication) {
        Jwt jwt = authentication.getToken();
        return jwt.getClaimAsString("department");
    }

    private boolean hasRole(final JwtAuthenticationToken authentication, final String role) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }
}