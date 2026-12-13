package modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Collator;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import modelo.dto.GrupoGastoReporteDTO;

/**
 * Estado de la aplicación.
 * <p>
 * Todavía no hay base de datos: para poder probar los informes (tarea 3.1.2)
 * el modelo trabaja con <b>datos literales</b> definidos en esta clase.
 * Cuando exista la persistencia real, solo habrá que sustituir las listas
 * {@code USUARIOS}, {@code GRUPOS} y {@code COMPRAS}; el cálculo del informe
 * no cambia.
 */
public class Modelo {

    /** Usuario de la aplicación con su fecha de registro (límite inferior de RN-03). */
    private record Usuario(String id, String nombre, LocalDate fechaRegistro) { }

    /** Grupo con sus miembros y la fecha en que se unió cada uno (id de usuario → fecha). */
    private record Grupo(String id, String nombre, Map<String, LocalDate> miembros) { }

    /** Compra (ticket) registrada en un grupo por un miembro. */
    private record Compra(String idGrupo, String idPagador, LocalDate fecha, BigDecimal importe) { }

    // ---------------------------------------------------------------------
    // Datos literales de prueba
    // ---------------------------------------------------------------------

    private static final List<Usuario> USUARIOS = List.of(
            new Usuario("u1", "Siarhei", LocalDate.of(2026, 9, 1)),
            new Usuario("u2", "Pablo", LocalDate.of(2026, 9, 1)),
            new Usuario("u3", "Elías", LocalDate.of(2026, 9, 2)),
            new Usuario("u4", "Roberto", LocalDate.of(2026, 9, 3)));

    private static final List<Grupo> GRUPOS = List.of(
            // Grupo con gastos del usuario y de otros miembros
            new Grupo("g1", "Piso Triana", Map.of(
                    "u1", LocalDate.of(2026, 9, 5),
                    "u2", LocalDate.of(2026, 9, 5),
                    "u3", LocalDate.of(2026, 9, 6))),
            // Grupo de dos miembros
            new Grupo("g2", "Viaje a Granada", Map.of(
                    "u1", LocalDate.of(2026, 10, 10),
                    "u4", LocalDate.of(2026, 10, 10))),
            // RN-05: grupo sin gastos, debe aparecer con 0,00 €
            new Grupo("g3", "Cena de clase", Map.of(
                    "u1", LocalDate.of(2026, 11, 20),
                    "u2", LocalDate.of(2026, 11, 20),
                    "u3", LocalDate.of(2026, 11, 21),
                    "u4", LocalDate.of(2026, 11, 22))),
            // RN-01: el usuario u1 no es miembro, nunca debe aparecer en su informe
            new Grupo("g4", "Fútbol sala", Map.of(
                    "u2", LocalDate.of(2026, 9, 15),
                    "u3", LocalDate.of(2026, 9, 15))),
            // RN-05: u1 se une el 12/12; se excluye si "Fecha hasta" es anterior
            new Grupo("g5", "Regalo de Navidad", Map.of(
                    "u1", LocalDate.of(2026, 12, 12),
                    "u4", LocalDate.of(2026, 12, 1))));

    private static final List<Compra> COMPRAS = List.of(
            new Compra("g1", "u1", LocalDate.of(2026, 9, 10), new BigDecimal("45.30")),
            new Compra("g1", "u2", LocalDate.of(2026, 9, 18), new BigDecimal("32.15")),
            new Compra("g1", "u3", LocalDate.of(2026, 10, 2), new BigDecimal("27.80")),
            new Compra("g1", "u1", LocalDate.of(2026, 10, 25), new BigDecimal("51.45")),
            new Compra("g1", "u2", LocalDate.of(2026, 11, 30), new BigDecimal("19.99")),
            new Compra("g2", "u4", LocalDate.of(2026, 10, 11), new BigDecimal("120.00")),
            new Compra("g2", "u1", LocalDate.of(2026, 10, 12), new BigDecimal("64.50")),
            new Compra("g4", "u2", LocalDate.of(2026, 10, 1), new BigDecimal("40.00")),
            new Compra("g5", "u4", LocalDate.of(2026, 12, 2), new BigDecimal("35.00")));

    private final Clock reloj;

    /** Crea el modelo usando la fecha actual del sistema. */
    public Modelo() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Crea el modelo con un reloj concreto. Sirve para las pruebas, para que
     * "hoy" (límite superior de RN-03) sea siempre la misma fecha.
     *
     * @param reloj reloj que se usa para obtener la fecha actual
     */
    public Modelo(Clock reloj) {
        this.reloj = Objects.requireNonNull(reloj, "reloj");
    }

    /**
     * Fecha de registro del usuario: límite inferior del selector de fechas (RN-03).
     *
     * @param idUsuario identificador del usuario
     * @return fecha de alta del usuario en la plataforma
     * @throws IllegalArgumentException si el usuario no existe
     */
    public LocalDate obtenerFechaRegistro(String idUsuario) {
        return buscarUsuario(idUsuario).fechaRegistro();
    }

    /**
     * Datos del informe "Grupos y gastos" (HU-001, tarea 3.1.2).
     * <p>
     * Reglas de negocio aplicadas:
     * <ul>
     *   <li><b>RN-01</b>: solo los grupos de los que el usuario es miembro.</li>
     *   <li><b>RN-02</b>: {@code fechaDesde} no puede ser posterior a {@code fechaHasta}.</li>
     *   <li><b>RN-03</b>: el rango debe estar entre la fecha de registro del usuario y hoy.</li>
     *   <li><b>RN-04</b>: solo se suman las compras con fecha dentro de
     *       {@code [fechaDesde, fechaHasta]} (ambos extremos incluidos).</li>
     *   <li><b>RN-05</b>: los grupos sin compras en el rango aparecen con 0,00 €,
     *       salvo si el usuario se unió después de {@code fechaHasta}.</li>
     *   <li><b>RN-06</b>: importes en euros con dos decimales.</li>
     * </ul>
     * El resultado se devuelve ordenado alfabéticamente por nombre de grupo
     * (orden por defecto del informe).
     *
     * @param idUsuario  identificador del usuario autenticado
     * @param fechaDesde inicio del rango (incluido)
     * @param fechaHasta fin del rango (incluido)
     * @return una fila por grupo; lista vacía si no hay grupos en el rango
     * @throws IllegalArgumentException si el usuario no existe o el rango no cumple RN-02 / RN-03
     */
    public List<GrupoGastoReporteDTO> obtenerGruposGastos(String idUsuario,
            LocalDate fechaDesde, LocalDate fechaHasta) {
        Objects.requireNonNull(fechaDesde, "fechaDesde");
        Objects.requireNonNull(fechaHasta, "fechaHasta");
        Usuario usuario = buscarUsuario(idUsuario);
        validarRango(usuario, fechaDesde, fechaHasta);

        List<GrupoGastoReporteDTO> filas = new ArrayList<>();
        for (Grupo grupo : GRUPOS) {
            LocalDate fechaUnion = grupo.miembros().get(usuario.id());
            if (fechaUnion == null || fechaUnion.isAfter(fechaHasta)) {
                continue; // RN-01 y excepción de RN-05
            }

            BigDecimal gastoPersonal = BigDecimal.ZERO;
            BigDecimal gastoTotal = BigDecimal.ZERO;
            for (Compra compra : COMPRAS) {
                if (!compra.idGrupo().equals(grupo.id()) || !dentroDelRango(compra.fecha(), fechaDesde, fechaHasta)) {
                    continue; // RN-04
                }
                gastoTotal = gastoTotal.add(compra.importe());
                if (compra.idPagador().equals(usuario.id())) {
                    gastoPersonal = gastoPersonal.add(compra.importe());
                }
            }

            filas.add(new GrupoGastoReporteDTO(grupo.nombre(), fechaUnion, grupo.miembros().size(),
                    aEuros(gastoPersonal), aEuros(gastoTotal)));
        }

        Collator espanol = Collator.getInstance(Locale.of("es", "ES"));
        filas.sort(Comparator.comparing(GrupoGastoReporteDTO::getNombreGrupo, espanol));
        return filas;
    }

    private void validarRango(Usuario usuario, LocalDate fechaDesde, LocalDate fechaHasta) {
        if (fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException("RN-02: la fecha desde (" + fechaDesde
                    + ") es posterior a la fecha hasta (" + fechaHasta + ")");
        }
        if (fechaDesde.isBefore(usuario.fechaRegistro())) {
            throw new IllegalArgumentException("RN-03: la fecha desde (" + fechaDesde
                    + ") es anterior a la fecha de registro (" + usuario.fechaRegistro() + ")");
        }
        LocalDate hoy = LocalDate.now(reloj);
        if (fechaHasta.isAfter(hoy)) {
            throw new IllegalArgumentException("RN-03: la fecha hasta (" + fechaHasta
                    + ") es posterior a hoy (" + hoy + ")");
        }
    }

    private static boolean dentroDelRango(LocalDate fecha, LocalDate desde, LocalDate hasta) {
        return !fecha.isBefore(desde) && !fecha.isAfter(hasta);
    }

    private static BigDecimal aEuros(BigDecimal importe) {
        return importe.setScale(2, RoundingMode.HALF_UP);
    }

    private static Usuario buscarUsuario(String idUsuario) {
        return USUARIOS.stream()
                .filter(u -> u.id().equals(idUsuario))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + idUsuario));
    }
}
