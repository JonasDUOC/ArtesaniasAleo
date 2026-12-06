# Cambios para conectar el backend con la app Android (16-11-2026)

## Antes de usarlo
Estos cambios **no se compilaron con Maven ni se ejecutaron contra MySQL** al hacerlos
(solo se revisó que los tipos calcen entre las clases). Falta, en este orden:

1. Borrar la base anterior: `DROP DATABASE aleyleo_db;` y ejecutar `sql/aleyleo_db.sql`.
2. `.\mvnw.cmd spring-boot:run` y revisar que arranque sin errores.
3. Ejecutar la colección de Postman (carpetas 1 a 4) sobre la base recién creada.
4. Probar a mano la carpeta 5 (subir una foto) y abrir `http://localhost:8080/imagenes/producto_1.jpg`.

## Qué cambió y por qué

| Cambio | Por qué | Dónde |
|---|---|---|
| Los id pasan de texto (40 caracteres) a número autoincremental | La app usa id `Int` en Room, en las rutas de navegación, en el carrito, en favoritos y en los QR | `model/*`, `repository/*`, `service/*`, `controller/*`, DTO, `sql/aleyleo_db.sql`; se eliminó `util/Util.java` |
| Subida y publicación de fotos: `POST /imagen` y `GET /imagenes/...` | Antes solo se guardaba un texto con la URL; la foto que tomaba la administradora quedaba en su celular | `ImagenService`, `ImagenController`, `config/WebConfig` |
| Mismos datos de prueba que la app: admin, Ana, 4 categorías y 8 productos con foto | Que la app se vea igual al conectarla y las cuentas de la demo sigan sirviendo | `config/DatosIniciales`, `resources/static/imagenes/` |
| Contraseña: mínimo 6 caracteres (antes 8 con letra y número) | Es la regla de la app y del mockup; con la anterior `ana@mail.com / 123456` no se podía registrar | `UsuarioService` |
| La contraseña de la administradora pasa de `Admin1234` a `admin123` | Es la que usa la app | `config/DatosIniciales` |
| `PUT /usuario/{id}`: editar correo, datos personales y dirección | CU-09 y CU-10 no tenían endpoint | `UsuarioService`, `UsuarioController`, `PerfilDTO` |
| `GET /usuario/disponible?correo=` | CU-01: la app avisa del correo repetido antes de pedir el código | `UsuarioService`, `UsuarioController` |
| `POST /usuario/recuperar` con código simulado | CU-07 no tenía endpoint | `UsuarioService`, `UsuarioController`, `RecuperarDTO` |
| `GET /producto` devuelve solo activos; `?incluirInactivos=true` solo para la administradora | El catálogo mostraba productos inactivos | `ProductoService`, `ProductoController` |
| `DELETE /producto/{id}` deja inactivo el producto que ya tiene ventas | Borrarlo fallaba por la llave foránea de `detalle_pedido`; así lo hace también la app | `ProductoService`, `PedidoRepository` |
| El filtro JWT lee el rol y el estado desde la base en cada petición | Un usuario bloqueado seguía entrando hasta que expiraba su token (24 h) | `security/FiltroJwt`, `SecurityConfig` |
| Errores de formato con el mismo `RespuestaDTO` | Que la app siempre pueda leer `mensaje` | `config/ManejadorErrores` |
| `telefono` de 15 a 20 caracteres | `+56 9 1234 5678` ocupa justo 15 | `model/PerfilUsuario`, SQL |

## Qué no se cambió
- Los estados del pedido siguen como `CONFIRMACION_PAGO`, `EN_PREPARACION`, `ENVIADO`: son los nombres del enum
  `EstadoPedido` de la app, así que se convierten con `EstadoPedido.valueOf(estado)`.
- El rol sigue como `cliente` / `admin`: la app solo pregunta si es `"admin"`.
- Favoritos, carrito y tarjeta no tienen endpoints: quedan en Room.
- El pedido no trae el nombre ni la dirección del cliente: la administradora los obtiene con `GET /usuario`.

## Para decidir en equipo
- El código de verificación fijo (`1234`) permite cambiar la contraseña de cualquier cuenta. Sirve para la demo;
  si el backend queda accesible desde internet hay que quitar `POST /usuario/recuperar` o enviar un código real.
- Si el profesor espera los id de texto "como en los videos", hay que volver atrás este cambio y adaptar la app.
