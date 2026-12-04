package com.proyectomobiliario.melaminastock.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** La aplicación usa metros. MySQL almacena milímetros. */
@Converter
public class MetrosAMilimetrosConverter implements AttributeConverter<Double, Double> {
    @Override
    public Double convertToDatabaseColumn(Double metros) {
        return metros == null ? null : metros * 1000.0;
    }

    @Override
    public Double convertToEntityAttribute(Double milimetros) {
        return milimetros == null ? null : milimetros / 1000.0;
    }
}
