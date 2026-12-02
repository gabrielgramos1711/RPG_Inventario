package br.edu.rpginventario.service;

import br.edu.rpginventario.model.Item;
import br.edu.rpginventario.repository.ItemRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class InventarioService {
    private final ItemRepository repository;
    private final List<Item> itens;

    public InventarioService(ItemRepository repository) {
        this.repository = repository;
        this.itens = new ArrayList<>(repository.carregar());
    }

    public List<Item> listar() {
        return new ArrayList<>(itens);
    }

    public void adicionar(String nome, String categoria, String raridade,
                          int quantidade, double valor, String descricao) {
        validar(nome, categoria, raridade, quantidade, valor);
        boolean duplicado = itens.stream().anyMatch(i ->
                i.getNome().equalsIgnoreCase(nome.trim())
                        && i.getCategoria().equalsIgnoreCase(categoria));
        if (duplicado) {
            throw new IllegalArgumentException("Já existe um item com esse nome e categoria.");
        }
        itens.add(new Item(nome.trim(), categoria, raridade, quantidade, valor, descricao.trim()));
        persistir();
    }

    public void atualizar(String id, String nome, String categoria, String raridade,
                          int quantidade, double valor, String descricao) {
        validar(nome, categoria, raridade, quantidade, valor);
        Item item = buscarPorId(id).orElseThrow(
                () -> new IllegalArgumentException("O item selecionado não foi encontrado."));
        boolean duplicado = itens.stream().anyMatch(i ->
                !i.getId().equals(id)
                        && i.getNome().equalsIgnoreCase(nome.trim())
                        && i.getCategoria().equalsIgnoreCase(categoria));
        if (duplicado) {
            throw new IllegalArgumentException("Já existe outro item com esse nome e categoria.");
        }
        item.atualizar(nome.trim(), categoria, raridade, quantidade, valor, descricao.trim());
        persistir();
    }

    public void excluir(String id) {
        boolean removido = itens.removeIf(i -> i.getId().equals(id));
        if (!removido) throw new IllegalArgumentException("O item selecionado não foi encontrado.");
        persistir();
    }

    public Optional<Item> buscarPorId(String id) {
        return itens.stream().filter(i -> i.getId().equals(id)).findFirst();
    }

    private void validar(String nome, String categoria, String raridade, int quantidade, double valor) {
        if (nome == null || nome.trim().isEmpty())
            throw new IllegalArgumentException("Informe o nome do item.");
        if (categoria == null || categoria.isBlank())
            throw new IllegalArgumentException("Selecione uma categoria.");
        if (raridade == null || raridade.isBlank())
            throw new IllegalArgumentException("Selecione a raridade.");
        if (quantidade < 1)
            throw new IllegalArgumentException("A quantidade deve ser pelo menos 1.");
        if (!Double.isFinite(valor) || valor < 0)
            throw new IllegalArgumentException("O valor deve ser um número válido e não negativo.");
    }

    private void persistir() {
        repository.salvar(itens);
    }
}
