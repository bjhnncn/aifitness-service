package com.aifitness.service.domain;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.ArrayList;
import java.util.List;

@Converter
public class RoutineEntryListConverter implements AttributeConverter<List<RoutineEntryData>, String> {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<List<RoutineEntryData>> TYPE = new TypeReference<>() {
    };

    @Override
    public String convertToDatabaseColumn(List<RoutineEntryData> attribute) {
        try {
            return MAPPER.writeValueAsString(attribute == null ? List.of() : attribute);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to serialize routine entries to JSON.", e);
        }
    }

    @Override
    public List<RoutineEntryData> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return MAPPER.readValue(dbData, TYPE);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to deserialize routine entries from JSON.", e);
        }
    }
}

