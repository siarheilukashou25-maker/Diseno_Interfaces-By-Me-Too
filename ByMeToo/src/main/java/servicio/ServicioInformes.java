package servicio;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import modelo.Modelo;
import modelo.dto.GrupoGastoReporteDTO;
import net.sf.jasperreports.engine.JasperPrint;

/**
 * Servicio de informes de la aplicación (tarea 3.2.4).
 * <p>
 * Es el punto de entrada que usan las vistas para pedir un informe. Sabe
 * <i>qué</i> datos lleva cada informe (los pide al {@link Modelo}) y delega
 * en {@link GestorInformes} el <i>cómo</i> (compilar, rellenar, exportar).
 * <p>
 * Parámetros que recibe la plantilla de "Grupos y gastos" (HU-001):
 * <ul>
 *   <li>{@code NOMBRE_USUARIO} ({@code String}): nombre del usuario autenticado.</li>
 *   <li>{@code FECHA_DESDE}, {@code FECHA_HASTA} ({@code java.time.LocalDate}): rango aplicado.</li>
 *   <li>{@code FECHA_GENERACION} ({@code java.time.LocalDateTime}): momento en que se generó.</li>
 *   <li>{@code LOGO} ({@code java.io.InputStream}): logotipo de ByMeToo, o {@code null}
 *       si todavía no existe {@code /reportes/logo.png}.</li>
 * </ul>
 */
public class ServicioInformes {

    /** Plantilla definitiva del informe 1 (la diseña Elías en la tarea 3.2.3). */
    public static final String PLANTILLA_GRUPOS_GASTOS = "/reportes/informe_grupos_gastos.jrxml";

    /** Plantilla de prueba (tarea 2.2), útil mientras no exista la definitiva. */
    public static final String PLANTILLA_PRUEBA = "/reportes/prueba/informe_prueba.jrxml";

    /** Logotipo que se pasa a las plantillas como parámetro {@code LOGO}. */
    public static final String RUTA_LOGO = "/reportes/logo.png";

    public static final String P_NOMBRE_USUARIO = "NOMBRE_USUARIO";
    public static final String P_FECHA_DESDE = "FECHA_DESDE";
    public static final String P_FECHA_HASTA = "FECHA_HASTA";
    public static final String P_FECHA_GENERACION = "FECHA_GENERACION";
    public static final String P_LOGO = "LOGO";

    private final Modelo modelo;
    private final GestorInformes gestor;
    private final String plantillaGruposGastos;

    /**
     * Crea el servicio con la plantilla definitiva.
     *
     * @param modelo modelo de la aplicación, de donde salen los datos
     */
    public ServicioInformes(Modelo modelo) {
        this(modelo, new GestorInformes(), PLANTILLA_GRUPOS_GASTOS);
    }

    /**
     * Crea el servicio indicando qué plantilla usar para el informe 1.
     * Permite probar con {@link #PLANTILLA_PRUEBA}.
     *
     * @param modelo                modelo de la aplicación
     * @param gestor                gestor de JasperReports
     * @param plantillaGruposGastos ruta de la plantilla del informe "Grupos y gastos"
     */
    public ServicioInformes(Modelo modelo, GestorInformes gestor, String plantillaGruposGastos) {
        this.modelo = Objects.requireNonNull(modelo, "modelo");
        this.gestor = Objects.requireNonNull(gestor, "gestor");
        this.plantillaGruposGastos = Objects.requireNonNull(plantillaGruposGastos, "plantillaGruposGastos");
    }

    /**
     * Genera el informe "Grupos y gastos" (HU-001).
     *
     * @param idUsuario     identificador del usuario autenticado
     * @param nombreUsuario nombre que aparece en la cabecera
     * @param desde         inicio del rango (incluido)
     * @param hasta         fin del rango (incluido)
     * @return el documento listo para mostrar en {@code JRViewer} o exportar
     * @throws IllegalArgumentException si el rango no cumple RN-02 / RN-03
     * @throws GestorInformes.InformeException si falla JasperReports
     */
    public JasperPrint generarInformeGruposGastos(String idUsuario, String nombreUsuario,
            LocalDate desde, LocalDate hasta) {
        List<GrupoGastoReporteDTO> filas = modelo.obtenerGruposGastos(idUsuario, desde, hasta);

        Map<String, Object> parametros = new HashMap<>();
        parametros.put(P_NOMBRE_USUARIO, nombreUsuario);
        parametros.put(P_FECHA_DESDE, desde);
        parametros.put(P_FECHA_HASTA, hasta);
        parametros.put(P_FECHA_GENERACION, LocalDateTime.now());
        parametros.put(P_LOGO, abrirLogo());

        return gestor.generar(plantillaGruposGastos, parametros, filas);
    }

    /**
     * Primera fecha que se puede consultar: la fecha de registro del usuario (RN-03).
     *
     * @param idUsuario identificador del usuario
     * @return fecha mínima del selector "Desde"
     */
    public LocalDate fechaMinima(String idUsuario) {
        return modelo.obtenerFechaRegistro(idUsuario);
    }

    /** @return el gestor de JasperReports, por ejemplo para exportar a PDF */
    public GestorInformes getGestor() {
        return gestor;
    }

    private static InputStream abrirLogo() {
        return ServicioInformes.class.getResourceAsStream(RUTA_LOGO);
    }
}
