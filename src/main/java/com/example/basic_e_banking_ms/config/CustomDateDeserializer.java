package com.example.basic_e_banking_ms.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

/**
 * Jackson deserializer that accepts a {@link LocalDate} (e.g. date of birth) in multiple input formats.
 *
 * Supported formats:
 *   yyyy-MM-dd, dd/MM/yyyy, dd-MM-yyyy, dd/MM/yy, dd-MM-yy
 */
public class CustomDateDeserializer extends StdDeserializer<LocalDate> {

    private static final List<DateTimeFormatter> FORMATTERS = Arrays.asList(
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yy"),
            DateTimeFormatter.ofPattern("dd-MM-yy")
    );

    public CustomDateDeserializer() {
        this(null);
    }

    public CustomDateDeserializer(Class<?> vc) {
        super(vc);
    }

    @Override
    public LocalDate deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getText();
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        String trimmed = value.trim();
        for (DateTimeFormatter formatter : FORMATTERS) {
            try {
                return LocalDate.parse(trimmed, formatter);
            } catch (DateTimeParseException ignored) {
                // try the next format
            }
        }

        ctxt.handleWeirdStringValue(LocalDate.class, trimmed,
                "Invalid date format '%s'. Supported formats: yyyy-MM-dd, dd/MM/yyyy, dd-MM-yyyy, dd/MM/yy, dd-MM-yy",
                trimmed);
        return null; // unreachable: handleWeirdStringValue always throws
    }
}
