package model;

public class Libro implements Comparable<Libro> {
    private String isbn;
    private String titulo;
    private String autor;
    private String categoria;

    public Libro(String isbn, String titulo, String autor, String categoria) {
        this.isbn = isbn; this.titulo = titulo; this.autor = autor; this.categoria = categoria;
    }

    public String getIsbn() { return isbn; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getCategoria() { return categoria; }

    @Override
    public String toString(){
        return titulo + " - " + autor + " [" + categoria + "] (ISBN: " + isbn + ")";
    }

    @Override
    public int compareTo(Libro o) { return this.isbn.compareTo(o.isbn); }
}
