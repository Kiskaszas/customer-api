package com.example.customerapi.dto;

public record CustomerResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String status,
        String department
) {
}