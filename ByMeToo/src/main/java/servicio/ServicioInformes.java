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
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import modelo.dto.CriterioOrdenInforme;

/**
 * Servicio de informes de la aplicación (tarea 3.2.4).
 * <p>
 * Es el punto de entrada que usan las vistas para pedir un informe. Sabe
 * <i>qué</i> datos lleva cada informe (los pide al {@link Modelo}) y delega en
 * {@link GestorInformes} el <i>cómo</i> (compilar, rellenar, exportar).
 * <p>
 * Parámetros que recibe la plantilla de "Grupos y gastos" (HU-001):
 * <ul>
 * <li>{@code NOMBRE_USUARIO} ({@code String}): nombre del usuario
 * autenticado.</li>
 * <li>{@code FECHA_DESDE}, {@code FECHA_HASTA} ({@code java.time.LocalDate}):
 * rango aplicado.</li>
 * <li>{@code FECHA_GENERACION} ({@code java.time.LocalDateTime}): momento en
 * que se generó.</li>
 * <li>{@code LOGO} ({@code java.io.InputStream}): logotipo de ByMeToo, o
 * {@code null} si todavía no existe {@code /reportes/logo.png}.</li>
 * </ul>
 */
public class ServicioInformes {

    /**
     * Plantilla definitiva del informe 1 (la diseña Elías en la tarea 3.2.3).
     */
    public static final String PLANTILLA_GRUPOS_GASTOS = "/reportes/informe_grupos_gastos.jrxml";

    /**
     * Plantilla de prueba (tarea 2.2), útil mientras no exista la definitiva.
     */
    public static final String PLANTILLA_PRUEBA = "/reportes/InformeGrupoGastos.jrxml";

    /**
     * Logotipo que se pasa a las plantillas como parámetro {@code LOGO}.
     */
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
     * Crea el servicio indicando qué plantilla usar para el informe 1. Permite
     * probar con {@link #PLANTILLA_PRUEBA}.
     *
     * @param modelo modelo de la aplicación
     * @param gestor gestor de JasperReports
     * @param plantillaGruposGastos ruta de la plantilla del informe "Grupos y
     * gastos"
     */
    public ServicioInformes(Modelo modelo, GestorInformes gestor, String plantillaGruposGastos) {
        this.modelo = Objects.requireNonNull(modelo, "modelo");
        this.gestor = Objects.requireNonNull(gestor, "gestor");
        this.plantillaGruposGastos = Objects.requireNonNull(plantillaGruposGastos, "plantillaGruposGastos");
    }

    /**
     * Genera el informe "Grupos y gastos" con el orden por defecto,
     * {@link CriterioOrdenInforme#FECHA_UNION_DESC} (HU-002).
     *
     * @see #generarInformeGruposGastos(String, String, LocalDate, LocalDate,
     * CriterioOrdenInforme)
     */
    public JasperPrint generarInformeGruposGastos(String idUsuario, String nombreUsuario,
            LocalDate desde, LocalDate hasta) {
        return generarInformeGruposGastos(idUsuario, nombreUsuario, desde, hasta,
                CriterioOrdenInforme.FECHA_UNION_DESC);
    }

    /**
     * Genera el informe "Grupos y gastos" (HU-001) con las filas ordenadas
     * (HU-002).
     *
     * @param idUsuario identificador del usuario autenticado
     * @param nombreUsuario nombre que aparece en la cabecera
     * @param desde inicio del rango (incluido)
     * @param hasta fin del rango (incluido)
     * @param criterio orden de las filas
     * @return el documento listo para mostrar en {@code JRViewer} o exportar
     * @throws IllegalArgumentException si el rango no cumple RN-02 / RN-03
     * @throws GestorInformes.InformeException si falla JasperReports
     */
    public JasperPrint generarInformeGruposGastos(String idUsuario, String nombreUsuario,
            LocalDate desde, LocalDate hasta, CriterioOrdenInforme criterio) {
        List<GrupoGastoReporteDTO> filas = ordenar(
                modelo.obtenerGruposGastos(idUsuario, desde, hasta), criterio);

        Map<String, Object> parametros = new HashMap<>();
        parametros.put(P_NOMBRE_USUARIO, nombreUsuario);
        parametros.put(P_FECHA_DESDE, desde);
        parametros.put(P_FECHA_HASTA, hasta);
        parametros.put(P_FECHA_GENERACION, LocalDateTime.now());
        parametros.put(P_LOGO, abrirLogo());

        return gestor.generar(plantillaGruposGastos, parametros, filas);
    }

    /**
     * Primera fecha que se puede consultar: la fecha de registro del usuario
     * (RN-03).
     *
     * @param idUsuario identificador del usuario
     * @return fecha mínima del selector "Desde"
     */
    public LocalDate fechaMinima(String idUsuario) {
        return modelo.obtenerFechaRegistro(idUsuario);
    }

    /**
     * @return el gestor de JasperReports, por ejemplo para exportar a PDF
     */
    public GestorInformes getGestor() {
        return gestor;
    }

    /**
     * Devuelve una copia de las filas ordenada según el criterio (HU-002). Solo
     * cambia el orden, no los importes (RN-05).
     */
    static List<GrupoGastoReporteDTO> ordenar(List<GrupoGastoReporteDTO> filas,
            CriterioOrdenInforme criterio) {
        Objects.requireNonNull(criterio, "criterio");

        // RN-02: reglas del español (tildes y ñ) sin distinguir mayúsculas
        Collator espanol = Collator.getInstance(Locale.of("es", "ES"));
        espanol.setStrength(Collator.SECONDARY);

        Comparator<GrupoGastoReporteDTO> porNombre
                = Comparator.comparing(GrupoGastoReporteDTO::getNombreGrupo, espanol);
        // RN-03: solo cuenta el gasto personal, no el total del grupo
        Comparator<GrupoGastoReporteDTO> porGasto
                = Comparator.comparing(GrupoGastoReporteDTO::getGastoPersonal);

        Comparator<GrupoGastoReporteDTO> porFechaUnion
                = Comparator.comparing(GrupoGastoReporteDTO::getFechaUnion);

        // RN-04: a igual gasto, orden alfabético ascendente
        Comparator<GrupoGastoReporteDTO> comparador = switch (criterio) {
            case FECHA_UNION_DESC ->
                porFechaUnion.reversed().thenComparing(porNombre);
            case FECHA_UNION_ASC ->
                porFechaUnion.thenComparing(porNombre);
            case ALFABETICO ->
                porNombre;
            case GASTO_PERSONAL_DESC ->
                porGasto.reversed().thenComparing(porNombre);
            case GASTO_PERSONAL_ASC ->
                porGasto.thenComparing(porNombre);
        };

        List<GrupoGastoReporteDTO> ordenadas = new ArrayList<>(filas);
        ordenadas.sort(comparador);
        return ordenadas;
    }

    private static InputStream abrirLogo() {
        return ServicioInformes.class.getResourceAsStream(RUTA_LOGO);
    }
}
