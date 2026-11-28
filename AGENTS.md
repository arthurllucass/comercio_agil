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
| Segurança | `spring-boot-starter-security` | **a adicionar** (tarefa de autenticação) |
| JWT | `com.auth0:java-jwt` 4.4.0 | **a adicionar** (tarefa de autenticação) |
| Mapeamento | MapStruct 1.6.3 (+ `mapstruct-processor`) | **a adicionar** (configuração base) |
| Dados fictícios | `net.datafaker:datafaker` 2.7.0 | no `pom.xml` |

**Não usar Lombok.** Entidades e classes têm getters, setters e construtores explícitos. DTOs são `record`.

### Frontend (`comercioagil-web/`)

| Item | Versão |
|---|---|
| Angular | 22.3 (componentes standalone, sem NgModules) |
| TypeScript | 6.0 |
| Estilos | SCSS |
| UI | Bootstrap 5.3.9 (SCSS importado em `styles.scss`; JS via `bootstrap.bundle.min.js` no `angular.json`) |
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

As integrações são chamadas **pelo backend** (`RestClient`), nunca direto pelo Angular. Em caso de falha ou indisponibilidade, o usuário pode preencher manualmente. Nunca invente dados que a API não retornou.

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
config/                       CorsConfig e demais configurações
config/security/              SecurityConfig, SecurityFilter, TokenConfig, JWTUserData
controller/                   um controller por recurso
controller/exceptions/        StandardError e ControllerExceptionHandler
dto/<modulo>/                 DTOs por módulo (auth, usuario, produto, ...)
exceptions/                   exceções personalizadas
mapper/                       mappers MapStruct
model/entity/                 entidades JPA
model/enums/                  enums
repository/                   repositórios Spring Data
service/                      regras de negócio
integration/                  clientes ViaCEP e OpenCNPJ
```

Já existem: `config`, `controller`, `model/entity`, `model/enums`, `repository`, `service`. Os demais são criados pela tarefa que precisar deles.

### Pastas do frontend (`src/app/`)

```
core/                         serviços globais, interceptor JWT, guards, modelos de autenticação
shared/                       componentes, pipes e diretivas reutilizáveis
features/<modulo>/            telas de cada módulo (produtos, clientes, vendas, ...)
```

---

## 6. Modelo de domínio

**12 entidades e 7 enums.** Classes Java em PascalCase, atributos em camelCase, tabelas e colunas em snake_case, tabelas no singular.

| Entidade | Tabela | Atributos principais |
|---|---|---|
| Usuario | `usuario` | id, nome, cpf, email, senha (hash), role, status, dataCriacao |
| Categoria | `categoria` | id, nome, descricao, tipo, status — UNIQUE(nome, tipo) |
| Produto | `produto` | id, **uuid**, nome, descricao, preco, quantidadeEstoque, estoqueMinimo, categoria, status, dataCriacao |
| Servico | `servico` | id, nome, descricao, preco, categoria, status, dataCriacao |
| Cliente | `cliente` | id, nome, documento, tipo, email, telefone, cep, logradouro, numero, complemento, bairro, cidade, uf, status, dataCriacao |
| Fornecedor | `fornecedor` | id, razaoSocial, cnpj, email, telefone, cep, logradouro, numero, complemento, bairro, cidade, uf, status, dataCriacao |
| Venda | `venda` | id, cliente, usuario, dataVenda, valorTotal, status, statusPagamento, itens |
| ItemVenda | `item_venda` | id, venda, produto **ou** servico, quantidade, precoUnitario, subtotal |
| Despesa | `despesa` | id, categoria, usuario, descricao, valor, dataDespesa, dataPagamento, statusPagamento, dataCriacao |
| MovimentacaoEstoque | `movimentacao_estoque` | id, produto, fornecedor (opcional), usuario, tipo, quantidade, dataMovimentacao |
| Alerta | `alerta` | id, produto (opcional), tipo (String), titulo, descricao, dataGeracao, visualizado, status |
| RefreshToken | `refresh_token` | id (`UUID`), token (hash SHA-256, único), expiryDate (`Instant`), user (`Usuario`, coluna `user_id`) |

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
- Exceção: **RefreshToken** segue a estrutura de autenticação adotada, com `id` do tipo `UUID` (`GenerationType.UUID`), `token`, `expiryDate` (`Instant`) e `user` (`@ManyToOne` com `@JoinColumn(name = "user_id")`).
- `Venda` tem `@OneToMany(mappedBy = "venda") List<ItemVenda> itens`. Não use `@ManyToMany`.
- Prefira `FetchType.LAZY` em `@ManyToOne` e evite relacionamentos bidirecionais desnecessários.
- O tipo de `Alerta` é `String`, não enum.

### Regras de negócio que o código deve respeitar

- Produto exige categoria do tipo PRODUTO; serviço, do tipo SERVICO; despesa, do tipo DESPESA.
- Estoque nunca fica negativo. Serviços não têm estoque.
- Venda tem ao menos um item. Cada item tem **ou** produto **ou** serviço. Subtotal e total são calculados no backend, nunca aceitos do frontend.
- O preço unitário do item preserva o valor do momento da venda.
- Registrar a venda e dar baixa no estoque acontece na **mesma transação**.
- Cancelamento muda o status para CANCELADA sem excluir nada e **sem estorno**.
- Despesa PAGA tem data de pagamento; despesa PENDENTE não tem.
- Registros não são excluídos: são **inativados** (status INATIVO).
- O usuário responsável por venda, despesa e movimentação vem do **token**, nunca do corpo da requisição.

---

## 7. Banco de dados

- As tabelas são criadas pelo Hibernate com `spring.jpa.hibernate.ddl-auto: update`.
- **CHECKs, DEFAULTs, views, stored procedures, functions, triggers, usuários e permissões do PostgreSQL** são escritos à mão em scripts SQL e executados direto no banco. Não tente criar esses objetos por anotações JPA.
- Não existe ferramenta de migração. Não adicione Flyway nem Liquibase.
- Configuração local (`application.yaml`): banco `comercioagil`, usuário `postgres`, senha `postgres`, porta 5432, sobrescrevíveis por `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`.

---

## 8. Padrões do backend

### API REST

- Todas as rotas ficam sob **`/api`**, com recursos no plural em português: `/api/produtos`, `/api/clientes`, `/api/movimentacoes-estoque`, `/api/auth/login`.
- As respostas expõem o **`id`**. O Produto expõe **`id` e `uuid`**.
- Listagens são paginadas com `Pageable`, **10 itens por página** por padrão. Consultas por id não são paginadas.
- Inativação é feita pela **edição** do recurso (alterando o `status`), sem DELETE físico.
- Códigos HTTP: 200 consulta/edição, 201 criação, 204 sem corpo, 400 entrada inválida, 401 não autenticado, 403 sem permissão, 404 não encontrado, 409 conflito (duplicidade).

### DTOs

- Nunca devolva entidades JPA nos controllers.
- DTOs são `record`, em `dto/<modulo>/`, com o padrão de nomes `Create<Entidade>DTO`, `Update<Entidade>DTO` e `<Entidade>ResponseDTO` (exemplo: `CreateProdutoDTO`, `ProdutoResponseDTO`). Na autenticação: `LoginRequestDTO`, `LoginResponseDTO` e `RefreshTokenRequestDTO`.
- Nenhum DTO de resposta contém senha ou hash.
- Conversão entidade ↔ DTO com MapStruct: `@Mapper(componentModel = "spring")`.

### Validação

- Bean Validation nos DTOs de entrada (`@NotBlank`, `@NotNull`, `@Size`, `@Email`, `@Pattern`, `@Positive`, `@PositiveOrZero`, `@DecimalMin`, `@Digits`, `@CPF`, `@CNPJ`) e `@Valid` no controller, inclusive nos itens da venda.
- Bean Validation cuida do formato. O service cuida das regras de negócio. O banco garante a integridade.
- CPF ou CNPJ do cliente é validado conforme o `tipo`, nunca os dois no mesmo campo.

### Exceções e erros

- Lance **exceções personalizadas** em `exceptions/` (por exemplo `ResourceNotFoundException`, `BusinessException`, `InvalidCredentialsException`, `InactiveUserException`, `InvalidTokenException`).
- Todas são tratadas no `ControllerExceptionHandler` (`@RestControllerAdvice`), que responde no formato `StandardError`:

```json
{
  "timestamp": 1764288000000,
  "status": 404,
  "error": "Produto não encontrado",
  "message": "Não encontrado",
  "path": "/api/produtos/10"
}
```

- Nunca devolva stack trace nem mensagens internas.

### Autenticação e autorização

- JWT stateless com `java-jwt` (HMAC256). Claims: `userId` e `role`. Subject: e-mail.
- Refresh token salvo em **hash** na tabela `refresh_token`, **rotacionado** a cada uso e invalidado no logout.
- Senhas com `BCryptPasswordEncoder`.
- Rotas públicas: `POST /api/auth/login` e `POST /api/auth/refresh`. Todo o resto exige token.
- Autorização por perfil com `@EnableMethodSecurity` e `@PreAuthorize("hasRole('ADMIN')")` nos controllers. O menu do Angular **não** é proteção.
- O `SecurityFilter` verifica, a cada requisição, se o usuário continua **ATIVO**.
- O segredo e as expirações do token vêm do `application.yaml` por variáveis de ambiente.

### Código Java

- Injeção de dependência **por construtor**. Não use `@Autowired` em atributo.
- `@Transactional` nos métodos de service que alteram mais de uma tabela.
- Evite consultas N+1 e buscar a base inteira sem paginação.

---

## 9. Padrões do frontend

- Componentes **standalone**. Use `inject()` e o controle de fluxo novo (`@if`, `@for`).
- Nomes de arquivo no padrão do Angular 22 (`produto-lista.ts`, `produto-lista.html`, `produto-lista.scss`).
- Chamadas HTTP sempre por services, usando `environment.apiUrl` (`/api`). Nunca escreva `http://localhost:8080` no código.
- Interceptor adiciona o `Authorization: Bearer <token>` e trata 401 (refresh/logout).
- Guards de rota por autenticação e por perfil.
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
| Testes da API | `cd comercioagil-api && ./mvnw test` |
| Instalar dependências do front | `cd comercioagil-web && npm install` |
| Rodar o front | `cd comercioagil-web && npm start` |
| Testes do front | `cd comercioagil-web && npm test` |
| Build do front | `cd comercioagil-web && npm run build` |

---

## 12. Pontos ainda não definidos

Não decida estes pontos sozinho. Implemente o que for pedido e pergunte quando esbarrar neles:

- Matriz de permissões completa entre ADMIN e OPERADOR e a tela inicial do operador.
- Quem dá baixa no estoque (service Java ou trigger/procedure) e o controle de concorrência entre vendas.
- Parâmetros dos algoritmos: faixas da curva ABC, janela da média móvel, limiar de despesas atípicas, tipos e deduplicação de alertas.
- Tipo de árvore usada em Estrutura de Dados II (qualquer tipo, recebendo dados do banco antes da manipulação pelo sistema).
- Tempo de expiração do access token e do refresh token.
