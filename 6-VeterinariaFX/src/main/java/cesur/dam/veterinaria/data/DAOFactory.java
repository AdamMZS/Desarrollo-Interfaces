package cesur.dam.veterinaria.data;

import cesur.dam.veterinaria.data.hibernate.MascotaHibernateDAO;
import cesur.dam.veterinaria.data.hibernate.PropietarioHibernateDAO;
import cesur.dam.veterinaria.data.jdbc.MascotaJdbcDAO;
import cesur.dam.veterinaria.data.jdbc.PropietarioJdbcDAO;
import cesur.dam.veterinaria.models.Mascota;
import cesur.dam.veterinaria.models.Propietario;

/**
 * Da los DAO que usa la aplicación: JDBC o Hibernate según "persistencia" en config.properties.
 * En los controladores:  DAO<Mascota> dao = DAOFactory.mascotas();
 */
public final class DAOFactory {

    private static DAO<Mascota> mascotas;
    private static DAO<Propietario> propietarios;

    private DAOFactory() {
    }

    public static DAO<Mascota> mascotas() {
        if (mascotas == null) {
            mascotas = usarHibernate() ? new MascotaHibernateDAO() : new MascotaJdbcDAO();
        }
        return mascotas;
    }

    public static DAO<Propietario> propietarios() {
        if (propietarios == null) {
            propietarios = usarHibernate() ? new PropietarioHibernateDAO() : new PropietarioJdbcDAO();
        }
        return propietarios;
    }

    private static boolean usarHibernate() {
        return "hibernate".equalsIgnoreCase(Configuracion.get("persistencia"));
    }
}
