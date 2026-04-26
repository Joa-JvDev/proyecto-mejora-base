**Resumen Del Proyecto**
- **Descripción**: Proyecto Spring Boot (Java 17, Maven) que implementa registro y login con Spring Security, JWT y persistencia JPA/MySQL. Este README documenta qué carpetas/archivos se modificaron y cómo probar el flujo de autenticación.

**Estructura y cambios por carpeta**
- **`config`**: Contiene `SecurityConfig.java`.
  - **Qué hace**: Registra la `SecurityFilterChain`, configura endpoints públicos (`/auth/**`, `/login`, `/register`, recursos estáticos) y añade el filtro JWT (`JwtAuthenticationFilter`) antes de `UsernamePasswordAuthenticationFilter`. También provee `PasswordEncoder` y `AuthenticationManager`.

- **`controller`**: Contiene `AuthController.java` y `TemplateController.java`.
  - **`AuthController`**: Maneja vistas web para `/register` y `/login` y un endpoint REST `POST /auth/login` que devuelve JSON con el JWT (`{"token":"<JWT>"}`) cuando las credenciales son válidas.
  - **`TemplateController`**: Controladores auxiliares para rutas de plantillas (redirecciones/landing views).

- **`dto`**: (Si existe) Contiene vistas/DTOs usados por plantillas o APIs para no exponer la entidad completa. Se usó para modelar vistas más seguras de `Usuario` cuando se requiere.

- **`entity`**: Contiene la entidad JPA `Usuario.java`.
  - **Qué cambió**: Mapeo de la tabla `usuario` con campos como `usuLogin`, `password`, `estado`, `rol`, `sucursales`, `nombre`, `usuarioCreo`, `fechaCreo`, `usuarioModifico`, `fechaModifico`.
  - **Nota**: El campo `estado` controla si el usuario está habilitado; `CustomUserDetails.isEnabled()` usa `estado == 1`.

- **`repository`**: Contiene `UsuarioRepository.java`.
  - **Qué hace**: `JpaRepository<Usuario, Long>` con método `Optional<Usuario> findByUsuLogin(String)` utilizado por seguridad y controladores.

- **`security`**: Clases relacionadas con JWT y Spring Security.
  - **`JwtUtil.java`**: Genera y valida tokens JWT (HS256). Actualmente el `SECRET` está en el código: `private final String SECRET = "cambiar_por_valor_secreto_largo_y_seguro";` (mover a variable de entorno en producción). Token expira en 4 horas.
  - **`JwtAuthenticationFilter.java`**: Extrae el header `Authorization: Bearer <token>`, extrae username, valida token contra `UserDetails` y, si es válido, coloca la `Authentication` en el `SecurityContext`.
  - **`CustomUserDetails` / `CustomUserDetailsService`**: Adaptadores entre la entidad `Usuario` y la API `UserDetails` de Spring Security.

- **`service`**: Servicios de negocio (si existen). Aquí se colocan lógicas que no pertenecen a controladores o repositorios. El proyecto puede incluir un servicio para gestionar usuarios y cargas adicionales.

- **`resources/templates`**: Plantillas Thymeleaf: `register.html`, `login.html`, `welcome.html`.
  - **Qué cambió**: Se creó/ajustó un formulario de `register` (sin campo `estado` visible), formulario de `login` y una vista `welcome` para confirmar el acceso web.

- **`resources/application.properties`**:
  - **Qué contiene**: Configuración de datasource apuntando a `jdbc:mysql://localhost:3306/sisrobles` y uso de variables de entorno `DB_USER` / `DB_PASSWORD`. `spring.jpa.hibernate.ddl-auto=update` (útil en desarrollo). `spring.thymeleaf.cache=false` para ver cambios sin reiniciar en desarrollo.

- **`pom.xml`**:
  - **Dependencias añadidas / relevantes**: `spring-boot-starter-security`, `spring-boot-starter-data-jpa`, `mysql-connector-java`, `io.jsonwebtoken:jjwt` (para JWT), `spring-boot-starter-thymeleaf`. `spring-boot-devtools` puede estar presente para desarrollo.

**Flujo JWT - qué esperar y cómo probar**
- **Obtener token**: Usar el endpoint REST `POST /auth/login` con campos `usuLogin` y `password` (form-urlencoded). Si las credenciales son válidas y el usuario tiene `estado == 1`, la respuesta será JSON con el token:

  - Ejemplo con `curl`:
  ```bash
  curl -X POST http://localhost:8080/auth/login -d "usuLogin=juan" -d "password=secreto123"
  # Respuesta: {"token":"<JWT_AQUI>"}
  ```

  - Ejemplo con PowerShell:
  ```powershell
  $resp = Invoke-RestMethod -Uri 'http://localhost:8080/auth/login' -Method Post -Body @{ usuLogin='juan'; password='secreto123' }
  $token = $resp.token
  Write-Output $token
  ```

- **Usar token**: Añadir header `Authorization: Bearer <TOKEN>` en peticiones a endpoints protegidos. El `JwtAuthenticationFilter` validará y poblará la autenticación.

  - Ejemplo con `curl`:
  ```bash
  curl -H "Authorization: Bearer <TOKEN_AQUI>" http://localhost:8080/alguna-ruta-protegida
  ```

**Notas de seguridad y recomendaciones**
- Mover el `SECRET` fuera del código: exportar como variable de entorno y leer en `JwtUtil` (o usar `application.properties`/Vault). Esta es la prioridad para producción.
- Revisar `estado` al registrar usuarios: actualmente el registro web asigna `estado=1` por servidor (usuario activo). Si deseas que nuevos usuarios estén inactivos por defecto, modificar `AuthController.registerSubmit` para no forzar `estado=1`.
- No exponerse token en vistas públicas en producción. Para pruebas es posible mostrarlo en la respuesta REST o en la consola del navegador.

**Comandos rápidos para desarrollo (Windows PowerShell)**
```powershell
# Ejecutar con wrapper maven (en la raíz del proyecto):
.\mvnw.cmd spring-boot:run

# Registrar usuario vía curl (o usar la UI http://localhost:8080/register):
curl -X POST http://localhost:8080/register -d "usuLogin=juan" -d "password=secreto123" -d "nombre=Juan"

# Obtener token:
$resp = Invoke-RestMethod -Uri 'http://localhost:8080/auth/login' -Method Post -Body @{ usuLogin='juan'; password='secreto123' }
$token = $resp.token
Write-Output $token

# Llamar endpoint protegido:
Invoke-RestMethod -Uri 'http://localhost:8080/alguna-ruta-protegida' -Method Get -Headers @{ Authorization = "Bearer $token" }
```

**¿Qué hice y qué podría hacer a continuación?**
- He documentado las carpetas y el flujo JWT / registro-login en este `README.md`.
- Si quieres, puedo:
  - Añadir un endpoint protegido de ejemplo (`GET /api/me`) que devuelva el username actual para verificar token fácilmente.
  - Mover el `SECRET` a `application.properties` o a una variable de entorno y actualizar `JwtUtil` para leerlo.
  - Mostrar cómo devolver el token en la vista web (solo para pruebas).

---
Archivo creado automáticamente para documentar los cambios.
**README de configuración de base de datos**

Este documento recoge los cambios realizados en `src/main/resources/application.properties` y servirá como README base para detallar la configuración que usaremos en todo el proyecto.

**Propósito**: explicar de forma clara cómo la aplicación se conecta a la base de datos local `sisrobles`, cómo ejecutar la aplicación en el entorno local y cómo comprobar que la base de datos responde y devuelve datos.

**Cambios en `application.properties`**
- **`spring.datasource.url`**: `jdbc:mysql://localhost:3306/sisrobles?useSSL=false&serverTimezone=UTC` — la URL apunta a la base de datos local `sisrobles` en el puerto `3306`.
- **`spring.datasource.username`**: se usa variable de entorno `DB_USER` con valor por defecto `root` (`spring.datasource.username=${DB_USER:root}`).
- **`spring.datasource.password`**: se usa variable de entorno `DB_PASSWORD` con valor por defecto vacío (`spring.datasource.password=${DB_PASSWORD:}`).
- **`spring.datasource.driver-class-name`**: `com.mysql.cj.jdbc.Driver` (conector MySQL).
- **`spring.jpa.hibernate.ddl-auto`**: `validate` — la configuración actual valida el esquema contra las entidades JPA; para desarrollo temporalmente se puede usar `update`, pero no es recomendable en producción.
- **`spring.flyway.enabled`**: `false` (migraciones Flyway deshabilitadas por defecto en este archivo).

**Variables de entorno (recomendado)**
- `DB_USER`: usuario de la BD. Por defecto `root` si no se establece.
- `DB_PASSWORD`: contraseña de la BD. Por defecto vacía si no se establece.

No almacenar credenciales en el repositorio. Usar variables de entorno o mecanismos de secretos para entornos distintos a local.

**Cómo ejecutar (CMD, en la raíz del proyecto)**
- Definir variables en la sesión CMD y usar el wrapper Maven incluido (`mvnw.cmd`):
```
set DB_USER=root
set DB_PASSWORD=
mvnw.cmd spring-boot:run
```
- Alternativa para PowerShell (si se prefiere):
```
$env:DB_USER="root"
$env:DB_PASSWORD=""
.\mvnw.cmd spring-boot:run
```

**Cómo comprobar que la BD funciona**
- Comprobación TCP (PowerShell):
```
Test-NetConnection -ComputerName localhost -Port 3306
```
  Resultado esperado: `TcpTestSucceeded : True`.
- Revisión de logs al arrancar la app (señales de conexión correcta):
  - `HikariPool-1 - Starting...` y `HikariPool-1 - Start completed.`
  - `Started SbMzctApplication in ...` (arranque completo)
- Usar Actuator (si está expuesto) para comprobar salud: 
  - `curl http://localhost:8080/actuator/health` → respuesta JSON con `"status":"UP"` y `components.db.status: "UP"` indica que la app conecta y chequea la BD.

**Commands útiles para depurar**
- Guardar log completo al arrancar:
```
mvnw.cmd spring-boot:run > app.log 2>&1
```
- Buscar líneas clave en el log (CMD):
```
type app.log | findstr /I "HikariPool Started ERROR Access denied"
```

**Problemas comunes y soluciones rápidas**
- `Access denied for user 'root'@'localhost'`: la credencial es incorrecta o el usuario no tiene permisos. Verificar usuario/contraseña y permisos en MySQL.
- `validate` falla (Hibernate): significa que las tablas esperadas no existen o no coinciden; para desarrollo temporal se puede cambiar a `spring.jpa.hibernate.ddl-auto=update` o crear las tablas manualmente/migraciones.
- `mysql` no está en PATH: el proyecto usa el wrapper `mvnw.cmd`, no es obligatorio tener cliente `mysql` instalado.

**Uso de este README**
Este documento será el README base que usamos para detallar la configuración de base de datos y las convenciones relacionadas en todo el proyecto. Cualquier cambio relevante en `application.properties` o en la forma de desplegar/conectar la BD deberá actualizarse aquí.

Si deseas que añada más secciones (ej. cómo configurar entornos remotos, variables para Docker, o ejemplos de migraciones Flyway), indícalo y las agrego.
