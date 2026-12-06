package br.com.devstore.main;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

import br.com.devstore.exception.CodigoInvalidoException;
import br.com.devstore.exception.EstoqueEsgotadoException;
import br.com.devstore.interfaces.Promocional;
import br.com.devstore.model.Eletronico;
import br.com.devstore.model.Produto;
import br.com.devstore.model.Vestuario;
import br.com.devstore.repository.GerenciadorArquivo;
import br.com.devstore.service.CaixaDevStore;
import br.com.devstore.service.GalpaoEstoque;
import br.com.devstore.service.GerenciadorEstoque;

/** Ponto de entrada da aplicação DevStore (menu de console). */
public class PrincipalDevStore {

    private static final Scanner entrada = new Scanner(System.in);
    private static final GerenciadorEstoque estoque = new GerenciadorEstoque();
    private static final GalpaoEstoque galpao = new GalpaoEstoque(4, 5);
    private static final CaixaDevStore caixa = new CaixaDevStore();
    private static final GerenciadorArquivo arquivo = new GerenciadorArquivo("dados/estoque_devstore.txt");

    public static void main(String[] args) {
        carregarEstoque();
        int opcao;
        do {
            System.out.println("\n========== DEVSTORE ==========");
            System.out.println("1 - Catálogo de produtos");
            System.out.println("2 - Galpão (mapa 2D)");
            System.out.println("3 - Ordenação do estoque");
            System.out.println("4 - Frente de caixa (PDV)");
            System.out.println("5 - Persistência em arquivo");
            System.out.println("6 - Demonstração de polimorfismo");
            System.out.println("0 - Sair");
            opcao = lerInt("Escolha: ");
            switch (opcao) {
                case 1: menuCatalogo(); break;
                case 2: menuGalpao(); break;
                case 3: menuOrdenacao(); break;
                case 4: menuCaixa(); break;
                case 5: menuPersistencia(); break;
                case 6: demonstrarPolimorfismo(); break;
                case 0: salvarEstoque(); System.out.println("Até logo!"); break;
                default: System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    // ================= CATÁLOGO =================

    private static void menuCatalogo() {
        int op;
        do {
            System.out.println("\n--- CATÁLOGO ---");
            System.out.println("1 - Listar produtos");
            System.out.println("2 - Cadastrar eletrônico");
            System.out.println("3 - Cadastrar vestuário");
            System.out.println("4 - Buscar por código");
            System.out.println("5 - Buscar por nome");
            System.out.println("6 - Remover por código");
            System.out.println("0 - Voltar");
            op = lerInt("Escolha: ");
            try {
                switch (op) {
                    case 1: estoque.exibirEstoque("ESTOQUE ATUAL"); break;
                    case 2: cadastrarEletronico(); break;
                    case 3: cadastrarVestuario(); break;
                    case 4:
                        System.out.println(estoque.buscarProdutoPorCodigo(lerInt("Código: ")));
                        break;
                    case 5: buscarPorNome(); break;
                    case 6:
                        Produto r = estoque.removerProdutoPorCodigo(lerInt("Código: "));
                        System.out.println("Removido: " + r.getNome()
                                + " | Total no estoque: " + estoque.getQuantidadeProdutos());
                        break;
                    case 0: break;
                    default: System.out.println("Opção inválida.");
                }
            } catch (CodigoInvalidoException e) {
                System.out.println("[ERRO] " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("[DADO INVÁLIDO] " + e.getMessage());
            }
        } while (op != 0);
    }

    private static void cadastrarEletronico() throws CodigoInvalidoException {
        int codigo = lerInt("Código: ");
        String nome = lerTexto("Nome: ");
        double preco = lerDouble("Preço base: ");
        int qtd = lerInt("Quantidade: ");
        int garantia = lerInt("Garantia (meses): ");
        estoque.cadastrarProduto(new Eletronico(codigo, nome, preco, qtd, garantia));
        System.out.println("Eletrônico cadastrado com sucesso.");
    }

    private static void cadastrarVestuario() throws CodigoInvalidoException {
        int codigo = lerInt("Código: ");
        String nome = lerTexto("Nome: ");
        double preco = lerDouble("Preço base: ");
        int qtd = lerInt("Quantidade: ");
        String tamanho = lerTexto("Tamanho (P/M/G...): ");
        String material = lerTexto("Material: ");
        double desc = lerDouble("Desconto promocional (%): ");
        estoque.cadastrarProduto(new Vestuario(codigo, nome, preco, qtd, tamanho, material, desc));
        System.out.println("Vestuário cadastrado com sucesso.");
    }

    private static void buscarPorNome() {
        List<Produto> achados = estoque.buscarProdutosPorNome(lerTexto("Trecho do nome: "));
        if (achados.isEmpty()) {
            System.out.println("Nenhum produto encontrado.");
        }
        for (Produto p : achados) {
            System.out.println(p);
        }
    }

    // ================= GALPÃO =================

    private static void menuGalpao() {
        int op;
        do {
            System.out.println("\n--- GALPÃO ---");
            System.out.println("1 - Exibir mapa");
            System.out.println("2 - Alocar produto");
            System.out.println("3 - Remover produto de uma posição");
            System.out.println("0 - Voltar");
            op = lerInt("Escolha: ");
            try {
                switch (op) {
                    case 1: galpao.exibirMapaGalpao(); break;
                    case 2:
                        Produto p = estoque.buscarProdutoPorCodigo(lerInt("Código do produto: "));
                        int c = lerInt("Corredor (0-" + (galpao.getCorredores() - 1) + "): ");
                        int pr = lerInt("Prateleira (0-" + (galpao.getPrateleiras() - 1) + "): ");
                        if (!galpao.posicaoValida(c, pr)) {
                            System.out.println("[ERRO] Posição inexistente no galpão.");
                        } else if (galpao.estaOcupada(c, pr)) {
                            System.out.println("[ERRO] Posição já ocupada.");
                        } else {
                            galpao.alocarProduto(p, c, pr);
                            System.out.println("Produto alocado com sucesso.");
                        }
                        break;
                    case 3:
                        Produto rem = galpao.removerProduto(lerInt("Corredor: "), lerInt("Prateleira: "));
                        System.out.println(rem == null ? "[ERRO] Posição vazia ou inválida."
                                : "Removido da prateleira: " + rem.getNome());
                        break;
                    case 0: break;
                    default: System.out.println("Opção inválida.");
                }
            } catch (CodigoInvalidoException e) {
                System.out.println("[ERRO] " + e.getMessage());
            }
        } while (op != 0);
    }

    // ================= ORDENAÇÃO =================

    private static void menuOrdenacao() {
        int op;
        do {
            System.out.println("\n--- ORDENAÇÃO ---");
            System.out.println("1 - Bubble Sort por preço (crescente)");
            System.out.println("2 - Selection Sort por nome (A-Z)");
            System.out.println("0 - Voltar");
            op = lerInt("Escolha: ");
            if (op == 1 || op == 2) {
                estoque.exibirEstoque("ANTES DA ORDENAÇÃO");
                long ns = (op == 1) ? estoque.ordenarEstoquePorPreco() : estoque.ordenarEstoquePorNome();
                estoque.exibirEstoque("DEPOIS DA ORDENAÇÃO");
                System.out.printf("Tempo: %.4f ms%n", ns / 1_000_000.0);
            } else if (op != 0) {
                System.out.println("Opção inválida.");
            }
        } while (op != 0);
    }

    // ================= PDV =================

    private static void menuCaixa() {
        int op;
        do {
            System.out.println("\n--- FRENTE DE CAIXA ---");
            System.out.println("1 - Adicionar item ao carrinho");
            System.out.println("2 - Finalizar venda (emitir cupom fiscal)");
            System.out.println("3 - Cancelar venda (estorno)");
            System.out.println("0 - Voltar");
            op = lerInt("Escolha: ");
            try {
                switch (op) {
                    case 1:
                        Produto p = estoque.buscarProdutoPorCodigo(lerInt("Código: "));
                        caixa.adicionarItem(p, lerInt("Quantidade: "));
                        System.out.println("Item adicionado. Total parcial: " + Produto.moeda(caixa.calcularTotal()));
                        break;
                    case 2:
                        if (caixa.carrinhoVazio()) {
                            System.out.println("Carrinho vazio.");
                        } else {
                            caixa.emitirCupomFiscal();
                            caixa.finalizarVenda();
                            salvarEstoque();
                        }
                        break;
                    case 3:
                        if (caixa.carrinhoVazio()) {
                            System.out.println("Carrinho vazio.");
                        } else {
                            caixa.cancelarVenda();
                            System.out.println("Venda cancelada. Itens devolvidos ao estoque.");
                        }
                        break;
                    case 0:
                        if (!caixa.carrinhoVazio()) {
                            caixa.cancelarVenda();
                            System.out.println("Carrinho pendente cancelado e estornado.");
                        }
                        break;
                    default: System.out.println("Opção inválida.");
                }
            } catch (CodigoInvalidoException | EstoqueEsgotadoException e) {
                System.out.println("[ERRO] " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("[DADO INVÁLIDO] " + e.getMessage());
            }
        } while (op != 0);
    }

    // ================= PERSISTÊNCIA =================

    private static void menuPersistencia() {
        System.out.println("\n--- PERSISTÊNCIA ---");
        System.out.println("1 - Salvar estoque em disco");
        System.out.println("2 - Recarregar estoque do disco (descarta alterações não salvas)");
        System.out.println("0 - Voltar");
        int op = lerInt("Escolha: ");
        if (op == 1) {
            salvarEstoque();
        } else if (op == 2) {
            carregarEstoque();
        }
    }

    private static void carregarEstoque() {
        try {
            estoque.substituirCatalogo(arquivo.carregar());
            System.out.println("Estoque carregado: " + estoque.getQuantidadeProdutos() + " produtos.");
        } catch (IOException e) {
            System.out.println("[ERRO DE E/S] Não foi possível ler o arquivo: " + e.getMessage());
        }
    }

    private static void salvarEstoque() {
        try {
            arquivo.salvar(estoque.getProdutos());
            System.out.println("Estoque salvo em disco.");
        } catch (IOException e) {
            System.out.println("[ERRO DE E/S] Não foi possível gravar o arquivo: " + e.getMessage());
        }
    }

    // ================= POLIMORFISMO =================

    private static void demonstrarPolimorfismo() {
        System.out.println("\n--- POLIMORFISMO DINÂMICO ---");
        for (Produto p : estoque.getProdutos()) {
            // A JVM escolhe a versão de calcularPrecoFinal() conforme o tipo real do objeto.
            System.out.printf("%-22s base %-12s -> final %s%n",
                    p.getNome(), Produto.moeda(p.getPrecoBase()), Produto.moeda(p.calcularPrecoFinal()));

            // instanceof + downcasting seguro para acessar métodos exclusivos.
            if (p instanceof Eletronico) {
                Eletronico e = (Eletronico) p;
                System.out.println("    Eletrônico com garantia de " + e.getMesesGarantia() + " meses");
            } else if (p instanceof Vestuario) {
                Vestuario v = (Vestuario) p;
                System.out.println("    Vestuário tamanho " + v.getTamanho() + ", material " + v.getMaterial());
            }
            // Interface Promocional: cupom de 5% aplicado só para demonstração e depois zerado.
            if (p instanceof Promocional) {
                Promocional promo = (Promocional) p;
                promo.aplicarCupomDesconto(5);
                System.out.println("    Com cupom de 5%: " + Produto.moeda(p.calcularPrecoFinal()));
                promo.aplicarCupomDesconto(0);
            }
        }
    }

    // ================= LEITURA SEGURA =================

    private static String lerTexto(String msg) {
        System.out.print(msg);
        return entrada.nextLine();
    }

    private static int lerInt(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Integer.parseInt(entrada.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private static double lerDouble(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Double.parseDouble(entrada.nextLine().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido (ex: 49,90).");
            }
        }
    }
}
