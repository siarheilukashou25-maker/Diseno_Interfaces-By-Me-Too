package servicio;

import java.awt.GraphicsEnvironment;
import java.io.File;
import modelo.Modelo;
import net.sf.jasperreports.engine.JasperPrint;

/**
 * Prueba manual del informe "Actividad y gastos del grupo" (tarea 3.4.4).
 * <p>
 * Genera {@code target/informe_grupo_<id>.pdf} y, si hay pantalla, lo abre en
 * JasperViewer. En NetBeans: Test Packages → servicio → clic derecho → Run File.
 * <p>
 * Casos: "g1" (varios miembros con gastos, gráfico con 2 sectores) y "g3"
 * (grupo sin gastos: "Sin datos" y aviso en lugar del gráfico, RN-05).
 */
public class PruebaInformeGrupo {

    public static void main(String[] args) {
        String idGrupo = args.length > 0 ? args[0] : "g1";
        String idUsuario = args.length > 1 ? args[1] : "u1";
        ServicioInformes servicio = new ServicioInformes(new Modelo());

        JasperPrint informe = servicio.generarInformeGrupo(idGrupo, idUsuario);

        File pdf = new File("target/informe_grupo_" + idGrupo + ".pdf");
        pdf.getParentFile().mkdirs();
        servicio.getGestor().exportarPdf(informe, pdf);
        System.out.println("PDF generado: " + pdf.getAbsolutePath());

        if (!GraphicsEnvironment.isHeadless()) {
            servicio.getGestor().mostrar(informe);
        }
    }
}
