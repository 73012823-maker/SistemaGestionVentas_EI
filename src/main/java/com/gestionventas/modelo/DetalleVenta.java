package com.gestionventas.modelo;

public class DetalleVenta {
    private final Producto producto;
    private final int cantidad;

    public DetalleVenta(Producto producto, int cantidad) {
        if (producto == null) throw new IllegalArgumentException("Producto obligatorio.");
        if (cantidad <= 0) throw new IllegalArgumentException("Cantidad inválida.");
        if (producto.getTipo().equals("FISICO") && cantidad > producto.getStock())
            throw new IllegalArgumentException("Stock insuficiente para " + producto.getNombre());
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public double getImporte() { return producto.calcularImporte(cantidad); }
}
