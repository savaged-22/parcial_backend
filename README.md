# 🍃 Spring Boot — Hoja de Apoyo para Parcial
 
## ⚡ Comandos Esenciales
 
```bash
# Levantar la aplicación
./mvnw spring-boot:run          # Linux/Mac
mvnw.cmd spring-boot:run        # Windows
 
# Compilar y empaquetar
./mvnw clean package
 
# Ejecutar el jar
java -jar target/nombre-0.0.1-SNAPSHOT.jar
 
# Limpiar compilados
./mvnw clean
```
 
---
 
## 📁 Estructura del Proyecto
 
```
src/
├── main/
│   ├── java/com/ejemplo/parcial/
│   │   ├── controller/         ← @RestController (endpoints REST)
│   │   ├── service/            ← @Service (lógica de negocio)
│   │   ├── repository/         ← @Repository (acceso a datos)
│   │   ├── model/              ← @Entity (tablas de BD)
│   │   ├── dto/                ← Objetos de transferencia (opcional)
│   │   └── ParcialApplication.java
│   └── resources/
│       ├── application.properties  ← Configuración BD, puerto
│       └── data.sql                ← Datos iniciales (opcional)
└── test/
```
 
---
 
## ⚙️ application.properties
 
```properties
# Puerto del servidor
server.port=8080
 
# ─── PostgreSQL ───────────────────────────────────────
spring.datasource.url=jdbc:postgresql://localhost:5432/parcial_db
spring.datasource.username=postgres
spring.datasource.password=1234
spring.datasource.driver-class-name=org.postgresql.Driver
 
# ─── MySQL ────────────────────────────────────────────
# spring.datasource.url=jdbc:mysql://localhost:3306/parcial_db
# spring.datasource.username=root
# spring.datasource.password=1234
# spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
 
# ─── H2 en memoria (para pruebas rápidas) ─────────────
# spring.datasource.url=jdbc:h2:mem:testdb
# spring.h2.console.enabled=true
 
# ─── JPA / Hibernate ──────────────────────────────────
spring.jpa.hibernate.ddl-auto=update     # create | create-drop | update | validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
 
# ─── CORS (alternativa en properties) ─────────────────
# Mejor configurarlo en una clase @Configuration
```
 
---
 
## 🗃️ Modelo / Entidad
 
```java
package com.ejemplo.parcial.model;
 
import jakarta.persistence.*;
import lombok.Data;        // Genera getters, setters, toString, equals
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
 
@Entity
@Table(name = "productos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Producto {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @Column(nullable = false, length = 100)
    private String nombre;
 
    @Column(nullable = false)
    private Double precio;
 
    @Column(length = 255)
    private String descripcion;
 
    private Boolean activo = true;
 
    // Relación muchos a uno
    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;
 
    // Relación uno a muchos
    // @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL)
    // private List<Detalle> detalles;
}
```
 
### Anotaciones JPA rápidas
 
| Anotación | Uso |
|-----------|-----|
| `@Entity` | Marca la clase como tabla |
| `@Table(name="tabla")` | Nombre de la tabla |
| `@Id` | Clave primaria |
| `@GeneratedValue(strategy = GenerationType.IDENTITY)` | Auto-incremental |
| `@Column(nullable=false, unique=true, length=50)` | Configura la columna |
| `@ManyToOne` + `@JoinColumn` | FK hacia otra entidad |
| `@OneToMany(mappedBy="campo")` | Lista inversa |
| `@ManyToMany` + `@JoinTable` | Tabla intermedia |
| `@Transient` | Campo NO persistido |
 
---
 
## 🗄️ Repository
 
```java
package com.ejemplo.parcial.repository;
 
import com.ejemplo.parcial.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
 
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
 
    // Spring genera la query automáticamente por el nombre del método:
    List<Producto> findByNombreContainingIgnoreCase(String nombre);
    List<Producto> findByActivoTrue();
    List<Producto> findByCategoriaId(Long categoriaId);
    Optional<Producto> findByNombre(String nombre);
    boolean existsByNombre(String nombre);
 
    // Query personalizada JPQL
    @Query("SELECT p FROM Producto p WHERE p.precio BETWEEN :min AND :max")
    List<Producto> findByRangoPrecio(@Param("min") Double min, @Param("max") Double max);
 
    // Query nativa SQL
    @Query(value = "SELECT * FROM productos WHERE activo = true", nativeQuery = true)
    List<Producto> findActivos();
}
// JpaRepository ya incluye: save, findById, findAll, deleteById,
//                           existsById, count, saveAll, deleteAll
```
 
---
 
## ⚙️ Service
 
```java
package com.ejemplo.parcial.service;
 
import com.ejemplo.parcial.model.Producto;
import com.ejemplo.parcial.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
 
@Service
public class ProductoService {
 
    @Autowired
    private ProductoRepository productoRepository;
 
    public List<Producto> getAll() {
        return productoRepository.findAll();
    }
 
    public Optional<Producto> getById(Long id) {
        return productoRepository.findById(id);
    }
 
    public Producto create(Producto producto) {
        return productoRepository.save(producto);
    }
 
    public Producto update(Long id, Producto datos) {
        Producto existente = productoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + id));
 
        existente.setNombre(datos.getNombre());
        existente.setPrecio(datos.getPrecio());
        existente.setDescripcion(datos.getDescripcion());
        // Mapear todos los campos necesarios
 
        return productoRepository.save(existente);
    }
 
    public void delete(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new RuntimeException("Producto no encontrado: " + id);
        }
        productoRepository.deleteById(id);
    }
}
```
 
---
 
## 🌐 Controller (REST)
 
```java
package com.ejemplo.parcial.controller;
 
import com.ejemplo.parcial.model.Producto;
import com.ejemplo.parcial.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
 
@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")       // Permite llamadas desde Angular
public class ProductoController {
 
    @Autowired
    private ProductoService productoService;
 
    // GET /api/productos
    @GetMapping
    public ResponseEntity<List<Producto>> getAll() {
        return ResponseEntity.ok(productoService.getAll());
    }
 
    // GET /api/productos/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Producto> getById(@PathVariable Long id) {
        return productoService.getById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
 
    // POST /api/productos
    @PostMapping
    public ResponseEntity<Producto> create(@RequestBody Producto producto) {
        Producto nuevo = productoService.create(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }
 
    // PUT /api/productos/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Producto> update(
            @PathVariable Long id,
            @RequestBody Producto producto) {
        try {
            return ResponseEntity.ok(productoService.update(id, producto));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
 
    // DELETE /api/productos/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            productoService.delete(id);
            return ResponseEntity.noContent().build();       // 204
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();        // 404
        }
    }
 
    // GET con parámetro de búsqueda
    // GET /api/productos/buscar?nombre=laptop
    @GetMapping("/buscar")
    public ResponseEntity<List<Producto>> buscar(@RequestParam String nombre) {
        return ResponseEntity.ok(productoService.buscarPorNombre(nombre));
    }
}
```
 
---
 
## 🔧 CORS — Configuración global
 
```java
package com.ejemplo.parcial;
 
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
 
@Configuration
public class CorsConfig {
 
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                    .allowedOrigins("http://localhost:4200")
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowedHeaders("*");
            }
        };
    }
}
```
 
---
 
## 📦 pom.xml — Dependencias frecuentes
 
```xml
<!-- Spring Web -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
 
<!-- Spring Data JPA -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
 
<!-- PostgreSQL -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
 
<!-- MySQL (alternativa) -->
<!--
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
-->
 
<!-- H2 en memoria (pruebas rápidas) -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
 
<!-- Lombok -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
 
<!-- Validation -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
 
<!-- DevTools (recarga automática) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
    <optional>true</optional>
</dependency>
```
 
---
 
## ✅ Validaciones en el modelo
 
```java
import jakarta.validation.constraints.*;
 
@NotNull(message = "El nombre es requerido")
@NotBlank(message = "El nombre no puede estar vacío")
@Size(min = 2, max = 100, message = "Entre 2 y 100 caracteres")
private String nombre;
 
@NotNull
@Min(value = 0, message = "El precio no puede ser negativo")
private Double precio;
 
@Email(message = "Email inválido")
private String email;
 
@Pattern(regexp = "^[0-9]{10}$", message = "Teléfono de 10 dígitos")
private String telefono;
```
 
```java
// En el controller, agregar @Valid antes del @RequestBody:
public ResponseEntity<Producto> create(@Valid @RequestBody Producto producto) { ... }
```
 
---
 
## 📊 Respuestas HTTP comunes
 
| Método | Código exitoso | Método ResponseEntity |
|--------|---------------|----------------------|
| GET | 200 OK | `ResponseEntity.ok(body)` |
| POST | 201 Created | `ResponseEntity.status(201).body(obj)` |
| PUT | 200 OK | `ResponseEntity.ok(body)` |
| DELETE | 204 No Content | `ResponseEntity.noContent().build()` |
| Error not found | 404 | `ResponseEntity.notFound().build()` |
| Error servidor | 500 | `ResponseEntity.internalServerError().build()` |
 
---
 
## 🔗 Relaciones JPA rápidas
 
```java
// ── Muchos a Uno (Producto → Categoria) ─────────────────────────────────────
// En Producto:
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "categoria_id", nullable = false)
private Categoria categoria;
 
// ── Uno a Muchos (Categoria → Productos) ────────────────────────────────────
// En Categoria:
@OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
private List<Producto> productos = new ArrayList<>();
 
// ── Muchos a Muchos (Producto ↔ Etiqueta) ───────────────────────────────────
// En Producto:
@ManyToMany
@JoinTable(
    name = "producto_etiqueta",
    joinColumns = @JoinColumn(name = "producto_id"),
    inverseJoinColumns = @JoinColumn(name = "etiqueta_id")
)
private List<Etiqueta> etiquetas = new ArrayList<>();
```
 
---
 
## 🛑 Errores comunes
 
| Error | Causa probable | Solución |
|-------|---------------|----------|
| `Connection refused` | BD no levantada o credenciales mal | Verificar `application.properties` y que el servicio esté corriendo |
| `Table not found` | `ddl-auto` no crea la tabla | Cambiar a `create` o `update` |
| `No serializer` / bucle JSON | Relación bidireccional sin `@JsonIgnore` | Agregar `@JsonIgnore` en el lado "muchos" |
| `CORS error` desde Angular | CORS no configurado | Agregar `@CrossOrigin` o clase `CorsConfig` |
| `Could not autowire` | Bean no encontrado | Verificar anotaciones `@Service`, `@Repository` |
| `LazyInitializationException` | Acceso fuera de sesión | Usar `FetchType.EAGER` o `@Transactional` en service |
 
---
 
## 🐋 docker-compose.yml — Base de datos rápida
 
```yaml
version: '3.8'
services:
  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: parcial_db
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: 1234
    ports:
      - "5432:5432"
    volumes:
      - pgdata:/var/lib/postgresql/data
 
volumes:
  pgdata:
```
 
```bash
docker-compose up -d      # Levantar en background
docker-compose down       # Detener
docker-compose logs -f    # Ver logs
```
