# Burrito Lector – API REST (Spring Boot)

Spring Boot 3.3 · Java 21 · JPA · JWT · PostgreSQL (prod) / H2 (local)

## Ejecutar en local
```bash
mvn spring-boot:run
```
Usa H2 en memoria, así que no necesitas instalar nada más. API en `http://localhost:8080`.

Al arrancar se crea un administrador (`admin@burritolector.com` / `Admin123!`) y 3 libros de ejemplo.

## Endpoints

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/registro` | público | Registro de lector `{nombreCompleto, correo, clave}` |
| POST | `/api/auth/login` | público | Login de lector `{correo, clave}` → JWT |
| POST | `/api/auth/admin/login` | público | Login de administrador → JWT |
| GET | `/api/libros?q=` | lector/admin | Galería (búsqueda opcional) |
| GET | `/api/libros/{id}` | lector/admin | Detalle + `miPuntuacion` + `promedio` |
| PUT | `/api/libros/{id}/puntuacion` | lector/admin | `{puntuacion: 1..5}` |
| GET | `/api/afinidad` | lector/admin | Tabla de afinidad con lectores muy afines |
| GET | `/api/admin/dashboard` | ADMIN | `{lectores, libros, promedioRating}` |
| GET | `/api/admin/libros` | ADMIN | Lista de libros |
| GET | `/api/admin/libros/{id}` | ADMIN | Un libro |
| POST | `/api/admin/libros` | ADMIN | Crear (multipart/form-data) |
| PUT | `/api/admin/libros/{id}` | ADMIN | Editar (multipart/form-data) |
| DELETE | `/api/admin/libros/{id}` | ADMIN | Eliminar (borra también sus calificaciones e imagen) |
| GET | `/api/imagenes/{archivo}` | público | Portadas |

Autenticación: header `Authorization: Bearer <token>`.

**Crear/editar libro** (`FormData` desde Angular): campos `titulo`, `autores`, `editorial`, `genero`, `sinopsis` e `imagen` (archivo, opcional; JPG/PNG/WEBP/GIF, máx. 5 MB).
La respuesta trae `imagenUrl` relativa (`/api/imagenes/xxx.jpg`): en Angular úsala como `environment.apiUrl + libro.imagenUrl`.

**Errores**: siempre JSON `{timestamp, status, mensaje, errores}` (400 validación, 401, 403, 404, 409 correo duplicado, 413 archivo grande).

## Cálculo de afinidad
Para cada otro lector se toman los libros que ambos calificaron:

`afinidad = 1 − (promedio de |miRating − suRating| / 4)`  → de 0 a 1

Solo se muestran lectores con **al menos 2 libros en común** y **afinidad ≥ 0.80**
(configurable con `AFINIDAD_MIN_COMUNES` y `AFINIDAD_UMBRAL`). Cada fila trae `titulo`, `lector`, `suRating`, `miRating` y `afinidad` (%).

## Despliegue en Render (Docker)
1. Sube el repo a GitHub.
2. En Render crea una base **PostgreSQL** y copia sus datos.
3. Crea un **Web Service** con *Runtime: Docker* apuntando al repo.
4. Variables de entorno:

| Variable | Valor |
|---|---|
| `DB_URL` | `jdbc:postgresql://<host>:5432/<db>` (formato JDBC, no `postgres://`) |
| `DB_USER` / `DB_PASSWORD` | credenciales de la base |
| `JWT_SECRET` | cadena aleatoria de ≥ 32 caracteres |
| `ADMIN_CORREO` / `ADMIN_CLAVE` | credenciales del admin |
| `CORS_ORIGINS` | `http://localhost:4200,https://tu-app.vercel.app` |

> ⚠️ El disco de Render (plan gratuito) es **efímero**: las imágenes subidas se pierden al reiniciar/redesplegar.
> Para persistirlas, añade un *Persistent Disk* y pon `UPLOADS_DIR` en su ruta de montaje, o usa un almacenamiento externo (Cloudinary, S3, etc.).
