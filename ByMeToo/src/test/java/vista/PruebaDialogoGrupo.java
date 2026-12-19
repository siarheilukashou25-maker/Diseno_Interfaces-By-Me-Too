package vista;

import java.awt.EventQueue;
import modelo.Modelo;
import servicio.ServicioInformes;

/**
 * Prueba manual de {@link DialogoInformeGrupo} (HU-004).
 * <p>
 * Argumentos opcionales: id de grupo (por defecto "g1") e id de usuario (por
 * defecto "u1"). Con "g3" se ve el caso de grupo sin gastos (RN-05).
 * En NetBeans: Test Packages → vista → clic derecho → Run File.
 */
public class PruebaDialogoGrupo {

    public static void main(String[] args) {
        String idGrupo = args.length > 0 ? args[0] : "g1";
        String idUsuario = args.length > 1 ? args[1] : "u1";
        EventQueue.invokeLater(() -> {
            ServicioInformes servicio = new ServicioInformes(new Modelo());
            DialogoInformeGrupo dialogo = new DialogoInformeGrupo(null, servicio, idGrupo, idUsuario);
            dialogo.setVisible(true);   // modal: espera hasta que se cierre
            System.exit(0);
        });
    }
}
