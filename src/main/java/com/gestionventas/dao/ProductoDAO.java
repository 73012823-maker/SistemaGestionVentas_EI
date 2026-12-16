package com.gestionventas.dao;

import com.gestionventas.config.Conexion;
import com.gestionventas.modelo.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
    public void registrar(Producto p) throws SQLException {
        String sql = "INSERT INTO productos(nombre,tipo,precio,stock,descripcion) VALUES(?,?,?,?,?)";
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getTipo());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getStock());
            ps.setString(5, p.getDescripcion());
            ps.executeUpdate();
        }
    }

    public List<Producto> listar() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos ORDER BY nombre";
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public Producto buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM productos WHERE id=?";
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public void actualizar(Producto p) throws SQLException {
        String sql = "UPDATE productos SET nombre=?, tipo=?, precio=?, stock=?, descripcion=? WHERE id=?";
        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre()); ps.setString(2, p.getTipo()); ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getStock()); ps.setString(5, p.getDescripcion()); ps.setInt(6, p.getId());
            if (ps.executeUpdate() == 0) throw new SQLException("No se encontró el producto.");
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM productos WHERE id=?";
        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new SQLException("No se encontró el producto.");
        }
    }

    public void actualizarStock(int id, int nuevoStock, Connection cn) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("UPDATE productos SET stock=? WHERE id=?")) {
            ps.setInt(1, nuevoStock);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String tipo = rs.getString("tipo");
        if ("DIGITAL".equalsIgnoreCase(tipo))
            return new ProductoDigital(id, rs.getString("nombre"), rs.getDouble("precio"),
                    rs.getInt("stock"), rs.getString("descripcion"));
        return new ProductoFisico(id, rs.getString("nombre"), rs.getDouble("precio"),
                rs.getInt("stock"), rs.getString("descripcion"));
    }
}
