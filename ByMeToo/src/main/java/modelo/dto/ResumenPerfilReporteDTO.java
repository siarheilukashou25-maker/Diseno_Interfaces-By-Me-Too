package modelo.dto;

import java.math.BigDecimal;

/**
 * Datos del informe de resumen del perfil del usuario (HU correspondiente).
 * <p>
 * Cada objeto representa el resumen estadístico de los grupos y gastos
 * del usuario autenticado. JasperReports lee los campos a través de los
 * getters ({@code JRBeanCollectionDataSource}), por eso la clase sigue
 * la convención JavaBean: constructor vacío, getters y setters.
 * <p>
 * Los nombres de los campos del {@code .jrxml} deben coincidir exactamente
 * con los de esta clase: {@code numeroTotalGrupos}, {@code gastoTotalAcumulado},
 * {@code nombreGrupoMayorGasto}, {@code importeGrupoMayorGasto},
 * {@code categoriaMayorGasto}, {@code importeCategoriaMayorGasto},
 * {@code importeGastoMayor} y {@code conceptoGastoMayor}.
 */
public class ResumenPerfilReporteDTO {

    private Integer numeroTotalGrupos;
    private BigDecimal gastoTotalAcumulado;
    private String nombreGrupoMayorGasto;
    private BigDecimal importeGrupoMayorGasto;
    private String categoriaMayorGasto;
    private BigDecimal importeCategoriaMayorGasto;
    private BigDecimal importeGastoMayor;
    private String conceptoGastoMayor;

    /** Constructor vacío, necesario para JasperReports. */
    public ResumenPerfilReporteDTO() {
    }

    /**
     * Crea el resumen del informe de perfil con todos sus datos.
     *
     * @param numeroTotalGrupos          número total de grupos a los que pertenece el usuario
     * @param gastoTotalAcumulado        suma de los gastos del usuario en todos sus grupos
     * @param nombreGrupoMayorGasto      nombre del grupo en el que más ha gastado
     * @param importeGrupoMayorGasto     importe acumulado gastado en ese grupo
     * @param categoriaMayorGasto        categoría de producto en la que más ha gastado
     * @param importeCategoriaMayorGasto importe acumulado gastado en esa categoría
     * @param importeGastoMayor          importe del gasto individual más grande
     * @param conceptoGastoMayor         concepto o grupo asociado al gasto más grande
     */
    public ResumenPerfilReporteDTO(Integer numeroTotalGrupos, BigDecimal gastoTotalAcumulado,
            String nombreGrupoMayorGasto, BigDecimal importeGrupoMayorGasto,
            String categoriaMayorGasto, BigDecimal importeCategoriaMayorGasto,
            BigDecimal importeGastoMayor, String conceptoGastoMayor) {
        this.numeroTotalGrupos = numeroTotalGrupos;
        this.gastoTotalAcumulado = gastoTotalAcumulado;
        this.nombreGrupoMayorGasto = nombreGrupoMayorGasto;
        this.importeGrupoMayorGasto = importeGrupoMayorGasto;
        this.categoriaMayorGasto = categoriaMayorGasto;
        this.importeCategoriaMayorGasto = importeCategoriaMayorGasto;
        this.importeGastoMayor = importeGastoMayor;
        this.conceptoGastoMayor = conceptoGastoMayor;
    }

    /** @return número total de grupos a los que pertenece el usuario */
    public Integer getNumeroTotalGrupos() {
        return numeroTotalGrupos;
    }

    /** @param numeroTotalGrupos número total de grupos del usuario */
    public void setNumeroTotalGrupos(Integer numeroTotalGrupos) {
        this.numeroTotalGrupos = numeroTotalGrupos;
    }

    /** @return suma de los gastos del usuario en todos sus grupos, en euros */
    public BigDecimal getGastoTotalAcumulado() {
        return gastoTotalAcumulado;
    }

    /** @param gastoTotalAcumulado gasto total acumulado del usuario, en euros */
    public void setGastoTotalAcumulado(BigDecimal gastoTotalAcumulado) {
        this.gastoTotalAcumulado = gastoTotalAcumulado;
    }

    /** @return nombre del grupo en el que más ha gastado el usuario */
    public String getNombreGrupoMayorGasto() {
        return nombreGrupoMayorGasto;
    }

    /** @param nombreGrupoMayorGasto nombre del grupo con mayor gasto */
    public void setNombreGrupoMayorGasto(String nombreGrupoMayorGasto) {
        this.nombreGrupoMayorGasto = nombreGrupoMayorGasto;
    }

    /** @return importe acumulado gastado en el grupo, en euros */
    public BigDecimal getImporteGrupoMayorGasto() {
        return importeGrupoMayorGasto;
    }

    /** @param importeGrupoMayorGasto importe acumulado del grupo, en euros */
    public void setImporteGrupoMayorGasto(BigDecimal importeGrupoMayorGasto) {
        this.importeGrupoMayorGasto = importeGrupoMayorGasto;
    }

    /** @return categoría de producto en la que más ha gastado el usuario */
    public String getCategoriaMayorGasto() {
        return categoriaMayorGasto;
    }

    /** @param categoriaMayorGasto categoría con mayor gasto */
    public void setCategoriaMayorGasto(String categoriaMayorGasto) {
        this.categoriaMayorGasto = categoriaMayorGasto;
    }

    /** @return importe acumulado gastado en la categoría, en euros */
    public BigDecimal getImporteCategoriaMayorGasto() {
        return importeCategoriaMayorGasto;
    }

    /** @param importeCategoriaMayorGasto importe acumulado de la categoría, en euros */
    public void setImporteCategoriaMayorGasto(BigDecimal importeCategoriaMayorGasto) {
        this.importeCategoriaMayorGasto = importeCategoriaMayorGasto;
    }

    /** @return importe del gasto individual más grande, en euros */
    public BigDecimal getImporteGastoMayor() {
        return importeGastoMayor;
    }

    /** @param importeGastoMayor importe del gasto individual más grande, en euros */
    public void setImporteGastoMayor(BigDecimal importeGastoMayor) {
        this.importeGastoMayor = importeGastoMayor;
    }

    /** @return concepto o grupo asociado al gasto individual más grande */
    public String getConceptoGastoMayor() {
        return conceptoGastoMayor;
    }

    /** @param conceptoGastoMayor concepto o grupo asociado al gasto más grande */
    public void setConceptoGastoMayor(String conceptoGastoMayor) {
        this.conceptoGastoMayor = conceptoGastoMayor;
    }

    @Override
    public String toString() {
        return "ResumenPerfilReporteDTO{numeroTotalGrupos=" + numeroTotalGrupos
                + ", gastoTotalAcumulado=" + gastoTotalAcumulado
                + ", nombreGrupoMayorGasto=" + nombreGrupoMayorGasto
                + ", importeGrupoMayorGasto=" + importeGrupoMayorGasto
                + ", categoriaMayorGasto=" + categoriaMayorGasto
                + ", importeCategoriaMayorGasto=" + importeCategoriaMayorGasto
                + ", importeGastoMayor=" + importeGastoMayor
                + ", conceptoGastoMayor=" + conceptoGastoMayor + '}';
    }
}