package com.ipn.burritolector.repository;

import com.ipn.burritolector.model.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {

    Optional<Calificacion> findByUsuarioIdAndLibroId(Long usuarioId, Long libroId);

    @Query("select c from Calificacion c join fetch c.libro where c.usuario.id = :usuarioId")
    List<Calificacion> findDeUsuario(@Param("usuarioId") Long usuarioId);

    @Query("""
           select c from Calificacion c
           join fetch c.usuario join fetch c.libro
           where c.libro.id in :libroIds and c.usuario.id <> :usuarioId
           """)
    List<Calificacion> findDeOtrosEnLibros(@Param("libroIds") List<Long> libroIds,
                                           @Param("usuarioId") Long usuarioId);

    @Query("select avg(c.puntuacion) from Calificacion c")
    Double promedioGeneral();

    @Query("select avg(c.puntuacion) from Calificacion c where c.libro.id = :libroId")
    Double promedioDeLibro(@Param("libroId") Long libroId);

    @Modifying
    @Query("delete from Calificacion c where c.libro.id = :libroId")
    void eliminarPorLibro(@Param("libroId") Long libroId);
}
