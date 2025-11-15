package app;

import controller.*;
import services.IntegracionNube;
import utils.InputHelper;

public class Main {
    public static void main(String[] args) {

        // Controladores
        var libros = new LibroController();
        var usuarios = new UsuarioController();
        var prestamos = new PrestamoController();
        var nube = new IntegracionNube();

        // 1) Conectar a la base de datos
        nube.conectarNube();

        // 2) Cargar datos desde MongoDB -> estructuras en memoria
        libros.cargarDesdeMongo();
        usuarios.cargarDesdeMongo();

        boolean salir = false;

        while(!salir){
            System.out.println("""
                \n=== 📖 SISTEMA DE GESTIÓN DE BIBLIOTECA ===
                1. 📚 Módulo de Libros (Árbol B+)
                2. 👥 Módulo de Usuarios (Árbol Rojo-Negro)
                3. 🔍 Búsqueda rápida (Hash)
                4. 🔗 Recomendaciones (Grafo)
                5. ⏳ Préstamos (Cola FIFO)
                6. ☁️ Nota: Sincronización se hace en cada módulo
                7. 🚪 Salir
            """);

            int op = InputHelper.entero("Seleccione una opción");

            switch (op){
                case 1 -> libros.menuLibros();
                case 2 -> usuarios.menuUsuarios();
                case 3 -> libros.menuHash();
                case 4 -> libros.menuGrafo();
                case 5 -> prestamos.menuPrestamos();
                case 6 -> System.out.println("ℹ️ La sincronización se realiza dentro de cada módulo.");
                case 7 -> salir = true;
                default -> System.out.println("⚠️ Opción inválida");
            }
        }

        // 3) Cerrar conexión al salir
        nube.cerrarNube();
        System.out.println("👋 Saliendo del sistema...");
    }
}

