package modelo.dto;

/**
 * Criterios de ordenación del informe "Grupos y gastos" (HU-002, tarea 3.2.1).
 * <p>
 * {@link #toString()} devuelve la etiqueta legible, de modo que un
 * {@code JComboBox<CriterioOrdenInforme>} la muestra sin necesidad de renderer.
 */
public enum CriterioOrdenInforme {

    /**
     * Por fecha de unión al grupo, de la más reciente a la más antigua.
     * Criterio por defecto.
     */
    FECHA_UNION_DESC("Fecha de unión (más reciente)"),
    /**
     * Por fecha de unión al grupo, de la más antigua a la más reciente.
     */
    FECHA_UNION_ASC("Fecha de unión (más antigua)"),
    /**
     * Por nombre de grupo, de la A a la Z. Criterio por defecto (RN-01).
     */
    ALFABETICO("Alfabético (A–Z)"),
    /**
     * Por gasto personal del usuario, de mayor a menor.
     */
    GASTO_PERSONAL_DESC("Mayor gasto personal"),
    /**
     * Por gasto personal del usuario, de menor a mayor.
     */
    GASTO_PERSONAL_ASC("Menor gasto personal");

    private final String etiqueta;

    CriterioOrdenInforme(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * @return texto legible para la interfaz
     */
    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
