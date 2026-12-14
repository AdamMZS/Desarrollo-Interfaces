package cesur.dam.veterinaria.data.jdbc;

import cesur.dam.veterinaria.data.DAO;
import cesur.dam.veterinaria.models.Propietario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PropietarioJdbcDAO implements DAO<Propietario> {

    @Override
    public List<Propietario> findAll() {
        String sql = "SELECT id, nombre, telefono FROM propietario ORDER BY nombre";
        List<Propietario> propietarios = new ArrayList<>();
        try (Connection con = ConexionJdbc.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                propietarios.add(leer(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se han podido leer los propietarios: " + e.getMessage(), e);
        }
        return propietarios;
    }

    @Override
    public Optional<Propietario> findById(int id) {
        String sql = "SELECT id, nombre, telefono FROM propietario WHERE id = ?";
        try (Connection con = ConexionJdbc.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se ha podido leer el propietario: " + e.getMessage(), e);
        }
    }

    @Override
    public void save(Propietario p) {
        try (Connection con = ConexionJdbc.conectar()) {
            if (p.getId() == null) {
                String sql = "INSERT INTO propietario (nombre, telefono) VALUES (?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, p.getNombre());
                    ps.setString(2, p.getTelefono());
                    ps.executeUpdate();
                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        if (claves.next()) {
                            p.setId(claves.getInt(1));
                        }
                    }
                }
            } else {
                String sql = "UPDATE propietario SET nombre = ?, telefono = ? WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, p.getNombre());
                    ps.setString(2, p.getTelefono());
                    ps.setInt(3, p.getId());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se ha podido guardar el propietario: " + e.getMessage(), e);
        }
    }

    /** Falla (con mensaje claro) si el propietario todavía tiene mascotas: lo impide la clave ajena. */
    @Override
    public void delete(Propietario p) {
        String sql = "DELETE FROM propietario WHERE id = ?";
        try (Connection con = ConexionJdbc.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("No se ha podido borrar el propietario (¿tiene mascotas?): " + e.getMessage(), e);
        }
    }

    private Propietario leer(ResultSet rs) throws SQLException {
        return new Propietario(rs.getInt("id"), rs.getString("nombre"), rs.getString("telefono"));
    }
}
