package com.breadhardit.travelagencykata;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CustomersControllerHttpTests {
    @Autowired
    MockMvc mockMvc;

    @Test
    void givenANewCustomerWhenPutThenCanBeReadFromTheLocationHeader() throws Exception {
        String location = mockMvc.perform(put("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Lucia","surnames":"Martin","birthDate":"2000-02-02","passportNumber":"HTTP001"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lucia"))
                .andExpect(jsonPath("$.passportNumber").value("HTTP001"));
    }

    @Test
    void givenNonExistingIdWhenGetThenNoContent() throws Exception {
        mockMvc.perform(get("/customers/{id}", "POTATO")).andExpect(status().isNoContent());
    }
}
