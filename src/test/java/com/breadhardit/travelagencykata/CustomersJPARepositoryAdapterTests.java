package com.breadhardit.travelagencykata;

import com.breadhardit.travelagencykata.application.port.CustomersRepository;
import com.breadhardit.travelagencykata.domain.Customer;
import com.breadhardit.travelagencykata.infrastructure.persistence.entity.CustomerEntity;
import com.breadhardit.travelagencykata.infrastructure.persistence.repository.CustomersJPARepository;
import com.breadhardit.travelagencykata.infrastructure.persistence.repository.CustomersJPARepositoryAdapter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Comprueba que los clientes se guardan y se recuperan de la base de datos.
 */
@SpringBootTest
@DirtiesContext
class CustomersJPARepositoryAdapterTests {

    @Autowired
    CustomersRepository customersRepository;

    @Autowired
    CustomersJPARepository customersJPARepository;

    @Test
    void theRepositoryUsedIsTheDatabaseAdapter() {
        // Spring debe inyectar el adaptador de base de datos y no el repositorio en memoria
        Assertions.assertInstanceOf(CustomersJPARepositoryAdapter.class, customersRepository);
    }

    @Test
    void givenACustomerWhenSavedThenItIsStoredInTheDatabase() {
        String id = UUID.randomUUID().toString();
        Customer customer = Customer.builder()
                .id(id)
                .name("Ana")
                .surnames("Garcia")
                .birthDate(LocalDate.of(1990, 1, 1))
                .passportNumber("PASS-001")
                .build();

        customersRepository.saveCustomer(customer);

        // Comprobamos directamente en la base de datos (sin pasar por el adaptador)
        Optional<CustomerEntity> entity = customersJPARepository.findById(id);
        Assertions.assertTrue(entity.isPresent());
        Assertions.assertEquals("Ana", entity.get().getName());
        Assertions.assertEquals("Garcia", entity.get().getSurnames());
        Assertions.assertEquals("PASS-001", entity.get().getPassportNumber());
        // Valores por defecto que pone el adaptador
        Assertions.assertEquals(LocalDate.now(), entity.get().getEnrollmentDate());
        Assertions.assertEquals(Boolean.FALSE, entity.get().getActive());
    }

    @Test
    void givenASavedCustomerWhenSearchedByIdThenItIsFound() {
        String id = UUID.randomUUID().toString();
        Customer customer = Customer.builder()
                .id(id)
                .name("Luis")
                .surnames("Martin")
                .birthDate(LocalDate.of(1985, 5, 20))
                .passportNumber("PASS-002")
                .build();
        customersRepository.saveCustomer(customer);

        Optional<Customer> found = customersRepository.getCustomerById(id);

        Assertions.assertTrue(found.isPresent());
        Assertions.assertEquals("Luis", found.get().getName());
        Assertions.assertEquals("PASS-002", found.get().getPassportNumber());
    }

    @Test
    void givenASavedCustomerWhenSearchedByPassportThenItIsFound() {
        String id = UUID.randomUUID().toString();
        Customer customer = Customer.builder()
                .id(id)
                .name("Marta")
                .surnames("Lopez")
                .birthDate(LocalDate.of(2000, 12, 31))
                .passportNumber("PASS-003")
                .build();
        customersRepository.saveCustomer(customer);

        Optional<Customer> found = customersRepository.getCustomerByPassport("PASS-003");

        Assertions.assertTrue(found.isPresent());
        Assertions.assertEquals(id, found.get().getId());
    }

    @Test
    void givenANonExistingCustomerWhenSearchedThenNothingIsFound() {
        Assertions.assertTrue(customersRepository.getCustomerById("NO-EXISTE").isEmpty());
        Assertions.assertTrue(customersRepository.getCustomerByPassport("NO-EXISTE").isEmpty());
    }
}
