package com.breadhardit.travelagencykata.infrastructure.persistence.adapter;

import com.breadhardit.travelagencykata.application.port.CustomersRepository;
import com.breadhardit.travelagencykata.domain.Customer;
import com.breadhardit.travelagencykata.infrastructure.persistence.converter.CustomerEntityConverter;
import com.breadhardit.travelagencykata.infrastructure.persistence.entity.CustomerEntity;
import com.breadhardit.travelagencykata.infrastructure.persistence.repository.CustomersJPARepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.Optional;

/**
 * Adaptador entre el puerto CustomersRepository (Application) y Spring Data JPA (Infrastructure).
 */
@Repository
@RequiredArgsConstructor
public class CustomersRepositoryJpaAdapter implements CustomersRepository {

    private final CustomersJPARepository jpaRepository;
    private final CustomerEntityConverter converter;

    @Override
    public void saveCustomer(Customer customer) {
        jpaRepository.save(converter.toEntity(customer));
    }

    @Override
    public Optional<Customer> getCustomerById(String id) {
        return jpaRepository.findById(id).map(converter::toDomain);
    }

    @Override
    public Optional<Customer> getCustomerByPassport(String passportNumber) {
        if (!StringUtils.hasText(passportNumber)) {
            return Optional.empty();
        }
        // Query by Example: filtra por los campos no nulos del ejemplo sin tocar la interfaz JPA
        CustomerEntity example = CustomerEntity.builder().passportNumber(passportNumber).build();
        return jpaRepository.findAll(Example.of(example)).stream()
                .findFirst()
                .map(converter::toDomain);
    }
}
