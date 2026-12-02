package br.edu.rpginventario.model;

import java.util.UUID;

public class Item {
    private final String id;
    private String nome;
    private String categoria;
    private String raridade;
    private int quantidade;
    private double valor;
    private String descricao;

    public Item(String nome, String categoria, String raridade,
                int quantidade, double valor, String descricao) {
        this(UUID.randomUUID().toString(), nome, categoria, raridade,
                quantidade, valor, descricao);
    }

    public Item(String id, String nome, String categoria, String raridade,
                int quantidade, double valor, String descricao) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.raridade = raridade;
        this.quantidade = quantidade;
        this.valor = valor;
        this.descricao = descricao;
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getCategoria() { return categoria; }
    public String getRaridade() { return raridade; }
    public int getQuantidade() { return quantidade; }
    public double getValor() { return valor; }
    public String getDescricao() { return descricao; }

    public void atualizar(String nome, String categoria, String raridade,
                          int quantidade, double valor, String descricao) {
        this.nome = nome;
        this.categoria = categoria;
        this.raridade = raridade;
        this.quantidade = quantidade;
        this.valor = valor;
        this.descricao = descricao;
    }
}
