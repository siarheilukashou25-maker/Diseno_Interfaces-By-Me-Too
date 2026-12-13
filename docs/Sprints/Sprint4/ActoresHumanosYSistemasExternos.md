# Actores humanos y sistemas externos — By Me Too! (aplicación de escritorio, Desarrollo de Interfaces)

> Tarea 1.1 · Identificación de perfiles (#273)
> Aplicación de escritorio en Java Swing con informes JasperReports.
> Se aplican los mismos criterios acordados en el equipo: sin dueño de grupo (quien crea el grupo es administrador) y sin perfiles de administración del sistema ni moderación (lo hace el equipo desde el entorno de desarrollo).

---

## 1. Actores humanos

| ID | Perfil | Descripción y objetivos principales | Nivel de privilegios / alcance |
| ----- | ----- | ----- | ----- |
| **USR-01** | Usuario no registrado | Persona que abre la aplicación de escritorio sin tener cuenta. Su objetivo es registrarse o iniciar sesión desde la pantalla de acceso. | Solo la pantalla de acceso (`LoginView`): iniciar sesión, registrarse y recuperar la contraseña. |
| **USR-02** | Usuario registrado | Persona con cuenta que ha iniciado sesión. Sus objetivos son consultar y editar su perfil, crear grupos o unirse a ellos, y generar el informe resumen de su perfil (HU-003). | Lectura y escritura solo sobre su propio perfil. Sin acceso a grupos de terceros. |
| **USR-03** | Miembro de grupo | Integrante normal de un grupo. Sus objetivos son consultar las compras y los repartos del grupo, registrar compras, y generar los informes de sus grupos y gastos (HU-001, HU-002) y el informe del grupo (HU-004). | Lectura de toda la información del grupo. Escritura limitada a sus propias compras y a marcar sus pagos. No gestiona miembros ni elimina el grupo. |
| **USR-04** | Administrador de grupo | Quien crea el grupo, o un miembro al que un administrador le da este permiso. Sus objetivos son gestionar los miembros, corregir compras y cerrar los periodos de liquidación, además de todo lo que hace un miembro. | Todos los permisos del miembro más la gestión del grupo: añadir y quitar miembros, nombrar administradores, corregir compras de otros y eliminar el grupo. Todos los administradores tienen el mismo nivel. |
| **USR-05** | Usuario suscriptor (Pro) | Usuario registrado con la suscripción de pago activa. Su objetivo es usar las funciones Pro: sin anuncios y con más grupos activos que en el plan gratuito. | Los mismos permisos que su rol en cada grupo (miembro o administrador) más las funciones Pro. La suscripción no da permisos extra sobre los grupos. |

En los informes, cada usuario solo ve sus propios datos y los de los grupos a los que pertenece (RN-01 de HU-001), y nunca se muestran contraseñas (RN-01 de HU-003 y HU-004).

---

## 2. Sistemas externos

| ID | Sistema | Descripción y objetivos principales | Nivel de privilegios / alcance |
| ----- | ----- | ----- | ----- |
| **SYS-01** | Fuente de datos de la aplicación | Proporciona usuarios, grupos, miembros y compras. En el sprint 4 son datos de prueba dentro de la clase `Modelo`; más adelante se sustituirán por la base de datos real sin cambiar las vistas ni los informes. | Solo se consultan los datos del usuario autenticado y de sus grupos. |
| **SYS-02** | Sistema de archivos del equipo | Guarda los informes exportados en formato PDF en la carpeta que elige el usuario (`JFileChooser`). | Solo escritura del archivo PDF que el usuario decide guardar. No lee otros archivos. |
| **SYS-03** | Servicio de impresión del sistema operativo | Imprime un informe desde la barra de herramientas del visor (`JRViewer`). | Solo recibe el documento que el usuario manda imprimir. |
| **SYS-04** | Pasarela de pagos de la suscripción (por ejemplo, Stripe Checkout) | Gestiona el cobro, la renovación y la cancelación de la suscripción Pro desde el escritorio. La aplicación abre la página de pago de la pasarela en el navegador. | Solo recibe el identificador del producto y del cliente. Los datos de la tarjeta los gestiona la pasarela y nunca pasan por By Me Too!. La aplicación solo consulta el estado de la suscripción (activa, caducada o cancelada). |
| **SYS-05** | Servidor de anuncios | Muestra anuncios en banner en el plan gratuito como fuente de ingresos. Los suscriptores Pro (USR-05) no ven anuncios. La aplicación descarga el anuncio por HTTPS y lo muestra en un panel de la ventana. | Solo recibe datos técnicos (sistema operativo e idioma) y, con el consentimiento del usuario (RGPD), un identificador anónimo. Sin acceso a grupos, compras, importes ni datos personales. |
| **SYS-06** | Aplicaciones del sistema para compartir (portapapeles, correo, navegador) | Permite enviar el enlace de invitación a un grupo: copiarlo al portapapeles, abrir el cliente de correo o abrir WhatsApp Web en el navegador (`java.awt.Desktop`). | Solo recibe el texto o enlace que el usuario decide compartir. Sin acceso a los datos de la aplicación. |

JasperReports no aparece como sistema externo porque es una librería incluida dentro de la aplicación, no un sistema independiente.

---

## 3. Matriz de interacción: perfil × acción

✅ Permitido · 🔸 Permitido con límites (ver notas) · ❌ No permitido

| Acción | USR-01 No registrado | USR-02 Registrado | USR-03 Miembro | USR-04 Admin. grupo | USR-05 Suscriptor |
| ----- | :---: | :---: | :---: | :---: | :---: |
| Iniciar sesión o registrarse | ✅ | — | — | — | — |
| Ver y editar su propio perfil | ❌ | ✅ | ✅ | ✅ | ✅ |
| Crear un grupo (pasa a ser administrador) | ❌ | 🔸 ² | 🔸 ² | 🔸 ² | ✅ |
| Ver compras, repartos y resumen del grupo | ❌ | ❌ | ✅ | ✅ | 🔸 ³ |
| Registrar una compra | ❌ | ❌ | ✅ | ✅ | 🔸 ³ |
| Editar o eliminar sus propias compras | ❌ | ❌ | ✅ | ✅ | ✅ |
| Corregir compras de otros miembros | ❌ | ❌ | ❌ | ✅ | 🔸 ³ |
| Marcar su propio pago como realizado | ❌ | ❌ | ✅ | ✅ | 🔸 ³ |
| Invitar miembros compartiendo un enlace (SYS-06) | ❌ | ❌ | ❌ | ✅ | 🔸 ³ |
| Añadir o quitar miembros | ❌ | ❌ | ❌ | ✅ | 🔸 ³ |
| Nombrar o quitar administradores | ❌ | ❌ | ❌ | ✅ | 🔸 ³ |
| Eliminar el grupo | ❌ | ❌ | ❌ | ✅ | 🔸 ³ |
| Generar el informe "Grupos y gastos" con filtro de fechas y orden (HU-001, HU-002) | ❌ | 🔸 ¹ | ✅ | ✅ | ✅ |
| Generar el informe resumen de su perfil (HU-003) | ❌ | ✅ | ✅ | ✅ | ✅ |
| Generar el informe de actividad del grupo (HU-004) | ❌ | ❌ | ✅ | ✅ | 🔸 ³ |
| Exportar un informe a PDF (SYS-02) | ❌ | ✅ | ✅ | ✅ | ✅ |
| Imprimir un informe (SYS-03) | ❌ | ✅ | ✅ | ✅ | ✅ |
| Contratar o cancelar la suscripción Pro (SYS-04) | ❌ | ✅ | ✅ | ✅ | ✅ |
| Usar funciones Pro (sin anuncios, más grupos activos) | ❌ | ❌ | ❌ | ❌ | ✅ |
| Ver anuncios (SYS-05) | ❌ | ✅ | ✅ | ✅ | ❌ |

**Notas**
1. Si el usuario todavía no pertenece a ningún grupo, el informe se genera sin filas.
2. En el plan gratuito, hasta 2 grupos activos; con la suscripción Pro, sin límite.
3. Depende de su rol en cada grupo: como miembro, igual que USR-03; como administrador, igual que USR-04. La suscripción solo añade las funciones Pro.
