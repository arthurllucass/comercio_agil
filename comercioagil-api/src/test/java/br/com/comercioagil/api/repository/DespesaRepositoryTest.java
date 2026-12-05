package br.com.comercioagil.api.repository;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.comercioagil.api.dto.despesa.filter.DespesaFilterDTO;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Despesa;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.PaymentStatus;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.model.enums.UserRole;
import br.com.comercioagil.api.specification.DespesaSpecification;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class DespesaRepositoryTest {

    @Autowired
    private DespesaRepository despesaRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Categoria energia;
    private Categoria aluguel;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        String sufixo = UUID.randomUUID().toString().substring(0, 8);

        usuario = entityManager.persist(new Usuario(
                "Usuário Teste",
                String.format("%011d", Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 100_000_000_000L)),
                "teste-" + sufixo + "@teste.local",
                "hash",
                UserRole.ADMIN,
                Status.ATIVO));
        energia = entityManager.persist(new Categoria("Energia teste " + sufixo, null, CategoryType.DESPESA));
        aluguel = entityManager.persist(new Categoria("Aluguel teste " + sufixo, null, CategoryType.DESPESA));

        persistir(energia, "Conta de energia outubro", "180.00", LocalDate.of(2026, 10, 15), PaymentStatus.PAGO);
        persistir(energia, "Conta de energia novembro", "190.00", LocalDate.of(2026, 11, 1), PaymentStatus.PENDENTE);
        persistir(energia, "Conta de energia dezembro", "200.00", LocalDate.of(2026, 11, 30), PaymentStatus.PAGO);
        persistir(aluguel, "Aluguel da loja", "1500.00", LocalDate.of(2026, 11, 5), PaymentStatus.PENDENTE);
        entityManager.flush();
        entityManager.clear();
    }

    private void persistir(
            Categoria categoria, String descricao, String valor, LocalDate data, PaymentStatus statusPagamento) {
        Despesa despesa = new Despesa();
        despesa.setCategoria(categoria);
        despesa.setUsuario(usuario);
        despesa.setDescricao(descricao);
        despesa.setValor(new BigDecimal(valor));
        despesa.setDataDespesa(data);
        despesa.setStatusPagamento(statusPagamento);
        despesa.setDataPagamento(statusPagamento == PaymentStatus.PAGO ? data : null);
        entityManager.persist(despesa);
    }

    private Page<Despesa> buscar(DespesaFilterDTO filtro, int pagina, int tamanho) {
        return despesaRepository.findAll(
                DespesaSpecification.comFiltros(filtro), PageRequest.of(pagina, tamanho, Sort.by("dataDespesa")));
    }

    @Test
    void deveFiltrarPorCategoria() {
        Page<Despesa> resultado = buscar(new DespesaFilterDTO(null, aluguel.getId(), null, null, null), 0, 10);

        assertThat(resultado.getContent()).extracting(Despesa::getDescricao).containsExactly("Aluguel da loja");
    }

    @Test
    void deveFiltrarPorDescricaoSemDiferenciarMaiusculas() {
        Page<Despesa> resultado =
                buscar(new DespesaFilterDTO("  ENERGIA nov ", energia.getId(), null, null, null), 0, 10);

        assertThat(resultado.getContent())
                .extracting(Despesa::getDescricao)
                .containsExactly("Conta de energia novembro");
    }

    @Test
    void deveFiltrarPorPeriodoComLimitesInclusivos() {
        Page<Despesa> resultado = buscar(
                new DespesaFilterDTO(
                        null, energia.getId(), LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null),
                0,
                10);

        assertThat(resultado.getContent())
                .extracting(Despesa::getDescricao)
                .containsExactly("Conta de energia novembro", "Conta de energia dezembro");
    }

    @Test
    void deveFiltrarPorStatusDePagamento() {
        Page<Despesa> resultado =
                buscar(new DespesaFilterDTO(null, energia.getId(), null, null, PaymentStatus.PAGO), 0, 10);

        assertThat(resultado.getContent())
                .extracting(Despesa::getStatusPagamento)
                .containsOnly(PaymentStatus.PAGO)
                .hasSize(2);
    }

    @Test
    void devePaginarResultado() {
        DespesaFilterDTO filtro = new DespesaFilterDTO(null, energia.getId(), null, null, null);

        Page<Despesa> primeira = buscar(filtro, 0, 2);
        Page<Despesa> segunda = buscar(filtro, 1, 2);

        assertThat(primeira.getTotalElements()).isEqualTo(3);
        assertThat(primeira.getTotalPages()).isEqualTo(2);
        assertThat(primeira.getContent()).hasSize(2);
        assertThat(segunda.getContent()).extracting(Despesa::getDescricao).containsExactly("Conta de energia dezembro");
        assertThat(segunda.getContent().getFirst().getCategoria().getNome()).isEqualTo(energia.getNome());
    }

    @Test
    void deveExcluirFisicamente() {
        Despesa despesa = buscar(new DespesaFilterDTO(null, aluguel.getId(), null, null, null), 0, 10)
                .getContent()
                .getFirst();

        despesaRepository.delete(despesaRepository.findById(despesa.getId()).orElseThrow());
        despesaRepository.flush();

        assertThat(despesaRepository.findById(despesa.getId())).isEmpty();
    }
}
