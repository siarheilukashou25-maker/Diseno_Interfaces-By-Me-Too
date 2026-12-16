package modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Collator;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import modelo.entidades.Usuario;
import modelo.entidades.Grupo;
import modelo.entidades.Compra;
import modelo.entidades.Producto;
import modelo.dto.GrupoGastoReporteDTO;
import modelo.dto.ResumenPerfilReporteDTO;
import modelo.dto.DatoGraficaDTO;
import java.time.LocalDateTime;
import modelo.dto.InformeGrupoReporteDTO;
import modelo.dto.MiembroGrupoReporteDTO;

/**
 * Estado y lógica de negocio de la aplicación.
 * <p>
 * Actualmente trabaja con datos literales de prueba para poder comprobar los
 * informes. Cuando exista persistencia, los datos se obtendrán mediante los DAO
 * o repositorios correspondientes.
 */
public class Modelo {

    // ---------------------------------------------------------------------
    // Datos literales de prueba
    // ---------------------------------------------------------------------
    private static final List<Usuario> USUARIOS = List.of(
            new Usuario("u1", "Siarhei", LocalDate.of(2026, 9, 1)),
            new Usuario("u2", "Pablo", LocalDate.of(2026, 9, 1)),
            new Usuario("u3", "Elías", LocalDate.of(2026, 9, 2)),
            new Usuario("u4", "Roberto", LocalDate.of(2026, 9, 3))
    );

    private static final List<Grupo> GRUPOS = List.of(
            new Grupo("g1", "Piso Triana", Map.of(
                    "u1", LocalDate.of(2026, 9, 5),
                    "u2", LocalDate.of(2026, 9, 5),
                    "u3", LocalDate.of(2026, 9, 6)), true),
            new Grupo("g2", "Viaje a Granada", Map.of(
                    "u1", LocalDate.of(2026, 10, 10),
                    "u4", LocalDate.of(2026, 10, 10)), true),
            new Grupo("g3", "Cena de clase", Map.of(
                    "u1", LocalDate.of(2026, 11, 20),
                    "u2", LocalDate.of(2026, 11, 20),
                    "u3", LocalDate.of(2026, 11, 21),
                    "u4", LocalDate.of(2026, 11, 22)), true),
            // u1 no pertenece a este grupo.
            new Grupo("g4", "Fútbol sala", Map.of(
                    "u2", LocalDate.of(2026, 9, 15),
                    "u3", LocalDate.of(2026, 9, 15)), true),
            new Grupo("g5", "Regalo de Navidad", Map.of(
                    "u1", LocalDate.of(2026, 12, 12),
                    "u4", LocalDate.of(2026, 12, 1)), true),
            // Grupo inactivo: sus gastos no cuentan para RN-03.
            new Grupo("g6", "Proyecto antiguo", Map.of(
                    "u1", LocalDate.of(2026, 10, 1)), false)
    );

    private static final List<Producto> PRODUCTOS = List.of(
            new Producto("p1", "Leche", "Alimentación"),
            new Producto("p2", "Compra semanal", "Alimentación"),
            new Producto("p3", "Productos de limpieza", "Limpieza"),
            new Producto("p4", "Billete de avión", "Transporte"),
            new Producto("p5", "Decoración", "Hogar"),
            new Producto("p6", "Cena", "Alimentación")
    );

    private static final List<Compra> COMPRAS = List.of(
            new Compra("c1", "g1", "u1", "p1", "Mercadona",
                    LocalDate.of(2026, 9, 10), new BigDecimal("45.30")),
            new Compra("c2", "g1", "u2", "p2", "Carrefour",
                    LocalDate.of(2026, 9, 18), new BigDecimal("32.15")),
            new Compra("c3", "g1", "u3", "p1", "Mercadona",
                    LocalDate.of(2026, 10, 2), new BigDecimal("27.80")),
            new Compra("c4", "g1", "u1", "p3", "Limpieza del piso",
                    LocalDate.of(2026, 10, 25), new BigDecimal("51.45")),
            new Compra("c5", "g1", "u2", "p1", "Barbacoa 10 de diciembre",
                    LocalDate.of(2026, 11, 30), new BigDecimal("19.99")),
            new Compra("c6", "g2", "u4", "p4", "Viaje",
                    LocalDate.of(2026, 10, 11), new BigDecimal("120.00")),
            new Compra("c7", "g2", "u1", "p5", "Decoración",
                    LocalDate.of(2026, 10, 12), new BigDecimal("64.50")),
            new Compra("c8", "g4", "u2", "p1", "Mercadona",
                    LocalDate.of(2026, 10, 1), new BigDecimal("40.00")),
            new Compra("c9", "g5", "u4", "p6", "Cena",
                    LocalDate.of(2026, 12, 2), new BigDecimal("35.00")),
            new Compra("c10", "g6", "u1", "p5", "Proyecto antiguo",
                    LocalDate.of(2026, 10, 5), new BigDecimal("90.00"))
    );
    private final Clock reloj;

    /**
     * Crea el modelo utilizando la fecha actual del sistema.
     */
    public Modelo() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Crea el modelo utilizando un reloj concreto.
     *
     * @param reloj reloj utilizado para obtener la fecha actual
     */
    public Modelo(Clock reloj) {
        this.reloj = Objects.requireNonNull(reloj, "reloj");
    }

    /**
     * Obtiene la fecha de registro de un usuario.
     *
     * @param idUsuario identificador del usuario
     * @return fecha de registro del usuario
     * @throws IllegalArgumentException si el usuario no existe
     */
    public LocalDate obtenerFechaRegistro(String idUsuario) {
        return buscarUsuario(idUsuario).getFechaRegistro();
    }

    // ---------------------------------------------------------------------
    // Informe Grupos y gastos (HU-001)
    // ---------------------------------------------------------------------
    /**
     * Obtiene los datos del informe Grupos y gastos.
     * <p>
     * Se incluyen los grupos a los que pertenece el usuario y las compras
     * realizadas dentro del rango de fechas indicado.
     *
     * @param idUsuario identificador del usuario
     * @param fechaDesde inicio del rango, incluido
     * @param fechaHasta final del rango, incluido
     * @return lista de grupos con sus importes personales y totales
     */
    public List<GrupoGastoReporteDTO> obtenerGruposGastos(String idUsuario,
            LocalDate fechaDesde, LocalDate fechaHasta) {

        Objects.requireNonNull(fechaDesde, "fechaDesde");
        Objects.requireNonNull(fechaHasta, "fechaHasta");

        Usuario usuario = buscarUsuario(idUsuario);
        validarRango(usuario, fechaDesde, fechaHasta);

        List<GrupoGastoReporteDTO> filas = new ArrayList<>();

        for (Grupo grupo : GRUPOS) {

            LocalDate fechaUnion = grupo.getMiembros().get(usuario.getId());

            if (fechaUnion == null || fechaUnion.isAfter(fechaHasta)) {
                continue;
            }

            BigDecimal gastoPersonal = BigDecimal.ZERO;
            BigDecimal gastoTotal = BigDecimal.ZERO;

            for (Compra compra : COMPRAS) {

                if (!compra.getIdGrupo().equals(grupo.getId())
                        || !dentroDelRango(compra.getFecha(), fechaDesde, fechaHasta)) {
                    continue;
                }

                gastoTotal = gastoTotal.add(compra.getImporte());

                if (compra.getIdPagador().equals(usuario.getId())) {
                    gastoPersonal = gastoPersonal.add(compra.getImporte());
                }
            }

            filas.add(new GrupoGastoReporteDTO(
                    grupo.getNombre(),
                    fechaUnion,
                    grupo.getMiembros().size(),
                    aEuros(gastoPersonal),
                    aEuros(gastoTotal)
            ));
        }

        Collator espanol = Collator.getInstance(Locale.forLanguageTag("es-ES"));

        filas.sort(Comparator.comparing(
                GrupoGastoReporteDTO::getNombreGrupo, espanol));

        return filas;
    }

    // ---------------------------------------------------------------------
    // Resumen del perfil (RN-03 y RN-05)
    // ---------------------------------------------------------------------
    /**
     * Calcula las métricas personales del usuario autenticado.
     * <p>
     * Se tienen en cuenta exclusivamente las compras realizadas por el usuario
     * en sus grupos activos.
     * <p>
     * Los empates en grupos y categorías se resuelven alfabéticamente.
     *
     * @param idUsuario identificador del usuario autenticado
     * @return resumen con las métricas económicas del usuario
     */
    public ResumenPerfilReporteDTO obtenerResumenPerfil(String idUsuario) {

        Usuario usuario = buscarUsuario(idUsuario);

        Map<String, Grupo> gruposActivos = obtenerGruposActivos(usuario);

        Map<String, BigDecimal> gastosPorGrupo = new HashMap<>();
        Map<String, BigDecimal> gastosPorCategoria = new HashMap<>();

        BigDecimal gastoTotal = BigDecimal.ZERO;
        BigDecimal gastoIndividualMayor = BigDecimal.ZERO;

        String conceptoGastoMayor = "Sin gastos";
        String nombreProductoMayor = null;

        // Recorremos exclusivamente las compras propias del usuario.
        for (Compra compra : COMPRAS) {

            if (!compra.getIdPagador().equals(usuario.getId())
                    || !gruposActivos.containsKey(compra.getIdGrupo())) {
                continue;
            }

            Producto producto = buscarProducto(compra.getIdProducto());
            Grupo grupo = gruposActivos.get(compra.getIdGrupo());

            BigDecimal importe = compra.getImporte();

            gastoTotal = gastoTotal.add(importe);

            // Acumulamos el gasto por grupo.
            sumarImporte(gastosPorGrupo, grupo.getNombre(), importe);

            // Acumulamos el gasto por categoría.
            sumarImporte(gastosPorCategoria, producto.getCategoria(), importe);

            // Buscamos el gasto individual más grande.
            if (importe.compareTo(gastoIndividualMayor) > 0
                    || (importe.compareTo(gastoIndividualMayor) == 0
                    && importe.compareTo(BigDecimal.ZERO) > 0
                    && compararNombres(producto.getNombre(), nombreProductoMayor) < 0)) {

                gastoIndividualMayor = importe;
                nombreProductoMayor = producto.getNombre();

                conceptoGastoMayor = producto.getNombre()
                        + " (" + grupo.getNombre() + ")";
            }
        }

        String nombreGrupoMayor = obtenerClaveMayor(gastosPorGrupo);
        String categoriaMayor = obtenerClaveMayor(gastosPorCategoria);

        BigDecimal importeGrupoMayor = obtenerImporteMayor(
                gastosPorGrupo, nombreGrupoMayor);

        BigDecimal importeCategoriaMayor = obtenerImporteMayor(
                gastosPorCategoria, categoriaMayor);

        if (nombreGrupoMayor == null) {
            nombreGrupoMayor = "Sin gastos";
        }

        if (categoriaMayor == null) {
            categoriaMayor = "Sin categoría";
        }

        return new ResumenPerfilReporteDTO(
                gruposActivos.size(),
                aEuros(gastoTotal),
                nombreGrupoMayor,
                aEuros(importeGrupoMayor),
                categoriaMayor,
                aEuros(importeCategoriaMayor),
                aEuros(gastoIndividualMayor),
                conceptoGastoMayor
        );
    }

    // ---------------------------------------------------------------------
    // Datos del gráfico circular (RN-04 y RN-05)
    // ---------------------------------------------------------------------
    /**
     * Obtiene los dos sectores del gráfico circular del perfil.
     * <p>
     * El primer sector representa el gasto del grupo con mayor importe. El
     * segundo representa el gasto del resto de grupos.
     * <p>
     * Si el gasto total es cero, devuelve una lista vacía para que la vista
     * muestre el aviso correspondiente.
     *
     * @param idUsuario identificador del usuario autenticado
     * @return datos de los sectores o lista vacía si no hay gastos
     */
    public List<DatoGraficaDTO> obtenerDatosGraficaPerfil(String idUsuario) {

        ResumenPerfilReporteDTO resumen = obtenerResumenPerfil(idUsuario);

        BigDecimal gastoTotal = resumen.getGastoTotalAcumulado();
        BigDecimal gastoGrupoMayor = resumen.getImporteGrupoMayorGasto();

        List<DatoGraficaDTO> datos = new ArrayList<>();

        if (gastoTotal.compareTo(BigDecimal.ZERO) == 0) {
            return datos;
        }

        BigDecimal restoGrupos = gastoTotal.subtract(gastoGrupoMayor);

        datos.add(new DatoGraficaDTO(
                "Grupo con mayor gasto",
                gastoGrupoMayor.doubleValue()
        ));

        datos.add(new DatoGraficaDTO(
                "Resto de grupos",
                restoGrupos.doubleValue()
        ));

        return datos;
    }

    /**
     * Obtiene los datos del informe de gastos de un grupo.
     *
     * Calcula el gasto total del grupo, el gasto personal del usuario, la
     * compra con mayor gasto, la categoría con mayor gasto y el miembro que más
     * ha pagado.
     *
     * @param idGrupo identificador del grupo seleccionado
     * @param idUsuario identificador del usuario autenticado
     * @return DTO con toda la información del informe
     */
    public InformeGrupoReporteDTO obtenerInformeGrupo(
            String idGrupo, String idUsuario) {

        Usuario usuario = buscarUsuario(idUsuario);
        Grupo grupo = buscarGrupo(idGrupo);

        if (!grupo.isActivo()) {
            throw new IllegalArgumentException(
                    "El grupo seleccionado no está activo");
        }

        if (!grupo.getMiembros().containsKey(idUsuario)) {
            throw new IllegalArgumentException(
                    "El usuario no pertenece a este grupo");
        }

        // Acumuladores económicos.
        BigDecimal gastoTotal = BigDecimal.ZERO;
        BigDecimal gastoPersonal = BigDecimal.ZERO;

        Map<String, BigDecimal> gastosPorCompra = new HashMap<>();
        Map<String, BigDecimal> gastosPorCategoria = new HashMap<>();
        Map<String, BigDecimal> gastosPorMiembro = new HashMap<>();

        // Inicializamos a cero el gasto de todos los miembros.
        List<MiembroGrupoReporteDTO> miembros = new ArrayList<>();

        for (Map.Entry<String, LocalDate> entrada
                : grupo.getMiembros().entrySet()) {

            String idMiembro = entrada.getKey();
            Usuario miembro = buscarUsuario(idMiembro);

            gastosPorMiembro.put(idMiembro, BigDecimal.ZERO);

            miembros.add(new MiembroGrupoReporteDTO(
                    miembro.getNombre(),
                    entrada.getValue(),
                    BigDecimal.ZERO
            ));
        }

        // Recorremos las compras del grupo.
        for (Compra compra : COMPRAS) {

            if (!compra.getIdGrupo().equals(idGrupo)) {
                continue;
            }

            BigDecimal importe = compra.getImporte();

            // Gasto total del grupo.
            gastoTotal = gastoTotal.add(importe);

            // Gasto personal del usuario autenticado.
            if (compra.getIdPagador().equals(idUsuario)) {
                gastoPersonal = gastoPersonal.add(importe);
            }

            // Nombre de compra.
            String nombreCompra = compra.getNombreCompra();

            if (nombreCompra == null || nombreCompra.isBlank()) {
                nombreCompra = "Sin nombre";
            }

            sumarImporte(gastosPorCompra, nombreCompra, importe);

            // Categoría del producto.
            Producto producto = buscarProducto(compra.getIdProducto());

            sumarImporte(
                    gastosPorCategoria,
                    producto.getCategoria(),
                    importe
            );

            // Gasto acumulado del miembro que ha pagado.
            sumarImporte(
                    gastosPorMiembro,
                    compra.getIdPagador(),
                    importe
            );
        }

        // Actualizamos el gasto acumulado de cada miembro.
        for (MiembroGrupoReporteDTO miembro : miembros) {

            for (Map.Entry<String, LocalDate> entrada
                    : grupo.getMiembros().entrySet()) {

                Usuario usuarioMiembro = buscarUsuario(entrada.getKey());

                if (usuarioMiembro.getNombre().equals(
                        miembro.getNombreUsuario())) {

                    miembro.setGastoAcumulado(
                            aEuros(gastosPorMiembro.get(entrada.getKey()))
                    );

                    break;
                }
            }
        }

        // Obtenemos los máximos.
        String compraMayor = obtenerClaveMayor(gastosPorCompra);
        String categoriaMayor = obtenerClaveMayor(gastosPorCategoria);

        String idMiembroMayor = null;
        BigDecimal importeMiembroMayor = BigDecimal.ZERO;

        for (Map.Entry<String, BigDecimal> entrada
                : gastosPorMiembro.entrySet()) {

            int comparacion = entrada.getValue().compareTo(
                    importeMiembroMayor);

            if (comparacion > 0) {
                idMiembroMayor = entrada.getKey();
                importeMiembroMayor = entrada.getValue();

            } else if (comparacion == 0
                    && importeMiembroMayor.compareTo(BigDecimal.ZERO) > 0) {

                String nombreActual = buscarUsuario(idMiembroMayor).getNombre();
                String nombreNuevo = buscarUsuario(entrada.getKey()).getNombre();

                if (compararNombres(nombreNuevo, nombreActual) < 0) {
                    idMiembroMayor = entrada.getKey();
                }
            }
        }

        String nombreMiembroMayor = "Sin datos";

        if (idMiembroMayor != null) {
            nombreMiembroMayor = buscarUsuario(idMiembroMayor).getNombre();
        }

        if (compraMayor == null) {
            compraMayor = "Sin datos";
        }

        if (categoriaMayor == null) {
            categoriaMayor = "Sin datos";
        }

        BigDecimal importeCompraMayor = obtenerImporteMayor(
                gastosPorCompra, compraMayor);

        BigDecimal importeCategoriaMayor = obtenerImporteMayor(
                gastosPorCategoria, categoriaMayor);

        // Datos del gráfico: gasto personal frente al resto.
        List<DatoGraficaDTO> datosGrafica = new ArrayList<>();

        BigDecimal restoGrupo = gastoTotal.subtract(gastoPersonal);

        if (gastoTotal.compareTo(BigDecimal.ZERO) > 0) {

            datosGrafica.add(new DatoGraficaDTO(
                    "Mi gasto",
                    gastoPersonal.doubleValue()
            ));

            datosGrafica.add(new DatoGraficaDTO(
                    "Resto del grupo",
                    restoGrupo.doubleValue()
            ));
        }

        return new InformeGrupoReporteDTO(
                grupo.getNombre(),
                null,
                null,
                usuario.getNombre(),
                LocalDateTime.now(reloj),
                miembros,
                aEuros(gastoTotal),
                aEuros(gastoPersonal),
                compraMayor,
                aEuros(importeCompraMayor),
                categoriaMayor,
                aEuros(importeCategoriaMayor),
                nombreMiembroMayor,
                aEuros(importeMiembroMayor),
                datosGrafica
        );
    }

    // ---------------------------------------------------------------------
    // Métodos auxiliares
    // ---------------------------------------------------------------------
    /**
     * Obtiene los grupos activos a los que pertenece el usuario.
     *
     * @param usuario usuario cuyos grupos se consultan
     * @return mapa de grupos activos, identificados por su ID
     */
    /**
     * Busca un grupo por su identificador.
     *
     * @param idGrupo identificador del grupo
     * @return grupo encontrado
     * @throws IllegalArgumentException si no existe
     */
    private static Grupo buscarGrupo(String idGrupo) {

        for (Grupo grupo : GRUPOS) {
            if (grupo.getId().equals(idGrupo)) {
                return grupo;
            }
        }

        throw new IllegalArgumentException(
                "Grupo no encontrado: " + idGrupo);
    }

    private Map<String, Grupo> obtenerGruposActivos(Usuario usuario) {

        Map<String, Grupo> gruposActivos = new HashMap<>();

        LocalDate hoy = LocalDate.now(reloj);

        for (Grupo grupo : GRUPOS) {

            LocalDate fechaUnion = grupo.getMiembros().get(usuario.getId());

            if (grupo.isActivo() && fechaUnion != null
                    && !fechaUnion.isAfter(hoy)) {

                gruposActivos.put(grupo.getId(), grupo);
            }
        }

        return gruposActivos;
    }

    /**
     * Suma un importe al acumulado de una clave.
     *
     * @param mapa mapa de importes acumulados
     * @param clave nombre del grupo o categoría
     * @param importe importe que se añade
     */
    private void sumarImporte(Map<String, BigDecimal> mapa,
            String clave, BigDecimal importe) {

        BigDecimal acumulado = mapa.getOrDefault(clave, BigDecimal.ZERO);

        mapa.put(clave, acumulado.add(importe));
    }

    /**
     * Obtiene la clave con el importe más alto.
     * <p>
     * En caso de empate, selecciona la primera alfabéticamente.
     *
     * @param mapa importes agrupados por nombre
     * @return nombre con mayor importe o null si el mapa está vacío
     */
    private String obtenerClaveMayor(Map<String, BigDecimal> mapa) {

        String nombreMayor = null;
        BigDecimal importeMayor = BigDecimal.ZERO;

        for (Map.Entry<String, BigDecimal> entrada : mapa.entrySet()) {

            int comparacion = entrada.getValue().compareTo(importeMayor);

            if (comparacion > 0
                    || (comparacion == 0 && nombreMayor != null
                    && compararNombres(entrada.getKey(), nombreMayor) < 0)) {

                nombreMayor = entrada.getKey();
                importeMayor = entrada.getValue();
            }
        }

        return nombreMayor;
    }

    /**
     * Obtiene el importe asociado a una clave.
     *
     * @param mapa mapa de importes
     * @param clave clave que se consulta
     * @return importe asociado o cero si no existe
     */
    private BigDecimal obtenerImporteMayor(Map<String, BigDecimal> mapa,
            String clave) {

        if (clave == null) {
            return BigDecimal.ZERO;
        }

        return mapa.getOrDefault(clave, BigDecimal.ZERO);
    }

    /**
     * Compara dos nombres siguiendo el orden alfabético español.
     *
     * @param nombre1 primer nombre
     * @param nombre2 segundo nombre
     * @return resultado de la comparación
     */
    private int compararNombres(String nombre1, String nombre2) {

        Collator espanol = Collator.getInstance(Locale.forLanguageTag("es-ES"));

        if (nombre1 == null) {
            return 1;
        }

        if (nombre2 == null) {
            return -1;
        }

        return espanol.compare(nombre1, nombre2);
    }

    /**
     * Busca un usuario por su identificador.
     *
     * @param idUsuario identificador del usuario
     * @return usuario encontrado
     * @throws IllegalArgumentException si no existe
     */
    private static Usuario buscarUsuario(String idUsuario) {

        for (Usuario usuario : USUARIOS) {
            if (usuario.getId().equals(idUsuario)) {
                return usuario;
            }
        }

        throw new IllegalArgumentException(
                "Usuario no encontrado: " + idUsuario);
    }

    /**
     * Busca un producto por su identificador.
     *
     * @param idProducto identificador del producto
     * @return producto encontrado
     * @throws IllegalArgumentException si no existe
     */
    private static Producto buscarProducto(String idProducto) {

        for (Producto producto : PRODUCTOS) {
            if (producto.getId().equals(idProducto)) {
                return producto;
            }
        }

        throw new IllegalArgumentException(
                "Producto no encontrado: " + idProducto);
    }

    /**
     * Comprueba si una fecha está dentro de un rango, ambos extremos incluidos.
     */
    private static boolean dentroDelRango(LocalDate fecha,
            LocalDate desde, LocalDate hasta) {

        return !fecha.isBefore(desde) && !fecha.isAfter(hasta);
    }

    /**
     * Valida el rango de fechas del informe.
     */
    private void validarRango(Usuario usuario,
            LocalDate fechaDesde, LocalDate fechaHasta) {

        if (fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException(
                    "RN-02: la fecha desde es posterior a la fecha hasta");
        }

        if (fechaDesde.isBefore(usuario.getFechaRegistro())) {
            throw new IllegalArgumentException(
                    "RN-03: la fecha desde es anterior al registro del usuario");
        }

        LocalDate hoy = LocalDate.now(reloj);

        if (fechaHasta.isAfter(hoy)) {
            throw new IllegalArgumentException(
                    "RN-03: la fecha hasta es posterior a hoy");
        }
    }

    /**
     * Redondea un importe a dos decimales.
     *
     * @param importe importe que se redondea
     * @return importe en euros con dos decimales
     */
    private static BigDecimal aEuros(BigDecimal importe) {
        return importe.setScale(2, RoundingMode.HALF_UP);
    }
}
