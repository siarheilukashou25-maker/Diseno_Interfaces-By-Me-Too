package vista;

import java.awt.Window;
import java.util.concurrent.Callable;
import net.sf.jasperreports.engine.JasperPrint;
import servicio.ServicioInformes;

/**
 * Ventana modal de vista previa del informe "Actividad y gastos del grupo"
 * (HU-004). Se abre desde la vista del grupo.
 * <p>
 * Este informe no tiene filtros: el grupo es el de la vista desde la que se
 * abre. Todo el comportamiento (visor, exportación a PDF, generación en
 * segundo plano) viene de {@link DialogoInformeBase}.
 * <p>
 * Si el grupo no existe o el usuario no es miembro, el servicio lanza una
 * excepción y la ventana muestra el error en la barra de estado.
 */
public class DialogoInformeGrupo extends DialogoInformeBase {

    private static final long serialVersionUID = 1L;

    private final transient ServicioInformes servicio;
    private final String idGrupo;
    private final String idUsuario;

    /**
     * Crea la ventana y empieza a generar el informe.
     *
     * @param propietario ventana desde la que se abre (puede ser {@code null})
     * @param servicio servicio que genera el informe
     * @param idGrupo grupo desde el que se genera el informe
     * @param idUsuario usuario autenticado (para su gasto personal)
     */
    public DialogoInformeGrupo(Window propietario, ServicioInformes servicio,
            String idGrupo, String idUsuario) {
        super(propietario, "Informe de actividad y gastos del grupo", servicio.getGestor(),
                "informe_grupo_" + idGrupo + ".pdf");
        this.servicio = servicio;
        this.idGrupo = idGrupo;
        this.idUsuario = idUsuario;

        inicializar();
    }

    @Override
    protected Callable<JasperPrint> prepararInforme() {
        return () -> servicio.generarInformeGrupo(idGrupo, idUsuario);
    }
}
