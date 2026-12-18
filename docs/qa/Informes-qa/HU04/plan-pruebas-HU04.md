# Pruebas de la HU-004: informe de actividad y gastos del grupo

**Tarea:** T-06
**Fecha:** 17/12/2026
**Usuario con el que probamos:** Siarhei, con los grupos Piso Triana, Viaje a Granada, Regalo de Navidad y Cena de clase

En estas pruebas comprobamos que el informe del grupo no muestra contraseñas, que salen todos los miembros, que los 5 indicadores son correctos, que el gráfico de queso sale bien, que funciona con un grupo sin gastos y que se exporta bien a PDF.

| Prueba | ¿Funciona? |
|---|:---:|
| Abrir el informe desde el grupo | ✅ |
| No aparecen contraseñas (RN-01) | ✅ |
| Listado completo de miembros | ✅ |
| Los 5 indicadores | ✅ |
| Gráfico de queso (RN-04) | ✅ |
| Grupo sin gastos (RN-05) | ✅ |
| Exportar a PDF (RN-07) | ✅ |

---

## 1. Abrir el informe desde el grupo

En la pantalla del grupo pulsamos el botón "Generar Informe", que está abajo a la derecha. Se abre una ventana con el informe y el botón de Exportar PDF.

✅ Funciona.

![](capturas/01_boton_grupo.png)
![](capturas/02_informe_piso_triana.png)

## 2. No aparecen contraseñas (RN-01)

Revisamos el informe y los datos que se le pasan. De cada miembro solo sale el nombre, la fecha en la que entró y lo que ha gastado. No aparece la contraseña de nadie, ni en pantalla ni en el PDF.

✅ Funciona.

## 3. Listado completo de miembros

Comprobamos que en la tabla salen todos los miembros del grupo con su fecha de incorporación y lo que ha gastado cada uno. En Piso Triana salen los 3: Pablo (52,14 €), Siarhei (96,75 €) y Elías (27,80 €). En Cena de clase salen los 4, aunque nadie haya gastado nada.

La suma de lo que ha gastado cada miembro coincide con el gasto total del grupo.

✅ Funciona.

## 4. Los 5 indicadores

Hicimos las cuentas a mano con los datos de prueba y las comparamos con lo que sale en el informe. Por ejemplo, para Piso Triana:

| Dato | Cuenta a mano | En el informe |
|---|---|---|
| Gasto total del grupo | 45,30 + 32,15 + 27,80 + 51,45 + 19,99 = 176,69 € | 176,69 € |
| Mi gasto personal | 45,30 + 51,45 = 96,75 € | 96,75 € |
| Supermercado con más gasto | Mercadona (45,30 + 27,80 = 73,10 €) | Mercadona (73,10 €) |
| Categoría con más gasto | Alimentación (125,24 €) | Alimentación (125,24 €) |
| Miembro que más ha gastado | Siarhei (96,75 €) | Siarhei (96,75 €) |

También lo comprobamos con Viaje a Granada y Regalo de Navidad, y todos los datos coinciden.

✅ Funciona.

## 5. Gráfico de queso (RN-04)

El gráfico tiene que tener dos partes: lo que ha gastado el usuario y lo que ha gastado el resto del grupo. En Piso Triana sale 96,75 € (54,8 %) y 79,94 € (45,2 %), que suman los 176,69 € del total.

En Regalo de Navidad, Siarhei no ha gastado nada, así que el resto del grupo ocupa el 100 % del gráfico.

✅ Funciona.

![](capturas/03_regalo_navidad.png)

## 6. Grupo sin gastos (RN-05)

Probamos con el grupo Cena de clase, que no tiene ninguna compra. El informe se abre sin errores, salen los 4 miembros con 0,00 €, los indicadores ponen "Sin datos" y, en lugar del gráfico, sale el mensaje "Sin gastos suficientes para generar la gráfica".

✅ Funciona.

![](capturas/04_grupo_sin_gastos.png)

## 7. Exportar a PDF (RN-07)

Exportamos el informe a PDF. El PDF sale igual que en pantalla: con la tabla de miembros, los indicadores y el gráfico de queso.

✅ Funciona.

![](capturas/05_pdf_piso_triana.png)

---

## Conclusión

Todas las pruebas han salido bien. El informe del grupo no muestra contraseñas, saca a todos los miembros, calcula bien los 5 indicadores, el gráfico de queso suma el 100 %, funciona con un grupo sin gastos y el PDF sale igual que en pantalla.
