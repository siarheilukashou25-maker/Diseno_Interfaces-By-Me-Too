package servicio;

import java.io.File;
import java.io.InputStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Clase gestora de JasperReports: compila las plantillas, las conecta con
 * los datos y genera el documento final (tarea 2.2).
 * <p>
 * Ciclo de vida de un informe en JasperReports:
 * <ol>
 *   <li><b>Compilar</b>: la plantilla {@code .jrxml} (XML) se convierte en un
 *       {@link JasperReport}. Es la operación más lenta, por eso el resultado
 *       se guarda en caché.</li>
 *   <li><b>Rellenar</b>: se combina el {@link JasperReport} con los
 *       parámetros ({@code $P{...}}) y la fuente de datos ({@code $F{...}}).
 *       El resultado es un {@link JasperPrint}, el documento ya listo.</li>
 *   <li><b>Mostrar o exportar</b>: el {@link JasperPrint} se ve en pantalla o
 *       se guarda como PDF.</li>
 * </ol>
 * La aplicación no usa base de datos SQL, así que la "conexión" con los datos
 * se hace con listas de objetos Java (DTO) a través de
 * {@link JRBeanCollectionDataSource}.
 */
public class GestorInformes {

    /** Idioma por defecto de los informes: formato español (0,00 €; dd/MM/yyyy). */
    public static final Locale LOCALE_ES = Locale.of("es", "ES");

    /** Plantillas ya compiladas, por ruta de recurso. */
    private final Map<String, JasperReport> cache = new ConcurrentHashMap<>();

    /**
     * Compila una plantilla {@code .jrxml} que está dentro de
     * {@code src/main/resources}. Si ya se compiló antes, la devuelve de la caché.
     *
     * @param rutaRecurso ruta dentro del classpath, por ejemplo
     *                    {@code "/reportes/prueba/informe_prueba.jrxml"}
     * @return la plantilla compilada
     * @throws InformeException si la plantilla no existe o tiene errores
     */
    public JasperReport compilar(String rutaRecurso) {
        Objects.requireNonNull(rutaRecurso, "rutaRecurso");
        JasperReport compilado = cache.get(rutaRecurso);
        if (compilado != null) {
            return compilado;
        }
        try (InputStream plantilla = GestorInformes.class.getResourceAsStream(rutaRecurso)) {
            if (plantilla == null) {
                throw new InformeException("No se encuentra la plantilla: " + rutaRecurso);
            }
            compilado = JasperCompileManager.compileReport(plantilla);
            cache.put(rutaRecurso, compilado);
            return compilado;
        } catch (JRException | java.io.IOException e) {
            throw new InformeException("Error al compilar " + rutaRecurso + ": " + e.getMessage(), e);
        }
    }

    /**
     * Rellena una plantilla con parámetros y una lista de objetos (DTO).
     * Cada objeto de la lista es una fila de la banda <i>Detail</i>; sus
     * getters dan valor a los campos {@code $F{...}} con el mismo nombre.
     *
     * @param rutaRecurso ruta de la plantilla {@code .jrxml}
     * @param parametros  valores de los {@code $P{...}}; puede ser {@code null}
     * @param filas       objetos con los datos; una lista vacía genera el informe sin filas
     * @return el documento listo para mostrar o exportar
     * @throws InformeException si falla la compilación o el relleno
     */
    public JasperPrint generar(String rutaRecurso, Map<String, Object> parametros, Collection<?> filas) {
        Objects.requireNonNull(filas, "filas");
        return generar(rutaRecurso, parametros, new JRBeanCollectionDataSource(filas));
    }

    /**
     * Rellena una plantilla con parámetros y cualquier fuente de datos de
     * JasperReports. Sirve si en el futuro los datos llegan de otra forma
     * (por ejemplo, JSON).
     *
     * @param rutaRecurso ruta de la plantilla {@code .jrxml}
     * @param parametros  valores de los {@code $P{...}}; puede ser {@code null}
     * @param datos       fuente de datos de las filas
     * @return el documento listo para mostrar o exportar
     * @throws InformeException si falla la compilación o el relleno
     */
    public JasperPrint generar(String rutaRecurso, Map<String, Object> parametros, JRDataSource datos) {
        JasperReport plantilla = compilar(rutaRecurso);
        // JasperReports modifica el mapa (añade parámetros internos): se pasa una copia.
        Map<String, Object> copia = parametros == null ? new HashMap<>() : new HashMap<>(parametros);
        // Formato español aunque el sistema esté en otro idioma (RN-06: 0,00 €).
        copia.putIfAbsent(JRParameter.REPORT_LOCALE, LOCALE_ES);
        try {
            return JasperFillManager.fillReport(plantilla, copia, datos);
        } catch (JRException e) {
            throw new InformeException("Error al rellenar " + rutaRecurso + ": " + e.getMessage(), e);
        }
    }

    /**
     * Guarda el documento como PDF.
     *
     * @param documento informe generado
     * @param destino   archivo {@code .pdf} de salida
     * @throws InformeException si no se puede escribir el archivo
     */
    public void exportarPdf(JasperPrint documento, File destino) {
        try {
            JasperExportManager.exportReportToPdfFile(documento, destino.getAbsolutePath());
        } catch (JRException e) {
            throw new InformeException("Error al exportar a PDF: " + e.getMessage(), e);
        }
    }

    /**
     * Abre el documento en la ventana de vista previa de JasperReports.
     * Al cerrarla no se cierra la aplicación. Es solo para pruebas: en la
     * aplicación se usará un {@code JDialog} con {@code JRViewer} (tarea 3.2.5).
     *
     * @param documento informe generado
     */
    public void mostrar(JasperPrint documento) {
        JasperViewer.viewReport(documento, false);
    }

    /** Vacía la caché, por ejemplo después de cambiar una plantilla. */
    public void limpiarCache() {
        cache.clear();
    }

    /** Error al compilar, rellenar o exportar un informe. */
    public static class InformeException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public InformeException(String mensaje) {
            super(mensaje);
        }

        public InformeException(String mensaje, Throwable causa) {
            super(mensaje, causa);
        }
    }
}
