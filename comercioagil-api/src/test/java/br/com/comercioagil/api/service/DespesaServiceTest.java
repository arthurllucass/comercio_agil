package br.com.comercioagil.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.comercioagil.api.dto.despesa.request.CreateDespesaDTO;
import br.com.comercioagil.api.dto.despesa.request.UpdateDespesaDTO;
import br.com.comercioagil.api.dto.despesa.response.DespesaResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.DespesaMapperImpl;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.entity.Despesa;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.PaymentStatus;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.model.enums.UserRole;
import br.com.comercioagil.api.repository.CategoriaRepository;
import br.com.comercioagil.api.repository.DespesaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class DespesaServiceTest {

    @Mock
    private DespesaRepository despesaRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    private DespesaService despesaService;
    private Usuario admin;

    @BeforeEach
    void setUp() {
        despesaService = new DespesaService(despesaRepository, categoriaRepository, new DespesaMapperImpl());
        admin = new Usuario("Admin Teste", "00000000000", "admin@teste.local", "hash", UserRole.ADMIN, Status.ATIVO);
        admin.setId(1L);
    }

    private Categoria categoria(Long id, CategoryType tipo, Status status) {
        Categoria categoria = new Categoria("Categoria " + id, null, tipo);
        categoria.setId(id);
        categoria.setStatus(status);
        return categoria;
    }

    private CreateDespesaDTO createDto(BigDecimal valor, PaymentStatus statusPagamento, LocalDate dataPagamento) {
        return new CreateDespesaDTO(
                "Conta de energia", valor, LocalDate.of(2026, 11, 10), dataPagamento, statusPagamento, 10L);
    }

    private Despesa despesaExistente(Categoria categoria) {
        Despesa despesa = new Despesa();
        despesa.setId(5L);
        despesa.setCategoria(categoria);
        despesa.setUsuario(admin);
        despesa.setDescricao("Aluguel");
        despesa.setValor(new BigDecimal("1500.00"));
        despesa.setDataDespesa(LocalDate.of(2026, 11, 1));
        despesa.setStatusPagamento(PaymentStatus.PENDENTE);
        return despesa;
    }

    @Test
    void createDeveSalvarDespesaComUsuarioAutenticado() {
        when(categoriaRepository.findById(10L))
                .thenReturn(Optional.of(categoria(10L, CategoryType.DESPESA, Status.ATIVO)));
        when(despesaRepository.save(any(Despesa.class))).thenAnswer(invocation -> {
            Despesa despesa = invocation.getArgument(0);
            despesa.setId(99L);
            return despesa;
        });

        DespesaResponseDTO resposta = despesaService.create(
                createDto(new BigDecimal("250.90"), PaymentStatus.PAGO, LocalDate.of(2026, 11, 12)), admin);

        assertThat(resposta.id()).isEqualTo(99L);
        assertThat(resposta.usuarioId()).isEqualTo(1L);
        assertThat(resposta.categoriaId()).isEqualTo(10L);
        assertThat(resposta.valor()).isEqualByComparingTo("250.90");
        assertThat(resposta.statusPagamento()).isEqualTo(PaymentStatus.PAGO);
        assertThat(resposta.dataPagamento()).isEqualTo(LocalDate.of(2026, 11, 12));
    }

    @Test
    void createDeveRecusarCategoriaDeOutroTipo() {
        when(categoriaRepository.findById(10L))
                .thenReturn(Optional.of(categoria(10L, CategoryType.PRODUTO, Status.ATIVO)));

        assertThatThrownBy(() -> despesaService.create(createDto(BigDecimal.TEN, PaymentStatus.PENDENTE, null), admin))
                .isInstanceOf(BusinessException.class)
                .hasMessage("A categoria informada não é do tipo despesa");
        verify(despesaRepository, never()).save(any());
    }

    @Test
    void createDeveRecusarCategoriaInativa() {
        when(categoriaRepository.findById(10L))
                .thenReturn(Optional.of(categoria(10L, CategoryType.DESPESA, Status.INATIVO)));

        assertThatThrownBy(() -> despesaService.create(createDto(BigDecimal.TEN, PaymentStatus.PENDENTE, null), admin))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Não é permitido vincular despesas a categorias inativas");
        verify(despesaRepository, never()).save(any());
    }

    @Test
    void createDeveRecusarCategoriaInexistente() {
        when(categoriaRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> despesaService.create(createDto(BigDecimal.TEN, PaymentStatus.PENDENTE, null), admin))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Categoria não encontrada");
    }

    @Test
    void createDeveRecusarDespesaPagaSemDataDePagamento() {
        assertThatThrownBy(() -> despesaService.create(createDto(BigDecimal.TEN, PaymentStatus.PAGO, null), admin))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Informe a data de pagamento da despesa paga");
        verify(despesaRepository, never()).save(any());
    }

    @Test
    void createDeveRecusarDespesaPendenteComDataDePagamento() {
        assertThatThrownBy(() -> despesaService.create(
                        createDto(BigDecimal.TEN, PaymentStatus.PENDENTE, LocalDate.of(2026, 11, 12)), admin))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Despesa pendente não pode ter data de pagamento");
        verify(despesaRepository, never()).save(any());
    }

    @Test
    void findByIdDeveLancarNaoEncontradoQuandoIdNaoExiste() {
        when(despesaRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> despesaService.findById(404L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Despesa não encontrada");
    }

    @Test
    void updateDeveAlterarDadosEPreservarUsuarioResponsavel() {
        Despesa despesa = despesaExistente(categoria(10L, CategoryType.DESPESA, Status.ATIVO));
        when(despesaRepository.findById(5L)).thenReturn(Optional.of(despesa));
        when(categoriaRepository.findById(11L))
                .thenReturn(Optional.of(categoria(11L, CategoryType.DESPESA, Status.ATIVO)));
        when(despesaRepository.save(despesa)).thenReturn(despesa);

        UpdateDespesaDTO dto = new UpdateDespesaDTO(
                "Aluguel novembro",
                new BigDecimal("1600.00"),
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 5),
                PaymentStatus.PAGO,
                11L);

        DespesaResponseDTO resposta = despesaService.update(5L, dto);

        assertThat(resposta.descricao()).isEqualTo("Aluguel novembro");
        assertThat(resposta.valor()).isEqualByComparingTo("1600.00");
        assertThat(resposta.statusPagamento()).isEqualTo(PaymentStatus.PAGO);
        assertThat(resposta.dataPagamento()).isEqualTo(LocalDate.of(2026, 11, 5));
        assertThat(resposta.categoriaId()).isEqualTo(11L);
        assertThat(resposta.usuarioId()).isEqualTo(1L);
    }

    @Test
    void updateDeveRecusarTrocaParaCategoriaInativa() {
        Despesa despesa = despesaExistente(categoria(10L, CategoryType.DESPESA, Status.ATIVO));
        when(despesaRepository.findById(5L)).thenReturn(Optional.of(despesa));
        when(categoriaRepository.findById(11L))
                .thenReturn(Optional.of(categoria(11L, CategoryType.DESPESA, Status.INATIVO)));

        UpdateDespesaDTO dto = new UpdateDespesaDTO(
                "Aluguel", new BigDecimal("1500.00"), LocalDate.of(2026, 11, 1), null, PaymentStatus.PENDENTE, 11L);

        assertThatThrownBy(() -> despesaService.update(5L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Não é permitido vincular despesas a categorias inativas");
        verify(despesaRepository, never()).save(any());
    }

    @Test
    void updateDeveRecusarDespesaPagaSemDataDePagamento() {
        Despesa despesa = despesaExistente(categoria(10L, CategoryType.DESPESA, Status.ATIVO));
        when(despesaRepository.findById(5L)).thenReturn(Optional.of(despesa));

        UpdateDespesaDTO dto = new UpdateDespesaDTO(
                "Aluguel", new BigDecimal("1500.00"), LocalDate.of(2026, 11, 1), null, PaymentStatus.PAGO, 10L);

        assertThatThrownBy(() -> despesaService.update(5L, dto)).isInstanceOf(BusinessException.class);
        verify(despesaRepository, never()).save(any());
    }

    @Test
    void deleteDeveExcluirFisicamente() {
        Despesa despesa = despesaExistente(categoria(10L, CategoryType.DESPESA, Status.ATIVO));
        when(despesaRepository.findById(5L)).thenReturn(Optional.of(despesa));

        despesaService.delete(5L);

        verify(despesaRepository).delete(despesa);
        verify(despesaRepository).flush();
    }

    @Test
    void deleteDeveLancarRegistroVinculadoQuandoBancoRecusar() {
        Despesa despesa = despesaExistente(categoria(10L, CategoryType.DESPESA, Status.ATIVO));
        when(despesaRepository.findById(5L)).thenReturn(Optional.of(despesa));
        doThrow(new DataIntegrityViolationException("fk"))
                .when(despesaRepository)
                .flush();

        assertThatThrownBy(() -> despesaService.delete(5L))
                .isInstanceOf(ResourceInUseException.class)
                .hasMessage("Despesa possui registros vinculados e não pode ser excluída");
    }

    @Test
    void deleteDeveLancarNaoEncontradoQuandoIdNaoExiste() {
        when(despesaRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> despesaService.delete(404L)).isInstanceOf(ResourceNotFoundException.class);
        verify(despesaRepository, never()).delete(any(Despesa.class));
    }
}
