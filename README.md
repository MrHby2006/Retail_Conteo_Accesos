# Retail_Conteo_Accesos — Sistema Integral de Gestión Operativa, Turnos y Control de Aforo (Rincón Sur)

## 📋 Descripción del Proyecto
Solución distribuida desarrollada para la tienda departamental **"Rincón Sur"** con el objetivo de diferenciar a los clientes que realizan compras frente a los transeúntes que ingresan al local, permitiendo calcular tasas de conversión reales y optimizar la gestión operativa del personal y los accesos.

El sistema combina una **aplicación móvil nativa en Android (Kotlin + Jetpack Compose)** y un **ecosistema backend basado en microservicios (Spring Boot + Spring Cloud)**.

---

## 👥 Integrantes Involucrados
* **Harol Sarmiento**
* **Marco Diaz**[cite: 1]

---

## ⚙️ Funcionalidades del Sistema

La aplicación adapta sus pantallas y flujos según el rol del usuario autenticado[cite: 1]:

1. **Autenticación, Perfil y Recuperación de Cuenta (`LoginScreen`, `RecuperarContrasenaScreen`, `CambiarContrasenaScreen`, `PerfilScreen`):**
   * Inicio de sesión con validación de credenciales y persistencia de sesión local[cite: 1].
   * Recuperación de contraseña mediante envío de código numérico al correo electrónico registrado (con vigencia de 15 minutos)[cite: 1].
   * Actualización de contraseña y fotografía de perfil en formato Base64[cite: 1].
   * Saludo automático de cumpleaños en pantalla para el personal[cite: 1].

2. **Gestión de Jefatura / Administración (`AdminScreen`, `DivisionScreen`, `EmpleadosScreen`, `FormularioEmpleadoScreen`):**
   * **Estadísticas e Indicadores (`IndicadoresScreen`):** Visualización de afluencia, compras registradas, tasa de conversión (`Compras / Ingresos * 100`), configuración de metas diarias y registro de eventos especiales[cite: 1].
   * **Control de Accesos / Portón (`PortonScreen`):** Apertura y cierre del estado operativo de las entradas en caso de contingencia o fuerza mayor, dejando trazabilidad del responsable[cite: 1].
   * **Gestión de Personal:** Creación, búsqueda y edición de cuentas de trabajadores validando el formato y dígito verificador del RUT chileno (algoritmo Módulo 11)[cite: 1].

3. **Gestión de Turnos y Horarios (`TurnosScreen`, `HorarioScreen`):**
   * Planificación, asignación y edición de turnos por fecha, puesto y franja horaria[cite: 1].
   * Clonación rápida de jornadas entre días y publicación masiva con notificaciones automáticas por correo electrónico[cite: 1].
   * Consulta de horario individual para el trabajador con alarmas locales exactas (`AlarmManager`) previas al inicio del turno[cite: 1].
   * Flujo completo de solicitudes de cambio/intercambio de turno (creación por parte del trabajador y aprobación/rechazo por la administración)[cite: 1].

4. **Control de Aforo / Observación de Ingresos (`PortonScreen`):**
   * Registro rápido de visitantes que ingresan a la tienda (habilitado únicamente mientras el portón esté abierto), categorizando **rango etario, altura estimada, color de vestimenta superior y tipo de compañía**[cite: 1].
   * Anulación trazable de registros erróneos con motivo de auditoría sin eliminación física[cite: 1].

5. **Registro de Compras y Conversión (`RegistrosClientesScreen`):**
   * Registro de boletas/compras efectuadas en caja asociando monto y detalle de la operación diaria para alimentar los indicadores de conversión[cite: 1].

---

## 🏗️ Arquitectura y Código Fuente

El repositorio está organizado en dos componentes principales[cite: 1]:

* **`/App Android` (`com.example.rentail_conteo`):** Aplicación móvil desarrollada en Kotlin, Jetpack Compose (Material Design 3), arquitectura MVVM con `StateFlow`, Retrofit 2 + OkHttp, persistencia local híbrida (`SQLite` mediante `RinconSurDbHelper` + `SharedPreferences`) y alarmas locales[cite: 1].
* **`/Microservicios` (`cl.rinconsur`):** Arquitectura distribuida en Java 17 y Spring Boot 3.x bajo el patrón *Database-per-Service* (PostgreSQL) y orquestada con Docker Compose[cite: 1]:
  * `eureka-server` (Puerto `8761`): Registro y descubrimiento dinámico de servicios[cite: 1].
  * `api-gateway` (Puerto `8080`): Enrutamiento centralizado (`/api/**`)[cite: 1].
  * `ms-usuarios` (Puerto `8081`): Autenticación, recuperación de claves, empleados, roles y permisos (`db_usuarios`)[cite: 1].
  * `ms-accesos` (Puerto `8082`): Estado del portón, conteo de ingresos y catálogos demográficos (`db_accesos`)[cite: 1].
  * `ms-turnos` (Puerto `8083`): Planificación, publicación, copia diaria y solicitudes de cambio de turnos (`db_turnos`)[cite: 1].
  * `ms-reportes` (Puerto `8084`): Compras, metas de conversión, eventos del día e indicadores consolidados (`db_reportes`)[cite: 1].
  * `ms-notificaciones` (Puerto `8085`): Despacho de correos transaccionales individuales y masivos (`db_notificaciones`)[cite: 1].

---

## 🔌 Endpoints Utilizados (Propios y Externos)

Todas las peticiones desde la app Android se enrutan a través del **API Gateway** (`http://<HOST>:8080/api/...`)[cite: 1]:

### Endpoints Propios (Microservicios REST)

| Microservicio | Método | Endpoint | Descripción |
| :--- | :--- | :--- | :--- |
| **ms-usuarios** | `POST` | `/api/auth/login` | Autenticación de usuario con correo y contraseña |
| **ms-usuarios** | `POST` | `/api/auth/recuperar` | Solicitud de código de recuperación por correo |
| **ms-usuarios** | `POST` | `/api/auth/restablecer` | Restablecimiento de contraseña mediante código |
| **ms-usuarios** | `GET / POST / PUT` | `/api/usuarios` · `/api/usuarios/{id}` | Listado, creación y actualización de empleados/perfil |
| **ms-usuarios** | `PUT` | `/api/usuarios/{id}/contrasena` | Cambio de contraseña de usuario autenticado |
| **ms-usuarios** | `GET` | `/api/roles` | Consulta de roles y permisos |
| **ms-accesos** | `GET / PUT` | `/api/accesos/estado` | Consulta y cambio de estado del portón (abierto/cerrado) |
| **ms-accesos** | `GET` | `/api/ingresos/catalogos` | Catálogos de rango etario, altura, color y compañía |
| **ms-accesos** | `POST` | `/api/ingresos` | Registro de ingreso de visitante con atributos |
| **ms-accesos** | `PUT` | `/api/ingresos/{id}/anular` | Anulación lógica y trazable de un ingreso |
| **ms-turnos** | `GET / POST` | `/api/turnos` | Consulta y creación/asignación de turnos |
| **ms-turnos** | `POST` | `/api/turnos/publicar` | Publicación de turnos y envío de correos masivos |
| **ms-turnos** | `POST` | `/api/turnos/copiar-dia` | Clonación de turnos de una fecha a otra |
| **ms-turnos** | `GET / POST` | `/api/solicitudes` | Consulta y creación de solicitudes de cambio de turno |
| **ms-turnos** | `PUT` | `/api/solicitudes/{id}/resolver` | Aprobación o rechazo de solicitud de cambio |
| **ms-reportes** | `GET / POST` | `/api/compras` | Consulta y registro de compras en tienda |
| **ms-reportes** | `GET` | `/api/reportes/indicadores` | Consolidado de afluencia, compras y tasa de conversión |
| **ms-reportes** | `POST` | `/api/reportes/metas` | Configuración de metas diarias de conversión |
| **ms-reportes** | `POST` | `/api/reportes/eventos` | Registro de eventos diarios que impactan el flujo |
| **ms-notificaciones** | `POST` | `/api/notificaciones/correo` | Envío individual de correo transaccional |
| **ms-notificaciones** | `POST` | `/api/notificaciones/correo-masivo` | Envío masivo de notificaciones de turnos |[cite: 1]

### Servicios e Interfaces Externas
* **Servidor SMTP (JavaMail / Spring Mail):** Utilizado por `ms-notificaciones` para el envío real de códigos de recuperación de contraseña y notificaciones de publicación de turnos[cite: 1].
* **Android System APIs (`AlarmManager` & `BroadcastReceiver`):** Programación nativa de alarmas locales exactas para recordatorios de turnos en el dispositivo[cite: 1].

---

## 🚀 Instrucciones para Ejecutar el Proyecto
La aplicación se puede correr tanto en Android Studio como en un dispositivo Android al descargar la aplicación.

# Links del proyecto
Link Github: https://github.com/MrHby2006/Retail_Conteo_Accesos.git

Link Trello: https://trello.com/invite/b/6ab3ce8619ffab82c6aec0ae/ATTIb53dc84df6aab13c2593f430e634c74a13368E38/retail-conteo-accesos
