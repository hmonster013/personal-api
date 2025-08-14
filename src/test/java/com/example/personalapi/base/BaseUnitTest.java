package com.example.personalapi.base;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Base class for unit tests
 * Provides common setup and utilities for unit testing
 */
@ExtendWith(MockitoExtension.class)
public abstract class BaseUnitTest {

    protected final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Convert object to JSON string
     */
    protected String asJsonString(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    /**
     * Convert JSON string to object
     */
    protected <T> T fromJsonString(String json, Class<T> clazz) throws Exception {
        return objectMapper.readValue(json, clazz);
    }
}
