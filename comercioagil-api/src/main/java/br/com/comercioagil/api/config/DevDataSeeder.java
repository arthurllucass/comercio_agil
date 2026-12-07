package br.com.comercioagil.api.config;

import br.com.comercioagil.api.dto.categoria.request.CreateCategoriaDTO;
import br.com.comercioagil.api.dto.cliente.request.CreateClienteDTO;
import br.com.comercioagil.api.dto.despesa.request.CreateDespesaDTO;
import br.com.comercioagil.api.dto.fornecedor.request.CreateFornecedorDTO;
import br.com.comercioagil.api.dto.movimentacaoestoque.request.CreateMovimentacaoEstoqueDTO;
import br.com.comercioagil.api.dto.produto.request.CreateProdutoDTO;
import br.com.comercioagil.api.dto.servico.request.CreateServicoDTO;
import br.com.comercioagil.api.dto.usuario.request.CreateUsuarioDTO;
import br.com.comercioagil.api.dto.venda.request.CreateItemVendaDTO;
import br.com.comercioagil.api.dto.venda.request.CreateVendaDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.model.entity.Produto;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.ClientType;
import br.com.comercioagil.api.model.enums.MovementType;
import br.com.comercioagil.api.model.enums.PaymentStatus;
import br.com.comercioagil.api.model.enums.UserRole;
import br.com.comercioagil.api.repository.ProdutoRepository;
import br.com.comercioagil.api.repository.UsuarioRepository;
import br.com.comercioagil.api.service.CategoriaService;
import br.com.comercioagil.api.service.ClienteService;
import br.com.comercioagil.api.service.DespesaService;
import br.com.comercioagil.api.service.FornecedorService;
import br.com.comercioagil.api.service.MovimentacaoEstoqueService;
import br.com.comercioagil.api.service.ProdutoService;
import br.com.comercioagil.api.service.ServicoService;
import br.com.comercioagil.api.service.UsuarioService;
import br.com.comercioagil.api.service.VendaService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import net.datafaker.Faker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
public class DevDataSeeder implements CommandLineRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(DevDataSeeder.class);

    private static final String EMAIL_ADMIN = "admin@comercioagil.test";
    private static final String EMAIL_OPERADOR = "operador@comercioagil.test";
    private static final long SEMENTE = 2026L;
    private static final int MESES_DE_HISTORICO = 12;
    private static final int VENDAS_POR_MES = 25;
    private static final int TOTAL_CLIENTES_PF = 22;
    private static final int TOTAL_CLIENTES_PJ = 8;
    private static final int TOTAL_FORNECEDORES = 8;
    private static final List<String> PRODUTOS_ABAIXO_DO_MINIMO =
            List.of("Webcam Full HD", "Fonte ATX 500W", "Teclado mecânico");
    private static final List<String> DDDS = List.of("62", "61", "11", "21", "31", "41", "51", "71", "81", "85");
    private static final List<String> BAIRROS = List.of(
            "Centro", "Setor Bueno", "Setor Oeste", "Jardim América", "Vila Nova", "Setor Marista", "Jardim Goiás");
    private static final Set<String> UFS = Set.of(
            "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI",
            "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO");

    private final UsuarioService usuarioService;
    private final CategoriaService categoriaService;
    private final ProdutoService produtoService;
    private final ServicoService servicoService;
    private final ClienteService clienteService;
    private final FornecedorService fornecedorService;
    private final MovimentacaoEstoqueService movimentacaoEstoqueService;
    private final VendaService vendaService;
    private final DespesaService despesaService;
    private final UsuarioRepository usuarioRepository;
    private final ProdutoRepository produtoRepository;
    private final JdbcTemplate jdbcTemplate;
    private final Validator validator;
    private final String senhaAdmin;
    private final String senhaOperador;

    private final Faker faker = new Faker(Locale.of("pt", "BR"), new Random(SEMENTE));
    private final Random random = new Random(SEMENTE);
    private LocalDateTime inicioDoSeed;

    public DevDataSeeder(
            UsuarioService usuarioService,
            CategoriaService categoriaService,
            ProdutoService produtoService,
            ServicoService servicoService,
            ClienteService clienteService,
            FornecedorService fornecedorService,
            MovimentacaoEstoqueService movimentacaoEstoqueService,
            VendaService vendaService,
            DespesaService despesaService,
            UsuarioRepository usuarioRepository,
            ProdutoRepository produtoRepository,
            JdbcTemplate jdbcTemplate,
            Validator validator,
            @Value("${app.seed.admin-password}") String senhaAdmin,
            @Value("${app.seed.operador-password}") String senhaOperador) {
        this.usuarioService = usuarioService;
        this.categoriaService = categoriaService;
        this.produtoService = produtoService;
        this.servicoService = servicoService;
        this.clienteService = clienteService;
        this.fornecedorService = fornecedorService;
        this.movimentacaoEstoqueService = movimentacaoEstoqueService;
        this.vendaService = vendaService;
        this.despesaService = despesaService;
        this.usuarioRepository = usuarioRepository;
        this.produtoRepository = produtoRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.validator = validator;
        this.senhaAdmin = senhaAdmin;
        this.senhaOperador = senhaOperador;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.existsByEmail(EMAIL_ADMIN)) {
            LOGGER.info("Seed de desenvolvimento já aplicado. Nenhum dado foi inserido.");
            return;
        }

        inicioDoSeed = LocalDateTime.now();

        Usuario admin = criarUsuario("Administrador de Teste", EMAIL_ADMIN, senhaAdmin, UserRole.ADMIN);
        Usuario operador = criarUsuario("Operador de Teste", EMAIL_OPERADOR, senhaOperador, UserRole.OPERADOR);

        Map<String, Long> categorias = criarCategorias();
        List<ProdutoSeed> produtos = criarProdutos(categorias);
        List<Long> servicos = criarServicos(categorias);
        List<Long> clientes = criarClientes();
        List<Long> fornecedores = criarFornecedores();

        int totalVendas = criarHistoricoDeVendas(produtos, servicos, clientes, fornecedores, List.of(admin, operador));
        deixarProdutosAbaixoDoMinimo(produtos, admin);
        int totalDespesas = criarDespesas(categorias, admin);

        LOGGER.info(
                "Seed de desenvolvimento aplicado: {} produtos, {} serviços, {} clientes, {} fornecedores, {} vendas e {} despesas.",
                produtos.size(),
                servicos.size(),
                clientes.size(),
                fornecedores.size(),
                totalVendas,
                totalDespesas);
    }

    private Usuario criarUsuario(String nome, String email, String senha, UserRole role) {
        CreateUsuarioDTO dto = new CreateUsuarioDTO(nome, gerarCpf(), email, senha, role);
        validar(dto);
        Long id = usuarioService.create(dto).id();

        return usuarioRepository
                .findById(id)
                .orElseThrow(() -> new BusinessException("Usuário do seed não encontrado"));
    }

    private Map<String, Long> criarCategorias() {
        List<CreateCategoriaDTO> dtos = List.of(
                new CreateCategoriaDTO(
                        "Computadores e notebooks", "Notebooks, desktops e monitores", CategoryType.PRODUTO),
                new CreateCategoriaDTO("Periféricos", "Mouses, teclados, headsets e webcams", CategoryType.PRODUTO),
                new CreateCategoriaDTO("Hardware", "Componentes internos de computadores", CategoryType.PRODUTO),
                new CreateCategoriaDTO("Acessórios", "Cabos, pendrives e acessórios em geral", CategoryType.PRODUTO),
                new CreateCategoriaDTO("Redes", "Roteadores e cabos de rede", CategoryType.PRODUTO),
                new CreateCategoriaDTO("Manutenção", "Diagnóstico, limpeza e reparo", CategoryType.SERVICO),
                new CreateCategoriaDTO("Montagem", "Montagem e upgrade de computadores", CategoryType.SERVICO),
                new CreateCategoriaDTO(
                        "Formatação e software", "Formatação e instalação de programas", CategoryType.SERVICO),
                new CreateCategoriaDTO("Aluguel", "Aluguel da loja", CategoryType.DESPESA),
                new CreateCategoriaDTO("Energia elétrica", "Conta de energia da loja", CategoryType.DESPESA),
                new CreateCategoriaDTO("Internet e telefone", "Plano de internet e telefonia", CategoryType.DESPESA),
                new CreateCategoriaDTO("Salários", "Folha de pagamento", CategoryType.DESPESA),
                new CreateCategoriaDTO("Material de escritório", "Papelaria e suprimentos", CategoryType.DESPESA),
                new CreateCategoriaDTO("Manutenção da loja", "Reparos e reformas da loja", CategoryType.DESPESA));

        Map<String, Long> categorias = new HashMap<>();
        for (CreateCategoriaDTO dto : dtos) {
            validar(dto);
            categorias.put(dto.nome(), categoriaService.create(dto).id());
        }
        return categorias;
    }

    private List<ProdutoSeed> criarProdutos(Map<String, Long> categorias) {
        List<ProdutoCatalogo> catalogo = List.of(
                new ProdutoCatalogo(
                        "Notebook 15,6\" Core i5 8GB SSD 256GB",
                        "Notebook para uso profissional e estudos",
                        "3899.00",
                        2,
                        3,
                        "Computadores e notebooks"),
                new ProdutoCatalogo(
                        "Notebook 14\" Core i3 4GB SSD 128GB",
                        "Notebook de entrada para tarefas do dia a dia",
                        "2599.00",
                        2,
                        3,
                        "Computadores e notebooks"),
                new ProdutoCatalogo(
                        "Notebook 15,6\" Ryzen 7 16GB SSD 512GB",
                        "Notebook de alto desempenho",
                        "5299.00",
                        1,
                        1,
                        "Computadores e notebooks"),
                new ProdutoCatalogo(
                        "Desktop Core i5 8GB SSD 480GB",
                        "Computador de mesa completo, sem monitor",
                        "3299.00",
                        1,
                        2,
                        "Computadores e notebooks"),
                new ProdutoCatalogo(
                        "Monitor 24\" Full HD",
                        "Monitor LED de 24 polegadas com entrada HDMI",
                        "899.00",
                        3,
                        4,
                        "Computadores e notebooks"),
                new ProdutoCatalogo(
                        "Monitor 27\" QHD",
                        "Monitor de 27 polegadas com resolução 2560x1440",
                        "1699.00",
                        2,
                        1,
                        "Computadores e notebooks"),
                new ProdutoCatalogo("Mouse óptico USB", "Mouse com fio de 1000 DPI", "39.90", 15, 25, "Periféricos"),
                new ProdutoCatalogo("Mouse sem fio", "Mouse sem fio com receptor USB", "79.90", 10, 18, "Periféricos"),
                new ProdutoCatalogo(
                        "Teclado USB ABNT2", "Teclado com fio no padrão ABNT2", "59.90", 10, 15, "Periféricos"),
                new ProdutoCatalogo(
                        "Teclado mecânico", "Teclado mecânico com iluminação", "279.00", 4, 5, "Periféricos"),
                new ProdutoCatalogo(
                        "Kit teclado e mouse sem fio",
                        "Conjunto sem fio com receptor único",
                        "149.90",
                        6,
                        8,
                        "Periféricos"),
                new ProdutoCatalogo(
                        "Headset com microfone",
                        "Headset com fio e microfone ajustável",
                        "129.90",
                        6,
                        8,
                        "Periféricos"),
                new ProdutoCatalogo("Webcam Full HD", "Webcam 1080p com microfone", "219.00", 4, 4, "Periféricos"),
                new ProdutoCatalogo(
                        "SSD SATA 480GB", "Unidade de estado sólido de 2,5 polegadas", "249.00", 8, 12, "Hardware"),
                new ProdutoCatalogo("SSD NVMe 1TB", "Unidade de estado sólido M.2 NVMe", "499.00", 5, 6, "Hardware"),
                new ProdutoCatalogo(
                        "Memória RAM DDR4 8GB", "Módulo de memória DDR4 3200 MHz", "189.00", 8, 10, "Hardware"),
                new ProdutoCatalogo(
                        "Memória RAM DDR4 16GB", "Módulo de memória DDR4 3200 MHz", "349.00", 5, 5, "Hardware"),
                new ProdutoCatalogo(
                        "Fonte ATX 500W", "Fonte de alimentação com certificação 80 Plus", "289.00", 4, 4, "Hardware"),
                new ProdutoCatalogo(
                        "Placa de vídeo 8GB", "Placa de vídeo dedicada com 8GB", "2199.00", 1, 1, "Hardware"),
                new ProdutoCatalogo("Cabo HDMI 2m", "Cabo HDMI 2.0 com 2 metros", "29.90", 20, 20, "Acessórios"),
                new ProdutoCatalogo("Pendrive 64GB", "Pendrive USB 3.0 de 64GB", "49.90", 15, 14, "Acessórios"),
                new ProdutoCatalogo(
                        "Mousepad gamer", "Mousepad de tecido com base emborrachada", "39.90", 10, 8, "Acessórios"),
                new ProdutoCatalogo(
                        "Suporte para notebook", "Suporte ajustável de alumínio", "89.90", 5, 4, "Acessórios"),
                new ProdutoCatalogo(
                        "Roteador Wi-Fi dual band", "Roteador sem fio 2,4 GHz e 5 GHz", "249.00", 4, 5, "Redes"),
                new ProdutoCatalogo(
                        "Cabo de rede Cat6 5m", "Cabo de rede Cat6 com 5 metros", "24.90", 15, 10, "Redes"));

        int somaDosPesos = catalogo.stream().mapToInt(ProdutoCatalogo::peso).sum();
        double unidadesPorMes = VENDAS_POR_MES * 2.5;

        List<ProdutoSeed> produtos = new ArrayList<>();
        for (ProdutoCatalogo item : catalogo) {
            CreateProdutoDTO dto = new CreateProdutoDTO(
                    item.nome(),
                    item.descricao(),
                    new BigDecimal(item.preco()),
                    0,
                    item.estoqueMinimo(),
                    categorias.get(item.categoria()));
            validar(dto);

            int demandaMensal = (int) Math.ceil(unidadesPorMes * item.peso() / somaDosPesos);
            int estoqueAlvo = item.estoqueMinimo() + demandaMensal * 2 + 2;

            produtos.add(new ProdutoSeed(
                    produtoService.create(dto).id(),
                    item.nome(),
                    dto.preco(),
                    item.estoqueMinimo(),
                    item.peso(),
                    estoqueAlvo));
        }
        return produtos;
    }

    private List<Long> criarServicos(Map<String, Long> categorias) {
        List<CreateServicoDTO> dtos = List.of(
                new CreateServicoDTO(
                        "Formatação com backup",
                        "Formatação do sistema operacional com cópia de segurança dos arquivos",
                        new BigDecimal("150.00"),
                        categorias.get("Formatação e software")),
                new CreateServicoDTO(
                        "Instalação de programas",
                        "Instalação e configuração de programas licenciados pelo cliente",
                        new BigDecimal("80.00"),
                        categorias.get("Formatação e software")),
                new CreateServicoDTO(
                        "Limpeza interna e troca de pasta térmica",
                        "Limpeza completa e substituição da pasta térmica do processador",
                        new BigDecimal("120.00"),
                        categorias.get("Manutenção")),
                new CreateServicoDTO(
                        "Diagnóstico e reparo de notebook",
                        "Identificação do defeito e reparo, sem incluir peças",
                        new BigDecimal("200.00"),
                        categorias.get("Manutenção")),
                new CreateServicoDTO(
                        "Montagem de computador",
                        "Montagem completa com organização de cabos e testes",
                        new BigDecimal("180.00"),
                        categorias.get("Montagem")),
                new CreateServicoDTO(
                        "Upgrade de memória e SSD",
                        "Instalação de memória RAM ou SSD com migração do sistema",
                        new BigDecimal("90.00"),
                        categorias.get("Montagem")));

        List<Long> servicos = new ArrayList<>();
        for (CreateServicoDTO dto : dtos) {
            validar(dto);
            servicos.add(servicoService.create(dto).id());
        }
        return servicos;
    }

    private List<Long> criarClientes() {
        List<Long> clientes = new ArrayList<>();
        Set<String> documentos = new LinkedHashSet<>();

        for (int i = 1; i <= TOTAL_CLIENTES_PF + TOTAL_CLIENTES_PJ; i++) {
            boolean pessoaFisica = i <= TOTAL_CLIENTES_PF;
            String documento = pessoaFisica ? gerarCpf() : gerarCnpj();
            if (!documentos.add(documento)) {
                i--;
                continue;
            }

            String nome = pessoaFisica
                    ? faker.name().firstName() + " " + faker.name().lastName()
                    : faker.company().name();

            CreateClienteDTO dto = new CreateClienteDTO(
                    nome,
                    pessoaFisica ? ClientType.PESSOA_FISICA : ClientType.PESSOA_JURIDICA,
                    documento,
                    gerarEmail(nome, i),
                    gerarTelefone(),
                    faker.number().digits(8),
                    faker.address().streetName(),
                    faker.address().buildingNumber(),
                    random.nextInt(4) == 0 ? "Apto " + (100 + random.nextInt(900)) : null,
                    sortear(BAIRROS),
                    faker.address().city(),
                    gerarUf());
            validar(dto);
            clientes.add(clienteService.create(dto).id());
        }
        return clientes;
    }

    private List<Long> criarFornecedores() {
        List<Long> fornecedores = new ArrayList<>();
        Set<String> cnpjs = new LinkedHashSet<>();

        while (fornecedores.size() < TOTAL_FORNECEDORES) {
            String cnpj = gerarCnpj();
            if (!cnpjs.add(cnpj)) {
                continue;
            }

            String razaoSocial = faker.company().name() + " Distribuidora Ltda";

            CreateFornecedorDTO dto = new CreateFornecedorDTO(
                    razaoSocial,
                    cnpj,
                    gerarEmail(razaoSocial, fornecedores.size() + 1),
                    gerarTelefone(),
                    faker.number().digits(8),
                    faker.address().streetName(),
                    faker.address().buildingNumber(),
                    "Galpão " + (1 + random.nextInt(9)),
                    sortear(BAIRROS),
                    faker.address().city(),
                    gerarUf());
            validar(dto);
            fornecedores.add(fornecedorService.create(dto).id());
        }
        return fornecedores;
    }

    private int criarHistoricoDeVendas(
            List<ProdutoSeed> produtos,
            List<Long> servicos,
            List<Long> clientes,
            List<Long> fornecedores,
            List<Usuario> usuarios) {
        LocalDate hoje = inicioDoSeed.toLocalDate();
        LocalDate ontem = hoje.minusDays(1);
        int totalVendas = 0;

        for (int mes = MESES_DE_HISTORICO - 1; mes >= 0; mes--) {
            LocalDate inicioDoMes = hoje.withDayOfMonth(1).minusMonths(mes);
            LocalDate fimDoMes = inicioDoMes.withDayOfMonth(inicioDoMes.lengthOfMonth());
            LocalDate ultimoDiaDeVenda = fimDoMes.isAfter(ontem) ? ontem : fimDoMes;

            if (ultimoDiaDeVenda.isBefore(inicioDoMes)) {
                continue;
            }

            boolean ultimosMeses = mes <= 1;
            reporEstoque(produtos, fornecedores, usuarios.getFirst(), inicioDoMes.atTime(8, 0), ultimosMeses);

            int diasComVenda = ultimoDiaDeVenda.getDayOfMonth() - inicioDoMes.getDayOfMonth() + 1;
            int quantidadeDeVendas = Math.max(
                    1,
                    Math.round((VENDAS_POR_MES + random.nextInt(9) - 4)
                            * diasComVenda
                            / (float) inicioDoMes.lengthOfMonth()));

            List<LocalDateTime> datas = new ArrayList<>();
            for (int i = 0; i < quantidadeDeVendas; i++) {
                LocalDate dia = inicioDoMes.plusDays(random.nextInt(diasComVenda));
                datas.add(dia.atTime(LocalTime.of(9 + random.nextInt(9), random.nextInt(60))));
            }
            datas.sort(null);

            for (LocalDateTime data : datas) {
                criarVenda(data, hoje, produtos, servicos, clientes, sortear(usuarios));
                totalVendas++;
            }
        }
        return totalVendas;
    }

    private void reporEstoque(
            List<ProdutoSeed> produtos,
            List<Long> fornecedores,
            Usuario usuario,
            LocalDateTime data,
            boolean ultimosMeses) {
        for (ProdutoSeed produto : produtos) {
            if (ultimosMeses && PRODUTOS_ABAIXO_DO_MINIMO.contains(produto.nome())) {
                continue;
            }

            int saldo = saldoAtual(produto);
            if (saldo >= produto.estoqueAlvo()) {
                continue;
            }

            CreateMovimentacaoEstoqueDTO dto = new CreateMovimentacaoEstoqueDTO(
                    produto.id(), sortear(fornecedores), MovementType.ENTRADA, produto.estoqueAlvo() - saldo);
            validar(dto);
            movimentacaoEstoqueService.create(dto, usuario);
            ajustarDatas(data);
        }
    }

    private void criarVenda(
            LocalDateTime data,
            LocalDate hoje,
            List<ProdutoSeed> produtos,
            List<Long> servicos,
            List<Long> clientes,
            Usuario usuario) {
        List<CreateItemVendaDTO> itens = new ArrayList<>();
        Set<Long> produtosDaVenda = new LinkedHashSet<>();

        if (random.nextInt(10) < 8) {
            int quantidadeDeProdutos = 1 + random.nextInt(3);
            for (int i = 0; i < quantidadeDeProdutos; i++) {
                ProdutoSeed produto = sortearPorPeso(produtos);
                if (!produtosDaVenda.add(produto.id())) {
                    continue;
                }

                int quantidade = quantidadePorPreco(produto.preco());
                if (saldoAtual(produto) >= quantidade) {
                    itens.add(new CreateItemVendaDTO(produto.id(), null, quantidade));
                }
            }
        }

        if (itens.isEmpty() || random.nextInt(10) < 3) {
            itens.add(new CreateItemVendaDTO(null, sortear(servicos), 1));
        }

        boolean recente = data.toLocalDate().isAfter(hoje.minusDays(45));
        PaymentStatus pagamento = recente && random.nextInt(4) == 0 ? PaymentStatus.PENDENTE : PaymentStatus.PAGO;

        CreateVendaDTO dto = new CreateVendaDTO(sortear(clientes), pagamento, itens);
        validar(dto);
        Long vendaId = vendaService.create(dto, usuario).id();
        ajustarDatas(data);

        if (random.nextInt(25) == 0) {
            vendaService.cancelar(vendaId);
        }
    }

    private void deixarProdutosAbaixoDoMinimo(List<ProdutoSeed> produtos, Usuario usuario) {
        LocalDateTime data = inicioDoSeed.toLocalDate().minusDays(1).atTime(18, 30);

        for (ProdutoSeed produto : produtos) {
            if (!PRODUTOS_ABAIXO_DO_MINIMO.contains(produto.nome())) {
                continue;
            }

            int saldo = saldoAtual(produto);
            int excedente = saldo - produto.estoqueMinimo() + 1;
            if (excedente <= 0) {
                continue;
            }

            CreateMovimentacaoEstoqueDTO dto =
                    new CreateMovimentacaoEstoqueDTO(produto.id(), null, MovementType.SAIDA, excedente);
            validar(dto);
            movimentacaoEstoqueService.create(dto, usuario);
            ajustarDatas(data);
        }
    }

    private int criarDespesas(Map<String, Long> categorias, Usuario usuario) {
        LocalDate hoje = inicioDoSeed.toLocalDate();
        int totalDespesas = 0;

        for (int mes = MESES_DE_HISTORICO - 1; mes >= 0; mes--) {
            LocalDate inicioDoMes = hoje.withDayOfMonth(1).minusMonths(mes);

            totalDespesas += criarDespesa(
                    "Aluguel da loja", "2800.00", inicioDoMes.withDayOfMonth(5), categorias.get("Aluguel"), usuario);

            String energia = mes == 4 ? "1850.00" : valorEntre(380, 620);
            totalDespesas += criarDespesa(
                    "Conta de energia elétrica",
                    energia,
                    inicioDoMes.withDayOfMonth(10),
                    categorias.get("Energia elétrica"),
                    usuario);

            totalDespesas += criarDespesa(
                    "Plano de internet e telefone fixo",
                    "159.90",
                    inicioDoMes.withDayOfMonth(15),
                    categorias.get("Internet e telefone"),
                    usuario);

            totalDespesas += criarDespesa(
                    "Salário do funcionário",
                    "3200.00",
                    inicioDoMes.withDayOfMonth(inicioDoMes.lengthOfMonth()),
                    categorias.get("Salários"),
                    usuario);

            int compras = random.nextInt(3);
            for (int i = 0; i < compras; i++) {
                totalDespesas += criarDespesa(
                        "Compra de material de escritório",
                        valorEntre(60, 250),
                        inicioDoMes.plusDays(random.nextInt(inicioDoMes.lengthOfMonth())),
                        categorias.get("Material de escritório"),
                        usuario);
            }

            if (mes == 7) {
                totalDespesas += criarDespesa(
                        "Reforma emergencial da instalação elétrica",
                        "4200.00",
                        inicioDoMes.withDayOfMonth(18),
                        categorias.get("Manutenção da loja"),
                        usuario);
            }

            if (mes == 2) {
                totalDespesas += criarDespesa(
                        "Compra de estantes e material de escritório",
                        "1350.00",
                        inicioDoMes.withDayOfMonth(20),
                        categorias.get("Material de escritório"),
                        usuario);
            }
        }
        return totalDespesas;
    }

    private int criarDespesa(String descricao, String valor, LocalDate data, Long categoriaId, Usuario usuario) {
        LocalDate hoje = inicioDoSeed.toLocalDate();
        if (data.isAfter(hoje)) {
            return 0;
        }

        boolean pendente = data.isAfter(hoje.minusDays(10));
        CreateDespesaDTO dto = new CreateDespesaDTO(
                descricao,
                new BigDecimal(valor),
                data,
                pendente ? null : data,
                pendente ? PaymentStatus.PENDENTE : PaymentStatus.PAGO,
                categoriaId);
        validar(dto);
        despesaService.create(dto, usuario);
        return 1;
    }

    private void ajustarDatas(LocalDateTime data) {
        jdbcTemplate.update("UPDATE vendas SET data_venda = ? WHERE data_venda >= ?", data, inicioDoSeed);
        jdbcTemplate.update(
                "UPDATE movimentacoes_estoque SET data_movimentacao = ? WHERE data_movimentacao >= ?",
                data,
                inicioDoSeed);
    }

    private int saldoAtual(ProdutoSeed produto) {
        return produtoRepository
                .findById(produto.id())
                .map(Produto::getQuantidadeEstoque)
                .orElse(0);
    }

    private int quantidadePorPreco(BigDecimal preco) {
        if (preco.compareTo(new BigDecimal("1000")) > 0) {
            return 1;
        }
        if (preco.compareTo(new BigDecimal("200")) > 0) {
            return 1 + random.nextInt(2);
        }
        return 1 + random.nextInt(4);
    }

    private ProdutoSeed sortearPorPeso(List<ProdutoSeed> produtos) {
        int soma = produtos.stream().mapToInt(ProdutoSeed::peso).sum();
        int sorteio = random.nextInt(soma);
        for (ProdutoSeed produto : produtos) {
            sorteio -= produto.peso();
            if (sorteio < 0) {
                return produto;
            }
        }
        return produtos.getLast();
    }

    private <T> T sortear(List<T> lista) {
        return lista.get(random.nextInt(lista.size()));
    }

    private String valorEntre(int minimo, int maximo) {
        return BigDecimal.valueOf(minimo + random.nextDouble() * (maximo - minimo))
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    private String gerarCpf() {
        return faker.cpf().valid(false).replaceAll("\\D", "");
    }

    private String gerarCnpj() {
        return faker.cnpj().valid(false).replaceAll("[^0-9A-Z]", "");
    }

    private String gerarTelefone() {
        return sortear(DDDS) + "9" + faker.number().digits(8);
    }

    private String gerarUf() {
        String uf = faker.address().stateAbbr();
        return UFS.contains(uf) ? uf : "GO";
    }

    private String gerarEmail(String nome, int sequencia) {
        String semAcento = Normalizer.normalize(nome, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", ".")
                .replaceAll("^\\.|\\.$", "");
        String usuario = semAcento.length() > 40 ? semAcento.substring(0, 40) : semAcento;
        return usuario + "." + sequencia + "@example.com";
    }

    private void validar(Object dto) {
        Set<ConstraintViolation<Object>> violacoes = validator.validate(dto);
        if (!violacoes.isEmpty()) {
            String mensagens = violacoes.stream()
                    .map(violacao -> violacao.getPropertyPath() + ": " + violacao.getMessage())
                    .collect(Collectors.joining("; "));
            throw new BusinessException(
                    "Dados do seed inválidos em " + dto.getClass().getSimpleName() + ": " + mensagens);
        }
    }

    private record ProdutoCatalogo(
            String nome, String descricao, String preco, int estoqueMinimo, int peso, String categoria) {}

    private record ProdutoSeed(Long id, String nome, BigDecimal preco, int estoqueMinimo, int peso, int estoqueAlvo) {}
}
