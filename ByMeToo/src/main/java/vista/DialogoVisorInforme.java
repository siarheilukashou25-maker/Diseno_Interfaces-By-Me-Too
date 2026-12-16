package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.File;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.swing.JRViewer;
import servicio.ServicioInformes;
import javax.swing.JComboBox;
import modelo.dto.CriterioOrdenInforme;

/**
 * Ventana modal de vista previa del informe "Grupos y gastos" (tarea 3.2.5,
 * HU-001).
 * <p>
 * Partes de la ventana:
 * <ul>
 * <li><b>Norte</b>: selectores "Desde" y "Hasta", botón "Exportar PDF" e
 * indicador de carga.</li>
 * <li><b>Centro</b>: el visor {@link JRViewer} con el informe.</li>
 * </ul>
 * Reglas aplicadas:
 * <ul>
 * <li><b>RN-02</b>: si "Desde" queda después de "Hasta", se corrige la otra
 * fecha y se avisa en la barra de estado.</li>
 * <li><b>RN-03</b>: los selectores solo permiten fechas entre el registro del
 * usuario y hoy.</li>
 * </ul>
 * El informe se genera con {@link SwingWorker} para no bloquear la interfaz.
 */
public class DialogoVisorInforme extends JDialog {

    private static final long serialVersionUID = 1L;

    /**
     * Espera tras el último cambio de fecha antes de regenerar (evita generar
     * en cada clic).
     */
    private static final int ESPERA_MS = 400;

    private final transient ServicioInformes servicio;
    private final String idUsuario;
    private final String nombreUsuario;
    private final LocalDate fechaMinima;
    private final LocalDate fechaMaxima;

    private final JSpinner selectorDesde;
    private final JSpinner selectorHasta;
    /**
     * Orden de las filas; el primer valor, ALFABETICO, es el seleccionado por
     * defecto (HU-002, RN-01).
     */
    private final JComboBox<CriterioOrdenInforme> selectorOrden
            = new JComboBox<>(CriterioOrdenInforme.values());
    private final JButton botonExportar = new JButton("Exportar PDF");
    private final JProgressBar barraCarga = new JProgressBar();
    private final JLabel estado = new JLabel(" ");
    private final JPanel panelVisor = new JPanel(new BorderLayout());
    private final Timer temporizador;

    private transient JasperPrint documentoActual;
    private transient SwingWorker<JasperPrint, Void> trabajoActual;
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
        super(propietario, "Informe de grupos y gastos", ModalityType.APPLICATION_MODAL);
        this.servicio = servicio;
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.fechaMinima = servicio.fechaMinima(idUsuario);
        this.fechaMaxima = LocalDate.now();

        selectorDesde = crearSelector(fechaMinima);
        selectorHasta = crearSelector(fechaMaxima);

        temporizador = new Timer(ESPERA_MS, e -> generar());
        temporizador.setRepeats(false);

        construirInterfaz();
        selectorDesde.addChangeListener(e -> fechaCambiada(true));
        selectorHasta.addChangeListener(e -> fechaCambiada(false));
        selectorOrden.addActionListener(e -> ordenCambiado());
        botonExportar.addActionListener(e -> exportarPdf());

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1200, 850);
        setLocationRelativeTo(propietario);
        setResizable(true);
        generar();
    }

    // ---------------------------------------------------------------------
    // Interfaz
    // ---------------------------------------------------------------------
    private void construirInterfaz() {
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filtros.add(new JLabel("Desde:"));
        filtros.add(selectorDesde);
        filtros.add(new JLabel("Hasta:"));
        filtros.add(selectorHasta);
        filtros.add(new JLabel("Orden:"));
        filtros.add(selectorOrden);
        filtros.add(botonExportar);

        barraCarga.setIndeterminate(true);
        barraCarga.setVisible(false);
        barraCarga.setPreferredSize(new Dimension(120, 16));
        filtros.add(barraCarga);

        estado.setForeground(new Color(0x80, 0x40, 0x00));
        estado.setBorder(BorderFactory.createEmptyBorder(0, 10, 4, 10));

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(filtros, BorderLayout.NORTH);
        norte.add(estado, BorderLayout.SOUTH);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(norte, BorderLayout.NORTH);
        getContentPane().add(panelVisor, BorderLayout.CENTER);
    }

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

    // ---------------------------------------------------------------------
    // Fechas
    // ---------------------------------------------------------------------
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
            estado.setText("La fecha \"Desde\" no puede ser posterior a \"Hasta\": se ha ajustado el rango.");
        } else {
            estado.setText(" ");
        }
        temporizador.restart();
    }

    // ---------------------------------------------------------------------
    // Generación en segundo plano
    // ---------------------------------------------------------------------
    /**
     * Genera el informe con SwingWorker para no bloquear la interfaz.
     */
    private void generar() {
        if (trabajoActual != null) {
            trabajoActual.cancel(true); // ya no interesa el resultado anterior
        }
        LocalDate desde = leer(selectorDesde);
        LocalDate hasta = leer(selectorHasta);
        CriterioOrdenInforme criterio = (CriterioOrdenInforme) selectorOrden.getSelectedItem();
        mostrarCargando(true);

        SwingWorker<JasperPrint, Void> trabajo = new SwingWorker<>() {
            @Override
            protected JasperPrint doInBackground() {
                // Hilo de fondo: aquí no se toca ningún componente Swing.
                return servicio.generarInformeGruposGastos(idUsuario, nombreUsuario, desde, hasta, criterio);
            }

            @Override
            protected void done() {
                // De vuelta en el hilo de Swing (EDT): ya se puede actualizar la ventana.
                if (isCancelled() || this != trabajoActual) {
                    return;
                }
                mostrarCargando(false);
                try {
                    mostrarDocumento(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    mostrarError(e.getCause());
                }
            }
        };
        trabajoActual = trabajo;
        trabajo.execute();
    }

    private void mostrarDocumento(JasperPrint documento) {
        documentoActual = documento;
        panelVisor.removeAll();
        JRViewer visor = new JRViewer(documento);
        visor.setZoomRatio(0.75f);
        panelVisor.add(visor, BorderLayout.CENTER);
        panelVisor.revalidate();
        panelVisor.repaint();
        botonExportar.setEnabled(true);
        if (documento.getPages().isEmpty()) {
            estado.setText("No hay datos para el rango seleccionado.");
        }
    }

    private void mostrarError(Throwable causa) {
        documentoActual = null;
        botonExportar.setEnabled(false);
        panelVisor.removeAll();
        JLabel mensaje = new JLabel("No se ha podido generar el informe.", SwingConstants.CENTER);
        panelVisor.add(mensaje, BorderLayout.CENTER);
        panelVisor.revalidate();
        panelVisor.repaint();
        estado.setText(causa == null ? "Error desconocido" : causa.getMessage());
    }

    private void mostrarCargando(boolean cargando) {
        barraCarga.setVisible(cargando);
        botonExportar.setEnabled(!cargando && documentoActual != null);
    }

    // ---------------------------------------------------------------------
    // Exportación (RN-07: se exporta exactamente lo que se ve)
    // ---------------------------------------------------------------------
    private void exportarPdf() {
        if (documentoActual == null) {
            return;
        }
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Documento PDF", "pdf"));
        selector.setSelectedFile(new File("informe_grupos_gastos.pdf"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destino = selector.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".pdf")) {
            destino = new File(destino.getParentFile(), destino.getName() + ".pdf");
        }
        try {
            servicio.getGestor().exportarPdf(documentoActual, destino);
            JOptionPane.showMessageDialog(this, "Informe guardado en:\n" + destino.getAbsolutePath(),
                    "Exportar PDF", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error al exportar",
                    JOptionPane.ERROR_MESSAGE);
        }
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

    // ---------------------------------------------------------------------
    // Orden
    // ---------------------------------------------------------------------
    /**
     * Regenera el informe con el nuevo orden, conservando el rango de fechas
     * (HU-002).
     */
    private void ordenCambiado() {
        temporizador.stop(); // si había un cambio de fecha pendiente, se aplica ahora
        generar();
    }
}
