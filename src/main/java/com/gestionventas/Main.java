package com.gestionventas;

import com.gestionventas.config.Conexion;
import com.gestionventas.vista.Dashboard;
import javax.swing.*;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        try (Connection ignored = Conexion.obtenerConexion()) {
            SwingUtilities.invokeLater(() -> new Dashboard().setVisible(true));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo conectar con MySQL.\nVerifique MySQL Server, la base sistema_ventas y las credenciales en Conexion.java.\nDetalle: " + e.getMessage(),
                    "Error de conexión", JOptionPane.ERROR_MESSAGE);
        }
    }
}

//Adrian B.