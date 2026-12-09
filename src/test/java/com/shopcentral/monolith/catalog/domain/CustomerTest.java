package com.shopcentral.monolith.catalog.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class CustomerTest {

    @Test
    void shouldCreateCustomer(){
        long id=101;
        String name="John";
        String email="john@example.com";

        Customer customer = new Customer(id, name, email);
        assertThat(customer.getId()).isEqualTo(101);
        assertThat(customer.getName()).isEqualTo("John");
        assertThat(customer.getEmail()).isEqualTo("john@example.com");
        assertThat(customer.isActive()).isTrue();
    }

    @Test
    void shouldActivateCustomer(){
        Customer customer = new Customer(101, "John", "john@gmail.com");
        customer.deActivate();
        customer.activate();
        assertThat(customer.isActive()).isTrue();

    }
}
