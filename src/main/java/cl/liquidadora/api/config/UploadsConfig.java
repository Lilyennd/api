package cl.liquidadora.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class UploadsConfig implements WebMvcConfigurer {

    private final Path base;

    public UploadsConfig(@Value("${app.upload-dir:uploads}") String directorio) throws IOException {
        this.base = Paths.get(directorio).toAbsolutePath().normalize();
        Files.createDirectories(base);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(base.toUri().toString());
    }
}