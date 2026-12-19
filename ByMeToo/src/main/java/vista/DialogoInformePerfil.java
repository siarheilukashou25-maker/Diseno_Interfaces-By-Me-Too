package vista;

import java.awt.Window;
import java.util.concurrent.Callable;
import net.sf.jasperreports.engine.JasperPrint;
import servicio.ServicioInformes;

/**
 * Ventana modal de vista previa del informe "Resumen del perfil" (HU-003).
 * <p>
 * Este informe no tiene filtros: muestra siempre el resumen completo del
 * usuario. Todo el comportamiento (visor, exportación a PDF, generación en
 * segundo plano) viene de {@link DialogoInformeBase}.
 * <p>
 * Nunca se pide ni se pasa la contraseña (RN-01). Si no hay foto de perfil, el
 * servicio usa el avatar por defecto (RN-02).
 */
public class DialogoInformePerfil extends DialogoInformeBase {

    private static final long serialVersionUID = 1L;

    private final transient ServicioInformes servicio;
    private final String idUsuario;
    private final String nombreCompleto;
    private final String nombreUsuario;
    private final String email;
    private final String rutaFotoPerfil;

    /**
     * Crea la ventana y empieza a generar el informe.
     *
     * @param propietario ventana desde la que se abre (puede ser {@code null})
     * @param servicio servicio que genera el informe
     * @param idUsuario identificador del usuario autenticado
     * @param nombreCompleto nombre y apellidos de la cabecera
     * @param nombreUsuario alias (se muestra como {@code @alias})
     * @param email correo del usuario, o {@code null}
     * @param rutaFotoPerfil recurso del classpath con la foto, o {@code null}
     * para el avatar por defecto
     */
    public DialogoInformePerfil(Window propietario, ServicioInformes servicio, String idUsuario,
            String nombreCompleto, String nombreUsuario, String email, String rutaFotoPerfil) {
        super(propietario, "Resumen del perfil", servicio.getGestor(),
                "informe_resumen_perfil.pdf");
        this.servicio = servicio;
        this.idUsuario = idUsuario;
        this.nombreCompleto = nombreCompleto;
        this.nombreUsuario = nombreUsuario;
        this.email = email;
        this.rutaFotoPerfil = rutaFotoPerfil;

        inicializar();
    }

    @Override
    protected Callable<JasperPrint> prepararInforme() {
        return () -> servicio.generarInformeResumenPerfil(
                idUsuario, nombreCompleto, nombreUsuario, email, rutaFotoPerfil);
    }
}
