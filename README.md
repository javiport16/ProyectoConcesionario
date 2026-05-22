# Concesionario — Spring Boot CRUD

**Autor:** Javier Portela Cárdenas  
**Tema asignado:** Nº 12 — Concesionario (Marca → Vehículo)

---

## Descripción

Aplicación Spring Boot con CRUD completo sobre dos modelos relacionados mediante **OneToMany**:

- **Marca** (padre): nombre, país, año de fundación.
- **Vehículo** (hijo): modelo, año, combustible, CV, precio en euros, disponible.

Incluye:
- **API REST** (`/api/marcas`, `/api/vehiculos`) para consumo con Postman o similares.
- **Interfaz web** con Thymeleaf (`/web/marcas`, `/web/vehiculos`) con listados, filtros y formularios.

---

## Requisitos previos

- Java 21+ (o 17+)
- Maven
- MySQL corriendo en `localhost:3306`

---

## Configuración de la base de datos

1. Abre `src/main/resources/application.properties`.
2. Cambia las credenciales si tu MySQL no usa `root` sin contraseña:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=TU_CONTRASEÑA
   ```
3. La base de datos `concesionario` se crea automáticamente gracias a `createDatabaseIfNotExist=true`.

---

## Ejecutar el proyecto

```bash
cd demo
./mvnw spring-boot:run
```

Abre el navegador en: **http://localhost:8080/web/marcas**

---

## Estructura del proyecto

```
src/main/java/com/example/demo/
├── models/
│   ├── Marca.java          (@Entity, @OneToMany)
│   └── Vehiculo.java       (@Entity, @ManyToOne)
├── repositories/
│   ├── MarcaRepository.java
│   └── VehiculoRepository.java
├── services/
│   └── ConcesionarioService.java
└── controllers/
    ├── ApiController.java   (@RestController → /api/...)
    └── WebController.java   (@Controller    → /web/...)

src/main/resources/templates/
├── marcas/
│   ├── lista.html
│   ├── detalle.html
│   ├── nueva.html
│   └── editar.html
└── vehiculos/
    ├── lista.html
    ├── nueva.html
    └── editar.html
```

---

## Endpoints de la API REST

### Marcas
| Método | URL | Descripción |
|--------|-----|-------------|
| GET | `/api/marcas` | Listar todas (filtros: `?nombre=`, `?pais=`) |
| GET | `/api/marcas/{id}` | Obtener una por ID |
| POST | `/api/marcas` | Crear nueva marca |
| PUT | `/api/marcas/{id}` | Actualizar marca |
| DELETE | `/api/marcas/{id}` | Borrar marca (en cascada borra sus vehículos) |
| GET | `/api/marcas/{id}/vehiculos` | Vehículos disponibles de una marca |

### Vehículos
| Método | URL | Descripción |
|--------|-----|-------------|
| GET | `/api/vehiculos` | Listar todos (filtros: `?combustible=`, `?precioMin=&precioMax=`, `?cvMin=&cvMax=`) |
| GET | `/api/vehiculos/{id}` | Obtener uno por ID |
| POST | `/api/vehiculos` | Crear nuevo vehículo |
| PUT | `/api/vehiculos/{id}` | Actualizar vehículo |
| DELETE | `/api/vehiculos/{id}` | Borrar vehículo |
| PATCH | `/api/vehiculos/{id}/vender` | Marcar como vendido (disponible = false) |

---

## Interfaz Web

| URL | Descripción |
|-----|-------------|
| `/web/marcas` | Listado de marcas con filtro por nombre y país |
| `/web/marcas/nueva` | Formulario para crear marca |
| `/web/marcas/editar/{id}` | Formulario para editar marca |
| `/web/marcas/{id}` | Detalle de marca con vehículos disponibles |
| `/web/vehiculos` | Listado con filtros (combustible, precio, CV) |
| `/web/vehiculos/nueva` | Formulario para crear vehículo |
| `/web/vehiculos/editar/{id}` | Formulario para editar vehículo |
