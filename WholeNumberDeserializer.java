package com.example.demo.entity;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

/**
 * Reads an {@link Integer} without silently dropping decimals. By default Jackson
 * turns {@code 50000.99} into {@code 50000}; here it is an error (HTTP 400).
 * Whole values written with a decimal point, such as {@code 50000.0}, are accepted.
 */
public class WholeNumberDeserializer extends JsonDeserializer<Integer> {

	@Override
	public Integer deserialize(JsonParser parser, DeserializationContext context) throws IOException {
		if (!parser.hasToken(JsonToken.VALUE_NUMBER_FLOAT)) {
			return context.readValue(parser, Integer.class); // Jackson's normal rules
		}
		try {
			return parser.getDecimalValue().intValueExact();
		} catch (ArithmeticException ex) {
			return context.reportInputMismatch(Integer.class, "must be a whole number within the integer range");
		}
	}
}
