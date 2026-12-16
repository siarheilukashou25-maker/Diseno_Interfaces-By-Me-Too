package servicio;

import java.awt.GraphicsEnvironment;
import java.io.File;
import modelo.Modelo;
import net.sf.jasperreports.engine.JasperPrint;

/**
 * Prueba manual del informe "Resumen del perfil" (tarea 3.3.4).
 * <p>
 * Genera {@code target/informe_perfil.pdf} y, si hay pantalla, lo abre en
 * JasperViewer. En NetBeans: Test Packages → servicio → clic derecho → Run File.
 * <p>
 * Casos: "u1" tiene gastos en varios grupos (gráfico con 2 sectores); un
 * usuario sin compras propias muestra 0,00 € y "Sin datos" (RN-05). Sin
 * foto se usa el avatar por defecto (RN-02).
 */
public class PruebaInformePerfil {

    public static void main(String[] args) {
        String idUsuario = args.length > 0 ? args[0] : "u1";
        ServicioInformes servicio = new ServicioInformes(new Modelo());

        JasperPrint informe = servicio.generarInformeResumenPerfil(
                idUsuario, "Siarhei Lukashou", "siarhei", "siarhei@example.com", null);

        File pdf = new File("target/informe_perfil_" + idUsuario + ".pdf");
        pdf.getParentFile().mkdirs();
        servicio.getGestor().exportarPdf(informe, pdf);
        System.out.println("PDF generado: " + pdf.getAbsolutePath());

        if (!GraphicsEnvironment.isHeadless()) {
            servicio.getGestor().mostrar(informe);
        }
    }
}
