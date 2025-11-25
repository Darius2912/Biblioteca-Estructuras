package controller;

import model.Usuario;
import persistence.MongoAPI;
import utils.InputHelper;

public class LoginController {

    public Usuario iniciarSesion() {
        while (true) {
            System.out.println("""
                    
                    === 🔐 INICIO DE SESIÓN ===
                    """);

            String correo = InputHelper.texto("Correo");
            String contrasena = InputHelper.texto("Contraseña");

            Usuario u = MongoAPI.obtenerUsuarioPorCorreoYClave(correo, contrasena);

            if (u != null) {
                System.out.println("✅ Bienvenido, " + u.getNombre() + " (" + u.getRol() + ")");
                return u;
            } else {
                System.out.println("❌ Correo o contraseña incorrectos.");
                String otra = InputHelper.texto("¿Intentar de nuevo? (s/n)");
                if (!otra.equalsIgnoreCase("s")) {
                    return null;
                }
            }
        }
    }
}

