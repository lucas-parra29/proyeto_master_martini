# Master Martini

Aplicación móvil Android desarrollada para **Master Martini Chile SPA**, orientada a entregar contenido educativo y técnico a clientes, emprendedores y profesionales del rubro gastronómico.

El proyecto busca centralizar recetas, cursos y demostraciones técnicas en una aplicación sencilla, accesible y fácil de utilizar.

**Proyecto académico:** DSY1105 – Desarrollo de Aplicaciones Móviles  
**Institución:** Duoc UC  
**Versión actual:** 1.7

## Integrantes

- Daniel Parada
- Lucas Parra
- Sebastián Monsalve

## Objetivo del proyecto

Desarrollar una aplicación móvil que permita a los usuarios acceder a recetas, videos técnicos y cursos relacionados con productos y técnicas gastronómicas.

La aplicación busca mejorar el acceso al contenido, facilitar el aprendizaje y ofrecer una experiencia personalizada mediante perfiles, favoritos y seguimiento del progreso.

## Funcionalidades principales

### Autenticación y usuarios

- Registro de usuarios.
- Inicio y cierre de sesión.
- Validación de datos.
- Autenticación mediante servidor y tokens JWT.
- Recuperación de acceso.
- Sesión persistente.
- Gestión de información del perfil.
- Perfiles empresariales y datos asociados al usuario.

### Inicio y navegación

- Interfaz visual con identidad corporativa Master Martini.
- Navegación inferior entre las secciones principales.
- Acceso directo a recetas, cursos, videos, favoritos y perfil.
- Diseño adaptable a diferentes tamaños de pantalla.

### Recetas

- Catálogo de recetas gastronómicas.
- Imágenes individuales.
- Ingredientes y preparación paso a paso.
- Categorías gastronómicas.
- Información de preparación y dificultad.
- Productos relacionados.

### Videos técnicos

Se incorporaron **11 videos MP4 locales**, almacenados dentro de los recursos de la aplicación.

Videos disponibles:

1. Arroz con leche.
2. Crema de brócoli.
3. Fetuccini con setas.
4. Gratín de papas.
5. Helado artesanal de avellana.
6. Helado de frutos del bosque.
7. Leche asada.
8. Lomo strogonoff.
9. Panna cotta.
10. Pudín de chía.
11. Torta de chocolate y avellana.

**Reproductor integrado con AndroidX Media3 ExoPlayer:**

- Reproducción directamente dentro de la aplicación.
- Reproducción de archivos locales sin depender de YouTube.
- Funcionamiento sin conexión para los videos descargados e incluidos en la aplicación.
- Pausar y reanudar.
- Adelantar y retroceder 10 segundos.
- Barra de progreso interactiva.
- Reproducción desde el inicio.
- Guardado del progreso de reproducción.
- Opción de continuar desde donde quedó el usuario.
- Miniaturas obtenidas desde fotogramas reales de los videos MP4.

### Favoritos

- Guardar recetas, videos y cursos.
- Eliminar contenido guardado.
- Filtros por tipo de contenido.
- Persistencia local mediante Room.
- Sincronización con el backend cuando existe conexión.

Nota: la extracción de miniaturas reales está implementada para el catálogo de Explorar. Su integración completa en las tarjetas de videos de Favoritos queda pendiente de validación.

### Cursos y aprendizaje

- Catálogo de cursos.
- Lecciones y contenido educativo.
- Seguimiento del progreso.
- Medallas y logros.
- Constancias y certificados PDF académicos.
- Contenido organizado por categorías y niveles.

### Perfil

- Información personal del usuario.
- Edición de datos.
- Fotografía desde cámara o galería.
- Información empresarial.
- Intereses y preferencias.
- Seguimiento del progreso.
- Medallas y certificados.

### Notificaciones

- Recordatorios.
- Notificaciones para apoyar el seguimiento de actividades.

## Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Kotlin | Lenguaje principal |
| Jetpack Compose | Interfaz gráfica |
| Material 3 | Componentes visuales |
| MVVM | Arquitectura |
| Room | Base de datos local |
| Retrofit | Comunicación con API |
| Media3 ExoPlayer | Reproducción de videos |
| Navigation Compose | Navegación |
| KSP | Generación de código |
| JUnit | Pruebas unitarias |
| MockK | Simulación de dependencias |
| JaCoCo | Cobertura de pruebas |

## Arquitectura

El proyecto utiliza el patrón **MVVM (Model - ViewModel)**.

Estructura principal:

```text
app/
 └── src/
     └── main/
         ├── java/com/example/proyectomartini/
         │   ├── data/
         │   │   ├── local/
         │   │   ├── remote/
         │   │   └── repository/
         │   ├── notifications/
         │   ├── ui/
         │   │   ├── navigation/
         │   │   └── screens/
         │   ├── utils/
         │   ├── viewmodel/
         │   └── MainActivity.kt
         │
         └── res/
             ├── drawable/
             ├── mipmap/
             ├── raw/
             └── values/
```

Los videos MP4 se encuentran en:

`app/src/main/res/raw/`

El reproductor y las miniaturas se implementan principalmente en:

- `ReproductorOficial.kt`
- `VideoPlayerScreen.kt`
- `MiniaturasVideos.kt`
- `TutorialesMartini.kt`

## Integración con backend y AWS

El frontend se comunica con el backend mediante Retrofit y autenticación JWT.

Repositorio del backend:

[https://github.com/daniel-duoc/Backend-master-martini](https://github.com/daniel-duoc/Backend-master-martini)

Entre las funcionalidades integradas se encuentran:

- Registro e inicio de sesión.
- Gestión del perfil.
- Recuperación de acceso.
- Gestión de contenidos.
- Gestión de usuarios y roles.
- Sincronización de favoritos.
- Información empresarial.

Principales rutas utilizadas:

| Método | Endpoint | Función |
|---|---|---|
| GET | `/api/me` | Consultar perfil |
| PUT | `/api/me` | Actualizar perfil |
| DELETE | `/api/me` | Eliminar perfil |
| POST | `/api/me/recovery` | Recuperación |
| POST | `/api/auth/reset` | Restablecer acceso |
| GET | `/api/favoritos` | Consultar favoritos |
| POST | `/api/favoritos` | Agregar favorito |
| DELETE | `/api/favoritos/{id}` | Eliminar favorito |

**Importante:** El backend debe estar disponible para iniciar sesión, registrar usuarios y sincronizar información remota. Los videos locales pueden reproducirse sin conexión.

## Requisitos de instalación

- Android Studio compatible con la configuración del proyecto.
- Android SDK 37.
- Gradle 9.6.0.
- Kotlin 2.2.10.
- Android 7.0 o superior (API 24).
- Conexión a internet para las funciones que requieren backend.

## Cómo ejecutar el proyecto

### 1. Clonar el repositorio

```bash
git clone https://github.com/lucas-parra29/proyeto_master_martini.git
```

### 2. Abrir en Android Studio

1. Abrir Android Studio.
2. Seleccionar Open.
3. Elegir la carpeta `proyeto_master_martini`.
4. Esperar la sincronización de Gradle.
5. Seleccionar un emulador o dispositivo Android.

### 3. Configurar el backend

Para utilizar un backend local en el emulador, la dirección predeterminada es:

```text
http://10.0.2.2:8080/
```

Para conectar con un dispositivo físico mediante USB:

```bash
adb reverse tcp:8080 tcp:8080
```

Y compilar utilizando:

```bash
.\gradlew.bat :app:assembleDebug -PmartiniDebugApiUrl=http://127.0.0.1:8080/
```

Para conectar con AWS, utilizar la dirección HTTPS real del backend:

```bash
.\gradlew.bat :app:assembleDebug -PmartiniDebugApiUrl=https://TU_BACKEND/
```

No se deben publicar contraseñas, tokens ni claves privadas dentro del repositorio.

### 4. Compilar la aplicación

Desde la terminal de Android Studio:

```bash
.\gradlew.bat :app:assembleDebug
```

El APK de desarrollo se genera en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Pruebas

Para ejecutar las pruebas unitarias:

```bash
.\gradlew.bat :app:testDebugUnitTest
```

Para generar el informe de cobertura:

```bash
.\gradlew.bat :app:createDebugUnitTestCoverageReport
```

Para comprobar las tareas de cobertura disponibles:

```bash
.\gradlew.bat :app:tasks --all
```

## Identidad visual

La aplicación utiliza una identidad visual inspirada en Master Martini:

- Verde corporativo.
- Dorado.
- Rojo.
- Crema y marfil.
- Tonos chocolate.

Se priorizan textos legibles, navegación sencilla, botones accesibles y una interfaz adaptable.

## Consideraciones

- Los videos técnicos están incorporados como recursos MP4 locales.
- La reproducción utiliza Media3 ExoPlayer.
- Los favoritos utilizan almacenamiento local y sincronización remota.
- Las funciones de autenticación y perfil dependen del backend.
- Las recetas, fotografías y contenidos educativos tienen finalidad académica e ilustrativa y no representan certificaciones oficiales de productos.

## Licencia y propósito

Proyecto desarrollado con fines académicos para Duoc UC, en el contexto de la aplicación Master Martini.

---

**Master Martini – Aprende, crea y desarrolla tu negocio.**