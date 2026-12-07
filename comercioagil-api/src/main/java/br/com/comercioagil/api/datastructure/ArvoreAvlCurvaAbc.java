package br.com.comercioagil.api.datastructure;

import br.com.comercioagil.api.model.record.ValorVendidoProduto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ArvoreAvlCurvaAbc {

    public static final Comparator<ValorVendidoProduto> ORDEM_CURVA_ABC = Comparator.comparing(
                    ValorVendidoProduto::valorVendido, Comparator.reverseOrder())
            .thenComparing(ValorVendidoProduto::nome)
            .thenComparing(ValorVendidoProduto::produtoId);

    private No raiz;

    public boolean inserir(ValorVendidoProduto produto) {
        validar(produto);
        int tamanhoAnterior = tamanho();
        raiz = inserir(raiz, produto);
        return tamanho() > tamanhoAnterior;
    }

    public Optional<ValorVendidoProduto> buscar(ValorVendidoProduto chave) {
        validar(chave);
        No atual = raiz;

        while (atual != null) {
            int comparacao = ORDEM_CURVA_ABC.compare(chave, atual.produto);

            if (comparacao == 0) {
                return Optional.of(atual.produto);
            }

            atual = comparacao < 0 ? atual.esquerdo : atual.direito;
        }

        return Optional.empty();
    }

    public boolean remover(ValorVendidoProduto chave) {
        validar(chave);
        int tamanhoAnterior = tamanho();
        raiz = remover(raiz, chave);
        return tamanho() < tamanhoAnterior;
    }

    public List<ValorVendidoProduto> emOrdem() {
        List<ValorVendidoProduto> produtos = new ArrayList<>(tamanho());
        emOrdem(raiz, produtos);
        return produtos;
    }

    public BigDecimal valorAcumuladoAntes(ValorVendidoProduto chave) {
        validar(chave);
        BigDecimal acumulado = BigDecimal.ZERO;
        No atual = raiz;

        while (atual != null) {
            int comparacao = ORDEM_CURVA_ABC.compare(chave, atual.produto);

            if (comparacao < 0) {
                atual = atual.esquerdo;
            } else {
                acumulado = acumulado.add(somaValores(atual.esquerdo));

                if (comparacao == 0) {
                    return acumulado;
                }

                acumulado = acumulado.add(atual.produto.valorVendido());
                atual = atual.direito;
            }
        }

        return acumulado;
    }

    public BigDecimal total() {
        return somaValores(raiz);
    }

    public int tamanho() {
        return tamanho(raiz);
    }

    public int altura() {
        return altura(raiz);
    }

    public boolean vazia() {
        return raiz == null;
    }

    No raiz() {
        return raiz;
    }

    private No inserir(No no, ValorVendidoProduto produto) {
        if (no == null) {
            return new No(produto);
        }

        int comparacao = ORDEM_CURVA_ABC.compare(produto, no.produto);

        if (comparacao < 0) {
            no.esquerdo = inserir(no.esquerdo, produto);
        } else if (comparacao > 0) {
            no.direito = inserir(no.direito, produto);
        } else {
            return no;
        }

        return balancear(no);
    }

    private No remover(No no, ValorVendidoProduto chave) {
        if (no == null) {
            return null;
        }

        int comparacao = ORDEM_CURVA_ABC.compare(chave, no.produto);

        if (comparacao < 0) {
            no.esquerdo = remover(no.esquerdo, chave);
        } else if (comparacao > 0) {
            no.direito = remover(no.direito, chave);
        } else if (no.esquerdo == null || no.direito == null) {
            return no.esquerdo != null ? no.esquerdo : no.direito;
        } else {
            No sucessor = menor(no.direito);
            no.produto = sucessor.produto;
            no.direito = remover(no.direito, sucessor.produto);
        }

        return balancear(no);
    }

    private No balancear(No no) {
        atualizar(no);
        int fator = fatorBalanceamento(no);

        if (fator > 1) {
            return fatorBalanceamento(no.esquerdo) >= 0 ? rotacionarDireita(no) : rotacionarEsquerdaDireita(no);
        }

        if (fator < -1) {
            return fatorBalanceamento(no.direito) <= 0 ? rotacionarEsquerda(no) : rotacionarDireitaEsquerda(no);
        }

        return no;
    }

    private No rotacionarDireita(No no) {
        No novaRaiz = no.esquerdo;
        no.esquerdo = novaRaiz.direito;
        novaRaiz.direito = no;
        atualizar(no);
        atualizar(novaRaiz);
        return novaRaiz;
    }

    private No rotacionarEsquerda(No no) {
        No novaRaiz = no.direito;
        no.direito = novaRaiz.esquerdo;
        novaRaiz.esquerdo = no;
        atualizar(no);
        atualizar(novaRaiz);
        return novaRaiz;
    }

    private No rotacionarEsquerdaDireita(No no) {
        no.esquerdo = rotacionarEsquerda(no.esquerdo);
        return rotacionarDireita(no);
    }

    private No rotacionarDireitaEsquerda(No no) {
        no.direito = rotacionarDireita(no.direito);
        return rotacionarEsquerda(no);
    }

    private void atualizar(No no) {
        no.altura = 1 + Math.max(altura(no.esquerdo), altura(no.direito));
        no.tamanho = 1 + tamanho(no.esquerdo) + tamanho(no.direito);
        no.somaValores = no.produto.valorVendido().add(somaValores(no.esquerdo)).add(somaValores(no.direito));
    }

    private void emOrdem(No no, List<ValorVendidoProduto> produtos) {
        if (no == null) {
            return;
        }

        emOrdem(no.esquerdo, produtos);
        produtos.add(no.produto);
        emOrdem(no.direito, produtos);
    }

    private No menor(No no) {
        No atual = no;

        while (atual.esquerdo != null) {
            atual = atual.esquerdo;
        }

        return atual;
    }

    private void validar(ValorVendidoProduto produto) {
        Objects.requireNonNull(produto, "O produto é obrigatório");
        Objects.requireNonNull(produto.valorVendido(), "O valor vendido é obrigatório");
        Objects.requireNonNull(produto.nome(), "O nome do produto é obrigatório");
        Objects.requireNonNull(produto.produtoId(), "O id do produto é obrigatório");
    }

    static int fatorBalanceamento(No no) {
        return no == null ? 0 : altura(no.esquerdo) - altura(no.direito);
    }

    private static int altura(No no) {
        return no == null ? 0 : no.altura;
    }

    private static int tamanho(No no) {
        return no == null ? 0 : no.tamanho;
    }

    private static BigDecimal somaValores(No no) {
        return no == null ? BigDecimal.ZERO : no.somaValores;
    }

    static final class No {

        private ValorVendidoProduto produto;
        private int altura;
        private int tamanho;
        private BigDecimal somaValores;
        private No esquerdo;
        private No direito;

        private No(ValorVendidoProduto produto) {
            this.produto = produto;
            this.altura = 1;
            this.tamanho = 1;
            this.somaValores = produto.valorVendido();
        }

        ValorVendidoProduto produto() {
            return produto;
        }

        int altura() {
            return altura;
        }

        int tamanho() {
            return tamanho;
        }

        BigDecimal somaValores() {
            return somaValores;
        }

        No esquerdo() {
            return esquerdo;
        }

        No direito() {
            return direito;
        }
    }
}
