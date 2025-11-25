package model;

public class Libro implements Comparable<Libro> {

    private String isbn;
    private String titulo;
    private String autor;
    private String categoria;

    private int copias;
    private int disponibles;

    public Libro(String isbn, String titulo, String autor, String categoria, int copias) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.categoria = categoria;
        this.copias = Math.max(copias, 0);
        this.disponibles = this.copias;
    }

    public Libro(String isbn, String titulo, String autor, String categoria,
                 int copias, int disponibles) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.categoria = categoria;
        this.copias = Math.max(copias, 0);

        if (disponibles < 0) disponibles = 0;
        if (disponibles > this.copias) disponibles = this.copias;
        this.disponibles = disponibles;
    }

    public String getIsbn() { return isbn; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getCategoria() { return categoria; }
    public int getCopias() { return copias; }
    public int getDisponibles() { return disponibles; }

    public void prestar() {
        if (disponibles > 0) {
            disponibles--;
        }
    }

    public void devolver() {
        if (disponibles < copias) {
            disponibles++;
        }
    }

    @Override
    public int compareTo(Libro o) {
        return this.isbn.compareTo(o.isbn);
    }

    @Override
    public String toString() {
        return """
                %s - %s [%s] (ISBN: %s)  Copias: %d  Disponibles: %d
                """.formatted(titulo, autor, categoria, isbn, copias, disponibles);
    }
}
