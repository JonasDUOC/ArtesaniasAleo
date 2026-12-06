-- Base de datos de Ale y Leo SpA, creada a partir del MER.
-- Las tablas van en orden: primero las que no dependen de otras y después las que tienen llaves foráneas.
-- Uso: phpMyAdmin > pestaña SQL > pegar el script > Continuar (o pestaña Importar > elegir este archivo).
-- Nota: con spring.jpa.hibernate.ddl-auto=update, JPA también crea estas tablas sola al arrancar.
-- Los id son numéricos y los asigna MySQL (AUTO_INCREMENT), igual que en la base local de la app.
--
-- IMPORTANTE: si ya tenías la base anterior (con los id de texto), bórrala antes de ejecutar este script,
-- porque JPA no cambia el tipo de una columna que ya existe. Quita el "--" de la línea siguiente:
-- DROP DATABASE IF EXISTS aleyleo_db;

CREATE DATABASE IF NOT EXISTS aleyleo_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE aleyleo_db;

-- Datos de acceso. contrasena guarda el hash BCrypt, nunca la contraseña real
CREATE TABLE IF NOT EXISTS usuario (
  id             BIGINT  NOT NULL AUTO_INCREMENT,
  correo         VARCHAR(120) NOT NULL,
  contrasena     VARCHAR(100) NOT NULL,
  rol            VARCHAR(10)  NOT NULL,   -- cliente | admin
  estado         VARCHAR(10)  NOT NULL,   -- activo | bloqueado
  fecha_registro DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_usuario_correo (correo)
) ENGINE=InnoDB;

-- Datos personales: relación 1 a 1 con usuario (usuario_id es único)
CREATE TABLE IF NOT EXISTS perfil_usuario (
  id         BIGINT NOT NULL AUTO_INCREMENT,
  rut        VARCHAR(12) NOT NULL,
  nombres    VARCHAR(80) NOT NULL,
  apellido   VARCHAR(80) NOT NULL,
  telefono   VARCHAR(20) NULL,
  usuario_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_perfil_rut (rut),
  UNIQUE KEY uk_perfil_usuario (usuario_id),
  CONSTRAINT fk_perfil_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
) ENGINE=InnoDB;

-- Direcciones de despacho: un usuario puede tener varias (1 a N)
CREATE TABLE IF NOT EXISTS direccion (
  id         BIGINT  NOT NULL AUTO_INCREMENT,
  region     VARCHAR(60)  NOT NULL,
  comuna     VARCHAR(60)  NOT NULL,
  calle      VARCHAR(100) NOT NULL,
  numero     VARCHAR(10)  NOT NULL,
  depto      VARCHAR(20)  NULL,
  usuario_id BIGINT  NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_direccion_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS categoria (
  id     BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(60) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_categoria_nombre (nombre)
) ENGINE=InnoDB;

-- Productos con control de stock. Precio en pesos (sin decimales)
CREATE TABLE IF NOT EXISTS producto (
  id           BIGINT  NOT NULL AUTO_INCREMENT,
  titulo       VARCHAR(100) NOT NULL,
  descripcion  VARCHAR(500) NULL,
  precio       INT          NOT NULL,
  stock        INT          NOT NULL,
  estado       VARCHAR(10)  NOT NULL,   -- activo | inactivo
  categoria_id BIGINT  NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id)
) ENGINE=InnoDB;

-- Fotos del producto (orden 0 = principal)
CREATE TABLE IF NOT EXISTS imagen_producto (
  id          BIGINT  NOT NULL AUTO_INCREMENT,
  url         VARCHAR(255) NOT NULL,
  orden       INT          NOT NULL,
  producto_id BIGINT  NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_imagen_producto FOREIGN KEY (producto_id) REFERENCES producto (id)
) ENGINE=InnoDB;

-- Cabecera del pedido
CREATE TABLE IF NOT EXISTS pedido (
  id         BIGINT NOT NULL AUTO_INCREMENT,
  fecha      DATETIME(6) NOT NULL,
  estado     VARCHAR(20) NOT NULL,   -- CONFIRMACION_PAGO | EN_PREPARACION | ENVIADO
  total      INT         NOT NULL,
  usuario_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_pedido_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
) ENGINE=InnoDB;

-- Detalle del pedido: título y precio se copian al comprar
CREATE TABLE IF NOT EXISTS detalle_pedido (
  id              BIGINT  NOT NULL AUTO_INCREMENT,
  titulo          VARCHAR(100) NOT NULL,
  cantidad        INT          NOT NULL,
  precio_unitario INT          NOT NULL,
  subtotal        INT          NOT NULL,
  pedido_id       BIGINT  NOT NULL,
  producto_id     BIGINT  NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_detalle_pedido FOREIGN KEY (pedido_id) REFERENCES pedido (id),
  CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES producto (id)
) ENGINE=InnoDB;
