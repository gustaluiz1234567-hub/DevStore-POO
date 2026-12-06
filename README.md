# DevStore — Controle de Estoque e Vendas

**Estudante:** Gustavo Luiz F. Vaz
**Matrícula:** 18060
**Curso / Disciplina:** Análise e Desenvolvimento de Sistemas — Programação Orientada a Objetos I (POO I)
**Trabalho:** Projeto Integrador da N2

Programa em Java, executado pelo console, que reúne cadastro de produtos, mapa do galpão, ordenação do estoque, frente de caixa (PDV) e armazenamento dos dados em arquivo de texto.

## Organização das pastas

```text
devstore-poo1-SEUNOME/
├── .gitignore
├── README.md
├── dados/
│   └── estoque_devstore.txt
└── src/br/com/devstore/
    ├── exception/   CodigoInvalidoException, EstoqueEsgotadoException
    ├── interfaces/  Vendavel, Promocional
    ├── main/        PrincipalDevStore
    ├── model/       Produto (abstrata), Eletronico, Vestuario
    ├── repository/  GerenciadorArquivo
    └── service/     GerenciadorEstoque, GalpaoEstoque, CaixaDevStore
```

## Passo a passo para rodar

Você precisa do JDK 8 (ou mais novo) instalado e disponível no PATH. Rode os comandos **na pasta raiz do repositório**, pois o arquivo de dados é acessado por caminho relativo (`dados/estoque_devstore.txt`).

```bash
mkdir -p bin
javac -encoding UTF-8 -d bin -sourcepath src src/br/com/devstore/main/PrincipalDevStore.java
java -cp bin br.com.devstore.main.PrincipalDevStore
```

No prompt de comando do Windows, crie a pasta com `mkdir bin`. Se os acentos saírem trocados, execute `chcp 65001` antes de iniciar o programa.

## Andamento dos módulos

| Módulo | O que foi pedido | Onde foi feito | Situação |
| --- | --- | --- | --- |
| 01 | Subclasse `Vestuario` e busca sequencial por código | `Vestuario`, `GerenciadorEstoque.buscarProdutoPorCodigo` | ✅ |
| 02 | Matriz 2D do galpão com `alocarProduto` e `exibirMapaGalpao` | `GalpaoEstoque` | ✅ |
| 03 | Ordenação por preço (Bubble Sort) e por nome (Selection Sort) | `GerenciadorEstoque.ordenarEstoquePorPreco` e `ordenarEstoquePorNome` | ✅ |
| 04 | Polimorfismo, `@Override`, `instanceof` e downcasting | `calcularPrecoFinal()` nas subclasses e opção 6 do menu | ✅ |
| 05 | `Produto` abstrata e interfaces `Vendavel` e `Promocional` | pacotes `model` e `interfaces` | ✅ |
| 06 | Uso de `ArrayList<Produto>`, remoção por código e `size()` | `GerenciadorEstoque` | ✅ |
| 07 | Exceções checadas, `throw` e `try-catch` nos menus | pacote `exception` e `PrincipalDevStore` | ✅ |
| 08 | Leitura e escrita com `BufferedReader`/`BufferedWriter` e try-with-resources | `GerenciadorArquivo` | ✅ |
| 09 | Integração final, README e apresentação | este repositório | ✅ |

## Regras de cálculo e funcionamento

- **Eletrônicos:** o valor final soma 15% de imposto de importação ao preço base e, depois, subtrai o cupom aplicado, se houver.
- **Vestuário:** o valor final parte do preço base já reduzido pelo desconto promocional do próprio item e, em seguida, subtrai o cupom, se houver.
- **Galpão:** são 4 corredores com 5 prateleiras cada. O mapa indica `[LIVRE]` ou `[OCUPADO]` em cada posição e informa o percentual de ocupação.
- **Gravação segura:** os dados são escritos primeiro em um arquivo `.tmp`, que só depois substitui o arquivo definitivo, evitando perda de informação caso a gravação seja interrompida.

## Layout do arquivo de dados

Cada linha representa um produto, com campos separados por ponto e vírgula:

```text
E;codigo;nome;preco;quantidade;mesesGarantia
V;codigo;nome;preco;quantidade;tamanho;material;descontoPromocional
```

## Capturas de tela
<img width="760" height="408" alt="01-menu-principal" src="https://github.com/user-attachments/assets/a7e68a9f-8bf6-4e17-960a-873c4519d33f" />
<img width="760" height="408" alt="02-mapa-galpao" src="https://github.com/user-attachments/assets/977a21e6-cf89-4ce4-958d-e695bc4083b8" />
<img width="1098" height="504" alt="03-ordenacao" src="https://github.com/user-attachments/assets/360cbbf4-fc29-4870-ab96-a19d71c9b035" />
<img width="1204" height="312" alt="04-cupom-fiscal" src="https://github.com/user-attachments/assets/08ed6d05-fbe5-461e-8567-c14a72da69ed" />
