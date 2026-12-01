# Master Martini - Android

Aplicación móvil de Master Martini desarrollada con
Kotlin, Jetpack Compose y Android Studio.

La aplicación conserva su interfaz y navegación original,
integrando una arquitectura backend de seis microservicios
distribuidos en tres instancias AWS EC2.

## Tecnologías

- Kotlin.
- Jetpack Compose.
- Android Studio.
- Gradle.
- Retrofit.
- HTTPS.
- Autenticación JWT.
- Alarmas y notificaciones locales.

## Arquitectura

```mermaid
flowchart TD
    A[Aplicación Android]
    A -->|Retrofit / HTTPS / JWT| B[Nginx AWS]
    B --> C[Auth]
    B --> D[Usuarios]
    B --> E[Recetas y videos]
    B --> F[Favoritos]
    B --> G[Cursos]
    B --> H[Notificaciones]
    C --> I[(MySQL)]
    D --> I
    E --> I
    F --> I
    G --> I
    H --> I
```

## Funcionalidades

### Autenticación

- Registro de usuarios.
- Inicio de sesión.
- Validación de formularios.
- Persistencia de sesión.
- Autenticación mediante JWT.

### Perfil

- Consulta del perfil.
- Actualización de datos personales.
- Actualización de información empresarial.
- Persistencia remota mediante el microservicio Usuarios.

### Recetas y videos

- Consulta de categorías.
- Exploración de recetas.
- Consulta de ingredientes y preparación.
- Consulta de videos.
- Catálogo remoto de 24 recetas y 16 videos.

### Favoritos

- Favoritos de recetas, videos y cursos.
- Almacenamiento remoto.
- Aislamiento de información entre usuarios.

### Cursos

- Catálogo de nueve cursos.
- Consulta de lecciones.
- Registro de progreso.
- Sincronización acumulativa del aprendizaje.

### Notificaciones

- Creación y eliminación de recordatorios.
- Persistencia remota de recordatorios.
- Programación local de alarmas.
- Apertura de la aplicación desde una notificación.
- Aislamiento de recordatorios entre cuentas.

El backend almacena los recordatorios y Android programa
las alarmas. No se utiliza un servicio de notificaciones push.

## Backend

La aplicación utiliza el gateway HTTPS:

https://54.196.190.80/

| Microservicio | Puerto interno |
|---|---:|
| Auth | 9101 |
| Usuarios | 9102 |
| Recetas | 9103 |
| Favoritos | 9104 |
| Cursos | 9105 |
| Notificaciones | 9106 |

Los puertos internos no se encuentran expuestos públicamente.
La aplicación accede a los servicios mediante Nginx y HTTPS.

Repositorio backend:

https://github.com/daniel-duoc/Backend-master-martini/tree/microservicios

## Seguridad

- Comunicación HTTPS con el backend.
- Autenticación mediante JWT.
- Validación de formularios.
- Aislamiento de información por usuario.
- Contraseñas protegidas mediante BCrypt en el backend.
- Verificación de identidad mediante JWT en los servicios.

No incluir credenciales reales, tokens ni claves privadas
en el repositorio.

## Instalación y desarrollo

1. Clonar el repositorio.
2. Seleccionar la rama microservicios-interfaz-original.
3. Abrir el proyecto en Android Studio.
4. Sincronizar Gradle.
5. Configurar un emulador o dispositivo Android compatible.
6. Ejecutar la aplicación.

El backend AWS debe estar disponible para utilizar
las funcionalidades remotas.

## Compilación

Desde la raíz del proyecto en Windows:

```powershell
.\gradlew.bat assembleDebug
```

APK generada:

app/build/outputs/apk/debug/app-debug.apk

La APK debug está destinada a pruebas y entrega académica.
No corresponde a una publicación comercial firmada
con una clave de lanzamiento.

## Pruebas

Se realizaron pruebas unitarias y funcionales durante
la integración de la aplicación con los microservicios.

Se verificaron:

- Registro e inicio de sesión mediante HTTPS.
- Consulta y actualización de perfil.
- Recetas y videos.
- Persistencia de favoritos.
- Cursos y progreso.
- Aislamiento entre cuentas.
- Creación y eliminación de recordatorios.
- Recepción de notificaciones con la aplicación cerrada.
- Apertura desde una notificación.

Las diez pruebas manuales finales de alarmas fueron
aprobadas el 1 de diciembre de 2026.

## Limitaciones

- La disponibilidad de las funciones remotas depende
  de la infraestructura AWS.
- Las alarmas dependen de los permisos y restricciones
  del sistema operativo Android.
- No se ha validado la reprogramación de alarmas después
  de reiniciar completamente el dispositivo.
- No se incluye un servicio de notificaciones push.
- La APK de entrega corresponde a una compilación debug.

## Control de versiones

La integración con los seis microservicios se mantiene
en la rama microservicios-interfaz-original.

La rama master se conserva sin modificaciones realizadas
por esta entrega.
