package com.ipn.burritolector.repository;

import com.ipn.burritolector.model.Rol;
import com.ipn.burritolector.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreo(String correo);
    boolean existsByCorreo(String correo);
    long countByRol(Rol rol);
}
