package br.com.comercioagil.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.com.comercioagil.api.dto.painelgerencial.filter.PainelGerencialFilterDTO;
import br.com.comercioagil.api.dto.painelgerencial.response.PainelGerencialResponseDTO;
import br.com.comercioagil.api.dto.painelgerencial.response.ProdutoEstoqueBaixoResponseDTO;
import br.com.comercioagil.api.dto.painelgerencial.response.ProdutoMaisVendidoResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.repository.DespesaRepository;
import br.com.comercioagil.api.repository.ProdutoRepository;
import br.com.comercioagil.api.repository.VendaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PainelGerencialServiceTest {

    @Mock
    private VendaRepository vendaRepository;

    @Mock
    private DespesaRepository despesaRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private PainelGerencialService painelGerencialService;

    @BeforeEach
    void configurarRepositories() {
        when(vendaRepository.somarFaturamento(any(), any())).thenReturn(BigDecimal.ZERO);
        when(despesaRepository.somarDespesas(any(), any())).thenReturn(BigDecimal.ZERO);
        when(vendaRepository.buscarMaisVendidosPainel(any(), any())).thenReturn(List.of());
        when(produtoRepository.buscarEstoqueBaixo()).thenReturn(List.of());
    }

    @Test
    void semDatasUsaDoPrimeiroDiaDoMesAtualAteHoje() {
        LocalDate hoje = LocalDate.now();

        painelGerencialService.consultar(new PainelGerencialFilterDTO(null, null));

        verificarPeriodoConsultado(hoje.withDayOfMonth(1), hoje);
    }

    @Test
    void apenasDataInicialUsaAteHoje() {
        LocalDate hoje = LocalDate.now();
        LocalDate inicio = hoje.minusMonths(2);

        painelGerencialService.consultar(new PainelGerencialFilterDTO(inicio, null));

        verificarPeriodoConsultado(inicio, hoje);
    }

    @Test
    void apenasDataFinalUsaDoPrimeiroDiaDoMesDaDataFinal() {
        LocalDate fim = LocalDate.of(2026, 3, 17);

        painelGerencialService.consultar(new PainelGerencialFilterDTO(null, fim));

        verificarPeriodoConsultado(LocalDate.of(2026, 3, 1), fim);
    }

    @Test
    void ambasAsDatasUsaOPeriodoInformado() {
        LocalDate inicio = LocalDate.of(2026, 1, 10);
        LocalDate fim = LocalDate.of(2026, 2, 20);

        painelGerencialService.consultar(new PainelGerencialFilterDTO(inicio, fim));

        verificarPeriodoConsultado(inicio, fim);
    }

    @Test
    void periodoDeUmDiaEPermitido() {
        LocalDate dia = LocalDate.of(2026, 5, 4);

        painelGerencialService.consultar(new PainelGerencialFilterDTO(dia, dia));

        verificarPeriodoConsultado(dia, dia);
    }

    @Test
    void dataInicialPosteriorAFinalERecusada() {
        PainelGerencialFilterDTO filtro =
                new PainelGerencialFilterDTO(LocalDate.of(2026, 2, 21), LocalDate.of(2026, 2, 20));

        assertThatThrownBy(() -> painelGerencialService.consultar(filtro))
                .isInstanceOf(BusinessException.class)
                .hasMessage("A data inicial não pode ser posterior à data final");

        verifyNoInteractions(vendaRepository, despesaRepository, produtoRepository);
    }

    @Test
    void apenasDataInicialFuturaERecusada() {
        PainelGerencialFilterDTO filtro =
                new PainelGerencialFilterDTO(LocalDate.now().plusDays(1), null);

        assertThatThrownBy(() -> painelGerencialService.consultar(filtro)).isInstanceOf(BusinessException.class);

        verifyNoInteractions(vendaRepository, despesaRepository, produtoRepository);
    }

    @Test
    void montaARespostaComOsResultadosDosTresRepositories() {
        LocalDate inicio = LocalDate.of(2026, 4, 1);
        LocalDate fim = LocalDate.of(2026, 4, 30);
        List<ProdutoMaisVendidoResponseDTO> maisVendidos = List.of(
                new ProdutoMaisVendidoResponseDTO(7L, "Mouse sem fio", 40L),
                new ProdutoMaisVendidoResponseDTO(3L, "Teclado mecânico", 12L));
        List<ProdutoEstoqueBaixoResponseDTO> estoqueBaixo =
                List.of(new ProdutoEstoqueBaixoResponseDTO(9L, "Cabo HDMI", 1, 5));

        when(vendaRepository.somarFaturamento(inicio, fim)).thenReturn(new BigDecimal("15890.50"));
        when(despesaRepository.somarDespesas(inicio, fim)).thenReturn(new BigDecimal("4200.00"));
        when(vendaRepository.buscarMaisVendidosPainel(inicio, fim)).thenReturn(maisVendidos);
        when(produtoRepository.buscarEstoqueBaixo()).thenReturn(estoqueBaixo);

        PainelGerencialResponseDTO resposta =
                painelGerencialService.consultar(new PainelGerencialFilterDTO(inicio, fim));

        assertThat(resposta.faturamentoTotal()).isEqualByComparingTo("15890.50");
        assertThat(resposta.despesasTotais()).isEqualByComparingTo("4200.00");
        assertThat(resposta.produtosMaisVendidos()).isEqualTo(maisVendidos);
        assertThat(resposta.produtosEstoqueBaixo()).isEqualTo(estoqueBaixo);
    }

    private void verificarPeriodoConsultado(LocalDate inicio, LocalDate fim) {
        verify(vendaRepository).somarFaturamento(inicio, fim);
        verify(despesaRepository).somarDespesas(inicio, fim);
        verify(vendaRepository).buscarMaisVendidosPainel(inicio, fim);
        verify(produtoRepository).buscarEstoqueBaixo();
    }
}
