# Plan de pruebas HU-002: ordenación del informe "Grupos y gastos" (T-06)

| | |
|---|---|
| **Fecha** | 17/12/2026 |
| **Código probado** | `main` @ `6723334` |
| **Entorno** | OpenJDK 25.0.5 · Maven 3.9.11 · Linux con pantalla virtual (Xvfb) |
| **Usuario de prueba** | `u1` (Siarhei), con los datos de prueba de `Modelo.java` |
| **Ventana probada** | `DialogoVisorInforme` (la ventana real de la app) |
| **Resultado** | ✅ **41 OK** · ❌ **3 FAIL** |

## Resumen

| # | Qué se prueba | Regla | Resultado |
|---|---|---|:---:|
| P1 | Criterio por defecto al abrir | HU-002 RN-01 | ❌ |
| P2 | Número de opciones del desplegable | HU-002 T-01 | ❌ |
| P3 | Orden alfabético (A–Z) | RN-02 | ✅ |
| P4 | Mayor gasto personal | RN-03 | ✅ |
| P5 | Menor gasto personal | RN-03 | ✅ |
| P6 | Desempates con 0,00 € | RN-04 | ✅ |
| P7 | Cambiar la fecha mantiene el orden | Criterio 2 | ✅ |
| P8 | Los totales no cambian con el orden | RN-05 | ✅ |
| P9 | El PDF exportado coincide con la pantalla | RN-06 | ✅ (con salvedad) |
| P10 | Exportar mientras se regenera el informe | RN-06 | ❌ |

---

## Qué hemos hecho

1. Clonamos el repositorio y compilamos `ByMeToo` con Maven y JDK 25.
2. Escribimos un programa de prueba, [`ValidacionHU02.java`](ValidacionHU02.java), que:
   - llama a `ServicioInformes.ordenar()` con datos inventados (tildes, ñ, mayúsculas, empates);
   - genera el informe real con los datos del `Modelo` en 5 rangos de fechas;
   - exporta cada informe a PDF y lee el texto con PDFBox para comprobar el orden y los totales;
   - abre la ventana real `DialogoVisorInforme`, cambia el criterio y las fechas, y comprueba lo que muestra.
3. Con [`Capturas.java`](Capturas.java) abrimos la ventana en una pantalla virtual y hacemos una captura en cada paso.

---

## P1 y P2. Apertura de la ventana y opciones del desplegable ❌

**Pasos:** abrir el informe con el usuario `u1`, sin tocar nada, y desplegar "Orden".

**Esperado:** se abre con **Alfabético (A–Z)** y el desplegable tiene **3 opciones**.

**Obtenido:** se abre con **Fecha de unión (más reciente)** y el desplegable tiene **5 opciones**, porque se añadieron las dos de fecha de unión.

![Apertura por defecto](capturas/01_apertura_por_defecto.png)

![Desplegable con 5 opciones](capturas/02_desplegable_5_opciones.png)

---

## P3. Orden alfabético (A–Z) ✅

**Pasos:** en "Orden", elegir **Alfabético (A–Z)**.

**Esperado y obtenido:** Cena de clase → Piso Triana → Proyecto antiguo → Regalo de Navidad → Viaje a Granada.

Con datos inventados el orden también es correcto: `Ábaco, abeja, Nube, ñu, oso, Óvalo, zeta`. No distingue mayúsculas, respeta las tildes y la ñ va después de la n.

![Alfabético](capturas/03_alfabetico.png)

## P4. Mayor gasto personal ✅

**Esperado y obtenido:** Piso Triana (96,75) → Proyecto antiguo (90,00) → Viaje a Granada (64,50) → Cena de clase (0,00) → Regalo de Navidad (0,00).

Ordena por el **gasto personal**, no por el total del grupo (RN-03). Viaje a Granada tiene más total (184,50 €) pero sale detrás.

![Mayor gasto](capturas/04_mayor_gasto.png)

## P5. Menor gasto personal ✅

**Esperado y obtenido:** Cena de clase → Regalo de Navidad (las dos a 0,00 y en orden alfabético) → Viaje a Granada → Proyecto antiguo → Piso Triana.

![Menor gasto](capturas/05_menor_gasto.png)

---

## P6. Desempates con 0,00 € ✅

**Pasos:** poner "Desde" y "Hasta" en el **16/12/2026**, un día sin compras, así que todos los grupos quedan a 0,00 €. Probar "Mayor" y "Menor" gasto.

**Esperado y obtenido:** con los dos criterios salen en orden alfabético ascendente (RN-04).

| Mayor gasto | Menor gasto |
|---|---|
| ![](capturas/06_empates_cero_mayor.png) | ![](capturas/07_empates_cero_menor.png) |

También comprobado con datos inventados: los importes `0` y `0.00` se consideran iguales, y los empates a 10,00 € también se resuelven alfabéticamente.

---

## P7. Cambiar la fecha mantiene el orden ✅

**Pasos:** con **Mayor gasto personal** activo y el rango completo, cambiar "Desde" de 01/09 a **01/10/2026**.

**Esperado y obtenido:** el criterio sigue siendo "Mayor gasto personal" y el nuevo informe sale ordenado por mayor gasto: Proyecto antiguo 90,00 → Viaje a Granada 64,50 → Piso Triana 51,45 → 0,00 y 0,00.

| Antes (01/09 a 17/12) | Después (01/10 a 17/12) |
|---|---|
| ![](capturas/08_antes_cambio_fecha.png) | ![](capturas/10_despues_cambio_fecha.png) |

---

## P8. Los totales no cambian con el orden (RN-05) ✅

**Pasos:** exportar el PDF con el rango completo usando cada uno de los 3 criterios y comparar el pie.

**Esperado y obtenido:** el pie es idéntico con los tres: **251,25 €** (personal) y **486,19 €** (total grupo). Con el rango del 01/10 al 30/11 también coincide: 205,95 € y 373,74 €.

| Alfabético | Mayor gasto | Menor gasto |
|---|---|---|
| ![](capturas/12_pdf_alfabetico.png) | ![](capturas/13_pdf_mayor_gasto.png) | ![](capturas/14_pdf_menor_gasto.png) |

---

## P9. El PDF exportado coincide con la pantalla (RN-06) ✅

**Pasos:** después de P7, exportar el informe que se está viendo.

**Esperado y obtenido:** el PDF tiene exactamente el mismo orden y los mismos importes que el visor: Proyecto antiguo → Viaje a Granada → Piso Triana → Cena de clase → Regalo de Navidad.

![PDF exportado](capturas/11_pdf_exportado.png)

## P10. Exportar mientras se regenera el informe ❌

**Pasos:** cambiar una fecha y, antes de que pasen 400 ms, mirar el botón "Exportar PDF".

**Esperado:** Exportar desactivado hasta que el informe nuevo esté listo.

**Obtenido:** "Desde" ya marca **01/10/2026**, pero el informe todavía muestra el **periodo 01/09/2026 a 17/12/2026** y **Exportar PDF sigue activo**. Si se pulsa en ese momento, se guarda el informe anterior.

La causa es que, al cambiar una fecha, `DialogoInformeBase` espera `ESPERA_MS = 400` antes de regenerar y no desactiva el botón durante ese tiempo. Al cambiar el criterio no ocurre, porque se regenera al momento.

![Durante la espera](capturas/09_durante_espera_400ms.png)

---

## Otras observaciones (fuera de HU-002)

- **"Proyecto antiguo" es un grupo inactivo (g6)** y aun así aparece en el informe con 90,00 €, porque `Modelo.obtenerGruposGastos()` no filtra los grupos inactivos. Hay que revisar si HU-001 RN-01 ("miembro activo") debería excluirlo.
- El `pom.xml` no incluye JUnit. Las pruebas de `src/test` son programas con `main`, así que no se ejecutan con `mvn test`.

## Cómo repetir las pruebas

```bash
cd ByMeToo
mvn test-compile dependency:build-classpath -Dmdep.outputFile=cp.txt
# añadir pdfbox-3.0.3 (+ fontbox, pdfbox-io, commons-logging) al classpath
javac -d cls -cp "target/classes:$(cat cp.txt):<pdfbox...>" ValidacionHU02.java Capturas.java
xvfb-run -a java -cp "cls:target/classes:$(cat cp.txt):<pdfbox...>" servicio.ValidacionHU02
xvfb-run -a java -Dout=capturas -cp "..." servicio.Capturas
```

En Windows no hace falta Xvfb: se ejecutan directamente desde NetBeans con "Run File".
