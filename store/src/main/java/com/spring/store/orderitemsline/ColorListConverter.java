package com.spring.store.orderitemsline;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.spring.store.items.Color;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// stores an order line's colours, bottom layer first, as "BLACK,GREEN"; no colours <-> NULL
@Converter
public class ColorListConverter implements AttributeConverter<List<Color>, String> {

	@Override
	public String convertToDatabaseColumn(List<Color> colors) {
		if (colors == null || colors.isEmpty()) {
			return null;
		}
		return colors.stream().map(Color::name).collect(Collectors.joining(","));
	}

	@Override
	public List<Color> convertToEntityAttribute(String value) {
		if (value == null || value.isBlank()) {
			return List.of();
		}
		return Arrays.stream(value.split(",")).map(String::trim).map(Color::valueOf).toList();
	}

}
