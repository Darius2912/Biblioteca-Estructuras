package persistence;

import com.mongodb.client.*;
import model.Libro;
import model.Usuario;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class MongoAPI {

    private static MongoClient client;
    private static MongoDatabase db;

    public static void conectar() {
        try {
            client = MongoClients.create("mongodb://localhost:27017");
            db = client.getDatabase("biblioteca");
            System.out.println("✅ Conectado a MongoDB ");
        } catch (Exception e) {
            System.out.println("❌ Error al conectar a MongoDB");
            e.printStackTrace();
        }
    }

    public static void cerrar() {
        if (client != null) {
            client.close();
            System.out.println("🔒 Conexión cerrada");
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

    public static void insertarLibro(String isbn, String titulo, String autor, String categoria) {
        colLibros().insertOne(
                new Document("isbn", isbn)
                        .append("titulo", titulo)
                        .append("autor", autor)
                        .append("categoria", categoria)
        );
        System.out.println(" " + titulo);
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
            String categoria = d.getString("categoria");

            lista.add(new Libro(isbn, titulo, autor, categoria));
        }

        return lista;
    }

    public static void insertarUsuario(String id, String nombre) {
        colUsuarios().insertOne(
                new Document("id", id)
                        .append("nombre", nombre)
        );
        System.out.println("✅  Usuario insertado: " + nombre);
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
            String id = d.getString("id");
            String nombre = d.getString("nombre");

            lista.add(new Usuario(id, nombre));
        }

        return lista;
    }
}
