package com.gestionventas.modelo;

public abstract class Producto {
    private int id;
    private String nombre;
    private double precio;
    private int stock;
    private String descripcion;

    protected Producto(int id, String nombre, double precio, int stock, String descripcion) {
        setId(id);
        setNombre(nombre);
        setPrecio(precio);
        setStock(stock);
        setDescripcion(descripcion);
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("ID inválido.");
        this.id = id;
    }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().length() < 2)
            throw new IllegalArgumentException("El nombre debe tener al menos 2 caracteres.");
        this.nombre = nombre.trim();
    }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) {
        if (!Double.isFinite(precio) || precio < 0)
            throw new IllegalArgumentException("Precio inválido.");
        this.precio = Math.round(precio * 100.0) / 100.0;
    }
    public int getStock() { return stock; }
    public void setStock(int stock) {
        if (stock < 0) throw new IllegalArgumentException("El stock no puede ser negativo.");
        this.stock = stock;
    }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion == null ? "" : descripcion.trim();
    }

    public abstract String getTipo();

    public double calcularImporte(int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        return Math.round(precio * cantidad * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | %s | Tipo: %s | Precio: S/ %.2f | Stock: %d | %s",
                id, nombre, getTipo(), precio, stock, descripcion);
    }
}
