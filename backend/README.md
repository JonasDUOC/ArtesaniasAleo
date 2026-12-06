# Backend Artesanías Ale y Leo

API REST monolítica en Spring Boot 4 (Java 17) con JPA, MySQL, Spring Security y JWT.
Curso DSY1105. Es el backend que consume la app Android (Unidad 3).

## Paquetes
- `model`: entidades JPA (8 tablas). Los id son numéricos y los asigna MySQL (`AUTO_INCREMENT`).
- `dto`: datos que entran y salen de la API (`RespuestaDTO` con estado, mensaje y datos).
- `repository`: acceso a la base de datos con `JpaRepository`.
- `service`: reglas de negocio (validaciones, control de stock, estados del pedido, fotos).
- `controller`: endpoints REST.
- `security`: Spring Security, filtro JWT y cifrado BCrypt.
- `util`: validación de RUT.
- `config`: datos de prueba al arrancar, publicación de las fotos y formato de los errores.

## Cómo ejecutarlo
1. En XAMPP, inicia **MySQL**.
2. **Si tenías la base anterior (id de texto), bórrala primero:** `DROP DATABASE aleyleo_db;`
   JPA no cambia el tipo de una columna que ya existe.
3. Crea la base ejecutando `sql/aleyleo_db.sql` (por ejemplo, en phpMyAdmin o MySQL Workbench).
4. En la carpeta del proyecto: `./mvnw spring-boot:run` (en Windows: `.\mvnw.cmd spring-boot:run`).
5. La API queda en `http://localhost:8080`.

Al arrancar se crean los mismos datos de prueba que traía la app (`config/DatosIniciales`):

| Cuenta | Correo | Contraseña |
|---|---|---|
| Administradora | `admin@aleyleo.cl` | `admin123` |
| Clienta de prueba | `ana@mail.com` | `123456` |

Además, 4 categorías y 8 productos con foto (uno agotado). Código de verificación simulado: `1234`.

## Pruebas
Importa `postman/AleyLeo.postman_collection.json` en Postman y ejecuta las carpetas 1 a 4 en orden (**Run collection**)
sobre una base recién creada. Los logins guardan el token y las creaciones guardan los ids en variables de la colección.
La carpeta 5 (subir imagen) se ejecuta a mano, porque hay que elegir una foto del computador.

## Endpoints
| Método y ruta | Acceso | Para qué |
|---|---|---|
| `POST /usuario` | Público | Registro (CU-01, CU-03) |
| `POST /usuario/login` | Público | Login: devuelve el token (CU-05) |
| `GET /usuario/disponible?correo=` | Público | ¿El correo está libre? (CU-01) |
| `POST /usuario/recuperar` | Público | Cambiar contraseña olvidada con el código (CU-07) |
| `GET /categoria`, `GET /categoria/{id}` | Público | Categorías |
| `GET /producto?nombre=&categoriaId=&orden=asc` | Público | Catálogo: solo productos activos |
| `GET /producto/{id}` | Público | Detalle |
| `GET /imagenes/{archivo}` | Público | Ver una foto |
| `GET /usuario/{id}`, `PUT /usuario/{id}` | Con sesión | Ver y editar mi perfil y dirección (CU-08 a CU-10) |
| `POST /pedido`, `GET /pedido/mis-pedidos`, `GET /pedido/{id}` | Con sesión | Comprar y seguir mis pedidos |
| `GET /producto?incluirInactivos=true` | Admin | Gestión de productos (incluye inactivos) |
| `POST/PUT/DELETE /categoria`, `/producto` | Admin | Gestión del catálogo |
| `POST /imagen` | Admin | Subir una foto (`multipart/form-data`, campo `archivo`) |
| `GET /usuario`, `PUT /usuario/{id}/acceso` | Admin | Usuarios: listar, cambiar rol, bloquear (CU-39) |
| `GET /pedido`, `PUT /pedido/{id}/estado` | Admin | Pedidos: listar y avanzar el estado |

"Con sesión" y "Admin" exigen el encabezado `Authorization: Bearer <token>`.
El rol y el estado de la cuenta se leen de la base en cada petición: si la administradora bloquea una cuenta,
su token deja de servir de inmediato (la API responde 401).

## Conectar la app Android
- **URL base:** emulador `http://10.0.2.2:8080/`; celular físico `http://<IP del computador>:8080/`
  (misma red wifi y puerto 8080 permitido en el firewall de Windows).
- **Formato de toda respuesta:** `{ "estado": "ok" | "error", "mensaje": "...", "datos": ... }`.
  Los errores llegan con código HTTP 400, 401, 403, 404 o 413 y el mismo formato (en Retrofit: `errorBody()`).
- **Login:** `datos = { token, usuarioId, correo, rol }`. La app guarda el token y lo envía en cada petición.
- **Usuario:** `{ id, correo, rol, estado, rut, nombres, apellido, telefono, direcciones: [{ id, region, comuna, calle, numero, depto }] }`.
- **Producto:** `{ id, categoria: { id, nombre }, titulo, descripcion, precio, stock, estado, imagenes: [{ id, url, orden }] }`.
- **Pedido:** `{ id, usuarioId, fecha, estado, total, detalles: [{ id, productoId, titulo, cantidad, precioUnitario, subtotal }] }`.
  Para comprar se envía `{ "items": [{ "productoId": 1, "cantidad": 2 }] }`; el precio y el usuario los pone el servidor.

Diferencias con la base local de la app que hay que convertir en la app:

| Dato | Backend | App |
|---|---|---|
| Estado del pedido | `CONFIRMACION_PAGO`, `EN_PREPARACION`, `ENVIADO` | Son los nombres del enum `EstadoPedido`: `EstadoPedido.valueOf(estado)` |
| Rol | `cliente` / `admin` | La app solo pregunta si es `"admin"` |
| Nombre y depto. | `nombres`, `depto` | `nombre`, `departamento` |
| Fecha | Texto ISO: `2026-11-16T12:30:45.123` | `Long` (milisegundos) |
| Foto | Ruta relativa: `/imagenes/abc.jpg` | Se le antepone la URL base |

### Fotos de productos
1. La app sube cada foto con `POST /imagen` y recibe su ruta (`datos = "/imagenes/abc.jpg"`).
2. Envía esas rutas en `imagenes` al crear o editar el producto (`POST` o `PUT /producto`).

Las fotos subidas se guardan en la carpeta `imagenes-subidas/` (junto al proyecto; no se sube a Git).
Las 8 fotos de ejemplo están en `src/main/resources/static/imagenes/`.

### Qué queda solo en la app
Favoritos, carrito y tarjeta no tienen endpoints: siguen en la base local (Room) del celular.

## Simplificaciones del MVP
- El código de verificación es fijo (`app.codigo-verificacion=1234`); no se envía un correo real. Con eso cualquiera
  que conozca el código puede cambiar la contraseña de una cuenta: sirve para la demo, no para publicar.
- La contraseña exige mínimo 6 caracteres, igual que la app.
- `jwt.secreto` y la clave de MySQL están en `application.properties`; en un despliegue real irían fuera del repositorio.
