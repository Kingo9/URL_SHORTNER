package com.Asad.url_shortner;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:tests", "app.origin=https://demo.test"})
@AutoConfigureMockMvc
class UrlShortnerApplicationTests {
    @Autowired MockMvc api;
    @Autowired ObjectMapper json;
    static final String API = "/api/v1/url/shorten";

    ResultActions create(String url) throws Exception {
        return api.perform(post(API).contentType("application/json")
            .content(json.writeValueAsBytes(Map.of("url", url))));
    }

    @Test void roundTrip() throws Exception {
        String target = "https://example.com/story?one=1&two=2#chapter";
        String body = create(target).andExpect(status().isCreated())
            .andExpect(jsonPath("$.shortUrl").value(org.hamcrest.Matchers.matchesPattern("https://demo[.]test/[a-zA-Z0-9]{9}")))
            .andReturn().getResponse().getContentAsString();
        String path = URI.create(json.readTree(body).get("shortUrl").asText()).getPath();
        api.perform(get(path)).andExpect(status().isFound()).andExpect(redirectedUrl(target));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "xyz", "http://example.com", "javascript:alert(1)", "https://localhost",
        "https://example.com@evil.test", "https://example.com.evil.test", "https://example.com:123"})
    void reject(String target) throws Exception {
        create(target).andExpect(status().isBadRequest());
    }

    @Test void unknown() throws Exception {
        api.perform(get("/missing")).andExpect(status().isNotFound());
    }

    @Test void rejectForeignOrigin() throws Exception {
        api.perform(options(API).header("Origin", "https://other.test")
            .header("Access-Control-Request-Method", "POST")).andExpect(status().isForbidden());
    }
}
