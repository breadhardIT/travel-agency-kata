package com.breadhardit.travelagencykata.infrastructure.rest;

import com.breadhardit.travelagencykata.application.command.command.CreateCustomerCommand;
import com.breadhardit.travelagencykata.application.command.query.GetCustomerQuery;
import com.breadhardit.travelagencykata.application.port.CustomersRepository;
import com.breadhardit.travelagencykata.infrastructure.rest.dto.GetCustomerDTO;
import com.breadhardit.travelagencykata.infrastructure.rest.dto.PutCustomerDTO;
import com.breadhardit.travelagencykata.infrastructure.rest.mapper.CustomerRestMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
public class CustomersController {

    private final CustomersRepository customersRepository;
    private final CustomerRestMapper customerRestMapper;

    @PutMapping("/customers")
    @Transactional
    public ResponseEntity<Void> putCustomer(@RequestBody PutCustomerDTO customer) {
        String id = CreateCustomerCommand.builder()
                .name(customer.getName())
                .surnames(customer.getSurnames())
                .birthDate(customer.getBirthDate())
                .passportNumber(customer.getPassportNumber())
                .customersRepository(customersRepository)
                .build()
                .handle();
        log.info("Customer created with id {}", id);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{customer-id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).build();
    }

    @GetMapping("/customers/{customer-id}")
    public ResponseEntity<GetCustomerDTO> getCustomer(@PathVariable("customer-id") String customerId) {
        log.info("Getting the customer {}", customerId);
        return GetCustomerQuery.builder()
                .customersRepository(customersRepository)
                .id(customerId)
                .build()
                .handle()
                .map(customerRestMapper::toGetCustomerDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/customers")
    public ResponseEntity<List<GetCustomerDTO>> getCustomers(@RequestParam(name = "passport-number") String passportNumber) {
        log.info("Getting the customer by passport number");
        return GetCustomerQuery.builder()
                .customersRepository(customersRepository)
                .passport(passportNumber)
                .build()
                .handle()
                .map(customerRestMapper::toGetCustomerDTO)
                .map(dto -> ResponseEntity.ok(List.of(dto)))
                .orElse(ResponseEntity.noContent().build());
    }
}
