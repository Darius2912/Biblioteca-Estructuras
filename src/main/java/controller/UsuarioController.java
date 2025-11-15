package controller;

import datastructures.ArbolRojoNegro;
import model.Usuario;
import services.IntegracionNube;
import utils.InputHelper;

public class UsuarioController {

    private final ArbolRojoNegro<String, Usuario> rbt = new ArbolRojoNegro<>();
    private final IntegracionNube nube = new IntegracionNube();

    public void cargarDesdeMongo() {
        System.out.println("");

        var lista = nube.obtenerUsuariosDesdeNube();

        for (Usuario u : lista) {
            rbt.insertarUsuario(u.getId(), u);
        }


    }

    public void menuUsuarios(){
        boolean volver = false;
        while(!volver){
            System.out.println("""
                \n👥 MÓDULO DE USUARIOS 
                1. Insertar usuario
                2. Buscar usuario por ID
                3. Eliminar usuario por ID
                4. Listar usuarios (orden)
                5. Volver
            """);
            int op = InputHelper.entero("Elija una opción");
            switch (op){
                case 1 -> insertarUsuario();
                case 2 -> buscarUsuario();
                case 3 -> eliminarUsuario();
                case 4 -> rbt.listarUsuariosOrdenados();
                case 5 -> sincronizarDesdeNube();
                case 6 -> volver = true;
                default -> System.out.println("⚠️ Opción inválida");
            }
        }
    }

    public void insertarUsuario(){
        String id = InputHelper.texto("ID (cédula)");

        if (!InputHelper.esCedulaValida(id)) {
            System.out.println(" ERROR: La cédula debe tener 9 dígitos.");
            return;
        }

        String nombre = InputHelper.texto("Nombre");

        Usuario u = new Usuario(id, nombre);
        rbt.insertarUsuario(id, u);
        nube.guardarUsuarioEnNube(u);

    }

    public void buscarUsuario(){
        String id = InputHelper.texto("ID a buscar");
        Usuario u = rbt.buscarUsuarioPorId(id);
        System.out.println(u != null ? ("Encontrado: " + u) : "No existe");
    }

    public void eliminarUsuario(){
        String id = InputHelper.texto("ID a eliminar");
        Usuario u = rbt.eliminarUsuario(id);

        if (u != null){
            nube.eliminarUsuarioEnNube(id);
            System.out.println("🗑️ Eliminado: " + u);
        } else {
            System.out.println("No existe ese ID");
        }
    }

    public void sincronizarDesdeNube(){
        for (var u : nube.obtenerUsuariosDesdeNube()){
            rbt.insertarUsuario(u.getId(), u);
        }
        System.out.println(" Usuarios cargados ");
    }
}
