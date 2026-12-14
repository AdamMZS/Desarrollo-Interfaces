package cesur.dam.veterinaria.data.hibernate;

import cesur.dam.veterinaria.data.Configuracion;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * La única SessionFactory de la aplicación (Singleton, como en Cursus).
 * hibernate.cfg.xml tiene el driver y las entidades; la URL, el usuario y la contraseña
 * se cogen de config.properties para no tenerlos en el XML.
 */
public final class HibernateUtil {

    private static SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            sessionFactory = new Configuration()
                    .configure()                                    // lee hibernate.cfg.xml
                    .setProperty("hibernate.connection.url", Configuracion.get("db.url"))
                    .setProperty("hibernate.connection.username", Configuracion.get("db.usuario"))
                    .setProperty("hibernate.connection.password", Configuracion.get("db.password"))
                    .buildSessionFactory();
        }
        return sessionFactory;
    }

    /** Se llama al cerrar la aplicación (App.stop). */
    public static void cerrar() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}
