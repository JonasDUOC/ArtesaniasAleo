package cl.aleyleo.backend.config;

import cl.aleyleo.backend.dto.RespuestaDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

// pasa estos errores a RespuestaDTO para que la app siempre reciba {estado, mensaje, datos}
@RestControllerAdvice
public class ManejadorErrores {

    // El JSON viene mal escrito o con un tipo equivocado (por ejemplo, texto donde va un número)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RespuestaDTO<Void>> jsonInvalido(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(RespuestaDTO.error("Los datos enviados no tienen el formato esperado"));
    }

    // Un id o parámetro de la URL no es un número: GET /producto/abc
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<RespuestaDTO<Void>> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.badRequest().body(RespuestaDTO.error("El valor de \"" + e.getName() + "\" no es válido"));
    }

    // Falta un parámetro obligatorio: GET /usuario/disponible sin ?correo=
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<RespuestaDTO<Void>> parametroFaltante(MissingServletRequestParameterException e) {
        return ResponseEntity.badRequest().body(RespuestaDTO.error("Falta el parámetro \"" + e.getParameterName() + "\""));
    }

    // La foto supera el tamaño máximo de application.properties (código 413)
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<RespuestaDTO<Void>> archivoMuyGrande(MaxUploadSizeExceededException e) {
        return ResponseEntity.status(413).body(RespuestaDTO.error("La imagen supera el tamaño máximo permitido"));
    }

    // POST /imagen sin el campo "archivo"
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<RespuestaDTO<Void>> archivoFaltante(MissingServletRequestPartException e) {
        return ResponseEntity.badRequest().body(RespuestaDTO.error("Debe enviar una imagen en el campo \"archivo\""));
    }

    // POST /imagen sin formato multipart
    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<RespuestaDTO<Void>> archivoInvalido(MultipartException e) {
        return ResponseEntity.badRequest().body(RespuestaDTO.error("Debe enviar una imagen en el campo \"archivo\""));
    }
}
