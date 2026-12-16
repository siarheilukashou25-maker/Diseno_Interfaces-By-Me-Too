package modelo.entidades;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa una compra o gasto realizado dentro de un grupo.
 * <p>
 * Almacena el grupo donde se ha realizado la compra, el usuario que ha pagado,
 * el producto asociado, la fecha y el importe.
 */
public class Compra {

    private String id;
    private String idGrupo;
    private String idPagador;
    private String idProducto;
    private LocalDate fecha;
    private BigDecimal importe;
    private String nombreCompra;

    /**
     * Crea una compra con todos sus datos.
     *
     * @param id identificador de la compra
     * @param idGrupo identificador del grupo donde se realiza
     * @param idPagador identificador del usuario que paga
     * @param idProducto identificador del producto comprado
     * @param fecha fecha en la que se realiza la compra
     * @param importe importe total de la compra, en euros
     */
    public Compra(String id, String idGrupo, String idPagador,
            String idProducto, LocalDate fecha, BigDecimal importe) {
        this(id, idGrupo, idPagador, idProducto, null, fecha, importe);
    }
        /**
     * Crea una compra con todos sus datos.
     *
     * @param id identificador de la compra
     * @param idGrupo identificador del grupo donde se realiza
     * @param idPagador identificador del usuario que paga
     * @param idProducto identificador del producto comprado
     * @param fecha fecha en la que se realiza la compra
     * @param importe importe total de la compra, en euros
     * @param nombreCompra nombre de la compra
     */

    public Compra(String id, String idGrupo, String idPagador,
            String idProducto, String nombreCompra,
            LocalDate fecha, BigDecimal importe) {
        this.id = id;
        this.idGrupo = idGrupo;
        this.idPagador = idPagador;
        this.idProducto = idProducto;
        this.nombreCompra = nombreCompra;
        this.fecha = fecha;
        this.importe = importe;
    }

    /**
     * @return nombre de la compra
     */
    public String getNombreCompra() {
        return nombreCompra;
    }

    /**
     * @param nombreCompra nombre de la compra
     */
    public void setNombreCompra(String nombreCompra) {
        this.nombreCompra = nombreCompra;
    }

    /**
     * @return identificador de la compra
     */
    public String getId() {
        return id;
    }

    /**
     * @param id identificador de la compra
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * @return identificador del grupo
     */
    public String getIdGrupo() {
        return idGrupo;
    }

    /**
     * @param idGrupo identificador del grupo
     */
    public void setIdGrupo(String idGrupo) {
        this.idGrupo = idGrupo;
    }

    /**
     * @return identificador del usuario que ha pagado
     */
    public String getIdPagador() {
        return idPagador;
    }

    /**
     * @param idPagador identificador del usuario que ha pagado
     */
    public void setIdPagador(String idPagador) {
        this.idPagador = idPagador;
    }

    /**
     * @return identificador del producto
     */
    public String getIdProducto() {
        return idProducto;
    }

    /**
     * @param idProducto identificador del producto
     */
    public void setIdProducto(String idProducto) {
        this.idProducto = idProducto;
    }

    /**
     * @return fecha de la compra
     */
    public LocalDate getFecha() {
        return fecha;
    }

    /**
     * @param fecha fecha de la compra
     */
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    /**
     * @return importe de la compra, en euros
     */
    public BigDecimal getImporte() {
        return importe;
    }

    /**
     * @param importe importe de la compra, en euros
     */
    public void setImporte(BigDecimal importe) {
        this.importe = importe;
    }

    @Override
    public String toString() {
        return "Compra{id=" + id + ", idGrupo=" + idGrupo
                + ", idPagador=" + idPagador + ", idProducto=" + idProducto
                + ", nombreCompra=" + nombreCompra
                + ", fecha=" + fecha + ", importe=" + importe + '}';
    }
}
