package com.gestionventas.modelo;

public class ProductoFisico extends Producto {
    public ProductoFisico(int id, String nombre, double precio, int stock, String descripcion) {
        super(id, nombre, precio, stock, descripcion);
    }
    @Override
    public String getTipo() { return "FISICO"; }
}
