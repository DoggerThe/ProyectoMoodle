# MoodleApp

Aplicación nativa para Android (Java) que actúa como cliente ligero de una plataforma **Moodle**, consumiendo sus **Web Services (REST)**. Permite iniciar sesión con una cuenta de Google (validada contra los usuarios de Moodle), ver los cursos en los que estás inscrito, revisar actividades (tareas y foros), entregar tareas y participar en discusiones de foro.

## Contenido

- [Características](#características)
- [Requisitos](#requisitos)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Configuración](#configuración)
  - [1. Conexión con Moodle (IP/URL y token)](#1-conexión-con-moodle-ipurl-y-token)
  - [2. Inicio de sesión con Google (Firebase)](#2-inicio-de-sesión-con-google-firebase)
- [Compilar y ejecutar](#compilar-y-ejecutar)
- [Flujo de uso](#flujo-de-uso)
- [Seguridad y buenas prácticas](#seguridad-y-buenas-prácticas)
- [Solución de problemas](#solución-de-problemas)

## Características

- Inicio de sesión con Google (Credential Manager / Google Identity), validado contra `core_user_get_users_by_field` de Moodle.
- Listado de cursos matriculados (`core_enrol_get_users_courses`).
- Listado de actividades de un curso: tareas y foros (`core_course_get_contents`).
- Detalle y entrega de tareas de texto en línea (`mod_assign_get_assignments`, `mod_assign_save_submission`, `mod_assign_submit_for_grading`).
- Listado de discusiones de un foro y sus mensajes, con opción de responder (`mod_forum_get_forum_discussions`, `mod_forum_get_discussion_posts`, `mod_forum_add_discussion_post`).

## Requisitos

- [Android Studio](https://developer.android.com/studio) (recomendado, última versión estable).
- JDK 11.
- Android SDK con `compileSdk`/`targetSdk` 36 instalado (Android Studio lo puede descargar automáticamente).
- Un sitio Moodle accesible desde el dispositivo/emulador, con los **servicios web** habilitados.
- Un proyecto de [Firebase](https://console.firebase.google.com/) con el proveedor **Google** habilitado (para el login).

## Estructura del proyecto

```
app/src/main/java/com/example/moodleapp/
├── LoginActivity.java        # Login con Google + validación de correo en Moodle
├── MoodleApi.java            # Cliente HTTP hacia el REST de Moodle (URL + token)
├── CursosActivity.java       # Lista de cursos del usuario
├── ActividadesActivity.java  # Lista de actividades (tareas/foros) de un curso
├── TareaActivity.java        # Detalle y entrega de una tarea
├── ForoActivity.java         # Lista de discusiones de un foro
├── DiscusionActivity.java    # Mensajes de una discusión + responder
└── UiUtils.java              # Utilidades de UI (insets, divisores de lista)
```

## Configuración

### 1. Conexión con Moodle (IP/URL y token)

La app se conecta a Moodle mediante el archivo:

```
app/src/main/java/com/example/moodleapp/MoodleApi.java
```

```java
public static final String BASE  = "http://192.168.1.10/moodle/webservice/rest/server.php";
public static final String TOKEN = "519TokenDeEjemplo2ec";
```

Para apuntar la app a **tu propio Moodle**, cambia estas dos constantes:

- **`BASE`**: URL completa hasta `webservice/rest/server.php` de tu instalación de Moodle. Ejemplos:
  - Servidor en tu red local: `http://192.168.1.X/moodle/webservice/rest/server.php`
  - Servidor con dominio y HTTPS: `https://tu-dominio.com/webservice/rest/server.php`
  - Emulador de Android accediendo a un Moodle corriendo en tu propia PC: usa `http://10.0.2.2/...` en vez de `localhost`/`127.0.0.1`.
- **`TOKEN`**: token de acceso a los servicios web de un usuario de Moodle. Para generarlo:
  1. Entra a Moodle como **administrador**.
  2. Ve a *Administración del sitio → Extensiones (Plugins) → Servicios web → Vista general* y habilita **"Habilitar servicios web"** y el protocolo **REST**.
  3. En *Servicios web → Gestionar tokens* (o *Crear token*), genera un token para el usuario que usará la app, asociado a un servicio externo que tenga habilitadas las funciones que usa esta app (`core_user_get_users_by_field`, `core_enrol_get_users_courses`, `core_course_get_contents`, `mod_assign_get_assignments`, `mod_assign_save_submission`, `mod_assign_submit_for_grading`, `mod_forum_get_forum_discussions`, `mod_forum_get_discussion_posts`, `mod_forum_add_discussion_post`).
  4. Copia el token generado y pégalo en `TOKEN`.

> El `AndroidManifest.xml` tiene `android:usesCleartextTraffic="true"` para permitir conexiones `http://` (útil en redes locales/desarrollo). Si tu Moodle usa HTTPS, puedes quitar ese atributo o dejarlo (no afecta a HTTPS).

### 2. Inicio de sesión con Google (Firebase)

El login usa Google Identity + Firebase Auth y necesita su propia configuración:

1. Crea (o usa) un proyecto en la [consola de Firebase](https://console.firebase.google.com/).
2. Agrega una app Android con el `applicationId` **`com.example.moodleapp`** (o el que definas en `app/build.gradle.kts`) y descarga el archivo `google-services.json` generado.
3. Reemplaza el archivo `app/google-services.json` de este proyecto por el tuyo.
4. En Firebase, ve a *Authentication → Sign-in method* y habilita el proveedor **Google**.
5. Registra el/los **SHA-1** (y SHA-256 si aplica) de tu keystore de firma (debug y/o release) en la configuración del proyecto Android dentro de Firebase; luego vuelve a descargar `google-services.json` si lo generaste antes de este paso.
6. El `default_web_client_id` que usa `LoginActivity.java` se genera automáticamente a partir de `google-services.json`, no requiere edición manual.

> Ten en cuenta que el correo autenticado con Google debe existir como usuario en Moodle (se valida con `core_user_get_users_by_field`); si no coincide ningún usuario, el login mostrará "correo no registrado".

## Compilar y ejecutar

Con Android Studio:

1. Abre la carpeta del proyecto en Android Studio.
2. Deja que Gradle sincronice las dependencias.
3. Ejecuta la app en un emulador o dispositivo físico con el botón ▶️ (Run).

Desde línea de comandos (Windows):

```powershell
.\gradlew.bat assembleDebug
```

El APK generado queda en `app/build/outputs/apk/debug/`.

## Flujo de uso

1. **Login**: el usuario inicia sesión con su cuenta de Google.
2. **Cursos**: se listan los cursos en los que está matriculado el usuario (o `userid` de prueba si el correo no trae un id real).
3. **Actividades**: al entrar a un curso se listan sus tareas y foros.
4. **Tarea**: muestra nombre, fecha de entrega y descripción; permite escribir una respuesta de texto y entregarla.
5. **Foro → Discusión**: lista discusiones de un foro, permite entrar a una y responder con un nuevo mensaje.

## Solución de problemas

- **"Red: ..." o timeouts al cargar cursos/actividades**: revisa que `BASE` sea alcanzable desde el dispositivo/emulador (usa `10.0.2.2` en el emulador para referirte al `localhost` de tu PC) y que el token no haya expirado o sido revocado.
- **"Credencial no reconocida" / error de login**: verifica que `google-services.json` corresponda al mismo proyecto de Firebase donde habilitaste el proveedor Google, y que el SHA-1 de tu firma esté registrado ahí.
- **"Tu correo no está registrado en Moodle"**: el usuario debe existir en Moodle con ese correo exacto; créalo o corrígelo desde la administración de usuarios de Moodle.
- **Respuestas con `"exception"` al entregar tarea o publicar en el foro**: normalmente indica permisos insuficientes del usuario del token, la tarea/foro no acepta ese tipo de envío, o falta habilitar la función correspondiente en el servicio externo de Moodle.
