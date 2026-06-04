# Guia simples do codigo

Este projeto foi deixado em um estilo mais facil de ler, como um projeto de estudo.
A ideia e conseguir abrir os arquivos e entender o que cada parte faz sem precisar conhecer muito de Java.

## Por onde comecar

1. `src/main/java/com/sistema/GestaoProjetosApplication.java`
   - E o arquivo que inicia o sistema.
   - Quando voce clica em **Run** no NetBeans, ele passa por aqui.

2. `src/main/resources/application.properties`
   - Configuracoes simples do projeto.
   - A porta do sistema esta como `8081`.

3. `src/main/java/com/sistema/model`
   - Sao as classes que representam as tabelas do banco.
   - Exemplo: `Usuario`, `Projeto` e `Equipe`.

4. `src/main/java/com/sistema/dto`
   - Sao classes simples usadas para receber e devolver dados pela API.

5. `src/main/java/com/sistema/repository`
   - Sao as classes que conversam com o banco de dados.
   - O Spring cria quase tudo automaticamente.

6. `src/main/java/com/sistema/service`
   - Aqui ficam as regras do sistema.
   - Exemplo: verificar se um usuario ja existe antes de cadastrar.

7. `src/main/java/com/sistema/controller`
   - Aqui ficam as rotas da API.
   - Exemplo: listar usuarios, cadastrar projeto e criar equipe.

8. `src/main/resources/static`
   - Aqui ficam os arquivos da tela web: HTML, CSS e JavaScript.

## Fluxo simples

Quando a tela pede para listar usuarios:

1. O JavaScript chama uma rota da API.
2. O controller recebe o pedido.
3. O service executa a regra.
4. O repository busca os dados no banco.
5. O resultado volta para a tela.

## Observacao

O projeto ainda usa Spring Boot, JPA e Maven, porque isso ajuda a rodar no NetBeans e montar a API web.
Mesmo assim, os trechos principais foram comentados para facilitar a leitura.
