package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.File;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.swing.JRViewer;
import servicio.GestorInformes;

/**
 * Base común de las ventanas modales de vista previa de informes (HU-001 a
 * HU-004).
 * <p>
 * Aplica el patrón <b>método plantilla</b>: esta clase resuelve todo lo que es
 * igual en todos los informes y deja a cada subclase solo lo propio.
 * <ul>
 * <li><b>Común (aquí)</b>: visor {@link JRViewer}, botón "Exportar PDF",
 * generación en segundo plano con {@link SwingWorker}, indicador de carga,
 * barra de estado y tratamiento de errores.</li>
 * <li><b>Propio (subclase)</b>: los filtros del informe
 * ({@link #crearPanelFiltros()}) y la llamada al servicio que lo genera
 * ({@link #prepararInforme()}).</li>
 * </ul>
 * Partes de la ventana:
 * <ul>
 * <li><b>Norte</b>: filtros de la subclase (si los hay), botón "Exportar PDF",
 * indicador de carga y, debajo, la barra de estado.</li>
 * <li><b>Centro</b>: el visor con el informe.</li>
 * </ul>
 * Es un {@link JDialog} modal con propietario: se abre encima de la ventana
 * principal, la bloquea mientras está abierto y no crea otro botón en la barra
 * de tareas.
 * <p>
 * <b>Uso en una subclase</b>: el constructor llama a {@code super(...)},
 * inicializa sus campos y termina llamando a {@link #inicializar()}. No se
 * construye la interfaz en el constructor de esta clase porque entonces los
 * métodos de la subclase se ejecutarían antes de que sus campos tuvieran
 * valor.
 */
public abstract class DialogoInformeBase extends JDialog {

    private static final long serialVersionUID = 1L;

    /**
     * Espera tras el último cambio de un filtro antes de regenerar (evita
     * generar en cada clic). Ver {@link #programarGeneracion()}.
     */
    protected static final int ESPERA_MS = 400;

    private static final float ZOOM_INICIAL = 0.75f;

    private final transient GestorInformes gestor;
    private final String nombrePdfPorDefecto;

    private final JButton botonExportar = new JButton("Exportar PDF");
    private final JProgressBar barraCarga = new JProgressBar();
    private final JLabel estado = new JLabel(" ");
    private final JPanel panelVisor = new JPanel(new BorderLayout());
    private final Timer temporizador;

    private transient JasperPrint documentoActual;
    private transient SwingWorker<JasperPrint, Void> trabajoActual;
    private boolean inicializado;

    /**
     * Prepara la ventana sin construir todavía la interfaz (ver
     * {@link #inicializar()}).
     *
     * @param propietario ventana desde la que se abre (puede ser {@code null})
     * @param titulo título de la ventana
     * @param gestor gestor de JasperReports, usado para exportar a PDF
     * @param nombrePdfPorDefecto nombre propuesto al guardar, por ejemplo
     * {@code "informe_grupos_gastos.pdf"}
     */
    protected DialogoInformeBase(Window propietario, String titulo, GestorInformes gestor,
            String nombrePdfPorDefecto) {
        super(propietario, titulo, ModalityType.APPLICATION_MODAL);
        this.gestor = gestor;
        this.nombrePdfPorDefecto = nombrePdfPorDefecto;

        temporizador = new Timer(ESPERA_MS, e -> generar());
        temporizador.setRepeats(false);

        botonExportar.setEnabled(false);
        botonExportar.addActionListener(e -> exportarPdf());

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    // ---------------------------------------------------------------------
    // Métodos que completa cada subclase
    // ---------------------------------------------------------------------
    /**
     * Prepara la generación del informe. Se llama en el hilo de Swing (EDT),
     * así que aquí se pueden leer los filtros de la ventana.
     * <p>
     * Devuelve la tarea que se ejecutará en segundo plano. Esa tarea
     * <b>no</b> debe tocar ningún componente Swing: solo llama al servicio con
     * los valores ya leídos. Ejemplo:
     * <pre>{@code
     * LocalDate desde = leerDesde();               // EDT
     * return () -> servicio.generarInforme(desde); // segundo plano
     * }</pre>
     *
     * @return tarea que genera el informe
     */
    protected abstract Callable<JasperPrint> prepararInforme();

    /**
     * Panel con los filtros propios del informe (fechas, orden...). Por
     * defecto no hay filtros.
     *
     * @return el panel de filtros, o {@code null} si el informe no tiene
     */
    protected JPanel crearPanelFiltros() {
        return null;
    }

    /**
     * Texto de la barra de estado cuando el informe sale sin páginas.
     *
     * @return el aviso que se muestra
     */
    protected String mensajeSinDatos() {
        return "No hay datos para mostrar.";
    }

    // ---------------------------------------------------------------------
    // Arranque
    // ---------------------------------------------------------------------
    /**
     * Construye la interfaz y genera el informe por primera vez. La subclase
     * la llama una sola vez, al final de su constructor.
     *
     * @throws IllegalStateException si se llama más de una vez
     */
    protected final void inicializar() {
        if (inicializado) {
            throw new IllegalStateException("La ventana ya está inicializada");
        }
        inicializado = true;
        construirInterfaz();
        setSize(1200, 850);
        setLocationRelativeTo(getOwner());
        setResizable(true);
        generar();
    }

    private void construirInterfaz() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JPanel filtros = crearPanelFiltros();
        if (filtros != null) {
            barra.add(filtros);
        }
        barra.add(botonExportar);

        barraCarga.setIndeterminate(true);
        barraCarga.setVisible(false);
        barraCarga.setPreferredSize(new Dimension(120, 16));
        barra.add(barraCarga);

        estado.setForeground(new Color(0x80, 0x40, 0x00));
        estado.setBorder(BorderFactory.createEmptyBorder(0, 10, 4, 10));

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(barra, BorderLayout.NORTH);
        norte.add(estado, BorderLayout.SOUTH);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(norte, BorderLayout.NORTH);
        getContentPane().add(panelVisor, BorderLayout.CENTER);
    }

    // ---------------------------------------------------------------------
    // Utilidades para las subclases
    // ---------------------------------------------------------------------
    /**
     * Regenera el informe tras {@link #ESPERA_MS} ms. Si llega otro cambio
     * antes, la espera vuelve a empezar: así un usuario que pulsa varias
     * veces una flecha del selector solo provoca una generación.
     */
    protected final void programarGeneracion() {
        temporizador.restart();
    }

    /**
     * Muestra un aviso en la barra de estado.
     *
     * @param texto el aviso, o {@code null} para limpiarla
     */
    protected final void mostrarAviso(String texto) {
        estado.setText(texto == null || texto.isEmpty() ? " " : texto);
    }

    /**
     * @return el informe que se está mostrando, o {@code null} si todavía no
     * hay ninguno o falló el último
     */
    protected final JasperPrint getDocumentoActual() {
        return documentoActual;
    }

    // ---------------------------------------------------------------------
    // Generación en segundo plano
    // ---------------------------------------------------------------------
    /**
     * Genera el informe ahora con {@link SwingWorker} para no bloquear la
     * interfaz. Si había un cambio pendiente o una generación en curso, se
     * descartan.
     */
    protected final void generar() {
        temporizador.stop();
        if (trabajoActual != null) {
            trabajoActual.cancel(true); // ya no interesa el resultado anterior
        }

        Callable<JasperPrint> tarea;
        try {
            tarea = prepararInforme(); // EDT: la subclase lee sus filtros
        } catch (RuntimeException e) {
            trabajoActual = null;
            mostrarCargando(false);
            mostrarError(e);
            return;
        }
        mostrarCargando(true);

        SwingWorker<JasperPrint, Void> trabajo = new SwingWorker<>() {
            @Override
            protected JasperPrint doInBackground() throws Exception {
                // Hilo de fondo: aquí no se toca ningún componente Swing.
                return tarea.call();
            }

            @Override
            protected void done() {
                // De vuelta en el hilo de Swing (EDT): ya se puede actualizar la ventana.
                if (isCancelled() || this != trabajoActual) {
                    return;
                }
                trabajoActual = null;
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
        visor.setZoomRatio(ZOOM_INICIAL);
        panelVisor.add(visor, BorderLayout.CENTER);
        panelVisor.revalidate();
        panelVisor.repaint();
        botonExportar.setEnabled(true);
        if (documento.getPages().isEmpty()) {
            mostrarAviso(mensajeSinDatos());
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
        mostrarAviso(causa == null || causa.getMessage() == null
                ? "Error desconocido" : causa.getMessage());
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
        selector.setSelectedFile(new File(nombrePdfPorDefecto));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destino = selector.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".pdf")) {
            destino = new File(destino.getParentFile(), destino.getName() + ".pdf");
        }
        try {
            gestor.exportarPdf(documentoActual, destino);
            JOptionPane.showMessageDialog(this, "Informe guardado en:\n" + destino.getAbsolutePath(),
                    "Exportar PDF", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error al exportar",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------------------------------------------------------------
    // Cierre
    // ---------------------------------------------------------------------
    /**
     * Al cerrar se detienen el temporizador y la generación en curso, para no
     * dejar trabajo en segundo plano de una ventana que ya no existe.
     */
    @Override
    public void dispose() {
        temporizador.stop();
        if (trabajoActual != null) {
            trabajoActual.cancel(true);
            trabajoActual = null;
        }
        super.dispose();
    }
}
