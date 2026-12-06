package cl.aleyleo.backend.controller;

import cl.aleyleo.backend.dto.RespuestaDTO;
import cl.aleyleo.backend.service.ImagenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

// subida de fotos (solo admin). Verlas es público (lo configura WebConfig)
@RestController
@RequestMapping("/imagen")
public class ImagenController {

    @Autowired
    private ImagenService imagenService;

    // la foto viaja como multipart/form-data en el campo "archivo"
    // devuelve la ruta, que la app manda después en "imagenes" al crear o editar el producto
    @PostMapping
    public ResponseEntity<RespuestaDTO<String>> subir(@RequestParam("archivo") MultipartFile archivo) {
        return imagenService.guardar(archivo);
    }
}
