package com.orderpilot.service;

import com.orderpilot.domain.Customer;
import com.orderpilot.rest.ApiException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerValidationTest {
    @Test
    void rejectsCustomersWithoutRequiredFields() {
        ApiException error = assertThrows(ApiException.class,
                () -> new CustomerService().create(new Customer()));
        assertEquals(400, error.getStatus());
        assertEquals("Full name is required", error.getMessage());
    }
}
