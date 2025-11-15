package datastructures;

import model.Libro;
import java.util.*;

public class HashDinamico {
    private final Map<String, List<Libro>> porAutor = new HashMap<>();
    private final Map<String, List<Libro>> porCategoria = new HashMap<>();

    public void indexarPorAutor(Libro libro){
        porAutor.computeIfAbsent(libro.getAutor().toLowerCase(), k -> new ArrayList<>()).add(libro);
    }
    public void indexarPorCategoria(Libro libro){
        porCategoria.computeIfAbsent(libro.getCategoria().toLowerCase(), k -> new ArrayList<>()).add(libro);
    }
    public List<Libro> buscarPorAutor(String autor){ return porAutor.getOrDefault(autor.toLowerCase(), List.of()); }
    public List<Libro> buscarPorCategoria(String cat){ return porCategoria.getOrDefault(cat.toLowerCase(), List.of()); }
    public void limpiarIndices(){ porAutor.clear(); porCategoria.clear(); }
}
