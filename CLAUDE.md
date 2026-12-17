\# Auth Backend — Instrucciones para Claude Code



\## 1. Descripción del proyecto



Backend del sistema centralizado de autenticación.



\- Nombre de aplicación: `auth`

\- Código de aplicación: `AUTH`

\- Grupo Java: `ar.mirrow`

\- Paquete principal: `ar.mirrow.auth`



\## 2. Tecnologías



\- Java 25.

\- Spring Boot 4.1.1.

\- Gradle 9.7.1.

\- Spring Security.

\- Spring Data JPA / Hibernate.

\- PostgreSQL.

\- Flyway.

\- JWT mediante JJWT 0.12.6.

\- Spring Mail.

\- Springdoc OpenAPI 3.1.0.

\- Lombok.



DB2 está disponible como driver de ejecución para integraciones que lo requieran.



\## 3. Arquitectura y organización



El código se organiza por responsabilidades:



\- `application/dto`: objetos de transferencia de datos.

\- `application/exception`: excepciones y manejo global de errores.

\- `application/mapper`: conversión entre DTO y modelos.

\- `application/service`: lógica de aplicación y casos de uso.

\- `config`: configuración de Spring, CORS, seguridad y OpenAPI.

\- `controller`: endpoints REST.

\- `domain/model`: modelos del dominio.

\- `domain/repository`: contratos de persistencia.

\- `infrastructure/persistence`: entidades JPA, repositorios e implementaciones.

\- `infrastructure/security`: filtros JWT, servicios de tokens y componentes de seguridad.



Respetar la separación de responsabilidades existente. No introducir dependencias entre capas que contradigan los patrones actuales.



\## 4. Persistencia y base de datos



\- Utilizar Spring Data JPA para el acceso a PostgreSQL.

\- Mantener la separación entre modelos de dominio, entidades de persistencia y repositorios.

\- Utilizar Flyway para administrar los cambios del esquema.

\- Las migraciones se encuentran en `src/main/resources/db/migration`.

\- Las migraciones existentes son inmutables una vez aplicadas en entornos compartidos. Para nuevos cambios, crear una migración con una versión posterior.

\- No utilizar `JdbcTemplate` como alternativa a JPA sin una justificación técnica y aprobación.



No modificar datos persistentes ni ejecutar migraciones destructivas sin autorización explícita.



\## 5. Seguridad y autenticación



La aplicación utiliza Spring Security y JWT.



\- La configuración general está en `config/SecurityConfig`.

\- La aplicación utiliza sesiones stateless.

\- El filtro JWT está en `infrastructure/security`.

\- El manejo de errores de autenticación utiliza `JwtAuthenticationEntryPoint`.

\- La autorización a nivel de método está habilitada mediante `@EnableMethodSecurity`.

\- Los endpoints protegidos requieren autenticación.

\- Los endpoints públicos están declarados explícitamente en `SecurityConfig`.



Respetar el mecanismo de autenticación existente y su integración con el sistema centralizado.



No introducir mecanismos alternativos de autenticación, modificar la validación de JWT ni cambiar las reglas de autorización sin analizar previamente sus implicancias.



\## 6. Configuración y variables de entorno



La configuración general se encuentra en:



\- `application.yaml`

\- `application-dev.yaml`

\- `application-prod.yaml`



Las configuraciones sensibles y dependientes del entorno se obtienen mediante variables de entorno.



No incorporar credenciales, tokens, claves secretas ni valores ficticios al código o a los archivos de configuración.



No agregar valores predeterminados para variables obligatorias sin autorización explícita.



Antes de modificar una configuración, verificar sus referencias y el impacto en los distintos entornos.



\## 7. Pruebas y verificaciones



Las pruebas utilizan JUnit y Spring Boot Test.



Ejecutar las verificaciones pertinentes según el alcance del cambio.



No eliminar pruebas ni introducir configuraciones artificiales para conseguir que pasen.



Si una prueba requiere variables de entorno o servicios externos que no están disponibles, informar esa limitación claramente.



\## 8. Convenciones de desarrollo



\- Mantener el lenguaje y las convenciones existentes en el código.

\- Priorizar soluciones simples y mantenibles.

\- Evitar refactorizaciones ajenas al requerimiento.

\- No duplicar lógica existente.

\- No incorporar dependencias sin justificación.

\- No modificar contratos REST sin evaluar el impacto sobre los consumidores.

\- No cambiar nombres, paquetes o estructuras sin necesidad.



\## 9. Git y despliegues



\- Revisar `git status` antes de comenzar.

\- No sobrescribir cambios existentes del usuario.

\- Revisar `git diff` al finalizar.

\- Explicar los archivos modificados y las consecuencias de los cambios.

\- No realizar commits ni pushes sin autorización explícita.

\- No ejecutar despliegues sin autorización explícita.



\## 10. Flujo obligatorio de trabajo



Para cada tarea:



1\. Analizar el problema y el código existente.

2\. Identificar los archivos involucrados y las dependencias.

3\. Presentar un plan concreto de implementación.

4\. Esperar aprobación explícita antes de modificar archivos.

5\. Implementar exclusivamente los cambios aprobados.

6\. Ejecutar las verificaciones pertinentes.

7\. Revisar el resultado mediante `git diff`.

8\. Explicar los cambios realizados y cualquier limitación encontrada.



Si falta información importante, preguntar antes de asumir.



No modificar archivos cuando el usuario solicita solamente una explicación, diagnóstico o análisis.

