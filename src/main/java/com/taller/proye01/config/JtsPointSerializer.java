package com.taller.proye01.config;

import java.io.IOException;

import org.locationtech.jts.geom.Point;
import org.springframework.boot.jackson.JsonComponent;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;


@JsonComponent
public class JtsPointSerializer extends JsonSerializer<Point> {

    @Override
    public void serialize(Point punto, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (punto == null || punto.isEmpty()) {
            gen.writeNull();
            return;
        }

        gen.writeStartObject();
        gen.writeStringField("type", "Point");
        gen.writeArrayFieldStart("coordinates");
        gen.writeNumber(punto.getX()); // longitud
        gen.writeNumber(punto.getY()); // latitud
        gen.writeEndArray();
        gen.writeEndObject();
    }

    @Override
    public Class<Point> handledType() {
        return Point.class;
    }
}