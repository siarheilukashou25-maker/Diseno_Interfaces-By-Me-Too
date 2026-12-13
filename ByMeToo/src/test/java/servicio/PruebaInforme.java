package servicio;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import modelo.Modelo;
import modelo.dto.GrupoGastoReporteDTO;
import net.sf.jasperreports.engine.JasperPrint;

/**
 * Prueba manual de {@link GestorInformes} (tarea 2.2).
 * <p>
 * Toma los datos literales de {@link Modelo}, genera el informe de prueba,
 * lo guarda en {@code target/informe_prueba.pdf} y lo abre en pantalla.
 * En NetBeans: clic derecho sobre este archivo → Run File.
 */
public class PruebaInforme {

    public static void main(String[] args) {
        Modelo modelo = new Modelo();
        String usuario = "u1";
        List<GrupoGastoReporteDTO> filas = modelo.obtenerGruposGastos(
                usuario, modelo.obtenerFechaRegistro(usuario), LocalDate.now());

        GestorInformes gestor = new GestorInformes();
        JasperPrint documento = gestor.generar("/reportes/prueba/informe_prueba.jrxml",
                Map.of("TITULO", "Informe de prueba", "NOMBRE_USUARIO", "Siarhei"),
                filas);

        File pdf = new File("target/informe_prueba.pdf");
        pdf.getParentFile().mkdirs();
        gestor.exportarPdf(documento, pdf);
        System.out.println("PDF generado en " + pdf.getAbsolutePath()
                + " (" + documento.getPages().size() + " página/s)");

        if (!java.awt.GraphicsEnvironment.isHeadless()) {
            gestor.mostrar(documento);
        }
    }
}
