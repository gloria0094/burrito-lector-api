package com.ipn.burritolector.service;

import com.ipn.burritolector.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@Service
public class AlmacenamientoService {

    private static final Map<String, String> EXTENSIONES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "image/gif", ".gif");

    private final Path raiz;

    public AlmacenamientoService(@Value("${app.uploads.dir}") String directorio) {
        this.raiz = Paths.get(directorio).toAbsolutePath().normalize();
        try {
            Files.createDirectories(raiz);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo crear el directorio de imágenes: " + raiz, e);
        }
    }

    /** Valida y guarda la imagen; devuelve el nombre de archivo generado. */
    public String guardar(MultipartFile archivo) {
        String tipo = archivo.getContentType();
        String extension = tipo == null ? null : EXTENSIONES.get(tipo.toLowerCase());
        if (extension == null) {
            throw ApiException.solicitudInvalida("La imagen debe ser JPG, PNG, WEBP o GIF");
        }
        String nombre = UUID.randomUUID() + extension;
        try (InputStream in = archivo.getInputStream()) {
            Files.copy(in, raiz.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ApiException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo guardar la imagen");
        }
        return nombre;
    }

    public Resource cargar(String nombre) {
        try {
            Path ruta = raiz.resolve(nombre).normalize();
            if (!ruta.startsWith(raiz) || !Files.isReadable(ruta)) {
                throw ApiException.noEncontrado("Imagen no encontrada");
            }
            return new UrlResource(ruta.toUri());
        } catch (MalformedURLException e) {
            throw ApiException.noEncontrado("Imagen no encontrada");
        }
    }

    public MediaType tipo(String nombre) {
        String n = nombre.toLowerCase();
        if (n.endsWith(".png")) return MediaType.IMAGE_PNG;
        if (n.endsWith(".gif")) return MediaType.IMAGE_GIF;
        if (n.endsWith(".webp")) return MediaType.parseMediaType("image/webp");
        return MediaType.IMAGE_JPEG;
    }

    public void eliminar(String nombre) {
        if (nombre == null) return;
        try {
            Path ruta = raiz.resolve(nombre).normalize();
            if (ruta.startsWith(raiz)) Files.deleteIfExists(ruta);
        } catch (IOException ignorado) {
            // no es crítico si no se puede borrar el archivo
        }
    }
}
