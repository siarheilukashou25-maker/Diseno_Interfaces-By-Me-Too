# Pruebas de la HU-002: ordenar el informe de grupos y gastos

**Tarea:** T-06
**Fecha:** 17/12/2026
**Usuario con el que probamos:** Siarhei

En estas pruebas comprobamos que el informe de grupos y gastos se puede ordenar de distintas formas, que los totales no cambian al cambiar el orden y que el PDF sale igual que lo que se ve en pantalla.

| Prueba | ¿Funciona? |
|---|:---:|
| Orden alfabético | ✅ |
| Mayor gasto personal | ✅ |
| Menor gasto personal | ✅ |
| Empates con 0,00 € | ✅ |
| Cambiar la fecha | ✅ |
| Los totales no cambian | ✅ |
| Exportar a PDF | ✅ |

---

## 1. Orden alfabético

Elegimos "Alfabético (A–Z)" en el desplegable de Orden. Los grupos salen ordenados de la A a la Z, y también probamos nombres con tildes y con ñ.

✅ Funciona.

![](capturas/03_alfabetico.png)

## 2. Mayor gasto personal

Elegimos "Mayor gasto personal". Primero sale Piso Triana, que es donde más ha gastado Siarhei (96,75 €), y al final los grupos en los que no ha gastado nada.

✅ Funciona.

![](capturas/04_mayor_gasto.png)

## 3. Menor gasto personal

Elegimos "Menor gasto personal". Ahora sale al revés: primero los de 0,00 € y al final Piso Triana.

✅ Funciona.

![](capturas/05_menor_gasto.png)

## 4. Empates con 0,00 €

Pusimos las fechas del 16/12 al 16/12, un día en el que no hay compras, así que todos los grupos quedan a 0,00 €. Cuando hay empate, los grupos tienen que salir por orden alfabético, y así es, tanto con "mayor" como con "menor" gasto.

✅ Funciona.

![](capturas/06_empates_cero_mayor.png)
![](capturas/07_empates_cero_menor.png)

## 5. Cambiar la fecha

Con "Mayor gasto personal" elegido, cambiamos la fecha "Desde" del 01/09 al 01/10. El informe se actualiza con las fechas nuevas y sigue ordenado por mayor gasto: no se pierde el orden que habíamos elegido.

✅ Funciona.

Antes:
![](capturas/08_antes_cambio_fecha.png)

Después:
![](capturas/10_despues_cambio_fecha.png)

## 6. Los totales no cambian

Exportamos el PDF con los tres órdenes y comparamos los totales del final. En los tres sale lo mismo: 251,25 € de gasto personal y 486,19 € de total. Cambiar el orden solo mueve las filas, no cambia las cuentas.

✅ Funciona.

![](capturas/12_pdf_alfabetico.png)
![](capturas/13_pdf_mayor_gasto.png)
![](capturas/14_pdf_menor_gasto.png)

## 7. Exportar a PDF

Exportamos el informe que teníamos en pantalla. El PDF sale con el mismo orden y los mismos importes que se veían en la ventana.

✅ Funciona.

![](capturas/11_pdf_exportado.png)

---

## Conclusión

Todas las pruebas de este documento han salido bien. La ordenación funciona con los tres criterios, los empates se resuelven por orden alfabético, el orden se mantiene al cambiar las fechas, los totales no cambian y el PDF exportado es igual a lo que se ve en pantalla.
