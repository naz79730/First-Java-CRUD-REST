package com.naz79730.crud.customer;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CustomerControllerTest {

    private static final String VALID_BODY = """
            {"firstName":"Jane","lastName":"Doe","email":"jane.doe@example.com"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerService customerService;

    @Test
    void getAllReturnsSampleCustomers() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].lastName").value("Smith"))
                .andExpect(jsonPath("$[0].email").value("john.smith@example.com"));
    }

    @Test
    void getByIdReturnsCustomer() throws Exception {
        mockMvc.perform(get("/api/customers/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.firstName").value("Anna"));
    }

    @Test
    void getByIdReturns404WhenMissing() throws Exception {
        mockMvc.perform(get("/api/customers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Customer with id 999 not found"))
                .andExpect(jsonPath("$.path").value("/api/customers/999"));
    }

    @Test
    void getByIdReturns400ForNonNumericId() throws Exception {
        mockMvc.perform(get("/api/customers/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void filterByNameMatchesFirstOrLastName() throws Exception {
        mockMvc.perform(get("/api/customers").param("name", "John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].firstName", everyItem(containsStringIgnoringCase("john"))));

        mockMvc.perform(get("/api/customers").param("name", "nowak"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].lastName").value("Nowak"));
    }

    @Test
    void filterByNameReturnsEmptyListWhenNoMatch() throws Exception {
        mockMvc.perform(get("/api/customers").param("name", "Nobody"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void createReturns201WithLocation() throws Exception {
        long before = customerService.count();

        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/customers/" + (before + 1))))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.firstName").value("Jane"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.email").value("jane.doe@example.com"));

        org.junit.jupiter.api.Assertions.assertEquals(before + 1, customerService.count());
    }

    @Test
    void createReturns400WithFieldErrorsForInvalidInput() throws Exception {
        String invalid = """
                {"firstName":"","lastName":"Doe","email":"not-an-email"}
                """;

        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.firstName").value("firstName is required"))
                .andExpect(jsonPath("$.fieldErrors.email").value("email must be a valid email address"));
    }

    @Test
    void createReturns400ForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed JSON request body"));
    }

    @Test
    void updateReturns200WithUpdatedCustomer() throws Exception {
        String body = """
                {"firstName":"John","lastName":"Brown","email":"john.brown@example.com"}
                """;

        mockMvc.perform(put("/api/customers/1").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.lastName").value("Brown"))
                .andExpect(jsonPath("$.email").value("john.brown@example.com"));

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(jsonPath("$.lastName").value("Brown"));
    }

    @Test
    void updateReturns404WhenMissing() throws Exception {
        mockMvc.perform(put("/api/customers/999").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void updateReturns400ForInvalidInput() throws Exception {
        String invalid = """
                {"firstName":"John","lastName":"","email":"john@example.com"}
                """;

        mockMvc.perform(put("/api/customers/1").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.lastName").value("lastName is required"));
    }

    @Test
    void deleteReturns204AndRemovesCustomer() throws Exception {
        mockMvc.perform(delete("/api/customers/3"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/customers/3"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns404WhenMissing() throws Exception {
        mockMvc.perform(delete("/api/customers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Customer with id 999 not found"));
    }

    @Test
    void countReturnsNumberOfCustomers() {
        org.junit.jupiter.api.Assertions.assertEquals(5, customerService.count());
    }
}
