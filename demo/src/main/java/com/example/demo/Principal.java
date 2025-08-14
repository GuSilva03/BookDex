package com.example.demo;

import com.example.demo.complements.DadosLivros;
import com.example.demo.complements.ResultadosBusca;
import com.example.demo.models.Livro;
import com.example.demo.repositorys.AutorRepository;
import com.example.demo.repositorys.LivroRepository;
import com.example.demo.service.ConsumoApi;
import com.example.demo.service.ConverteDados;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Scanner;

@SpringBootApplication
public class Principal implements CommandLineRunner {
    private final String API_URL = "https://gutendex.com/books/?search=";
    private Scanner sc = new Scanner(System.in);
    private ConsumoApi consumoApi = new ConsumoApi();
    private ConverteDados conversor = new ConverteDados();

    @Autowired
    private LivroRepository livroRepository;
    @Autowired
    private AutorRepository autorRepository;

    public static void main(String[] args) {
        SpringApplication.run(Principal.class, args);
    }

    @Override
	public void run(String[] args)  throws Exception{

        int opcao = -1;
        while (opcao != 0){
            exibirMenu();

            if (sc.hasNextInt()) {
                opcao = sc.nextInt();
                sc.nextLine();
            } else {
                sc.nextLine();
                opcao = -1;
            }
            switch (opcao){
                case 1:
                    buscarLivroTitulo();
                    break;
                case 2:
                    listarLivrosRegistrados();
                    break;
                case 3:
                    listarAutoresRegistrador();
                    break;
                case 4:
                    listarAutoresVivosEmAno();
                    break;
                case 5:
                    listarLivrosPorIdiomas();
                    break;
                case 0:
                    System.out.println("Saindo...");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        }
	}
    private void exibirMenu(){
        System.out.println("""
                \n--- Menu do Catálogo de Livros
                1 - Buscar Livro pelo Título
                2 - Listar Livro registrados 
                3 - Listar Autores registrados 
                4 - Listar Autores vivos em um ano
                5 - Listar Livros em um idioma
                0 - Sair 
                ----------------------------
                Escolha uma das opções: """);
    }
    private void buscarLivroTitulo() {
        System.out.println("Digite o nome do Livro para busca: ");
        String tituloLivro = sc.nextLine();

        if (tituloLivro.isEmpty()){
            System.out.println("Você precisa digitar um título para buscar.");
            return;
        }
        String buscarURL = API_URL + URLEncoder.encode(tituloLivro, StandardCharsets.UTF_8);

        var json = consumoApi.obterDados(buscarURL);
        ResultadosBusca dadosBusca = conversor.obterDados(json, ResultadosBusca.class);

        if (dadosBusca != null && !dadosBusca.resultados().isEmpty()){
            DadosLivros dadosLivros = dadosBusca.resultados().get(0);

            boolean livroExiste = livroRepository.findByTituloIgnoreCaseAndIdiomaIgnoreCase(dadosLivros.titulo(), dadosLivros.idiomas().get(0)).isPresent();
            if (livroExiste){
                System.out.println(dadosLivros.titulo() + ": Este livro já foi cadastrado no banco.");
                return;
            }
            System.out.println("\n--- Livro Encontrado ---");
            System.out.println("Título: " + dadosLivros.titulo());
            Livro livro = new Livro(dadosLivros);
            if (livro.getAutor() != null){
                autorRepository.save(livro.getAutor());
            }
            livroRepository.save(livro);
            System.out.println("---------------");
        }else {
            System.out.println("Nenhum Livro encontrado com esse título.");
        }
    }
    private void  listarLivrosRegistrados() {
        var livros =  livroRepository.findAll();
        if (livros.isEmpty()){
            System.out.println("Nenhum livro registrado no banco.");
            return;
        }
        System.out.println("\n--- Livros Registrados ---");
        livros.forEach(l -> System.out.println(" - " + l.getTitulo() + " (" + l.getIdioma() + ")"));
    }

    private void listarAutoresRegistrador(){
        var autores = autorRepository.findAll();
        if (autores.isEmpty()){
            System.out.println("Nenhum autor registrado.");
            return;
        }
        System.out.println("\n--- Autores Registrados ---");
        autores.forEach(autor -> System.out.println("- " + autor.getNome() + " (" + autor.getAnoNascimento() + " - " + (autor.getAnoFalecimento() != null ? autor.getAnoFalecimento() : "vivo") + ")"));
    }
    private void listarAutoresVivosEmAno(){
        System.out.println("Digite o ano para verificar os autores vivos: ");
        int ano = sc.nextInt();
        sc.nextLine();
        var autores = autorRepository.findAutoresVivosNoAno(ano);

        if(autores.isEmpty()){
            System.out.println("Nenhum autor vivo encontrado nesse ano.");
            return;
        }
        System.out.println("\n--- Autores vivos em ano " + ano + " ---");
        autores.forEach(autor -> System.out.println("- " + autor.getNome()));
    }
    private void listarLivrosPorIdiomas(){
        System.out.println("Digite o idioma (ex: en, fr, pt): ");
        String idioma = sc.nextLine().trim();

        var livros = livroRepository.findByIdiomaIgnoreCase(idioma);
        if (livros.isEmpty()){
            System.out.println("Nenhum livro encontrado nesse idioma.");
            return;
        }
        System.out.println("\n--- Livros no Idioma " + idioma + " ---");
        livros.forEach(livro -> System.out.println("- " + livro.getTitulo()));
    }

}
