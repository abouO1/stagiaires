
package ci.formation.stagiaires.config;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class LocalDateDeserializer extends ValueDeserializer<LocalDate> {

    private static final DateTimeFormatter FORMAT_ISO =
            DateTimeFormatter.ISO_LOCAL_DATE;

    private static final DateTimeFormatter FORMAT_FRANCAIS =
            DateTimeFormatter.ofPattern("dd-MM-uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    @Override
    public LocalDate deserialize(
            JsonParser parser,
            DeserializationContext context
    ) throws JacksonException {

        String valeur = parser.getString().trim();

        try {
            return LocalDate.parse(valeur, FORMAT_ISO);
        } catch (DateTimeParseException exception) {
            try {
                return LocalDate.parse(valeur, FORMAT_FRANCAIS);
            } catch (DateTimeParseException autreException) {
                throw new IllegalArgumentException(
                        "Format de date invalide. Utilisez AAAA-MM-JJ ou JJ-MM-AAAA."
                );
            }
        }
    }
}
