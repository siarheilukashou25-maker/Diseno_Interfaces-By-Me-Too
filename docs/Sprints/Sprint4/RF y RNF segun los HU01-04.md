# RF y RNF segun los HU01-04

**Proyecto:** ByMeToo (Sprint 4) · **Fecha:** 13/12/2026 · **Autor:** Roberto

## 1. Introduccion

En este documento recogemos los requisitos funcionales y no funcionales del Sprint 4 de ByMeToo. Los hemos sacado de las 4 historias de usuario que tenemos en la carpeta docs/Sprints/Sprint4 del repositorio (HU01.md, HU02.md, HU03.md y HU04.md).

En este sprint toca hacer los informes de la aplicacion con JasperReports. Cada informe se tiene que poder ver dentro de la app en una ventana y despues exportarlo a PDF.

| HU | Informe | Desde donde se abre |
| --- | --- | --- |
| HU-001 | Informe de grupos y gastos filtrado por fechas | Ventana principal |
| HU-002 | Ordenar el informe de la HU-001 | Desde el visor del propio informe |
| HU-003 | Resumen del perfil del usuario con un grafico de queso | UserView |
| HU-004 | Informe de un grupo con sus miembros, gastos y un grafico de queso | GroupView |

En cada requisito ponemos de donde sale (el criterio de aceptacion CA o la regla de negocio RN de esa historia) para que luego sea mas facil hacer las pruebas.

Ojo: en el archivo HU04.md el titulo pone HU-003, pero es la cuarta historia, asi que aqui la llamamos HU-004.

## 2. Requisitos funcionales

Para la prioridad hemos usado tres niveles: Alta si sin eso la historia no esta terminada, Media si hace falta pero se puede dejar para el final, y Baja si la propia historia dice que es opcional.

### 2.1. HU-001: Informe de grupos y gastos

| ID | Requisito | Sale de | Prioridad |
| --- | --- | --- | --- |
| RF-01 | El usuario puede generar el informe de grupos y gastos desde la ventana principal. | Descripcion | Alta |
| RF-02 | Arriba del informe sale el titulo, el logo de ByMeToo, el nombre del usuario, la fecha en que se ha generado y las fechas que se han filtrado. | CA 1 | Alta |
| RF-03 | Por cada grupo sale una fila con el nombre del grupo, la fecha en que el usuario entro, cuantos miembros tiene, lo que ha gastado el usuario y lo que ha gastado el grupo entero en esas fechas. | CA 1 | Alta |
| RF-04 | Abajo del informe salen los totales, y tienen que dar lo mismo que sumar las filas. | RN-06 | Alta |
| RF-05 | El informe se abre en un JDialog modal con el JRViewer de Jasper dentro. | CA 2 | Alta |
| RF-06 | En el visor hay dos campos para elegir fecha de inicio y fecha de fin. No se puede elegir una fecha anterior al registro del usuario ni una fecha futura. | CA 2, RN-03 | Alta |
| RF-07 | Si la fecha de inicio es mayor que la de fin, no se genera el informe (o se corrigen las fechas) y se avisa al usuario. | RN-02 | Alta |
| RF-08 | Cuando se cambian las fechas el informe se vuelve a generar solo y mientras tanto se ve que esta cargando. | CA 2 | Media |
| RF-09 | Solo se suman las compras que tengan fecha entre la fecha de inicio y la de fin, las dos incluidas. | RN-04 | Alta |
| RF-10 | Si un grupo no tiene gastos en esas fechas sale igual con 0,00 €. Si el usuario entro en el grupo despues de la fecha de fin, ese grupo no sale. | RN-05 | Media |
| RF-11 | Solo salen los grupos en los que esta el usuario, nunca los de otros usuarios. | RN-01 | Alta |
| RF-12 | Si no hay datos en las fechas elegidas sale un mensaje avisando, sin que pete la aplicacion. | CA 2 | Media |
| RF-13 | El informe se puede exportar a PDF con el boton del JRViewer o con un boton nuestro, y el PDF sale igual que lo que se ve en pantalla. | CA 3, RN-07 | Alta |

### 2.2. HU-002: Ordenar el informe de grupos y gastos

| ID | Requisito | Sale de | Prioridad |
| --- | --- | --- | --- |
| RF-14 | Al lado de las fechas hay un JComboBox para elegir el orden: alfabetico (A-Z), de mas a menos gasto personal o de menos a mas gasto personal. | CA 1 | Alta |
| RF-15 | Al abrir el visor el orden que sale por defecto es el alfabetico. | RN-01 | Alta |
| RF-16 | El orden alfabetico no distingue mayusculas de minusculas y ordena bien las tildes y la ñ. | RN-02 | Media |
| RF-17 | Cuando se ordena por gasto se usa lo que ha gastado el usuario en el grupo, no el gasto total del grupo. | RN-03 | Alta |
| RF-18 | Si dos grupos tienen el mismo gasto personal se ordenan por nombre. | RN-04 | Media |
| RF-19 | Al cambiar el orden el informe se vuelve a generar solo, con las mismas fechas que habia. | CA 2 | Alta |
| RF-20 | Si se cambian las fechas se mantiene el orden que estaba elegido. | CA 2 | Media |
| RF-21 | Cambiar el orden no cambia ningun importe ni los totales. | RN-05 | Alta |
| RF-22 | El PDF sale con las filas en el mismo orden que en pantalla. | CA 3, RN-06 | Alta |
| RF-23 | En la cabecera del informe se puede poner que orden se ha usado. | T-03 (opcional) | Baja |

### 2.3. HU-003: Informe resumen del perfil

| ID | Requisito | Sale de | Prioridad |
| --- | --- | --- | --- |
| RF-24 | El usuario puede generar el informe de su perfil desde UserView. | T-05 | Alta |
| RF-25 | Arriba del informe sale el titulo, el logo de ByMeToo y la fecha y hora en que se ha generado. | CA 1 | Alta |
| RF-26 | Salen la foto de perfil y los datos del usuario: nombre, apellidos, alias, correo y fecha de registro. | CA 1 | Alta |
| RF-27 | Si el usuario no tiene foto o no se encuentra, sale una imagen de avatar por defecto. | RN-02 | Media |
| RF-28 | Salen 5 datos: numero de grupos, gasto total, grupo donde mas ha gastado, categoria donde mas ha gastado y el gasto mas grande que ha hecho, cada uno con su importe. | CA 2 | Alta |
| RF-29 | Todos esos datos se calculan solo con los gastos del propio usuario en sus grupos. | RN-03 | Alta |
| RF-30 | Si hay empate entre dos grupos o categorias, se coge el primero por orden alfabetico. | RN-05 | Media |
| RF-31 | Abajo sale un grafico de queso con dos partes: lo gastado en el grupo donde mas ha gastado y el resto (gasto total menos ese grupo). Tiene leyenda y el importe o el porcentaje. | CA 3, RN-04 | Alta |
| RF-32 | Si el usuario no tiene gastos, salen 0,00 €, "Sin datos" y en vez del grafico el mensaje "Sin gastos suficientes para generar la grafica". | CA 4, RN-05 | Media |
| RF-33 | El informe se ve en el mismo JDialog con el JRViewer. | CA 4 | Alta |
| RF-34 | Se puede exportar a PDF y sale igual que en pantalla, con la foto y el grafico. | CA 4, RN-07 | Alta |

### 2.4. HU-004: Informe de un grupo

| ID | Requisito | Sale de | Prioridad |
| --- | --- | --- | --- |
| RF-35 | El usuario puede generar el informe del grupo desde GroupView. | Descripcion | Alta |
| RF-36 | Arriba sale el titulo, el logo, la fecha y hora, el nombre del grupo, su fecha de creacion (o la descripcion) y el alias del usuario que lo pide. | CA 1 | Alta |
| RF-37 | Sale una tabla con los miembros del grupo: nombre o alias, fecha en que entraron y lo que ha gastado cada uno. | CA 2 | Alta |
| RF-38 | Salen 5 datos: gasto total del grupo, gasto del usuario, supermercado donde mas se ha gastado, categoria donde mas se ha gastado y el miembro que mas ha gastado, cada uno con su importe. | CA 3 | Alta |
| RF-39 | Los datos se calculan solo con los gastos de ese grupo. El gasto total es el de todos los miembros y el personal es solo el del usuario. | RN-02, RN-03 | Alta |
| RF-40 | Si hay empate entre supermercados, categorias o miembros, se coge el primero por orden alfabetico. | RN-05 | Media |
| RF-41 | Abajo sale un grafico de queso con lo que ha gastado el usuario y lo que ha gastado el resto del grupo (total menos lo del usuario). Tiene leyenda y el importe o el porcentaje. | CA 4, RN-04 | Alta |
| RF-42 | Si el grupo no tiene gastos, salen igual los miembros, los importes a 0,00 €, "Sin datos" y el mensaje en vez del grafico. | CA 5, RN-05 | Media |
| RF-43 | El informe se ve en el mismo JDialog con el JRViewer. | CA 5 | Alta |
| RF-44 | Se puede exportar a PDF y sale igual que en pantalla, con la tabla de miembros y el grafico. | CA 5, RN-07 | Alta |

## 3. Requisitos no funcionales

Estos requisitos valen para los 4 informes. Los hemos clasificado usando los tipos de la norma ISO 25010.

| ID | Tipo | Requisito | Como lo comprobamos |
| --- | --- | --- | --- |
| RNF-01 | Rendimiento | Los informes se generan en segundo plano con SwingWorker para que la ventana no se quede congelada mientras cargan. | Mientras carga se puede mover o cerrar la ventana. |
| RNF-02 | Rendimiento | Las plantillas .jrxml se compilan una vez y se reutilizan (o se guardan ya compiladas en .jasper). Nos hemos puesto como objetivo que un informe con unos 50 grupos tarde menos de 3 segundos en salir. | Midiendo el tiempo en las pruebas. |
| RNF-03 | Seguridad | La contraseña no aparece en ningun informe, ni en los DTO ni en el PDF, ni normal ni cifrada. | Revisando los DTO y buscando en el PDF. |
| RNF-04 | Seguridad | Cada usuario solo ve sus datos y los de sus grupos. | Probando con dos usuarios distintos. |
| RNF-05 | Exactitud | Los importes se calculan con BigDecimal, con 2 decimales y en euros (por ejemplo 1.234,56 €). Las sumas de las filas tienen que cuadrar con los totales y con el grafico. | Pruebas JUnit con importes con decimales. |
| RNF-06 | Fiabilidad | El PDF se exporta del mismo JasperPrint que se ve en pantalla, sin volver a generarlo, y con las fuentes incluidas (jasperreports-fonts) para que salga igual. | Comparando la pantalla con el PDF. |
| RNF-07 | Fiabilidad | La aplicacion no se cae si no hay datos, si las fechas estan mal, si falta la foto o si el gasto es 0. Si pasa algo raro se le muestra un mensaje al usuario. | Probando todos esos casos. |
| RNF-08 | Usabilidad | Todo esta en español, las fechas en formato dd/MM/aaaa y se usan los colores, el logo y los botones Bymetoo de los sprints anteriores. El visor se puede usar con el teclado. | Revisando con la guia de estilo y moviendonos con Tab. |
| RNF-09 | Mantenibilidad | Se sigue el MVC del proyecto: los DTO en modelo.dto, ServicioInformes en servicio, DialogoVisorInforme en vista y todo pasa por el Controlador. Hay un solo visor para los 4 informes. | Revisando el codigo en los PR. |
| RNF-10 | Portabilidad | Se usa Java 21, Maven, JasperReports 6.21.3 y JFreeChart 1.5.4. Las plantillas e imagenes se cargan desde resources y no con rutas absolutas, porque en el Sprint 3 ya tuvimos problemas con eso. Tiene que funcionar en Windows y en Linux. | Haciendo Clean and Build en otro ordenador. |

Ademas, los calculos y la ordenacion (Modelo y ServicioInformes) los vamos a probar con JUnit sin tener que abrir ninguna ventana.

## 4. Matriz de trazabilidad

Aqui relacionamos cada regla de negocio de las historias con los requisitos que la cumplen.

| HU | Regla de negocio | RF | RNF |
| --- | --- | --- | --- |
| HU-001 | RN-01 Privacidad de los datos | RF-11 | RNF-04 |
| HU-001 | RN-02 Fechas validas | RF-07 | RNF-07 |
| HU-001 | RN-03 Limite de fechas | RF-06 | - |
| HU-001 | RN-04 Calculo por fechas | RF-09 | RNF-05 |
| HU-001 | RN-05 Grupos sin gastos | RF-10 | - |
| HU-001 | RN-06 Importes en euros | RF-04 | RNF-05 |
| HU-001 | RN-07 PDF igual a pantalla | RF-13 | RNF-06 |
| HU-002 | RN-01 Orden por defecto | RF-15 | - |
| HU-002 | RN-02 Orden alfabetico | RF-16 | RNF-08 |
| HU-002 | RN-03 Orden por gasto personal | RF-17 | - |
| HU-002 | RN-04 Desempate | RF-18 | - |
| HU-002 | RN-05 Totales sin cambios | RF-21 | RNF-05 |
| HU-002 | RN-06 PDF igual a pantalla | RF-22 | RNF-06 |
| HU-003 | RN-01 Sin contraseña | - | RNF-03 |
| HU-003 | RN-02 Avatar por defecto | RF-27 | RNF-07 |
| HU-003 | RN-03 Solo gastos del usuario | RF-29 | RNF-04 |
| HU-003 | RN-04 Grafico de queso | RF-31 | RNF-05 |
| HU-003 | RN-05 Empates y sin gastos | RF-30, RF-32 | RNF-07 |
| HU-003 | RN-06 Importes en euros | RF-28 | RNF-05 |
| HU-003 | RN-07 PDF igual a pantalla | RF-34 | RNF-06 |
| HU-004 | RN-01 Sin contraseñas | - | RNF-03 |
| HU-004 | RN-02 Solo el grupo activo | RF-39 | RNF-04 |
| HU-004 | RN-03 Gasto total y personal | RF-39 | - |
| HU-004 | RN-04 Grafico de queso | RF-41 | RNF-05 |
| HU-004 | RN-05 Empates y sin gastos | RF-40, RF-42 | RNF-07 |
| HU-004 | RN-06 Importes en euros | RF-37, RF-38 | RNF-05 |
| HU-004 | RN-07 PDF igual a pantalla | RF-44 | RNF-06 |

Los RNF-01, RNF-02, RNF-09 y RNF-10 valen para las 4 historias.

## 5. Documentacion consultada

- Historias de usuario del Sprint 4: [HU01.md](https://github.com/siarheilukashou25-maker/Diseno_Interfaces-By-Me-Too/blob/main/docs/Sprints/Sprint4/HU01.md), [HU02.md](https://github.com/siarheilukashou25-maker/Diseno_Interfaces-By-Me-Too/blob/main/docs/Sprints/Sprint4/HU02.md), [HU03.md](https://github.com/siarheilukashou25-maker/Diseno_Interfaces-By-Me-Too/blob/main/docs/Sprints/Sprint4/HU03.md) y [HU04.md](https://github.com/siarheilukashou25-maker/Diseno_Interfaces-By-Me-Too/blob/main/docs/Sprints/Sprint4/HU04.md)
- [pom.xml del proyecto ByMeToo](https://github.com/siarheilukashou25-maker/Diseno_Interfaces-By-Me-Too/blob/main/ByMeToo/pom.xml)
- [Memoria del Sprint 3](https://github.com/siarheilukashou25-maker/Diseno_Interfaces-By-Me-Too/blob/main/docs/Sprints/Sprint3/Memoria_Sprint3.md)
