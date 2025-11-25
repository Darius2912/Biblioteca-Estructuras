package persistence;

import com.mongodb.client.*;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import model.Libro;
import model.Prestamo;
import model.Usuario;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class MongoAPI {

    private static MongoClient client;
    private static MongoDatabase db;

    private static final String ATLAS_URI =
            "mongodb+srv://dario:Mz8NHnRhkPUZCfqo@biblioteca.xrhp31n.mongodb.net/?retryWrites=true&w=majority&appName=Biblioteca";

    public static void conectar() {
        try {
            client = MongoClients.create(ATLAS_URI);
            db = client.getDatabase("biblioteca");
            System.out.println("️ Conectado a Mongo");
        } catch (Exception e) {
            System.out.println(" Error al conectar a Mongo");
            e.printStackTrace();
        }
    }

    public static void cerrar() {
        if (client != null) {
            client.close();
            System.out.println(" Conexión con Atlas");
        }
    }

    private static MongoCollection<Document> colLibros() {
        if (db == null) conectar();
        return db.getCollection("libros");
    }

    private static MongoCollection<Document> colUsuarios() {
        if (db == null) conectar();
        return db.getCollection("usuarios");
    }

    private static MongoCollection<Document> colPrestamos() {
        if (db == null) conectar();
        return db.getCollection("prestamos");
    }

    public static void insertarLibro(String isbn, String titulo, String autor,
                                     String categoria, int copias) {
        colLibros().insertOne(
                new Document("isbn", isbn)
                        .append("titulo", titulo)
                        .append("autor", autor)
                        .append("genero", categoria)
                        .append("copias", copias)
                        .append("disponibles", copias)
        );
        System.out.println(" Libro insertado : " + titulo);
    }

    public static List<Document> obtenerLibros() {
        List<Document> out = new ArrayList<>();
        for (Document d : colLibros().find()) out.add(d);
        return out;
    }

    public static void eliminarLibroPorIsbn(String isbn) {
        colLibros().deleteOne(new Document("isbn", isbn));
    }

    public static List<Libro> obtenerLibrosComoObjetos() {
        List<Libro> lista = new ArrayList<>();
        for (Document d : colLibros().find()) {
            String isbn = d.getString("isbn");
            String titulo = d.getString("titulo");
            String autor = d.getString("autor");
            String categoria = d.getString("genero");
            int copias = d.getInteger("copias", 0);
            int disponibles = d.getInteger("disponibles", copias);
            lista.add(new Libro(isbn, titulo, autor, categoria, copias, disponibles));
        }
        return lista;
    }

    public static int copiasDisponibles(String isbn) {
        Document d = colLibros().find(Filters.eq("isbn", isbn)).first();
        if (d == null) return 0;
        Integer disp = d.getInteger("disponibles");
        return disp != null ? disp : 0;
    }

    public static void reducirCopia(String isbn) {
        colLibros().updateOne(
                Filters.eq("isbn", isbn),
                Updates.inc("disponibles", -1)
        );
    }

    public static void incrementarCopia(String isbn) {
        colLibros().updateOne(
                Filters.eq("isbn", isbn),
                Updates.inc("disponibles", 1)
        );
    }

    public static void aumentarCopias(String isbn, int cantidad) {
        colLibros().updateOne(
                Filters.eq("isbn", isbn),
                Updates.combine(
                        Updates.inc("copias", cantidad),
                        Updates.inc("disponibles", cantidad)
                )
        );
        System.out.println("📘 Se aumentaron " + cantidad + " copias del libro " + isbn);
    }

    public static void reducirCopias(String isbn, int cantidad) {
        Document libro = colLibros().find(Filters.eq("isbn", isbn)).first();

        if (libro == null) {
            System.out.println("❌ Libro no existe.");
            return;
        }

        int disponibles = libro.getInteger("disponibles");
        int copias = libro.getInteger("copias");

        if (cantidad > disponibles) {
            System.out.println("❌ No se pueden reducir más copias de las disponibles.");
            return;
        }

        colLibros().updateOne(
                Filters.eq("isbn", isbn),
                Updates.combine(
                        Updates.inc("copias", -cantidad),
                        Updates.inc("disponibles", -cantidad)
                )
        );

        System.out.println("📕 Se redujeron " + cantidad + " copias del libro " + isbn);
    }

    public static void insertarUsuario(String id, String nombre, String correo,
                                       String contrasena, String rol) {
        colUsuarios().insertOne(
                new Document("id", id)
                        .append("nombre", nombre)
                        .append("correo", correo)
                        .append("contrasena", contrasena)
                        .append("rol", rol)
        );
        System.out.println("👤 Usuario insertado: " + nombre + " (" + rol + ")");
    }

    public static List<Document> obtenerUsuarios() {
        List<Document> out = new ArrayList<>();
        for (Document d : colUsuarios().find()) out.add(d);
        return out;
    }

    public static void eliminarUsuarioPorId(String id) {
        colUsuarios().deleteOne(new Document("id", id));
    }

    public static List<Usuario> obtenerUsuariosComoObjetos() {
        List<Usuario> lista = new ArrayList<>();
        for (Document d : colUsuarios().find()) {
            lista.add(new Usuario(
                    d.getString("id"),
                    d.getString("nombre"),
                    d.getString("correo"),
                    d.getString("contrasena"),
                    d.getString("rol")
            ));
        }
        return lista;
    }

    public static Usuario obtenerUsuarioPorCorreoYClave(String correo, String contrasena) {
        Document d = colUsuarios().find(
                Filters.and(
                        Filters.eq("correo", correo),
                        Filters.eq("contrasena", contrasena)
                )
        ).first();

        if (d == null) return null;

        return new Usuario(
                d.getString("id"),
                d.getString("nombre"),
                d.getString("correo"),
                d.getString("contrasena"),
                d.getString("rol")
        );
    }

    public static void insertarSolicitud(Prestamo p) {
        colPrestamos().insertOne(
                new Document("isbn", p.getIsbn())
                        .append("usuarioId", p.getUsuarioId())
                        .append("estado", p.getEstado())
                        .append("fechaPrestamo", null)
                        .append("fechaLimite", null)
                        .append("fechaDevolucion", null)
        );
        System.out.println("📥 Solicitud guardada en Atlas");
    }

    public static Prestamo obtenerPrestamoActivo(String isbn) {
        Document d = colPrestamos().find(Filters.and(
                Filters.eq("isbn", isbn),
                Filters.eq("estado", "prestado")
        )).first();

        if (d == null) return null;

        return new Prestamo(
                d.getString("isbn"),
                d.getString("usuarioId"),
                "prestado"
        );
    }

    public static void actualizarEstadoPrestamo(Prestamo p) {
        Document query = new Document("isbn", p.getIsbn())
                .append("usuarioId", p.getUsuarioId());

        colPrestamos().updateOne(query,
                Updates.combine(
                        Updates.set("estado", p.getEstado()),
                        Updates.set("fechaPrestamo",
                                p.getFechaPrestamo() != null ? p.getFechaPrestamo().toString() : null),
                        Updates.set("fechaLimite",
                                p.getFechaLimite() != null ? p.getFechaLimite().toString() : null),
                        Updates.set("fechaDevolucion",
                                p.getFechaDevolucion() != null ? p.getFechaDevolucion().toString() : null)
                )
        );
    }

    public static Prestamo obtenerSiguienteEnEspera(String isbn) {
        Document d = colPrestamos().find(Filters.and(
                Filters.eq("isbn", isbn),
                Filters.eq("estado", "en_espera")
        )).sort(new Document("_id", 1)).first();

        if (d == null) return null;

        return new Prestamo(
                d.getString("isbn"),
                d.getString("usuarioId"),
                "en_espera"
        );
    }

    public static List<Prestamo> obtenerPrestamosActivos() {
        List<Prestamo> lista = new ArrayList<>();
        for (Document d : colPrestamos().find(Filters.eq("estado", "prestado"))) {
            Prestamo p = new Prestamo(
                    d.getString("isbn"),
                    d.getString("usuarioId"),
                    "prestado"
            );
            lista.add(p);
        }
        return lista;
    }

    public static List<Prestamo> obtenerSolicitudesDeUsuario(String usuarioId) {
        List<Prestamo> lista = new ArrayList<>();
        for (Document d : colPrestamos().find(Filters.eq("usuarioId", usuarioId))) {
            Prestamo p = new Prestamo(
                    d.getString("isbn"),
                    d.getString("usuarioId"),
                    d.getString("estado")
            );
            lista.add(p);
        }
        return lista;
    }
    // ==========================
//  ¿A QUIÉN ESTÁ PRESTADO?
// ==========================
    public static String obtenerUsuarioQueTienePrestado(String isbn) {
        Document d = colPrestamos().find(
                Filters.and(
                        Filters.eq("isbn", isbn),
                        Filters.eq("estado", "prestado")
                )
        ).first();

        if (d == null) return null;

        String usuarioId = d.getString("usuarioId");

        // Buscar nombre del usuario
        Document u = colUsuarios().find(Filters.eq("id", usuarioId)).first();

        if (u == null) return usuarioId; // por si se elimina un usuario

        return u.getString("nombre") + " (ID: " + usuarioId + ")";
    }

}

