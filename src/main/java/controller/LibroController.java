package controller;

import datastructures.*;
import model.Libro;
import services.IntegracionNube;
import utils.InputHelper;

import java.util.List;

public class LibroController {
    private final ArbolBMas arbolBMas = new ArbolBMas();
    private final HashDinamico hash = new HashDinamico();
    private final GrafoRecomendaciones grafo = new GrafoRecomendaciones();
    private final IntegracionNube nube = new IntegracionNube();

    public void cargarDesdeMongo() {
        System.out.println("");

        List<Libro> lista = nube.obtenerLibrosDesdeNube();  // usa tu IntegracionNube

        for (Libro l : lista) {

            arbolBMas.insertarLibro(l);

            hash.indexarPorAutor(l);
            hash.indexarPorCategoria(l);


        }


    }

    public void menuLibros(){
        boolean volver = false;
        while(!volver){
            System.out.println("""
                \n📚 MÓDULO DE LIBROS (Árbol B+)
                1. Insertar libro
                2. Buscar por ISBN
                3. Buscar por título
                4. Eliminar por ISBN
                5. Mostrar índice por ISBN (ordenado)
                6. Volver
            """);
            int op = InputHelper.entero("Elija una opción");
            switch (op){
                case 1 -> insertarLibro();
                case 2 -> buscarLibroPorISBN();
                case 3 -> buscarLibroPorTitulo();
                case 4 -> eliminarLibroPorISBN();
                case 5 -> arbolBMas.mostrarIndiceOrdenadoPorISBN();
                case 6 -> volver = true;
                default -> System.out.println("⚠️ Opción inválida");
            }
        }
    }

    public void menuHash(){
        boolean volver = false;
        while(!volver){
            System.out.println("""
                \n🔍 BÚSQUEDA RÁPIDA (Hash dinámico)
                1. Reindexar desde nube
                2. Buscar por autor
                3. Buscar por categoría
                4. Volver
            """);
            int op = InputHelper.entero("Elija una opción");
            switch (op){
                case 1 -> reindexarDesdeNube();
                case 2 -> buscarPorAutor();
                case 3 -> buscarPorCategoria();
                case 4 -> volver = true;
                default -> System.out.println("⚠️ Opción inválida");
            }
        }
    }

    public void menuGrafo(){
        boolean volver = false;
        while(!volver){
            System.out.println("""
                \n🔗 RECOMENDACIONES 
                1. Agregar relación libro-libro
                2. Ver recomendados por ISBN
                3. Ver todas las relaciones
                4. Volver
            """);
            int op = InputHelper.entero("Elija una opción");
            switch (op){
                case 1 -> agregarRelacion();
                case 2 -> verRecomendados();
                case 3 -> grafo.mostrarRelaciones();
                case 4 -> volver = true;
                default -> System.out.println("⚠️ Opción inválida");
            }
        }
    }

    public void insertarLibro(){
        String isbn = InputHelper.texto("ISBN (ISBN-10 o ISBN-13)");

        if (!InputHelper.esISBN(isbn)) {
            System.out.println(" ERROR: El ISBN ingresado no es válido según los estándares ISBN-10 / ISBN-13.");
            return;
        }

        String titulo = InputHelper.texto("Título");
        String autor = InputHelper.texto("Autor");
        String categoria = InputHelper.texto("Categoría");

        Libro l = new Libro(isbn, titulo, autor, categoria);

        arbolBMas.insertarLibro(l);
        hash.indexarPorAutor(l);
        hash.indexarPorCategoria(l);
        nube.guardarLibroEnNube(l);

        System.out.println("✅ Libro insertado en índice, hash y nube");
    }


    public void buscarLibroPorISBN(){
        String isbn = InputHelper.texto("ISBN a buscar");
        Libro l = arbolBMas.buscarLibroPorISBN(isbn);
        System.out.println(l != null ? ("Encontrado: " + l) : "No existe");
    }

    public void buscarLibroPorTitulo(){
        String t = InputHelper.texto("Título exacto a buscar");
        List<Libro> lista = arbolBMas.buscarLibroPorTitulo(t);
        if (lista.isEmpty()) System.out.println("Sin resultados");
        else lista.forEach(System.out::println);
    }

    public void eliminarLibroPorISBN(){
        String isbn = InputHelper.texto("ISBN a eliminar");
        var l = arbolBMas.eliminarLibro(isbn);
        if (l != null){
            nube.eliminarLibroEnNube(isbn);
            System.out.println(" Eliminado: " + l);
        } else {
            System.out.println("No existe ese ISBN");
        }
    }

    public void reindexarDesdeNube(){
        hash.limpiarIndices();
        for (Libro l : nube.obtenerLibrosDesdeNube()){
            hash.indexarPorAutor(l);
            hash.indexarPorCategoria(l);
        }
        System.out.println("");
    }

    public void buscarPorAutor(){
        String a = InputHelper.texto("Autor");
        var r = hash.buscarPorAutor(a);
        if (r.isEmpty()) System.out.println("Sin resultados"); else r.forEach(System.out::println);
    }

    public void buscarPorCategoria(){
        String c = InputHelper.texto("Categoría");
        var r = hash.buscarPorCategoria(c);
        if (r.isEmpty()) System.out.println("Sin resultados"); else r.forEach(System.out::println);
    }

    public void agregarRelacion(){
        String a = InputHelper.texto("ISBN A");
        String b = InputHelper.texto("ISBN B");
        grafo.agregarRelacion(a, b);
        System.out.println("🔗 Relación agregada");
    }

    public void verRecomendados(){
        String isbn = InputHelper.texto("ISBN base");
        var set = grafo.obtenerRecomendados(isbn);
        if (set.isEmpty()) System.out.println("Sin recomendaciones");
        else System.out.println("Recomendados: " + set);
    }

}
