package br.com.comercioagil.api.specification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.comercioagil.api.dto.cliente.filter.ClienteFilterDTO;
import br.com.comercioagil.api.model.entity.Cliente;
import br.com.comercioagil.api.model.enums.ClientType;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.repository.ClienteRepository;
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
class ClienteSpecificationTest {

    private static final String MARCADOR = "Zzteste";

    @Autowired
    private ClienteRepository clienteRepository;

    private Cliente ana;
    private Cliente bruno;
    private Cliente loja;
    private Cliente mercado;

    @BeforeEach
    void criarClientes() {
        ana = salvar(MARCADOR + " Ana Souza", ClientType.PESSOA_FISICA, "90000000001", Status.ATIVO);
        bruno = salvar(MARCADOR + " Bruno Lima", ClientType.PESSOA_FISICA, "90000000002", Status.INATIVO);
        loja = salvar(MARCADOR + " Loja Ana LTDA", ClientType.PESSOA_JURIDICA, "90000000000103", Status.ATIVO);
        mercado = salvar(MARCADOR + " Mercado Central", ClientType.PESSOA_JURIDICA, "90000000000104", Status.INATIVO);
    }

    @Test
    void deveBuscarPorParteDoNomeSemDiferenciarMaiusculas() {
        assertThat(ids(filtro(MARCADOR.toUpperCase() + " ANA", null, null))).containsExactly(ana.getId());
        assertThat(ids(filtro("ana", null, null))).contains(ana.getId(), loja.getId());
    }

    @Test
    void deveBuscarPorDocumentoComPontuacao() {
        assertThat(ids(filtro("900.000.000-02", null, null))).containsExactly(bruno.getId());
        assertThat(ids(filtro("90.000.000/0001-04", null, null))).containsExactly(mercado.getId());
    }

    @Test
    void deveBuscarPorParteDoDocumento() {
        assertThat(ids(filtro("9000000000010", null, null))).containsExactlyInAnyOrder(loja.getId(), mercado.getId());
    }

    @Test
    void naoDeveEncontrarNadaQuandoBuscaNaoCorresponde() {
        assertThat(ids(filtro(MARCADOR + " inexistente", null, null))).isEmpty();
    }

    @Test
    void deveFiltrarPorTipo() {
        List<Cliente> resultado = buscar(filtro(MARCADOR, ClientType.PESSOA_JURIDICA, null));

        assertThat(resultado).extracting(Cliente::getId).containsExactlyInAnyOrder(loja.getId(), mercado.getId());
        assertThat(resultado).allMatch(cliente -> cliente.getTipo() == ClientType.PESSOA_JURIDICA);
    }

    @Test
    void deveFiltrarPorStatus() {
        List<Cliente> resultado = buscar(filtro(MARCADOR, null, Status.INATIVO));

        assertThat(resultado).extracting(Cliente::getId).containsExactlyInAnyOrder(bruno.getId(), mercado.getId());
        assertThat(resultado).allMatch(cliente -> cliente.getStatus() == Status.INATIVO);
    }

    @Test
    void deveCombinarBuscaTipoEStatus() {
        assertThat(ids(filtro(MARCADOR, ClientType.PESSOA_FISICA, Status.ATIVO)))
                .containsExactly(ana.getId());
        assertThat(ids(filtro("ana", ClientType.PESSOA_JURIDICA, Status.ATIVO)))
                .contains(loja.getId())
                .doesNotContain(ana.getId(), bruno.getId(), mercado.getId());
        assertThat(ids(filtro(MARCADOR + " Loja Ana", ClientType.PESSOA_JURIDICA, Status.INATIVO)))
                .isEmpty();
    }

    @Test
    void deveRetornarTodosQuandoNenhumFiltroInformado() {
        List<Long> resultado = ids(filtro(null, null, null));

        assertThat(resultado).contains(ana.getId(), bruno.getId(), loja.getId(), mercado.getId());
        assertThat(resultado).hasSize((int) clienteRepository.count());
    }

    @Test
    void deveIgnorarBuscaEmBranco() {
        assertThat(ids(filtro("   ", null, null))).hasSize((int) clienteRepository.count());
    }

    @Test
    void devePaginarEOrdenar() {
        PageRequest pagina = PageRequest.of(1, 1, Sort.by("nome"));

        Page<Cliente> resultado =
                clienteRepository.findAll(ClienteSpecification.comFiltros(filtro(MARCADOR, null, null)), pagina);

        assertThat(resultado.getTotalElements()).isEqualTo(4);
        assertThat(resultado.getTotalPages()).isEqualTo(4);
        assertThat(resultado.getContent()).extracting(Cliente::getId).containsExactly(bruno.getId());
    }

    @Test
    void deveVerificarDocumentoJaCadastrado() {
        assertThat(clienteRepository.existsByDocumento("90000000001")).isTrue();
        assertThat(clienteRepository.existsByDocumento("90000000099")).isFalse();
    }

    @Test
    void deveIgnorarOProprioClienteAoVerificarDocumento() {
        assertThat(clienteRepository.existsByDocumentoAndIdNot("90000000001", ana.getId()))
                .isFalse();
        assertThat(clienteRepository.existsByDocumentoAndIdNot("90000000001", bruno.getId()))
                .isTrue();
    }

    @Test
    void bancoDeveImpedirDocumentoDuplicado() {
        Cliente duplicado = novoCliente(MARCADOR + " Duplicado", ClientType.PESSOA_FISICA, "90000000001", Status.ATIVO);

        assertThatThrownBy(() -> clienteRepository.saveAndFlush(duplicado))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deveGravarStatusAtivoEDataDeCriacaoPorPadrao() {
        Cliente cliente = new Cliente();
        cliente.setNome(MARCADOR + " Padrao");
        cliente.setTipo(ClientType.PESSOA_FISICA);
        cliente.setDocumento("90000000005");
        cliente.setTelefone("62999990000");
        cliente.setCep("74000000");

        Cliente salvo = clienteRepository.saveAndFlush(cliente);

        assertThat(salvo.getStatus()).isEqualTo(Status.ATIVO);
        assertThat(salvo.getDataCriacao()).isNotNull();
    }

    private ClienteFilterDTO filtro(String busca, ClientType tipo, Status status) {
        return new ClienteFilterDTO(busca, tipo, status);
    }

    private List<Cliente> buscar(ClienteFilterDTO filtro) {
        return clienteRepository.findAll(ClienteSpecification.comFiltros(filtro));
    }

    private List<Long> ids(ClienteFilterDTO filtro) {
        return buscar(filtro).stream().map(Cliente::getId).toList();
    }

    private Cliente salvar(String nome, ClientType tipo, String documento, Status status) {
        return clienteRepository.saveAndFlush(novoCliente(nome, tipo, documento, status));
    }

    private Cliente novoCliente(String nome, ClientType tipo, String documento, Status status) {
        Cliente cliente = new Cliente();
        cliente.setNome(nome);
        cliente.setTipo(tipo);
        cliente.setDocumento(documento);
        cliente.setTelefone("62999990000");
        cliente.setCep("74000000");
        cliente.setUf("GO");
        cliente.setStatus(status);
        return cliente;
    }
}
