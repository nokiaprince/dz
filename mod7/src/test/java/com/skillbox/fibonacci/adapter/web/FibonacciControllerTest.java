package com.skillbox.fibonacci.adapter.web;

import com.skillbox.fibonacci.support.PostgresTestContainerInitializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FibonacciControllerTest extends PostgresTestContainerInitializer {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getFibonacciReturnsOkWithJson() throws Exception {
        mockMvc.perform(get("/fibonacci/{index}", 9))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.index", is(9)))
                .andExpect(jsonPath("$.value", is(34)));
    }

    @Test
    void getFibonacciWithInvalidIndexReturnsBadRequest() throws Exception {
        int invalid = -1;
        mockMvc.perform(get("/fibonacci/{index}", invalid))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status", is("warning")))
                .andExpect(jsonPath("$.message", containsString(String.valueOf(invalid))));
    }

    @Test
    void getFibonacci47TwiceShouldReturnSameValue() throws Exception {
        // First call
        String first = mockMvc.perform(get("/fibonacci/{index}", 47))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.index", is(47)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Second call
        String second = mockMvc.perform(get("/fibonacci/{index}", 47))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.index", is(47)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Expect identical payloads (this will fail before the fix)
        org.assertj.core.api.Assertions.assertThat(second).isEqualTo(first);
    }
}
