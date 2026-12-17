package vista;

import java.awt.EventQueue;
import modelo.Modelo;
import servicio.ServicioInformes;

/**
 * Prueba manual de {@link DialogoInformePerfil} (HU-003).
 * <p>
 * Argumento opcional: id de usuario (por defecto "u1").
 * En NetBeans: Test Packages → vista → clic derecho → Run File.
 */
public class PruebaDialogoPerfil {

    public static void main(String[] args) {
        String idUsuario = args.length > 0 ? args[0] : "u1";
        EventQueue.invokeLater(() -> {
            ServicioInformes servicio = new ServicioInformes(new Modelo());
            DialogoInformePerfil dialogo = new DialogoInformePerfil(null, servicio, idUsuario,
                    "Siarhei Lukashou", "siarhei", "siarhei@example.com", null);
            dialogo.setVisible(true);   // modal: espera hasta que se cierre
            System.exit(0);
        });
    }
}
