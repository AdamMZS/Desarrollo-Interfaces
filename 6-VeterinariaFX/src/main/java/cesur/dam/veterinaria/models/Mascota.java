package cesur.dam.veterinaria.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.Period;

/** Mascota de la clínica. Cada mascota tiene un propietario. */
@Entity
@Table(name = "mascota")
public class Mascota {

    /** Valores válidos de "especie" (para el ChoiceBox del formulario). */
    public static final String[] ESPECIES = {"Perro", "Gato", "Conejo", "Otro"};

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;              // null = todavía no está guardada
    private String nombre;
    private String especie;
    private String raza;
    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;
    private Double peso;
    private boolean vacunada;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "propietario_id")
    private Propietario propietario;

    public Mascota() {
    }

    public Mascota(Integer id, String nombre, String especie, String raza, LocalDate fechaNacimiento,
                   Double peso, boolean vacunada, Propietario propietario) {
        this.id = id;
        this.nombre = nombre;
        this.especie = especie;
        this.raza = raza;
        this.fechaNacimiento = fechaNacimiento;
        this.peso = peso;
        this.vacunada = vacunada;
        this.propietario = propietario;
    }

    /** Edad en años cumplidos (0 si no tiene fecha de nacimiento). */
    public int getEdad() {
        return fechaNacimiento == null ? 0 : Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEspecie() { return especie; }
    public void setEspecie(String especie) { this.especie = especie; }
    public String getRaza() { return raza; }
    public void setRaza(String raza) { this.raza = raza; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public Double getPeso() { return peso; }
    public void setPeso(Double peso) { this.peso = peso; }
    public boolean isVacunada() { return vacunada; }
    public void setVacunada(boolean vacunada) { this.vacunada = vacunada; }
    public Propietario getPropietario() { return propietario; }
    public void setPropietario(Propietario propietario) { this.propietario = propietario; }

    @Override
    public String toString() {
        return nombre + " (" + especie + ")";
    }
}
