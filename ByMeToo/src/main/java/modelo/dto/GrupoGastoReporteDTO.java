package modelo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Fila del informe "Grupos y gastos" (HU-001).
 * <p>
 * Cada objeto representa un grupo del usuario autenticado con sus importes
 * dentro del rango de fechas consultado. JasperReports lee los campos a
 * través de los getters ({@code JRBeanCollectionDataSource}), por eso la
 * clase sigue la convención JavaBean: constructor vacío, getters y setters.
 * <p>
 * Los nombres de los campos del {@code .jrxml} deben coincidir exactamente
 * con los de esta clase: {@code nombreGrupo}, {@code fechaUnion},
 * {@code numMiembros}, {@code gastoPersonal} y {@code gastoTotal}.
 */
public class GrupoGastoReporteDTO {

    private String nombreGrupo;
    private LocalDate fechaUnion;
    private Integer numMiembros;
    private BigDecimal gastoPersonal;
    private BigDecimal gastoTotal;

    /** Constructor vacío, necesario para JasperReports. */
    public GrupoGastoReporteDTO() {
    }

    /**
     * Crea una fila del informe con todos sus datos.
     *
     * @param nombreGrupo   nombre del grupo
     * @param fechaUnion    fecha en la que el usuario se unió al grupo
     * @param numMiembros   número total de miembros del grupo
     * @param gastoPersonal gasto del usuario en el grupo dentro del rango
     * @param gastoTotal    gasto de todo el grupo dentro del rango
     */
    public GrupoGastoReporteDTO(String nombreGrupo, LocalDate fechaUnion, Integer numMiembros,
            BigDecimal gastoPersonal, BigDecimal gastoTotal) {
        this.nombreGrupo = nombreGrupo;
        this.fechaUnion = fechaUnion;
        this.numMiembros = numMiembros;
        this.gastoPersonal = gastoPersonal;
        this.gastoTotal = gastoTotal;
    }

    /** @return nombre del grupo */
    public String getNombreGrupo() {
        return nombreGrupo;
    }

    /** @param nombreGrupo nombre del grupo */
    public void setNombreGrupo(String nombreGrupo) {
        this.nombreGrupo = nombreGrupo;
    }

    /** @return fecha en la que el usuario se unió al grupo */
    public LocalDate getFechaUnion() {
        return fechaUnion;
    }

    /** @param fechaUnion fecha en la que el usuario se unió al grupo */
    public void setFechaUnion(LocalDate fechaUnion) {
        this.fechaUnion = fechaUnion;
    }

    /** @return número total de miembros del grupo */
    public Integer getNumMiembros() {
        return numMiembros;
    }

    /** @param numMiembros número total de miembros del grupo */
    public void setNumMiembros(Integer numMiembros) {
        this.numMiembros = numMiembros;
    }

    /** @return gasto del usuario en el grupo dentro del rango, en euros */
    public BigDecimal getGastoPersonal() {
        return gastoPersonal;
    }

    /** @param gastoPersonal gasto del usuario en el grupo dentro del rango, en euros */
    public void setGastoPersonal(BigDecimal gastoPersonal) {
        this.gastoPersonal = gastoPersonal;
    }

    /** @return gasto de todo el grupo dentro del rango, en euros */
    public BigDecimal getGastoTotal() {
        return gastoTotal;
    }

    /** @param gastoTotal gasto de todo el grupo dentro del rango, en euros */
    public void setGastoTotal(BigDecimal gastoTotal) {
        this.gastoTotal = gastoTotal;
    }

    @Override
    public String toString() {
        return "GrupoGastoReporteDTO{nombreGrupo=" + nombreGrupo + ", fechaUnion=" + fechaUnion
                + ", numMiembros=" + numMiembros + ", gastoPersonal=" + gastoPersonal
                + ", gastoTotal=" + gastoTotal + '}';
    }
}
