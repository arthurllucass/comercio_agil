# AGENTS.md — Comércio Ágil

Guia para qualquer ferramenta de IA (Claude, Copilot, Cursor, ChatGPT, Gemini etc.) e para os integrantes do grupo. Leia este arquivo inteiro antes de gerar ou alterar código. Ele define o que o projeto usa, como está organizado e quais padrões não podem ser quebrados.

---

## 1. O projeto

**Comércio Ágil** é um ERP web de uso interno para uma microempresa de varejo de informática e acessórios (computadores, notebooks, periféricos, hardware) que também presta serviços (manutenção, montagem, formatação). É o Projeto Integrador 2026-2 de Engenharia de Software (4º período) da Faculdade SENAI FATESG.

- **Usuários:** apenas funcionários, com dois perfis: `ADMIN` e `OPERADOR`. Clientes não acessam o sistema.
- **Dentro do escopo:** autenticação, usuários, categorias, produtos, serviços, clientes, fornecedores, movimentação de estoque, vendas com itens, situação do pagamento, cancelamento de vendas, despesas, dashboard, relatórios, alertas e recomendações (classificação ABC, média móvel, despesas atípicas).
- **Fora do escopo:** e-commerce, ordem de serviço, módulo de compras, nota fiscal, gateway de pagamento, parcelamento, multiempresa/filiais, fluxo de caixa completo, chatbot/IA generativa, estorno de vendas.

Não amplie o escopo. Se algo pedido não se encaixar aqui, pergunte antes.

---

## 2. Regras para a IA

1. Faça **somente o que foi pedido**, de forma incremental. Não gere módulos inteiros sem pedido, não reestruture pastas e não renomeie arquivos por conta própria.
2. **Modelagem travada:** não crie, remova ou renomeie entidades, atributos, enums, tabelas ou relacionamentos (seção 6). Se achar que falta algo, explique e peça autorização.
3. **Não adicione dependências** (Maven ou npm) que não estejam na seção 3 sem autorização.
4. **Não faça commit, merge, push** nem crie branches sem pedido explícito.
5. **Não use Flyway/Liquibase** nem gere scripts que apaguem ou recriem o banco.
6. **Sem comentários desnecessários** no código. O código deve se explicar por nomes claros.
7. **Nunca** exponha senha, hash, token, segredo ou dado pessoal real. Seeders usam apenas dados fictícios.
8. Se o código existente divergir deste guia, **avise a divergência** antes de mudar qualquer coisa.
9. Não afirme que algo foi testado se não foi executado.
10. Textos para o usuário final (mensagens de erro, telas) em **português do Brasil**.

---

## 3. Stack e versões

As versões abaixo são as do repositório. Não invente outras.

### Backend (`comercioagil-api/`)

| Item | Versão / biblioteca | Situação |
|---|---|---|
| Java | 25 | no `pom.xml` |
| Spring Boot | 4.2.0 | no `pom.xml` |
| Build | Maven (wrapper `./mvnw`) | no projeto |
| Web | `spring-boot-starter-webmvc` | no `pom.xml` |
| Persistência | `spring-boot-starter-data-jpa` (Hibernate) | no `pom.xml` |
| Validação | `spring-boot-starter-validation` (Jakarta Bean Validation) | no `pom.xml` |
| Cliente HTTP | `spring-boot-starter-restclient` (`RestClient`) | no `pom.xml` |
| Driver | `postgresql` | no `pom.xml` |
| Dev | `spring-boot-devtools` | no `pom.xml` |
| Segurança | `spring-boot-starter-security` (+ `spring-boot-starter-security-test`) | no `pom.xml` |
| JWT | `com.auth0:java-jwt` 4.4.0 | no `pom.xml` |
| Mapeamento | MapStruct 1.6.3 (+ `mapstruct-processor` no `maven-compiler-plugin`) | no `pom.xml` |
| Dados fictícios | `net.datafaker:datafaker` 2.7.0 | no `pom.xml` |
| Formatação | Spotless 3.12.0 com palantir-java-format 2.103.0 | no `pom.xml` |

**Não usar Lombok.** Entidades e classes têm getters, setters e construtores explícitos. DTOs são `record`.

### Frontend (`comercioagil-web/`)

| Item | Versão |
|---|---|
| Angular | 22.3 (componentes standalone, sem NgModules) |
| TypeScript | 6.0 |
| Estilos | SCSS |
| UI | Bootstrap 5.3.9 (só o SCSS, personalizado e importado em `src/styles/_bootstrap.scss`; o JS do Bootstrap não é usado: modal, drawer, toast e dropdown são componentes Angular) |
| Ícones | Bootstrap Icons 1.13 (`bootstrap-icons`, importado em `styles.scss`; usar a versão de contorno, sem `-fill`) |
| Gráficos | Chart.js 4.6 (`chart.js`, usado direto por um componente próprio em `shared/components/`, sem pacote de integração com o Angular) |
| RxJS | 7.8 |
| Testes | Vitest + jsdom |
| Formatação | Prettier |
| Node.js | LTS mais recente compatível com o Angular 22 |

### Banco de dados

| Item | Versão |
|---|---|
| PostgreSQL | 18 |

### Integrações externas

| Serviço | Uso |
|---|---|
| ViaCEP | Preencher endereço de clientes e fornecedores pelo CEP |
| OpenCNPJ | Consultar dados de clientes PJ e fornecedores pelo CNPJ |

As integrações são chamadas **pelo backend** (`RestClient`), nunca direto pelo Angular. Os dados retornados apenas sugerem o preenchimento: os campos continuam editáveis. Em caso de falha ou indisponibilidade, o backend responde 503 (`ExternalServiceUnavailableException`) e o usuário preenche manualmente, sem bloquear o cadastro (RN-24). Nunca invente dados que a API não retornou.

---

## 4. Arquitetura

Aplicação cliente-servidor em camadas:

```
Angular (4200) ──/api──▶ Spring Boot (8080) ──JPA──▶ PostgreSQL (5432)
                               │
                               └──RestClient──▶ ViaCEP / OpenCNPJ
```

Fluxo no backend: `Controller → Service → Repository → banco`.

- **Controller:** recebe a requisição, valida o DTO com `@Valid`, chama o service e devolve `ResponseEntity`. Sem regra de negócio.
- **Service:** regras de negócio, verificações de existência, categoria correta, permissões de operação e `@Transactional`.
- **Repository:** interfaces Spring Data JPA.
- **Banco:** integridade final (CHECK, UNIQUE, FK, triggers).

Em desenvolvimento, o Angular chama `/api/...` e o `proxy.conf.json` repassa para `http://localhost:8080`. O CORS do backend (`CorsConfig`) libera `http://localhost:4200` em `/api/**`.

---

## 5. Estrutura do repositório

```
comercioagil/
├── AGENTS.md
├── README.md
├── SETUP.md                  instalação do ambiente
├── database/                 scripts SQL executados direto no banco (seção 7)
├── docs/
│   ├── requisitos.md         especificação de requisitos (RF, RNF, RN, HU, CA)
│   ├── DESIGN.md             design system (cores, tipografia, componentes, telas)
│   ├── adr/                  registros de decisão de arquitetura
│   └── uml/                  diagramas
├── comercioagil-api/         Spring Boot
└── comercioagil-web/         Angular
```

### Pacotes do backend (`br.com.comercioagil.api`)

```
br.com.comercioagil.api/
├── config/
│   └── security/
├── controller/
│   └── exceptions/
├── datastructure/
├── dto/
│   └── <modulo>/
│       ├── request/
│       ├── response/
│       └── filter/
├── exceptions/
├── integration/
├── mapper/
├── model/
│   ├── entity/
│   ├── enums/
│   └── record/
├── repository/
├── service/
└── specification/
```

| Pacote | O que contém | Exemplo |
|---|---|---|
| `config/` | Configurações gerais da aplicação (beans, CORS, paginação) e a carga de dados fictícios de desenvolvimento, que só roda com o perfil `dev`. | `CorsConfig`, `DevDataSeeder` |
| `config/security/` | Configuração do Spring Security, filtro que valida o JWT a cada requisição, geração/validação do token, o record com os dados extraídos dele e o `UserDetailsService` usado no login. | `SecurityConfig`, `SecurityFilter`, `TokenConfig`, `JWTUserData`, `UsuarioDetailsService` |
| `controller/` | Um controller REST por recurso. Recebe a requisição, valida com `@Valid`, chama o service e devolve `ResponseEntity`. Sem regra de negócio. | `ProdutoController` |
| `controller/exceptions/` | Tratamento global de erros (`@RestControllerAdvice`) e o corpo padrão de erro. | `ControllerExceptionHandler`, `StandardError` |
| `datastructure/` | Estruturas de dados próprias usadas pelos services, sem dependência do Spring. | `ArvoreAvlCurvaAbc` |
| `dto/<modulo>/request/` | Records de **entrada** (corpo de POST/PUT), com Bean Validation. | `CreateProdutoDTO`, `UpdateProdutoDTO`, `LoginRequestDTO` |
| `dto/<modulo>/response/` | Records de **saída**, o que a API devolve. Nunca contêm senha ou hash. | `ProdutoResponseDTO`, `LoginResponseDTO` |
| `dto/<modulo>/filter/` | Records com os **filtros de listagem** recebidos por query params. | `ProdutoFilterDTO` |
| `exceptions/` | Exceções personalizadas lançadas pelos services. | `ResourceNotFoundException`, `BusinessException` |
| `integration/` | Clientes HTTP (`RestClient`) das APIs externas e os records de resposta delas. | `ViaCepClient`, `OpenCnpjClient` |
| `mapper/` | Mappers MapStruct entre entidade e DTO. | `ProdutoMapper` |
| `model/entity/` | Entidades JPA (seção 6). | `Produto`, `Usuario` |
| `model/enums/` | Enums do domínio (seção 6). | `Status`, `UserRole` |
| `model/record/` | Records internos que não são entidade nem DTO da API, usados para trocar dados entre classes. | `RotationResult` |
| `repository/` | Interfaces Spring Data JPA. As que têm listagem com filtros também estendem `JpaSpecificationExecutor<Entidade>`. | `ProdutoRepository` |
| `service/` | Regras de negócio, validações que dependem do banco e `@Transactional`. | `ProdutoService` |
| `specification/` | Uma classe por entidade com os filtros de listagem montados com JPA Specification (seção 8). | `ProdutoSpecification` |

O `<modulo>` é o nome da entidade em minúsculas e no singular: `auth`, `usuario`, `categoria`, `produto`, `servico`, `cliente`, `fornecedor`, `venda`, `despesa`, `movimentacaoestoque`, `alerta`. Os DTOs de `ItemVenda` ficam em `dto/venda/`. Crie só as subpastas que o módulo usar (por exemplo, `auth` não tem `filter/`).

Já existem: `config`, `config/security`, `controller`, `controller/exceptions`, `datastructure`, `dto`, `exceptions`, `mapper`, `model/entity`, `model/enums`, `model/record`, `repository`, `service` e `specification`. Os demais (`integration` e as pastas de cada módulo em `dto`) são criados pela tarefa que precisar deles.

### Pastas do frontend (`src/app/`)

```
core/                         serviços globais, interceptor JWT, guards, modelos de autenticação
shared/                       componentes, pipes e diretivas reutilizáveis
features/<modulo>/            telas de cada módulo (produtos, clientes, vendas, ...)
```

---

## 6. Modelo de domínio

**12 entidades e 7 enums.** Classes Java em PascalCase, atributos em camelCase, tabelas e colunas em snake_case, tabelas sempre no plural (`@Table(name = "usuarios")`).

| Entidade | Tabela | Atributos principais |
|---|---|---|
| Usuario | `usuarios` | id, nome, cpf, email, senha (hash), role, status, dataCriacao |
| Categoria | `categorias` | id, nome, descricao, tipo, status — UNIQUE(nome, tipo) |
| Produto | `produtos` | id, **uuid**, nome, descricao, preco, quantidadeEstoque, estoqueMinimo, categoria, status, dataCriacao |
| Servico | `servicos` | id, nome, descricao, preco, categoria, status, dataCriacao |
| Cliente | `clientes` | id, nome, documento, tipo, email, telefone, cep, logradouro, numero, complemento, bairro, cidade, uf, status, dataCriacao |
| Fornecedor | `fornecedores` | id, razaoSocial, cnpj, email, telefone, cep, logradouro, numero, complemento, bairro, cidade, uf, status, dataCriacao |
| Venda | `vendas` | id, cliente, usuario, dataVenda, valorTotal, status, statusPagamento, itens |
| ItemVenda | `itens_venda` | id, venda, produto **ou** servico, quantidade, precoUnitario, subtotal |
| Despesa | `despesas` | id, categoria, usuario, descricao, valor, dataDespesa, dataPagamento, statusPagamento, dataCriacao |
| MovimentacaoEstoque | `movimentacoes_estoque` | id, produto, fornecedor (opcional), usuario, tipo, quantidade, dataMovimentacao |
| Alerta | `alertas` | id, produto (opcional), tipo (String), titulo, descricao, dataGeracao, visualizado, status |
| RefreshToken | `refresh_tokens` | id (`UUID`), token (hash SHA-256, único), dataExpiracao (`Instant`), usuario (`Usuario`, coluna `usuario_id`) |

| Enum | Valores | Usado em |
|---|---|---|
| `Status` | ATIVO, INATIVO | Usuario, Categoria, Produto, Servico, Cliente, Fornecedor, Alerta |
| `UserRole` | ADMIN, OPERADOR | Usuario |
| `CategoryType` | PRODUTO, SERVICO, DESPESA | Categoria |
| `ClientType` | PESSOA_FISICA, PESSOA_JURIDICA | Cliente |
| `SaleStatus` | CONCLUIDA, CANCELADA | Venda |
| `PaymentStatus` | PENDENTE, PAGO | Venda, Despesa |
| `MovementType` | ENTRADA, SAIDA | MovimentacaoEstoque |

### Convenções de mapeamento

| Item | Java | PostgreSQL |
|---|---|---|
| Chave primária | `Long id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)` | `id BIGINT` identity |
| Chave estrangeira | referência à entidade com `@ManyToOne` + `@JoinColumn` | `<entidade>_id` |
| Dinheiro | `BigDecimal` | `NUMERIC(12,2)` |
| Data | `LocalDate` | `DATE` |
| Data e hora | `LocalDateTime` | `TIMESTAMP` |
| Enum | `@Enumerated(EnumType.STRING)` | `VARCHAR` + CHECK |
| UUID do produto | `UUID`, gerado com `UUID.randomUUID()` | `UUID UNIQUE` |
| CPF, CNPJ, CEP | `String` sem formatação | `VARCHAR(11/14/8)` |

- Somente **Produto** possui `uuid`. Não crie UUID em outras entidades.
- Exceção: **RefreshToken** segue a estrutura de autenticação adotada, com `id` do tipo `UUID` (`GenerationType.UUID`), `token`, `dataExpiracao` (`Instant`) e `usuario` (`@ManyToOne` com `@JoinColumn(name = "usuario_id", nullable = false)`).
- `Venda` tem `@OneToMany(mappedBy = "venda") List<ItemVenda> itens`. Não use `@ManyToMany`.
- Prefira `FetchType.LAZY` em `@ManyToOne` e evite relacionamentos bidirecionais desnecessários.
- O tipo de `Alerta` é `String`, não enum.

### Regras de negócio que o código deve respeitar

- Produto exige categoria do tipo PRODUTO; serviço, do tipo SERVICO; despesa, do tipo DESPESA.
- Produto tem descrição obrigatória (RN-01).
- Produto e serviço só podem ser vinculados a categoria **ATIVA** (RN-22): o cadastro com categoria inativa e a edição que troca a categoria por uma inativa são recusados com `BusinessException`. Se a categoria atual do registro foi inativada depois, a edição sem trocar a categoria continua permitida.
- Estoque nunca fica negativo. Serviços não têm estoque.
- O saldo do estoque é atualizado **somente** pelo `MovimentacaoEstoqueService` (Java): entrada soma, saída subtrai e saída maior que o saldo é recusada com `BusinessException`, na mesma transação da movimentação. A venda usa o mesmo service. Nenhum trigger ou procedure altera o saldo; a stored procedure `gerar_alertas_reposicao` só gera e inativa o alerta de reposição. A concorrência entre operações simultâneas não é tratada por enquanto (sem lock).
- O fornecedor é opcional em qualquer tipo de movimentação (entrada ou saída).
- Nenhum registro **inativo** (categoria, produto, serviço, cliente, fornecedor) pode ser usado em nova operação: cadastro que o referencia, movimentação, venda ou despesa (RN-23, `BusinessException`). A exceção é a da RN-22 acima.
- A quantidade em estoque inicial vem do cadastro do produto (0 quando omitida). Ela só pode ser alterada na edição do produto enquanto ele não tiver movimentações de estoque; depois disso, só por movimentações (RN-21, `BusinessException`).
- Venda tem ao menos um item. Cada item tem **ou** produto **ou** serviço. Subtotal e total são calculados no backend, nunca aceitos do frontend.
- O preço unitário do item preserva o valor do momento da venda.
- Registrar a venda e dar baixa no estoque acontece na **mesma transação**.
- Cancelamento muda o status para CANCELADA sem excluir nada e **sem estorno**.
- Despesa PAGA tem data de pagamento; despesa PENDENTE não tem.
- Registros referenciados por outras operações não podem ser excluídos: são **inativados** (status INATIVO). Registros sem vínculos podem ser excluídos fisicamente (RN-15).
- Vendas e movimentações de estoque nunca são excluídas: a venda é cancelada e a movimentação preserva o histórico do estoque.
- O usuário responsável por venda, despesa e movimentação vem do **token**, nunca do corpo da requisição.

---

## 7. Banco de dados

- As tabelas são criadas pelo Hibernate com `spring.jpa.hibernate.ddl-auto: update`.
- **CHECKs, DEFAULTs, views, stored procedures, functions, triggers, usuários e permissões do PostgreSQL** são escritos à mão em scripts SQL e executados direto no banco. Não tente criar esses objetos por anotações JPA.
- Esses scripts ficam versionados na pasta `database/`, um arquivo por tipo de objeto, numerados na ordem de execução: `01-constraints.sql`, `02-functions.sql`, `03-procedures.sql`, `04-triggers.sql`, `05-views.sql` e `06-usuarios-permissoes.sql`. O Spring não executa esses arquivos.
- Escreva os scripts para poderem rodar mais de uma vez (`CREATE OR REPLACE`, `DROP ... IF EXISTS` antes de recriar triggers e constraints) e nunca use `DROP TABLE` ou `DROP DATABASE`.
- Dados fictícios de desenvolvimento são inseridos pelo `config/DevDataSeeder`, só com o perfil `dev` ativo. Ele passa pelos services (mesmas regras de negócio da API) e não roda se o usuário `admin@comercioagil.test` já existir. As senhas dos usuários de teste vêm de `SEED_ADMIN_PASSWORD` e `SEED_OPERADOR_PASSWORD`, sem valor padrão.
- Backups do `pg_dump` ficam em `database/backup/`, ignorada pelo Git. Não commite dumps.
- Não existe ferramenta de migração. Não adicione Flyway nem Liquibase.
- Configuração local (`application.yaml`): banco `comercioagil`, usuário `postgres`, senha `postgres`, porta 5432, sobrescrevíveis por `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`.

---

## 8. Padrões do backend

### API REST

- Todas as rotas ficam sob **`/api`**, com recursos no plural em português: `/api/produtos`, `/api/clientes`, `/api/movimentacoes-estoque`, `/api/auth/login`.
- As respostas expõem o **`id`**. O Produto expõe **`id` e `uuid`**.
- Listagens são paginadas com `Pageable`, **10 itens por página** por padrão e no máximo 100 (`spring.data.web.pageable` no `application.yaml`). Consultas por id não são paginadas.
- Inativação é feita pela **edição** do recurso (alterando o `status`).
- Os cadastros também têm **DELETE físico** (`DELETE /api/<recurso>/{id}`, resposta 204). Se o registro estiver vinculado a outras operações, o service lança `ResourceInUseException` (409) e o usuário deve inativá-lo. O service chama `repository.delete(...)` seguido de `repository.flush()` dentro de um `try`, convertendo a `DataIntegrityViolationException` em `ResourceInUseException`.
- Códigos HTTP: 200 consulta/edição, 201 criação, 204 sem corpo, 400 entrada inválida, 401 não autenticado, 403 sem permissão, 404 não encontrado, 409 conflito (duplicidade ou registro vinculado).

### DTOs

- Nunca devolva entidades JPA nos controllers.
- DTOs são `record`, separados por módulo e por papel (seção 5):

| Papel | Pasta | Nome | Exemplo |
|---|---|---|---|
| Criação | `dto/<modulo>/request/` | `Create<Entidade>DTO` | `CreateProdutoDTO` |
| Edição | `dto/<modulo>/request/` | `Update<Entidade>DTO` | `UpdateProdutoDTO` |
| Resposta | `dto/<modulo>/response/` | `<Entidade>ResponseDTO` | `ProdutoResponseDTO` |
| Filtro de listagem | `dto/<modulo>/filter/` | `<Entidade>FilterDTO` | `ProdutoFilterDTO` |

- Na autenticação: `dto/auth/request/LoginRequestDTO`, `dto/auth/request/RefreshTokenRequestDTO`, `dto/auth/request/ResetPasswordDTO`, `dto/auth/request/AdminResetPasswordDTO` e `dto/auth/response/LoginResponseDTO`.
- Nenhum DTO de resposta contém senha ou hash.
- Conversão entidade ↔ DTO com MapStruct: `@Mapper(componentModel = "spring")`.

### Filtros de listagem (JPA Specification)

Toda listagem com filtros usa **JPA Specification**. Os filtros chegam por **query params** e são combinados com a paginação: `GET /api/produtos?nome=mouse&status=ATIVO&page=0&size=10&sort=nome`.

1. **Filter DTO** em `dto/<modulo>/filter/`: um `record` com um campo por filtro, todos opcionais. O Spring preenche os campos pelos query params de mesmo nome.
2. **Repository** estende também `JpaSpecificationExecutor<Entidade>`.
3. **Specification** em `specification/<Entidade>Specification`: um método privado por filtro, que **retorna `null` quando o filtro não foi informado** (o Spring ignora o `null`), e um método público que junta tudo com `Specification.allOf(...)`.
4. **Service** chama `repository.findAll(spec, pageable)` e converte com o mapper.
5. **Controller** recebe o filter DTO (sem `@RequestBody`) e `@PageableDefault(size = 10) Pageable pageable`.

```java
public record ProdutoFilterDTO(String nome, Long categoriaId, Status status) {}

public interface ProdutoRepository extends JpaRepository<Produto, Long>, JpaSpecificationExecutor<Produto> {}

public final class ProdutoSpecification {

    private ProdutoSpecification() {}

    public static Specification<Produto> comFiltros(ProdutoFilterDTO filtro) {
        return Specification.allOf(
                nomeContem(filtro.nome()),
                daCategoria(filtro.categoriaId()),
                comStatus(filtro.status())
        );
    }

    private static Specification<Produto> nomeContem(String nome) {
        return (root, query, cb) -> nome == null || nome.isBlank()
                ? null
                : cb.like(cb.lower(root.get("nome")), "%" + nome.toLowerCase() + "%");
    }

    private static Specification<Produto> daCategoria(Long categoriaId) {
        return (root, query, cb) -> categoriaId == null
                ? null
                : cb.equal(root.get("categoria").get("id"), categoriaId);
    }

    private static Specification<Produto> comStatus(Status status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }
}
```

- `root.get("...")` recebe o **nome do atributo Java**, não o nome da coluna.
- Filtro de texto usa `like` sem diferenciar maiúsculas; filtro de id ou enum usa `equal`; período usa `greaterThanOrEqualTo` e `lessThanOrEqualTo`.
- Use `query.distinct(true)` só quando filtrar por coleção (por exemplo, vendas que contêm um produto).
- Não crie métodos `findByNomeAndStatusAnd...` no repository para combinar filtros, nem monte JPQL concatenando strings.
- Os **relatórios gerenciais** (REL-01, REL-02) não usam Specification: são consultas SQL e views do banco.

### Validação

- Bean Validation nos DTOs de entrada (`@NotBlank`, `@NotNull`, `@Size`, `@Email`, `@Pattern`, `@Positive`, `@PositiveOrZero`, `@DecimalMin`, `@Digits`, `@CPF`, `@CNPJ`) e `@Valid` no controller, inclusive nos itens da venda.
- Bean Validation cuida do formato. O service cuida das regras de negócio. O banco garante a integridade.
- CPF ou CNPJ do cliente é validado conforme o `tipo`, nunca os dois no mesmo campo.

### Respostas de sucesso

| Operação | Status | Corpo |
|---|---|---|
| Listagem | 200 | `PagedModel<<Entidade>ResponseDTO>` (`new PagedModel<>(page)`) |
| Consulta por id | 200 | `<Entidade>ResponseDTO` |
| Criação | 201 | `<Entidade>ResponseDTO`, com o cabeçalho `Location` apontando para o recurso criado |
| Edição (inclusive inativação) | 200 | `<Entidade>ResponseDTO` atualizado |
| Exclusão | 204 | vazio |
| Operação sem retorno (por exemplo logout) | 204 | vazio |

Formato da listagem paginada:

```json
{
  "content": [ { "id": 1, "nome": "Ana" } ],
  "page": { "size": 10, "number": 0, "totalElements": 1, "totalPages": 1 }
}
```

### Exceções e erros

- Lance **exceções personalizadas** em `exceptions/`. Nunca lance `RuntimeException` genérica nem devolva `ResponseEntity` de erro direto do service.
- Todas são tratadas no `ControllerExceptionHandler` (`controller/exceptions/`, `@RestControllerAdvice`). Ao criar uma exceção nova, crie também o método dela no handler.

| Exceção | Status | `error` | `message` |
|---|---|---|---|
| `ResourceNotFoundException` | 404 | mensagem da exceção (ex.: "Usuário não encontrado") | "Não encontrado" |
| `ResourceAlreadyExistsException` | 409 | mensagem da exceção (ex.: "E-mail já cadastrado") | "Já existe um registro com esse dado" |
| `BusinessException` | 400 | mensagem da exceção (ex.: "Para alterar a sua própria senha, use a troca de senha informando a senha atual", "Senha atual incorreta") | "Operação não permitida" |
| `ResourceInUseException` | 409 | mensagem da exceção (ex.: "Usuário possui registros vinculados e não pode ser excluído. Inative o usuário") | "Registro vinculado a outras operações" |
| `MethodArgumentNotValidException` (Bean Validation) | 400 | "Dados inválidos" | "Verifique os campos informados" + lista `errors` |
| `HttpMessageNotReadableException` (JSON mal formado, enum inválido) | 400 | "Corpo da requisição inválido" | "Verifique o formato dos dados enviados" |
| `MethodArgumentTypeMismatchException` (parâmetro da URL com tipo errado, ex.: `/api/usuarios/abc`) | 400 | "Parâmetro inválido" | "Verifique os dados informados no endereço da requisição" |

| `InvalidCredentialsException` | 401 | mensagem da exceção (ex.: "E-mail ou senha inválidos") | "Verifique o e-mail e a senha informados" |
| `InactiveUserException` | 401 | "Usuário inativo" | "Acesso negado" |
| `InvalidTokenException` | 401 | "Sessão inválida" ou "Sessão expirada" | "Faça login novamente" |
| `AuthenticationException` do Spring (sem token ou token inválido) | 401 | "Não autenticado" | "Faça login para acessar este recurso" |
| `AccessDeniedException` do Spring (perfil sem permissão) | 403 | "Acesso negado" | "Seu perfil não tem permissão para esta operação" |

Os erros barrados pelo Spring Security (401 e 403) chegam ao `ControllerExceptionHandler` porque o `SecurityConfig` repassa a exceção ao `HandlerExceptionResolver`.

Todo erro responde no formato `StandardError`:

```json
{
  "timestamp": 1764288000000,
  "status": 404,
  "error": "Usuário não encontrado",
  "message": "Não encontrado",
  "path": "/api/usuarios/10"
}
```

Erros de Bean Validation usam o `ValidationError`, que é o `StandardError` com a lista `errors` (um `FieldMessage` por campo inválido), para o frontend mostrar cada mensagem no campo certo:

```json
{
  "timestamp": 1764288000000,
  "status": 400,
  "error": "Dados inválidos",
  "message": "Verifique os campos informados",
  "path": "/api/usuarios",
  "errors": [
    { "field": "nome", "message": "O nome é obrigatório" },
    { "field": "cpf", "message": "CPF inválido" }
  ]
}
```

- O `error` é o texto específico para o usuário e o `message` é o texto genérico da categoria do erro. Os dois em português do Brasil.
- As mensagens de validação ficam no atributo `message` de cada anotação do DTO (`@NotBlank(message = "O nome é obrigatório")`).
- Quando o valor de um campo nem pode ser convertido (por exemplo `?role=GERENTE` num filtro), o campo aparece em `errors` com a mensagem "Valor inválido".
- Nunca devolva stack trace, nome de classe, SQL ou a mensagem original de exceções do Spring ou do banco.

### Autenticação e autorização

- JWT stateless com `java-jwt` (HMAC256). Claims: `userId` e `role`. Subject: e-mail.
- Refresh token salvo em **hash** na tabela `refresh_tokens`, **rotacionado** a cada uso e invalidado no logout.
- Senhas com `BCryptPasswordEncoder`. A codificação fica no `UsuarioService`, nunca no controller.
- O cadastro de usuários é `POST /api/auth/register`, no `AuthController`, somente para ADMIN. O `AuthService` chama o `UsuarioService.create`, que faz as verificações de duplicidade e grava a senha em hash. O `UsuarioController` não tem POST.
- O login usa o `AuthenticationManager`, que busca o usuário pelo `UsuarioDetailsService` (`config/security/`). Ele fica fora do `AuthService` para não criar dependência circular.
- Os dados do próprio usuário são consultados em `GET /api/auth/me`, no `AuthController`, disponível para os dois perfis. O usuário vem do token (`@AuthenticationPrincipal`) e a resposta é o `UsuarioResponseDTO`, lido do banco. O front usa essa rota para mostrar o nome do usuário logado; o nome não fica no token.
- A troca da própria senha é `PUT /api/auth/reset-password`, no `AuthController`, disponível para os dois perfis. O usuário vem do token (`@AuthenticationPrincipal`), nunca de um id na URL. A senha atual é conferida com `passwordEncoder.matches` e a nova segue a RN-20. A edição de usuário (`PUT /api/usuarios/{id}`) não altera senha.
- A redefinição da senha de outro usuário é `PUT /api/auth/users/{id}/reset-password`, somente para ADMIN, sem a senha atual. O ADMIN não pode usá-la na própria conta (`BusinessException`, 400).
- Troca de senha, redefinição pelo ADMIN e exclusão de usuário apagam todos os refresh tokens dele (`RefreshTokenService.deleteAllByUsuario`), encerrando as sessões abertas.
- O refresh token é rotacionado com janela deslizante: cada token novo vale o tempo configurado a partir do momento em que é gerado.
- Rotas públicas: `POST /api/auth/login` e `POST /api/auth/refresh`. Todo o resto exige token.
- Autorização por perfil com `@EnableMethodSecurity` e `@PreAuthorize("hasRole('ADMIN')")` nos controllers. O menu do Angular **não** é proteção.
- Permissões já definidas (matriz completa em `docs/requisitos.md`, seção 3.6):

| Módulo | Consultar, cadastrar, editar e inativar | Excluir |
|---|---|---|
| Categorias, produtos, serviços, clientes e fornecedores | ADMIN e OPERADOR (sem `@PreAuthorize`) | Só ADMIN (`@PreAuthorize("hasRole('ADMIN')")` no método `delete`) |
| Usuários | Só ADMIN (`@PreAuthorize` na classe) | Só ADMIN |
| Despesas | Só ADMIN | Só ADMIN |
| Vendas | ADMIN e OPERADOR registram, consultam todas as vendas e atualizam o pagamento | Não há exclusão; o cancelamento é só do ADMIN |
| Movimentações de estoque | ADMIN e OPERADOR registram e consultam | Não há exclusão |
| Dashboard, relatórios e alertas | Só ADMIN | — |
- O `SecurityFilter` verifica, a cada requisição, se o usuário continua **ATIVO**.
- O segredo e as expirações do token vêm do `application.yaml` por variáveis de ambiente: `JWT_SECRET` (obrigatória, sem valor padrão), `JWT_ACCESS_EXPIRATION` (padrão `15m`) e `JWT_REFRESH_EXPIRATION` (padrão `15d`), lidas como `Duration`.

### Código Java

- O código Java segue o estilo do **palantir-java-format** (4 espaços, linhas de até 120 caracteres). O hook `.githooks/pre-commit` formata automaticamente os arquivos Java de cada commit (ativado com `git config core.hooksPath .githooks`, ver `SETUP.md`). Sem o hook, rode `./mvnw spotless:apply` antes de commitar.
- Injeção de dependência **por construtor**. Não use `@Autowired` em atributo.
- `@Transactional` nos métodos de service que gravam (criação, edição, exclusão) e `@Transactional(readOnly = true)` nos de consulta.
- Evite consultas N+1 e buscar a base inteira sem paginação.

---

## 9. Padrões do frontend

- Componentes **standalone**. Use `inject()` e o controle de fluxo novo (`@if`, `@for`).
- Nomes de arquivo no padrão do Angular 22 (`produto-lista.ts`, `produto-lista.html`, `produto-lista.scss`).
- Chamadas HTTP sempre por services, usando `environment.apiUrl` (`/api`). Nunca escreva `http://localhost:8080` no código.
- Interceptor adiciona o `Authorization: Bearer <token>` e trata 401 (refresh/logout).
- Guards de rota por autenticação e por perfil.
- Depois do login, e ao abrir `/` ou um endereço desconhecido, o usuário vai para a **primeira tela do menu que o perfil dele pode acessar** (`rotaInicial` em `core/layout/menu.ts`). Hoje é Vendas para os dois perfis. Não há tela de início separada.
- Estilo com classes do Bootstrap e SCSS. O visual segue o design system de `docs/DESIGN.md`.
- Valores em R$ e datas no formato pt-BR. Máscaras para CPF, CNPJ, CEP e telefone.
- Validações nos formulários melhoram a experiência, mas não substituem as do backend.

---

## 10. Git

- **Git Flow:** `main` (estável), `develop` (integração), `feature/*`, `release/*`, `hotfix/*`.
- Branches em minúsculas com hífen: `feature/crud-produtos`, `hotfix/validacao-estoque`.
- Toda tarefa parte de `develop` atualizada e volta por **pull request para `develop`**, com revisão do responsável técnico.
- **Conventional Commits**, tudo em minúsculas, verbo no infinitivo, sem ponto final:

```
feat(produto): adicionar cadastro de produtos
fix(estoque): corrigir validacao de saldo negativo
docs: atualizar dicionario de dados
refactor: reorganizar camada de servicos
test(venda): adicionar teste de venda sem estoque
chore: configurar seeder de desenvolvimento
```

Tipos: `feat`, `fix`, `refactor`, `docs`, `style` (só formatação), `test`, `chore`, `build`, `ci`, `perf`, `revert`.

---

## 11. Comandos

| Ação | Comando |
|---|---|
| Rodar a API | `cd comercioagil-api && ./mvnw spring-boot:run` |
| Rodar a API e popular o banco com dados fictícios | `cd comercioagil-api && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev` (com `SEED_ADMIN_PASSWORD` e `SEED_OPERADOR_PASSWORD` definidas) |
| Testes da API | `cd comercioagil-api && ./mvnw test` |
| Formatar o código Java | `cd comercioagil-api && ./mvnw spotless:apply` |
| Verificar a formatação | `cd comercioagil-api && ./mvnw spotless:check` |
| Instalar dependências do front | `cd comercioagil-web && npm install` |
| Rodar o front | `cd comercioagil-web && npm start` |
| Testes do front | `cd comercioagil-web && npm test` |
| Build do front | `cd comercioagil-web && npm run build` |

---

## 12. Pontos ainda não definidos

Não decida estes pontos sozinho. Implemente o que for pedido e pergunte quando esbarrar neles:

- O controle de concorrência entre vendas e movimentações sobre o mesmo saldo (adiado: hoje sem lock).
- Parâmetros dos algoritmos: faixas da curva ABC, janela da média móvel, limiar de despesas atípicas, tipos e deduplicação de alertas.
- Tempo de expiração do access token e do refresh token.
