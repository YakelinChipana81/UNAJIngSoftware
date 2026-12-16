# Guía práctica: Config Server y microservicio de catálogo con PostgreSQL y Swagger

**Docente:** Mtro. Noe Wilber Tipo Mamani
**Escuela Profesional de Ingeniería de Software y Sistemas, Universidad Nacional de Juliaca**
**Fecha de la guía:** 5 de noviembre de 2026

**Repositorio del estudiante:** https://github.com/YakelinChipana81/UNAJIngSoftware
**Repositorio de referencia del docente:** https://github.com/noetipo/UNAJIngSoftware

---

## Índice

- [Estructura del repositorio](#estructura-del-repositorio)
- [Paso 0. Requisitos y base de datos](#paso-0-requisitos-y-base-de-datos)
- [Versiones compatibles](#versiones-compatibles)
- [Crear los proyectos (Spring Initializr)](#crear-los-proyectos-spring-initializr)
- [Parte A. ms-config-server](#parte-a-ms-config-server)
- [Parte B. Configuración en GitHub (config-data)](#parte-b-configuración-en-github-config-data)
- [Parte C. ms-catalogo-service](#parte-c-ms-catalogo-service)
- [Parte D. Ejecutar y probar](#parte-d-ejecutar-y-probar)
- [Errores frecuentes](#errores-frecuentes)
- [Resultados obtenidos](#resultados-obtenidos)
- [Diferencias con el repositorio del docente](#diferencias-con-el-repositorio-del-docente)
- [Referencias](#referencias)

---

## Estructura del repositorio

```
UNAJIngSoftware/
├── config-data/
│   └── ms-catalogo-service-development.yml   <- configuración que sirve el Config Server
├── ms-config-server/                          <- puerto 7070 (usuario root / 123456)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/ejemplo/msconfigserver/MsConfigServerApplication.java
│       └── resources/application.yml
└── ms-catalogo-service/                       <- puerto 8081
    ├── pom.xml
    └── src/main/
        ├── java/com/ejemplo/mscatalogo/
        │   ├── controller/CategoriaController.java
        │   ├── entity/Categoria.java
        │   ├── repository/CategoriaRepository.java
        │   ├── service/CategoriaService.java
        │   ├── service/impl/CategoriaServiceImpl.java
        │   └── MsCatalogoServiceApplication.java
        └── resources/application.yml
```

---

## Paso 0. Requisitos y base de datos

**Requisitos:** JDK 17, Maven, PostgreSQL 15+ instalado en la máquina (con pgAdmin), IntelliJ y una cuenta de GitHub.

**Tabla 1**
*Arquitectura de componentes*

| Componente          | Puerto | Rol                               |
|---------------------|--------|-----------------------------------|
| ms-config-server    | 7070   | Lee la configuración desde GitHub |
| ms-catalogo-service | 8081   | CRUD de Categoría + Swagger       |
| PostgreSQL          | 5432   | Base de datos ms_catalogo         |

1. Crear la base de datos (psql o pgAdmin):

   ```sql
   CREATE DATABASE ms_catalogo;
   ```

2. Verificar que la base existe (usuario `postgres`, clave `123456`, puerto `5432`):

   ```bash
   psql -U postgres -h localhost -p 5432 -c "\l"
   ```

---

## Versiones compatibles

Toda la combinación de versiones es compatible; springdoc debe usarse en la versión **3.2.0**.

**Tabla 2**
*Versiones compatibles verificadas*

| Componente                 | Versión          | Compatibilidad                                  |
|----------------------------|------------------|-------------------------------------------------|
| Java (JDK)                 | 17 (mínimo)      | Spring Boot 4.1.2 acepta de Java 17 a Java 27   |
| Maven                      | 3.6.3 o superior | Requisito de Spring Boot 4.1.2                  |
| Spring Boot                | 4.1.2            | Versión estable de la línea 4.1                 |
| Spring Cloud               | 2025.1.4         | Basado en Boot 4.0.9 y soporta Boot 4.1.2       |
| Spring Cloud Config        | 5.0.6            | Incluido en el BOM 2025.1.4 (sin versión en el pom) |
| springdoc-openapi          | 3.2.0            | Línea 4.1.x, construida sobre Boot 4.1.2        |
| PostgreSQL driver y Lombok | Gestionadas por Boot | Sin versión en el pom                       |

*Nota.* Datos tomados de Spring (s.f., 2026), Spring Cloud (2026) y springdoc-openapi (s.f., 2026).

> ⚠️ No usar springdoc 2.x (es para Boot 3) ni 3.0.x (es para Boot 4.0). No mezclar Boot 4.1 con versiones de Spring Cloud anteriores a 2025.1.2.

---

## Crear los proyectos (Spring Initializr)

1. Entrar a [start.spring.io](https://start.spring.io) o, en IntelliJ, a **New Project → Spring Boot**.
2. Llenar los datos comunes a ambos proyectos:

   **Tabla 3**
   *Datos comunes de los proyectos*

   | Campo         | Valor       |
   |---------------|-------------|
   | Project       | Maven       |
   | Language      | Java        |
   | Spring Boot   | 4.1.2       |
   | Group         | com.ejemplo |
   | Packaging     | Jar         |
   | Configuration | YAML        |
   | Java          | 17          |

3. Crear **ms-config-server**:

   **Tabla 4**
   *Datos del proyecto ms-config-server*

   | Campo                          | Valor                         |
   |--------------------------------|-------------------------------|
   | Artifact / Name                | ms-config-server              |
   | Package name                   | com.ejemplo.msconfigserver    |
   | Dependencias (Add Dependencies)| Config Server, Spring Security|

4. Crear **ms-catalogo-service**:

   **Tabla 5**
   *Datos del proyecto ms-catalogo-service*

   | Campo                          | Valor                                                            |
   |--------------------------------|------------------------------------------------------------------|
   | Artifact / Name                | ms-catalogo-service                                              |
   | Package name                   | com.ejemplo.mscatalogo                                           |
   | Dependencias (Add Dependencies)| Spring Web, Spring Data JPA, PostgreSQL Driver, Lombok, Config Client |

5. Clic en **Generate**, descomprimir y abrir cada proyecto en IntelliJ.
6. Swagger (springdoc 3.2.0) **no** se elige en el Initializr: se agrega a mano en el `pom.xml` (Parte C).
7. Starters que quedan en cada `pom.xml`:

   **Tabla 6**
   *Starters por proyecto*

   | Dependencia en Initializr | Starter / artefacto                          | Proyecto      |
   |---------------------------|----------------------------------------------|---------------|
   | Config Server             | spring-cloud-config-server                   | config-server |
   | Spring Security           | spring-boot-starter-security                 | config-server |
   | Spring Web                | spring-boot-starter-webmvc                   | catalogo      |
   | Spring Data JPA           | spring-boot-starter-data-jpa                 | catalogo      |
   | PostgreSQL Driver         | postgresql                                   | catalogo      |
   | Lombok                    | lombok                                       | catalogo      |
   | Config Client             | spring-cloud-starter-config                  | catalogo      |
   | (manual)                  | springdoc-openapi-starter-webmvc-ui 3.2.0    | catalogo      |

8. En IntelliJ: **Settings → Build → Compiler → Annotation Processors →** activar **Enable annotation processing** (Lombok).

---

## Parte A. ms-config-server

1. Crear el proyecto en start.spring.io: Maven, Java 17, Spring Boot 4.1.2, groupId `com.ejemplo`, artifactId `ms-config-server`. Dependencias: Config Server y Spring Security.

2. Reemplazar el `pom.xml` completo ([ms-config-server/pom.xml](ms-config-server/pom.xml)):

   ```xml
   <?xml version="1.0" encoding="UTF-8"?>
   <project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
            xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
       <modelVersion>4.0.0</modelVersion>

       <parent>
           <groupId>org.springframework.boot</groupId>
           <artifactId>spring-boot-starter-parent</artifactId>
           <version>4.1.2</version>
           <relativePath/>
       </parent>

       <groupId>com.ejemplo</groupId>
       <artifactId>ms-config-server</artifactId>
       <version>0.0.1-SNAPSHOT</version>
       <name>ms-config-server</name>
       <description>ms-config-server</description>

       <properties>
           <java.version>17</java.version>
           <spring-cloud.version>2025.1.4</spring-cloud.version>
       </properties>

       <dependencies>
           <dependency>
               <groupId>org.springframework.boot</groupId>
               <artifactId>spring-boot-starter-security</artifactId>
           </dependency>
           <dependency>
               <groupId>org.springframework.cloud</groupId>
               <artifactId>spring-cloud-config-server</artifactId>
           </dependency>

           <dependency>
               <groupId>org.springframework.boot</groupId>
               <artifactId>spring-boot-starter-security-test</artifactId>
               <scope>test</scope>
           </dependency>
       </dependencies>

       <dependencyManagement>
           <dependencies>
               <dependency>
                   <groupId>org.springframework.cloud</groupId>
                   <artifactId>spring-cloud-dependencies</artifactId>
                   <version>${spring-cloud.version}</version>
                   <type>pom</type>
                   <scope>import</scope>
               </dependency>
           </dependencies>
       </dependencyManagement>

       <build>
           <plugins>
               <plugin>
                   <groupId>org.springframework.boot</groupId>
                   <artifactId>spring-boot-maven-plugin</artifactId>
               </plugin>
           </plugins>
       </build>

   </project>
   ```

3. Clase principal: agregar `@EnableConfigServer` ([MsConfigServerApplication.java](ms-config-server/src/main/java/com/ejemplo/msconfigserver/MsConfigServerApplication.java)):

   ```java
   package com.ejemplo.msconfigserver;

   import org.springframework.boot.SpringApplication;
   import org.springframework.boot.autoconfigure.SpringBootApplication;
   import org.springframework.cloud.config.server.EnableConfigServer;

   @SpringBootApplication
   @EnableConfigServer
   public class MsConfigServerApplication {
       public static void main(String[] args) {
           SpringApplication.run(MsConfigServerApplication.class, args);
       }
   }
   ```

4. Renombrar `application.properties` a `application.yml`. Se agrega el usuario `root` / `123456` que usa el cliente en la URL ([application.yml](ms-config-server/src/main/resources/application.yml)):

   ```yaml
   server:
     port: 7070

   spring:
     application:
       name: config-server
     security:
       user:
         name: root
         password: 123456
     cloud:
       config:
         server:
           git:
             uri: https://github.com/YakelinChipana81/UNAJIngSoftware.git
             searchPaths: config-data
             default-label: main
   ```

   > En la guía la `uri` es la del docente (`https://github.com/noetipo/UNAJIngSoftware.git`). Aquí apunta a **este** repositorio.

5. Si el repositorio es privado, agregar bajo `git:` las propiedades `username` y `password` (token de GitHub). Este repositorio es público, así que no hace falta.

---

## Parte B. Configuración en GitHub (config-data)

1. En el repositorio **UNAJIngSoftware**, rama **main**, crear la carpeta `config-data`.
2. Crear el archivo con el patrón `{spring.application.name}-{profile}.yml`:

   ```
   config-data/
   └── ms-catalogo-service-development.yml
   ```

3. Contenido (PostgreSQL + Swagger) ([ms-catalogo-service-development.yml](config-data/ms-catalogo-service-development.yml)):

   ```yaml
   server:
     port: 8081

   springdoc:
     api-docs:
       enabled: true
     swagger-ui:
       enabled: true
       path: /doc/swagger-ui.html

   spring:
     jpa:
       hibernate:
         ddl-auto: update
       generate-ddl: true
       show-sql: true
     datasource:
       driver-class-name: org.postgresql.Driver
       url: jdbc:postgresql://localhost:5432/ms_catalogo
       username: postgres
       password: 123456
   ```

4. Commit y push a `main`.

---

## Parte C. ms-catalogo-service

1. Crear el proyecto en start.spring.io: Maven, Java 17, Spring Boot 4.1.2, artifactId `ms-catalogo-service`, paquete `com.ejemplo.mscatalogo`. Dependencias: Spring Web, Spring Data JPA, PostgreSQL Driver, Lombok, Config Client.

2. Reemplazar el `pom.xml` completo (incluye Swagger con springdoc 3.2.0) ([ms-catalogo-service/pom.xml](ms-catalogo-service/pom.xml)):

   ```xml
   <?xml version="1.0" encoding="UTF-8"?>
   <project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
            xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
       <modelVersion>4.0.0</modelVersion>

       <parent>
           <groupId>org.springframework.boot</groupId>
           <artifactId>spring-boot-starter-parent</artifactId>
           <version>4.1.2</version>
           <relativePath/>
       </parent>

       <groupId>com.ejemplo</groupId>
       <artifactId>ms-catalogo-service</artifactId>
       <version>0.0.1-SNAPSHOT</version>
       <name>ms-catalogo-service</name>
       <description>ms-catalogo-service</description>

       <properties>
           <java.version>17</java.version>
           <spring-cloud.version>2025.1.4</spring-cloud.version>
           <springdoc.version>3.2.0</springdoc.version>
       </properties>

       <dependencies>
           <dependency>
               <groupId>org.springframework.boot</groupId>
               <artifactId>spring-boot-starter-webmvc</artifactId>
           </dependency>
           <dependency>
               <groupId>org.springframework.boot</groupId>
               <artifactId>spring-boot-starter-data-jpa</artifactId>
           </dependency>
           <dependency>
               <groupId>org.springframework.cloud</groupId>
               <artifactId>spring-cloud-starter-config</artifactId>
           </dependency>
           <dependency>
               <groupId>org.springdoc</groupId>
               <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
               <version>${springdoc.version}</version>
           </dependency>
           <dependency>
               <groupId>org.postgresql</groupId>
               <artifactId>postgresql</artifactId>
               <scope>runtime</scope>
           </dependency>
           <dependency>
               <groupId>org.projectlombok</groupId>
               <artifactId>lombok</artifactId>
               <optional>true</optional>
           </dependency>

           <dependency>
               <groupId>org.springframework.boot</groupId>
               <artifactId>spring-boot-starter-webmvc-test</artifactId>
               <scope>test</scope>
           </dependency>
           <dependency>
               <groupId>org.springframework.boot</groupId>
               <artifactId>spring-boot-starter-data-jpa-test</artifactId>
               <scope>test</scope>
           </dependency>
       </dependencies>

       <dependencyManagement>
           <dependencies>
               <dependency>
                   <groupId>org.springframework.cloud</groupId>
                   <artifactId>spring-cloud-dependencies</artifactId>
                   <version>${spring-cloud.version}</version>
                   <type>pom</type>
                   <scope>import</scope>
               </dependency>
           </dependencies>
       </dependencyManagement>

       <build>
           <plugins>
               <plugin>
                   <groupId>org.apache.maven.plugins</groupId>
                   <artifactId>maven-compiler-plugin</artifactId>
                   <configuration>
                       <annotationProcessorPaths>
                           <path>
                               <groupId>org.projectlombok</groupId>
                               <artifactId>lombok</artifactId>
                           </path>
                       </annotationProcessorPaths>
                   </configuration>
               </plugin>
               <plugin>
                   <groupId>org.springframework.boot</groupId>
                   <artifactId>spring-boot-maven-plugin</artifactId>
                   <configuration>
                       <excludes>
                           <exclude>
                               <groupId>org.projectlombok</groupId>
                               <artifactId>lombok</artifactId>
                           </exclude>
                       </excludes>
                   </configuration>
               </plugin>
           </plugins>
       </build>

   </project>
   ```

3. `src/main/resources/application.yml` (solo esto; el resto viene del Config Server) ([application.yml](ms-catalogo-service/src/main/resources/application.yml)):

   ```yaml
   spring:
     application:
       name: ms-catalogo-service
     profiles:
       active: development
     config:
       import: optional:configserver:http://root:123456@localhost:7070
   ```

4. Estructura de paquetes:

   ```
   com.ejemplo.mscatalogo
   ├── controller/CategoriaController.java
   ├── entity/Categoria.java
   ├── repository/CategoriaRepository.java
   ├── service/CategoriaService.java
   ├── service/impl/CategoriaServiceImpl.java
   └── MsCatalogoServiceApplication.java
   ```

5. Entity ([Categoria.java](ms-catalogo-service/src/main/java/com/ejemplo/mscatalogo/entity/Categoria.java)):

   ```java
   package com.ejemplo.mscatalogo.entity;

   import jakarta.persistence.Entity;
   import jakarta.persistence.GeneratedValue;
   import jakarta.persistence.GenerationType;
   import jakarta.persistence.Id;
   import lombok.Data;

   @Entity
   @Data
   public class Categoria {
       @Id
       @GeneratedValue(strategy = GenerationType.IDENTITY)
       private Integer id;
       private String nombre;
   }
   ```

6. Repository ([CategoriaRepository.java](ms-catalogo-service/src/main/java/com/ejemplo/mscatalogo/repository/CategoriaRepository.java)):

   ```java
   package com.ejemplo.mscatalogo.repository;

   import com.ejemplo.mscatalogo.entity.Categoria;
   import org.springframework.data.jpa.repository.JpaRepository;

   public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
   }
   ```

7. Service (interfaz) ([CategoriaService.java](ms-catalogo-service/src/main/java/com/ejemplo/mscatalogo/service/CategoriaService.java)):

   ```java
   package com.ejemplo.mscatalogo.service;

   import com.ejemplo.mscatalogo.entity.Categoria;
   import java.util.List;
   import java.util.Optional;

   public interface CategoriaService {
       List<Categoria> listar();
       Optional<Categoria> buscarPorId(Integer id);
       Categoria guardar(Categoria categoria);
       Categoria actualizar(Integer id, Categoria categoria);
       void eliminar(Integer id);
   }
   ```

8. Service (implementación) ([CategoriaServiceImpl.java](ms-catalogo-service/src/main/java/com/ejemplo/mscatalogo/service/impl/CategoriaServiceImpl.java)):

   ```java
   package com.ejemplo.mscatalogo.service.impl;

   import com.ejemplo.mscatalogo.entity.Categoria;
   import com.ejemplo.mscatalogo.repository.CategoriaRepository;
   import com.ejemplo.mscatalogo.service.CategoriaService;
   import lombok.RequiredArgsConstructor;
   import org.springframework.stereotype.Service;
   import java.util.List;
   import java.util.Optional;

   @Service
   @RequiredArgsConstructor
   public class CategoriaServiceImpl implements CategoriaService {

       private final CategoriaRepository categoriaRepository;

       @Override
       public List<Categoria> listar() {
           return categoriaRepository.findAll();
       }

       @Override
       public Optional<Categoria> buscarPorId(Integer id) {
           return categoriaRepository.findById(id);
       }

       @Override
       public Categoria guardar(Categoria categoria) {
           return categoriaRepository.save(categoria);
       }

       @Override
       public Categoria actualizar(Integer id, Categoria categoria) {
           categoria.setId(id);
           return categoriaRepository.save(categoria);
       }

       @Override
       public void eliminar(Integer id) {
           categoriaRepository.deleteById(id);
       }
   }
   ```

9. Controller ([CategoriaController.java](ms-catalogo-service/src/main/java/com/ejemplo/mscatalogo/controller/CategoriaController.java)):

   ```java
   package com.ejemplo.mscatalogo.controller;

   import com.ejemplo.mscatalogo.entity.Categoria;
   import com.ejemplo.mscatalogo.service.CategoriaService;
   import lombok.RequiredArgsConstructor;
   import org.springframework.http.ResponseEntity;
   import org.springframework.web.bind.annotation.*;
   import java.util.List;

   @RestController
   @RequestMapping("/categoria")
   @RequiredArgsConstructor
   public class CategoriaController {

       private final CategoriaService categoriaService;

       @GetMapping
       public ResponseEntity<List<Categoria>> listar() {
           return ResponseEntity.ok(categoriaService.listar());
       }

       @GetMapping("/{id}")
       public ResponseEntity<Categoria> buscar(@PathVariable Integer id) {
           return categoriaService.buscarPorId(id)
                   .map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
       }

       @PostMapping
       public ResponseEntity<Categoria> guardar(@RequestBody Categoria categoria) {
           return ResponseEntity.ok(categoriaService.guardar(categoria));
       }

       @PutMapping("/{id}")
       public ResponseEntity<Categoria> actualizar(@PathVariable Integer id,
                                                   @RequestBody Categoria categoria) {
           return ResponseEntity.ok(categoriaService.actualizar(id, categoria));
       }

       @DeleteMapping("/{id}")
       public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
           categoriaService.eliminar(id);
           return ResponseEntity.noContent().build();
       }
   }
   ```

10. (Opcional) Título de la documentación en Swagger, en la clase principal ([MsCatalogoServiceApplication.java](ms-catalogo-service/src/main/java/com/ejemplo/mscatalogo/MsCatalogoServiceApplication.java)):

    ```java
    package com.ejemplo.mscatalogo;

    import io.swagger.v3.oas.annotations.OpenAPIDefinition;
    import io.swagger.v3.oas.annotations.info.Info;
    import org.springframework.boot.SpringApplication;
    import org.springframework.boot.autoconfigure.SpringBootApplication;

    @SpringBootApplication
    @OpenAPIDefinition(info = @Info(title = "API Catálogo", version = "1.0",
            description = "Microservicio de catálogo"))
    public class MsCatalogoServiceApplication {
        public static void main(String[] args) {
            SpringApplication.run(MsCatalogoServiceApplication.class, args);
        }
    }
    ```

---

## Parte D. Ejecutar y probar

1. Levantar PostgreSQL.
2. Levantar `ms-config-server` y probar en el navegador (usuario `root`, clave `123456`):

   http://localhost:7070/ms-catalogo-service/development

3. Levantar `ms-catalogo-service`. En la consola debe aparecer `Fetching config from server at : http://localhost:7070` y `Tomcat started on port 8081`.
4. Abrir Swagger:

   - http://localhost:8081/doc/swagger-ui.html
   - http://localhost:8081/v3/api-docs

5. Probar en Swagger `POST /categoria`:

   ```json
   {
     "nombre": "Electrónica"
   }
   ```

6. Probar `GET /categoria`, `GET /categoria/1`, `PUT /categoria/1` y `DELETE /categoria/1`.
7. Verificar la tabla en PostgreSQL:

   ```sql
   SELECT * FROM categoria;
   ```

> **Orden obligatorio:** primero el Config Server y después el catálogo. Si el catálogo arranca sin el Config Server, no recibe su configuración: arranca en el puerto 8080 y falla con `Failed to configure a DataSource`.

---

## Errores frecuentes

**Tabla 7**
*Errores frecuentes y su solución*

| Error                                | Solución                                                                     |
|--------------------------------------|------------------------------------------------------------------------------|
| 401 al leer la configuración         | Usuario y clave del Config Server iguales a los de la URL import             |
| El cliente arranca en el puerto 8080 | Nombre del archivo en Git distinto de `ms-catalogo-service-development.yml`  |
| Failed to configure a DataSource     | El Config Server no estaba levantado o la carpeta `config-data` no existe en `main` |
| password authentication failed       | Usuario o clave de PostgreSQL en el yml de Git                               |
| Swagger da 404 o error 500           | Usar springdoc 3.2.0 con Spring Boot 4.1.x                                   |

**Errores adicionales encontrados al hacer la práctica:**

| Error                                | Causa y solución                                                             |
|--------------------------------------|------------------------------------------------------------------------------|
| `Port 7070 was already in use`       | Otro programa (por ejemplo AnyDesk) usa el puerto 7070. Cerrarlo antes de levantar el Config Server. |
| `Connection refused` a `localhost:7070` y luego `Failed to configure a DataSource` | Se ejecutó el catálogo sin el Config Server corriendo. Levantar primero `ms-config-server`. |
| En IntelliJ el ▶ siempre ejecuta el catálogo | Solo existe la configuración de ejecución del catálogo. Ejecutar `MsConfigServerApplication` desde el ▶ del margen de su clase, o crear su configuración de ejecución. |

---

## Resultados obtenidos

**Tabla de componentes en ejecución**

| Componente          | Puerto | Dirección de prueba                                         | Resultado |
|---------------------|--------|-------------------------------------------------------------|-----------|
| PostgreSQL 17       | 5432   | `psql -U postgres -h localhost -p 5432 -c "\l"`             | ✅ Base `ms_catalogo` creada |
| ms-config-server    | 7070   | http://localhost:7070/ms-catalogo-service/development       | ✅ Devuelve la configuración leída desde GitHub |
| ms-catalogo-service | 8081   | http://localhost:8081/doc/swagger-ui.html                   | ✅ Swagger "API Catálogo" |

**Tabla de verificación por paso**

| Paso de la guía | Qué se hizo | Resultado |
|---|---|---|
| Paso 0 | PostgreSQL 17 con pgAdmin (usuario `postgres`, clave `123456`, puerto 5432) y base `ms_catalogo` | ✅ |
| Crear proyectos | Proyectos generados con Spring Initializr: Boot 4.1.2, `com.ejemplo`, Maven, YAML | ✅ |
| Parte A | `ms-config-server`: pom, `@EnableConfigServer`, `application.yml` con puerto 7070 y usuario root / 123456 | ✅ |
| Parte B | `config-data/ms-catalogo-service-development.yml` subido a la rama `main` | ✅ |
| Parte C | `ms-catalogo-service`: pom con springdoc 3.2.0, entidad, repositorio, servicio, implementación, controlador y clase principal con Swagger | ✅ |
| Parte D | Ambos servicios levantados y CRUD probado | ✅ |

**Respuesta del Config Server** (`GET http://localhost:7070/ms-catalogo-service/development`, usuario `root` / `123456`):

```json
{
  "name": "ms-catalogo-service",
  "profiles": ["development"],
  "label": null,
  "version": "33adf133bd31272047e11be41c8495b4c9e7ab84",
  "state": "",
  "propertySources": [
    {
      "name": "https://github.com/YakelinChipana81/UNAJIngSoftware.git/config-data/ms-catalogo-service-development.yml",
      "source": {
        "server.port": 8081,
        "springdoc.api-docs.enabled": true,
        "springdoc.swagger-ui.enabled": true,
        "springdoc.swagger-ui.path": "/doc/swagger-ui.html",
        "spring.jpa.hibernate.ddl-auto": "update",
        "spring.jpa.generate-ddl": true,
        "spring.jpa.show-sql": true,
        "spring.datasource.driver-class-name": "org.postgresql.Driver",
        "spring.datasource.url": "jdbc:postgresql://localhost:5432/ms_catalogo",
        "spring.datasource.username": "postgres",
        "spring.datasource.password": 123456
      }
    }
  ]
}
```

Sin credenciales, la misma dirección responde **401 No autorizado**.

**Consola de ms-catalogo-service:**

```
Fetching config from server at : http://localhost:7070
Located environment: name=ms-catalogo-service, profiles=[development], label=null, version=33adf133..., state=
Hibernate: create table categoria (id integer generated by default as identity, nombre varchar(255), primary key (id))
Tomcat started on port 8081 (http) with context path '/'
Started MsCatalogoServiceApplication in 8.169 seconds
```

**Pruebas del CRUD:**

| Operación | Endpoint            | Cuerpo enviado                            | Respuesta |
|-----------|---------------------|-------------------------------------------|-----------|
| Crear     | `POST /categoria`   | `{ "nombre": "Electrónica" }`             | `200` → `{"id":1,"nombre":"Electrónica"}` |
| Crear     | `POST /categoria`   | `{ "nombre": "Hogar" }`                   | `200` → `{"id":2,"nombre":"Hogar"}` |
| Listar    | `GET /categoria`    | —                                         | `200` → lista con las 2 categorías |
| Buscar    | `GET /categoria/1`  | —                                         | `200` → `{"id":1,"nombre":"Electrónica"}` |
| Actualizar| `PUT /categoria/1`  | `{ "nombre": "Electrónica y Tecnología" }`| `200` → `{"id":1,"nombre":"Electrónica y Tecnología"}` |
| Eliminar  | `DELETE /categoria/1` | —                                       | `204` sin contenido |
| Buscar    | `GET /categoria/1`  | —                                         | `404` (ya no existe) |

**Verificación en PostgreSQL** (`SELECT * FROM categoria;`):

Antes del DELETE:

```
 id |          nombre
----+--------------------------
  2 | Hogar
  1 | Electrónica y Tecnología
(2 filas)
```

Después del DELETE:

```
 id | nombre
----+--------
  2 | Hogar
(1 fila)
```

---

## Diferencias con el repositorio del docente

| Aspecto | Repositorio del docente | Este repositorio |
|---|---|---|
| `uri` del Config Server | `https://github.com/noetipo/UNAJIngSoftware.git` | `https://github.com/YakelinChipana81/UNAJIngSoftware.git` |
| Puerto de PostgreSQL en `config-data` | 5433 | 5432 (como indica la guía) |
| Clave de PostgreSQL en `config-data` | 12345678 | 123456 (como indica la guía) |
| Paquete del catálogo | `com.ejemplo.mscatalogoservice` | `com.ejemplo.mscatalogo` (como indica la guía) |
| Módulos extra | `ms-eureka-server`, `ms-gateway-server` | No incluidos: esta guía no los pide |

---

## Referencias

Spring. (s.f.). *System requirements* (Documentación de Spring Boot 4.1.2). https://docs.spring.io/spring-boot/4.1.2/system-requirements.html

Spring. (2026, 23 de octubre). *Spring Cloud 2025.1.4 has been released* [Entrada de blog]. https://spring.io/blog/2026/10/23/spring-cloud-2025-1-4-has-been-released

Spring Cloud. (2026). *Spring Cloud release v2025.1.4* [Software]. GitHub. https://github.com/spring-cloud/spring-cloud-release/releases/tag/v2025.1.4

springdoc-openapi. (s.f.). *F.A.Q.* https://springdoc.org/faq.html

springdoc-openapi. (2026, 24 de octubre). *springdoc-openapi v3.2.0 released!* [Software]. GitHub. https://github.com/springdoc/springdoc-openapi/releases/tag/v3.2.0
