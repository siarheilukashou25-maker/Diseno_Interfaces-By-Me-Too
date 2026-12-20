# Memoria del Sprint 4 — By Me Too!
## Módulo: Diseño de Interfaces (DI)

> **Memoria del trabajo realizado durante el Sprint 4.**  
> En este Sprint se ha trabajado en la funcionalidad de informes de la aplicación. La planificación contempla tres informes diferentes, pero las tareas técnicas se han organizado de forma común: creación de DTO, desarrollo de la clase gestora de informes, diseño de las plantillas y posterior integración y pruebas.

---

## 1. Datos generales

| Campo | Información |
|---|---|
| Proyecto | By Me Too! |
| Módulo | Diseño de Interfaces |
| Sprint | 4 |
| Repositorio | [Diseno_Interfaces-By-Me-Too](https://github.com/siarheilukashou25-maker/Diseno_Interfaces-By-Me-Too) |
| Documentación de historias de usuario | `docs/Sprints/Sprint4/HU01.md`, `HU02.md`, `HU03.md` y `HU04.md` |
| Herramienta de informes | JasperReports / Jaspersoft Studio |
| Lenguaje y entorno | Java y Apache NetBeans |

## 2. Introducción

Durante el Sprint 4 se ha trabajado en el desarrollo del sistema de generación de informes de **By Me Too!**. El objetivo es que los usuarios puedan consultar información relevante de sus gastos y grupos mediante documentos que se puedan previsualizar desde la aplicación y exportar a PDF.

El Sprint contempla tres informes:

1. **Informe de grupos y gastos (HU-001):** muestra los grupos del usuario, su fecha de unión, el número de miembros y los importes personales y totales dentro de un rango de fechas.
2. **Informe resumen del perfil (HU-003):** presenta los datos básicos del usuario, sus principales métricas económicas y una gráfica circular comparativa.
3. **Informe de actividad y gastos de grupo (HU-004):** muestra los miembros de un grupo, los indicadores económicos del grupo y una gráfica comparativa.

Además, la **HU-002** amplía el informe de grupos y gastos incorporando distintas opciones de ordenación de los resultados. No constituye un cuarto informe independiente, sino una mejora sobre el informe definido en la HU-001.

Para desarrollar estas funcionalidades se ha seguido una estructura común, separando los datos que necesita cada informe, la lógica de preparación y generación, y la presentación visual mediante plantillas JasperReports.

## 3. Objetivos del Sprint

Los objetivos principales del Sprint han sido:

- Crear los DTO necesarios para representar los datos de los tres informes.
- Obtener desde el modelo la información y las métricas que necesita cada informe.
- Desarrollar y centralizar la generación de informes mediante la clase gestora `ServicioInformes`.
- Diseñar las tres plantillas `.jrxml`, una para cada informe.
- Preparar tablas, indicadores y gráficas según las necesidades de cada documento.
- Integrar la previsualización de los informes en la interfaz mediante un visor modal.
- Permitir la exportación de los informes a PDF.
- Comprobar que los documentos respetan las reglas de negocio y muestran información coherente.

## 4. Informes incluidos en el Sprint

### 4.1. Informe de grupos y gastos — HU-001

Este informe permite al usuario consultar los grupos a los que pertenece y los gastos asociados a cada uno dentro de un intervalo de fechas.

La información principal que presenta es:

- Nombre del grupo.
- Fecha de unión del usuario al grupo.
- Número total de miembros.
- Gasto personal del usuario en el grupo.
- Gasto total del grupo.

La historia también contempla filtros por fecha, previsualización modal y exportación a PDF. Deben respetarse las restricciones del rango temporal y mostrarse los grupos sin movimientos con importes de `0,00 €` cuando corresponda.

### 4.2. Ordenación del informe de grupos y gastos — HU-002

Esta historia amplía el informe de la HU-001. Permite ordenar sus resultados de tres maneras:

- Alfabéticamente por nombre de grupo.
- Por gasto personal de mayor a menor.
- Por gasto personal de menor a mayor.

La ordenación debe combinarse con el filtro de fechas sin alterar los importes calculados. También debe conservarse el criterio seleccionado al exportar el informe a PDF.

### 4.3. Informe resumen del perfil — HU-003

Este informe ofrece una visión general de la actividad económica del usuario. Incluye:

- Datos básicos del perfil y fecha de generación.
- Número total de grupos.
- Gasto total acumulado.
- Grupo en el que más ha gastado.
- Categoría en la que más ha gastado.
- Gasto individual más elevado.
- Gráfica circular comparativa entre el grupo con mayor gasto y el resto de grupos.

La información de autenticación, especialmente la contraseña, debe quedar excluida. También se contempla el uso de una imagen de perfil genérica cuando el usuario no tenga una imagen disponible y el tratamiento de usuarios sin gastos registrados.

### 4.4. Informe de actividad y gastos de grupo — HU-004

Este informe se genera desde la vista de un grupo y permite analizar sus gastos y miembros. Incluye:

- Datos identificativos del grupo.
- Listado de los miembros actuales, con fecha de incorporación e importe aportado.
- Gasto total del grupo.
- Gasto personal del usuario autenticado.
- Supermercado con mayor gasto.
- Categoría con mayor gasto.
- Miembro que más ha gastado.
- Gráfica circular que compara el gasto personal con el resto del gasto del grupo.

El informe debe excluir las contraseñas de todos los miembros y contemplar el caso de grupos sin gastos.

## 5. Tareas técnicas comunes a los tres informes

Las historias de usuario definen informes diferentes, pero las tareas de desarrollo siguen una estructura común. El trabajo no debe entenderse como una secuencia de subtareas exclusivas del informe HU-004, sino como la implementación de los componentes necesarios para los tres documentos.

### 5.1. Realizar los DTO de los tres informes

Se deben crear los objetos de transferencia de datos necesarios para que cada informe reciba únicamente la información que necesita mostrar.

Entre los DTO definidos en las historias se encuentran:

- **`GrupoGastoReporteDTO`**: representa la información de cada grupo en el informe de grupos y gastos.
- **`ResumenPerfilReporteDTO`**: contiene los datos del perfil y las métricas del informe resumen.
- **`InformeGrupoReporteDTO`**: agrupa la información general, los indicadores y los datos del informe de detalle de grupo.
- **`MiembroGrupoReporteDTO`**: representa cada fila de miembros del informe de grupo.
- **`DatoGraficaDTO`**: representa los elementos que alimentan las gráficas mediante una etiqueta y un valor.

Los DTO permiten desacoplar las plantillas JasperReports de las entidades internas del modelo. Además, sirven para controlar qué datos se exponen en los documentos y evitar que se incluyan contraseñas u otra información sensible.

### 5.2. Realizar la clase gestora de informes

Se desarrolla la clase **`ServicioInformes`**, que centraliza la preparación y generación de los tres informes.

Sus responsabilidades principales son:

- Recibir las solicitudes de generación de cada tipo de informe.
- Obtener del modelo los datos previamente calculados.
- Preparar los parámetros que necesita cada plantilla.
- Construir los `JRBeanCollectionDataSource` para tablas y gráficas.
- Cargar y compilar las plantillas `.jrxml`.
- Rellenar las plantillas con sus parámetros y colecciones.
- Generar el objeto `JasperPrint` que posteriormente utilizará el visor o la exportación.

La clase gestora evita duplicar en la vista la lógica de preparación de los documentos y mantiene centralizada la comunicación entre el modelo y JasperReports.

### 5.3. Realizar las plantillas de los tres informes

Se diseñan tres plantillas independientes con Jaspersoft Studio, adaptadas al contenido de cada historia de usuario:

| Informe | Plantilla |
|---|---|
| Informe de grupos y gastos (HU-001) | `informe_grupos_gastos.jrxml` |
| Informe resumen del perfil (HU-003) | `informe_resumen_perfil.jrxml` |
| Informe de actividad y gastos de grupo (HU-004) | `informe_detalle_grupo.jrxml` |

Cada plantilla define la distribución visual, los títulos, los parámetros, las tablas, los indicadores y las gráficas que correspondan. Los cálculos y la preparación de los datos se realizan fuera de la plantilla, para mantener separadas la lógica de negocio y la presentación.

Las plantillas se ubican en:

`src/main/resources/reportes/`

### 5.4. Integrar la previsualización y la exportación

Una vez preparados los datos, la clase gestora y las plantillas, se conectan los informes con las vistas y el controlador.

La previsualización se realiza mediante un diálogo modal (`JDialog`) que incorpora el visor `JRViewer`. La generación o actualización del informe debe ejecutarse en segundo plano mediante `SwingWorker`, evitando bloquear el hilo de eventos de Swing.

La exportación a PDF debe conservar los filtros, el orden, los cálculos y la apariencia del informe que se está visualizando.

## 6. Flujo general de generación

El funcionamiento común de los tres informes se puede representar de la siguiente manera:

```text
Vista correspondiente
        |
        v
    Controlador
        |
        v
  ServicioInformes
        |
        +---- Solicita los datos al Modelo
        |
        +---- Recibe los DTO
        |
        +---- Prepara parámetros y colecciones
        |
        +---- Selecciona la plantilla correspondiente
        |
        v
   JasperReports
        |
        v
     JasperPrint
        |
        +-----------> Visor JRViewer
        |
        +-----------> Exportación PDF
```

Aunque el flujo general es compartido, cada informe utiliza sus propios DTO, parámetros, colecciones y plantilla.

## 7. Reglas de negocio y validaciones

Las reglas concretas dependen de cada historia de usuario. Entre las principales comprobaciones se encuentran:

| Informe | Reglas y validaciones relevantes |
|---|---|
| HU-001 — Grupos y gastos | Aislamiento de los grupos del usuario, validación del rango de fechas, cálculo de importes dentro del periodo, inclusión de grupos sin movimientos y coherencia monetaria. |
| HU-002 — Ordenación | Orden alfabético normalizado, orden por gasto personal, desempates alfabéticos e invariabilidad de los totales. |
| HU-003 — Resumen de perfil | Exclusión de contraseñas, imagen por defecto, cálculos limitados al usuario autenticado, proporcionalidad de la gráfica y tratamiento de ausencia de gastos. |
| HU-004 — Detalle de grupo | Exclusión de credenciales, cálculos limitados al grupo activo, diferenciación entre gasto personal y total, gestión de empates y grupos sin movimientos. |

En todos los informes, los importes deben mantener una precisión coherente en euros y la exportación PDF debe representar fielmente la previsualización activa.

## 8. Organización del equipo

El trabajo se ha distribuido por componentes comunes, de forma que cada responsabilidad contribuye a los tres informes:

| Integrante | Responsabilidad |
|---|---|
| Pablo | Realización de los DTO necesarios para los informes. |
| Elías | Diseño de las plantillas JasperReports de los informes. |
| Siarhei | Desarrollo y ampliación de la clase gestora `ServicioInformes`. |
| Roberto | Integración de los visores en las vistas y controlador, y pruebas funcionales y de exportación. |

Esta organización permite que los integrantes trabajen sobre partes diferenciadas del sistema y que los componentes se integren posteriormente mediante los contratos definidos entre DTO, servicio y plantillas.

## 9. Pruebas y criterios de aceptación

Para validar el trabajo del Sprint deben comprobarse los tres informes y sus particularidades:

- **Informe de grupos y gastos:** validar los rangos de fechas, el filtrado, los importes personales y totales, los grupos sin gastos y las tres opciones de ordenación.
- **Informe resumen del perfil:** comprobar los datos del perfil, la ausencia de contraseñas, los cinco indicadores, la imagen de perfil por defecto y la proporción de la gráfica.
- **Informe de actividad y gastos de grupo:** comprobar el listado completo de miembros, la ausencia de contraseñas, los cinco indicadores, los valores de la gráfica y el comportamiento cuando no existen gastos.
- **Integración común:** comprobar que los informes se abren en el visor modal sin bloquear la interfaz.
- **Exportación:** verificar que cada PDF mantiene los datos, filtros, orden y formato de la previsualización correspondiente.

Las pruebas deben realizarse con datos normales y con casos límite. Que una plantilla compile no es suficiente para considerar validado el informe: también hay que revisar sus datos y el resultado final.

## 10. Resultado del Sprint

El Sprint 4 se ha centrado en construir una solución común para generar tres informes distintos. La planificación y las historias de usuario muestran que las tareas se reparten en bloques compartidos: DTO para los tres informes, clase gestora de informes, plantillas específicas para cada documento e integración y pruebas.

De esta manera, se evita tratar el trabajo como si perteneciera únicamente al informe de detalle de grupo. Cada informe conserva sus propios datos y diseño, pero utiliza una estructura de generación común basada en `ServicioInformes` y JasperReports.

El estado final de cada bloque debe reflejarse de acuerdo con las tareas y comprobaciones efectivamente completadas en el tablero del proyecto, sin dar por terminada la integración o las pruebas que sigan pendientes.

## 11. Próximos pasos

1. Completar los DTO que falten para cualquiera de los tres informes.
2. Terminar de centralizar en `ServicioInformes` la generación de los tres documentos.
3. Revisar las tres plantillas `.jrxml` y comprobar que reciben correctamente sus parámetros y colecciones.
4. Completar la integración de cada informe con su vista y controlador.
5. Ejecutar las pruebas funcionales y de exportación definidas en las HU.
6. Actualizar el estado de las tareas en GitHub según el resultado real de las pruebas.

## 12. Referencias

- [Repositorio del proyecto](https://github.com/siarheilukashou25-maker/Diseno_Interfaces-By-Me-Too)
- [HU-001 — Informe de grupos y gastos](https://github.com/siarheilukashou25-maker/Diseno_Interfaces-By-Me-Too/blob/main/docs/Sprints/Sprint4/HU01.md)
- [HU-002 — Ordenación del informe de grupos y gastos](https://github.com/siarheilukashou25-maker/Diseno_Interfaces-By-Me-Too/blob/main/docs/Sprints/Sprint4/HU02.md)
- [HU-003 — Informe resumen del perfil](https://github.com/siarheilukashou25-maker/Diseno_Interfaces-By-Me-Too/blob/main/docs/Sprints/Sprint4/HU03.md)
- [HU-004 — Informe de actividad y gastos de grupo](https://github.com/siarheilukashou25-maker/Diseno_Interfaces-By-Me-Too/blob/main/docs/Sprints/Sprint4/HU04.md)
