package cl.liquidadora.api.controller;

import cl.liquidadora.api.exception.ReglaNegocioException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/imagenes")
@Tag(name = "Imagenes", description = "Subida de imágenes de productos y blogs")
public class ImagenController {

    private static final Map<String, String> EXTENSIONES = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp");

    private final Path base;

    public ImagenController(@Value("${app.upload-dir:uploads}") String directorio) {
        this.base = Paths.get(directorio).toAbsolutePath().normalize();
    }

    @PostMapping("/{tipo}")
    @Operation(summary = "Subir imagen (tipo = productos o blogs). Campo multipart: archivo")
    public ResponseEntity<Map<String, String>> subir(@PathVariable String tipo,
                                                     @RequestParam("archivo") MultipartFile archivo)
            throws IOException {
        if (!tipo.equals("productos") && !tipo.equals("blogs")) {
            throw new ReglaNegocioException("Tipo de imagen inválido.");
        }
        if (archivo == null || archivo.isEmpty()) {
            throw new ReglaNegocioException("Debes seleccionar una imagen.");
        }
        String extension = EXTENSIONES.get(archivo.getContentType());
        if (extension == null) {
            throw new ReglaNegocioException("Formato no permitido. Usa JPG, PNG o WEBP.");
        }

        Path carpeta = base.resolve(tipo);
        Files.createDirectories(carpeta);

        String nombre = UUID.randomUUID() + "." + extension;
        try (InputStream in = archivo.getInputStream()) {
            Files.copy(in, carpeta.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("imagen", "/uploads/" + tipo + "/" + nombre));
    }
}