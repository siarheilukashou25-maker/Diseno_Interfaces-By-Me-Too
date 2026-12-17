package vista;

import java.awt.FlowLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.Callable;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import modelo.dto.CriterioOrdenInforme;
import net.sf.jasperreports.engine.JasperPrint;
import servicio.ServicioInformes;

/**
 * Ventana modal de vista previa del informe "Grupos y gastos" (HU-001, tarea
 * 3.2.5) con selector de orden (HU-002).
 * <p>
 * El visor, la exportación a PDF y la generación en segundo plano están en
 * {@link DialogoInformeBase}. Esta clase solo añade los filtros:
 * <ul>
 * <li>selectores "Desde" y "Hasta";</li>
 * <li>selector "Orden" ({@link CriterioOrdenInforme}).</li>
 * </ul>
 * Reglas aplicadas:
 * <ul>
 * <li><b>RN-02</b>: si "Desde" queda después de "Hasta", se corrige la otra
 * fecha y se avisa en la barra de estado.</li>
 * <li><b>RN-03</b>: los selectores solo permiten fechas entre el registro del
 * usuario y hoy.</li>
 * </ul>
 */
public class DialogoVisorInforme extends DialogoInformeBase {

    private static final long serialVersionUID = 1L;

    private final transient ServicioInformes servicio;
    private final String idUsuario;
    private final String nombreUsuario;
    private final LocalDate fechaMinima;
    private final LocalDate fechaMaxima;

    private final JSpinner selectorDesde;
    private final JSpinner selectorHasta;
    /**
     * Orden de las filas; el primer valor, FECHA_UNION_DESC, es el seleccionado
     * por defecto (HU-002).
     */
    private final JComboBox<CriterioOrdenInforme> selectorOrden
            = new JComboBox<>(CriterioOrdenInforme.values());

    private boolean ajustandoFechas;

    /**
     * Crea la ventana. Por defecto muestra todo el historial del usuario (desde
     * su registro hasta hoy).
     *
     * @param propietario ventana desde la que se abre (puede ser {@code null})
     * @param servicio servicio que genera el informe
     * @param idUsuario identificador del usuario autenticado
     * @param nombreUsuario nombre que se muestra en la cabecera del informe
     */
    public DialogoVisorInforme(Window propietario, ServicioInformes servicio,
            String idUsuario, String nombreUsuario) {
        super(propietario, "Informe de grupos y gastos", servicio.getGestor(),
                "informe_grupos_gastos.pdf");
        this.servicio = servicio;
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.fechaMinima = servicio.fechaMinima(idUsuario);
        this.fechaMaxima = LocalDate.now();

        selectorDesde = crearSelector(fechaMinima);
        selectorHasta = crearSelector(fechaMaxima);

        selectorDesde.addChangeListener(e -> fechaCambiada(true));
        selectorHasta.addChangeListener(e -> fechaCambiada(false));
        // Cambiar el orden regenera al momento, conservando el rango de fechas (HU-002)
        selectorOrden.addActionListener(e -> generar());

        inicializar();
    }

    // ---------------------------------------------------------------------
    // Métodos plantilla
    // ---------------------------------------------------------------------
    @Override
    protected JPanel crearPanelFiltros() {
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.add(new JLabel("Desde:"));
        filtros.add(selectorDesde);
        filtros.add(new JLabel("Hasta:"));
        filtros.add(selectorHasta);
        filtros.add(new JLabel("Orden:"));
        filtros.add(selectorOrden);
        return filtros;
    }

    @Override
    protected Callable<JasperPrint> prepararInforme() {
        // EDT: se leen los filtros aquí, no dentro de la tarea
        LocalDate desde = leer(selectorDesde);
        LocalDate hasta = leer(selectorHasta);
        CriterioOrdenInforme criterio = (CriterioOrdenInforme) selectorOrden.getSelectedItem();
        return () -> servicio.generarInformeGruposGastos(idUsuario, nombreUsuario, desde, hasta, criterio);
    }

    @Override
    protected String mensajeSinDatos() {
        return "No hay datos para el rango seleccionado.";
    }

    // ---------------------------------------------------------------------
    // Fechas
    // ---------------------------------------------------------------------
    /**
     * Selector de fecha limitado al rango permitido (RN-03).
     */
    private JSpinner crearSelector(LocalDate inicial) {
        SpinnerDateModel modeloFechas = new SpinnerDateModel(
                aDate(inicial), aDate(fechaMinima), aDate(fechaMaxima), Calendar.DAY_OF_MONTH);
        JSpinner selector = new JSpinner(modeloFechas);
        selector.setEditor(new JSpinner.DateEditor(selector, "dd/MM/yyyy"));
        return selector;
    }

    /**
     * Se llama cada vez que cambia un selector. Corrige el rango si hace falta
     * (RN-02) y programa la regeneración del informe.
     */
    private void fechaCambiada(boolean cambioDesde) {
        if (ajustandoFechas) {
            return;
        }
        LocalDate desde = leer(selectorDesde);
        LocalDate hasta = leer(selectorHasta);
        if (desde.isAfter(hasta)) {
            ajustandoFechas = true;
            if (cambioDesde) {
                selectorHasta.setValue(aDate(desde));
            } else {
                selectorDesde.setValue(aDate(hasta));
            }
            ajustandoFechas = false;
            mostrarAviso("La fecha \"Desde\" no puede ser posterior a \"Hasta\": se ha ajustado el rango.");
        } else {
            mostrarAviso(null);
        }
        programarGeneracion();
    }

    // ---------------------------------------------------------------------
    // Conversión LocalDate <-> Date (SpinnerDateModel trabaja con java.util.Date)
    // ---------------------------------------------------------------------
    private static Date aDate(LocalDate fecha) {
        return Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDate leer(JSpinner selector) {
        return ((Date) selector.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
