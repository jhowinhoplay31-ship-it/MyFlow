# Plataforma de Gestão de Projetos e Fluxos de Trabalho

Sistema completo em **Java 17** para gerenciar usuários, projetos, equipes, tarefas e relatórios de acompanhamento.

## Requisitos

- Java 17 ou superior
- Maven 3.8+

## Interface web (HTML/CSS)

Coloque seus arquivos em:

```
src/main/resources/static/
├── index.html
├── css/
│   └── style.css      (ou o nome do seu arquivo)
└── js/
    └── app.js         (cliente da API — já incluído)
```

Arquivos da interface:

- `index.html` — páginas Dashboard, Usuários, Projetos e Equipes
- `css/style.css` — layout responsivo
- `js/app.js` — integração com a API REST

Inicie o servidor:

```bash
run-web.bat
```

Acesse: **http://localhost:8081/**

## Como executar (console Java puro)

```bash
run.bat
```

Ou com Maven:

```bash
mvn compile exec:java -Dexec.mainClass=com.gestao.Main
```

Ou gerar o JAR e executar:

```bash
mvn package
java -jar target/gestao-projetos-1.0.0.jar
```

## Login de demonstração

| Login  | Senha    | Perfil         |
|--------|----------|----------------|
| admin  | admin123 | Administrador  |
| carlos | ger123   | Gerente        |
| maria  | col123   | Colaborador    |

## Funcionalidades

### Usuários
- Cadastro com nome, CPF, e-mail, cargo, login e senha
- Perfis: Administrador, Gerente e Colaborador
- CRUD completo (apenas Administrador no menu)

### Projetos
- Nome, descrição, datas e status (Planejado, Em andamento, Concluído, Cancelado)
- Gerente obrigatório (perfil Gerente)
- Alocação de equipes (uma equipe pode atuar em vários projetos)

### Equipes
- Nome, descrição e membros (usuários)
- Vínculo flexível com múltiplos projetos

### Tarefas
- Título, descrição, prazo, status e responsável
- Vinculadas a projetos

### Relatórios
- Relatório geral (usuários, projetos, equipes, tarefas, resumo executivo)
- Relatório por projeto (equipes, tarefas, progresso)
- Relatório por equipe (membros e projetos)
- Exportação do relatório geral para `relatorios/`

## Estrutura do projeto

```
src/main/java/com/gestao/
├── Main.java
├── AplicacaoContexto.java
├── enums/          # PerfilAcesso, StatusProjeto, StatusTarefa
├── model/          # Usuario, Projeto, Equipe, Tarefa
├── repository/     # Persistência em memória
├── service/        # Regras de negócio
├── ui/             # Menus console
├── util/           # Validação de CPF e e-mail
└── exception/
```

## Observações

- Os dados são armazenados **em memória** (reiniciam ao fechar o programa).
- Na inicialização, dados de demonstração são carregados automaticamente.
- CPFs de exemplo são válidos segundo o algoritmo oficial.
