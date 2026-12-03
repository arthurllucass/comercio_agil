package br.com.comercioagil.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.comercioagil.api.dto.servico.filter.ServicoFilterDTO;
import br.com.comercioagil.api.dto.servico.request.CreateServicoDTO;
import br.com.comercioagil.api.dto.servico.request.UpdateServicoDTO;
import br.com.comercioagil.api.dto.servico.response.ServicoResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.ServicoMapper;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Servico;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.repository.CategoriaRepository;
import br.com.comercioagil.api.repository.ServicoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class ServicoServiceTest {

    @Mock
    private ServicoRepository servicoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Spy
    private ServicoMapper servicoMapper = Mappers.getMapper(ServicoMapper.class);

    @InjectMocks
    private ServicoService servicoService;

    @Test
    void deveCriarServicoComCategoriaDoTipoServico() {
        Categoria manutencao = categoria(3L, "Manutenção", CategoryType.SERVICO, Status.ATIVO);
        when(categoriaRepository.findById(3L)).thenReturn(Optional.of(manutencao));
        when(servicoRepository.save(any(Servico.class))).thenAnswer(invocacao -> {
            Servico servico = invocacao.getArgument(0);
            servico.setId(1L);
            return servico;
        });

        ServicoResponseDTO resposta = servicoService.create(createDTO(3L));

        ArgumentCaptor<Servico> salvo = ArgumentCaptor.forClass(Servico.class);
        verify(servicoRepository).save(salvo.capture());
        assertThat(salvo.getValue().getCategoria()).isSameAs(manutencao);
        assertThat(salvo.getValue().getStatus()).isEqualTo(Status.ATIVO);
        assertThat(resposta.id()).isEqualTo(1L);
        assertThat(resposta.nome()).isEqualTo("Formatação");
        assertThat(resposta.preco()).isEqualByComparingTo("150.00");
        assertThat(resposta.categoriaId()).isEqualTo(3L);
        assertThat(resposta.categoriaNome()).isEqualTo("Manutenção");
    }

    @Test
    void deveImpedirCadastroComCategoriaInexistente() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicoService.create(createDTO(99L)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Categoria não encontrada");

        verify(servicoRepository, never()).save(any());
    }

    @Test
    void deveImpedirCadastroComCategoriaDoTipoProduto() {
        when(categoriaRepository.findById(5L))
                .thenReturn(Optional.of(categoria(5L, "Periféricos", CategoryType.PRODUTO, Status.ATIVO)));

        assertThatThrownBy(() -> servicoService.create(createDTO(5L)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("A categoria informada não é do tipo Serviço");

        verify(servicoRepository, never()).save(any());
    }

    @Test
    void deveImpedirCadastroComCategoriaDoTipoDespesa() {
        when(categoriaRepository.findById(6L))
                .thenReturn(Optional.of(categoria(6L, "Aluguel", CategoryType.DESPESA, Status.ATIVO)));

        assertThatThrownBy(() -> servicoService.create(createDTO(6L)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("A categoria informada não é do tipo Serviço");

        verify(servicoRepository, never()).save(any());
    }

    @Test
    void deveAceitarCategoriaDeServicoInativaPorqueARegraAindaNaoFoiDefinida() {
        when(categoriaRepository.findById(4L))
                .thenReturn(Optional.of(categoria(4L, "Redes", CategoryType.SERVICO, Status.INATIVO)));
        when(servicoRepository.save(any(Servico.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        ServicoResponseDTO resposta = servicoService.create(createDTO(4L));

        assertThat(resposta.categoriaId()).isEqualTo(4L);
    }

    @Test
    void deveEditarServicoTrocandoCamposECategoria() {
        Categoria antiga = categoria(3L, "Manutenção", CategoryType.SERVICO, Status.ATIVO);
        Categoria nova = categoria(4L, "Software", CategoryType.SERVICO, Status.ATIVO);
        Servico servico = servico(1L, antiga);
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(categoriaRepository.findById(4L)).thenReturn(Optional.of(nova));
        when(servicoRepository.save(servico)).thenReturn(servico);

        ServicoResponseDTO resposta = servicoService.update(
                1L,
                new UpdateServicoDTO(
                        "Instalação de sistema",
                        "Instalação com drivers",
                        new BigDecimal("80.00"),
                        4L,
                        Status.INATIVO));

        assertThat(servico.getId()).isEqualTo(1L);
        assertThat(servico.getNome()).isEqualTo("Instalação de sistema");
        assertThat(servico.getPreco()).isEqualByComparingTo("80.00");
        assertThat(servico.getStatus()).isEqualTo(Status.INATIVO);
        assertThat(servico.getCategoria()).isSameAs(nova);
        assertThat(resposta.categoriaNome()).isEqualTo("Software");
        assertThat(resposta.status()).isEqualTo(Status.INATIVO);
    }

    @Test
    void deveReativarServicoInativo() {
        Categoria categoria = categoria(3L, "Manutenção", CategoryType.SERVICO, Status.ATIVO);
        Servico servico = servico(1L, categoria);
        servico.setStatus(Status.INATIVO);
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(categoriaRepository.findById(3L)).thenReturn(Optional.of(categoria));
        when(servicoRepository.save(servico)).thenReturn(servico);

        ServicoResponseDTO resposta = servicoService.update(1L, updateDTO(3L));

        assertThat(servico.getStatus()).isEqualTo(Status.ATIVO);
        assertThat(resposta.status()).isEqualTo(Status.ATIVO);
    }

    @Test
    void deveLancarNaoEncontradoAoEditarServicoInexistente() {
        when(servicoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicoService.update(99L, updateDTO(3L)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Serviço não encontrado");

        verify(servicoRepository, never()).save(any());
    }

    @Test
    void deveImpedirEdicaoComCategoriaDeOutroTipo() {
        Servico servico = servico(1L, categoria(3L, "Manutenção", CategoryType.SERVICO, Status.ATIVO));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(categoriaRepository.findById(5L))
                .thenReturn(Optional.of(categoria(5L, "Periféricos", CategoryType.PRODUTO, Status.ATIVO)));

        assertThatThrownBy(() -> servicoService.update(1L, updateDTO(5L)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("A categoria informada não é do tipo Serviço");

        assertThat(servico.getNome()).isEqualTo("Formatação");
        verify(servicoRepository, never()).save(any());
    }

    @Test
    void deveBuscarServicoPorId() {
        when(servicoRepository.findById(1L))
                .thenReturn(Optional.of(servico(1L, categoria(3L, "Manutenção", CategoryType.SERVICO, Status.ATIVO))));

        ServicoResponseDTO resposta = servicoService.findById(1L);

        assertThat(resposta.id()).isEqualTo(1L);
        assertThat(resposta.categoriaNome()).isEqualTo("Manutenção");
    }

    @Test
    void deveLancarNaoEncontradoQuandoIdNaoExiste() {
        when(servicoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicoService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Serviço não encontrado");
    }

    @Test
    @SuppressWarnings("unchecked")
    void deveListarComSpecificationEPaginacao() {
        Pageable pageable = PageRequest.of(0, 10);
        Servico servico = servico(1L, categoria(3L, "Manutenção", CategoryType.SERVICO, Status.ATIVO));
        when(servicoRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(servico), pageable, 1));

        var pagina = servicoService.findAll(new ServicoFilterDTO("form", 3L, Status.ATIVO), pageable);

        assertThat(pagina.getTotalElements()).isEqualTo(1);
        assertThat(pagina.getContent()).extracting(ServicoResponseDTO::id).containsExactly(1L);
        verify(servicoRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void deveExcluirServicoSemVinculos() {
        Servico servico = servico(1L, categoria(3L, "Manutenção", CategoryType.SERVICO, Status.ATIVO));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));

        servicoService.delete(1L);

        verify(servicoRepository).delete(servico);
        verify(servicoRepository).flush();
    }

    @Test
    void deveImpedirExclusaoDeServicoVinculado() {
        Servico servico = servico(1L, categoria(3L, "Manutenção", CategoryType.SERVICO, Status.ATIVO));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        doThrow(new DataIntegrityViolationException("fk"))
                .when(servicoRepository)
                .flush();

        assertThatThrownBy(() -> servicoService.delete(1L))
                .isInstanceOf(ResourceInUseException.class)
                .hasMessage("Serviço possui registros vinculados e não pode ser excluído. Inative o serviço");
    }

    @Test
    void deveLancarNaoEncontradoAoExcluirServicoInexistente() {
        when(servicoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicoService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Serviço não encontrado");

        verify(servicoRepository, never()).delete(any(Servico.class));
    }

    private CreateServicoDTO createDTO(Long categoriaId) {
        return new CreateServicoDTO("Formatação", "Formatação com backup", new BigDecimal("150.00"), categoriaId);
    }

    private UpdateServicoDTO updateDTO(Long categoriaId) {
        return new UpdateServicoDTO(
                "Formatação completa", "Formatação com backup", new BigDecimal("180.00"), categoriaId, Status.ATIVO);
    }

    private Categoria categoria(Long id, String nome, CategoryType tipo, Status status) {
        Categoria categoria = new Categoria(nome, null, tipo);
        categoria.setId(id);
        categoria.setStatus(status);
        return categoria;
    }

    private Servico servico(Long id, Categoria categoria) {
        Servico servico = new Servico();
        servico.setId(id);
        servico.setNome("Formatação");
        servico.setDescricao("Formatação com backup");
        servico.setPreco(new BigDecimal("150.00"));
        servico.setCategoria(categoria);
        return servico;
    }
}
