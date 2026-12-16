package com.gestionventas.dao;

import com.gestionventas.config.Conexion;
import com.gestionventas.modelo.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    public void registrar(Cliente c) throws SQLException {
        String sql = "INSERT INTO clientes(nombre, documento, correo, telefono) VALUES(?,?,?,?)";
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDocumento());
            ps.setString(3, c.getCorreo());
            ps.setString(4, c.getTelefono());
            ps.executeUpdate();
        }
    }

    public List<Cliente> listar() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes ORDER BY nombre";
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new Cliente(rs.getInt("id"), rs.getString("nombre"),
                    rs.getString("documento"), rs.getString("correo"), rs.getString("telefono")));
        }
        return lista;
    }

    public Cliente buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM clientes WHERE id=?";
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Cliente(rs.getInt("id"), rs.getString("nombre"),
                        rs.getString("documento"), rs.getString("correo"), rs.getString("telefono"));
            }
        }
        return null;
    }

    public void actualizar(Cliente c) throws SQLException {
        String sql = "UPDATE clientes SET nombre=?, documento=?, correo=?, telefono=? WHERE id=?";
        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre()); ps.setString(2, c.getDocumento());
            ps.setString(3, c.getCorreo()); ps.setString(4, c.getTelefono()); ps.setInt(5, c.getId());
            if (ps.executeUpdate() == 0) throw new SQLException("No se encontró el cliente.");
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id=?";
        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new SQLException("No se encontró el cliente.");
        }
    }

}
