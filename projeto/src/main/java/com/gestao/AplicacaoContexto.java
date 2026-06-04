package com.gestao;

import com.gestao.enums.PerfilAcesso;
import com.gestao.enums.StatusProjeto;
import com.gestao.enums.StatusTarefa;
import com.gestao.repository.EquipeRepositorio;
import com.gestao.repository.ProjetoRepositorio;
import com.gestao.repository.TarefaRepositorio;
import com.gestao.repository.UsuarioRepositorio;
import com.gestao.service.EquipeService;
import com.gestao.service.ProjetoService;
import com.gestao.service.RelatorioService;
import com.gestao.service.TarefaService;
import com.gestao.service.UsuarioService;

import java.time.LocalDate;

public class AplicacaoContexto {
    private final UsuarioService usuarioService;
    private final ProjetoService projetoService;
    private final EquipeService equipeService;
    private final TarefaService tarefaService;
    private final RelatorioService relatorioService;

    public AplicacaoContexto() {
        UsuarioRepositorio usuarioRepositorio = new UsuarioRepositorio();
        ProjetoRepositorio projetoRepositorio = new ProjetoRepositorio();
        EquipeRepositorio equipeRepositorio = new EquipeRepositorio();
        TarefaRepositorio tarefaRepositorio = new TarefaRepositorio();

        usuarioService = new UsuarioService(usuarioRepositorio);
        projetoService = new ProjetoService(projetoRepositorio, usuarioService);
        equipeService = new EquipeService(equipeRepositorio, usuarioService);
        tarefaService = new TarefaService(tarefaRepositorio, projetoService, usuarioService);
        relatorioService = new RelatorioService(usuarioService, projetoService, equipeService, tarefaService);

        carregarDadosDemonstracao();
    }

    private void carregarDadosDemonstracao() {
        usuarioService.cadastrar("Ana Administradora", "11144477735",
                "ana@empresa.com", "Diretora de TI", "admin", "admin123", PerfilAcesso.ADMINISTRADOR);
        var gerente = usuarioService.cadastrar("Carlos Gerente", "52998224725",
                "carlos@empresa.com", "Gerente de Projetos", "carlos", "ger123", PerfilAcesso.GERENTE);
        var colab1 = usuarioService.cadastrar("Maria Colaboradora", "39053344705",
                "maria@empresa.com", "Desenvolvedora", "maria", "col123", PerfilAcesso.COLABORADOR);
        var colab2 = usuarioService.cadastrar("João Colaborador", "15350946056",
                "joao@empresa.com", "Analista de QA", "joao", "col123", PerfilAcesso.COLABORADOR);

        var equipeDev = equipeService.cadastrar("Equipe Desenvolvimento",
                "Equipe responsável por implementação de sistemas");
        equipeService.adicionarMembro(equipeDev.getId(), colab1.getId());
        equipeService.adicionarMembro(equipeDev.getId(), colab2.getId());

        var projeto = projetoService.cadastrar("Sistema de Gestão",
                "Plataforma interna de gestão de projetos",
                LocalDate.now().minusDays(10),
                LocalDate.now().plusMonths(3),
                StatusProjeto.EM_ANDAMENTO,
                gerente.getId());

        projetoService.alocarEquipe(projeto.getId(), equipeDev.getId());

        tarefaService.cadastrar("Modelagem do banco de dados",
                "Criar diagrama ER e scripts iniciais",
                LocalDate.now().plusDays(7),
                StatusTarefa.CONCLUIDA,
                projeto.getId(),
                colab1.getId());

        tarefaService.cadastrar("Implementar cadastro de usuários",
                "CRUD completo de usuários com perfis",
                LocalDate.now().plusDays(14),
                StatusTarefa.EM_ANDAMENTO,
                projeto.getId(),
                colab1.getId());

        tarefaService.cadastrar("Testes de integração",
                "Validar fluxos principais do sistema",
                LocalDate.now().plusDays(21),
                StatusTarefa.PENDENTE,
                projeto.getId(),
                colab2.getId());
    }

    public UsuarioService getUsuarioService() {
        return usuarioService;
    }

    public ProjetoService getProjetoService() {
        return projetoService;
    }

    public EquipeService getEquipeService() {
        return equipeService;
    }

    public TarefaService getTarefaService() {
        return tarefaService;
    }

    public RelatorioService getRelatorioService() {
        return relatorioService;
    }
}
