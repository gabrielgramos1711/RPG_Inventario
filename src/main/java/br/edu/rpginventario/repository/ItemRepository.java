package br.edu.rpginventario.repository;

import br.edu.rpginventario.model.Item;
import br.edu.rpginventario.util.CsvUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ItemRepository {
    private static final String HEADER =
            "id,nome,categoria,raridade,quantidade,valor,descricao";
    private final Path arquivo;

    public ItemRepository(Path arquivo) {
        this.arquivo = arquivo;
    }

    public List<Item> carregar() {
        List<Item> itens = new ArrayList<>();
        if (!Files.exists(arquivo)) {
            return itens;
        }

        try {
            List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
            for (int i = 1; i < linhas.size(); i++) {
                if (linhas.get(i).isBlank()) continue;
                List<String> c = CsvUtil.decodeLine(linhas.get(i));
                if (c.size() != 7) continue;
                try {
                    itens.add(new Item(c.get(0), c.get(1), c.get(2), c.get(3),
                            Integer.parseInt(c.get(4)),
                            Double.parseDouble(c.get(5)), c.get(6)));
                } catch (NumberFormatException ignored) {
                    // Ignora apenas a linha inválida e continua carregando as demais.
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler o arquivo de dados: " + e.getMessage(), e);
        }
        return itens;
    }

    public void salvar(List<Item> itens) {
        try {
            Path parent = arquivo.getParent();
            if (parent != null) Files.createDirectories(parent);

            List<String> linhas = new ArrayList<>();
            linhas.add(HEADER);
            for (Item item : itens) {
                linhas.add(String.join(",",
                        CsvUtil.encode(item.getId()),
                        CsvUtil.encode(item.getNome()),
                        CsvUtil.encode(item.getCategoria()),
                        CsvUtil.encode(item.getRaridade()),
                        CsvUtil.encode(Integer.toString(item.getQuantidade())),
                        CsvUtil.encode(Double.toString(item.getValor())),
                        CsvUtil.encode(item.getDescricao())));
            }
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível salvar os dados: " + e.getMessage(), e);
        }
    }
}
