package com.aifitness.service.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.ArrayList;
import java.util.List;

/**
 * Maps {@code List<AvoidArea>} to/from the comma-separated text representation
 * used by the MySQL {@code SET('SHOULDER','KNEE','LOWER_BACK','WRIST')} column
 * (the JDBC driver reads/writes SET columns as plain comma-joined strings).
 */
@Converter
public class AvoidAreaListConverter implements AttributeConverter<List<AvoidArea>, String> {

    @Override
    public String convertToDatabaseColumn(List<AvoidArea> attribute) {
        if (attribute == null || attribute.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < attribute.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(attribute.get(i).name());
        }
        return sb.toString();
    }

    @Override
    public List<AvoidArea> convertToEntityAttribute(String dbData) {
        List<AvoidArea> result = new ArrayList<>();
        if (dbData == null || dbData.isBlank()) {
            return result;
        }
        for (String part : dbData.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                result.add(AvoidArea.valueOf(trimmed));
            }
        }
        return result;
    }
}

