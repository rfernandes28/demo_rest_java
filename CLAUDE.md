# demo-rest — Proyecto Demo Arquitectura Hexagonal

## Stack
- **Java 21** (Virtual Threads disponibles vía `@EnableVirtualThreads`)
- **Spring Boot 4.0.6** (Spring Framework 7, Jakarta EE 11)
- **JPA/Hibernate** con PostgreSQL (H2 para pruebas)
- **springdoc-openapi 2.8+** para documentación OpenAPI 3
- **Maven** (usar `./mvnw`, no `mvn` directo)

## Comandos esenciales

```bash
# Compilar
./mvnw clean compile

# Ejecutar pruebas
./mvnw test

# Arrancar la aplicación (requiere PostgreSQL corriendo)
./mvnw spring-boot:run

# Empaquetar
./mvnw clean package -DskipTests

# Verificar la API (Swagger UI)
# http://localhost:8080/swagger-ui/index.html
```

## Arquitectura Hexagonal — Estructura de paquetes

```
com.example.demo_rest/
├── dominio/                        # Núcleo — sin dependencias externas
│   ├── modelo/                     # Entidades y Value Objects (Java records)
│   └── puertos/
│       ├── entrada/                # Interfaces que el dominio expone (use cases)
│       └── salida/                 # Interfaces que el dominio necesita (repos, servicios externos)
├── aplicacion/                     # Casos de uso — implementa puertos de entrada
│   └── SaludoService.java
└── infraestructura/                # Adaptadores — implementa puertos de salida, expone entrada
    ├── adaptadores/
    │   ├── entrada/                # REST controllers, consumers de mensajería
    │   └── salida/                 # Repositorios JPA, clientes HTTP, etc.
    └── configuracion/              # Beans de Spring, Swagger, Security, etc.
```

### Regla de dependencias (OBLIGATORIA)
```
infraestructura → aplicacion → dominio
```
- El **dominio** no importa nada de Spring, JPA ni infraestructura.
- La **aplicación** solo puede importar `@Service` de Spring para que el contenedor lo gestione.
- Los **adaptadores REST** inyectan el puerto de entrada (`InputPort`), nunca el servicio directamente.

## Convenciones de código

- **Records Java** para modelos de dominio inmutables: `public record Saludo(String mensaje, String usuario) {}`
- **Inyección por constructor** siempre — nunca `@Autowired` en campo.
- **DTOs separados** en la capa de infraestructura — no exponer el modelo de dominio directamente en la API.
- **Validación** con Jakarta Validation (`@Valid`, `@NotBlank`, `@Size`) en los DTOs de entrada del adaptador REST.
- **Manejo de errores** centralizado con `@RestControllerAdvice`.

## Seguridad — Reglas

- **Nunca** credenciales en `application.properties`. Usar variables de entorno o Spring Config Server.
  ```properties
  spring.datasource.password=${DB_PASSWORD}
  ```
- `spring.jpa.hibernate.ddl-auto=validate` en cualquier entorno que no sea desarrollo puro.
- `spring.jpa.show-sql=false` en producción — usar `logging.level.org.hibernate.SQL=DEBUG` solo en dev.
- Swagger UI debe estar deshabilitado en producción:
  ```properties
  springdoc.swagger-ui.enabled=${SWAGGER_ENABLED:false}
  ```
- Agregar `spring-boot-starter-security` antes de hacer deploy — incluso si es solo para deshabilitar el acceso anónimo a actuator.

## Rendimiento — Reglas

- **HikariCP** (incluido en Spring Boot): configurar `maximum-pool-size` según la carga esperada.
  ```properties
  spring.datasource.hikari.maximum-pool-size=10
  spring.datasource.hikari.connection-timeout=30000
  ```
- **Virtual Threads** (Java 21): habilitar para cargas I/O-bound:
  ```properties
  spring.threads.virtual.enabled=true
  ```
- **N+1 queries**: siempre revisar con `spring.jpa.show-sql=true` en dev antes de hacer merge.
- No usar `FetchType.EAGER` en relaciones JPA — preferir `@EntityGraph` o queries específicas.

## Variables de entorno requeridas

| Variable        | Descripción                    | Ejemplo              |
|-----------------|-------------------------------|----------------------|
| `DB_HOST`       | Host de PostgreSQL             | `localhost`          |
| `DB_PORT`       | Puerto PostgreSQL              | `5432`               |
| `DB_NAME`       | Nombre de la base de datos     | `demo_rest_db`       |
| `DB_USERNAME`   | Usuario de la base de datos    | `admin`              |
| `DB_PASSWORD`   | Contraseña de la base de datos | *(secreto)*          |
| `SWAGGER_ENABLED` | Habilitar Swagger UI         | `true` (solo dev)    |

## Profiles Spring

- `default` / sin perfil: desarrollo local con H2 en memoria
- `dev`: PostgreSQL local, show-sql activado
- `prod`: PostgreSQL, sin show-sql, Swagger deshabilitado, ddl-auto=validate

## Pruebas

- `@SpringBootTest` + `spring-boot-starter-data-jpa-test` para tests de integración con H2.
- `@WebMvcTest` + `spring-boot-starter-webmvc-test` para tests de capa REST sin contexto completo.
- Los servicios de aplicación deben ser testeables con JUnit puro (sin Spring) — el dominio no tiene anotaciones de framework.
