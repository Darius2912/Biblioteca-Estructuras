package controller;

import datastructures.ArbolBMas;
import datastructures.HashDinamico;
import datastructures.GrafoRecomendaciones;
import model.Libro;
import persistence.MongoAPI;
import utils.InputHelper;

import java.util.List;

public class LibroController {

    private final ArbolBMas arbolBMas = new ArbolBMas();
    private final HashDinamico hash = new HashDinamico();
    private final GrafoRecomendaciones grafo = new GrafoRecomendaciones();

    public void cargarDesdeMongo() {
        var lista = MongoAPI.obtenerLibrosComoObjetos();
        for (Libro l : lista) {
            arbolBMas.insertarLibro(l);
            hash.indexarPorAutor(l);
            hash.indexarPorCategoria(l);
        }
    }

    public void menuLibros() {
        boolean volver = false;

        while (!volver) {
            System.out.println("""
                
                📚 MÓDULO DE LIBROS 
                1. Insertar libro
                2. Buscar por ISBN
                3. Buscar por título
                4. Eliminar por ISBN
                5. Mostrar índice por ISBN (ordenado)
                6. Ver a quién está prestado     
                7. Volver
                """);

            int op = InputHelper.entero("Elija una opción");
            switch (op) {
                case 1 -> insertarLibro();
                case 2 -> buscarLibroPorISBN();
                case 3 -> buscarLibroPorTitulo();
                case 4 -> eliminarLibroPorISBN();
                case 5 -> arbolBMas.mostrarIndiceOrdenadoPorISBN();
                case 6 -> verEstadoLibro();
                case 7 -> volver = true;
                default -> System.out.println("⚠️ Opción inválida");
            }
        }
    }

    public void menuHash() {
        boolean volver = false;

        while (!volver) {
            System.out.println("""
                
                 BÚSQUEDA RÁPIDA 
                1. Buscar por autor
                2. Buscar por categoría
                3. Volver
                """);

            int op = InputHelper.entero("Elija una opción");
            switch (op) {
                case 1 -> buscarPorAutor();
                case 2 -> buscarPorCategoria();
                case 3 -> volver = true;
                default -> System.out.println("⚠️ Opción inválida");
            }
        }
    }

    public void menuGrafo() {
        boolean volver = false;

        while (!volver) {
            System.out.println("""
                
                🔗 RECOMENDACIONES 
                1. Agregar relación libro-libro
                2. Ver recomendados por ISBN
                3. Ver todas las relaciones
                4. Volver
                """);

            int op = InputHelper.entero("Elija una opción");
            switch (op) {
                case 1 -> agregarRelacion();
                case 2 -> verRecomendados();
                case 3 -> grafo.mostrarRelaciones();
                case 4 -> volver = true;
                default -> System.out.println("⚠️ Opción inválida");
            }
        }
    }

    public void menuLibrosEmpleado() {
        boolean volver = false;

        while (!volver) {
            System.out.println("""
                
                 MÓDULO DE LIBROS – EMPLEADO
                1. Insertar libro
                2. Buscar por ISBN
                3. Buscar por título
                4. Buscar por autor 
                5. Buscar por Genero
                6. Aumentar copias
                7. Reducir copias
                8. Ver a quién está prestado
                9. Volver
                """);

            int op = InputHelper.entero("Opción");

            switch (op) {
                case 1 -> insertarLibro();
                case 2 -> buscarLibroPorISBN();
                case 3 -> buscarLibroPorTitulo();
                case 4 -> buscarPorAutor();
                case 5 -> buscarPorCategoria();
                case 6 -> aumentarCopias();
                case 7 -> reducirCopias();
                case 8 -> verEstadoLibro();
                case 9 -> volver = true;
                default -> System.out.println("⚠️ Opción inválida");
            }
        }
    }

    public void insertarLibro() {
        String isbn = InputHelper.texto("ISBN (13 dígitos)");

        if (!isbn.matches("\\d{13}")) {
            System.out.println("❌ ERROR: El ISBN debe tener exactamente 13 dígitos.");
            return;
        }

        String titulo = InputHelper.texto("Título");
        String autor = InputHelper.texto("Autor");
        String categoria = InputHelper.texto("Genero");
        int copias = InputHelper.entero("Cantidad de copias del libro");

        if (copias <= 0) {
            System.out.println("❌ Debe registrar al menos 1 copia.");
            return;
        }

        Libro l = new Libro(isbn, titulo, autor, categoria, copias);

        arbolBMas.insertarLibro(l);
        hash.indexarPorAutor(l);
        hash.indexarPorCategoria(l);

        MongoAPI.insertarLibro(isbn, titulo, autor, categoria, copias);

    }

    public void buscarLibroPorISBN() {
        String isbn = InputHelper.texto("ISBN a buscar");
        Libro l = arbolBMas.buscarLibroPorISBN(isbn);
        System.out.println(l != null ? l : "❌ No existe ese libro");
    }

    public void buscarLibroPorTitulo() {
        String titulo = InputHelper.texto("Título exacto");
        List<Libro> lista = arbolBMas.buscarLibroPorTitulo(titulo);
        if (lista.isEmpty()) System.out.println("📭 Sin resultados");
        else lista.forEach(System.out::println);
    }

    public void eliminarLibroPorISBN() {
        String isbn = InputHelper.texto("ISBN a eliminar");
        Libro l = arbolBMas.eliminarLibro(isbn);

        if (l != null) {
            MongoAPI.eliminarLibroPorIsbn(isbn);
            System.out.println("🗑️ Eliminado: " + l);
        } else {
            System.out.println("❌ No existe ese ISBN");
        }
    }

    public void reindexarDesdeAtlas() {
        hash.limpiarIndices();
        for (Libro l : MongoAPI.obtenerLibrosComoObjetos()) {
            hash.indexarPorAutor(l);
            hash.indexarPorCategoria(l);
        }
        System.out.println("");
    }

    public void buscarPorAutor() {
        String autor = InputHelper.texto("Autor");
        var lista = hash.buscarPorAutor(autor);
        if (lista.isEmpty()) System.out.println("📭 Sin resultados");
        else lista.forEach(System.out::println);
    }

    public void buscarPorCategoria() {
        String cat = InputHelper.texto("Genero");
        var lista = hash.buscarPorCategoria(cat);
        if (lista.isEmpty()) System.out.println("📭 Sin resultados");
        else lista.forEach(System.out::println);
    }

    public void agregarRelacion() {
        String a = InputHelper.texto("ISBN A");
        String b = InputHelper.texto("ISBN B");
        grafo.agregarRelacion(a, b);
        System.out.println("🔗 Relación agregada");
    }

    public void verRecomendados() {
        String isbn = InputHelper.texto("ISBN base");
        var set = grafo.obtenerRecomendados(isbn);
        if (set.isEmpty()) System.out.println("📭 Sin recomendaciones");
        else System.out.println("👉 Recomendados: " + set);
    }

    private void aumentarCopias() {
        String isbn = InputHelper.texto("ISBN del libro al que desea agregar copias:");
        int cantidad = InputHelper.entero("Cantidad a agregar:");

        if (cantidad <= 0) {
            System.out.println("❌ La cantidad debe ser mayor a 0.");
            return;
        }

        MongoAPI.aumentarCopias(isbn, cantidad);
        System.out.println("✔ Copias agregadas correctamente.");
    }

    private void reducirCopias() {
        String isbn = InputHelper.texto("ISBN del libro al que desea reducir copias:");
        int cantidad = InputHelper.entero("Cantidad a reducir:");

        if (cantidad <= 0) {
            System.out.println("❌ La cantidad debe ser mayor a 0.");
            return;
        }

        MongoAPI.reducirCopias(isbn, cantidad);
        System.out.println("✔ Copias reducidas correctamente.");
    }

    private void verEstadoLibro() {
        String isbn = InputHelper.texto("ISBN del libro");

        String quien = MongoAPI.obtenerUsuarioQueTienePrestado(isbn);

        if (quien == null) {
            System.out.println("📗 El libro NO está prestado actualmente.");
        } else {
            System.out.println("📕 El libro está prestado a: " + quien);
        }
    }


}
