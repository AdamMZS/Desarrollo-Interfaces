package cesur.dam.veterinaria.data.hibernate;

import cesur.dam.veterinaria.data.DAO;
import cesur.dam.veterinaria.models.Mascota;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class MascotaHibernateDAO implements DAO<Mascota> {

    private final SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

    @Override
    public List<Mascota> findAll() {
        try {
            // join fetch: trae el propietario en la misma consulta (la tabla lo necesita con la sesión ya cerrada)
            return sessionFactory.fromSession(session -> session
                    .createQuery("select m from Mascota m join fetch m.propietario order by m.nombre", Mascota.class)
                    .list());
        } catch (RuntimeException e) {
            throw new RuntimeException("No se han podido leer las mascotas: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Mascota> findById(int id) {
        try {
            return Optional.ofNullable(sessionFactory.fromSession(session -> session.find(Mascota.class, id)));
        } catch (RuntimeException e) {
            throw new RuntimeException("No se ha podido leer la mascota: " + e.getMessage(), e);
        }
    }

    @Override
    public void save(Mascota m) {
        try {
            sessionFactory.inTransaction(session -> {
                if (m.getId() == null) {
                    session.persist(m);
                } else {
                    session.merge(m);
                }
            });
        } catch (RuntimeException e) {
            throw new RuntimeException("No se ha podido guardar la mascota: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Mascota m) {
        try {
            sessionFactory.inTransaction(session -> {
                Mascota guardada = session.find(Mascota.class, m.getId());
                if (guardada != null) {
                    session.remove(guardada);
                }
            });
        } catch (RuntimeException e) {
            throw new RuntimeException("No se ha podido borrar la mascota: " + e.getMessage(), e);
        }
    }
}
