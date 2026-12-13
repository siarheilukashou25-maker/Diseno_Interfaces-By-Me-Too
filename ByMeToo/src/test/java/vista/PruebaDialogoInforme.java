package vista;

import java.awt.EventQueue;
import modelo.Modelo;
import servicio.GestorInformes;
import servicio.ServicioInformes;

/**
 * Prueba manual de {@link DialogoVisorInforme} (tarea 3.2.5).
 * <p>
 * Mientras no exista la plantilla definitiva de Elías se usa la de prueba.
 * En NetBeans: Test Packages → vista → clic derecho → Run File.
 */
public class PruebaDialogoInforme {

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            ServicioInformes servicio = new ServicioInformes(new Modelo(), new GestorInformes(),
                    ServicioInformes.PLANTILLA_PRUEBA);
            DialogoVisorInforme dialogo = new DialogoVisorInforme(null, servicio, "u1", "Siarhei");
            dialogo.setVisible(true);   // modal: espera hasta que se cierre
            System.exit(0);
        });
    }
}
