package com.ipn.burritolector.repository;

import com.ipn.burritolector.model.Libro;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    @Query("""
           select l from Libro l
           where lower(l.titulo) like lower(concat('%', :q, '%'))
              or lower(l.autores) like lower(concat('%', :q, '%'))
              or lower(l.genero) like lower(concat('%', :q, '%'))
           order by l.titulo
           """)
    List<Libro> buscar(@Param("q") String q);

    default List<Libro> todosOrdenados() {
        return findAll(Sort.by("titulo"));
    }
}
