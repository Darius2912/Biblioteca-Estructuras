package datastructures;

import java.util.*;

public class ArbolRojoNegro<K, V> {
    private final TreeMap<K, V> tree = new TreeMap<>();

    public void insertarUsuario(K id, V usuario){ tree.put(id, usuario); }
    public V buscarUsuarioPorId(K id){ return tree.get(id); }
    public V eliminarUsuario(K id){ return tree.remove(id); }
    public int cantidadUsuarios(){ return tree.size(); }
    public void listarUsuariosOrdenados(){ tree.forEach((k, v) -> System.out.println(v)); }
}
