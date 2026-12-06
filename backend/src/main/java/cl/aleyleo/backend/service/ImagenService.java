package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.RespuestaDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

// el archivo va a una carpeta del servidor y en la tabla queda solo la ruta ("/imagenes/abc.jpg"),
// así la foto se ve en todos los celulares y no solo en el de la admin
@Service
public class ImagenService {

    // Ruta pública de las fotos: http://localhost:8080/imagenes/abc.jpg
    public static final String RUTA = "/imagenes/";

    // Tipos de archivo aceptados y la extensión con que se guardan
    private static final Map<String, String> EXTENSIONES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    private final Path carpeta;

    // La carpeta se lee de application.properties (app.imagenes.carpeta) y se crea si no existe
    public ImagenService(@Value("${app.imagenes.carpeta}") String carpeta) {
        this.carpeta = Paths.get(carpeta).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.carpeta);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo crear la carpeta de imágenes: " + this.carpeta, e);
        }
    }

    public Path getCarpeta() {
        return carpeta;
    }

    // guarda con nombre único (UUID) y devuelve la ruta para ProductoDTO.imagenes
    public ResponseEntity<RespuestaDTO<String>> guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("Debe enviar una imagen en el campo \"archivo\""));
        }
        String extension = EXTENSIONES.get(archivo.getContentType());
        if (extension == null) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("La imagen debe ser JPG, PNG o WEBP"));
        }
        String nombre = UUID.randomUUID() + extension;
        try {
            Files.copy(archivo.getInputStream(), carpeta.resolve(nombre));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(RespuestaDTO.error("No se pudo guardar la imagen"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(RespuestaDTO.ok("Imagen guardada", RUTA + nombre));
    }

    // Borra el archivo de una foto subida. Las fotos de ejemplo (dentro del proyecto) y las URL externas se ignoran
    public void borrar(String url) {
        if (url == null || !url.startsWith(RUTA)) {
            return;
        }
        // getFileName: se usa solo el nombre del archivo, nunca una ruta hacia otra carpeta
        Path archivo = carpeta.resolve(Paths.get(url.substring(RUTA.length())).getFileName());
        try {
            Files.deleteIfExists(archivo);
        } catch (IOException e) {
            // Si no se puede borrar, el archivo queda en la carpeta; no afecta al producto
        }
    }
}
