package br.com.comercioagil.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.comercioagil.api.dto.fornecedor.filter.FornecedorFilterDTO;
import br.com.comercioagil.api.dto.fornecedor.request.CreateFornecedorDTO;
import br.com.comercioagil.api.dto.fornecedor.request.UpdateFornecedorDTO;
import br.com.comercioagil.api.dto.fornecedor.response.FornecedorResponseDTO;
import br.com.comercioagil.api.exceptions.ResourceAlreadyExistsException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.mapper.FornecedorMapper;
import br.com.comercioagil.api.model.entity.Fornecedor;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.repository.FornecedorRepository;
import java.time.LocalDateTime;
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
class FornecedorServiceTest {

    private static final String CNPJ = "11222333000181";
    private static final String OUTRO_CNPJ = "11444777000161";

    @Mock
    private FornecedorRepository fornecedorRepository;

    @Spy
    private FornecedorMapper fornecedorMapper = Mappers.getMapper(FornecedorMapper.class);

    @InjectMocks
    private FornecedorService fornecedorService;

    @Test
    void deveCriarFornecedorAtivo() {
        when(fornecedorRepository.existsByCnpj(CNPJ)).thenReturn(false);
        when(fornecedorRepository.save(any(Fornecedor.class))).thenAnswer(invocacao -> {
            Fornecedor fornecedor = invocacao.getArgument(0);
            fornecedor.setId(1L);
            return fornecedor;
        });

        FornecedorResponseDTO resposta = fornecedorService.create(createDTO(CNPJ));

        ArgumentCaptor<Fornecedor> salvo = ArgumentCaptor.forClass(Fornecedor.class);
        verify(fornecedorRepository).save(salvo.capture());
        assertThat(salvo.getValue().getStatus()).isEqualTo(Status.ATIVO);
        assertThat(salvo.getValue().getCnpj()).isEqualTo(CNPJ);
        assertThat(resposta.id()).isEqualTo(1L);
        assertThat(resposta.razaoSocial()).isEqualTo("Distribuidora Teste Ltda");
        assertThat(resposta.uf()).isEqualTo("GO");
        assertThat(resposta.status()).isEqualTo(Status.ATIVO);
    }

    @Test
    void deveImpedirCadastroComCnpjDuplicado() {
        when(fornecedorRepository.existsByCnpj(CNPJ)).thenReturn(true);

        assertThatThrownBy(() -> fornecedorService.create(createDTO(CNPJ)))
                .isInstanceOf(ResourceAlreadyExistsException.class)
                .hasMessage("CNPJ já cadastrado");

        verify(fornecedorRepository, never()).save(any());
    }

    @Test
    void deveEditarFornecedorSubstituindoOsCampos() {
        LocalDateTime dataCriacao = LocalDateTime.of(2026, 12, 1, 10, 30);
        Fornecedor fornecedor = fornecedor(1L, CNPJ, dataCriacao);
        when(fornecedorRepository.findById(1L)).thenReturn(Optional.of(fornecedor));
        when(fornecedorRepository.existsByCnpjAndIdNot(OUTRO_CNPJ, 1L)).thenReturn(false);
        when(fornecedorRepository.save(fornecedor)).thenReturn(fornecedor);

        FornecedorResponseDTO resposta = fornecedorService.update(1L, updateDTO(OUTRO_CNPJ, Status.ATIVO));

        assertThat(fornecedor.getId()).isEqualTo(1L);
        assertThat(fornecedor.getDataCriacao()).isEqualTo(dataCriacao);
        assertThat(fornecedor.getRazaoSocial()).isEqualTo("Atacado Teste S.A.");
        assertThat(fornecedor.getCnpj()).isEqualTo(OUTRO_CNPJ);
        assertThat(fornecedor.getCep()).isNull();
        assertThat(resposta.cidade()).isEqualTo("São Paulo");
        assertThat(resposta.uf()).isEqualTo("SP");
    }

    @Test
    void devePermitirEditarMantendoOProprioCnpj() {
        Fornecedor fornecedor = fornecedor(1L, CNPJ, null);
        when(fornecedorRepository.findById(1L)).thenReturn(Optional.of(fornecedor));
        when(fornecedorRepository.existsByCnpjAndIdNot(CNPJ, 1L)).thenReturn(false);
        when(fornecedorRepository.save(fornecedor)).thenReturn(fornecedor);

        FornecedorResponseDTO resposta = fornecedorService.update(1L, updateDTO(CNPJ, Status.ATIVO));

        assertThat(resposta.cnpj()).isEqualTo(CNPJ);
    }

    @Test
    void deveImpedirEdicaoComCnpjDeOutroFornecedor() {
        Fornecedor fornecedor = fornecedor(1L, CNPJ, null);
        when(fornecedorRepository.findById(1L)).thenReturn(Optional.of(fornecedor));
        when(fornecedorRepository.existsByCnpjAndIdNot(OUTRO_CNPJ, 1L)).thenReturn(true);

        assertThatThrownBy(() -> fornecedorService.update(1L, updateDTO(OUTRO_CNPJ, Status.ATIVO)))
                .isInstanceOf(ResourceAlreadyExistsException.class)
                .hasMessage("CNPJ já cadastrado");

        assertThat(fornecedor.getCnpj()).isEqualTo(CNPJ);
        verify(fornecedorRepository, never()).save(any());
    }

    @Test
    void deveInativarFornecedor() {
        Fornecedor fornecedor = fornecedor(1L, CNPJ, null);
        when(fornecedorRepository.findById(1L)).thenReturn(Optional.of(fornecedor));
        when(fornecedorRepository.save(fornecedor)).thenReturn(fornecedor);

        FornecedorResponseDTO resposta = fornecedorService.update(1L, updateDTO(CNPJ, Status.INATIVO));

        assertThat(fornecedor.getStatus()).isEqualTo(Status.INATIVO);
        assertThat(resposta.status()).isEqualTo(Status.INATIVO);
    }

    @Test
    void deveReativarFornecedorInativo() {
        Fornecedor fornecedor = fornecedor(1L, CNPJ, null);
        fornecedor.setStatus(Status.INATIVO);
        when(fornecedorRepository.findById(1L)).thenReturn(Optional.of(fornecedor));
        when(fornecedorRepository.save(fornecedor)).thenReturn(fornecedor);

        FornecedorResponseDTO resposta = fornecedorService.update(1L, updateDTO(CNPJ, Status.ATIVO));

        assertThat(fornecedor.getStatus()).isEqualTo(Status.ATIVO);
        assertThat(resposta.status()).isEqualTo(Status.ATIVO);
    }

    @Test
    void deveLancarNaoEncontradoAoEditarFornecedorInexistente() {
        when(fornecedorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fornecedorService.update(99L, updateDTO(CNPJ, Status.ATIVO)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Fornecedor não encontrado");

        verify(fornecedorRepository, never()).save(any());
    }

    @Test
    void deveBuscarFornecedorPorId() {
        when(fornecedorRepository.findById(1L)).thenReturn(Optional.of(fornecedor(1L, CNPJ, null)));

        FornecedorResponseDTO resposta = fornecedorService.findById(1L);

        assertThat(resposta.id()).isEqualTo(1L);
        assertThat(resposta.cnpj()).isEqualTo(CNPJ);
    }

    @Test
    void deveLancarNaoEncontradoQuandoIdNaoExiste() {
        when(fornecedorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fornecedorService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Fornecedor não encontrado");
    }

    @Test
    @SuppressWarnings("unchecked")
    void deveListarComSpecificationEPaginacao() {
        Pageable pageable = PageRequest.of(0, 10);
        when(fornecedorRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(fornecedor(1L, CNPJ, null)), pageable, 1));

        var pagina = fornecedorService.findAll(new FornecedorFilterDTO("distribuidora", "GO", Status.ATIVO), pageable);

        assertThat(pagina.getTotalElements()).isEqualTo(1);
        assertThat(pagina.getContent()).extracting(FornecedorResponseDTO::id).containsExactly(1L);
        verify(fornecedorRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void deveExcluirFornecedorSemVinculos() {
        Fornecedor fornecedor = fornecedor(1L, CNPJ, null);
        when(fornecedorRepository.findById(1L)).thenReturn(Optional.of(fornecedor));

        fornecedorService.delete(1L);

        verify(fornecedorRepository).delete(fornecedor);
        verify(fornecedorRepository).flush();
    }

    @Test
    void deveImpedirExclusaoDeFornecedorVinculado() {
        when(fornecedorRepository.findById(1L)).thenReturn(Optional.of(fornecedor(1L, CNPJ, null)));
        doThrow(new DataIntegrityViolationException("fk"))
                .when(fornecedorRepository)
                .flush();

        assertThatThrownBy(() -> fornecedorService.delete(1L))
                .isInstanceOf(ResourceInUseException.class)
                .hasMessage("Fornecedor possui registros vinculados e não pode ser excluído. Inative o fornecedor");
    }

    @Test
    void deveLancarNaoEncontradoAoExcluirFornecedorInexistente() {
        when(fornecedorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fornecedorService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Fornecedor não encontrado");

        verify(fornecedorRepository, never()).delete(any(Fornecedor.class));
    }

    private CreateFornecedorDTO createDTO(String cnpj) {
        return new CreateFornecedorDTO(
                "Distribuidora Teste Ltda",
                cnpj,
                "contato@fornecedor.test",
                "6232221100",
                "74000000",
                "Rua Teste",
                "100",
                null,
                "Setor Central",
                "Goiânia",
                "GO");
    }

    private UpdateFornecedorDTO updateDTO(String cnpj, Status status) {
        return new UpdateFornecedorDTO(
                "Atacado Teste S.A.",
                cnpj,
                null,
                "11988887777",
                null,
                null,
                null,
                null,
                null,
                "São Paulo",
                "SP",
                status);
    }

    private Fornecedor fornecedor(Long id, String cnpj, LocalDateTime dataCriacao) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(id);
        fornecedor.setRazaoSocial("Distribuidora Teste Ltda");
        fornecedor.setCnpj(cnpj);
        fornecedor.setTelefone("6232221100");
        fornecedor.setCep("74000000");
        fornecedor.setCidade("Goiânia");
        fornecedor.setUf("GO");
        fornecedor.setDataCriacao(dataCriacao);
        return fornecedor;
    }
}
