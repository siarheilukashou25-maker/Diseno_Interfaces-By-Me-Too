package modelo.entidades;

public class Establecimiento {

    private String idEstablecimiento;
    private String nombre;

    public Establecimiento() {
    }

    public Establecimiento(String idEstablecimiento, String nombre) {
        this.idEstablecimiento = idEstablecimiento;
        this.nombre = nombre;
    }

    public String getIdEstablecimiento() {
        return idEstablecimiento;
    }

    public void setIdEstablecimiento(String idEstablecimiento) {
        this.idEstablecimiento = idEstablecimiento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}