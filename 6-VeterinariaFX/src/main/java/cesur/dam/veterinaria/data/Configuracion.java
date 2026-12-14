package cesur.dam.veterinaria.data;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Lee src/main/resources/config.properties (conexión y tipo de persistencia). */
public final class Configuracion {

    private static Properties propiedades;

    private Configuracion() {
    }

    public static String get(String clave) {
        if (propiedades == null) {
            propiedades = new Properties();
            try (InputStream entrada = Configuracion.class.getResourceAsStream("/config.properties")) {
                if (entrada == null) {
                    throw new IllegalStateException(
                            "Falta src/main/resources/config.properties (copia config.properties.example)");
                }
                propiedades.load(entrada);
            } catch (IOException e) {
                throw new IllegalStateException("No se puede leer config.properties", e);
            }
        }
        return propiedades.getProperty(clave);
    }
}
