package br.com.comercioagil.api.specification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.comercioagil.api.dto.fornecedor.filter.FornecedorFilterDTO;
import br.com.comercioagil.api.model.entity.Fornecedor;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.repository.FornecedorRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class FornecedorSpecificationTest {

    private static final String MARCADOR = "Zzteste";

    @Autowired
    private FornecedorRepository fornecedorRepository;

    private Fornecedor distribuidora;
    private Fornecedor atacado;
    private Fornecedor importadora;
    private Fornecedor componentes;

    @BeforeEach
    void criarFornecedores() {
        distribuidora = salvar(MARCADOR + " Distribuidora Goiana", "99000000000101", "GO", Status.ATIVO);
        atacado = salvar(MARCADOR + " Atacado Paulista", "99000000000202", "SP", Status.INATIVO);
        importadora = salvar(MARCADOR + " Importadora Goiana", "99000000000303", "GO", Status.INATIVO);
        componentes = salvar(MARCADOR + " Componentes Paulista", "99000000000404", "SP", Status.ATIVO);
    }

    @Test
    void deveBuscarPorParteDaRazaoSocialSemDiferenciarMaiusculas() {
        assertThat(ids(filtro(MARCADOR.toUpperCase() + " DISTRIBUIDORA", null, null)))
                .containsExactly(distribuidora.getId());
        assertThat(ids(filtro("  atacado paulista  ", null, null))).containsExactly(atacado.getId());
    }

    @Test
    void deveBuscarPorCnpjComOuSemPontuacao() {
        assertThat(ids(filtro("99000000000303", null, null))).containsExactly(importadora.getId());
        assertThat(ids(filtro("99.000.000/0004-04", null, null))).containsExactly(componentes.getId());
    }

    @Test
    void deveBuscarPorParteDoCnpj() {
        assertThat(ids(filtro("0001-01", null, null)))
                .contains(distribuidora.getId())
                .doesNotContain(atacado.getId(), importadora.getId(), componentes.getId());
    }

    @Test
    void naoDeveEncontrarNadaQuandoBuscaNaoCorresponde() {
        assertThat(ids(filtro(MARCADOR + " inexistente", null, null))).isEmpty();
    }

    @Test
    void deveFiltrarPorUfSemDiferenciarMaiusculas() {
        assertThat(ids(filtro(MARCADOR, "GO", null)))
                .containsExactlyInAnyOrder(distribuidora.getId(), importadora.getId());
        assertThat(ids(filtro(MARCADOR, " sp ", null))).containsExactlyInAnyOrder(atacado.getId(), componentes.getId());
        assertThat(ids(filtro(MARCADOR, "XX", null))).isEmpty();
    }

    @Test
    void deveFiltrarPorStatus() {
        assertThat(ids(filtro(MARCADOR, null, Status.ATIVO)))
                .containsExactlyInAnyOrder(distribuidora.getId(), componentes.getId());
        assertThat(ids(filtro(MARCADOR, null, Status.INATIVO)))
                .containsExactlyInAnyOrder(atacado.getId(), importadora.getId());
    }

    @Test
    void deveCombinarBuscaUfEStatus() {
        assertThat(ids(filtro("goiana", "GO", Status.INATIVO))).containsExactly(importadora.getId());
        assertThat(ids(filtro("goiana", "SP", Status.INATIVO))).isEmpty();
        assertThat(ids(filtro("paulista", "SP", Status.ATIVO))).containsExactly(componentes.getId());
    }

    @Test
    void deveTrazerTodosQuandoFiltroVazio() {
        assertThat(ids(filtro(null, null, null)))
                .contains(distribuidora.getId(), atacado.getId(), importadora.getId(), componentes.getId());
        assertThat(ids(filtro("   ", "  ", null)))
                .contains(distribuidora.getId(), atacado.getId(), importadora.getId(), componentes.getId());
    }

    @Test
    void devePaginarEOrdenarPorRazaoSocial() {
        Page<Fornecedor> pagina = fornecedorRepository.findAll(
                FornecedorSpecification.comFiltros(filtro(MARCADOR, null, null)),
                PageRequest.of(0, 2, Sort.by("razaoSocial")));

        assertThat(pagina.getContent())
                .extracting(Fornecedor::getId)
                .containsExactly(atacado.getId(), componentes.getId());
        assertThat(pagina.getTotalElements()).isEqualTo(4);
        assertThat(pagina.getTotalPages()).isEqualTo(2);
    }

    @Test
    void deveGravarComStatusAtivoEDataDeCriacao() {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setRazaoSocial(MARCADOR + " Novo Fornecedor");
        fornecedor.setCnpj("99000000000505");
        fornecedor.setTelefone("6232221100");

        Fornecedor salvo = fornecedorRepository.saveAndFlush(fornecedor);

        assertThat(salvo.getId()).isNotNull();
        assertThat(salvo.getStatus()).isEqualTo(Status.ATIVO);
        assertThat(salvo.getDataCriacao()).isNotNull();
        assertThat(salvo.getCep()).isNull();
    }

    @Test
    void deveRecusarCnpjDuplicadoNoBanco() {
        Fornecedor duplicado = new Fornecedor();
        duplicado.setRazaoSocial(MARCADOR + " Duplicado");
        duplicado.setCnpj(distribuidora.getCnpj());
        duplicado.setTelefone("6232221100");

        assertThatThrownBy(() -> fornecedorRepository.saveAndFlush(duplicado))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deveRecusarFornecedorSemTelefoneNoBanco() {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setRazaoSocial(MARCADOR + " Sem telefone");
        fornecedor.setCnpj("99000000000606");

        assertThatThrownBy(() -> fornecedorRepository.saveAndFlush(fornecedor))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deveVerificarCnpjExistenteIgnorandoOProprioFornecedor() {
        fornecedorRepository.flush();

        assertThat(fornecedorRepository.existsByCnpj(atacado.getCnpj())).isTrue();
        assertThat(fornecedorRepository.existsByCnpj("99000000000999")).isFalse();
        assertThat(fornecedorRepository.existsByCnpjAndIdNot(atacado.getCnpj(), atacado.getId()))
                .isFalse();
        assertThat(fornecedorRepository.existsByCnpjAndIdNot(atacado.getCnpj(), distribuidora.getId()))
                .isTrue();
    }

    private Fornecedor salvar(String razaoSocial, String cnpj, String uf, Status status) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setRazaoSocial(razaoSocial);
        fornecedor.setCnpj(cnpj);
        fornecedor.setTelefone("6232221100");
        fornecedor.setCep("74000000");
        fornecedor.setCidade("Cidade Teste");
        fornecedor.setUf(uf);
        fornecedor.setStatus(status);
        return fornecedorRepository.save(fornecedor);
    }

    private FornecedorFilterDTO filtro(String busca, String uf, Status status) {
        return new FornecedorFilterDTO(busca, uf, status);
    }

    private List<Long> ids(FornecedorFilterDTO filtro) {
        return fornecedorRepository
                .findAll(FornecedorSpecification.comFiltros(filtro), PageRequest.of(0, 100))
                .getContent()
                .stream()
                .map(Fornecedor::getId)
                .toList();
    }
}
