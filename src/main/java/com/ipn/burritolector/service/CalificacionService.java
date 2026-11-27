package com.ipn.burritolector.service;

import com.ipn.burritolector.dto.LibroDetalleResponse;
import com.ipn.burritolector.exception.ApiException;
import com.ipn.burritolector.model.Calificacion;
import com.ipn.burritolector.repository.CalificacionRepository;
import com.ipn.burritolector.repository.LibroRepository;
import com.ipn.burritolector.repository.UsuarioRepository;
import com.ipn.burritolector.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CalificacionService {

    private final CalificacionRepository calificaciones;
    private final LibroRepository libros;
    private final UsuarioRepository usuarios;
    private final LibroService libroService;

    /** Crea o actualiza la puntuación del usuario para un libro (una por usuario y libro). */
    @Transactional
    public LibroDetalleResponse puntuar(Long libroId, Usuario usuario, int puntuacion) {
        var libro = libros.findById(libroId)
                .orElseThrow(() -> ApiException.noEncontrado("No existe el libro con id " + libroId));
        Calificacion c = calificaciones.findByUsuarioIdAndLibroId(usuario.getId(), libroId)
                .orElseGet(() -> {
                    Calificacion nueva = new Calificacion();
                    nueva.setUsuario(usuarios.getReferenceById(usuario.getId()));
                    nueva.setLibro(libro);
                    return nueva;
                });
        c.setPuntuacion(puntuacion);
        calificaciones.saveAndFlush(c);
        return libroService.detalle(libroId, usuario);
    }
}
