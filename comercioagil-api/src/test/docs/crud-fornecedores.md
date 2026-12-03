# Testes do CRUD de fornecedores

Roteiro de validação do módulo de fornecedores (`/api/fornecedores`), com os testes necessários para considerar o CRUD aprovado, o que já foi executado e o que ainda está pendente.

- **Tarefa:** CRUD de fornecedores (board do GitHub, projeto "Comércio Ágil")
- **Branch:** `feature/crud-fornecedores`
- **Requisitos:** RF-08, RF-22, RNF-02, RN-12, RN-13, RN-14, RN-15, HU-05 e CA-05.1 (`docs/requisitos.md`)
- **Última execução:** 02/12/2026 — `./mvnw test`: 89 testes, 87 passaram, 0 falhas, 2 desativados (pendentes, seção 3.1)

Os identificadores `CT-FOR-XX` são **provisórios**. Quando o grupo definir a numeração oficial dos casos de teste (CT) no `docs/testes.md`, eles devem ser renumerados.

---

## 1. Como executar

### Testes automatizados

```bash
cd comercioagil-api
./mvnw test
```

Antes de rodar:

- O PostgreSQL precisa estar rodando com o banco `comercioagil` criado. O `ComercioagilApiApplicationTests`, o `FornecedorSegurancaIntegrationTest` e o `FornecedorSpecificationTest` usam o banco. Eles rodam dentro de uma transação desfeita ao final, então **nada fica gravado**.
- A variável de ambiente `JWT_SECRET` precisa existir (Passo 5 do `SETUP.md`, "Configurar o segredo do token"). Sem ela, o `ComercioagilApiApplicationTests` falha ao subir a aplicação com `Could not resolve placeholder 'JWT_SECRET'`. Os testes de fornecedores que sobem a aplicação definem um segredo próprio só para o teste.

| Classe | Tipo | Testes | Precisa de banco |
|---|---|---|---|
| `controller/FornecedorControllerTest` | Camada web (`@WebMvcTest` + MockMvc, service simulado, usuário simulado com `@WithMockUser`) | 25 | Não |
| `controller/FornecedorSegurancaIntegrationTest` | Permissões com login e JWT reais (`@SpringBootTest`) | 6 | Sim (transação desfeita) |
| `dto/fornecedor/request/CreateFornecedorDTOValidationTest` | Bean Validation do cadastro | 15 | Não |
| `dto/fornecedor/request/UpdateFornecedorDTOValidationTest` | Bean Validation da edição | 10 | Não |
| `mapper/FornecedorMapperTest` | Conversões do MapStruct | 3 | Não |
| `service/FornecedorServiceTest` | Unitário (JUnit + Mockito, com o mapper real) | 14 | Não |
| `specification/FornecedorSpecificationTest` | Filtros, repository e restrições do banco no PostgreSQL (`@DataJpaTest`) | 13 | Sim (transação desfeita) |
| `service/FornecedorExclusaoComMovimentacaoIntegrationTest` | **Desativado**: exclusão com movimentação de estoque vinculada (`@SpringBootTest`) | 2 | Sim (transação desfeita) |

O `FornecedorControllerTest` simula o `TokenConfig` e o `UsuarioRepository` com `@MockitoBean`, porque o `SecurityFilter` entra no `@WebMvcTest`, e liga o `@EnableMethodSecurity` dentro do teste (classe interna `MethodSecurityTestConfig`). Nenhum arquivo de `src/main` fora do módulo de fornecedores foi alterado.

### Testes manuais da API

Os testes manuais são feitos com token:

1. Suba a API: `cd comercioagil-api && ./mvnw spring-boot:run` (com o `JWT_SECRET` configurado).
2. Faça login com um ADMIN e com um OPERADOR em `POST /api/auth/login` (`{"email": "...", "senha": "..."}`) e use o `accessToken` no cabeçalho `Authorization: Bearer <token>`.

Se o banco local não tiver usuários, é preciso criar um ADMIN e um OPERADOR fictícios antes, já que o cadastro de usuários (`POST /api/auth/register`) exige um ADMIN logado. O projeto ainda não tem seeder.

Ao enviar JSON com acento (ex.: "Goiânia") pelo terminal do Windows, envie o corpo a partir de um arquivo salvo em UTF-8 (`curl --data-binary @arquivo.json`). Pela linha de comando, o terminal pode mandar o texto em outra codificação e a API responde 400 "Corpo da requisição inválido".

### Dados de teste

Use apenas dados fictícios. Nos testes automatizados e manuais foram usadas razões sociais com o prefixo `Zzteste`/`Zzmanual`, para encontrá-las e apagá-las com facilidade, e usuários com e-mail no domínio `comercioagil.test`.

| Tipo | CNPJ | Situação |
|---|---|---|
| CNPJ válido | `11222333000181` | Fictício |
| CNPJ válido | `11444777000161` | Fictício |
| CNPJ inválido | `11222333000100` | Dígito verificador errado |

Ao terminar os testes manuais, exclua os fornecedores criados (`DELETE /api/fornecedores/{id}`) e, por fim, os usuários fictícios e os refresh tokens deles.

---

## 2. Casos de teste

Legenda da coluna **Situação**:

- **Passou (auto):** coberto por teste automatizado, executado e aprovado.
- **Passou (manual):** executado manualmente com a API rodando e aprovado.
- **Parcial:** passou, mas ainda falta a verificação completa descrita na seção 3.
- **Pendente:** ainda não pode ser executado ou ainda não foi feito. O motivo está na seção 3.

### 2.1 Cadastro (`POST /api/fornecedores`)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-FOR-01 | RF-08 | Cadastrar fornecedor com todos os campos | 201, corpo com o fornecedor, `status` ATIVO e cabeçalho `Location: /api/fornecedores/{id}` | Passou (auto + manual) |
| CT-FOR-02 | RF-08 | Cadastrar só com os obrigatórios (razão social, CNPJ, telefone), sem CEP | 201, campos opcionais `null` | Passou (auto + manual) |
| CT-FOR-03 | CA-05.1 | CNPJ já cadastrado | 409, `error` "CNPJ já cadastrado", `message` "Já existe um registro com esse dado" | Passou (auto + manual) |
| CT-FOR-04 | RN-12 | CNPJ com dígito verificador errado | 400, `errors` com `{field: "cnpj", message: "CNPJ inválido"}` | Passou (auto + manual) |
| CT-FOR-05 | RN-12 | CNPJ, telefone e CEP com pontuação | 400, `errors` com `cnpj`, `telefone` e `cep` | Passou (auto + manual) |
| CT-FOR-06 | RN-12 | UF inexistente (`XX`) ou minúscula (`go`) | 400, `errors` com `{field: "uf", message: "UF inválida"}` | Passou (auto; `XX` também manual) |
| CT-FOR-07 | RF-08 | Corpo sem os campos obrigatórios | 400, uma mensagem por campo em `errors` (`razaoSocial`, `cnpj`, `telefone`) | Passou (auto + manual) |
| CT-FOR-08 | RF-08 | JSON mal formado | 400, `error` "Corpo da requisição inválido" | Passou (auto + manual) |
| CT-FOR-09 | RF-08 | Campos acima do tamanho máximo (razão social, e-mail e logradouro 151, número 11, complemento, bairro e cidade 101) | 400, mensagem de tamanho em cada campo | Passou (auto) |
| CT-FOR-10 | RN-12 | CEP enviado como texto vazio (`""`) ou com 7 dígitos | 400, `errors` com `cep` | Passou (auto; vazio também manual) |
| CT-FOR-11 | RF-08 | E-mail inválido | 400, `errors` com `email` | Passou (auto) |
| CT-FOR-12 | RN-12 | CNPJ com 13 dígitos ou com todos os dígitos iguais | 400, `errors` com `cnpj` | Passou (auto) |

### 2.2 Consulta (`GET /api/fornecedores` e `GET /api/fornecedores/{id}`)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-FOR-13 | RF-08 | Buscar fornecedor por id existente | 200, corpo com o fornecedor | Passou (auto + manual) |
| CT-FOR-14 | RF-08 | Buscar id inexistente | 404, `error` "Fornecedor não encontrado", `message` "Não encontrado" | Passou (auto + manual) |
| CT-FOR-15 | — | Id com tipo errado (`/api/fornecedores/abc`) | 400, `error` "Parâmetro inválido" | Passou (auto + manual) |
| CT-FOR-16 | RF-22 | Listar sem filtros | 200, formato `content` + `page`, 10 itens por página, ordenado por razão social | Passou (auto + manual) |
| CT-FOR-17 | RF-22 | `busca` por parte da razão social, sem diferenciar maiúsculas (`goiânia`) | Só os fornecedores cuja razão social contém o termo | Passou (auto + manual) |
| CT-FOR-18 | RF-22 | `busca` por CNPJ completo, com pontuação (`11.444.777`) ou por parte dele | Fornecedor cujo CNPJ contém os dígitos | Passou (auto + manual) |
| CT-FOR-19 | RF-22 | Filtro `uf` (aceita `GO`, `go` ou com espaços) | Só os fornecedores da UF | Passou (auto + manual com `go`) |
| CT-FOR-20 | RF-22 | Filtro `status=INATIVO` | Só os fornecedores inativos | Passou (auto + manual) |
| CT-FOR-21 | RF-22 | Filtros combinados (`busca` + `uf` + `status`) | Só os fornecedores que atendem a todos | Passou (auto) |
| CT-FOR-22 | RF-22 | Paginação e ordenação (`size=2`, `sort=razaoSocial`) | Página, ordem, `totalElements` e `totalPages` corretos | Passou (auto; `size=1&page=1` também manual) |
| CT-FOR-23 | RF-22 | Filtro com enum inexistente (`status=XYZ`) | 400, `errors` com `{field: "status", message: "Valor inválido"}` | Passou (auto + manual) |
| CT-FOR-24 | RF-22 | `size` acima de 100 (`size=500`) | Página limitada a 100 itens | Passou (auto + manual) |

### 2.3 Edição e inativação (`PUT /api/fornecedores/{id}`)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-FOR-25 | RF-08 | Editar razão social, CNPJ, contato e endereço | 200, corpo atualizado, `id` e `dataCriacao` inalterados | Passou (auto) |
| CT-FOR-26 | RF-08, RN-15 | Inativar (enviar `status: INATIVO`) | 200, `status` INATIVO | Passou (auto + manual) |
| CT-FOR-27 | RF-08 | Reativar (enviar `status: ATIVO` para um fornecedor inativo) | 200, `status` ATIVO | Passou (auto + manual) |
| CT-FOR-28 | RF-08 | Editar sem `status` | 400, `{field: "status", message: "O status é obrigatório"}` | Passou (auto + manual) |
| CT-FOR-29 | RF-08 | `status` com valor inexistente no corpo | 400, `error` "Corpo da requisição inválido" | Passou (auto) |
| CT-FOR-30 | CA-05.1 | Editar usando o CNPJ de outro fornecedor | 409, "CNPJ já cadastrado"; fornecedor não alterado | Passou (auto + manual) |
| CT-FOR-31 | CA-05.1 | Editar mantendo o próprio CNPJ | 200, sem acusar duplicidade | Passou (auto + manual) |
| CT-FOR-32 | RF-08 | Editar id inexistente | 404, "Fornecedor não encontrado" | Passou (auto + manual) |
| CT-FOR-33 | RF-08 | Editar sem enviar os campos opcionais | 200, campos opcionais ficam `null` (o `PUT` substitui o cadastro inteiro, P-07) | Passou (auto + manual) |

### 2.4 Exclusão (`DELETE /api/fornecedores/{id}`)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-FOR-34 | RN-15 | Excluir fornecedor sem vínculos (ADMIN) | 204; depois, `GET` do mesmo id retorna 404 | Passou (auto + manual) |
| CT-FOR-35 | RN-15 | Excluir fornecedor usado em movimentação de estoque | 409, `error` "Fornecedor possui registros vinculados e não pode ser excluído. Inative o fornecedor", `message` "Registro vinculado a outras operações" | Parcial: passou (auto) com a falha de integridade simulada; teste real escrito e desativado (P-01) |
| CT-FOR-36 | RF-08 | Excluir id inexistente | 404, "Fornecedor não encontrado" | Passou (auto + manual) |

### 2.5 Permissões (RN-13, RN-14, RNF-02)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-FOR-37 | RNF-02 | Qualquer rota sem token | 401 no formato `StandardError` ("Não autenticado") | Passou (auto com JWT + manual) |
| CT-FOR-38 | RNF-02 | Token inválido | 401 | Passou (auto com JWT + manual) |
| CT-FOR-39 | RN-14 | OPERADOR consulta, cadastra, edita e inativa | 200/201 | Passou (auto com JWT + manual) |
| CT-FOR-40 | RN-14 | OPERADOR tenta excluir | 403 no formato `StandardError` ("Acesso negado") | Passou (auto com JWT + manual) |
| CT-FOR-41 | RN-14 | ADMIN exclui | 204 | Passou (auto com JWT + manual) |
| CT-FOR-42 | RN-13 | Usuário inativado tenta usar token já emitido | 401 | Passou (auto com JWT) |

### 2.6 Banco de dados

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-FOR-43 | RF-08 | Gravar fornecedor sem informar status | `status` ATIVO e `dataCriacao` preenchida automaticamente | Passou (auto) |
| CT-FOR-44 | CA-05.1 | Gravar CNPJ duplicado direto no repository | `UNIQUE` do banco rejeita (`DataIntegrityViolationException`) | Passou (auto) |
| CT-FOR-45 | RF-08 | Gravar fornecedor sem telefone direto no repository | `NOT NULL` do banco rejeita (`DataIntegrityViolationException`) | Passou (auto) |
| CT-FOR-46 | CA-05.1 | `existsByCnpj` e `existsByCnpjAndIdNot` no banco | Encontram o CNPJ de outro fornecedor e ignoram o do próprio | Passou (auto) |

---

## 3. Pendências

### 3.1 Bloqueadas por outras tarefas

O teste desta pendência **já está escrito**, com a funcionalidade pronta em mente, e fica desativado com `@Disabled`. Quando a tarefa da qual depende entrar na `develop`, basta **remover a linha `@Disabled`** da classe e rodar `./mvnw test`.

| # | Pendência | Depende de | Teste pronto (desativado) | Casos afetados |
|---|---|---|---|---|
| P-01 | A exclusão de fornecedor com vínculo (409) só foi testada com a falha de integridade simulada (service e controller). Falta testar com uma movimentação de estoque real ligada ao fornecedor. | Tarefa "Movimentação de estoque" (tabela `movimentacoes_estoque`, com FK opcional `fornecedor_id`) e tarefa "CRUD de produtos" (tabela `produtos`) | `service/FornecedorExclusaoComMovimentacaoIntegrationTest` (2 testes) | CT-FOR-35 |

**Como o teste desativado foi escrito:** o `FornecedorExclusaoComMovimentacaoIntegrationTest` cria a categoria PRODUTO e o usuário pelos repositories, e insere o produto e a movimentação por SQL, com as colunas da modelagem do AGENTS.md (`produtos`: `uuid`, `nome`, `descricao`, `preco`, `quantidade_estoque`, `estoque_minimo`, `categoria_id`, `status`, `data_criacao`; `movimentacoes_estoque`: `produto_id`, `fornecedor_id`, `usuario_id`, `tipo`, `quantidade`, `data_movimentacao`). Se as tarefas de produtos ou de movimentações criarem colunas obrigatórias diferentes, é preciso ajustar os `INSERT`. O teste roda em transação desfeita e usa apenas dados fictícios.

### 3.2 Decisões pendentes do PO

| # | Ponto | Situação atual |
|---|---|---|
| P-02 | O `docs/requisitos.md` (seção 8.1, item 2) diz que falta definir se registros inativos podem ser escolhidos em novas operações, inclusive fornecedores. | Este CRUD só grava o `status`. Impedir a escolha de fornecedor inativo numa entrada de estoque é regra da tarefa de movimentações, se o PO aprovar. |
| P-03 | Os CHECKs do banco da RN-12 (ex.: "CHECK de UF") não fazem parte desta tarefa. Hoje a regra é garantida pela aplicação (Bean Validation). | Tarefa "Script de CHECKs e DEFAULTs" (`database/01-constraints.sql`). |
| P-04 | Como não há dicionário de dados no repositório, os campos obrigatórios (razão social, CNPJ, telefone) seguem o formulário "Novo/Editar fornecedor" do `docs/DESIGN.md`. Os tamanhos (razão social e e-mail 150, logradouro 150, número 10, complemento, bairro e cidade 100) são os mesmos de clientes. Decisão de 02/12/2026: o **CEP é opcional**, como no DESIGN.md, diferente de clientes. | Conferir com o dicionário de dados quando ele existir. |
| P-05 | O CNPJ aceito é só numérico (14 dígitos), conforme o `VARCHAR(14)` sem formatação do AGENTS.md. O CNPJ alfanumérico da Receita Federal não é aceito. É a mesma situação de clientes. | Decisão do grupo/PO, se for necessário aceitar. |
| P-06 | Os identificadores `CT-FOR-XX` são provisórios. | Renumerar quando o `docs/testes.md` for criado. |

### 3.3 Pontos para o front-end e para o grupo

| # | Ponto | Impacto |
|---|---|---|
| P-07 | O `PUT` substitui o cadastro inteiro. Campo opcional não enviado fica `null` (no teste manual, a edição sem endereço apagou o endereço). | O formulário de edição deve reenviar todos os campos, inclusive `status`. |
| P-08 | CNPJ, telefone e CEP são aceitos **só com dígitos**. | O front deve tirar a máscara antes de enviar. |
| P-09 | CEP e UF opcionais com texto vazio (`""`) não passam no formato e respondem 400. O CEP vazio foi testado (CT-FOR-10). | Enviar `null` ou omitir o campo quando estiver em branco. |
| P-10 | Os erros do CNPJ chegam no próprio campo `cnpj` do `errors`, ao contrário de clientes, onde chegam em `cpf`/`cnpj` e não em `documento`. Um CNPJ fora do formato pode trazer mais de uma mensagem para o mesmo campo. | Mostrar as mensagens de `cnpj` junto do campo CNPJ. |
| P-11 | O filtro `uf` não valida a sigla: uma UF inexistente devolve lista vazia, sem 400. A `busca` com dígitos procura também no CNPJ (ex.: "Loja 2" encontra razões sociais com "loja 2" **ou** CNPJs que contêm "2"), igual à busca de clientes. | O filtro de UF da tela deve ser um seletor com as 27 siglas. |
| P-12 | O preenchimento de endereço pelo CEP (ViaCEP) e de dados pelo CNPJ (OpenCNPJ) não faz parte desta tarefa. | Tarefas "Integração com ViaCEP" e "Integração com OpenCNPJ". |
| P-13 | **Identificado na leitura do código, não executado.** Se duas requisições cadastrarem o mesmo CNPJ ao mesmo tempo, as duas podem passar pela verificação `existsByCnpj`. O `UNIQUE` do banco recusa a segunda (CT-FOR-44), mas a `DataIntegrityViolationException` não é tratada no `ControllerExceptionHandler`, então a resposta deve ser 500 em vez de 409. O mesmo vale para os outros módulos com campo único (clientes, usuários, categorias). | Decisão do grupo: tratar a exceção no `ControllerExceptionHandler` (ajuste global, fora desta tarefa). |
| P-14 | **Identificado na leitura do código, não executado.** Uma ordenação por campo inexistente (ex.: `GET /api/fornecedores?sort=xyz`) gera uma `PropertyReferenceException`, que não é tratada no `ControllerExceptionHandler`. A resposta deve ser 500 em vez de 400. Isso afeta todas as listagens paginadas. | Decisão do grupo: tratar a exceção no `ControllerExceptionHandler` (ajuste global, fora desta tarefa). O front deve usar só os campos de ordenação existentes. |

---

## 4. Critério para considerar o CRUD aprovado

### Do lado do CRUD de fornecedores (concluído em 02/12/2026)

- [x] `./mvnw test` passando sem falhas (89 testes: 87 passaram, 2 desativados por dependência).
- [x] Todos os casos das seções 2.1 a 2.6 com situação **Passou**, exceto o que depende de outra tarefa (CT-FOR-35).
- [x] Filtros da `FornecedorSpecification` testados no banco (CT-FOR-17 a 22) e limite de 100 itens por página (CT-FOR-24).
- [x] Permissões testadas com JWT real (CT-FOR-37 a 42).
- [x] Testes manuais da API com token executados em 02/12/2026; dados de teste, refresh tokens e usuários fictícios excluídos ao final.
- [x] Teste da dependência escrito e desativado (P-01).
- [x] `./mvnw spotless:check` sem pendências de formatação.
- [ ] Pontos P-07 a P-14 comunicados ao responsável pelo front-end e ao grupo.

### Quando as dependências entrarem na `develop`

- [ ] Movimentações de estoque: remover o `@Disabled` do `FornecedorExclusaoComMovimentacaoIntegrationTest` e passar o CT-FOR-35.

---

## 5. Pendente de implantação

O que ainda falta para o módulo de fornecedores estar completo de ponta a ponta. Nada disso faz parte desta tarefa; cada item tem a tarefa ou a decisão de que depende.

| # | O que falta | Onde | Depende de | Como conferir quando for feito |
|---|---|---|---|---|
| I-01 | Integrar esta branch na `develop` | PR `feature/crud-fornecedores` → `develop` | Revisão do responsável técnico | PR aprovado e integrado; `./mvnw test` na `develop` sem falhas |
| I-02 | Ativar o teste de exclusão com movimentação (P-01) | `service/FornecedorExclusaoComMovimentacaoIntegrationTest` | Tarefas "Movimentação de estoque" e "CRUD de produtos" | Remover o `@Disabled`, ajustar os `INSERT` se as colunas mudarem, e passar o CT-FOR-35 |
| I-03 | FK `movimentacoes_estoque.fornecedor_id` sem exclusão em cascata (RN-15) | Entidade `MovimentacaoEstoque` | Tarefa "Movimentação de estoque" | `DELETE /api/fornecedores/{id}` de fornecedor com entrada registrada responde 409 |
| I-04 | Regra de fornecedor inativo nas entradas de estoque (P-02), **se o PO aprovar** | `MovimentacaoEstoqueService` | Decisão do PO (`docs/requisitos.md`, seção 8.1, item 2) | Entrada com fornecedor INATIVO é recusada com `BusinessException` |
| I-05 | CHECK de UF na tabela `fornecedores` (RN-12) | `database/01-constraints.sql` | Tarefa "Script de CHECKs e DEFAULTs" | `INSERT` direto no banco com UF `XX` é recusado |
| I-06 | Preenchimento do endereço pelo CEP (RF-09) | `integration/ViaCepClient` (backend) | Tarefa "Integração com ViaCEP" | CEP válido devolve logradouro, bairro, cidade e UF; em caso de falha, o usuário preenche à mão |
| I-07 | Consulta dos dados pelo CNPJ (RF-24) | `integration/OpenCnpjClient` (backend) | Tarefa "Integração com OpenCNPJ" | CNPJ válido devolve a razão social e o endereço, sem inventar dados que a API não retornou |
| I-08 | Tela de fornecedores (listagem, filtros por UF e situação, formulário e drawer) | `comercioagil-web`, `features/fornecedores` | Tarefa "Tela de fornecedores" (front-end) | Seguir os pontos P-07 a P-12; mostrar a mensagem de CNPJ duplicado (CA-05.1) |
| I-09 | Renumerar os casos `CT-FOR-XX` (P-06) | Este documento | Criação do `docs/testes.md` | Identificadores iguais aos oficiais |
| I-10 | Tratar a `DataIntegrityViolationException` do cadastro simultâneo (P-13) e a `PropertyReferenceException` da ordenação inválida (P-14) | `controller/exceptions/ControllerExceptionHandler` | Decisão do grupo (ajuste global, afeta todos os módulos) | Cadastro concorrente com CNPJ repetido responde 409 e `sort=xyz` responde 400, ambos no formato `StandardError` |
