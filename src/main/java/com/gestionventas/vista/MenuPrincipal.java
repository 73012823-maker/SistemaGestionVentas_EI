package com.gestionventas.vista;

import com.gestionventas.dao.*;
import com.gestionventas.modelo.*;
import com.gestionventas.servicio.VentaService;
import java.sql.SQLException;
import java.util.*;

public class MenuPrincipal {
    private final Scanner sc = new Scanner(System.in);
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaService ventaService = new VentaService();

    public void iniciar() {
        int opcion;
        do {
            System.out.println("\n====================================");
            System.out.println(" SISTEMA DE GESTIÓN DE PRODUCTOS Y VENTAS");
            System.out.println("====================================");
            System.out.println("1. Registrar cliente");
            System.out.println("2. Listar clientes");
            System.out.println("3. Registrar producto");
            System.out.println("4. Listar y buscar productos");
            System.out.println("5. Registrar venta");
            System.out.println("0. Salir");
            opcion = leerEntero("Seleccione una opción: ");
            try {
                switch (opcion) {
                    case 1 -> registrarCliente();
                    case 2 -> listarClientes();
                    case 3 -> registrarProducto();
                    case 4 -> listarProductos();
                    case 5 -> registrarVenta();
                    case 0 -> System.out.println("Gracias por utilizar el sistema.");
                    default -> System.out.println("Opción no válida.");
                }
            } catch (SQLException | IllegalArgumentException e) {
                System.out.println("No se pudo completar la operación: " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void registrarCliente() throws SQLException {
        System.out.println("\n-- REGISTRO DE CLIENTE --");
        String nombre = leerTexto("Nombre: ");
        String documento = leerTexto("Documento (5-20 caracteres): ");
        String correo = leerTexto("Correo (opcional): ");
        String telefono = leerTexto("Teléfono: ");
        clienteDAO.registrar(new Cliente(0, nombre, documento, correo, telefono));
        System.out.println("Cliente registrado correctamente.");
    }

    private void listarClientes() throws SQLException {
        System.out.println("\n-- CLIENTES --");
        for (Cliente c : clienteDAO.listar()) System.out.println(c);
    }

    private void registrarProducto() throws SQLException {
        System.out.println("\n-- REGISTRO DE PRODUCTO --");
        String nombre = leerTexto("Nombre: ");
        String tipo = leerTexto("Tipo (FISICO/DIGITAL): ").toUpperCase(Locale.ROOT);
        if (!tipo.equals("FISICO") && !tipo.equals("DIGITAL"))
            throw new IllegalArgumentException("Tipo debe ser FISICO o DIGITAL.");
        double precio = leerDecimal("Precio: ");
        int stock = leerEntero("Stock (para DIGITAL puede usar 9999): ");
        String descripcion = leerTexto("Descripción: ");
        Producto p = tipo.equals("FISICO")
                ? new ProductoFisico(0, nombre, precio, stock, descripcion)
                : new ProductoDigital(0, nombre, precio, stock, descripcion);
        productoDAO.registrar(p);
        System.out.println("Producto registrado correctamente.");
    }

    private void listarProductos() throws SQLException {
        System.out.println("\n-- PRODUCTOS --");
        List<Producto> productos = productoDAO.listar();
        productos.sort(Comparator.comparing(Producto::getNombre, String.CASE_INSENSITIVE_ORDER));
        for (Producto p : productos) System.out.println(p);
        int id = leerEntero("Ingrese ID para buscar (0 para volver): ");
        if (id > 0) {
            Producto p = productoDAO.buscarPorId(id);
            System.out.println(p == null ? "Producto no encontrado." : p);
        }
    }

    private void registrarVenta() throws SQLException {
        System.out.println("\n-- NUEVA VENTA --");
        listarClientes();
        int clienteId = leerEntero("ID del cliente: ");
        Cliente cliente = clienteDAO.buscarPorId(clienteId);
        if (cliente == null) {
            System.out.println("Cliente no encontrado.");
            return;
        }

        Venta venta = new Venta(0, cliente);
        List<Producto> productos = productoDAO.listar();
        for (Producto p : productos) System.out.println(p);
        String continuar;
        do {
            int id = leerEntero("ID del producto: ");
            Producto p = productoDAO.buscarPorId(id);
            if (p == null) {
                System.out.println("Producto no encontrado.");
            } else {
                int cantidad = leerEntero("Cantidad: ");
                venta.agregarDetalle(new DetalleVenta(p, cantidad));
                System.out.printf("Importe: S/ %.2f%n", p.calcularImporte(cantidad));
            }
            continuar = leerTexto("¿Agregar otro producto? (S/N): ").toUpperCase(Locale.ROOT);
        } while (continuar.equals("S"));

        if (venta.getDetalles().isEmpty()) {
            System.out.println("No se registró la venta porque no hay detalles.");
            return;
        }
        System.out.printf("Subtotal: S/ %.2f%n", venta.calcularSubtotal());
        System.out.printf("Descuento: S/ %.2f%n", venta.calcularDescuento());
        System.out.printf("TOTAL: S/ %.2f%n", venta.calcularTotal());
        int idVenta = ventaService.confirmarVenta(venta);
        System.out.println("Venta registrada. Código: " + idVenta);
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return sc.nextLine().trim();
    }

    private int leerEntero(String mensaje) {
        while (true) {
            try { return Integer.parseInt(leerTexto(mensaje)); }
            catch (NumberFormatException e) { System.out.println("Ingrese un número entero válido."); }
        }
    }

    private double leerDecimal(String mensaje) {
        while (true) {
            try {
                double n = Double.parseDouble(leerTexto(mensaje).replace(",", "."));
                if (Double.isFinite(n) && n >= 0) return n;
                System.out.println("Ingrese un valor mayor o igual a cero.");
            } catch (NumberFormatException e) { System.out.println("Ingrese un número válido."); }
        }
    }
}
