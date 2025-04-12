package fr.u_paris.gla.project.graph;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;
import java.util.Map;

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
        for (Map.Entry<Stop, String> entry : trajet.deroulement.entrySet()) {
            gen.writeStartObject();
            gen.writeObjectField("stop", entry.getKey());
            gen.writeStringField("ligne", entry.getValue());
            gen.writeEndObject();
        }
        gen.writeEndArray();

        gen.writeNumberField("distance", trajet.getDistance());
        gen.writeNumberField("duree", trajet.getDuree());

        gen.writeEndObject();
    }
}
