package services;

import model.Prestamo;
import java.util.LinkedList;
import java.util.Queue;

public class ColaMensajes {
    private final Queue<Prestamo> cola = new LinkedList<>();

    public void encolarSolicitudPrestamo(Prestamo p){
        cola.add(p);
        System.out.println("📨 Encolado: " + p);
    }

    public Prestamo procesarSiguientePrestamo(){
        Prestamo p = cola.poll();
        if (p != null) System.out.println("⚙️  Procesado: " + p);
        else System.out.println("⏳ No hay solicitudes en cola");
        return p;
    }

    public void listarSolicitudes(){
        if (cola.isEmpty()) {
            System.out.println("(cola vacía)");
            return;
        }
        cola.forEach(System.out::println);
    }
}
