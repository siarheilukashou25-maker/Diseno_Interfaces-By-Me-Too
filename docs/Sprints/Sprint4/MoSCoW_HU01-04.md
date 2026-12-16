# Priorización MoSCoW de Historias de Usuario — By Me Too! (Sprint 4)

---

## 1. Tabla MoSCoW de las HU

| Prioridad MoSCoW | ID / Elemento | Descripción resumida | Actores implicados | Dependencias | Justificación |
| :--- | :--- | :--- | :---: | :---: | :--- |
| **Must Have** *(Debe tener)* | **HU-001** | Generación, previsualización modal (`JRViewer`) y exportación a PDF del **Informe de Grupos y Gastos** filtrado por rango de fechas. | `USR-02`, `USR-03`, `USR-04`, `USR-05` | — | Es la historia base del sprint: construye la infraestructura común de informes (`ServicioInformes`, `DialogoVisorInforme`, `SwingWorker` y exportación PDF) sobre la que se apoyan el resto de HU. |
| **Must Have** *(Debe tener)* | **HU-003** | Generación, previsualización y exportación a PDF del **Informe Resumen de Perfil de Usuario** (sin contraseña), con 5 métricas personales, avatar con *fallback* y gráfica circular (`Pie Chart`). | `USR-02`, `USR-03`, `USR-04`, `USR-05` | Infraestructura base de `HU-001` | Es el único informe disponible para cualquier usuario registrado, incluso si todavía no pertenece a ningún grupo, e introduce el componente `<pieChart>` y el tratamiento de imágenes en JasperReports. |
| **Must Have** *(Debe tener)* | **HU-004** | Generación, previsualización y exportación a PDF del **Informe de Actividad y Gastos de Grupo**, con tabla de miembros, 5 indicadores de consumo y gráfica circular comparativa (gasto personal vs. resto). | `USR-03`, `USR-04`, `USR-05` | Infraestructura de `HU-001` y `DatoGraficaDTO` de `HU-003` | Cubre el núcleo funcional de *By Me Too!* (análisis del reparto económico compartido) y completa los tres informes principales previstos en el sprint. |
| **Should Have** *(Debería tener)* | **HU-002** | **Ordenación dinámica** en tiempo real del Informe de Grupos y Gastos desde el propio visor (alfabético A–Z, mayor gasto personal y menor gasto personal). | `USR-02`, `USR-03`, `USR-04`, `USR-05` | `HU-001` | Aporta un gran valor de usabilidad y facilita el análisis financiero, pero `HU-001` ya es completamente funcional y entregable sin el selector de ordenación. |
| **Could Have** *(Podría tener)* | **Mejoras opcionales de informes** *(T-03 de HU-002 / RF-23 e impresión SYS-03)* | Mostrar el criterio de orden aplicado en la cabecera del PDF (`$P{CRITERIO_ORDEN}`) y validar formalmente la impresión física desde `JRViewer`. | `USR-02`, `USR-03`, `USR-04`, `USR-05` | `HU-001`, `HU-002` | Marcado explícitamente como opcional y prioridad **Baja** en `HU-002` (`T-03`) y `RF-23`, y como capacidad secundaria del visor (`SYS-03`). Se aborda si sobra tiempo tras cerrar las HU principales. |
| **Won't Have** *(No en este sprint)* | **Alcance fuera del Sprint 4** | Sustitución de los datos de prueba de `Modelo` por base de datos real (`SYS-01`), exportación a otros formatos (Excel/CSV), filtros por fecha en `HU-003`/`HU-004` o paneles de administración/moderación. | — | — | La documentación del sprint establece que se trabaja con los datos en memoria de `Modelo`, solo se exporta a PDF y no existen perfiles de administración del sistema ni moderación. |

---

## 2. Orden recomendado de ejecución en el Sprint 4

1. **HU-001** *(Must)* — Levanta la arquitectura completa de JasperReports, `ServicioInformes` y `DialogoVisorInforme`.
2. **HU-003** *(Must)* — Reutiliza el visor, añade el manejo de imágenes y crea `DatoGraficaDTO` para gráficos circulares.
3. **HU-004** *(Must)* — Reutiliza `DatoGraficaDTO` y el visor, añadiendo la tabla de miembros en la banda *Detail*.
4. **HU-002** *(Should)* — Añade el `JComboBox` de ordenación sobre `HU-001` y su recarga con `SwingWorker`.
5. **Opcionales** *(Could)* — Parámetro `$P{CRITERIO_ORDEN}` en cabecera y pruebas de impresión (`SYS-03`).

