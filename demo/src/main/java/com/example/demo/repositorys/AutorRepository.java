package com.example.demo.repositorys;

import com.example.demo.models.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AutorRepository extends JpaRepository<Autor, Long> {
    @Query("Select a From Autor a Where a.anoFalecimento >= :ano ANd a.anoNascimento <= :ano")
    List<Autor> findAutoresVivosNoAno(int ano);

}
