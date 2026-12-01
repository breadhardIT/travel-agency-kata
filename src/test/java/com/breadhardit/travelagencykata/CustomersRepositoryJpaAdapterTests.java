package com.breadhardit.travelagencykata;

import com.breadhardit.travelagencykata.application.port.CustomersRepository;
import com.breadhardit.travelagencykata.domain.Customer;
import com.breadhardit.travelagencykata.infrastructure.persistence.adapter.CustomersRepositoryJpaAdapter;
import com.breadhardit.travelagencykata.infrastructure.persistence.repository.CustomersJPARepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@SpringBootTest
@Transactional
class CustomersRepositoryJpaAdapterTests {
    @Autowired
    CustomersRepository customersRepository;
    @Autowired
    CustomersJPARepository customersJPARepository;

    @Test
    void givenTheApplicationThenThePortIsImplementedByTheJpaAdapter() {
        Assertions.assertInstanceOf(CustomersRepositoryJpaAdapter.class, customersRepository);
    }

    @Test
    void givenACustomerWhenSavedThenIsStoredInTheDatabase() {
        Customer customer = newCustomer("AAA111");
        customersRepository.saveCustomer(customer);

        Assertions.assertTrue(customersJPARepository.existsById(customer.getId()));
        Customer stored = customersRepository.getCustomerById(customer.getId()).orElseThrow();
        Assertions.assertEquals("Pepe", stored.getName());
        Assertions.assertEquals("AAA111", stored.getPassportNumber());
    }

    @Test
    void givenACustomerWithoutEnrollmentDateAndActiveWhenSavedThenDefaultsAreApplied() {
        Customer customer = newCustomer("BBB222");
        customersRepository.saveCustomer(customer);

        Customer stored = customersRepository.getCustomerById(customer.getId()).orElseThrow();
        Assertions.assertEquals(LocalDate.now(), stored.getEnrollmentDate());
        Assertions.assertFalse(stored.getActive());
    }

    @Test
    void givenAStoredCustomerWhenSearchedByPassportThenIsFound() {
        Customer customer = newCustomer("CCC333");
        customersRepository.saveCustomer(customer);

        Assertions.assertEquals(customer.getId(),
                customersRepository.getCustomerByPassport("CCC333").orElseThrow().getId());
    }

    @Test
    void givenNonExistingDataThenEmptyIsReturned() {
        Assertions.assertTrue(customersRepository.getCustomerById("POTATO").isEmpty());
        Assertions.assertTrue(customersRepository.getCustomerByPassport("NOT-FOUND").isEmpty());
        Assertions.assertTrue(customersRepository.getCustomerByPassport(null).isEmpty());
    }

    private Customer newCustomer(String passportNumber) {
        return Customer.builder()
                .id(UUID.randomUUID().toString())
                .name("Pepe")
                .surnames("Perez")
                .birthDate(LocalDate.of(1990, 1, 1))
                .passportNumber(passportNumber)
                .build();
    }
}
