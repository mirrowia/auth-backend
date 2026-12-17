\# Auth Backend â€” Instrucciones para Claude Code



\## 1. DescripciÃ³n del proyecto



Backend del sistema centralizado de autenticaciÃ³n.



\- Nombre de aplicaciÃ³n: `auth`

\- CÃ³digo de aplicaciÃ³n: `AUTH`

\- Grupo Java: `ar.mirrow`

\- Paquete principal: `ar.mirrow.auth`



\## 2. TecnologÃ­as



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



DB2 estÃ¡ disponible como driver de ejecuciÃ³n para integraciones que lo requieran.



\## 3. Arquitectura y organizaciÃ³n



El cÃ³digo se organiza por responsabilidades:



\- `application/dto`: objetos de transferencia de datos.

\- `application/exception`: excepciones y manejo global de errores.

\- `application/mapper`: conversiÃ³n entre DTO y modelos.

\- `application/service`: lÃ³gica de aplicaciÃ³n y casos de uso.

\- `config`: configuraciÃ³n de Spring, CORS, seguridad y OpenAPI.

\- `controller`: endpoints REST.

\- `domain/model`: modelos del dominio.

\- `domain/repository`: contratos de persistencia.

\- `infrastructure/persistence`: entidades JPA, repositorios e implementaciones.

\- `infrastructure/security`: filtros JWT, servicios de tokens y componentes de seguridad.



Respetar la separaciÃ³n de responsabilidades existente. No introducir dependencias entre capas que contradigan los patrones actuales.



\## 4. Persistencia y base de datos



\- Utilizar Spring Data JPA para el acceso a PostgreSQL.

\- Mantener la separaciÃ³n entre modelos de dominio, entidades de persistencia y repositorios.

\- Utilizar Flyway para administrar los cambios del esquema.

\- Las migraciones se encuentran en `src/main/resources/db/migration`.

\- Las migraciones existentes son inmutables una vez aplicadas en entornos compartidos. Para nuevos cambios, crear una migraciÃ³n con una versiÃ³n posterior.

\- No utilizar `JdbcTemplate` como alternativa a JPA sin una justificaciÃ³n tÃ©cnica y aprobaciÃ³n.



No modificar datos persistentes ni ejecutar migraciones destructivas sin autorizaciÃ³n explÃ­cita.



\## 5. Seguridad y autenticaciÃ³n



La aplicaciÃ³n utiliza Spring Security y JWT.



\- La configuraciÃ³n general estÃ¡ en `config/SecurityConfig`.

\- La aplicaciÃ³n utiliza sesiones stateless.

\- El filtro JWT estÃ¡ en `infrastructure/security`.

\- El manejo de errores de autenticaciÃ³n utiliza `JwtAuthenticationEntryPoint`.

\- La autorizaciÃ³n a nivel de mÃ©todo estÃ¡ habilitada mediante `@EnableMethodSecurity`.

\- Los endpoints protegidos requieren autenticaciÃ³n.

\- Los endpoints pÃºblicos estÃ¡n declarados explÃ­citamente en `SecurityConfig`.



Respetar el mecanismo de autenticaciÃ³n existente y su integraciÃ³n con el sistema centralizado.



No introducir mecanismos alternativos de autenticaciÃ³n, modificar la validaciÃ³n de JWT ni cambiar las reglas de autorizaciÃ³n sin analizar previamente sus implicancias.



\## 6. ConfiguraciÃ³n y variables de entorno



La configuraciÃ³n general se encuentra en:



\- `application.yaml`

\- `application-dev.yaml`

\- `application-prod.yaml`



Las configuraciones sensibles y dependientes del entorno se obtienen mediante variables de entorno.



No incorporar credenciales, tokens, claves secretas ni valores ficticios al cÃ³digo o a los archivos de configuraciÃ³n.



No agregar valores predeterminados para variables obligatorias sin autorizaciÃ³n explÃ­cita.



Antes de modificar una configuraciÃ³n, verificar sus referencias y el impacto en los distintos entornos.



\## 7. Pruebas y verificaciones



Las pruebas utilizan JUnit y Spring Boot Test.



Ejecutar las verificaciones pertinentes segÃºn el alcance del cambio.



No eliminar pruebas ni introducir configuraciones artificiales para conseguir que pasen.



Si una prueba requiere variables de entorno o servicios externos que no estÃ¡n disponibles, informar esa limitaciÃ³n claramente.



\## 8. Convenciones de desarrollo



\- Mantener el lenguaje y las convenciones existentes en el cÃ³digo.

\- Priorizar soluciones simples y mantenibles.

\- Evitar refactorizaciones ajenas al requerimiento.

\- No duplicar lÃ³gica existente.

\- No incorporar dependencias sin justificaciÃ³n.

\- No modificar contratos REST sin evaluar el impacto sobre los consumidores.

\- No cambiar nombres, paquetes o estructuras sin necesidad.



\## 9. Git y despliegues



\- Revisar `git status` antes de comenzar.

\- No sobrescribir cambios existentes del usuario.

\- Revisar `git diff` al finalizar.

\- Explicar los archivos modificados y las consecuencias de los cambios.

\- No realizar commits ni pushes sin autorizaciÃ³n explÃ­cita.

\- No ejecutar despliegues sin autorizaciÃ³n explÃ­cita.



\## 10. Flujo obligatorio de trabajo



Para cada tarea:



1\. Analizar el problema y el cÃ³digo existente.

2\. Identificar los archivos involucrados y las dependencias.

3\. Presentar un plan concreto de implementaciÃ³n.

4\. Esperar aprobaciÃ³n explÃ­cita antes de modificar archivos.

5\. Implementar exclusivamente los cambios aprobados.

6\. Ejecutar las verificaciones pertinentes.

7\. Revisar el resultado mediante `git diff`.

8\. Explicar los cambios realizados y cualquier limitaciÃ³n encontrada.



Si falta informaciÃ³n importante, preguntar antes de asumir.



No modificar archivos cuando el usuario solicita solamente una explicaciÃ³n, diagnÃ³stico o anÃ¡lisis.
