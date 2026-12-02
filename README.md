# RPG Inventário

Aplicação desktop em Java Swing para administrar um inventário de RPG. O sistema permite cadastrar, listar, pesquisar, editar e excluir itens, mantendo os dados em um arquivo CSV local.

## Requisitos
- JDK 17 ou superior
- Nenhum banco de dados ou biblioteca externa

## Como executar

### Windows (PowerShell ou Prompt de Comando)
Na pasta raiz do projeto:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object { $_.FullName })
java -cp out br.edu.rpginventario.Main
```

### Linux / macOS
Na pasta raiz do projeto:

```bash
mkdir -p out
find src/main/java -name "*.java" -print0 | xargs -0 javac -encoding UTF-8 -d out
java -cp out br.edu.rpginventario.Main
```

O arquivo `data/itens.csv` será criado automaticamente na primeira gravação. Os dados são carregados ao iniciar o aplicativo. Execute o programa a partir da pasta raiz para que o caminho `data/itens.csv` seja encontrado.

## Funcionalidades
- Cadastro de itens com nome, categoria, raridade, quantidade, valor e descrição.
- Listagem em tabela com atualização automática.
- Pesquisa por nome ou descrição.
- Filtros por categoria e raridade.
- Edição de itens selecionados.
- Exclusão com confirmação.
- Validação de campos e mensagens de erro/sucesso.
- Persistência automática em CSV após inclusão, edição e exclusão.

## Organização do código
- `model/Item.java`: entidade e regras básicas do item.
- `repository/ItemRepository.java`: leitura e gravação do CSV.
- `service/InventarioService.java`: regras de negócio e validações.
- `view/MainFrame.java`: interface gráfica Swing.
- `util/CsvUtil.java`: codificação/decodificação segura de campos CSV.
- `Main.java`: inicialização da aplicação.

## Persistência
O arquivo CSV contém cabeçalho e os campos: id, nome, categoria, raridade, quantidade, valor e descrição. Campos com vírgulas, aspas ou quebras de linha são escapados segundo as regras do CSV. A gravação substitui o conteúdo anterior por uma versão atualizada dos registros.

## Checklist dos requisitos do trabalho
- [x] CRUD: inserir, listar, atualizar e excluir.
- [x] Organização em pacotes e classes.
- [x] POO: classe de domínio encapsulada, construtores, métodos e separação de responsabilidades.
- [x] GUI: JFrame, campos de texto, JComboBox, tabela e botões.
- [x] Validação básica e tratamento de exceções.
- [x] Persistência em arquivo CSV, sem banco de dados.
- [x] Documentação e instruções de execução.

## Roteiro rápido de demonstração
1. Abra o programa e cadastre uma Poção de Cura.
2. Cadastre uma Espada de Ferro com quantidade 1.
3. Pesquise por "Espada" e aplique um filtro de raridade.
4. Selecione um item, altere a quantidade e clique em **Salvar alterações**.
5. Exclua um item e confirme.
6. Feche e abra o aplicativo para demonstrar que os registros continuam salvos.

## Observações acadêmicas
O projeto foi desenvolvido para ser simples de estudar e apresentar. Leia as classes e pratique explicar o fluxo: a tela chama o serviço, o serviço valida os dados e o repositório persiste a lista no CSV.
