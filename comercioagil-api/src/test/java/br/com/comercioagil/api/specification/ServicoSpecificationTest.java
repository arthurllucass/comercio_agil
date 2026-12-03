package br.com.comercioagil.api.specification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.comercioagil.api.dto.servico.filter.ServicoFilterDTO;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Servico;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.repository.CategoriaRepository;
import br.com.comercioagil.api.repository.ServicoRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;
import org.hibernate.Hibernate;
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
class ServicoSpecificationTest {

    private static final String MARCADOR = "Zzteste";

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private EntityManager entityManager;

    private Categoria manutencao;
    private Categoria software;
    private Servico formatacao;
    private Servico limpeza;
    private Servico instalacao;
    private Servico backup;

    @BeforeEach
    void criarServicos() {
        manutencao = salvarCategoria(MARCADOR + " Manutenção");
        software = salvarCategoria(MARCADOR + " Software");

        formatacao = salvar(MARCADOR + " Formatação de notebook", manutencao, Status.ATIVO);
        limpeza = salvar(MARCADOR + " Limpeza interna", manutencao, Status.INATIVO);
        instalacao = salvar(MARCADOR + " Instalação de sistema", software, Status.ATIVO);
        backup = salvar(MARCADOR + " Backup de dados", software, Status.INATIVO);
    }

    @Test
    void deveBuscarPorParteDoNomeSemDiferenciarMaiusculas() {
        assertThat(ids(filtro(MARCADOR.toUpperCase() + " FORMATAÇÃO", null, null)))
                .containsExactly(formatacao.getId());
        assertThat(ids(filtro("  limpeza  ", null, null))).containsExactly(limpeza.getId());
    }

    @Test
    void naoDeveEncontrarNadaQuandoNomeNaoCorresponde() {
        assertThat(ids(filtro(MARCADOR + " inexistente", null, null))).isEmpty();
    }

    @Test
    void deveFiltrarPorCategoria() {
        assertThat(ids(filtro(null, manutencao.getId(), null)))
                .containsExactlyInAnyOrder(formatacao.getId(), limpeza.getId());
        assertThat(ids(filtro(null, software.getId(), null)))
                .containsExactlyInAnyOrder(instalacao.getId(), backup.getId());
    }

    @Test
    void deveFiltrarPorStatus() {
        assertThat(ids(filtro(MARCADOR, null, Status.ATIVO)))
                .containsExactlyInAnyOrder(formatacao.getId(), instalacao.getId());
        assertThat(ids(filtro(MARCADOR, null, Status.INATIVO)))
                .containsExactlyInAnyOrder(limpeza.getId(), backup.getId());
    }

    @Test
    void deveCombinarNomeCategoriaEStatus() {
        assertThat(ids(filtro("backup", software.getId(), Status.INATIVO))).containsExactly(backup.getId());
        assertThat(ids(filtro("backup", software.getId(), Status.ATIVO))).isEmpty();
        assertThat(ids(filtro("backup", manutencao.getId(), Status.INATIVO))).isEmpty();
    }

    @Test
    void deveTrazerTodosQuandoFiltroVazio() {
        assertThat(ids(filtro(null, null, null)))
                .contains(formatacao.getId(), limpeza.getId(), instalacao.getId(), backup.getId());
        assertThat(ids(filtro("   ", null, null)))
                .contains(formatacao.getId(), limpeza.getId(), instalacao.getId(), backup.getId());
    }

    @Test
    void devePaginarEOrdenarPorNome() {
        Page<Servico> pagina = servicoRepository.findAll(
                ServicoSpecification.comFiltros(filtro(MARCADOR, null, null)), PageRequest.of(0, 2, Sort.by("nome")));

        assertThat(pagina.getContent()).extracting(Servico::getId).containsExactly(backup.getId(), formatacao.getId());
        assertThat(pagina.getTotalElements()).isEqualTo(4);
        assertThat(pagina.getTotalPages()).isEqualTo(2);
    }

    @Test
    void deveCarregarCategoriaJuntoComAListagem() {
        entityManager.flush();
        entityManager.clear();

        List<Servico> resultado = buscar(filtro(MARCADOR, null, null));

        assertThat(resultado).hasSize(4);
        assertThat(resultado)
                .allSatisfy(servico -> assertThat(Hibernate.isInitialized(servico.getCategoria()))
                        .isTrue());
    }

    @Test
    void deveGravarComStatusAtivoEDataDeCriacao() {
        Servico servico = new Servico();
        servico.setNome(MARCADOR + " Montagem");
        servico.setPreco(new BigDecimal("300.00"));
        servico.setCategoria(manutencao);

        Servico salvo = servicoRepository.saveAndFlush(servico);

        assertThat(salvo.getId()).isNotNull();
        assertThat(salvo.getStatus()).isEqualTo(Status.ATIVO);
        assertThat(salvo.getDataCriacao()).isNotNull();
    }

    @Test
    void deveGravarPrecoComDuasCasasDecimais() {
        Servico servico = salvar(MARCADOR + " Diagnóstico", manutencao, Status.ATIVO);
        servico.setPreco(new BigDecimal("150.5"));
        servicoRepository.saveAndFlush(servico);
        entityManager.clear();

        Servico lido = servicoRepository.findById(servico.getId()).orElseThrow();

        assertThat(lido.getPreco()).isEqualTo(new BigDecimal("150.50"));
    }

    @Test
    void deveRecusarServicoSemCategoria() {
        Servico servico = new Servico();
        servico.setNome(MARCADOR + " Sem categoria");
        servico.setPreco(new BigDecimal("10.00"));

        assertThatThrownBy(() -> servicoRepository.saveAndFlush(servico))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deveRecusarExclusaoDeCategoriaComServicoVinculado() {
        entityManager.flush();
        entityManager.clear();
        Categoria categoria = categoriaRepository.findById(manutencao.getId()).orElseThrow();

        assertThatThrownBy(() -> {
                    categoriaRepository.delete(categoria);
                    categoriaRepository.flush();
                })
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Categoria salvarCategoria(String nome) {
        return categoriaRepository.save(new Categoria(nome, null, CategoryType.SERVICO));
    }

    private Servico salvar(String nome, Categoria categoria, Status status) {
        Servico servico = new Servico();
        servico.setNome(nome);
        servico.setDescricao("Serviço de teste");
        servico.setPreco(new BigDecimal("100.00"));
        servico.setCategoria(categoria);
        servico.setStatus(status);
        return servicoRepository.save(servico);
    }

    private ServicoFilterDTO filtro(String nome, Long categoriaId, Status status) {
        return new ServicoFilterDTO(nome, categoriaId, status);
    }

    private List<Servico> buscar(ServicoFilterDTO filtro) {
        return servicoRepository
                .findAll(ServicoSpecification.comFiltros(filtro), PageRequest.of(0, 100))
                .getContent();
    }

    private List<Long> ids(ServicoFilterDTO filtro) {
        return buscar(filtro).stream().map(Servico::getId).toList();
    }
}
