package com.breadhardit.travelagencykata.infrastructure.persistence.repository;

import com.breadhardit.travelagencykata.infrastructure.persistence.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomersJPARepository extends JpaRepository<CustomerEntity,String> {

    // Único cambio permitido: añadir una consulta derivada de Spring Data.
    // Spring genera automáticamente la SQL a partir del nombre del método:
    // SELECT * FROM CUSTOMERS WHERE PASSPORT_NUMBER = ?
    // Devolvemos una lista porque la tabla no obliga a que el pasaporte sea único.
    List<CustomerEntity> findByPassportNumber(String passportNumber);
}
