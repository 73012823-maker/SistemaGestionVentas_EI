package com.gestionventas.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Venta {
    private int id;
    private final Cliente cliente;
    private final List<DetalleVenta> detalles = new ArrayList<>();

    public Venta(int id, Cliente cliente) {
        if (cliente == null) throw new IllegalArgumentException("Debe seleccionar un cliente.");
        this.id = id;
        this.cliente = cliente;
    }

    public void agregarDetalle(DetalleVenta detalle) {
        if (detalle == null) throw new IllegalArgumentException("Detalle inválido.");
        detalles.add(detalle);
    }

    public int getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public List<DetalleVenta> getDetalles() { return Collections.unmodifiableList(detalles); }

    public double calcularSubtotal() {
        double suma = 0;
        for (DetalleVenta detalle : detalles) suma += detalle.getImporte();
        return Math.round(suma * 100.0) / 100.0;
    }

    public double calcularDescuento() {
        double tasa = calcularSubtotal() >= 200.0 ? 0.10 : 0.0;
        return Math.round(calcularSubtotal() * tasa * 100.0) / 100.0;
    }

    public double calcularTotal() {
        return Math.round((calcularSubtotal() - calcularDescuento()) * 100.0) / 100.0;
    }
}
