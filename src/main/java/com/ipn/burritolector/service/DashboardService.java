package com.ipn.burritolector.service;

import com.ipn.burritolector.dto.DashboardResponse;
import com.ipn.burritolector.model.Rol;
import com.ipn.burritolector.repository.CalificacionRepository;
import com.ipn.burritolector.repository.LibroRepository;
import com.ipn.burritolector.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UsuarioRepository usuarios;
    private final LibroRepository libros;
    private final CalificacionRepository calificaciones;

    @Transactional(readOnly = true)
    public DashboardResponse resumen() {
        Double promedio = calificaciones.promedioGeneral();
        return new DashboardResponse(
                usuarios.countByRol(Rol.LECTOR),
                libros.count(),
                promedio == null ? 0.0 : Math.round(promedio * 10) / 10.0);
    }
}
