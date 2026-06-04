package com.sistema;

import com.sistema.enums.PerfilUsuario;
import com.sistema.enums.StatusProjeto;
import com.sistema.model.Equipe;
import com.sistema.model.Projeto;
import com.sistema.model.Usuario;
import com.sistema.repository.EquipeRepository;
import com.sistema.repository.ProjetoRepository;
import com.sistema.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

// Esta classe coloca alguns dados de exemplo no banco H2 toda vez que o sistema inicia.
// Assim fica mais facil testar o projeto sem precisar cadastrar tudo do zero.
@Component
public class DataLoader implements CommandLineRunner {

    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private ProjetoRepository projetoRepo;
    @Autowired private EquipeRepository equipeRepo;

    @Override
    public void run(String... args) {
        // Usuarios de exemplo
        Usuario admin = usuarioRepo.save(new Usuario(
            "Carlos Admin", "11111111111", "carlos@empresa.com",
            "Diretor de TI", "carlos.admin", "senha123", PerfilUsuario.ADMINISTRADOR));

        Usuario gerente = usuarioRepo.save(new Usuario(
            "Ana Gerente", "22222222222", "ana@empresa.com",
            "Gerente de Projetos", "ana.gerente", "senha123", PerfilUsuario.GERENTE));

        Usuario colab1 = usuarioRepo.save(new Usuario(
            "Bruno Dev", "33333333333", "bruno@empresa.com",
            "Desenvolvedor", "bruno.dev", "senha123", PerfilUsuario.COLABORADOR));

        Usuario colab2 = usuarioRepo.save(new Usuario(
            "Julia Dev", "44444444444", "julia@empresa.com",
            "Desenvolvedora", "julia.dev", "senha123", PerfilUsuario.COLABORADOR));

        // Projetos de exemplo
        Projeto p1 = projetoRepo.save(new Projeto(
            "Sistema de Vendas", "Modernizacao do sistema de vendas",
            LocalDate.of(2026, 1, 10), LocalDate.of(2026, 6, 30), gerente));
        p1.setStatus(StatusProjeto.EM_ANDAMENTO);
        projetoRepo.save(p1);

        Projeto p2 = projetoRepo.save(new Projeto(
            "Portal do Cliente", "Novo portal web para clientes",
            LocalDate.of(2026, 3, 1), LocalDate.of(2026, 9, 30), gerente));

        // Equipe de exemplo
        Equipe equipe = new Equipe("Time Alpha", "Equipe principal de desenvolvimento");
        equipe.setMembros(List.of(colab1, colab2));
        equipe.setProjetos(List.of(p1, p2));
        equipeRepo.save(equipe);

        System.out.println("\n========================================");
        System.out.println("  DADOS DE EXEMPLO CARREGADOS COM SUCESSO");
        System.out.println("  Swagger UI: http://localhost:8081/swagger-ui.html");
        System.out.println("  H2 Console: http://localhost:8081/h2-console");
        System.out.println("  JDBC URL:   jdbc:h2:mem:gestao_db");
        System.out.println("========================================\n");
    }
}
