package com.gestionventas.modelo;

public class ProductoDigital extends Producto {
    public ProductoDigital(int id, String nombre, double precio, int stock, String descripcion) {
        super(id, nombre, precio, stock, descripcion);
    }
    @Override
    public String getTipo() { return "DIGITAL"; }

    @Override
    public double calcularImporte(int cantidad) {
        // Sobrescritura: los productos digitales no requieren control de stock en esta versión.
        return super.calcularImporte(cantidad);
    }
}
