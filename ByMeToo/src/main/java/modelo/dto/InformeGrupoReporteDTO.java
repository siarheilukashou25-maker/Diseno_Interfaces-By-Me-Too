
package modelo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO que contiene toda la información necesaria
 * para generar el informe económico de un grupo.
 */
public class InformeGrupoReporteDTO {

    // Identidad del grupo
    private String nombreGrupo;
    private LocalDate fechaCreacionGrupo;
    private String descripcionGrupo;

    // Identidad del usuario que solicita el informe
    private String nombreUsuario;
    private LocalDateTime fechaGeneracion;

    // Listado de miembros
    private List<MiembroGrupoReporteDTO> miembros;

    // Resumen económico
    private BigDecimal gastoTotalGrupo;
    private BigDecimal gastoPersonalGrupo;

    // Supermercado con mayor gasto
    private String supermercadoMayorGasto;
    private BigDecimal importeSupermercadoMayorGasto;

    // Categoría con mayor gasto
    private String categoriaMayorGasto;
    private BigDecimal importeCategoriaMayorGasto;

    // Miembro con mayor gasto
    private String miembroMayorGasto;
    private BigDecimal importeMiembroMayorGasto;

    // Datos de la gráfica circular
    private List<DatoGraficaDTO> datosGrafica;

    public InformeGrupoReporteDTO() {
        miembros = new ArrayList<>();
        datosGrafica = new ArrayList<>();

        gastoTotalGrupo = BigDecimal.ZERO;
        gastoPersonalGrupo = BigDecimal.ZERO;
        importeSupermercadoMayorGasto = BigDecimal.ZERO;
        importeCategoriaMayorGasto = BigDecimal.ZERO;
        importeMiembroMayorGasto = BigDecimal.ZERO;
    }

    public InformeGrupoReporteDTO(String nombreGrupo,
            LocalDate fechaCreacionGrupo,
            String descripcionGrupo,
            String nombreUsuario,
            LocalDateTime fechaGeneracion,
            List<MiembroGrupoReporteDTO> miembros,
            BigDecimal gastoTotalGrupo,
            BigDecimal gastoPersonalGrupo,
            String supermercadoMayorGasto,
            BigDecimal importeSupermercadoMayorGasto,
            String categoriaMayorGasto,
            BigDecimal importeCategoriaMayorGasto,
            String miembroMayorGasto,
            BigDecimal importeMiembroMayorGasto,
            List<DatoGraficaDTO> datosGrafica) {

        this.nombreGrupo = nombreGrupo;
        this.fechaCreacionGrupo = fechaCreacionGrupo;
        this.descripcionGrupo = descripcionGrupo;
        this.nombreUsuario = nombreUsuario;
        this.fechaGeneracion = fechaGeneracion;
        this.miembros = miembros != null ? new ArrayList<>(miembros) : new ArrayList<>();
        this.gastoTotalGrupo = gastoTotalGrupo != null ? gastoTotalGrupo : BigDecimal.ZERO;
        this.gastoPersonalGrupo = gastoPersonalGrupo != null ? gastoPersonalGrupo : BigDecimal.ZERO;
        this.supermercadoMayorGasto = supermercadoMayorGasto;
        this.importeSupermercadoMayorGasto = importeSupermercadoMayorGasto != null
                ? importeSupermercadoMayorGasto : BigDecimal.ZERO;
        this.categoriaMayorGasto = categoriaMayorGasto;
        this.importeCategoriaMayorGasto = importeCategoriaMayorGasto != null
                ? importeCategoriaMayorGasto : BigDecimal.ZERO;
        this.miembroMayorGasto = miembroMayorGasto;
        this.importeMiembroMayorGasto = importeMiembroMayorGasto != null
                ? importeMiembroMayorGasto : BigDecimal.ZERO;
        this.datosGrafica = datosGrafica != null
                ? new ArrayList<>(datosGrafica) : new ArrayList<>();
    }

    public String getNombreGrupo() {
        return nombreGrupo;
    }

    public void setNombreGrupo(String nombreGrupo) {
        this.nombreGrupo = nombreGrupo;
    }

    public LocalDate getFechaCreacionGrupo() {
        return fechaCreacionGrupo;
    }

    public void setFechaCreacionGrupo(LocalDate fechaCreacionGrupo) {
        this.fechaCreacionGrupo = fechaCreacionGrupo;
    }

    public String getDescripcionGrupo() {
        return descripcionGrupo;
    }

    public void setDescripcionGrupo(String descripcionGrupo) {
        this.descripcionGrupo = descripcionGrupo;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public LocalDateTime getFechaGeneracion() {
        return fechaGeneracion;
    }

    public void setFechaGeneracion(LocalDateTime fechaGeneracion) {
        this.fechaGeneracion = fechaGeneracion;
    }

    public List<MiembroGrupoReporteDTO> getMiembros() {
        return miembros;
    }

    public void setMiembros(List<MiembroGrupoReporteDTO> miembros) {
        this.miembros = miembros != null ? new ArrayList<>(miembros) : new ArrayList<>();
    }

    public BigDecimal getGastoTotalGrupo() {
        return gastoTotalGrupo;
    }

    public void setGastoTotalGrupo(BigDecimal gastoTotalGrupo) {
        this.gastoTotalGrupo = gastoTotalGrupo;
    }

    public BigDecimal getGastoPersonalGrupo() {
        return gastoPersonalGrupo;
    }

    public void setGastoPersonalGrupo(BigDecimal gastoPersonalGrupo) {
        this.gastoPersonalGrupo = gastoPersonalGrupo;
    }

    public String getSupermercadoMayorGasto() {
        return supermercadoMayorGasto;
    }

    public void setSupermercadoMayorGasto(String supermercadoMayorGasto) {
        this.supermercadoMayorGasto = supermercadoMayorGasto;
    }

    public BigDecimal getImporteSupermercadoMayorGasto() {
        return importeSupermercadoMayorGasto;
    }

    public void setImporteSupermercadoMayorGasto(BigDecimal importeSupermercadoMayorGasto) {
        this.importeSupermercadoMayorGasto = importeSupermercadoMayorGasto;
    }

    public String getCategoriaMayorGasto() {
        return categoriaMayorGasto;
    }

    public void setCategoriaMayorGasto(String categoriaMayorGasto) {
        this.categoriaMayorGasto = categoriaMayorGasto;
    }

    public BigDecimal getImporteCategoriaMayorGasto() {
        return importeCategoriaMayorGasto;
    }

    public void setImporteCategoriaMayorGasto(BigDecimal importeCategoriaMayorGasto) {
        this.importeCategoriaMayorGasto = importeCategoriaMayorGasto;
    }

    public String getMiembroMayorGasto() {
        return miembroMayorGasto;
    }

    public void setMiembroMayorGasto(String miembroMayorGasto) {
        this.miembroMayorGasto = miembroMayorGasto;
    }

    public BigDecimal getImporteMiembroMayorGasto() {
        return importeMiembroMayorGasto;
    }

    public void setImporteMiembroMayorGasto(BigDecimal importeMiembroMayorGasto) {
        this.importeMiembroMayorGasto = importeMiembroMayorGasto;
    }

    public List<DatoGraficaDTO> getDatosGrafica() {
        return datosGrafica;
    }

    public void setDatosGrafica(List<DatoGraficaDTO> datosGrafica) {
        this.datosGrafica = datosGrafica != null
                ? new ArrayList<>(datosGrafica) : new ArrayList<>();
    }
}
