
package modelo.entidades;

/**
 * Representa un producto registrado en la aplicación.
 * <p>
 * Almacena la información básica del producto y su categoría,
 * utilizada para clasificar los gastos de los usuarios.
 */
public class Producto {

    private String id;
    private String nombre;
    private String categoria;

    /**
     * Crea un producto con sus datos.
     *
     * @param id identificador del producto
     * @param nombre nombre del producto
     * @param categoria categoría a la que pertenece el producto
     */
    public Producto(String id, String nombre, String categoria) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
    }

    /** @return identificador del producto */
    public String getId() {
        return id;
    }

    /** @param id identificador del producto */
    public void setId(String id) {
        this.id = id;
    }

    /** @return nombre del producto */
    public String getNombre() {
        return nombre;
    }

    /** @param nombre nombre del producto */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** @return categoría del producto */
    public String getCategoria() {
        return categoria;
    }

    /** @param categoria categoría del producto */
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    @Override
    public String toString() {
        return "Producto{id=" + id + ", nombre=" + nombre
                + ", categoria=" + categoria + '}';
    }
}
