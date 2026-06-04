package com.gestao.ui;

import com.gestao.exception.NegocioException;
import com.gestao.service.RelatorioService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static com.gestao.ui.ConsoleUtil.*;

public class MenuRelatorio {
    private final RelatorioService relatorioService;

    public MenuRelatorio(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    public void executar() {
        boolean continuar = true;
        while (continuar) {
            limparTela();
            exibirCabecalho("RELATÓRIOS DE ACOMPANHAMENTO");
            System.out.println("1 - Relatório geral");
            System.out.println("2 - Relatório por projeto");
            System.out.println("3 - Relatório por equipe");
            System.out.println("4 - Exportar relatório geral para arquivo");
            System.out.println("0 - Voltar");
            int opcao = lerInt("Opção: ");

            try {
                switch (opcao) {
                    case 1 -> exibir(relatorioService.gerarRelatorioGeral());
                    case 2 -> {
                        long projetoId = lerLong("ID do projeto: ");
                        exibir(relatorioService.gerarRelatorioProjeto(projetoId));
                    }
                    case 3 -> {
                        long equipeId = lerLong("ID da equipe: ");
                        exibir(relatorioService.gerarRelatorioEquipe(equipeId));
                    }
                    case 4 -> exportarGeral();
                    case 0 -> continuar = false;
                    default -> exibirErro("Opção inválida.");
                }
            } catch (NegocioException e) {
                exibirErro(e.getMessage());
            } catch (IOException e) {
                exibirErro("Falha ao exportar: " + e.getMessage());
            }
            if (continuar && opcao != 0) {
                pausar();
            }
        }
    }

    private void exibir(String relatorio) {
        System.out.println(relatorio);
    }

    private void exportarGeral() throws IOException {
        String conteudo = relatorioService.gerarRelatorioGeral();
        String nomeArquivo = "relatorio_" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
        Path caminho = Path.of("relatorios", nomeArquivo);
        Files.createDirectories(caminho.getParent());
        Files.writeString(caminho, conteudo);
        exibirSucesso("Relatório salvo em: " + caminho.toAbsolutePath());
    }
}
