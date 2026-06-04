# Como abrir no NetBeans

1. Abra o NetBeans.
2. Clique em **File > Open Project**.
3. Selecione esta pasta:

   `C:\Users\João\Downloads\gestao-projetos\projeto`

4. Aguarde o NetBeans carregar o Maven.
5. Clique com o botão direito no projeto e escolha **Run**.
6. Acesse no navegador:

   `http://localhost:8081/`

## Observações

- O projeto foi configurado para Java 17.
- A classe principal da versão web é `com.sistema.GestaoProjetosApplication`.
- O arquivo `nbactions.xml` informa ao NetBeans que o comando **Run** deve compilar e iniciar a classe principal pelo Maven.
