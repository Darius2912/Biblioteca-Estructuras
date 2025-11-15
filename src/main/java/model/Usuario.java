package model;

public class Usuario implements Comparable<Usuario> {
    private String id;
    private String nombre;

    public Usuario(String id, String nombre){ this.id = id; this.nombre = nombre; }
    public String getId(){ return id; }
    public String getNombre(){ return nombre; }

    @Override public String toString(){ return nombre + " (ID: " + id + ")"; }
    @Override public int compareTo(Usuario o){ return this.id.compareTo(o.id); }
}
