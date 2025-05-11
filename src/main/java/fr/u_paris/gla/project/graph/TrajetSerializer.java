package fr.u_paris.gla.project.graph;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;
import java.util.Map;

/**
 * Sérialiseur personnalisé pour la classe Trajet.
 */
public class TrajetSerializer extends StdSerializer<Trajet> {

    /**
     * Constructeur par défaut.
     */
    public TrajetSerializer() {
        this(null);
    }

    /**
     * Constructeur avec classe.
     * @param t Classe Trajet
     */
    public TrajetSerializer(Class<Trajet> t) {
        super(t);
    }

    /**
     * Sérialise un objet Trajet en JSON.
     * @param trajet Trajet à sérialiser
     * @param gen Générateur JSON
     * @param provider Fournisseur de sérialisation
     * @throws IOException En cas d'erreur d'entrée/sortie
     */
    @Override
    public void serialize(Trajet trajet, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeStartObject();

        gen.writeArrayFieldStart("deroulement");
        for (Map.Entry<Stop, Map<String, String>> entry : trajet.deroulement.entrySet()) {
            gen.writeStartObject();
            gen.writeObjectField("stop", entry.getKey());
            Map<String, String> transportInfo = entry.getValue();
            gen.writeStringField("ligne", transportInfo.get("ligne"));
            gen.writeStringField("color", transportInfo.get("color"));
            gen.writeStringField("nextscheduletime", transportInfo.get("nextscheduletime"));
            gen.writeStringField("time", transportInfo.get("time"));
            gen.writeEndObject();
        }
        gen.writeEndArray();

        gen.writeNumberField("distance", trajet.getDistance());
        gen.writeNumberField("duree", trajet.getDuree());

        gen.writeEndObject();
    }
}
