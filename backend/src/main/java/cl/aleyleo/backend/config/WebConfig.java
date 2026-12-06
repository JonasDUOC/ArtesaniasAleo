package cl.aleyleo.backend.config;

import cl.aleyleo.backend.service.ImagenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// publica las fotos en /imagenes: las que sube la admin y las de ejemplo del proyecto
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private ImagenService imagenService;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // "file:" indica una carpeta del computador; debe terminar en "/"
        String carpeta = imagenService.getCarpeta().toUri().toString();
        if (!carpeta.endsWith("/")) {
            carpeta = carpeta + "/";
        }
        registry.addResourceHandler(ImagenService.RUTA + "**")
                .addResourceLocations(carpeta, "classpath:/static/imagenes/");
    }
}
