package com.breadhardit.travelagencykata.infrastructure.rest;

import com.breadhardit.travelagencykata.application.command.command.CreateCustomerCommand;
import com.breadhardit.travelagencykata.application.command.query.GetCustomerQuery;
import com.breadhardit.travelagencykata.application.port.CustomersRepository;
import com.breadhardit.travelagencykata.domain.Customer;
import com.breadhardit.travelagencykata.infrastructure.rest.dto.GetCustomerDTO;
import com.breadhardit.travelagencykata.infrastructure.rest.dto.PutCustomerDTO;
import com.breadhardit.travelagencykata.infrastructure.rest.mapper.CustomerDTOMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@Slf4j
@RequiredArgsConstructor
public class CustomersController {

    final CustomersRepository customersRepository;
    final CustomerDTOMapper customerDTOMapper;

    @PutMapping("/customers")
    @Transactional
    public ResponseEntity putCustomer(@RequestBody PutCustomerDTO customer) {
        log.info("PUT customer {}", customer);
        CreateCustomerCommand command = CreateCustomerCommand.builder()
                .name(customer.getName())
                .surnames(customer.getSurnames())
                .birthDate(customer.getBirthDate())
                .passportNumber(customer.getPassportNumber())
                .customersRepository(customersRepository)
                .build();
        String id = command.handle();

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{customer-id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).build();
    }

    @GetMapping("/customers/{customer-id}")
    public ResponseEntity getCustomer(@PathVariable("customer-id") String customerId) {
        log.info("Getting the customer {}", customerId);
        Optional<Customer> customer = GetCustomerQuery.builder()
                .customersRepository(customersRepository)
                .id(customerId)
                .build().handle();

        if (customer.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        GetCustomerDTO dto = customerDTOMapper.toGetCustomerDTO(customer.get());
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/customers")
    public ResponseEntity getCustomers(@RequestParam(name = "passport-number") String passportNumber) {
        log.info("Getting the customer with the passport {}", passportNumber);
        Optional<Customer> customer = GetCustomerQuery.builder()
                .customersRepository(customersRepository)
                .passport(passportNumber)
                .build().handle();

        if (customer.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        GetCustomerDTO dto = customerDTOMapper.toGetCustomerDTO(customer.get());
        return ResponseEntity.ok(List.of(dto));
    }

}
