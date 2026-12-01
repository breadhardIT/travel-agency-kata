package com.breadhardit.travelagencykata.infrastructure.persistence.repository;

import com.breadhardit.travelagencykata.application.port.CustomersRepository;
import com.breadhardit.travelagencykata.domain.Customer;
import com.breadhardit.travelagencykata.infrastructure.persistence.entity.CustomerEntity;
import com.breadhardit.travelagencykata.infrastructure.persistence.mapper.CustomerEntityMapper;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * PATRÓN ADAPTER
 *
 * La capa de aplicación espera un CustomersRepository (el "puerto"),
 * pero la base de datos se maneja con CustomersJPARepository (Spring Data JPA).
 * Las dos interfaces no encajan: tienen métodos distintos y trabajan con clases distintas
 * (Customer vs CustomerEntity).
 *
 * Esta clase hace de "adaptador": implementa CustomersRepository y, por dentro,
 * traduce cada llamada a CustomersJPARepository.
 *
 * @Primary indica a Spring que, cuando alguien pida un CustomersRepository,
 * use esta clase y no el repositorio en memoria (CustomersInMemoryRepository).
 */
@Repository
@Primary
public class CustomersJPARepositoryAdapter implements CustomersRepository {

    private final CustomersJPARepository customersJPARepository;
    private final CustomerEntityMapper customerEntityMapper;

    public CustomersJPARepositoryAdapter(CustomersJPARepository customersJPARepository,
                                         CustomerEntityMapper customerEntityMapper) {
        this.customersJPARepository = customersJPARepository;
        this.customerEntityMapper = customerEntityMapper;
    }

    @Override
    public void saveCustomer(Customer customer) {
        // 1. Convertimos el cliente del dominio en una entidad de base de datos
        CustomerEntity entity = customerEntityMapper.toEntity(customer);
        // 2. La guardamos en la base de datos
        customersJPARepository.save(entity);
    }

    @Override
    public Optional<Customer> getCustomerById(String id) {
        // 1. Buscamos la entidad en la base de datos por su id
        Optional<CustomerEntity> entity = customersJPARepository.findById(id);

        // 2. Si no existe, devolvemos un Optional vacío
        if (entity.isEmpty()) {
            return Optional.empty();
        }

        // 3. Si existe, la convertimos a Customer del dominio
        Customer customer = customerEntityMapper.toDomain(entity.get());
        return Optional.of(customer);
    }

    @Override
    public Optional<Customer> getCustomerByPassport(String passportNumber) {
        // 1. Buscamos las entidades con ese número de pasaporte
        List<CustomerEntity> entities = customersJPARepository.findByPassportNumber(passportNumber);

        // 2. Si no hay ninguna, devolvemos un Optional vacío
        if (entities.isEmpty()) {
            return Optional.empty();
        }

        // 3. Si hay alguna, devolvemos la primera convertida a Customer del dominio
        Customer customer = customerEntityMapper.toDomain(entities.get(0));
        return Optional.of(customer);
    }
}
