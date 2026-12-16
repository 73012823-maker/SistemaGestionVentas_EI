package com.gestionventas.modelo;

public abstract class Persona {
    private int id;
    private String nombre;

    protected Persona(int id, String nombre) {
        setId(id);
        setNombre(nombre);
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("El ID no puede ser negativo.");
        this.id = id;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty())
            throw new IllegalArgumentException("El nombre es obligatorio.");
        this.nombre = nombre.trim();
    }

    public abstract String obtenerTipo();
}
