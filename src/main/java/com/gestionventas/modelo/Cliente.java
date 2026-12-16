package com.gestionventas.modelo;

public class Cliente extends Persona {
    private String documento;
    private String correo;
    private String telefono;

    public Cliente(int id, String nombre, String documento, String correo, String telefono) {
        super(id, nombre);
        setDocumento(documento);
        setCorreo(correo);
        setTelefono(telefono);
    }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) {
        if (documento == null || !documento.trim().matches("[A-Za-z0-9-]{5,20}"))
            throw new IllegalArgumentException("Documento inválido (5 a 20 caracteres).");
        this.documento = documento.trim();
    }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) {
        String valor = correo == null ? "" : correo.trim();
        if (!valor.isEmpty() && !valor.matches("^[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}$"))
            throw new IllegalArgumentException("Correo inválido.");
        this.correo = valor;
    }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono == null ? "" : telefono.trim(); }

    @Override
    public String obtenerTipo() { return "Cliente"; }

    @Override
    public String toString() {
        return "ID: " + getId() + " | " + getNombre() + " | Documento: " + documento
                + " | Correo: " + correo + " | Teléfono: " + telefono;
    }
}
