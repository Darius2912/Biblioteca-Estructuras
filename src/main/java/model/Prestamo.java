package model;

import java.time.LocalDateTime;

public class Prestamo {
    private String isbn;
    private String usuarioId;
    private LocalDateTime fechaSolicitud = LocalDateTime.now();

    public Prestamo(String isbn, String usuarioId){ this.isbn = isbn; this.usuarioId = usuarioId; }
    public String getIsbn(){ return isbn; }
    public String getUsuarioId(){ return usuarioId; }
    public LocalDateTime getFechaSolicitud(){ return fechaSolicitud; }

    @Override
    public String toString(){
        return "Prestamo{isbn=" + isbn + ", usuario=" + usuarioId + ", fecha=" + fechaSolicitud + "}";
    }
}
