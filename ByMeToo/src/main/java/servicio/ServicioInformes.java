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
import modelo.dto.DatoGraficaDTO;
import modelo.dto.ResumenPerfilReporteDTO;
import modelo.dto.InformeGrupoReporteDTO;
import modelo.dto.MiembroGrupoReporteDTO;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.util.Date;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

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
    public static final String PLANTILLA_GRUPOS_GASTOS = "/reportes/InformeGrupoGastos.jrxml";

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

    // ---------------------------------------------------------------------
    // Informe 3: resumen del perfil (HU-003)
    // ---------------------------------------------------------------------

    /**
     * Plantilla del resumen de perfil (la diseña Elías en la tarea 3.3.3).
     */
    public static final String PLANTILLA_RESUMEN_PERFIL = "/reportes/ReporteUsuario.jrxml";

    /**
     * Avatar genérico que se usa si el usuario no tiene foto o no se encuentra
     * (RN-02 de HU-003).
     */
    public static final String RUTA_AVATAR_POR_DEFECTO = "/vista/icons/user.png";

    public static final String P_FOTO_USUARIO = "FOTO_USUARIO";
    public static final String P_NOMBRE_COMPLETO = "NOMBRE_COMPLETO";
    public static final String P_EMAIL_USUARIO = "EMAIL_USUARIO";
    public static final String P_FECHA_REGISTRO = "FECHA_REGISTRO";
    public static final String P_TOTAL_GRUPOS = "TOTAL_GRUPOS";
    public static final String P_GASTO_TOTAL = "GASTO_TOTAL";
    public static final String P_GRUPO_MAYOR_GASTO = "GRUPO_MAYOR_GASTO";
    public static final String P_GASTO_MAYOR = "GASTO_MAYOR";
    public static final String P_CATEGORIA_PRINCIPAL = "CATEGORIA_PRINCIPAL";
    public static final String P_GASTO_CATEGORIA_PRINCIPAL = "GASTO_CATEGORIA_PRINCIPAL";
    public static final String P_NOMBRE_GASTO_MAYOR_INDIVIDUAL = "NOMBRE_GASTO_MAYOR_INDIVIDUAL";
    public static final String P_GASTO_MAYOR_INDIVIDUAL = "GASTO_MAYOR_INDIVIDUAL";
    public static final String P_DATOS_GRAFICO = "DATOS_GRAFICO";

    // ---------------------------------------------------------------------
    // Informe 4: actividad y gastos de un grupo (HU-004)
    // ---------------------------------------------------------------------

    /**
     * Plantilla del informe de grupo (la diseña Elías en la tarea 3.4.3).
     */
    public static final String PLANTILLA_GRUPO = "/reportes/InformeActividadYGastosGrupo.jrxml";

    public static final String P_NOMBRE_GRUPO = "NOMBRE_GRUPO";
    public static final String P_USUARIO_SOLICITANTE = "USUARIO_SOLICITANTE";
    public static final String P_GASTO_TOTAL_GRUPO = "GASTO_TOTAL_GRUPO";
    public static final String P_GASTO_PERSONAL_GRUPO = "GASTO_PERSONAL_GRUPO";
    public static final String P_TOP_SUPERMERCADO = "TOP_SUPERMERCADO";
    public static final String P_IMPORTE_TOP_SUPERMERCADO = "IMPORTE_TOP_SUPERMERCADO";
    public static final String P_TOP_CATEGORIA = "TOP_CATEGORIA";
    public static final String P_IMPORTE_TOP_CATEGORIA = "IMPORTE_TOP_CATEGORIA";
    public static final String P_TOP_MIEMBRO = "TOP_MIEMBRO";
    public static final String P_IMPORTE_TOP_MIEMBRO = "IMPORTE_TOP_MIEMBRO";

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
     * Genera el informe "Resumen del perfil" (HU-003) con la plantilla
     * {@link #PLANTILLA_RESUMEN_PERFIL}.
     * <p>
     * Pasos:
     * <ol>
     * <li>Pide al {@link Modelo} las métricas ({@code obtenerResumenPerfil}) y
     * los 2 sectores del gráfico ({@code obtenerDatosGraficaPerfil}, RN-04).</li>
     * <li>Carga la foto de perfil; si no hay, el avatar por defecto
     * (RN-02).</li>
     * <li>Convierte los datos a los tipos que espera la plantilla y rellena el
     * informe.</li>
     * </ol>
     * Nunca se pide ni se pasa la contraseña (RN-01).
     *
     * @param idUsuario identificador del usuario autenticado
     * @param nombreCompleto nombre y apellidos que aparecen en la cabecera
     * @param nombreUsuario alias (se muestra como {@code @alias})
     * @param email correo del usuario, o {@code null} (se muestra "-")
     * @param rutaFotoPerfil recurso del classpath con la foto, o {@code null}
     * @return el documento listo para mostrar en {@code JRViewer} o exportar
     * @throws IllegalArgumentException si el usuario no existe
     * @throws GestorInformes.InformeException si falla JasperReports
     */
    public JasperPrint generarInformeResumenPerfil(String idUsuario, String nombreCompleto,
            String nombreUsuario, String email, String rutaFotoPerfil) {
        ResumenPerfilReporteDTO resumen = modelo.obtenerResumenPerfil(idUsuario);
        List<DatoGraficaDTO> sectores = modelo.obtenerDatosGraficaPerfil(idUsuario);

        Map<String, Object> parametros = new HashMap<>();
        parametros.put(P_LOGO, abrirLogo());
        parametros.put(P_FOTO_USUARIO, abrirFotoPerfil(rutaFotoPerfil));
        parametros.put(P_NOMBRE_COMPLETO, nombreCompleto);
        parametros.put(P_NOMBRE_USUARIO, nombreUsuario);
        parametros.put(P_EMAIL_USUARIO, email);
        parametros.put(P_FECHA_REGISTRO, aDate(modelo.obtenerFechaRegistro(idUsuario)));

        // Tipos exactos de los parámetros de ReporteUsuario.jrxml
        parametros.put(P_TOTAL_GRUPOS, resumen.getNumeroTotalGrupos().shortValue());
        parametros.put(P_GASTO_TOTAL, aFloat(resumen.getGastoTotalAcumulado()));
        parametros.put(P_GRUPO_MAYOR_GASTO, resumen.getNombreGrupoMayorGasto());
        parametros.put(P_GASTO_MAYOR, aFloat(resumen.getImporteGrupoMayorGasto()));
        parametros.put(P_CATEGORIA_PRINCIPAL, resumen.getCategoriaMayorGasto());
        parametros.put(P_GASTO_CATEGORIA_PRINCIPAL, aFloat(resumen.getImporteCategoriaMayorGasto()));
        parametros.put(P_NOMBRE_GASTO_MAYOR_INDIVIDUAL, resumen.getConceptoGastoMayor());
        parametros.put(P_GASTO_MAYOR_INDIVIDUAL, aFloat(resumen.getImporteGastoMayor()));
        parametros.put(P_DATOS_GRAFICO, datosGrafico(sectores));

        // Todo el informe está en la banda de detalle y se alimenta de
        // parámetros: basta con una única fila vacía.
        return gestor.generar(PLANTILLA_RESUMEN_PERFIL, parametros, new JREmptyDataSource(1));
    }

    /**
     * Genera el informe "Actividad y gastos del grupo" (HU-004) con la
     * plantilla {@link #PLANTILLA_GRUPO}.
     * <p>
     * Pasos:
     * <ol>
     * <li>Pide al {@link Modelo} los datos del grupo
     * ({@code obtenerInformeGrupo}): indicadores, miembros y los 2 sectores del
     * gráfico (RN-04: mi gasto / resto del grupo).</li>
     * <li>Pasa los indicadores como parámetros de la cabecera y del
     * resumen.</li>
     * <li>Usa la lista de miembros como datos de la banda de detalle (una fila
     * por miembro) y los sectores como datos del gráfico.</li>
     * </ol>
     * No se pasa ninguna contraseña (RN-01). Si el grupo no tiene gastos, la
     * plantilla muestra "Sin datos" y el aviso en lugar del gráfico (RN-05).
     *
     * @param idGrupo grupo desde el que se genera el informe
     * @param idUsuario usuario autenticado (para el gasto personal)
     * @return el documento listo para mostrar en {@code JRViewer} o exportar
     * @throws IllegalArgumentException si el grupo no existe, no está activo o
     * el usuario no es miembro
     * @throws GestorInformes.InformeException si falla JasperReports
     */
    public JasperPrint generarInformeGrupo(String idGrupo, String idUsuario) {
        InformeGrupoReporteDTO informe = modelo.obtenerInformeGrupo(idGrupo, idUsuario);

        Map<String, Object> parametros = new HashMap<>();
        parametros.put(P_LOGO, abrirLogo());
        parametros.put(P_NOMBRE_GRUPO, informe.getNombreGrupo());
        parametros.put(P_USUARIO_SOLICITANTE, informe.getNombreUsuario());
        parametros.put(P_GASTO_TOTAL_GRUPO, informe.getGastoTotalGrupo());
        parametros.put(P_GASTO_PERSONAL_GRUPO, informe.getGastoPersonalGrupo());
        parametros.put(P_TOP_SUPERMERCADO, informe.getSupermercadoMayorGasto());
        parametros.put(P_IMPORTE_TOP_SUPERMERCADO, informe.getImporteSupermercadoMayorGasto());
        parametros.put(P_TOP_CATEGORIA, informe.getCategoriaMayorGasto());
        parametros.put(P_IMPORTE_TOP_CATEGORIA, informe.getImporteCategoriaMayorGasto());
        parametros.put(P_TOP_MIEMBRO, informe.getMiembroMayorGasto());
        parametros.put(P_IMPORTE_TOP_MIEMBRO, informe.getImporteMiembroMayorGasto());
        parametros.put(P_DATOS_GRAFICO, datosGraficoGrupo(informe.getDatosGrafica()));

        return gestor.generar(PLANTILLA_GRUPO, parametros, filasMiembros(informe.getMiembros()));
    }

    /**
     * Filas de la tabla de miembros con los nombres de campo de la plantilla
     * ({@code nombreAlias}, {@code fechaIncorporacion}, {@code gastoAcumulado}).
     * <p>
     * Ordenadas por fecha de incorporación y, a igual fecha, por nombre, para
     * que la tabla salga siempre igual (el Modelo no garantiza el orden).
     */
    static List<Map<String, Object>> filasMiembros(List<MiembroGrupoReporteDTO> miembros) {
        Collator espanol = Collator.getInstance(Locale.of("es", "ES"));
        espanol.setStrength(Collator.SECONDARY);

        List<MiembroGrupoReporteDTO> ordenados = new ArrayList<>(miembros);
        ordenados.sort(Comparator
                .comparing(MiembroGrupoReporteDTO::getFechaIncorporacion,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(MiembroGrupoReporteDTO::getNombreUsuario, espanol));

        List<Map<String, Object>> filas = new ArrayList<>();
        for (MiembroGrupoReporteDTO miembro : ordenados) {
            Map<String, Object> fila = new HashMap<>();
            fila.put("nombreAlias", miembro.getNombreUsuario());
            fila.put("fechaIncorporacion", miembro.getFechaIncorporacion());
            fila.put("gastoAcumulado", miembro.getGastoAcumulado());
            filas.add(fila);
        }
        return filas;
    }

    /**
     * Adapta los sectores del gráfico de grupo a los campos del subdataset
     * ({@code concepto}: String, {@code importe}: BigDecimal con 2 decimales,
     * RN-06).
     */
    static JRBeanCollectionDataSource datosGraficoGrupo(List<DatoGraficaDTO> sectores) {
        List<Map<String, Object>> filas = new ArrayList<>();
        if (sectores != null) {
            for (DatoGraficaDTO sector : sectores) {
                Map<String, Object> fila = new HashMap<>();
                fila.put("concepto", sector.getEtiqueta());
                fila.put("importe", BigDecimal.valueOf(sector.getValor())
                        .setScale(2, java.math.RoundingMode.HALF_UP));
                filas.add(fila);
            }
        }
        return new JRBeanCollectionDataSource(filas);
    }

    /**
     * Adapta los sectores del gráfico a los campos del subdataset de la
     * plantilla ({@code categoria}: String, {@code importe}: Float).
     * <p>
     * {@code JRBeanCollectionDataSource} también lee mapas: cada clave del mapa
     * actúa como un campo. Si la plantilla pasa a usar {@code etiqueta} y
     * {@code valor}, se podrá pasar directamente la lista de
     * {@link DatoGraficaDTO}.
     */
    static JRBeanCollectionDataSource datosGrafico(List<DatoGraficaDTO> sectores) {
        List<Map<String, Object>> filas = new ArrayList<>();
        for (DatoGraficaDTO sector : sectores) {
            Map<String, Object> fila = new HashMap<>();
            fila.put("categoria", sector.getEtiqueta());
            fila.put("importe", (float) sector.getValor());
            filas.add(fila);
        }
        return new JRBeanCollectionDataSource(filas);
    }

    /**
     * Abre la foto de perfil o, si no hay o no se encuentra, el avatar por
     * defecto (RN-02 de HU-003).
     *
     * @param rutaFotoPerfil recurso del classpath, o {@code null}
     * @return flujo de la imagen; nunca {@code null} si existe el avatar
     */
    static InputStream abrirFotoPerfil(String rutaFotoPerfil) {
        if (rutaFotoPerfil != null && !rutaFotoPerfil.isBlank()) {
            InputStream foto = ServicioInformes.class.getResourceAsStream(rutaFotoPerfil);
            if (foto != null) {
                return foto;
            }
        }
        return ServicioInformes.class.getResourceAsStream(RUTA_AVATAR_POR_DEFECTO);
    }

    private static Float aFloat(BigDecimal importe) {
        return importe == null ? 0f : importe.floatValue();
    }

    private static Date aDate(LocalDate fecha) {
        return fecha == null ? null
                : Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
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
