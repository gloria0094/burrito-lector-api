package com.ipn.burritolector.service;

import com.ipn.burritolector.dto.LibroDetalleResponse;
import com.ipn.burritolector.dto.LibroForm;
import com.ipn.burritolector.dto.LibroResponse;
import com.ipn.burritolector.exception.ApiException;
import com.ipn.burritolector.model.Libro;
import com.ipn.burritolector.model.Usuario;
import com.ipn.burritolector.repository.CalificacionRepository;
import com.ipn.burritolector.repository.LibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LibroService {

    private final LibroRepository libros;
    private final CalificacionRepository calificaciones;
    private final AlmacenamientoService almacenamiento;

    @Transactional(readOnly = true)
    public List<LibroResponse> listar(String q) {
        List<Libro> lista = (q == null || q.isBlank()) ? libros.todosOrdenados() : libros.buscar(q.trim());
        return lista.stream().map(LibroService::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public LibroResponse obtener(Long id) {
        return aRespuesta(buscar(id));
    }

    /** Detalle para un lector: incluye su puntuación (si ya calificó) y el promedio general. */
    @Transactional(readOnly = true)
    public LibroDetalleResponse detalle(Long id, Usuario usuario) {
        Libro l = buscar(id);
        Integer mia = calificaciones.findByUsuarioIdAndLibroId(usuario.getId(), id)
                .map(c -> c.getPuntuacion()).orElse(null);
        Double promedio = calificaciones.promedioDeLibro(id);
        return new LibroDetalleResponse(l.getId(), l.getTitulo(), l.getAutores(), l.getEditorial(),
                l.getGenero(), l.getSinopsis(), url(l), mia,
                promedio == null ? null : Math.round(promedio * 10) / 10.0);
    }

    @Transactional
    public LibroResponse crear(LibroForm form, MultipartFile imagen) {
        Libro l = new Libro();
        copiar(form, l);
        if (imagen != null && !imagen.isEmpty()) {
            l.setImagen(almacenamiento.guardar(imagen));
        }
        return aRespuesta(libros.save(l));
    }

    @Transactional
    public LibroResponse actualizar(Long id, LibroForm form, MultipartFile imagen) {
        Libro l = buscar(id);
        copiar(form, l);
        if (imagen != null && !imagen.isEmpty()) {
            String anterior = l.getImagen();
            l.setImagen(almacenamiento.guardar(imagen));
            almacenamiento.eliminar(anterior);
        }
        return aRespuesta(libros.save(l));
    }

    @Transactional
    public void eliminar(Long id) {
        Libro l = buscar(id);
        calificaciones.eliminarPorLibro(id);
        libros.delete(l);
        almacenamiento.eliminar(l.getImagen());
    }

    private Libro buscar(Long id) {
        return libros.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("No existe el libro con id " + id));
    }

    private static void copiar(LibroForm f, Libro l) {
        l.setTitulo(f.titulo().trim());
        l.setAutores(f.autores().trim());
        l.setEditorial(f.editorial().trim());
        l.setGenero(f.genero().trim());
        l.setSinopsis(f.sinopsis().trim());
    }

    private static String url(Libro l) {
        return l.getImagen() == null ? null : "/api/imagenes/" + l.getImagen();
    }

    private static LibroResponse aRespuesta(Libro l) {
        return new LibroResponse(l.getId(), l.getTitulo(), l.getAutores(), l.getEditorial(),
                l.getGenero(), l.getSinopsis(), url(l));
    }
}
