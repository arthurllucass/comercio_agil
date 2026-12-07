package br.com.comercioagil.api.estrutura;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import br.com.comercioagil.api.model.record.ValorVendidoProduto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ArvoreAvlCurvaAbcTest {

    private static final ValorVendidoProduto NOTEBOOK = produto(1, "Notebook Inspiron 15", "42000.00");
    private static final ValorVendidoProduto MOUSE = produto(2, "Mouse sem fio", "3000.00");
    private static final ValorVendidoProduto SSD = produto(3, "SSD 480 GB", "9000.00");
    private static final ValorVendidoProduto TECLADO = produto(4, "Teclado mecânico", "6000.00");
    private static final ValorVendidoProduto HEADSET = produto(5, "Headset gamer", "7000.00");

    private static final ValorVendidoProduto VALOR_30 = produto(30, "Produto 30", "30.00");
    private static final ValorVendidoProduto VALOR_20 = produto(20, "Produto 20", "20.00");
    private static final ValorVendidoProduto VALOR_10 = produto(10, "Produto 10", "10.00");

    @Nested
    class Rotacoes {

        @Test
        void casoEsquerdaEsquerdaAplicaRotacaoSimplesADireita() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(VALOR_10, VALOR_20, VALOR_30);

            assertRaizComFilhos(arvore, VALOR_20, VALOR_30, VALOR_10);
            assertIntegridade(arvore);
        }

        @Test
        void casoDireitaDireitaAplicaRotacaoSimplesAEsquerda() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(VALOR_30, VALOR_20, VALOR_10);

            assertRaizComFilhos(arvore, VALOR_20, VALOR_30, VALOR_10);
            assertIntegridade(arvore);
        }

        @Test
        void casoEsquerdaDireitaAplicaRotacaoDupla() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(VALOR_10, VALOR_30, VALOR_20);

            assertRaizComFilhos(arvore, VALOR_20, VALOR_30, VALOR_10);
            assertIntegridade(arvore);
        }

        @Test
        void casoDireitaEsquerdaAplicaRotacaoDupla() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(VALOR_30, VALOR_10, VALOR_20);

            assertRaizComFilhos(arvore, VALOR_20, VALOR_30, VALOR_10);
            assertIntegridade(arvore);
        }

        @Test
        void exemploDoRelatorioProduzRotacaoDuplaESimples() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(NOTEBOOK, MOUSE, SSD);
            assertRaizComFilhos(arvore, SSD, NOTEBOOK, MOUSE);

            arvore.inserir(TECLADO);
            arvore.inserir(HEADSET);

            ArvoreAvlCurvaAbc.No raiz = arvore.raiz();
            assertThat(raiz.produto()).isEqualTo(SSD);
            assertThat(raiz.esquerdo().produto()).isEqualTo(NOTEBOOK);
            assertThat(raiz.direito().produto()).isEqualTo(TECLADO);
            assertThat(raiz.direito().esquerdo().produto()).isEqualTo(HEADSET);
            assertThat(raiz.direito().direito().produto()).isEqualTo(MOUSE);
            assertThat(raiz.direito().somaValores()).isEqualByComparingTo("16000.00");
            assertThat(arvore.altura()).isEqualTo(3);
            assertIntegridade(arvore);
        }
    }

    @Nested
    class Operacoes {

        @Test
        void arvoreVazia() {
            ArvoreAvlCurvaAbc arvore = new ArvoreAvlCurvaAbc();

            assertThat(arvore.vazia()).isTrue();
            assertThat(arvore.tamanho()).isZero();
            assertThat(arvore.altura()).isZero();
            assertThat(arvore.total()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(arvore.emOrdem()).isEmpty();
            assertThat(arvore.buscar(NOTEBOOK)).isEmpty();
            assertThat(arvore.remover(NOTEBOOK)).isFalse();
            assertThat(arvore.valorAcumuladoAntes(NOTEBOOK)).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        void insercaoOrdenaPorValorDecrescente() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(NOTEBOOK, MOUSE, SSD, TECLADO, HEADSET);

            assertThat(arvore.vazia()).isFalse();
            assertThat(arvore.tamanho()).isEqualTo(5);
            assertThat(arvore.total()).isEqualByComparingTo("67000.00");
            assertThat(arvore.emOrdem()).containsExactly(NOTEBOOK, SSD, HEADSET, TECLADO, MOUSE);
            assertIntegridade(arvore);
        }

        @Test
        void insercaoDeChaveRepetidaEIgnorada() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(NOTEBOOK, MOUSE);

            assertThat(arvore.inserir(produto(1, "Notebook Inspiron 15", "42000")))
                    .isFalse();
            assertThat(arvore.tamanho()).isEqualTo(2);
            assertThat(arvore.total()).isEqualByComparingTo("45000.00");
        }

        @Test
        void insercaoComValoresIguaisDesempataPorNomeEId() {
            ValorVendidoProduto caboB = produto(7, "Cabo HDMI B", "1500.00");
            ValorVendidoProduto caboAId9 = produto(9, "Cabo HDMI A", "1500.00");
            ValorVendidoProduto caboAId8 = produto(8, "Cabo HDMI A", "1500.00");
            ValorVendidoProduto fonte = produto(6, "Fonte 500W", "2000.00");

            ArvoreAvlCurvaAbc arvore = arvoreCom(caboB, caboAId9, MOUSE, caboAId8, fonte);

            assertThat(arvore.emOrdem()).containsExactly(MOUSE, fonte, caboAId8, caboAId9, caboB);
            assertThat(arvore.valorAcumuladoAntes(caboAId9)).isEqualByComparingTo("6500.00");
            assertIntegridade(arvore);
        }

        @Test
        void buscaDeElementoExistente() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(NOTEBOOK, MOUSE, SSD, TECLADO, HEADSET);

            assertThat(arvore.buscar(produto(4, "Teclado mecânico", "6000"))).contains(TECLADO);
        }

        @Test
        void buscaDeElementoInexistente() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(NOTEBOOK, MOUSE, SSD, TECLADO, HEADSET);

            assertThat(arvore.buscar(produto(99, "Monitor 24", "18000.00"))).isEmpty();
            assertThat(arvore.buscar(produto(4, "Teclado mecânico", "6000.01"))).isEmpty();
        }

        @Test
        void remocaoDeFolha() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(NOTEBOOK, MOUSE, SSD, TECLADO, HEADSET);

            assertThat(arvore.remover(HEADSET)).isTrue();

            assertThat(arvore.buscar(HEADSET)).isEmpty();
            assertThat(arvore.emOrdem()).containsExactly(NOTEBOOK, SSD, TECLADO, MOUSE);
            assertThat(arvore.total()).isEqualByComparingTo("60000.00");
            assertIntegridade(arvore);
        }

        @Test
        void remocaoDeNoComUmFilho() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(NOTEBOOK, MOUSE, SSD, TECLADO, HEADSET);
            arvore.remover(MOUSE);
            assertThat(arvore.raiz().direito().produto()).isEqualTo(TECLADO);
            assertThat(arvore.raiz().direito().esquerdo().produto()).isEqualTo(HEADSET);

            assertThat(arvore.remover(TECLADO)).isTrue();

            assertThat(arvore.raiz().direito().produto()).isEqualTo(HEADSET);
            assertThat(arvore.emOrdem()).containsExactly(NOTEBOOK, SSD, HEADSET);
            assertThat(arvore.total()).isEqualByComparingTo("58000.00");
            assertIntegridade(arvore);
        }

        @Test
        void remocaoDeNoComDoisFilhosUsaOSucessor() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(NOTEBOOK, MOUSE, SSD, TECLADO, HEADSET);

            assertThat(arvore.remover(SSD)).isTrue();

            assertThat(arvore.raiz().produto()).isEqualTo(HEADSET);
            assertThat(arvore.emOrdem()).containsExactly(NOTEBOOK, HEADSET, TECLADO, MOUSE);
            assertThat(arvore.total()).isEqualByComparingTo("58000.00");
            assertIntegridade(arvore);
        }

        @Test
        void remocaoQueDesbalanceiaARaizAplicaRotacao() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(NOTEBOOK, MOUSE, SSD, TECLADO, HEADSET);

            assertThat(arvore.remover(NOTEBOOK)).isTrue();

            assertThat(arvore.raiz().produto()).isEqualTo(TECLADO);
            assertThat(arvore.emOrdem()).containsExactly(SSD, HEADSET, TECLADO, MOUSE);
            assertIntegridade(arvore);
        }

        @Test
        void remocaoDeElementoInexistente() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(NOTEBOOK, MOUSE, SSD);

            assertThat(arvore.remover(produto(99, "Monitor 24", "18000.00"))).isFalse();

            assertThat(arvore.tamanho()).isEqualTo(3);
            assertThat(arvore.emOrdem()).containsExactly(NOTEBOOK, SSD, MOUSE);
            assertIntegridade(arvore);
        }

        @Test
        void valorAcumuladoAntesDeCadaProduto() {
            ArvoreAvlCurvaAbc arvore = arvoreCom(NOTEBOOK, MOUSE, SSD, TECLADO, HEADSET);

            assertThat(arvore.valorAcumuladoAntes(NOTEBOOK)).isEqualByComparingTo("0");
            assertThat(arvore.valorAcumuladoAntes(SSD)).isEqualByComparingTo("42000.00");
            assertThat(arvore.valorAcumuladoAntes(HEADSET)).isEqualByComparingTo("51000.00");
            assertThat(arvore.valorAcumuladoAntes(TECLADO)).isEqualByComparingTo("58000.00");
            assertThat(arvore.valorAcumuladoAntes(MOUSE)).isEqualByComparingTo("64000.00");
            assertThat(arvore.valorAcumuladoAntes(produto(99, "Monitor 24", "8000.00")))
                    .isEqualByComparingTo("51000.00");
        }

        @Test
        void produtoNuloERecusado() {
            ArvoreAvlCurvaAbc arvore = new ArvoreAvlCurvaAbc();

            assertThatNullPointerException().isThrownBy(() -> arvore.inserir(null));
            assertThatNullPointerException().isThrownBy(() -> arvore.inserir(produto(1, "Sem valor", null)));
        }
    }

    @Nested
    class Integridade {

        @Test
        void entradaJaOrdenadaMantemAlturaLogaritmica() {
            ArvoreAvlCurvaAbc arvore = new ArvoreAvlCurvaAbc();

            for (int i = 1; i <= 1023; i++) {
                arvore.inserir(produto(i, "Produto " + i, String.valueOf(100_000 - i)));
            }

            assertThat(arvore.tamanho()).isEqualTo(1023);
            assertThat(arvore.altura()).isEqualTo(10);
            assertIntegridade(arvore);
        }

        @Test
        void sequenciaAleatoriaDeInsercoesERemocoesMantemTodasAsPropriedades() {
            Random aleatorio = new Random(20262);
            ArvoreAvlCurvaAbc arvore = new ArvoreAvlCurvaAbc();
            List<ValorVendidoProduto> esperados = new ArrayList<>();

            for (int id = 1; id <= 600; id++) {
                ValorVendidoProduto produto = produto(
                        id, "Produto " + aleatorio.nextInt(50), BigDecimal.valueOf(aleatorio.nextInt(500), 2) + "");
                assertThat(arvore.inserir(produto)).isTrue();
                esperados.add(produto);
            }

            for (int i = 0; i < 300; i++) {
                ValorVendidoProduto removido = esperados.remove(aleatorio.nextInt(esperados.size()));
                assertThat(arvore.remover(removido)).isTrue();
                assertThat(arvore.remover(removido)).isFalse();

                if (i % 25 == 0) {
                    assertIntegridade(arvore);
                }
            }

            esperados.sort(ArvoreAvlCurvaAbc.ORDEM_CURVA_ABC);
            assertThat(arvore.emOrdem()).containsExactlyElementsOf(esperados);
            assertIntegridade(arvore);
        }
    }

    private static ValorVendidoProduto produto(long id, String nome, String valor) {
        return new ValorVendidoProduto(id, nome, 1L, valor == null ? null : new BigDecimal(valor));
    }

    private static ArvoreAvlCurvaAbc arvoreCom(ValorVendidoProduto... produtos) {
        ArvoreAvlCurvaAbc arvore = new ArvoreAvlCurvaAbc();

        for (ValorVendidoProduto produto : produtos) {
            assertThat(arvore.inserir(produto)).isTrue();
        }

        return arvore;
    }

    private static void assertRaizComFilhos(
            ArvoreAvlCurvaAbc arvore,
            ValorVendidoProduto raiz,
            ValorVendidoProduto esquerdo,
            ValorVendidoProduto direito) {
        assertThat(arvore.raiz().produto()).isEqualTo(raiz);
        assertThat(arvore.raiz().esquerdo().produto()).isEqualTo(esquerdo);
        assertThat(arvore.raiz().direito().produto()).isEqualTo(direito);
        assertThat(arvore.altura()).isEqualTo(2);
    }

    private static void assertIntegridade(ArvoreAvlCurvaAbc arvore) {
        verificarNo(arvore.raiz());

        List<ValorVendidoProduto> emOrdem = arvore.emOrdem();
        assertThat(emOrdem).hasSize(arvore.tamanho()).isSortedAccordingTo(ArvoreAvlCurvaAbc.ORDEM_CURVA_ABC);

        for (int i = 1; i < emOrdem.size(); i++) {
            assertThat(ArvoreAvlCurvaAbc.ORDEM_CURVA_ABC.compare(emOrdem.get(i - 1), emOrdem.get(i)))
                    .isNegative();
        }

        BigDecimal acumulado = BigDecimal.ZERO;
        for (ValorVendidoProduto produto : emOrdem) {
            assertThat(arvore.valorAcumuladoAntes(produto)).isEqualByComparingTo(acumulado);
            assertThat(arvore.buscar(produto)).contains(produto);
            acumulado = acumulado.add(produto.valorVendido());
        }
        assertThat(arvore.total()).isEqualByComparingTo(acumulado);

        double limiteAltura = 1.4405 * Math.log(arvore.tamanho() + 2) / Math.log(2) - 0.3277;
        assertThat((double) arvore.altura()).isLessThanOrEqualTo(limiteAltura);
    }

    private static Resumo verificarNo(ArvoreAvlCurvaAbc.No no) {
        if (no == null) {
            return new Resumo(0, 0, BigDecimal.ZERO);
        }

        Resumo esquerdo = verificarNo(no.esquerdo());
        Resumo direito = verificarNo(no.direito());

        if (no.esquerdo() != null) {
            assertThat(ArvoreAvlCurvaAbc.ORDEM_CURVA_ABC.compare(no.esquerdo().produto(), no.produto()))
                    .isNegative();
        }
        if (no.direito() != null) {
            assertThat(ArvoreAvlCurvaAbc.ORDEM_CURVA_ABC.compare(no.direito().produto(), no.produto()))
                    .isPositive();
        }

        int altura = 1 + Math.max(esquerdo.altura(), direito.altura());
        int tamanho = 1 + esquerdo.tamanho() + direito.tamanho();
        BigDecimal soma = no.produto().valorVendido().add(esquerdo.soma()).add(direito.soma());

        assertThat(esquerdo.altura() - direito.altura()).isBetween(-1, 1);
        assertThat(ArvoreAvlCurvaAbc.fatorBalanceamento(no)).isEqualTo(esquerdo.altura() - direito.altura());
        assertThat(no.altura()).isEqualTo(altura);
        assertThat(no.tamanho()).isEqualTo(tamanho);
        assertThat(no.somaValores()).isEqualByComparingTo(soma);

        return new Resumo(altura, tamanho, soma);
    }

    private record Resumo(int altura, int tamanho, BigDecimal soma) {}
}
