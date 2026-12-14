package cesur.dam.veterinaria.data.jdbc;

import cesur.dam.veterinaria.data.DAO;
import cesur.dam.veterinaria.models.Mascota;
import cesur.dam.veterinaria.models.Propietario;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MascotaJdbcDAO implements DAO<Mascota> {

    /** JOIN para traer también el propietario de cada mascota en la misma consulta. */
    private static final String SELECT = """
            SELECT m.id, m.nombre, m.especie, m.raza, m.fecha_nacimiento, m.peso, m.vacunada,
                   p.id AS p_id, p.nombre AS p_nombre, p.telefono AS p_telefono
            FROM mascota m JOIN propietario p ON p.id = m.propietario_id
            """;

    @Override
    public List<Mascota> findAll() {
        List<Mascota> mascotas = new ArrayList<>();
        try (Connection con = ConexionJdbc.conectar();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY m.nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mascotas.add(leer(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se han podido leer las mascotas: " + e.getMessage(), e);
        }
        return mascotas;
    }

    @Override
    public Optional<Mascota> findById(int id) {
        try (Connection con = ConexionJdbc.conectar();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE m.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se ha podido leer la mascota: " + e.getMessage(), e);
        }
    }

    @Override
    public void save(Mascota m) {
        boolean nueva = m.getId() == null;
        String sql = nueva
                ? "INSERT INTO mascota (nombre, especie, raza, fecha_nacimiento, peso, vacunada, propietario_id) VALUES (?, ?, ?, ?, ?, ?, ?)"
                : "UPDATE mascota SET nombre = ?, especie = ?, raza = ?, fecha_nacimiento = ?, peso = ?, vacunada = ?, propietario_id = ? WHERE id = ?";
        try (Connection con = ConexionJdbc.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getEspecie());
            ps.setString(3, m.getRaza());
            if (m.getFechaNacimiento() == null) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(4, Date.valueOf(m.getFechaNacimiento()));     // LocalDate → java.sql.Date
            }
            ps.setDouble(5, m.getPeso());
            ps.setBoolean(6, m.isVacunada());
            ps.setInt(7, m.getPropietario().getId());
            if (!nueva) {
                ps.setInt(8, m.getId());
            }
            ps.executeUpdate();
            if (nueva) {
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        m.setId(claves.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se ha podido guardar la mascota: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Mascota m) {
        try (Connection con = ConexionJdbc.conectar();
             PreparedStatement ps = con.prepareStatement("DELETE FROM mascota WHERE id = ?")) {
            ps.setInt(1, m.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("No se ha podido borrar la mascota: " + e.getMessage(), e);
        }
    }

    private Mascota leer(ResultSet rs) throws SQLException {
        Propietario propietario = new Propietario(rs.getInt("p_id"), rs.getString("p_nombre"), rs.getString("p_telefono"));
        Date fecha = rs.getDate("fecha_nacimiento");
        return new Mascota(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("especie"),
                rs.getString("raza"),
                fecha == null ? null : fecha.toLocalDate(),               // java.sql.Date → LocalDate
                rs.getDouble("peso"),
                rs.getBoolean("vacunada"),
                propietario);
    }
}
