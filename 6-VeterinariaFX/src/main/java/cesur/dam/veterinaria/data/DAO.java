package cesur.dam.veterinaria.data;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones de acceso a datos. Hay dos implementaciones de cada una (JDBC e Hibernate):
 * la interfaz gráfica solo usa esta interfaz, así que le da igual cuál esté funcionando.
 * Si algo falla con la BD lanzan RuntimeException con un mensaje para mostrar en un Alert.
 */
public interface DAO<T> {

    List<T> findAll();

    Optional<T> findById(int id);

    /** Si el id es null inserta (y rellena el id generado); si no, actualiza. */
    void save(T entidad);

    void delete(T entidad);
}
