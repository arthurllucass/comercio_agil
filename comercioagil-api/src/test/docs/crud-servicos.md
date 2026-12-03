# Testes do CRUD de serviços

Roteiro de validação do módulo de serviços (`/api/servicos`), com os testes necessários para considerar o CRUD aprovado, o que já foi executado e o que ainda está pendente.

- **Tarefa:** CRUD de serviços (board do GitHub, projeto "Comércio Ágil")
- **Branch:** `feature/crud-servicos`
- **Requisitos:** RF-06, RF-22, RNF-02, RN-02, RN-11, RN-13, RN-14, RN-15 e HU-03 (`docs/requisitos.md`)
- **Última execução:** 02/12/2026 — `./mvnw test`: 86 testes, 84 passaram, 0 falhas, 2 desativados (pendentes, seção 3.1)

Os identificadores `CT-SRV-XX` são **provisórios**. Quando o grupo definir a numeração oficial dos casos de teste (CT) no `docs/testes.md`, eles devem ser renumerados.

---

## 1. Como executar

### Testes automatizados

```bash
cd comercioagil-api
./mvnw test
```

Antes de rodar:

- O PostgreSQL precisa estar rodando com o banco `comercioagil` criado. O `ComercioagilApiApplicationTests`, o `ServicoSegurancaIntegrationTest` e o `ServicoSpecificationTest` usam o banco. Eles rodam dentro de uma transação desfeita ao final, então **nada fica gravado**.
- A variável de ambiente `JWT_SECRET` precisa existir (Passo 5 do `SETUP.md`, "Configurar o segredo do token"). Sem ela, o `ComercioagilApiApplicationTests` falha ao subir a aplicação com `Could not resolve placeholder 'JWT_SECRET'`. Os testes de serviços que sobem a aplicação definem um segredo próprio só para o teste.

| Classe | Tipo | Testes | Precisa de banco |
|---|---|---|---|
| `controller/ServicoControllerTest` | Camada web (`@WebMvcTest` + MockMvc, service simulado, usuário simulado com `@WithMockUser`) | 21 | Não |
| `controller/ServicoSegurancaIntegrationTest` | Permissões com login e JWT reais (`@SpringBootTest`) | 6 | Sim (transação desfeita) |
| `dto/servico/request/CreateServicoDTOValidationTest` | Bean Validation do cadastro | 12 | Não |
| `dto/servico/request/UpdateServicoDTOValidationTest` | Bean Validation da edição | 14 | Não |
| `mapper/ServicoMapperTest` | Conversões do MapStruct | 3 | Não |
| `service/ServicoServiceTest` | Unitário (JUnit + Mockito, com o mapper real) | 15 | Não |
| `specification/ServicoSpecificationTest` | Filtros, repository e restrições do banco no PostgreSQL (`@DataJpaTest`) | 12 | Sim (transação desfeita) |
| `service/ServicoExclusaoComVendaIntegrationTest` | **Desativado**: exclusão com item de venda vinculado (`@SpringBootTest`) | 2 | Sim (transação desfeita) |

O `ServicoControllerTest` simula o `TokenConfig` e o `UsuarioRepository` com `@MockitoBean`, porque o `SecurityFilter` entra no `@WebMvcTest`, e liga o `@EnableMethodSecurity` dentro do teste (classe interna `MethodSecurityTestConfig`). Nenhum arquivo de `src/main` foi alterado para isso.

### Testes manuais da API

Com a autenticação na `develop`, os testes manuais são feitos com token:

1. Suba a API: `cd comercioagil-api && ./mvnw spring-boot:run` (com o `JWT_SECRET` configurado).
2. Faça login com um ADMIN e com um OPERADOR em `POST /api/auth/login` (`{"email": "...", "senha": "..."}`) e use o `accessToken` no cabeçalho `Authorization: Bearer <token>`.
3. Crie categorias de teste em `POST /api/categorias`: duas do tipo `SERVICO` e uma do tipo `PRODUTO`, para testar a categoria incompatível.

Se o banco local não tiver usuários, é preciso criar um ADMIN e um OPERADOR fictícios antes, já que o cadastro de usuários (`POST /api/auth/register`) exige um ADMIN logado. O projeto ainda não tem seeder.

Ao enviar JSON com acento (ex.: "Formatação") pelo terminal do Windows, envie o corpo a partir de um arquivo salvo em UTF-8 (`curl --data-binary @arquivo.json`). Pela linha de comando, o terminal pode mandar o texto em outra codificação e a API responde 400 "Corpo da requisição inválido".

### Dados de teste

Use apenas dados fictícios. Nos testes automatizados e manuais foram usados nomes com o prefixo `Zzteste`/`Zzmanual`, para encontrá-los e apagá-los com facilidade, e usuários com e-mail no domínio `comercioagil.test`.

Ao terminar os testes manuais, exclua os serviços (`DELETE /api/servicos/{id}`), depois as categorias de teste (`DELETE /api/categorias/{id}`), e por fim os usuários fictícios e os refresh tokens deles.

---

## 2. Casos de teste

Legenda da coluna **Situação**:

- **Passou (auto):** coberto por teste automatizado, executado e aprovado.
- **Passou (manual):** executado manualmente com a API rodando e aprovado.
- **Parcial:** passou, mas ainda falta a verificação completa descrita na seção 3.
- **Pendente:** ainda não pode ser executado ou ainda não foi feito. O motivo está na seção 3.

### 2.1 Cadastro (`POST /api/servicos`)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-SRV-01 | RF-06 | Cadastrar serviço com categoria do tipo SERVICO | 201, corpo com o serviço, `categoriaId`, `categoriaNome`, `status` ATIVO e cabeçalho `Location: /api/servicos/{id}` | Passou (auto + manual) |
| CT-SRV-02 | RF-06 | Descrição ausente | 201, `descricao` `null` | Passou (auto + manual) |
| CT-SRV-03 | RF-06 | Corpo sem os campos obrigatórios (nome, preço, categoria) | 400, uma mensagem por campo em `errors` | Passou (auto + manual) |
| CT-SRV-04 | RN-02 | Preço negativo | 400, `{field: "preco", message: "O preço não pode ser negativo"}` | Passou (auto + manual) |
| CT-SRV-05 | RN-02 | Preço zero | 201 | Passou (auto + manual) |
| CT-SRV-06 | RN-02 | Preço com 3 casas decimais ou mais de 10 dígitos inteiros | 400, `errors` no campo `preco` | Passou (auto; 3 casas também manual) |
| CT-SRV-07 | RN-02 | Categoria do tipo PRODUTO ou DESPESA | 400, `error` "A categoria informada não é do tipo Serviço", `message` "Operação não permitida" | Passou (auto + manual com PRODUTO) |
| CT-SRV-08 | RF-06 | Categoria inexistente | 404, `error` "Categoria não encontrada", `message` "Não encontrado" | Passou (auto + manual) |
| CT-SRV-09 | RF-06 | JSON mal formado | 400, `error` "Corpo da requisição inválido" | Passou (auto + manual) |
| CT-SRV-10 | RF-06 | Nome acima de 100 caracteres ou descrição acima de 255 | 400, mensagem de tamanho no campo | Passou (auto) |
| CT-SRV-11 | RF-06 | Categoria do tipo SERVICO **inativa** | 201 (regra ainda não definida para serviços, P-02) | Passou (auto) |

### 2.2 Consulta (`GET /api/servicos` e `GET /api/servicos/{id}`)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-SRV-12 | RF-06 | Buscar serviço por id existente | 200, corpo com o serviço e o nome da categoria | Passou (auto + manual) |
| CT-SRV-13 | RF-06 | Buscar id inexistente | 404, `error` "Serviço não encontrado", `message` "Não encontrado" | Passou (auto + manual) |
| CT-SRV-14 | — | Id com tipo errado (`/api/servicos/abc`) | 400, `error` "Parâmetro inválido" | Passou (auto + manual) |
| CT-SRV-15 | RF-22 | Listar sem filtros | 200, formato `content` + `page`, 10 itens por página, ordenado por nome | Passou (auto + manual) |
| CT-SRV-16 | RF-22 | Filtro `nome` por parte do nome, sem diferenciar maiúsculas | Só os serviços cujo nome contém o termo | Passou (auto + manual) |
| CT-SRV-17 | RF-22 | Filtro `categoriaId` | Só os serviços da categoria | Passou (auto + manual) |
| CT-SRV-18 | RF-22 | Filtro `status=INATIVO` | Só os serviços inativos | Passou (auto + manual) |
| CT-SRV-19 | RF-22 | Filtros combinados (`nome` + `categoriaId` + `status`) | Só os serviços que atendem a todos | Passou (auto) |
| CT-SRV-20 | RF-22 | Paginação e ordenação (`size=2`, `sort=nome`) | Página, ordem, `totalElements` e `totalPages` corretos | Passou (auto; `size=1` também manual) |
| CT-SRV-21 | RF-22 | Filtro com enum inexistente (`status=XYZ`) | 400, `errors` com `{field: "status", message: "Valor inválido"}` | Passou (auto + manual) |
| CT-SRV-43 | RF-22 | `size` acima de 100 (ex.: `size=500`) | Página limitada a 100 itens | Passou (auto) |
| CT-SRV-22 | — | A listagem carrega a categoria na mesma consulta (`@EntityGraph`) | Categoria inicializada, sem consulta extra por linha | Passou (auto) |

### 2.3 Edição e inativação (`PUT /api/servicos/{id}`)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-SRV-23 | RF-06 | Editar nome, preço e categoria | 200, corpo atualizado, `id` e `dataCriacao` inalterados | Passou (auto + manual) |
| CT-SRV-24 | RF-06, RN-15 | Inativar (enviar `status: INATIVO`) | 200, `status` INATIVO | Passou (auto + manual) |
| CT-SRV-44 | RF-06 | Reativar (enviar `status: ATIVO` para um serviço inativo) | 200, `status` ATIVO | Passou (auto) |
| CT-SRV-25 | RN-02 | Trocar a categoria por uma do tipo PRODUTO | 400, "A categoria informada não é do tipo Serviço"; serviço não alterado | Passou (auto + manual) |
| CT-SRV-26 | RF-06 | Editar sem `status` | 400, `{field: "status", message: "O status é obrigatório"}` | Passou (auto + manual) |
| CT-SRV-27 | RF-06 | `status` com valor inexistente no corpo | 400, `error` "Corpo da requisição inválido" | Passou (auto) |
| CT-SRV-28 | RF-06 | Editar id inexistente | 404, "Serviço não encontrado" | Passou (auto) |

### 2.4 Exclusão (`DELETE /api/servicos/{id}`)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-SRV-29 | RN-15 | Excluir serviço sem vínculos (ADMIN) | 204; depois, `GET` do mesmo id retorna 404 | Passou (auto + manual) |
| CT-SRV-30 | RN-15 | Excluir serviço usado em item de venda | 409, `error` "Serviço possui registros vinculados e não pode ser excluído. Inative o serviço", `message` "Registro vinculado a outras operações" | Parcial: passou (auto) com a falha de integridade simulada; teste real escrito e desativado (P-01) |
| CT-SRV-31 | RF-06 | Excluir id inexistente | 404, "Serviço não encontrado" | Passou (auto) |
| CT-SRV-32 | RN-15 | Excluir categoria com serviço vinculado | 409 no `DELETE /api/categorias/{id}` (FK `categoria_id`) | Passou (auto + manual) |

### 2.5 Permissões (RN-13, RN-14, RNF-02)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-SRV-33 | RNF-02 | Qualquer rota sem token | 401 no formato `StandardError` ("Não autenticado") | Passou (auto com JWT + manual) |
| CT-SRV-34 | RNF-02 | Token inválido | 401 | Passou (auto com JWT + manual) |
| CT-SRV-35 | RN-14 | OPERADOR consulta, cadastra, edita e inativa | 200/201 | Passou (auto com JWT + manual) |
| CT-SRV-36 | RN-14 | OPERADOR tenta excluir | 403 no formato `StandardError` ("Acesso negado") | Passou (auto com JWT + manual) |
| CT-SRV-37 | RN-14 | ADMIN exclui | 204 | Passou (auto com JWT + manual) |
| CT-SRV-38 | RN-13 | Usuário inativado tenta usar token já emitido | 401 | Passou (auto com JWT) |

### 2.6 Banco de dados

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-SRV-39 | RF-06 | Gravar serviço sem informar status | `status` ATIVO e `dataCriacao` preenchida automaticamente | Passou (auto) |
| CT-SRV-40 | RN-02 | Preço gravado como `NUMERIC(12,2)` | `150.5` é lido como `150.50` | Passou (auto) |
| CT-SRV-41 | RN-02 | Gravar serviço sem categoria direto no repository | `NOT NULL` do banco rejeita (`DataIntegrityViolationException`) | Passou (auto) |
| CT-SRV-42 | RN-11 | Serviço não tem controle de estoque | Entidade, DTOs e respostas sem campos de estoque | Passou (revisão do código) |

---

## 3. Pendências

### 3.1 Bloqueadas por outras tarefas

O teste desta pendência **já está escrito**, com a funcionalidade pronta em mente, e fica desativado com `@Disabled`. Quando a tarefa da qual depende entrar na `develop`, basta **remover a linha `@Disabled`** da classe e rodar `./mvnw test`.

| # | Pendência | Depende de | Teste pronto (desativado) | Casos afetados |
|---|---|---|---|---|
| P-01 | A exclusão de serviço com vínculo (409) só foi testada com a falha de integridade simulada (service e controller). Falta testar com um item de venda real ligado ao serviço. | Tarefa "Registro de vendas" (tabelas `vendas` e `itens_venda`, com FK `servico_id`) | `service/ServicoExclusaoComVendaIntegrationTest` (2 testes) | CT-SRV-30 |

**Como o teste desativado foi escrito:** o `ServicoExclusaoComVendaIntegrationTest` insere a venda e o item por SQL, com as colunas da modelagem do AGENTS.md (`vendas`: `usuario_id`, `data_venda`, `valor_total`, `status`, `status_pagamento`; `itens_venda`: `venda_id`, `servico_id`, `quantidade`, `preco_unitario`, `subtotal`). A venda é inserida sem cliente. Se a tarefa de vendas criar colunas obrigatórias diferentes (por exemplo, `cliente_id` obrigatório), ajustar os `INSERT`. Roda em transação desfeita e usa apenas dados fictícios.

### 3.2 Decisões pendentes do PO

| # | Ponto | Situação atual |
|---|---|---|
| P-02 | A RN-22 (vincular só a categoria ativa) foi definida apenas para produtos. O `docs/requisitos.md` (seção 8.1, item 2) diz que falta definir para serviços. Decisão de 02/12/2026: **não aplicar** a regra aos serviços até o PO decidir. | O cadastro e a edição aceitam categoria SERVICO inativa (CT-SRV-11). Se o PO estender a RN-22, a mudança fica no método `findCategoriaDeServico` do `ServicoService`. |
| P-03 | Os CHECKs do banco da RN-02 (`CHECK (preco >= 0)` e trigger de validação da categoria) não fazem parte desta tarefa. Hoje a regra é garantida pela aplicação (Bean Validation e service). | Tarefa "Script de CHECKs e DEFAULTs" (`database/01-constraints.sql`) e de triggers (`database/04-triggers.sql`). |
| P-04 | Os tamanhos (nome 100, descrição 255) seguem os de categoria e produto, porque não há dicionário de dados no repositório. Os campos obrigatórios (nome, categoria, preço) seguem o formulário "Novo/Editar serviço" do `docs/DESIGN.md`. | Conferir com o dicionário de dados quando ele existir. |
| P-05 | Os identificadores `CT-SRV-XX` são provisórios. | Renumerar quando o `docs/testes.md` for criado. |

### 3.3 Pontos para o front-end

| # | Ponto | Impacto |
|---|---|---|
| P-06 | O `PUT` substitui o cadastro inteiro. Campo opcional não enviado fica `null` (no teste manual, a edição sem `descricao` apagou a descrição). | O formulário de edição deve reenviar todos os campos, inclusive `status`. |
| P-07 | A resposta já traz `categoriaNome`, além do `categoriaId`. | A listagem não precisa buscar as categorias para mostrar a coluna Categoria. |
| P-08 | Categoria de outro tipo responde **400** com o texto específico em `error` ("A categoria informada não é do tipo Serviço"), sem lista `errors`. Categoria inexistente responde 404. | Mostrar o `error` junto do campo categoria. O seletor deve listar só categorias do tipo SERVICO (`GET /api/categorias?tipo=SERVICO`). |
| P-09 | A resposta do cadastro repete o preço com as casas decimais enviadas (`0` volta `0`); as consultas devolvem com 2 casas (`0.00`). O valor gravado é o mesmo. | Formatar o preço em R$ na tela, sem depender do formato do JSON. |
| P-10 | Serviços não têm campos de estoque (RN-11). | Não exibir estoque na tela de serviços nem no item de venda de serviço. |

---

## 4. Critério para considerar o CRUD aprovado

### Do lado do CRUD de serviços (concluído em 02/12/2026)

- [x] `./mvnw test` passando sem falhas (86 testes: 84 passaram, 2 desativados por dependência).
- [x] Todos os casos das seções 2.1 a 2.6 com situação **Passou**, exceto o que depende de outra tarefa (CT-SRV-30).
- [x] Filtros da `ServicoSpecification` testados no banco (CT-SRV-16 a 20 e 22) e limite de 100 itens por página (CT-SRV-43).
- [x] Permissões testadas com JWT real (CT-SRV-33 a 38).
- [x] Testes manuais da API com token executados em 02/12/2026; dados de teste excluídos ao final.
- [x] Teste da dependência escrito e desativado (P-01).
- [x] `./mvnw spotless:check` sem pendências de formatação.
- [ ] Decisão do PO sobre a P-02 (categoria inativa).
- [ ] Pontos P-06 a P-10 comunicados ao responsável pelo front-end.

### Quando as dependências entrarem na `develop`

- [ ] Vendas: remover o `@Disabled` do `ServicoExclusaoComVendaIntegrationTest` e passar o CT-SRV-30.

---

## 5. Pendente de implantação

O que ainda falta para o módulo de serviços estar completo de ponta a ponta. Nada disso faz parte desta tarefa; cada item tem a tarefa ou a decisão de que depende.

| # | O que falta | Onde | Depende de | Como conferir quando for feito |
|---|---|---|---|---|
| I-01 | Integrar esta branch na `develop` | PR `feature/crud-servicos` → `develop` | Revisão do responsável técnico | PR aprovado e integrado; `./mvnw test` na `develop` sem falhas |
| I-02 | Ativar o teste de exclusão com venda (P-01) | `service/ServicoExclusaoComVendaIntegrationTest` | Tarefa "Registro de vendas" (tabelas `vendas` e `itens_venda` com FK `servico_id`) | Remover o `@Disabled`, ajustar os `INSERT` se as colunas mudarem, e passar o CT-SRV-30 |
| I-03 | Venda de serviço sem baixa de estoque (RN-11) | `VendaService` (tarefa de vendas) | Tarefa "Registro de vendas" | Item de venda com `servico_id` não gera movimentação de estoque |
| I-04 | CHECK `preco >= 0` na tabela `servicos` (RN-02) | `database/01-constraints.sql` | Tarefa "Script de CHECKs e DEFAULTs" | `INSERT` direto no banco com preço negativo é recusado |
| I-05 | Trigger que valida a categoria do tipo SERVICO (RN-02) | `database/04-triggers.sql` | Tarefa de triggers do banco | `INSERT`/`UPDATE` direto no banco com categoria PRODUTO ou DESPESA é recusado |
| I-06 | Regra de categoria ativa para serviços (P-02), **se o PO aprovar** | `ServicoService.findCategoriaDeServico` | Decisão do PO (`docs/requisitos.md`, seção 8.1, item 2) | Atualizar o CT-SRV-11 para esperar 400 e incluir os casos de edição, como na RN-22 de produtos |
| I-07 | Tela de serviços (listagem, filtros e formulário) | `comercioagil-web`, `features/servicos` | Tarefa "Tela de serviços" (front-end) | Seguir os pontos P-06 a P-10; não exibir campos de estoque |
| I-08 | Renumerar os casos `CT-SRV-XX` (P-05) | Este documento | Criação do `docs/testes.md` | Identificadores iguais aos oficiais |
