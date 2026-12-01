package com.breadhardit.travelagencykata.infrastructure.persistence.mapper;

import com.breadhardit.travelagencykata.domain.Customer;
import com.breadhardit.travelagencykata.infrastructure.persistence.entity.CustomerEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Convierte un Customer (dominio) en un CustomerEntity (base de datos) y al revés.
 *
 * Su única responsabilidad es la conversión (principio de Responsabilidad Única - SRP).
 */
@Component
public class CustomerEntityMapper {

    /**
     * Customer (dominio) -> CustomerEntity (base de datos)
     */
    public CustomerEntity toEntity(Customer customer) {
        // La tabla CUSTOMERS no permite valores nulos en ENROLLMENT_DATE ni en ACTIVE.
        // Si el cliente no trae esos datos, ponemos valores por defecto
        // (los mismos que tiene definidos la tabla en el script SQL).
        LocalDate enrollmentDate = customer.getEnrollmentDate();
        if (enrollmentDate == null) {
            enrollmentDate = LocalDate.now();
        }

        Boolean active = customer.getActive();
        if (active == null) {
            active = Boolean.FALSE;
        }

        CustomerEntity entity = CustomerEntity.builder()
                .id(customer.getId())
                .name(customer.getName())
                .surnames(customer.getSurnames())
                .birthDate(customer.getBirthDate())
                .passportNumber(customer.getPassportNumber())
                .enrollmentDate(enrollmentDate)
                .active(active)
                .build();
        return entity;
    }

    /**
     * CustomerEntity (base de datos) -> Customer (dominio)
     */
    public Customer toDomain(CustomerEntity entity) {
        Customer customer = Customer.builder()
                .id(entity.getId())
                .name(entity.getName())
                .surnames(entity.getSurnames())
                .birthDate(entity.getBirthDate())
                .passportNumber(entity.getPassportNumber())
                .enrollmentDate(entity.getEnrollmentDate())
                .active(entity.getActive())
                .build();
        return customer;
    }
}
