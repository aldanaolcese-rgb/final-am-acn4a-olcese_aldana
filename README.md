# ⏳ TEMPUS – Sistema de Gestión de Turnos y Pacientes

**Trabajo Final – 2026**  
**Materia:** Aplicaciones Móviles  
**Carrera:** Analista de Sistemas  
**Institución:** Instituto Leonardo Da Vinci

---

## 📱 Descripción del proyecto

**Tempus** es una aplicación móvil desarrollada en Android Studio que permite administrar pacientes y organizar turnos de manera sencilla, rápida y eficiente.

El objetivo principal es facilitar la gestión de una agenda de turnos, permitiendo registrar pacientes, programar citas, consultar su estado y visualizar estadísticas generales.

La aplicación utiliza **Firebase Authentication** para gestionar el acceso de usuarios y **Cloud Firestore** para almacenar la información en la nube.

Cada usuario dispone de su propia agenda y sus propios pacientes, manteniendo los datos separados mediante autenticación.

## 🎯 Objetivos

- Desarrollar una aplicación Android con múltiples pantallas conectadas.
- Implementar una interfaz intuitiva y consistente.
- Permitir la administración de pacientes y turnos.
- Incorporar autenticación de usuarios.
- Almacenar y consultar información mediante una base de datos en la nube.
- Implementar navegación entre pantallas e intercambio de información.
- Aplicar validaciones para evitar el ingreso de datos incorrectos.
- Mostrar estadísticas basadas en los turnos registrados.
- Consumir una API REST externa para consultar feriados nacionales argentinos.
- Facilitar la búsqueda de pacientes y la consulta de turnos por fecha y estado.

## ⚙️ Tecnologías utilizadas

| Tecnología | Utilización |
|---|---|
| Java | Desarrollo de la lógica de la aplicación |
| Android Studio | Entorno de desarrollo |
| XML | Diseño de interfaces |
| Firebase Authentication | Registro, inicio y cierre de sesión |
| Cloud Firestore | Almacenamiento de pacientes y turnos |
| Glide | Carga de imágenes desde URL |
| Retrofit | Consumo de la API REST de feriados |
| Gson | Conversión de respuestas JSON a objetos Java |
| Nager.Date | Consulta de feriados nacionales argentinos |
| Material Components | Componentes y botones personalizados |
| SharedPreferences | Almacenamiento de preferencias locales |
| Gradle | Gestión de dependencias y compilación |
| Git y GitHub | Control de versiones |

## ✨ Funcionalidades principales

### 🔐 Autenticación de usuarios

- Registro mediante nombre, correo electrónico y contraseña.
- Inicio de sesión con Firebase Authentication.
- Validación de credenciales.
- Persistencia de la sesión iniciada.
- Cierre de sesión.
- Identificación del usuario mediante su nombre en la pantalla principal.

### 📅 Agenda principal

- Visualización dinámica de la fecha actual.
- Resumen de turnos del día.
- Listado de turnos registrados.
- Ordenamiento de turnos por fecha y hora.
- Filtros de Próximos, Historial y Cancelados.
- Próximos turnos ordenados de forma ascendente; historial y cancelados de forma descendente.
- Mensajes informativos cuando no hay turnos en la categoría seleccionada.
- Restricción de las acciones de confirmación y cancelación a los turnos futuros que correspondan.
- Identificación de turnos pendientes, confirmados y cancelados.
- Confirmación y cancelación de turnos.
- Acceso al formulario para crear nuevos turnos.
- Mensaje informativo cuando no existen turnos para el día.

### 👥 Gestión de pacientes

- Registro de pacientes.
- Consulta de pacientes registrados.
- Búsqueda por nombre, apellido o DNI mientras el usuario escribe.
- Búsqueda sin distinguir mayúsculas, minúsculas ni acentos.
- Filtrado en memoria de los pacientes obtenidos desde Firestore, sin realizar una consulta por cada letra ingresada.
- Edición de información.
- Eliminación de pacientes.
- Visualización de pacientes mediante tarjetas.
- Creación de turnos directamente desde la tarjeta de un paciente.
- Selección automática del paciente al acceder al formulario de turnos desde su tarjeta.

### ➕ Gestión de turnos

- Selección de un paciente registrado.
- Selección de fecha y horario.
- Selección de modalidad presencial o virtual.
- Validación de fechas y horarios futuros.
- Consulta automática de feriados nacionales argentinos al seleccionar una fecha.
- Advertencia informativa si la fecha es feriado, sin impedir el registro del turno.
- Mensaje informativo si no se puede verificar la fecha mediante la API.
- Registro de turnos en Cloud Firestore.
- Asignación del estado inicial **Pendiente**.
- Modificación del estado mediante confirmación o cancelación.

### 📊 Estadísticas

- Cantidad total de turnos.
- Cantidad de turnos confirmados.
- Cantidad de turnos pendientes.
- Cantidad de turnos cancelados.
- Porcentaje de turnos confirmados.
- Distribución de turnos según modalidad presencial o virtual.

Los valores se calculan utilizando la información almacenada en Cloud Firestore.

### ⚙️ Configuración

- Visualización del correo electrónico del usuario autenticado.
- Preferencia local de notificaciones.
- Cierre de sesión.

**Nota:** la opción de notificaciones permite guardar una preferencia local, pero no realiza el envío automático de notificaciones.

---

## 🖥️ Pantallas de la aplicación

El proyecto cuenta con ocho pantallas principales:

| Pantalla | Activity |
|---|---|
| Inicio de sesión | `LoginActivity.java` |
| Registro | `RegistroActivity.java` |
| Agenda | `MainActivity.java` |
| Pacientes | `PacientesActivity.java` |
| Agregar / Editar paciente | `AgregarPacienteActivity.java` |
| Agregar turno | `AgregarTurnoActivity.java` |
| Estadísticas | `EstadisticasActivity.java` |
| Configuración | `ConfiguracionActivity.java` |

Las interfaces se desarrollaron mediante archivos XML y se conectan con sus respectivas Activities escritas en Java.

## 🔄 Flujo de navegación

El funcionamiento general de Tempus sigue el siguiente recorrido:

```text
Inicio de sesión
    │
    ├── Registro de usuario
    │       │
    │       └── Acceso a la aplicación
    │
    └── Agenda principal
            │
            ├── Agregar turno
            │
            ├── Pacientes
            │      ├── Buscar paciente
            │      ├── Agregar paciente
            │      ├── Editar paciente
            │      ├── Eliminar paciente
            │      └── Agregar turno
            │
            ├── Estadísticas
            │
            └── Configuración
                   └── Cerrar sesión
                          │
                          └── Inicio de sesión
```

La navegación principal se realiza mediante una barra inferior con cuatro secciones: **Agenda, Pacientes, Estadísticas y Configuración**.

Para abrir otras pantallas y transferir información se utilizan `Intent` y sus datos adicionales (*extras*).

Por ejemplo, al seleccionar **Agregar turno** desde una tarjeta de paciente, se envía su identificador para que aparezca preseleccionado en el formulario.

---

## 🔥 Integración con Firebase

Tempus utiliza dos servicios principales de Firebase.

### Firebase Authentication

Se encarga de administrar las cuentas de los usuarios.

Permite registrar nuevas cuentas, iniciar sesión, mantener una sesión activa y cerrarla cuando el usuario lo solicite.

Cada usuario registrado posee un identificador único denominado **UID**.

### Cloud Firestore

Es la base de datos NoSQL utilizada para almacenar los pacientes y turnos.

La información se organiza por usuario mediante la siguiente estructura:

```text
usuarios/
    └── {uid}/
         ├── pacientes/
         │    ├── {dniPaciente1}
         │    └── {dniPaciente2}
         │
         └── turnos/
              ├── {idTurno1}
              └── {idTurno2}
```

### Datos de pacientes

Los documentos de pacientes se identifican mediante el DNI y almacenan la información correspondiente a cada paciente.

### Datos de turnos

Cada turno contiene información como:

| Campo | Descripción |
|---|---|
| `pacienteId` | Identificador del paciente |
| `nombrePaciente` | Nombre del paciente |
| `fecha` | Fecha del turno |
| `hora` | Horario del turno |
| `modalidad` | Presencial o Virtual |
| `estado` | Pendiente, Confirmado o Cancelado |

Las fechas se almacenan con formato `yyyy-MM-dd` y los horarios con formato `HH:mm`.

### Seguridad de los datos

Las reglas de Cloud Firestore restringen el acceso a los datos del usuario autenticado.

Se utiliza la siguiente condición:

```javascript
request.auth != null &&
request.auth.uid == userId
```

De esta manera, cada usuario puede consultar y modificar sus propios pacientes y turnos, pero no acceder a los datos de otros usuarios.

---

## 📂 Organización del proyecto

El proyecto se organiza mediante archivos Java, layouts XML y recursos de Android.

```text
app/
│
├── src/main/
│   │
│   ├── java/ar/edu/davinci/demo2026/
│   │   ├── LoginActivity.java
│   │   ├── RegistroActivity.java
│   │   ├── MainActivity.java
│   │   ├── PacientesActivity.java
│   │   ├── AgregarPacienteActivity.java
│   │   ├── AgregarTurnoActivity.java
│   │   ├── EstadisticasActivity.java
│   │   ├── ConfiguracionActivity.java
│   │   └── api/
│   │       ├── Feriado.java
│   │       ├── FeriadosApi.java
│   │       └── RetrofitClient.java
│   │
│   ├── res/
│   │   ├── layout/
│   │   │   └── Archivos XML de las pantallas
│   │   │
│   │   ├── drawable/
│   │   │   └── Imágenes, íconos y fondos
│   │   │
│   │   └── values/
│   │       ├── strings.xml
│   │       ├── colors.xml
│   │       └── dimens.xml
│   │
│   └── AndroidManifest.xml
│
├── google-services.json
└── build.gradle.kts
```

### Organización de recursos

- `strings.xml`: textos utilizados en la aplicación.
- `colors.xml`: colores de la interfaz.
- `dimens.xml`: dimensiones, márgenes y tamaños.
- `drawable`: imágenes, íconos y fondos.
- `layout`: estructura visual de las pantallas.
- Archivos `.java`: lógica de funcionamiento y eventos.

Esta organización permite mantener una interfaz consistente y facilitar futuras modificaciones.

---

## 🎨 Diseño de la interfaz

Tempus utiliza una identidad visual basada en tonos cálidos de beige, rosa y marrón.

Se incorporaron tarjetas con bordes redondeados, botones personalizados, íconos y una barra de navegación inferior.

El diseño busca ofrecer una experiencia sencilla, con una distribución clara de los elementos y acceso directo a las funciones principales.

Las tarjetas de pacientes y turnos utilizan espaciados compactos. En Agenda, la hora se acompaña de un ícono de reloj y un separador vertical. Los estados se distinguen mediante etiquetas de colores: amarillo cálido para Pendiente, verde para Confirmado y rosa para Cancelado.

Los botones de Confirmar y Cancelar se adaptan al espacio disponible: Confirmar utiliza un fondo de color y Cancelar un borde con fondo transparente. Los botones de las tarjetas de pacientes mantienen esquinas redondeadas.

El logo de Tempus incorpora un reloj de arena como representación del tiempo y la organización.

## 🖼️ Carga de imágenes

Se utiliza la biblioteca **Glide** para cargar la imagen de perfil desde una URL externa.

La imagen se obtiene mediante el servicio DiceBear y se genera a partir del identificador del usuario.

Si la imagen no puede cargarse, se utiliza una imagen local de respaldo.

---

## 🌐 Integración con API externa de feriados

Tempus consume la API REST pública de Nager.Date mediante Retrofit y Gson para consultar los feriados de Argentina según el año seleccionado.

**Endpoint utilizado (ejemplo para 2026):**

```http
GET https://nagerholidays.com/api/v4/Holidays/AR/2026
```

Al seleccionar una fecha, la aplicación realiza una petición asíncrona y compara la fecha elegida con los feriados públicos nacionales recibidos en formato JSON. Si encuentra una coincidencia, muestra una advertencia en español debajo del selector de fecha. La advertencia no impide guardar el turno.

Si la consulta falla, se informa que no fue posible verificar el feriado. Las consultas anteriores se cancelan al cambiar de fecha o cerrar la pantalla. No se envían datos personales de pacientes a esta API.

### Clases utilizadas

| Archivo | Responsabilidad |
|---|---|
| `Feriado.java` | Representa los datos de cada feriado recibido |
| `FeriadosApi.java` | Define la petición GET y el parámetro del año |
| `RetrofitClient.java` | Configura la URL base y el conversor Gson |

---

## 🚀 Instalación y ejecución

### Requisitos

- Android Studio.
- JDK compatible con la configuración Gradle del proyecto.
- Emulador Android o dispositivo físico con Android 7.0 (API 24) o superior.
- Conexión a Internet.
- Acceso a los servicios de Firebase utilizados por la aplicación.

### Pasos para ejecutar

**1. Clonar el repositorio**

```bash
git clone URL_DEL_REPOSITORIO
```

También es posible descargar el proyecto como ZIP desde GitHub.

**2. Abrir el proyecto**

Abrir Android Studio y seleccionar **Open**. Luego elegir la carpeta raíz del proyecto.

**3. Sincronizar Gradle**

Esperar a que Android Studio descargue las dependencias y complete la sincronización.

**4. Verificar Firebase**

Comprobar que el archivo `google-services.json` se encuentre dentro de la carpeta `app`.

Este archivo contiene la configuración necesaria para conectar la aplicación con el proyecto Firebase correspondiente.

**5. Ejecutar la aplicación**

Seleccionar un emulador o dispositivo Android compatible y presionar **Run**.

**6. Registrarse o iniciar sesión**

Al iniciar Tempus, el usuario puede crear una cuenta nueva o ingresar con una existente.

Después de autenticarse podrá registrar pacientes, crear turnos y consultar las estadísticas.

### Consideraciones sobre la base de datos

No es necesario instalar una base de datos local ni importar archivos SQL.

Cloud Firestore funciona en la nube y la aplicación se conecta mediante Firebase.

El usuario que ejecute la aplicación puede registrarse y administrar sus propios datos, siempre que el proyecto Firebase y sus servicios permanezcan disponibles.

---

## 🔑 Usuario de demostración

Para facilitar la evaluación del proyecto, se creó una cuenta de prueba con pacientes y turnos ficticios previamente registrados.

**Credenciales de acceso:**

- **Correo electrónico:** [aldana@gmail.com]
- **Contraseña:** [123456]

Con esta cuenta se pueden probar las funcionalidades de la aplicación, incluyendo la gestión de pacientes, la creación y modificación de estados de turnos y la visualización de estadísticas.

También es posible registrar una cuenta nueva desde la pantalla de inicio de sesión.

## 🧪 Pruebas funcionales

Durante el desarrollo se contemplaron los siguientes escenarios:

| Funcionalidad | Comportamiento esperado |
|---|---|
| Registro | Crear una cuenta mediante Firebase |
| Inicio de sesión | Permitir el acceso con credenciales válidas |
| Cierre de sesión | Regresar a la pantalla de acceso |
| Agregar paciente | Guardar el paciente en Firestore |
| Editar paciente | Actualizar la información registrada |
| Eliminar paciente | Eliminar el registro seleccionado |
| Agregar turno | Guardar un turno asociado a un paciente |
| Validar fecha | Impedir turnos con fecha u horario anterior al actual |
| Confirmar turno | Actualizar el estado a Confirmado |
| Cancelar turno | Actualizar el estado a Cancelado |
| Buscar paciente | Filtrar por nombre, apellido o DNI |
| Búsqueda sin acentos | Encontrar coincidencias sin distinguir acentos ni mayúsculas |
| Filtros de Agenda | Separar próximos turnos, historial y cancelados |
| Turnos pasados | No mostrar acciones de confirmación o cancelación |
| Consulta de feriados | Mostrar una advertencia al seleccionar un feriado nacional |
| Fecha no feriada | Ocultar la advertencia al recibir una respuesta válida sin coincidencias |
| Error de API | Informar que no se pudo verificar la fecha |
| Guardar en feriado | Permitir registrar el turno pese a la advertencia |
| Estadísticas | Calcular los resultados a partir de los turnos |
| Separación de usuarios | Impedir el acceso a datos de otras cuentas |



## 📌 Consideraciones finales

Tempus integra interfaces desarrolladas en XML, lógica programada en Java y servicios de Firebase para ofrecer una aplicación funcional de administración de turnos.

El proyecto incorpora navegación entre pantallas, formularios, validaciones, persistencia de información, autenticación, estadísticas, búsqueda de pacientes, filtros de agenda y consumo de una API REST externa.

Además, utiliza Git y GitHub para registrar el proceso de desarrollo y mantener el control de versiones.


**Instituto Leonardo Da Vinci**  
**Analista de Sistemas – Aplicaciones Móviles**  
**Trabajo Final – 2026**
