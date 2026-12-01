package com.breadhardit.travelagencykata.infrastructure.rest.mapper;

import com.breadhardit.travelagencykata.domain.Customer;
import com.breadhardit.travelagencykata.infrastructure.rest.dto.GetCustomerDTO;
import org.springframework.stereotype.Component;

/**
 * Convierte un Customer (dominio) en el DTO que devuelve la API REST.
 *
 * Antes este código estaba copiado dos veces dentro de CustomersController.
 * Ahora está en un único sitio (principio de Responsabilidad Única - SRP).
 */
@Component
public class CustomerDTOMapper {

    public GetCustomerDTO toGetCustomerDTO(Customer customer) {
        GetCustomerDTO dto = GetCustomerDTO.builder()
                .id(customer.getId())
                .name(customer.getName())
                .surnames(customer.getSurnames())
                .birthDate(customer.getBirthDate())
                .passportNumber(customer.getPassportNumber())
                .build();
        return dto;
    }
}
