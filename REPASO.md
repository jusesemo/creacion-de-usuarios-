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
- Spring hace "component scanning" (descubre controllers/services/etc.) desde ese paquete hacia abajo.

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

## 9) ¿Qué hemos construido hasta ahora? (Explicación paso a paso)

### 🏗️ ORDEN CORRECTO DE CONSTRUCCIÓN (SRP)

#### Paso 1: MODEL (`User.java`) - Los datos y sus reglas
**¿Por qué primero?** Porque todo lo demás depende de los datos.

```java
package creacion_de_usuarios_estudio.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data  // 🔥 Lombok: genera getters, setters, toString, equals, hashCode automáticamente
@NoArgsConstructor  // 🔥 Lombok: genera constructor vacío
public class User {
    @NotBlank(message = "name is required")  // 🔥 Validación: no puede estar vacío
    private String name;

    @NotBlank(message = "email is required")
    @Email(message = "email must be valid")  // 🔥 Validación: debe tener formato email
    private String email;

    @NotBlank(message = "password is required")
    private String password;

    @NotBlank(message = "role is required")
    private String role;
}
```

**📝 Qué debes recordar:**
- `@Data` → No escribas getters/setters, Lombok lo hace por ti
- `@NotBlank` → Spring valida automáticamente que el campo no esté vacío
- `@Email` → Spring valida que tenga formato de email
- **Model = Datos + Reglas de validación**

---

#### Paso 2: SERVICE (`UserService.java`) - La lógica de negocio
**¿Por qué segundo?** Porque el controller necesita alguien que haga el trabajo.

```java
package creacion_de_usuarios_estudio.service;

import creacion_de_usuarios_estudio.model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service  // 🔥 Le dice a Spring: "esta clase es un servicio, inyéctala donde se necesite"
public class UserService {
    
    // 🔥 Almacenamiento temporal (en memoria) - se pierde al reiniciar
    private final List<User> users = new ArrayList<>();

    // 🔥 Lógica de negocio: crear usuario
    public User create(User user) {
        User created = new User();  // Crear nueva instancia (evita modificar el original)
        created.setName(user.getName());      // Copiar datos uno por uno
        created.setEmail(user.getEmail());
        created.setPassword(user.getPassword());
        created.setRole(user.getRole());

        users.add(created);  // Guardar en memoria
        return created;      // Devolver el creado
    }

    // 🔥 Lógica de negocio: listar todos
    public List<User> findAll() {
        return new ArrayList<>(users);  // Devolver copia (seguridad: no pueden modificar la original)
    }
}
```

**📝 Qué debes recordar:**
- `@Service` → Marca como componente de Spring para inyección automática
- **Service = Lógica de negocio pura** (no sabe de HTTP, no sabe de JSON)
- Lista en memoria = temporal (más adelante cambiaremos por Repository)

---

#### Paso 3: CONTROLLER (`UserController.java`) - La puerta de entrada HTTP
**¿Por qué tercero?** Porque necesita Model y Service ya existentes.

```java
package creacion_de_usuarios_estudio.controller;

import creacion_de_usuarios_estudio.model.User;
import creacion_de_usuarios_estudio.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController  // 🔥 "Esta clase maneja requests HTTP"
@RequestMapping("/users")  // 🔥 "Base URL: /users"
public class UserController {

    private final UserService userService;  // 🔥 Dependencia que necesita

    // 🔥 Inyección por constructor (Spring crea UserService y lo inyecta automáticamente)
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // 🔥 Endpoint POST: crear usuario
    @PostMapping
    public User create(@Valid @RequestBody User user) {
        return userService.create(user);  // 🔥 Delegar al servicio (SRP)
    }

    // 🔥 Endpoint GET: listar usuarios
    @GetMapping
    public List<User> findAll() {
        return userService.findAll();  // 🔥 Delegar al servicio (SRP)
    }
}
```

**📝 Qué debes recordar:**
- `@RestController` → Maneja HTTP, convierte return a JSON automáticamente
- `@RequestMapping("/users")` → URL base para todos los métodos de esta clase
- `@PostMapping` → Responde a POST `/users`
- `@GetMapping` → Responde a GET `/users`
- `@Valid @RequestBody` → Spring valida automáticamente antes de llegar al método
- **Controller = HTTP puro** (no tiene lógica de negocio, solo delega)

---

#### Paso 4: EXCEPTION HANDLER (`ValidationExceptionHandler.java`) - Manejo global de errores
**¿Por qué último?** Porque necesita que todo lo demás exista para saber qué errores puede haber.

```java
package creacion_de_usuarios_estudio.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice  // 🔥 "Esta clase maneja excepciones de TODOS los controllers"
public class ValidationExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)  // 🔥 "Captura este error específico"
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        
        // 🔥 Recorrer todos los errores de validación y construir mapa campo → mensaje
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Validation failed");
        body.put("errors", errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);  // 🔥 HTTP 400 + JSON
    }
}
```

**📝 Qué debes recordar:**
- `@RestControllerAdvice` → Aplica a todos los controllers del proyecto
- `@ExceptionHandler` → Maneja una excepción específica
- `ResponseEntity` → Control total sobre respuesta HTTP (status + body)
- **Exception Handler = Traductor de errores** (convierte excepciones a JSON claros)

---

### 🔄 FLUJO COMPLETO (con errores)

```
POST /users (JSON inválido)
    ↓
UserController.create(@Valid @RequestBody)
    ↓
Spring Validation (@NotBlank, @Email)
    ↓
❌ Falla validación → MethodArgumentNotValidException
    ↓
ValidationExceptionHandler.handleValidation()
    ↓
HTTP 400 + JSON con errores
```

---

### 📋 RESUMEN POR LÍNEA DE CÓDIGO

| Archivo | Línea clave | Qué hace | Por qué va ahí |
|---------|-------------|----------|----------------|
| `User.java` | `@NotBlank(message = "name is required")` | Valida campo | Model = datos + reglas |
| `UserService.java` | `users.add(created)` | Guarda en memoria | Service = lógica de negocio |
| `UserController.java` | `@Valid @RequestBody User user` | Recibe y valida JSON | Controller = HTTP |
| `ValidationExceptionHandler.java` | `@ExceptionHandler(MethodArgumentNotValidException.class)` | Captura error | Exception = manejo global |

---

## 10) Próximo objetivo (Repository JSON)

Ahora que entendiste el orden y por qué cada cosa va donde va, agregaremos:

**Paso 5: REPOSITORY** (`UserRepository.java`) - Persistencia en JSON
- Guardar usuarios en archivo JSON
- Leer usuarios del archivo JSON
- Reemplazar lista en memoria por persistencia real

---

## Checklist de avance

- [x] Proyecto creado con Spring Initializr
- [x] Dependencias REST y validación agregadas
- [x] App levanta con `./mvnw clean spring-boot:run`
- [x] Endpoint simple funcionando (`GET /test`)
- [x] Model `User` con validaciones (`@NotBlank`, `@Email`)
- [x] Service `UserService` con lógica de negocio
- [x] Controller `UserController` con endpoints REST
- [x] Exception Handler `ValidationExceptionHandler` con JSON de errores
- [ ] Repository `UserRepository` (persistencia JSON)
