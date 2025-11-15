package datastructures;

import java.util.*;

public class GrafoRecomendaciones {
    private final Map<String, Set<String>> ady = new HashMap<>();

    public void agregarRelacion(String isbnA, String isbnB){
        ady.computeIfAbsent(isbnA, k -> new HashSet<>()).add(isbnB);
        ady.computeIfAbsent(isbnB, k -> new HashSet<>()).add(isbnA);
    }

    public Set<String> obtenerRecomendados(String isbn){
        return ady.getOrDefault(isbn, Set.of());
    }

    public void mostrarRelaciones(){
        ady.forEach((k, v) -> System.out.println(k + " -> " + v));
    }
}
