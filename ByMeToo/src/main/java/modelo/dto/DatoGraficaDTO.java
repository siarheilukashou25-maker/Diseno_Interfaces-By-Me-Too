package modelo.dto;

/**
 * Dato individual de una gráfica del informe de perfil.
 * <p>
 * Cada objeto representa un elemento de la gráfica mediante una etiqueta
 * y un valor numérico. JasperReports puede leer sus campos a través de
 * los getters ({@code JRBeanCollectionDataSource}), por eso la clase sigue
 * la convención JavaBean: constructor vacío, getters y setters.
 * <p>
 * Los nombres de los campos del {@code .jrxml} deben coincidir exactamente
 * con los de esta clase: {@code etiqueta} y {@code valor}.
 */
public class DatoGraficaDTO {

    private String etiqueta;
    private double valor;

    /** Constructor vacío, necesario para JasperReports. */
    public DatoGraficaDTO() {
    }

    /**
     * Crea un dato de gráfica con su etiqueta y valor.
     *
     * @param etiqueta texto que identifica el dato
     * @param valor    valor numérico asociado a la etiqueta
     */
    public DatoGraficaDTO(String etiqueta, double valor) {
        this.etiqueta = etiqueta;
        this.valor = valor;
    }

    /** @return texto que identifica el dato */
    public String getEtiqueta() {
        return etiqueta;
    }

    /** @param etiqueta texto que identifica el dato */
    public void setEtiqueta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** @return valor numérico asociado a la etiqueta */
    public double getValor() {
        return valor;
    }

    /** @param valor valor numérico asociado a la etiqueta */
    public void setValor(double valor) {
        this.valor = valor;
    }

    @Override
    public String toString() {
        return "DatoGraficaDTO{etiqueta=" + etiqueta + ", valor=" + valor + '}';
    }
}