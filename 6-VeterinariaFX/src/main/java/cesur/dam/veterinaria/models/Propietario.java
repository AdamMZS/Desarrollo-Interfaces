package cesur.dam.veterinaria.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Dueño de una o varias mascotas. Las anotaciones son para Hibernate; JDBC las ignora. */
@Entity
@Table(name = "propietario")
public class Propietario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;              // null = todavía no está guardado
    private String nombre;
    private String telefono;

    public Propietario() {
    }

    public Propietario(Integer id, String nombre, String telefono) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    /** Lo que se ve en un ComboBox&lt;Propietario&gt;. */
    @Override
    public String toString() {
        return nombre;
    }

    /** Dos propietarios son el mismo si tienen el mismo id (para que el ComboBox lo encuentre al editar). */
    @Override
    public boolean equals(Object o) {
        return o instanceof Propietario otro && id != null && id.equals(otro.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}
