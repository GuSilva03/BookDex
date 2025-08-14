package com.example.demo.models;


import com.example.demo.complements.DadosAutor;
import com.example.demo.complements.DadosLivros;
import jakarta.persistence.*;

@Entity
@Table(name = "livros")
public class Livro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String titulo;
    private String idioma;
    private Double numeroDownloads;
    @ManyToOne
    private Autor autor;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String idioma) {
        this.idioma = idioma;
    }

    public Double getNumeroDownloads() {
        return numeroDownloads;
    }

    public void setNumeroDownloads(Double numeroDownloads) {
        this.numeroDownloads = numeroDownloads;
    }

    public Autor getAutor() {
        return autor;
    }

    public void setAutor(Autor autor) {
        this.autor = autor;
    }
    public Livro(DadosLivros dadosLivros){
        this.titulo = dadosLivros.titulo();
        this.idioma = dadosLivros.idiomas().isEmpty() ? "desconhecido" : dadosLivros.idiomas().get(0);
        this.numeroDownloads = dadosLivros.numeroDownloads();

        if (!dadosLivros.autor().isEmpty()){
            DadosAutor dadosAutor = dadosLivros.autor().get(0);
            this.autor = new Autor(dadosAutor);
        }else {
            this.autor = null;
        }
    }
    public Livro(){

    }
}
