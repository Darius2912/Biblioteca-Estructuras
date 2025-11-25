package app;

import controller.*;
import model.Usuario;
import persistence.MongoAPI;
import utils.InputHelper;

public class Main {

    public static void main(String[] args) {

        MongoAPI.conectar();

        var libros = new LibroController();
        var usuarios = new UsuarioController();
        var prestamos = new PrestamoController();
        var login = new LoginController();

        libros.cargarDesdeMongo();
        usuarios.cargarDesdeMongo();

        boolean salirSistema = false;

        while (!salirSistema) {

            Usuario actual = login.iniciarSesion();
            if (actual == null) {
                break;
            }

            boolean cerrarSesion = false;

            while (!cerrarSesion && !salirSistema) {

                String rol = actual.getRol();

                switch (rol) {
                    case "admin" -> {
                        System.out.println("""
                                
                                   MENÚ ADMINISTRADOR
                                1. Módulo de Libros
                                2. Módulo de Usuarios
                                3. Módulo de Préstamos
                                4. Búsqueda rápida (Hash)
                                5. Cerrar sesión
                                6. Salir del sistema
                                """);

                        int op = InputHelper.entero("Opción");

                        switch (op) {
                            case 1 -> libros.menuLibros();
                            case 2 -> usuarios.menuUsuarios();
                            case 3 -> prestamos.menuPrestamosEmpleado();
                            case 4 -> libros.menuHash();
                            case 5 -> cerrarSesion = true;
                            case 6 -> {
                                cerrarSesion = true;
                                salirSistema = true;
                            }
                            default -> System.out.println("⚠️ Opción inválida");
                        }
                    }

                    case "empleado" -> {
                        System.out.println("""
            
             MENÚ EMPLEADO 
            1. Préstamos (registrar, aprobar, devolver)
            2. Gestión de Libros
            3. Consultar Clientes
            4. Cerrar sesión
            5. Salir del sistema
            """);

                        int op = InputHelper.entero("Opción");

                        switch (op) {
                            case 1 -> prestamos.menuPrestamosEmpleado();
                            case 2 -> libros.menuLibrosEmpleado();
                            case 3 -> usuarios.menuUsuariosEmpleado();
                            case 4 -> cerrarSesion = true;
                            case 5 -> {
                                cerrarSesion = true;
                                salirSistema = true;
                            }
                            default -> System.out.println("⚠️ Opción inválida");
                        }
                    }


                    case "cliente" -> {
                        System.out.println("""
                                
                                  MENÚ CLIENTE 
                                1. Consultar Libros (Búsqueda)
                                2. Solicitar préstamo
                                3. Ver estado de mis solicitudes
                                4. Cerrar sesión
                                5. Salir del sistema
                                """);

                        int op = InputHelper.entero("Opción");

                        switch (op) {
                            case 1 -> libros.menuHash();
                            case 2 -> prestamos.menuPrestamosCliente(actual.getId());
                            case 3 -> prestamos.mostrarSolicitudesCliente(actual.getId());
                            case 4 -> cerrarSesion = true;
                            case 5 -> {
                                cerrarSesion = true;
                                salirSistema = true;
                            }
                            default -> System.out.println("⚠️ Opción inválida");
                        }
                    }

                    default -> {
                        System.out.println("❌ Rol desconocido: " + rol);
                        cerrarSesion = true;
                    }
                }
            }
        }

        MongoAPI.cerrar();
        System.out.println("👋 Saliendo del sistema...");
    }
}
