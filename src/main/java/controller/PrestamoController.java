package controller;

import model.Prestamo;
import services.ColaMensajes;
import utils.InputHelper;

public class PrestamoController {
    private final ColaMensajes cola = new ColaMensajes();

    public void menuPrestamos(){
        boolean volver = false;
        while(!volver){
            System.out.println("""
                \n⏳ MÓDULO DE PRÉSTAMOS (Cola FIFO)
                1. Registrar solicitud de préstamo
                2. Procesar siguiente
                3. Ver cola
                4. Volver
            """);
            int op = InputHelper.entero("Elija una opción");
            switch (op){
                case 1 -> registrarSolicitud();
                case 2 -> cola.procesarSiguientePrestamo();
                case 3 -> cola.listarSolicitudes();
                case 4 -> volver = true;
                default -> System.out.println("⚠️ Opción inválida");
            }
        }
    }

    public void registrarSolicitud(){
        String isbn = InputHelper.texto("ISBN del libro");
        String user = InputHelper.texto("ID del usuario");
        cola.encolarSolicitudPrestamo(new Prestamo(isbn, user));
    }
}
