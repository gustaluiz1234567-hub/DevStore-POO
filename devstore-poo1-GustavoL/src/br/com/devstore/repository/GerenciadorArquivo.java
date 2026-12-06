package br.com.devstore.repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import br.com.devstore.model.Eletronico;
import br.com.devstore.model.Produto;
import br.com.devstore.model.Vestuario;

/**
 * Persistência do estoque em arquivo texto.
 *
 * Formato (separador ';'):
 *   E;codigo;nome;preco;quantidade;mesesGarantia
 *   V;codigo;nome;preco;quantidade;tamanho;material;descontoPromocional
 */
public class GerenciadorArquivo {

    private final Path arquivo;

    public GerenciadorArquivo(String caminho) {
        this.arquivo = Paths.get(caminho);
    }

    /** Grava com o padrão safe-write: escreve num .tmp e só então substitui o original. */
    public void salvar(List<Produto> produtos) throws IOException {
        Path pasta = arquivo.toAbsolutePath().getParent();
        if (pasta != null) {
            Files.createDirectories(pasta);
        }
        Path temporario = Paths.get(arquivo.toString() + ".tmp");

        try (BufferedWriter bw = Files.newBufferedWriter(temporario, StandardCharsets.UTF_8)) {
            for (Produto p : produtos) {
                bw.write(serializar(p));
                bw.newLine();
            }
        }

        try {
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** Lê o arquivo tolerando falhas: linhas inválidas são ignoradas com aviso. */
    public List<Produto> carregar() throws IOException {
        List<Produto> lista = new ArrayList<>();
        if (!Files.exists(arquivo)) {
            return lista; // primeira execução: nada a carregar
        }
        try (BufferedReader br = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            int numero = 0;
            while ((linha = br.readLine()) != null) {
                numero++;
                if (linha.trim().isEmpty()) {
                    continue;
                }
                try {
                    lista.add(desserializar(linha));
                } catch (RuntimeException e) {
                    System.out.println("[AVISO] Linha " + numero + " ignorada (" + e.getMessage() + ").");
                }
            }
        }
        return lista;
    }

    private String serializar(Produto p) {
        String nome = p.getNome().replace(';', ',');
        if (p instanceof Eletronico) {
            Eletronico e = (Eletronico) p;
            return String.join(";", "E", String.valueOf(e.getCodigo()), nome,
                    String.valueOf(e.getPrecoBase()), String.valueOf(e.getQuantidade()),
                    String.valueOf(e.getMesesGarantia()));
        }
        Vestuario v = (Vestuario) p;
        return String.join(";", "V", String.valueOf(v.getCodigo()), nome,
                String.valueOf(v.getPrecoBase()), String.valueOf(v.getQuantidade()),
                v.getTamanho(), v.getMaterial().replace(';', ','),
                String.valueOf(v.getDescontoPromocional()));
    }

    private Produto desserializar(String linha) {
        String[] c = linha.split(";");
        switch (c[0]) {
            case "E":
                return new Eletronico(Integer.parseInt(c[1]), c[2], Double.parseDouble(c[3]),
                        Integer.parseInt(c[4]), Integer.parseInt(c[5]));
            case "V":
                return new Vestuario(Integer.parseInt(c[1]), c[2], Double.parseDouble(c[3]),
                        Integer.parseInt(c[4]), c[5], c[6], Double.parseDouble(c[7]));
            default:
                throw new IllegalArgumentException("tipo desconhecido '" + c[0] + "'");
        }
    }
}
