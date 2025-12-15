package com.offket.crm.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * ENTERPRISE-GRADE: Jackson Configuration
 * 
 * CRITICAL FIX: Handles date parsing from frontend
 * - Supports date-only strings (e.g., "2025-12-16") for LocalDateTime
 * - Handles both date and datetime formats
 * - Prevents JSON deserialization errors
 */
@Configuration
public class ObjectMapperConfig {

    @Bean
    @Primary
    public ObjectMapper objectMapper(Jackson2ObjectMapperBuilder builder) {
        ObjectMapper mapper = builder.build();
        
        // Register JavaTimeModule for LocalDateTime support
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        
        // Custom LocalDateTime deserializer that handles both date-only and datetime strings
        LocalDateTimeDeserializer localDateTimeDeserializer = new LocalDateTimeDeserializer(
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
        ) {
            @Override
            public LocalDateTime deserialize(com.fasterxml.jackson.core.JsonParser p, 
                                            com.fasterxml.jackson.databind.DeserializationContext ctxt) 
                    throws java.io.IOException {
                String text = p.getText();
                if (text == null || text.isEmpty()) {
                    return null;
                }
                
                try {
                    // Try parsing as ISO datetime first (e.g., "2025-12-16T10:30:00")
                    return LocalDateTime.parse(text, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                } catch (DateTimeParseException e1) {
                    try {
                        // Try parsing as date-only (e.g., "2025-12-16") - convert to start of day
                        LocalDate date = LocalDate.parse(text, DateTimeFormatter.ISO_LOCAL_DATE);
                        return date.atStartOfDay();
                    } catch (DateTimeParseException e2) {
                        // Try other common formats
                        try {
                            return LocalDateTime.parse(text, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                        } catch (DateTimeParseException e3) {
                            // If all fail, throw original exception
                            throw new com.fasterxml.jackson.databind.exc.InvalidFormatException(
                                p, "Cannot deserialize value of type `java.time.LocalDateTime` from String \"" + text + 
                                "\": Failed to parse. Supported formats: ISO_LOCAL_DATE_TIME, ISO_LOCAL_DATE, yyyy-MM-dd HH:mm:ss",
                                null, LocalDateTime.class
                            );
                        }
                    }
                }
            }
        };
        
        javaTimeModule.addDeserializer(LocalDateTime.class, localDateTimeDeserializer);
        mapper.registerModule(javaTimeModule);
        
        // Configure serialization features
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        mapper.configure(SerializationFeature.FAIL_ON_SELF_REFERENCES, false);
        
        // Configure deserialization features
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
        mapper.configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true);
        // Configure date/time serialization
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        return mapper;
    }
}