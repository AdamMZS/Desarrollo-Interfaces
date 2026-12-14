package com.examen.dao;

import com.examen.model.Categoria;
import com.examen.model.Producto;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

/**
 * El mismo DAO contra MySQL con JDBC.
 * Para usarlo: docker compose up -d, copia config.properties.example a config.properties
 * y en Servicios.java cambia new ProductoMemoriaDAO() por new ProductoJdbcDAO().
 * La conexión está fuera del código, en config.properties (que no se sube a git), como en Cursus.
 */
public class ProductoJdbcDAO implements ProductoDAO {

    private final String url;
    private final String usuario;
    private final String password;

    public ProductoJdbcDAO() {
        Properties config = new Properties();
        try (InputStream entrada = new FileInputStream("config.properties")) {
            config.load(entrada);
        } catch (IOException e) {
            throw new UncheckedIOException("Falta config.properties (copia config.properties.example)", e);
        }
        url = config.getProperty("db.url");
        usuario = config.getProperty("db.usuario");
        password = config.getProperty("db.password");
    }

    private static final String COLUMNAS = "id, nombre, categoria, precio, stock, fecha_alta, disponible, descripcion";

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, usuario, password);
    }

    @Override
    public List<Producto> listar() {
        String sql = "SELECT " + COLUMNAS + " FROM producto ORDER BY nombre";
        List<Producto> lista = new ArrayList<>();
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron cargar los productos: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Producto> buscar(int id) {
        String sql = "SELECT " + COLUMNAS + " FROM producto WHERE id = ?";
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo buscar el producto " + id, e);
        }
    }

    @Override
    public void guardar(Producto p) {
        if (p.getId() == null) {
            insertar(p);
        } else {
            actualizar(p);
        }
    }

    private void insertar(Producto p) {
        String sql = "INSERT INTO producto (nombre, categoria, precio, stock, fecha_alta, disponible, descripcion) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            rellenar(ps, p);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    p.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo guardar el producto: " + e.getMessage(), e);
        }
    }

    private void actualizar(Producto p) {
        String sql = "UPDATE producto SET nombre = ?, categoria = ?, precio = ?, stock = ?, fecha_alta = ?, "
                + "disponible = ?, descripcion = ? WHERE id = ?";
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            rellenar(ps, p);
            ps.setInt(8, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo actualizar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean borrar(int id) {
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement("DELETE FROM producto WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo borrar el producto " + id, e);
        }
    }

    private void rellenar(PreparedStatement ps, Producto p) throws SQLException {
        ps.setString(1, p.getNombre());
        ps.setString(2, p.getCategoria().name());
        ps.setDouble(3, p.getPrecio());
        ps.setInt(4, p.getStock());
        ps.setDate(5, p.getFechaAlta() == null ? null : Date.valueOf(p.getFechaAlta()));
        ps.setBoolean(6, p.isDisponible());
        ps.setString(7, p.getDescripcion());
    }

    private Producto mapRow(ResultSet rs) throws SQLException {
        Date fecha = rs.getDate("fecha_alta");
        return new Producto(rs.getInt("id"), rs.getString("nombre"), Categoria.valueOf(rs.getString("categoria")),
                rs.getDouble("precio"), rs.getInt("stock"), fecha == null ? null : fecha.toLocalDate(),
                rs.getBoolean("disponible"), rs.getString("descripcion"));
    }
}
