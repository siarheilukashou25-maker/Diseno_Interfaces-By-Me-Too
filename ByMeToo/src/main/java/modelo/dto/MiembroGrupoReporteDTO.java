
package modelo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MiembroGrupoReporteDTO {

    private String nombreUsuario;
    private LocalDate fechaIncorporacion;
    private BigDecimal gastoAcumulado;

    public MiembroGrupoReporteDTO() {
        this.gastoAcumulado = BigDecimal.ZERO;
    }

    public MiembroGrupoReporteDTO(String nombreUsuario,
            LocalDate fechaIncorporacion, BigDecimal gastoAcumulado) {
        this.nombreUsuario = nombreUsuario;
        this.fechaIncorporacion = fechaIncorporacion;
        this.gastoAcumulado = gastoAcumulado != null
                ? gastoAcumulado : BigDecimal.ZERO;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public LocalDate getFechaIncorporacion() {
        return fechaIncorporacion;
    }

    public void setFechaIncorporacion(LocalDate fechaIncorporacion) {
        this.fechaIncorporacion = fechaIncorporacion;
    }

    public BigDecimal getGastoAcumulado() {
        return gastoAcumulado;
    }

    public void setGastoAcumulado(BigDecimal gastoAcumulado) {
        this.gastoAcumulado = gastoAcumulado != null
                ? gastoAcumulado : BigDecimal.ZERO;
    }
}
