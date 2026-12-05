package br.com.comercioagil.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.comercioagil.api.dto.alerta.filter.AlertaFilterDTO;
import br.com.comercioagil.api.dto.alerta.response.AlertaResponseDTO;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.AlertaMapperImpl;
import br.com.comercioagil.api.model.entity.Alerta;
import br.com.comercioagil.api.model.entity.Produto;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.repository.AlertaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class AlertaServiceTest {

    @Mock
    private AlertaRepository alertaRepository;

    private AlertaService alertaService;

    @BeforeEach
    void setUp() {
        alertaService = new AlertaService(alertaRepository, new AlertaMapperImpl());
    }

    private Alerta alerta(Long id, Produto produto) {
        Alerta alerta = new Alerta();
        alerta.setId(id);
        alerta.setProduto(produto);
        alerta.setTipo("REPOSICAO");
        alerta.setTitulo("Estoque baixo");
        alerta.setDescricao("Saldo menor ou igual ao estoque mínimo");
        alerta.setDataGeracao(LocalDateTime.of(2026, 12, 1, 8, 0));
        return alerta;
    }

    @Test
    @SuppressWarnings("unchecked")
    void findAllDeveListarAlertasComDadosDoProduto() {
        Produto produto = new Produto("Mouse", "Mouse óptico", new BigDecimal("50.00"), 2, 5);
        Pageable pageable = PageRequest.of(0, 10);
        when(alertaRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(alerta(1L, produto), alerta(2L, null)), pageable, 2));

        Page<AlertaResponseDTO> pagina = alertaService.findAll(new AlertaFilterDTO(Status.ATIVO, false), pageable);

        assertThat(pagina.getTotalElements()).isEqualTo(2);
        AlertaResponseDTO comProduto = pagina.getContent().getFirst();
        assertThat(comProduto.produtoNome()).isEqualTo("Mouse");
        assertThat(comProduto.produtoQuantidadeEstoque()).isEqualTo(2);
        assertThat(comProduto.produtoEstoqueMinimo()).isEqualTo(5);
        assertThat(comProduto.visualizado()).isFalse();
        assertThat(comProduto.status()).isEqualTo(Status.ATIVO);
        AlertaResponseDTO semProduto = pagina.getContent().get(1);
        assertThat(semProduto.produtoId()).isNull();
        assertThat(semProduto.produtoNome()).isNull();
    }

    @Test
    void marcarComoVisualizadoDeveAlterarESalvar() {
        Alerta alerta = alerta(1L, null);
        when(alertaRepository.findById(1L)).thenReturn(Optional.of(alerta));
        when(alertaRepository.save(alerta)).thenReturn(alerta);

        AlertaResponseDTO resposta = alertaService.marcarComoVisualizado(1L);

        assertThat(resposta.visualizado()).isTrue();
        assertThat(alerta.getVisualizado()).isTrue();
        assertThat(alerta.getStatus()).isEqualTo(Status.ATIVO);
        verify(alertaRepository).save(alerta);
    }

    @Test
    void marcarComoVisualizadoDeveLancarNaoEncontradoQuandoIdNaoExiste() {
        when(alertaRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> alertaService.marcarComoVisualizado(404L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Alerta não encontrado");
        verify(alertaRepository, never()).save(any());
    }
}
