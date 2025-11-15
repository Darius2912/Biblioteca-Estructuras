package datastructures;

import model.Libro;
import java.util.*;

public class ArbolBMas {
    private final SortedMap<String, Libro> indicePorIsbn = new TreeMap<>();
    private final SortedMap<String, List<Libro>> indicePorTitulo = new TreeMap<>();

    public void insertarLibro(Libro libro){
        indicePorIsbn.put(libro.getIsbn(), libro);
        indicePorTitulo.computeIfAbsent(libro.getTitulo().toLowerCase(), k -> new ArrayList<>()).add(libro);
    }

    public Libro buscarLibroPorISBN(String isbn){ return indicePorIsbn.get(isbn); }

    public List<Libro> buscarLibroPorTitulo(String titulo){
        return indicePorTitulo.getOrDefault(titulo.toLowerCase(), List.of());
    }

    public Libro eliminarLibro(String isbn){
        Libro l = indicePorIsbn.remove(isbn);
        if (l != null) {
            List<Libro> lst = indicePorTitulo.getOrDefault(l.getTitulo().toLowerCase(), new ArrayList<>());
            lst.removeIf(x -> x.getIsbn().equals(isbn));
            if (lst.isEmpty()) indicePorTitulo.remove(l.getTitulo().toLowerCase());
        }
        return l;
    }

    public void mostrarIndiceOrdenadoPorISBN(){
        indicePorIsbn.values().forEach(System.out::println);
    }
}
