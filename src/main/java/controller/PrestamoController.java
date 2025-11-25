package controller;

import model.Libro;
import model.Prestamo;
import persistence.MongoAPI;
import utils.InputHelper;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class PrestamoController {

    private final Queue<Prestamo> colaSolicitudes = new LinkedList<>();

    public void menuPrestamosEmpleado() {
        boolean volver = false;

        while (!volver) {
            System.out.println("""
                    
                    ⏳ MÓDULO DE PRÉSTAMOS (Empleado/Admin)
                    1. Ver solicitudes en cola
                    2. Aprobar siguiente solicitud
                    3. Registrar devolución
                    4. Ver préstamos activos
                    5. Volver
                    """);

            int op = InputHelper.entero("Elija una opción");

            switch (op) {
                case 1 -> listarSolicitudes();
                case 2 -> aprobarSiguienteSolicitud();
                case 3 -> registrarDevolucion();
                case 4 -> mostrarPrestamosActivos();
                case 5 -> volver = true;
                default -> System.out.println("⚠️ Opción inválida");
            }
        }
    }

    public void menuPrestamosCliente(String idCliente) {
        boolean volver = false;

        while (!volver) {
            System.out.println("""
                    
                    📘 MÓDULO DE PRÉSTAMOS (Cliente)
                    1. Buscar y solicitar libro
                    2. Ver estado de mis solicitudes
                    3. Volver
                    """);

            int op = InputHelper.entero("Elija una opción");

            switch (op) {
                case 1 -> menuSolicitudCliente(idCliente);
                case 2 -> mostrarSolicitudesCliente(idCliente);
                case 3 -> volver = true;
                default -> System.out.println("⚠️ Opción inválida");
            }
        }
    }

    // Submenú de búsqueda para cliente
    private void menuSolicitudCliente(String idCliente) {
        System.out.println("""
                
                🔍 BÚSQUEDA DE LIBROS
                1. Buscar por título
                2. Buscar por autor
                3. Volver
                """);

        int op = InputHelper.entero("Opción");

        switch (op) {
            case 1 -> buscarYSolicitar(idCliente, "titulo");
            case 2 -> buscarYSolicitar(idCliente, "autor");
            case 3 -> { /* volver */ }
            default -> System.out.println("⚠️ Opción inválida");
        }
    }

    private void buscarYSolicitar(String idCliente, String tipoBusqueda) {
        String dato = InputHelper.texto("Ingrese el " + tipoBusqueda + " a buscar:");

        var libros = MongoAPI.obtenerLibrosComoObjetos();
        List<Libro> resultados = new ArrayList<>();

        for (Libro l : libros) {
            if (tipoBusqueda.equals("titulo") &&
                    l.getTitulo().equalsIgnoreCase(dato)) {
                resultados.add(l);
            }
            if (tipoBusqueda.equals("autor") &&
                    l.getAutor().equalsIgnoreCase(dato)) {
                resultados.add(l);
            }
        }

        if (resultados.isEmpty()) {
            System.out.println("❌ No se encontraron libros que coincidan.");
            return;
        }

        System.out.println("\n📚 Resultados encontrados:");
        int i = 1;
        for (Libro l : resultados) {
            System.out.println(i++ + ". " + l);
        }

        int sel = InputHelper.entero("Seleccione el número del libro para solicitar:");

        if (sel < 1 || sel > resultados.size()) {
            System.out.println("❌ Selección inválida.");
            return;
        }

        Libro elegido = resultados.get(sel - 1);

        registrarSolicitud(idCliente, elegido.getIsbn());
    }

    public void registrarSolicitud(String usuarioId, String isbn) {
        int disponibles = MongoAPI.copiasDisponibles(isbn);
        String estado = disponibles > 0 ? "solicitado" : "en_espera";

        Prestamo p = new Prestamo(isbn, usuarioId, estado);
        colaSolicitudes.add(p);
        MongoAPI.insertarSolicitud(p);

        if (disponibles > 0) {
            System.out.println("📌 Libro disponible. El empleado aprobará tu préstamo.");
        } else {
            System.out.println("📌 No hay copias disponibles. Quedás en lista de espera.");
        }
    }

    private void listarSolicitudes() {
        if (colaSolicitudes.isEmpty()) {
            System.out.println("📭 No hay solicitudes pendientes en la cola local.");
            return;
        }

        System.out.println("\n📌 Solicitudes en cola:");
        for (Prestamo p : colaSolicitudes) {
            System.out.println(" → " + p);
        }
    }

    private void aprobarSiguienteSolicitud() {
        if (colaSolicitudes.isEmpty()) {
            System.out.println("📭 No hay solicitudes en cola.");
            return;
        }

        Prestamo p = colaSolicitudes.poll();

        System.out.println("📘 Procesando solicitud:");
        System.out.println(p);

        int disponibles = MongoAPI.copiasDisponibles(p.getIsbn());
        if (disponibles <= 0) {
            System.out.println("❌ No hay copias disponibles. Se mantiene en espera.");
            Prestamo espera = new Prestamo(p.getIsbn(), p.getUsuarioId(), "en_espera");
            MongoAPI.actualizarEstadoPrestamo(espera);
            return;
        }

        p.confirmarPrestamo();
        MongoAPI.actualizarEstadoPrestamo(p);
        MongoAPI.reducirCopia(p.getIsbn());

        System.out.println("✅ Préstamo aprobado. Fecha límite: " + p.getFechaLimite());
    }

    private void registrarDevolucion() {
        String isbn = InputHelper.texto("ISBN del libro devuelto");

        Prestamo activo = MongoAPI.obtenerPrestamoActivo(isbn);

        if (activo == null) {
            System.out.println("❌ No hay un préstamo activo para este libro.");
            return;
        }

        activo.marcarDevuelto();
        MongoAPI.actualizarEstadoPrestamo(activo);
        MongoAPI.incrementarCopia(isbn);

        System.out.println("📗 Devolución registrada para el usuario " + activo.getUsuarioId());

        Prestamo siguiente = MongoAPI.obtenerSiguienteEnEspera(isbn);
        if (siguiente != null) {
            System.out.println("📩 Hay un usuario en espera. Su solicitud se agrega a la cola.");
            colaSolicitudes.add(siguiente);
        }
    }

    public void mostrarSolicitudesCliente(String id) {
        var lista = MongoAPI.obtenerSolicitudesDeUsuario(id);

        System.out.println("\n📄 Estado de tus solicitudes:");
        if (lista.isEmpty()) {
            System.out.println("No tenés solicitudes registradas.");
        } else {
            lista.forEach(System.out::println);
        }
    }

    public void mostrarPrestamosActivos() {
        var lista = MongoAPI.obtenerPrestamosActivos();
        System.out.println("\n📗 Préstamos activos en el sistema:");
        if (lista.isEmpty()) {
            System.out.println("No hay préstamos activos.");
        } else {
            lista.forEach(System.out::println);
        }
    }
}
