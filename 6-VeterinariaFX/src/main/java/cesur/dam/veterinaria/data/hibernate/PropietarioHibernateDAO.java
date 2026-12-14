package cesur.dam.veterinaria.data.hibernate;

import cesur.dam.veterinaria.data.DAO;
import cesur.dam.veterinaria.models.Propietario;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/** Cada método abre y cierra su propia sesión (fromSession / inTransaction), como en Cursus. */
public class PropietarioHibernateDAO implements DAO<Propietario> {

    private final SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

    @Override
    public List<Propietario> findAll() {
        try {
            return sessionFactory.fromSession(session ->
                    session.createQuery("from Propietario p order by p.nombre", Propietario.class).list());
        } catch (RuntimeException e) {
            throw new RuntimeException("No se han podido leer los propietarios: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Propietario> findById(int id) {
        try {
            return Optional.ofNullable(sessionFactory.fromSession(session -> session.find(Propietario.class, id)));
        } catch (RuntimeException e) {
            throw new RuntimeException("No se ha podido leer el propietario: " + e.getMessage(), e);
        }
    }

    @Override
    public void save(Propietario p) {
        try {
            sessionFactory.inTransaction(session -> {
                if (p.getId() == null) {
                    session.persist(p);          // INSERT y rellena el id
                } else {
                    session.merge(p);            // UPDATE
                }
            });
        } catch (RuntimeException e) {
            throw new RuntimeException("No se ha podido guardar el propietario: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Propietario p) {
        try {
            sessionFactory.inTransaction(session -> {
                Propietario guardado = session.find(Propietario.class, p.getId());
                if (guardado != null) {
                    session.remove(guardado);
                }
            });
        } catch (RuntimeException e) {
            throw new RuntimeException("No se ha podido borrar el propietario (¿tiene mascotas?): " + e.getMessage(), e);
        }
    }
}
