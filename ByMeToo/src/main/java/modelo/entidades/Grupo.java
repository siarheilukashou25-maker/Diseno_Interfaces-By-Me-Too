
package modelo.entidades;

import java.time.LocalDate;
import java.util.Map;

/**
 * Representa un grupo de usuarios de la aplicación.
 * <p>
 * Almacena el identificador, nombre, miembros del grupo y su estado.
 * La fecha de incorporación de cada miembro se almacena junto a su
 * identificador de usuario.
 */
public class Grupo {

    private String id;
    private String nombre;
    private Map<String, LocalDate> miembros;
    private boolean activo;

    /**
     * Crea un grupo con todos sus datos.
     *
     * @param id identificador del grupo
     * @param nombre nombre del grupo
     * @param miembros usuarios pertenecientes al grupo y sus fechas de unión
     * @param activo indica si el grupo está activo
     */
    public Grupo(String id, String nombre, Map<String, LocalDate> miembros,
            boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.miembros = miembros;
        this.activo = activo;
    }

    /** @return identificador del grupo */
    public String getId() {
        return id;
    }

    /** @param id identificador del grupo */
    public void setId(String id) {
        this.id = id;
    }

    /** @return nombre del grupo */
    public String getNombre() {
        return nombre;
    }

    /** @param nombre nombre del grupo */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** @return usuarios del grupo y sus fechas de incorporación */
    public Map<String, LocalDate> getMiembros() {
        return miembros;
    }

    /** @param miembros usuarios del grupo y sus fechas de incorporación */
    public void setMiembros(Map<String, LocalDate> miembros) {
        this.miembros = miembros;
    }

    /** @return true si el grupo está activo */
    public boolean isActivo() {
        return activo;
    }

    /** @param activo estado del grupo */
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "Grupo{id=" + id + ", nombre=" + nombre
                + ", miembros=" + miembros + ", activo=" + activo + '}';
    }
}
