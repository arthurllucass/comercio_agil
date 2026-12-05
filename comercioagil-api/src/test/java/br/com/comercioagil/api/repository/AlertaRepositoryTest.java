package br.com.comercioagil.api.repository;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.comercioagil.api.dto.alerta.filter.AlertaFilterDTO;
import br.com.comercioagil.api.mapper.AlertaMapperImpl;
import br.com.comercioagil.api.model.entity.Alerta;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Produto;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.service.AlertaService;
import br.com.comercioagil.api.specification.AlertaSpecification;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AlertaRepositoryTest {

    @Autowired
    private AlertaRepository alertaRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Produto produto;

    @BeforeEach
    void setUp() {
        Categoria categoria = entityManager.persist(new Categoria(
                "Periféricos teste " + UUID.randomUUID().toString().substring(0, 8), null, CategoryType.PRODUTO));
        produto = new Produto("Mouse teste", "Mouse óptico", new BigDecimal("50.00"), 2, 5);
        produto.setCategoria(categoria);
        produto = entityManager.persist(produto);
    }

    private Alerta persistir(Produto produto, Status status, boolean visualizado) {
        Alerta alerta = new Alerta();
        alerta.setProduto(produto);
        alerta.setTipo("REPOSICAO");
        alerta.setTitulo("Estoque baixo");
        alerta.setDescricao("Saldo menor ou igual ao estoque mínimo");
        alerta.setDataGeracao(LocalDateTime.of(2026, 12, 1, 8, 0));
        alerta.setStatus(status);
        alerta.setVisualizado(visualizado);
        return entityManager.persist(alerta);
    }

    @Test
    void devePersistirAlertaComESemProduto() {
        Long comProduto = persistir(produto, Status.ATIVO, false).getId();
        Long semProduto = persistir(null, Status.ATIVO, false).getId();
        entityManager.flush();
        entityManager.clear();

        Alerta salvoComProduto = alertaRepository.findById(comProduto).orElseThrow();
        assertThat(salvoComProduto.getProduto().getId()).isEqualTo(produto.getId());
        assertThat(salvoComProduto.getTipo()).isEqualTo("REPOSICAO");
        assertThat(salvoComProduto.getTitulo()).isEqualTo("Estoque baixo");
        assertThat(salvoComProduto.getDataGeracao()).isEqualTo(LocalDateTime.of(2026, 12, 1, 8, 0));
        assertThat(salvoComProduto.getVisualizado()).isFalse();
        assertThat(salvoComProduto.getStatus()).isEqualTo(Status.ATIVO);
        assertThat(alertaRepository.findById(semProduto).orElseThrow().getProduto())
                .isNull();
    }

    @Test
    void deveFiltrarPorStatusEVisualizado() {
        Alerta ativoNaoVisto = persistir(produto, Status.ATIVO, false);
        Alerta ativoVisto = persistir(produto, Status.ATIVO, true);
        Alerta inativo = persistir(produto, Status.INATIVO, false);
        entityManager.flush();
        entityManager.clear();

        Page<Alerta> ativos = alertaRepository.findAll(
                AlertaSpecification.comFiltros(new AlertaFilterDTO(Status.ATIVO, null)), PageRequest.of(0, 100));
        Page<Alerta> ativosNaoVistos = alertaRepository.findAll(
                AlertaSpecification.comFiltros(new AlertaFilterDTO(Status.ATIVO, false)), PageRequest.of(0, 100));

        assertThat(ativos.getContent())
                .extracting(Alerta::getId)
                .contains(ativoNaoVisto.getId(), ativoVisto.getId())
                .doesNotContain(inativo.getId());
        assertThat(ativosNaoVistos.getContent())
                .extracting(Alerta::getId)
                .contains(ativoNaoVisto.getId())
                .doesNotContain(ativoVisto.getId(), inativo.getId());
    }

    @Test
    void marcarComoVisualizadoDevePersistirNoBanco() {
        Long id = persistir(produto, Status.ATIVO, false).getId();
        entityManager.flush();
        entityManager.clear();

        new AlertaService(alertaRepository, new AlertaMapperImpl()).marcarComoVisualizado(id);
        entityManager.flush();
        entityManager.clear();

        assertThat(alertaRepository.findById(id).orElseThrow().getVisualizado()).isTrue();
    }
}
