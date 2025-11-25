package model;

import java.time.LocalDate;

public class Prestamo {

    private String isbn;
    private String usuarioId;

    private LocalDate fechaPrestamo;
    private LocalDate fechaLimite;
    private LocalDate fechaDevolucion;
    private String estado;

    public Prestamo(String isbn, String usuarioId, String estado) {
        this.isbn = isbn;
        this.usuarioId = usuarioId;
        this.estado = estado;
    }

    public void confirmarPrestamo() {
        this.fechaPrestamo = LocalDate.now();
        this.fechaLimite = fechaPrestamo.plusMonths(2);
        this.estado = "prestado";
    }

    public void marcarDevuelto() {
        this.fechaDevolucion = LocalDate.now();
        this.estado = "devuelto";
    }

    public String getIsbn() { return isbn; }
    public String getUsuarioId() { return usuarioId; }
    public LocalDate getFechaPrestamo() { return fechaPrestamo; }
    public LocalDate getFechaLimite() { return fechaLimite; }
    public LocalDate getFechaDevolucion() { return fechaDevolucion; }
    public String getEstado() { return estado; }

    @Override
    public String toString() {
        return """
                Prestamo {
                    ISBN=%s,
                    Usuario=%s,
                    Estado=%s,
                    Inicio=%s,
                    Limite=%s,
                    Devolución=%s
                }
                """.formatted(isbn, usuarioId, estado,
                fechaPrestamo, fechaLimite, fechaDevolucion);
    }


}
