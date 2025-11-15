package services;

import model.Libro;
import model.Usuario;
import org.bson.Document;
import persistence.MongoAPI;

import java.util.ArrayList;
import java.util.List;

public class IntegracionNube {
    public void conectarNube(){ MongoAPI.conectar(); }
    public void cerrarNube(){ MongoAPI.cerrar(); }

    public void guardarLibroEnNube(Libro l){
        MongoAPI.insertarLibro(l.getIsbn(), l.getTitulo(), l.getAutor(), l.getCategoria());
    }
    public void eliminarLibroEnNube(String isbn){ MongoAPI.eliminarLibroPorIsbn(isbn); }

    public List<Libro> obtenerLibrosDesdeNube(){
        List<Document> docs = MongoAPI.obtenerLibros();
        List<Libro> lista = new ArrayList<>();
        for (Document d: docs){
            lista.add(new Libro(
                    d.getString("isbn"),
                    d.getString("titulo"),
                    d.getString("autor"),
                    d.getString("categoria")
            ));
        }
        return lista;
    }

    public void guardarUsuarioEnNube(Usuario u){ MongoAPI.insertarUsuario(u.getId(), u.getNombre()); }
    public void eliminarUsuarioEnNube(String id){ MongoAPI.eliminarUsuarioPorId(id); }

    public List<Usuario> obtenerUsuariosDesdeNube(){
        List<Document> docs = MongoAPI.obtenerUsuarios();
        List<Usuario> lista = new ArrayList<>();
        for (Document d: docs){
            lista.add(new Usuario(d.getString("id"), d.getString("nombre")));
        }
        return lista;
    }
}
