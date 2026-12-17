# Auth Backend

Backend del servicio centralizado de autenticación y autorización de **Mirrow**.

El sistema permite administrar usuarios, aplicaciones y roles, centralizando la autenticación de distintas aplicaciones y proporcionando mecanismos seguros para gestionar las sesiones.

## Características

### Autenticación y sesiones
- Inicio de sesión mediante usuario y contraseña.
- Generación de JWT y refresh tokens.
- Gestión de tokens mediante cookies `HttpOnly`.
- Renovación de sesiones.
- Cierre de sesión y revocación del refresh token.
- Consulta del estado de sesión.
- Obtención de información del usuario autenticado.
- Selección de la aplicación con la que trabaja el usuario.

### Administración
- Gestión de usuarios.
- Gestión de aplicaciones.
- Gestión de roles.
- Asignación de roles a usuarios dentro de aplicaciones.
- Consulta y actualización de los accesos de cada usuario.
- Habilitación y deshabilitación de aplicaciones.
- Eliminación y administración de usuarios.

### Seguridad
- Autenticación basada en JWT.
- Autorización mediante roles y autoridades.
- Control de acceso por aplicación.
- Restricción de operaciones administrativas.
- Validación de datos de entrada.
- Recuperación y restablecimiento de contraseñas.
- Cambio administrativo de contraseñas.

## Tecnologías

- Java 25
- Spring Boot 4.1.1
- Spring Security
- Spring Data JPA
- Spring Validation
- Spring Mail
- Spring Actuator
- JWT (JJWT 0.12.6)
- Flyway
- PostgreSQL
- DB2 (driver disponible)
- Springdoc OpenAPI
- Lombok
- Gradle

## Estructura funcional

El código se organiza bajo el paquete:

`ar.mirrow.auth`

La estructura funcional contempla:

- `controller`: controladores REST.
- `application`: servicios de aplicación y DTOs.
- `domain`: modelos y lógica del dominio.
- `infrastructure`: implementaciones técnicas e integraciones.

La estructura exacta puede variar según la implementación actual del proyecto.

## API REST

Los principales recursos disponibles son:

| Recurso | Ruta | Responsabilidad |
|---|---|---|
| Autenticación | `/api/auth` | Login, logout, refresh y sesión |
| Usuarios | `/api/users` | Administración de usuarios |
| Aplicaciones | `/api/applications` | Administración de aplicaciones |
| Roles | `/api/roles` | Administración de roles |
| Roles de usuarios | `/api/user-application-roles` | Asignación de roles |
| Accesos de usuarios | `/api/users/{userId}/applications` | Gestión de accesos por aplicación |

### Principales operaciones de autenticación

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/auth/login` | Iniciar sesión |
| GET | `/api/auth/session` | Consultar sesión |
| POST | `/api/auth/refresh` | Renovar tokens |
| POST | `/api/auth/logout` | Cerrar sesión |
| GET | `/api/auth/me` | Obtener usuario autenticado |
| POST | `/api/auth/select-application` | Seleccionar aplicación |
| GET | `/api/auth/test` | Verificar autenticación |
| POST | `/api/auth/password-reset/request` | Solicitar recuperación |
| POST | `/api/auth/password-reset/confirm` | Restablecer contraseña |
| PATCH | `/api/auth/users/{id}/password` | Cambiar contraseña administrativamente |

## Seguridad y autorización

El acceso a los recursos se controla mediante roles y autoridades.

Algunos de los controles utilizados son:

- `SUPERADMIN`: rol con privilegios de administración.
- `APP_AUTH`: autoridad que identifica el contexto de la aplicación de autenticación.

Las operaciones administrativas están restringidas para evitar que usuarios de otras aplicaciones puedan administrar la configuración central del sistema.

## Requisitos

- JDK 25.
- Gradle Wrapper incluido en el repositorio.
- Una instancia de base de datos compatible con la configuración del proyecto.
- Configuración de correo electrónico para las funcionalidades de recuperación de contraseñas.

## Ejecución local

Clonar el repositorio:

```bash
git clone https://github.com/mirrowia/auth-backend.git
cd auth-backend
```

Ejecutar la aplicación en Windows:

```powershell
.\gradlew.bat bootRun
```

En Linux o macOS:

```bash
./gradlew bootRun
```

Compilar el proyecto:

```bash
./gradlew build
```

## Configuración

La configuración de la aplicación se administra mediante los archivos de configuración de Spring Boot y las variables de entorno que correspondan.

Antes de ejecutar el backend, configurar:

- Conexión a la base de datos.
- Credenciales de correo electrónico.
- Claves y parámetros de firma de JWT.
- Duración del access token y refresh token.
- Configuración de cookies.
- Orígenes permitidos para CORS.
- Perfiles y parámetros específicos del entorno.

**Importante:** no almacenar contraseñas, claves privadas, secretos JWT ni credenciales reales en el repositorio.

## Documentación de API

El proyecto utiliza Springdoc OpenAPI para documentar los endpoints.

Con la configuración predeterminada de Springdoc, la documentación puede consultarse en:

- Swagger UI: `/swagger-ui/index.html`
- OpenAPI JSON: `/v3/api-docs`

Las rutas pueden variar si se personaliza la configuración.

## Seguridad en producción

La configuración de cookies debe adaptarse al entorno de despliegue.

En particular:

- Utilizar HTTPS.
- Habilitar `Secure` en las cookies.
- Mantener `HttpOnly` para impedir el acceso desde JavaScript.
- Definir adecuadamente `SameSite`, dominio y path.
- Restringir CORS a los orígenes autorizados.
- Proteger las claves de firma y credenciales mediante secretos del entorno.

## Proyecto

**Mirrow — Centralized Authentication Service**

Repositorio: https://github.com/mirrowia/auth-backend

## 👤 Autor

**Andres Isella** – Estudiante de Ingeniería en Sistemas – UTN Campana

Buenos Aires, Argentina