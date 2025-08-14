package com.example.demo.repositorys;

import com.example.demo.models.Autor;
import com.example.demo.models.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LivroRepository extends JpaRepository<Livro, Long> {
    List<Livro> findByIdiomaIgnoreCase(String idioma);
    Optional<Livro> findByTituloIgnoreCaseAndIdiomaIgnoreCase(String titulo, String idioma);
}
