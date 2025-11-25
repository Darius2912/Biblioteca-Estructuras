package controller;

import datastructures.ArbolRojoNegro;
import model.Usuario;
import persistence.MongoAPI;
import utils.InputHelper;

public class UsuarioController {

    private final ArbolRojoNegro<String, Usuario> rbt = new ArbolRojoNegro<>();

    public void cargarDesdeMongo() {
        System.out.println("");

        var docs = MongoAPI.obtenerUsuarios();

        for (var d : docs) {
            Usuario u = new Usuario(
                    d.getString("id"),
                    d.getString("nombre"),
                    d.getString("correo"),
                    d.getString("contrasena"),
                    d.getString("rol")
            );
            rbt.insertarUsuario(u.getId(), u);
        }

    }

    public void menuUsuarios() {
        boolean volver = false;
        while (!volver) {
            System.out.println("""
                    
                    👥 MÓDULO DE USUARIOS (solo Admin)
                    1. Insertar usuario (empleado/cliente)
                    2. Buscar usuario por ID
                    3. Eliminar usuario por ID
                    4. Listar usuarios (orden)
                    5. Volver
                    """);

            int op = InputHelper.entero("Elija una opción");

            switch (op) {
                case 1 -> insertarUsuario();
                case 2 -> buscarUsuario();
                case 3 -> eliminarUsuario();
                case 4 -> rbt.listarUsuariosOrdenados();
                case 5 -> volver = true;
                default -> System.out.println("⚠️ Opción inválida");
            }
        }
    }

    public void insertarUsuario() {
        String id = InputHelper.texto("ID (cédula, 9 dígitos)");

        if (!id.matches("\\d{9}")) {
            System.out.println("❌ ERROR: La cédula debe tener exactamente 9 dígitos.");
            return;
        }

        String nombre = InputHelper.texto("Nombre");
        String correo = InputHelper.texto("Correo");
        String contrasena = InputHelper.texto("Contraseña");

        System.out.println("Rol del usuario:");
        System.out.println("1. Empleado");
        System.out.println("2. Cliente");

        int op = InputHelper.entero("Seleccione una opción");
        String rol;
        switch (op) {
            case 1 -> rol = "empleado";
            case 2 -> rol = "cliente";
            default -> {
                System.out.println("❌ Rol inválido");
                return;
            }
        }

        Usuario u = new Usuario(id, nombre, correo, contrasena, rol);

        rbt.insertarUsuario(id, u);
        MongoAPI.insertarUsuario(id, nombre, correo, contrasena, rol);

        System.out.println(" " + rol + " ");
    }

    public void buscarUsuario() {
        String id = InputHelper.texto("ID a buscar");
        Usuario u = rbt.buscarUsuarioPorId(id);

        System.out.println(u != null ? ("Encontrado: " + u) : "❌ No existe");
    }

    public void eliminarUsuario() {
        String id = InputHelper.texto("ID a eliminar");
        Usuario u = rbt.eliminarUsuario(id);

        if (u != null) {
            MongoAPI.eliminarUsuarioPorId(id);
            System.out.println("🗑️ Eliminado: " + u);
        } else {
            System.out.println("❌ No existe ese ID");
        }
    }

    public void menuUsuariosEmpleado() {

        System.out.println("\n👥 LISTA DE USUARIOS (solo clientes):");

        var docs = MongoAPI.obtenerUsuarios();

        for (var d : docs) {
            String rol = d.getString("rol");

            if ("cliente".equalsIgnoreCase(rol)) {
                System.out.println(
                        "ID: " + d.getString("id") +
                                " | Nombre: " + d.getString("nombre") +
                                " | Correo: " + d.getString("correo")
                );
            }
        }
    }

}
