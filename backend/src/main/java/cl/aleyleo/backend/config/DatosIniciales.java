package cl.aleyleo.backend.config;

import cl.aleyleo.backend.model.Categoria;
import cl.aleyleo.backend.model.Direccion;
import cl.aleyleo.backend.model.ImagenProducto;
import cl.aleyleo.backend.model.PerfilUsuario;
import cl.aleyleo.backend.model.Producto;
import cl.aleyleo.backend.model.Usuario;
import cl.aleyleo.backend.repository.CategoriaRepository;
import cl.aleyleo.backend.repository.DireccionRepository;
import cl.aleyleo.backend.repository.PerfilUsuarioRepository;
import cl.aleyleo.backend.repository.ProductoRepository;
import cl.aleyleo.backend.repository.UsuarioRepository;
import cl.aleyleo.backend.service.EstadisticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

// datos de prueba ficticios que se crean al arrancar si no existen: admin, una clienta, 4 categorías y 8 productos
// en una base nueva los id calzan con los de la app (admin 1, Ana 2, productos 1 a 8)
@Component
public class DatosIniciales implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PerfilUsuarioRepository perfilRepository;

    @Autowired
    private DireccionRepository direccionRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EstadisticaService estadisticaService;

    @Override
    public void run(String... args) {
        if (!usuarioRepository.existsByCorreo("admin@aleyleo.cl")) {
            Usuario admin = crearUsuario("admin@aleyleo.cl", "admin123", "admin");
            crearPerfil(admin, "11111111-1", "Administradora", "Ale y Leo", "+56 9 1111 1111");
        }
        if (!usuarioRepository.existsByCorreo("ana@mail.com")) {
            Usuario ana = crearUsuario("ana@mail.com", "123456", "cliente");
            crearPerfil(ana, "12345678-5", "Ana", "Pérez", "+56 9 1234 5678");
            crearDireccion(ana, "Región Metropolitana", "Ñuñoa", "Av. Irarrázaval", "1234");
        }
        // el catálogo solo se crea si no hay categorías
        if (categoriaRepository.count() == 0) {
            crearCatalogo();
        }
        // Datos ficticios del resumen, solo la primera vez
        if (estadisticaService.sinDatos()) {
            estadisticaService.crearDatosDemo();
        }
    }

    private Usuario crearUsuario(String correo, String contrasena, String rol) {
        Usuario usuario = new Usuario();
        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(contrasena)); // se guarda el hash BCrypt
        usuario.setRol(rol);
        usuario.setEstado("activo");
        usuario.setFechaRegistro(LocalDateTime.now());
        return usuarioRepository.save(usuario);
    }

    private void crearPerfil(Usuario usuario, String rut, String nombres, String apellido, String telefono) {
        PerfilUsuario perfil = new PerfilUsuario();
        perfil.setRut(rut);
        perfil.setNombres(nombres);
        perfil.setApellido(apellido);
        perfil.setTelefono(telefono);
        perfil.setUsuario(usuario);
        perfilRepository.save(perfil);
    }

    private void crearDireccion(Usuario usuario, String region, String comuna, String calle, String numero) {
        Direccion direccion = new Direccion();
        direccion.setRegion(region);
        direccion.setComuna(comuna);
        direccion.setCalle(calle);
        direccion.setNumero(numero);
        direccion.setUsuario(usuario);
        direccionRepository.save(direccion);
    }

    // fotos en static/imagenes: producto_1.jpg ... producto_8.jpg
    private void crearCatalogo() {
        Categoria ceramica = crearCategoria("Cerámica");
        Categoria tejidos = crearCategoria("Tejidos");
        Categoria madera = crearCategoria("Madera");
        Categoria joyeria = crearCategoria("Joyería");

        crearProducto(ceramica, "Jarrón de greda", "Pieza única elaborada con técnica de greda cocida y pintura mineral. 24 cm de alto x 14 cm de diámetro.", 18500, 5, "producto_1.jpg");
        crearProducto(ceramica, "Taza esmaltada", "Taza de cerámica modelada a mano con esmalte azul. Capacidad 300 ml.", 7900, 3, "producto_2.jpg");
        crearProducto(tejidos, "Chal de lana", "Tejido a telar con lana de oveja teñida naturalmente. 180 x 60 cm.", 12000, 4, "producto_3.jpg");
        crearProducto(tejidos, "Manta de telar", "Manta tejida en telar mapuche con diseños tradicionales. 200 x 140 cm.", 34900, 1, "producto_4.jpg");
        crearProducto(madera, "Cuchara tallada", "Cuchara de servir tallada a mano en madera de raulí.", 6500, 0, "producto_5.jpg"); // agotada
        crearProducto(madera, "Tabla para picar", "Tabla de raulí curada con aceite de linaza. 40 x 25 cm.", 14500, 2, "producto_6.jpg");
        crearProducto(joyeria, "Anillo de plata", "Anillo artesanal en plata 950 con piedra natural.", 15900, 2, "producto_7.jpg");
        crearProducto(joyeria, "Aros de cobre", "Aros martillados a mano en cobre con baño de plata.", 9900, 6, "producto_8.jpg");
    }

    private Categoria crearCategoria(String nombre) {
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        return categoriaRepository.save(categoria);
    }

    private void crearProducto(Categoria categoria, String titulo, String descripcion, int precio, int stock, String foto) {
        Producto producto = new Producto();
        producto.setCategoria(categoria);
        producto.setTitulo(titulo);
        producto.setDescripcion(descripcion);
        producto.setPrecio(precio);
        producto.setStock(stock);
        producto.setEstado("activo");

        ImagenProducto imagen = new ImagenProducto();
        imagen.setUrl("/imagenes/" + foto);
        imagen.setOrden(0);
        imagen.setProducto(producto);
        producto.getImagenes().add(imagen);
        productoRepository.save(producto); // la imagen se guarda sola por el cascade
    }
}
