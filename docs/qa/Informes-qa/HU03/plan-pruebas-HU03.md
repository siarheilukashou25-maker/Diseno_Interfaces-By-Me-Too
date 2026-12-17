# Pruebas de la HU-003: informe resumen del perfil

**Tarea:** T-06
**Fecha:** 17/12/2026
**Usuario con el que probamos:** Siarhei (y también Pablo, Elías y Roberto para comprobar los cálculos)

En estas pruebas comprobamos que el informe del perfil no muestra la contraseña, que pone un avatar por defecto, que los cálculos son correctos, que el gráfico de queso sale bien, que funciona cuando no hay gastos y que se exporta bien a PDF.

| Prueba | ¿Funciona? |
|---|:---:|
| Abrir el informe desde Perfil | ✅ |
| No aparece la contraseña (RN-01) | ✅ |
| Avatar por defecto (RN-02) | ✅ |
| Los 5 cálculos | ✅ |
| Gráfico de queso (RN-04) | ✅ |
| Usuario sin gastos (RN-05) | ✅ |
| Exportar a PDF (RN-07) | ✅ |

---

## 1. Abrir el informe desde Perfil

En la pantalla de Perfil pulsamos el botón "Generar Informe", que está abajo a la derecha. Se abre una ventana con el informe y el botón de Exportar PDF.

✅ Funciona.

![](capturas/01_boton_perfil.png)
![](capturas/02_ventana_informe.png)

## 2. No aparece la contraseña (RN-01)

Revisamos el informe y los datos que se le pasan. Solo salen el nombre, el usuario, el email y la fecha de registro. La contraseña no aparece en ningún sitio, ni en pantalla ni en el PDF.

✅ Funciona.

## 3. Avatar por defecto (RN-02)

Probamos a generar el informe sin foto de perfil, con la foto vacía y con una foto que no existe. En los tres casos sale el avatar genérico y no da ningún error.

✅ Funciona.

## 4. Los 5 cálculos

Hicimos las cuentas a mano con los datos de prueba y las comparamos con lo que sale en el informe. Por ejemplo, para Siarhei:

| Dato | Cuenta a mano | En el informe |
|---|---|---|
| Total de grupos | 4 | 4 |
| Gasto total | 45,30 + 51,45 + 64,50 = 161,25 € | 161,25 € |
| Grupo con más gasto | Piso Triana (96,75 €) | Piso Triana (96,75 €) |
| Categoría principal | Hogar (64,50 €) | Hogar (64,50 €) |
| Mayor gasto individual | Decoración (64,50 €) | Decoración (64,50 €) |

La compra de 90 € del grupo "Proyecto antiguo" no cuenta porque ese grupo está inactivo, y así debe ser.

También lo comprobamos con Pablo, Elías y Roberto, y todos los datos coinciden.

✅ Funciona.

## 5. Gráfico de queso (RN-04)

El gráfico tiene que tener dos partes: el grupo donde más se ha gastado y el resto. Para Siarhei sale 96,75 € (60 %) y 64,50 € (40 %), que suman los 161,25 € del total.

✅ Funciona.

![](capturas/03_pdf_siarhei.png)

Con Elías, que solo ha gastado en un grupo, el grupo principal ocupa el 100 % del gráfico, como dice la HU.

![](capturas/04_un_solo_grupo.png)

## 6. Usuario sin gastos (RN-05)

Probamos con un usuario que no ha hecho ninguna compra. El informe se abre sin errores, muestra 0,00 €, pone "Sin datos" en los indicadores y, en lugar del gráfico, sale el mensaje "Sin gastos suficientes para generar la gráfica".

✅ Funciona.

![](capturas/05_sin_gastos.png)

## 7. Exportar a PDF (RN-07)

Exportamos el informe a PDF. El PDF sale igual que en pantalla: con el avatar, los datos, los importes y el gráfico de queso (se puede ver en la captura de la prueba 5).

✅ Funciona.

---

## Conclusión

Todas las pruebas han salido bien. El informe del perfil no muestra la contraseña, pone el avatar por defecto si no hay foto, calcula bien los 5 datos, el gráfico de queso suma el 100 %, funciona sin gastos y el PDF sale igual que en pantalla.
