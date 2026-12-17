package servicio;

import java.io.File;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.*;
import javax.swing.*;
import modelo.Modelo;
import modelo.dto.*;
import net.sf.jasperreports.engine.*;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class ValidacionHU02 {
    static int ok = 0, ko = 0;
    static List<String> fallos = new ArrayList<>();
    static void check(String id, boolean cond, String detalle) {
        if (cond) { ok++; System.out.println("OK   " + id + " " + detalle); }
        else { ko++; fallos.add(id + " " + detalle); System.out.println("FAIL " + id + " " + detalle); }
    }
    static GrupoGastoReporteDTO f(String n, String p, String t) {
        return new GrupoGastoReporteDTO(n, LocalDate.of(2026, 9, 1), 3, new BigDecimal(p), new BigDecimal(t));
    }
    static List<String> nombres(List<GrupoGastoReporteDTO> l) { return l.stream().map(GrupoGastoReporteDTO::getNombreGrupo).toList(); }
    static BigDecimal sumP(List<GrupoGastoReporteDTO> l) { return l.stream().map(GrupoGastoReporteDTO::getGastoPersonal).reduce(BigDecimal.ZERO, BigDecimal::add); }
    static BigDecimal sumT(List<GrupoGastoReporteDTO> l) { return l.stream().map(GrupoGastoReporteDTO::getGastoTotal).reduce(BigDecimal.ZERO, BigDecimal::add); }

    static final CriterioOrdenInforme[] TRES = { CriterioOrdenInforme.ALFABETICO, CriterioOrdenInforme.GASTO_PERSONAL_DESC, CriterioOrdenInforme.GASTO_PERSONAL_ASC };

    public static void main(String[] a) throws Exception {
        // ---------- 1. Datos sintéticos: 3 modos, RN-02, RN-04 ----------
        List<GrupoGastoReporteDTO> sint = List.of(
            f("zeta", "10.00", "30.00"), f("ñu", "0.00", "5.00"), f("Nube", "0", "12.00"),
            f("Ábaco", "25.50", "25.50"), f("abeja", "0.00", "0.00"), f("oso", "10.00", "40.00"),
            f("Óvalo", "0.00", "7.00"));
        List<String> alf = nombres(ServicioInformes.ordenar(sint, CriterioOrdenInforme.ALFABETICO));
        check("S-ALF", alf.equals(List.of("Ábaco", "abeja", "Nube", "ñu", "oso", "Óvalo", "zeta")),
              "alfabético con tildes/ñ/mayúsculas -> " + alf);
        List<String> desc = nombres(ServicioInformes.ordenar(sint, CriterioOrdenInforme.GASTO_PERSONAL_DESC));
        check("S-DESC", desc.equals(List.of("Ábaco", "oso", "zeta", "abeja", "Nube", "ñu", "Óvalo")),
              "mayor gasto, empates (10,00 y 0,00 vs 0) alfabéticos -> " + desc);
        List<String> asc = nombres(ServicioInformes.ordenar(sint, CriterioOrdenInforme.GASTO_PERSONAL_ASC));
        check("S-ASC", asc.equals(List.of("abeja", "Nube", "ñu", "Óvalo", "oso", "zeta", "Ábaco")),
              "menor gasto, empates alfabéticos -> " + asc);
        // RN-03: el orden por gasto ignora gastoTotal
        check("S-RN03", desc.indexOf("oso") < desc.indexOf("zeta"), "a igual gasto personal no influye el total (oso 40 vs zeta 30 -> alfabético)");
        // RN-05 sintético + inmutabilidad
        List<GrupoGastoReporteDTO> copia = new ArrayList<>(sint);
        for (CriterioOrdenInforme c : CriterioOrdenInforme.values()) {
            List<GrupoGastoReporteDTO> o = ServicioInformes.ordenar(sint, c);
            check("S-RN05-" + c, sumP(o).compareTo(sumP(sint)) == 0 && sumT(o).compareTo(sumT(sint)) == 0
                  && new HashSet<>(o).equals(new HashSet<>(sint)) && o.size() == sint.size(), "totales y filas idénticos");
        }
        check("S-INMUT", copia.equals(sint), "la lista de entrada no se modifica");
        check("S-VACIA", ServicioInformes.ordenar(List.of(), CriterioOrdenInforme.ALFABETICO).isEmpty(), "lista vacía sin excepción");

        // ---------- 2. Datos reales + cambios de fecha ----------
        Modelo modelo = new Modelo();
        LocalDate reg = modelo.obtenerFechaRegistro("u1"), hoy = LocalDate.now();
        LocalDate[][] rangos = { {reg, hoy}, {LocalDate.of(2026,9,1), LocalDate.of(2026,9,30)},
            {LocalDate.of(2026,10,1), LocalDate.of(2026,11,30)}, {LocalDate.of(2026,12,16), LocalDate.of(2026,12,16)},
            {LocalDate.of(2026,10,12), LocalDate.of(2026,10,12)} };

        java.text.Collator col = java.text.Collator.getInstance(Locale.of("es","ES")); col.setStrength(java.text.Collator.SECONDARY);
        Comparator<GrupoGastoReporteDTO> nom = Comparator.comparing(GrupoGastoReporteDTO::getNombreGrupo, col);
        for (LocalDate[] r : rangos) {
            List<GrupoGastoReporteDTO> base = modelo.obtenerGruposGastos("u1", r[0], r[1]);
            System.out.println("   rango " + r[0] + ".." + r[1] + ": " + base.stream().map(d -> d.getNombreGrupo()+"="+d.getGastoPersonal()+"/"+d.getGastoTotal()).toList());
            for (CriterioOrdenInforme c : TRES) {
                List<GrupoGastoReporteDTO> o = ServicioInformes.ordenar(base, c);
                Comparator<GrupoGastoReporteDTO> esp = switch (c) {
                    case ALFABETICO -> nom;
                    case GASTO_PERSONAL_DESC -> Comparator.comparing(GrupoGastoReporteDTO::getGastoPersonal).reversed().thenComparing(nom);
                    default -> Comparator.comparing(GrupoGastoReporteDTO::getGastoPersonal).thenComparing(nom);
                };
                boolean ordenado = IntStream.range(1, o.size()).allMatch(i -> esp.compare(o.get(i-1), o.get(i)) <= 0);
                check("R-" + r[0] + "_" + r[1] + "-" + c, ordenado && sumP(o).compareTo(sumP(base)) == 0 && sumT(o).compareTo(sumT(base)) == 0,
                      nombres(o).toString());
            }
        }

        // ---------- 3. JasperPrint + PDF por criterio (RN-05, RN-06) ----------
        ServicioInformes serv = new ServicioInformes(modelo);
        Map<CriterioOrdenInforme, String> pies = new LinkedHashMap<>();
        for (LocalDate[] r : new LocalDate[][]{ rangos[0], rangos[2] }) {
          pies.clear();
          for (CriterioOrdenInforme c : TRES) {
            List<String> esperado = nombres(ServicioInformes.ordenar(modelo.obtenerGruposGastos("u1", r[0], r[1]), c));
            JasperPrint jp = serv.generarInformeGruposGastos("u1", "Siarhei", r[0], r[1], c);
            File pdf = new File("/tmp/tests/out/informe_" + r[0] + "_" + c.name() + ".pdf"); pdf.getParentFile().mkdirs();
            serv.getGestor().exportarPdf(jp, pdf);
            String txt; try (PDDocument d = Loader.loadPDF(pdf)) { txt = new PDFTextStripper().getText(d); }
            List<String> enPdf = esperado.stream().sorted(Comparator.comparingInt(txt::indexOf)).toList();
            check("PDF-ORDEN-" + r[0] + "-" + c, esperado.stream().allMatch(n -> txt.contains(n)) && enPdf.equals(esperado),
                  "PDF: " + enPdf + " esperado " + esperado);
            String[] lineas = txt.split("\\R");
            String pie = Arrays.stream(lineas).filter(l -> l.toLowerCase().contains("total")).collect(Collectors.joining(" | "));
            pies.put(c, pie);
          }
          System.out.println("   pies " + r[0] + ": " + pies);
          check("PDF-RN05-" + r[0], new HashSet<>(pies.values()).size() == 1, "pie de totales idéntico en los 3 criterios");
        }

        // ---------- 4. Ventana real (Xvfb): defecto, recarga, fechas ----------
        DialogoHolder h = new DialogoHolder();
        SwingUtilities.invokeAndWait(() -> h.d = new vista.DialogoVisorInforme(null, serv, "u1", "Siarhei"));
        Field fOrden = vista.DialogoVisorInforme.class.getDeclaredField("selectorOrden"); fOrden.setAccessible(true);
        Field fDesde = vista.DialogoVisorInforme.class.getDeclaredField("selectorDesde"); fDesde.setAccessible(true);
        Method mDoc = vista.DialogoInformeBase.class.getDeclaredMethod("getDocumentoActual"); mDoc.setAccessible(true);
        Field fTrab = vista.DialogoInformeBase.class.getDeclaredField("trabajoActual"); fTrab.setAccessible(true);
        Field fTimer = vista.DialogoInformeBase.class.getDeclaredField("temporizador"); fTimer.setAccessible(true);
        @SuppressWarnings("unchecked") JComboBox<CriterioOrdenInforme> combo = (JComboBox<CriterioOrdenInforme>) fOrden.get(h.d);
        JSpinner desde = (JSpinner) fDesde.get(h.d);
        esperar(h.d, fTrab, fTimer);
        Object def = combo.getSelectedItem();
        check("UI-RN01", def == CriterioOrdenInforme.ALFABETICO, "criterio por defecto al abrir = " + def + " (HU-002 RN-01 pide ALFABETICO)");
        check("UI-NUM", combo.getItemCount() == 3, "opciones en el desplegable = " + combo.getItemCount() + " " + Arrays.toString(CriterioOrdenInforme.values()));
        check("UI-DEF-DOC", ordenDoc((JasperPrint) mDoc.invoke(h.d), modelo, reg, hoy, (CriterioOrdenInforme) def), "documento inicial con el orden del combo");
        for (CriterioOrdenInforme c : TRES) {
            SwingUtilities.invokeAndWait(() -> combo.setSelectedItem(c));
            esperar(h.d, fTrab, fTimer);
            check("UI-COMBO-" + c, ordenDoc((JasperPrint) mDoc.invoke(h.d), modelo, reg, hoy, c), "al cambiar criterio se regenera con ese orden");
        }
        // cambiar fecha con criterio DESC activo
        SwingUtilities.invokeAndWait(() -> combo.setSelectedItem(CriterioOrdenInforme.GASTO_PERSONAL_DESC));
        esperar(h.d, fTrab, fTimer);
        LocalDate nd = LocalDate.of(2026, 10, 1);
        SwingUtilities.invokeAndWait(() -> desde.setValue(Date.from(nd.atStartOfDay(ZoneId.systemDefault()).toInstant())));
        Thread.sleep(150);
        JasperPrint docViejo = (JasperPrint) mDoc.invoke(h.d);
        boolean exportHabilitadoEnEspera = exportHabilitado(h.d);
        esperar(h.d, fTrab, fTimer);
        check("UI-FECHA-CRIT", combo.getSelectedItem() == CriterioOrdenInforme.GASTO_PERSONAL_DESC, "el criterio se mantiene tras cambiar la fecha");
        JasperPrint docNuevo = (JasperPrint) mDoc.invoke(h.d);
        check("UI-FECHA-ORDEN", ordenDoc(docNuevo, modelo, nd, hoy, CriterioOrdenInforme.GASTO_PERSONAL_DESC), "nuevo rango ordenado por mayor gasto");
        check("UI-EXPORT-DEBOUNCE", !(exportHabilitadoEnEspera && docViejo != docNuevo),
              "botón Exportar durante los 400 ms de espera tras cambiar fecha: habilitado=" + exportHabilitadoEnEspera + " (exportaría el informe anterior)");
        // exportación de lo que se ve
        File pdf = new File("/tmp/tests/out/ui_export.pdf");
        serv.getGestor().exportarPdf(docNuevo, pdf);
        String txt; try (PDDocument d = Loader.loadPDF(pdf)) { txt = new PDFTextStripper().getText(d); }
        List<String> esp = nombres(ServicioInformes.ordenar(modelo.obtenerGruposGastos("u1", nd, hoy), CriterioOrdenInforme.GASTO_PERSONAL_DESC));
        check("UI-PDF-RN06", esp.stream().sorted(Comparator.comparingInt(txt::indexOf)).toList().equals(esp), "PDF exportado desde el visor = orden en pantalla " + esp);
        SwingUtilities.invokeAndWait(h.d::dispose);

        System.out.println("\nRESULTADO: " + ok + " OK, " + ko + " FAIL");
        fallos.forEach(x -> System.out.println("  - " + x));
        System.exit(0);
    }
    static class DialogoHolder { vista.DialogoVisorInforme d; }
    static boolean exportHabilitado(Object d) throws Exception {
        Field f = vista.DialogoInformeBase.class.getDeclaredField("botonExportar"); f.setAccessible(true);
        return ((JButton) f.get(d)).isEnabled();
    }
    static void esperar(Object d, Field trab, Field timer) throws Exception {
        for (int i = 0; i < 300; i++) {
            Thread.sleep(100);
            final boolean[] busy = new boolean[1];
            SwingUtilities.invokeAndWait(() -> { try { busy[0] = trab.get(d) != null || ((javax.swing.Timer) timer.get(d)).isRunning(); } catch (Exception e) { throw new RuntimeException(e); } });
            if (!busy[0]) return;
        }
        throw new IllegalStateException("timeout");
    }
    static boolean ordenDoc(JasperPrint jp, Modelo m, LocalDate a, LocalDate b, CriterioOrdenInforme c) {
        if (jp == null) return false;
        List<String> esp = nombres(ServicioInformes.ordenar(m.obtenerGruposGastos("u1", a, b), c));
        List<String> vistos = new ArrayList<>();
        for (var p : jp.getPages()) for (var e : p.getElements())
            if (e instanceof net.sf.jasperreports.engine.JRPrintText t && esp.contains(t.getFullText()) && !vistos.contains(t.getFullText())) vistos.add(t.getFullText());
        System.out.println("     doc=" + vistos + " esperado=" + esp);
        return vistos.equals(esp);
    }
}
