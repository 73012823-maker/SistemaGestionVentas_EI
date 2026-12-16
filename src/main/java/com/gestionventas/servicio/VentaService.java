package com.gestionventas.servicio;

import com.gestionventas.dao.VentaDAO;
import com.gestionventas.modelo.Venta;
import java.sql.SQLException;

public class VentaService {
    private final VentaDAO ventaDAO = new VentaDAO();

    public int confirmarVenta(Venta venta) throws SQLException {
        if (venta.getDetalles().isEmpty())
            throw new IllegalArgumentException("La venta debe contener al menos un producto.");
        return ventaDAO.registrar(venta);
    }
}
