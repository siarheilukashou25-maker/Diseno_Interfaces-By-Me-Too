
package modelo.entidades;

import java.time.LocalDate;

/**
 * Representa a un usuario registrado en la aplicación.
 * <p>
 * Almacena los datos básicos del usuario, incluyendo su identificador,
 * nombre y fecha de registro.
 */
public class Usuario {

    private String id;
    private String nombre;
    private LocalDate fechaRegistro;

    /**
     * Crea un usuario con sus datos básicos.
     *
     * @param id identificador del usuario
     * @param nombre nombre del usuario
     * @param fechaRegistro fecha de registro en la aplicación
     */
    public Usuario(String id, String nombre, LocalDate fechaRegistro) {
        this.id = id;
        this.nombre = nombre;
        this.fechaRegistro = fechaRegistro;
    }

    /** @return identificador del usuario */
    public String getId() {
        return id;
    }

    /** @param id identificador del usuario */
    public void setId(String id) {
        this.id = id;
    }

    /** @return nombre del usuario */
    public String getNombre() {
        return nombre;
    }

    /** @param nombre nombre del usuario */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** @return fecha de registro del usuario */
    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    /** @param fechaRegistro fecha de registro del usuario */
    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public String toString() {
        return "Usuario{id=" + id + ", nombre=" + nombre
                + ", fechaRegistro=" + fechaRegistro + '}';
    }
}
