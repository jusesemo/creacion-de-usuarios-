# Repaso — `creacion_de_usuarios_estudio`

## 1) ¿Qué es este proyecto?
Proyecto **Spring Boot** (Java) creado con **Spring Initializr** para practicar una API REST con diseño por capas y siguiendo **SRP (Single Responsibility Principle)**.

## 2) Estructura base (carpetas principales)

- **`pom.xml`**
  - Archivo de Maven.
  - Define dependencias (por ejemplo: `spring-boot-starter-web`) y configuración del build.

- **`src/main/java/`**
  - Código Java de la aplicación.

- **`src/main/resources/`**
  - Configuración (por ejemplo: `application.properties`).

- **`target/`**
  - Salida del build (se genera al compilar/correr).

## 3) Archivo principal: `CreacionDeUsuariosEstudioApplication.java`

- Es el archivo **de arranque** del proyecto.
- Se crea automáticamente al generar el proyecto.
- Tiene `@SpringBootApplication`.
- Su `main` ejecuta:
  - `SpringApplication.run(...)`

### Idea clave
- El `package` de esta clase define el **paquete raíz**.
- Spring hace “component scanning” (descubre controllers/services/etc.) desde ese paquete hacia abajo.

## 4) Controllers (capa HTTP)

### ¿Qué es un Controller?
Una clase con `@RestController` que define **endpoints** (rutas) HTTP.

### `TestController`
- Endpoint:
  - `GET /test`
- Respuesta:
  - Body: `Test Ok`

### Idea clave (lo que debes recordar)
- **La URL la define la anotación**, por ejemplo `@GetMapping("/test")`.
- El nombre del método Java (`test()`) **no define la ruta**.
- El `return` del método se vuelve el **body** de la respuesta HTTP.

## 5) SRP — Single Responsibility Principle

### Regla
Cada clase debe tener **una sola responsabilidad** (un solo motivo de cambio).

### Cómo lo aplicaremos
- **Controller**
  - Solo HTTP (request/response).
  - No valida reglas de negocio profundas.
  - No guarda en archivos/BD.

- **Service**
  - Lógica del caso de uso (ej: crear usuario, listar usuarios).
  - No sabe de HTTP.

- **Validator**
  - Reglas de validación (campos requeridos, formatos).

- **Repository**
  - Persistencia (leer/escribir archivo JSON o BD).

- **Exception**
  - Excepciones propias del dominio (validación, no encontrado, etc.).

## 6) Cómo correr el proyecto (Warp / terminal)

Ubícate en la carpeta donde está el `pom.xml` y ejecuta:

```bash
./mvnw clean spring-boot:run
```

### Cómo saber el puerto
En el log verás algo como:
- `Tomcat started on port 8080 (http)`

## 7) Cómo probar endpoints

- `GET http://localhost:8080/test`
  - Debe devolver: `Test Ok`

## 8) Troubleshooting (problemas típicos)

- **404 Not Found**
  - Revisar que el servidor esté corriendo.
  - Revisar que la URL sea la correcta.
  - Revisar que el controller tenga `@RestController`.

- **Port 8080 already in use**
  - Cerrar el proceso que usa el puerto, o
  - Cambiar puerto en `application.properties`:

```properties
server.port=8081
```

## 9) Próximo objetivo (lo que vamos a construir después)

Construir el módulo de usuarios con SRP:

1. `model/User`
2. `controller/UserController` (endpoints)
3. `service/UserService` (casos de uso)
4. `validator/UserValidator`
5. `repository/UserRepository` (JSON)
6. `exception/*`

---

## Checklist de avance

- [x] Proyecto creado con Spring Initializr
- [x] Dependencias REST agregadas (`spring-boot-starter-web`)
- [x] App levanta con `./mvnw clean spring-boot:run`
- [x] Endpoint simple funcionando (`GET /test`)
- [ ] Crear `User` (model)
- [ ] Crear `UserController`
- [ ] Crear `UserService`
- [ ] Agregar validación y excepciones
- [ ] Persistencia en JSON
