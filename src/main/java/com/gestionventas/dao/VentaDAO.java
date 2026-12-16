package com.gestionventas.dao;

import com.gestionventas.config.Conexion;
import com.gestionventas.modelo.*;
import java.sql.*;

public class VentaDAO {
    public int registrar(Venta venta) throws SQLException {
        String sqlVenta = "INSERT INTO ventas(cliente_id,subtotal,descuento,total) VALUES(?,?,?,?)";
        String sqlDetalle = "INSERT INTO detalle_venta(venta_id,producto_id,cantidad,precio_unitario,importe) VALUES(?,?,?,?,?)";
        try (Connection cn = Conexion.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                // Agrupa líneas repetidas del mismo producto para descontar stock una sola vez.
                java.util.Map<Integer, Integer> cantidades = new java.util.LinkedHashMap<>();
                for (DetalleVenta d : venta.getDetalles()) cantidades.merge(d.getProducto().getId(), d.getCantidad(), Integer::sum);
                if (cantidades.isEmpty()) throw new SQLException("La venta debe contener productos.");

                java.util.Map<Integer, Producto> productos = new java.util.LinkedHashMap<>();
                double subtotal = 0;
                for (java.util.Map.Entry<Integer, Integer> item : cantidades.entrySet()) {
                    String consulta = "SELECT * FROM productos WHERE id=? FOR UPDATE";
                    try (PreparedStatement ps = cn.prepareStatement(consulta)) {
                        ps.setInt(1, item.getKey());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) throw new SQLException("Producto no encontrado: " + item.getKey());
                            Producto prod = mapearProducto(rs);
                            if ("FISICO".equals(prod.getTipo()) && prod.getStock() < item.getValue())
                                throw new SQLException("Stock insuficiente para " + prod.getNombre());
                            productos.put(prod.getId(), prod);
                            subtotal += prod.calcularImporte(item.getValue());
                        }
                    }
                }
                subtotal = Math.round(subtotal * 100.0) / 100.0;
                double descuento = subtotal >= 200.0 ? Math.round(subtotal * 0.10 * 100.0) / 100.0 : 0.0;
                double total = Math.round((subtotal - descuento) * 100.0) / 100.0;
                int ventaId;
                try (PreparedStatement ps = cn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, venta.getCliente().getId()); ps.setDouble(2, subtotal); ps.setDouble(3, descuento); ps.setDouble(4, total); ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) { if (!keys.next()) throw new SQLException("No se generó el ID de la venta."); ventaId = keys.getInt(1); }
                }
                for (java.util.Map.Entry<Integer, Integer> item : cantidades.entrySet()) {
                    Producto prod = productos.get(item.getKey()); int cantidad = item.getValue(); double importe = prod.calcularImporte(cantidad);
                    try (PreparedStatement ps = cn.prepareStatement(sqlDetalle)) {
                        ps.setInt(1, ventaId); ps.setInt(2, prod.getId()); ps.setInt(3, cantidad);
                        ps.setDouble(4, prod.getPrecio()); ps.setDouble(5, importe); ps.executeUpdate();
                    }
                    if ("FISICO".equals(prod.getTipo())) {
                        try (PreparedStatement ps = cn.prepareStatement("UPDATE productos SET stock=stock-? WHERE id=? AND stock>=?")) {
                            ps.setInt(1, cantidad); ps.setInt(2, prod.getId()); ps.setInt(3, cantidad);
                            if (ps.executeUpdate() == 0) throw new SQLException("El stock cambió durante la venta de " + prod.getNombre());
                        }
                    }
                }
                cn.commit(); return ventaId;
            } catch (Exception ex) {
                cn.rollback(); if (ex instanceof SQLException sqlEx) throw sqlEx;
                throw new SQLException("No se pudo registrar la venta.", ex);
            } finally { cn.setAutoCommit(true); }
        }
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        int id=rs.getInt("id"); String tipo=rs.getString("tipo");
        if ("DIGITAL".equalsIgnoreCase(tipo)) return new ProductoDigital(id,rs.getString("nombre"),rs.getDouble("precio"),rs.getInt("stock"),rs.getString("descripcion"));
        return new ProductoFisico(id,rs.getString("nombre"),rs.getDouble("precio"),rs.getInt("stock"),rs.getString("descripcion"));
    }

    /** Devuelve ventas con nombre de cliente y totales para el historial. */
    public java.util.List<Object[]> listarVentas() throws SQLException {
        java.util.List<Object[]> lista = new java.util.ArrayList<>();
        String sql = "SELECT v.id, v.fecha, c.nombre, v.subtotal, v.descuento, v.total " +
                "FROM ventas v INNER JOIN clientes c ON c.id=v.cliente_id ORDER BY v.fecha DESC, v.id DESC";
        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new Object[]{rs.getInt("id"), rs.getTimestamp("fecha"),
                    rs.getString("nombre"), rs.getDouble("subtotal"), rs.getDouble("descuento"), rs.getDouble("total")});
        }
        return lista;
    }

    public java.util.List<Object[]> listarDetalles(int ventaId) throws SQLException {
        java.util.List<Object[]> lista = new java.util.ArrayList<>();
        String sql = "SELECT d.producto_id, p.nombre, d.cantidad, d.precio_unitario, d.importe " +
                "FROM detalle_venta d INNER JOIN productos p ON p.id=d.producto_id " +
                "WHERE d.venta_id=? ORDER BY d.id";
        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, ventaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(new Object[]{rs.getInt("producto_id"), rs.getString("nombre"),
                        rs.getInt("cantidad"), rs.getDouble("precio_unitario"), rs.getDouble("importe")});
            }
        }
        return lista;
    }

}
