package fr.u_paris.gla.project.graph;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

public class TrajetSerializer extends StdSerializer<Trajet> {

    public TrajetSerializer() {
        this(null);
    }

    public TrajetSerializer(Class<Trajet> t) {
        super(t);
    }

    @Override
    public void serialize(Trajet trajet, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeStartObject();

        gen.writeArrayFieldStart("deroulement");
        for (Trajet.StopInfo stopInfo : trajet.deroulement) {
            gen.writeStartObject();
            gen.writeObjectField("stop", stopInfo.stop);
            gen.writeStringField("ligne", stopInfo.info.get("ligne"));
            gen.writeStringField("color", stopInfo.info.get("color"));
            gen.writeEndObject();
        }
        gen.writeEndArray();

        gen.writeNumberField("distance", trajet.getDistance());
        gen.writeNumberField("duree", trajet.getDuree());

        gen.writeEndObject();
    }
}