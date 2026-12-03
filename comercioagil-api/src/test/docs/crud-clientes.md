# Testes do CRUD de clientes

Roteiro de validação do módulo de clientes (`/api/clientes`), com os testes necessários para considerar o CRUD aprovado, o que já foi executado e o que ainda está pendente.

- **Tarefa:** CRUD de clientes (board do GitHub, projeto "Comércio Ágil")
- **Branch:** `feature/crud-clientes`
- **Requisitos:** RF-07, RF-22, RNF-02, RNF-10, RN-12, RN-14, RN-15, HU-04, CA-04.1 e critério complementar de RF-07 (`docs/requisitos.md`)
- **Última execução:** 02/12/2026 — `./mvnw test`: 75 testes, 67 passaram, 0 falhas, 8 desativados (pendentes, seção 3.1)

Os identificadores `CT-CLI-XX` são **provisórios**. Quando o grupo definir a numeração oficial dos casos de teste (CT) no `docs/testes.md`, eles devem ser renumerados.

---

## 1. Como executar

### Testes automatizados

```bash
cd comercioagil-api
./mvnw test
```

O PostgreSQL precisa estar rodando com o banco `comercioagil` criado: o `ComercioagilApiApplicationTests` sobe a aplicação inteira e o `ClienteSpecificationTest` grava clientes de teste. Os testes que usam banco rodam dentro de uma transação desfeita ao final, então **nada fica gravado**.

| Classe | Tipo | Testes | Precisa de banco |
|---|---|---|---|
| `controller/ClienteControllerTest` | Camada web (`@WebMvcTest` + MockMvc, service simulado, usuário simulado com `@WithMockUser`) | 28 | Não |
| `dto/cliente/request/CreateClienteDTOValidationTest` | Bean Validation do cadastro | 7 | Não |
| `dto/cliente/request/UpdateClienteDTOValidationTest` | Bean Validation da edição | 8 | Não |
| `service/ClienteServiceTest` | Unitário (JUnit + Mockito) | 9 | Não |
| `specification/ClienteSpecificationTest` | Filtros e repository no PostgreSQL (`@DataJpaTest`) | 14 | Sim (transação desfeita) |
| `controller/ClienteSegurancaIntegrationTest` | **Desativado** — permissões com JWT real (`@SpringBootTest`) | 6 | Sim (transação desfeita) |
| `service/ClienteExclusaoComVendaIntegrationTest` | **Desativado** — exclusão com venda vinculada (`@SpringBootTest`) | 2 | Sim (transação desfeita) |

O `ClienteControllerTest` liga o `@EnableMethodSecurity` **só dentro do teste** (classe interna `MethodSecurityTestConfig`), para verificar o `@PreAuthorize` do `delete` antes de a `SecurityConfig` existir. Nenhum arquivo de `src/main` foi alterado para isso.

### Testes manuais da API

Enquanto a autenticação não estiver integrada, não existe `SecurityConfig` e o Spring Security bloqueia todas as rotas com 401. Para testar as rotas, suba a API com a segurança desligada **só na execução**, sem alterar arquivos:

```bash
cd comercioagil-api
./mvnw spring-boot:run "-Dspring-boot.run.arguments=--spring.autoconfigure.exclude=org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration,org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration,org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration"
```

Depois que a autenticação entrar na `develop`, os testes manuais devem ser feitos com token, sem esse parâmetro.

Ao enviar JSON com acento (ex.: "Goiânia") pelo terminal do Windows, envie o corpo a partir de um arquivo salvo em UTF-8 (`curl --data-binary @arquivo.json`). Pela linha de comando, o terminal pode mandar o texto em outra codificação e a API responde 400 "Corpo da requisição inválido".

### Dados de teste

Use apenas documentos fictícios:

| Tipo | Documento | Situação |
|---|---|---|
| CPF válido | `52998224725` | Fictício |
| CPF válido | `39053344705` | Fictício |
| CPF inválido | `52998224700` | Dígito verificador errado |
| CNPJ válido | `11222333000181` | Fictício |

Ao terminar os testes manuais, exclua os clientes criados (`DELETE /api/clientes/{id}`).

---

## 2. Casos de teste

Legenda da coluna **Situação**:

- **Passou (auto):** coberto por teste automatizado, executado e aprovado.
- **Passou (manual):** executado manualmente com a API rodando e aprovado.
- **Parcial:** passou, mas ainda falta a verificação completa descrita na seção 3.
- **Pendente:** ainda não pode ser executado ou ainda não foi feito. O motivo está na seção 3.

### 2.1 Cadastro (`POST /api/clientes`)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-CLI-01 | RF-07 | Cadastrar pessoa física com CPF válido | 201, corpo com o cliente, `status` ATIVO e cabeçalho `Location: /api/clientes/{id}` | Passou (auto + manual) |
| CT-CLI-02 | RF-07 | Cadastrar pessoa jurídica com CNPJ válido | 201 e cabeçalho `Location` | Passou (auto + manual) |
| CT-CLI-03 | RF-07 (complementar) | Cadastrar com documento já cadastrado | 409, `error` "Documento já cadastrado", `message` "Já existe um registro com esse dado" | Passou (auto + manual) |
| CT-CLI-04 | CA-04.1, RN-12 | Pessoa física com CPF inválido | 400, `errors` com `{field: "cpf", message: "CPF inválido"}` | Passou (auto + manual) |
| CT-CLI-05 | RN-12 | Pessoa jurídica com CPF no documento | 400, `errors` com `{field: "cnpj", message: "CNPJ inválido"}` | Passou (auto + manual) |
| CT-CLI-06 | RN-12 | Pessoa física com CNPJ no documento | 400, `errors` com o campo `cpf` | Passou (auto) |
| CT-CLI-07 | RN-12 | Documento, telefone e CEP com pontuação | 400, `errors` com `documento`, `telefone` e `cep` | Passou (auto + manual) |
| CT-CLI-08 | RN-12 | UF inexistente (ex.: `XX`) | 400, `errors` com `{field: "uf", message: "UF inválida"}` | Passou (auto + manual) |
| CT-CLI-09 | RF-07 | Corpo sem os campos obrigatórios (nome, tipo, documento, telefone, CEP) | 400, uma mensagem por campo em `errors` | Passou (auto + manual) |
| CT-CLI-10 | RF-07 | `tipo` com valor inexistente (ex.: `GERENTE`) | 400, `error` "Corpo da requisição inválido" | Passou (auto + manual) |
| CT-CLI-11 | RF-07 | Campos opcionais ausentes (e-mail, logradouro, número, complemento, bairro, cidade, UF) | 201, campos opcionais `null` | Passou (manual) |
| CT-CLI-12 | RF-07 | Campos acima do tamanho máximo (nome e logradouro 151, número 11, complemento, bairro e cidade 101) | 400, mensagem de tamanho em cada campo | Passou (auto) |
| CT-CLI-13 | RF-07 | E-mail em formato inválido | 400, `{field: "email", message: "E-mail inválido"}` | Passou (auto) |

### 2.2 Consulta (`GET /api/clientes` e `GET /api/clientes/{id}`)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-CLI-14 | RF-07 | Buscar cliente por id existente | 200, corpo com o cliente | Passou (auto + manual) |
| CT-CLI-15 | RF-07 | Buscar id inexistente | 404, `error` "Cliente não encontrado", `message` "Não encontrado" | Passou (auto + manual) |
| CT-CLI-16 | — | Id com tipo errado (`/api/clientes/abc`) | 400, `error` "Parâmetro inválido" | Passou (auto + manual) |
| CT-CLI-17 | RF-22 | Listar sem filtros | 200, formato `content` + `page`, 10 itens por página, ordenado por nome | Passou (auto + manual) |
| CT-CLI-18 | RF-22 | Filtro `tipo=PESSOA_JURIDICA` | Só clientes PJ | Passou (auto + manual) |
| CT-CLI-19 | RF-22 | Filtro `status=INATIVO` | Só clientes inativos | Passou (auto + manual) |
| CT-CLI-20 | RF-22 | `busca` por parte do nome, sem diferenciar maiúsculas (`ana`) | Clientes cujo nome contém o termo | Passou (auto + manual) |
| CT-CLI-21 | RF-22 | `busca` por documento com pontuação (`390.533`) | Cliente cujo documento contém os dígitos | Passou (auto + manual) |
| CT-CLI-22 | RF-22 | Filtros combinados (`busca` + `tipo` + `status`) | Só clientes que atendem a todos | Passou (auto) |
| CT-CLI-23 | RF-22 | Paginação e ordenação (`size=1&page=1&sort=id,desc`) | Página e ordem corretas, `totalPages` coerente | Passou (auto + manual) |
| CT-CLI-24 | RF-22 | `size` acima de 100 (ex.: `size=500`) | Página limitada a 100 itens | Passou (auto) |
| CT-CLI-25 | RF-22 | Filtro com enum inexistente (`tipo=GERENTE`) | 400, `errors` com `{field: "tipo", message: "Valor inválido"}` | Passou (auto + manual) |

### 2.3 Edição e inativação (`PUT /api/clientes/{id}`)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-CLI-26 | RF-07 | Editar dados do cliente | 200, corpo atualizado, `dataCriacao` inalterada | Passou (auto + manual) |
| CT-CLI-27 | RF-07, RN-15 | Inativar (enviar `status: INATIVO`) | 200, `status` INATIVO | Passou (auto + manual) |
| CT-CLI-28 | RF-07 | Reativar (enviar `status: ATIVO`) | 200, `status` ATIVO | Passou (auto) |
| CT-CLI-29 | RF-07 (complementar) | Editar usando documento de outro cliente | 409, "Documento já cadastrado" | Passou (auto + manual) |
| CT-CLI-30 | RF-07 | Editar mantendo o próprio documento | 200, sem acusar duplicidade | Passou (auto + manual) |
| CT-CLI-31 | RF-07 | Editar sem `status` | 400, `{field: "status", message: "O status é obrigatório"}` | Passou (auto + manual) |
| CT-CLI-32 | RF-07 | Editar id inexistente | 404, "Cliente não encontrado" | Passou (auto + manual) |
| CT-CLI-33 | RN-12 | Editar com CPF/CNPJ inválido para o tipo | 400, erro no campo `cpf` ou `cnpj` | Passou (auto) |

### 2.4 Exclusão (`DELETE /api/clientes/{id}`)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-CLI-34 | RN-15 | Excluir cliente sem vínculos | 204; depois, `GET` do mesmo id retorna 404 | Passou (auto + manual) |
| CT-CLI-35 | RN-15 | Excluir cliente com venda vinculada | 409, `error` "Cliente possui registros vinculados e não pode ser excluído. Inative o cliente", `message` "Registro vinculado a outras operações" | Parcial — passou (auto) com a falha de integridade simulada; teste real escrito e desativado (P-03) |
| CT-CLI-36 | RF-07 | Excluir id inexistente | 404, "Cliente não encontrado" | Passou (auto + manual) |

### 2.5 Permissões (RN-14, RNF-02)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-CLI-37 | RNF-02 | Qualquer rota sem token | 401 no formato `StandardError` | Parcial — 401 sem usuário autenticado passou (auto); teste com JWT escrito e desativado (P-01) |
| CT-CLI-38 | RN-14 | OPERADOR consulta, cadastra, edita e inativa | 200/201 | Parcial — passou (auto) com usuário simulado; teste com JWT escrito e desativado (P-01) |
| CT-CLI-39 | RN-14 | OPERADOR tenta excluir | 403 no formato `StandardError` | Parcial — 403 passou (auto) com usuário simulado; teste com JWT escrito e desativado (P-01) |
| CT-CLI-40 | RN-14 | ADMIN exclui | 204 | Parcial — passou (auto) com usuário simulado; teste com JWT escrito e desativado (P-01) |
| CT-CLI-43 | RNF-02 | Token inválido | 401 | Pendente — teste escrito e desativado (P-01) |
| CT-CLI-44 | RN-13 | Usuário inativado tenta usar token já emitido | 401 | Pendente — teste escrito e desativado (P-01) |

### 2.6 Banco de dados

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-CLI-45 | RF-07 (complementar) | Gravar documento duplicado direto no repository | `UNIQUE` do banco rejeita (`DataIntegrityViolationException`) | Passou (auto) |
| CT-CLI-46 | RF-07 | Gravar cliente sem informar status | `status` ATIVO e `dataCriacao` preenchida automaticamente | Passou (auto) |

### 2.7 Privacidade (RNF-10)

| ID | Origem | Cenário | Resultado esperado | Situação |
|---|---|---|---|---|
| CT-CLI-41 | RNF-10 | Conferir os dados coletados | Só os campos da modelagem (seção 6 do AGENTS.md), sem dado extra | Passou (revisão do código) |
| CT-CLI-42 | RNF-10 | Acesso aos dados de clientes | Só usuários autenticados (ADMIN e OPERADOR) | Parcial — coberto pelo CT-CLI-37; falta com JWT (P-01) |

---

## 3. Pendências

### 3.1 Bloqueadas por outras tarefas

Os testes destas pendências **já estão escritos**, com a funcionalidade pronta em mente, e ficam desativados com `@Disabled`. Quando a tarefa da qual dependem entrar na `develop`, basta **remover a linha `@Disabled`** da classe e rodar `./mvnw test`.

| # | Pendência | Depende de | Teste pronto (desativado) | Casos afetados |
|---|---|---|---|---|
| P-01 | O `@PreAuthorize("hasRole('ADMIN')")` do `delete` já foi verificado com usuário simulado e o `@EnableMethodSecurity` ligado só no teste. Falta verificar com JWT real: 401 sem token e com token inválido, 403 do OPERADOR ao excluir, 204 do ADMIN, OPERADOR consultando, cadastrando, editando e inativando, e usuário inativado sem acesso com token já emitido. | Tarefa "Implementar a Autenticação e Autorização" (arthurllucass), branch `feature/autenticacao` | `controller/ClienteSegurancaIntegrationTest` (6 testes) | CT-CLI-37 a 40, 42 a 44 |
| P-02 | Sem a autenticação, a API só pode ser testada manualmente com a segurança desligada na execução (seção 1). | Mesma tarefa | — | Todos os testes manuais |
| P-03 | A exclusão de cliente com vínculo (409) só foi testada com a falha de integridade simulada (service e controller). Falta testar com uma venda real ligada ao cliente. | Tarefa "Registro de vendas" (entidade `Venda`, tabela `vendas` com FK `cliente_id`) | `service/ClienteExclusaoComVendaIntegrationTest` (2 testes) | CT-CLI-35 |

**Como os testes desativados foram escritos:**

- `ClienteSegurancaIntegrationTest` segue o código da branch `feature/autenticacao` (lido em 02/12/2026): login em `POST /api/auth/login` com `email` e `senha`, token em `accessToken`, propriedade `api.security.token.secret` e mensagens do `ControllerExceptionHandler` ("Não autenticado" / "Faça login para acessar este recurso" no 401 e "Acesso negado" / "Seu perfil não tem permissão para esta operação" no 403). Se a autenticação mudar antes do merge, ajustar o teste.
- `ClienteExclusaoComVendaIntegrationTest` insere a venda por SQL na tabela `vendas` com as colunas da modelagem do AGENTS.md (`cliente_id`, `usuario_id`, `data_venda`, `valor_total`, `status`, `status_pagamento`). Se a tarefa de vendas criar colunas obrigatórias diferentes, ajustar o `INSERT`.
- Os dois rodam em transação desfeita ao final e usam apenas dados fictícios.

### 3.2 Testes que ainda faltam escrever

Nenhum. A P-05 (filtros da `ClienteSpecification` com banco) foi resolvida em 02/12/2026 com o `ClienteSpecificationTest`.

### 3.3 Pontos para o front-end e para o grupo

| # | Ponto | Impacto |
|---|---|---|
| P-08 | O erro de CPF/CNPJ inválido chega no campo `cpf` ou `cnpj`, e não `documento`. Decisão de 02/12/2026: **manter assim** (detalhes logo abaixo da tabela). | O front precisa mostrar essa mensagem no campo do documento. |
| P-09 | O `PUT` substitui o cadastro inteiro. Campo opcional não enviado fica `null`. | O formulário de edição deve reenviar todos os campos. |
| P-10 | Documento, telefone e CEP são aceitos **só com dígitos**. | O front deve tirar a máscara antes de enviar. |
| P-11 | O CNPJ aceito é só numérico (14 dígitos), conforme o `VARCHAR(14)` sem formatação do AGENTS.md. O CNPJ alfanumérico da Receita Federal não é aceito. | Decisão do grupo/PO, se for necessário aceitar. |
| P-12 | Os campos obrigatórios (nome, tipo, documento, telefone, CEP) e os tamanhos (nome e e-mail 150, logradouro 150, número 10, complemento 100, bairro 100, cidade 100) foram definidos a partir do formulário do `docs/DESIGN.md`, porque não há dicionário de dados no repositório. | Conferir com o dicionário de dados quando ele existir. |
| P-13 | O preenchimento de endereço pelo CEP (ViaCEP) e de dados pelo CNPJ (OpenCNPJ) não faz parte desta tarefa. | Tarefas "Integração com ViaCEP" e "Integração com OpenCNPJ". |
| P-14 | Os CHECKs do banco para clientes (ex.: UF válida, RN-12 "CHECK de UF") não fazem parte desta tarefa. | Tarefa "Script de CHECKs e DEFAULTs" (`database/01-constraints.sql`). |
| P-15 | Os identificadores `CT-CLI-XX` são provisórios. | Renumerar quando o `docs/testes.md` for criado. |

#### P-08 em detalhe: erro do documento em `cpf`/`cnpj`

**Por que é assim.** O AGENTS.md (seção 8) define que o CPF ou CNPJ do cliente é validado conforme o `tipo`, "nunca os dois no mesmo campo", e lista `@CPF` e `@CNPJ` entre as anotações de validação. Para cumprir as duas regras, o `CreateClienteDTO` e o `UpdateClienteDTO` têm dois métodos que devolvem o documento conforme o tipo:

```java
@CPF(message = "CPF inválido")
public String getCpf() {
    return tipo == ClientType.PESSOA_FISICA ? documento : null;
}

@CNPJ(message = "CNPJ inválido")
public String getCnpj() {
    return tipo == ClientType.PESSOA_JURIDICA ? documento : null;
}
```

O Bean Validation usa o nome do método para montar o nome do campo no erro. Por isso, o 400 de documento inválido vem assim:

```json
"errors": [ { "field": "cpf", "message": "CPF inválido" } ]
```

Os erros de **formato** do documento (vazio ou com pontuação) continuam no campo `documento`.

**O que o front-end deve fazer.** No formulário de clientes, tratar os campos `cpf` e `cnpj` do `errors` como erros do campo **documento**.

**Alternativas avaliadas e não adotadas** (exigiriam aprovação do PO, por desviarem do AGENTS.md):

| Alternativa | Vantagem | Por que não foi adotada |
|---|---|---|
| Anotação personalizada no nível da classe (ex.: `@DocumentoValido`) que devolve o erro em `documento` | O erro sai exatamente em `documento` | Exige uma pasta `validation/`, que não está na estrutura do AGENTS.md (seção 5), e um validador de CPF/CNPJ escrito à mão em vez de `@CPF` e `@CNPJ` |
| Grupos de validação do Hibernate Validator (`@GroupSequenceProvider`), com `@CPF` e `@CNPJ` no próprio campo `documento` | O erro sai em `documento`, usando as anotações prontas | As duas anotações ficam escritas no mesmo campo, contrariando a regra do AGENTS.md, e o recurso é mais difícil de entender |
| Trocar `cpf`/`cnpj` por `documento` no `ControllerExceptionHandler` | Nenhuma mudança nos DTOs | Quebraria os erros de outros módulos: o Usuário tem o campo `cpf` e o Fornecedor terá `cnpj` |

Se o PO decidir que o erro deve sair em `documento`, a primeira alternativa é a mais clara, desde que ele aprove a pasta nova.

As pendências P-04 (testes do controller), P-05 (filtros com banco), P-06 (cenários não executados) e P-07 (validação do `UpdateClienteDTO`) foram resolvidas em 02/12/2026 com o `ClienteControllerTest`, o `ClienteSpecificationTest` e o `UpdateClienteDTOValidationTest`.

---

## 4. Critério para considerar o CRUD aprovado

### Do lado do CRUD de clientes (concluído em 02/12/2026)

- [x] `./mvnw test` passando sem falhas (75 testes: 67 passaram, 8 desativados por dependência).
- [x] Todos os casos das seções 2.1 a 2.4, 2.6 e 2.7 com situação **Passou**, exceto os que dependem de outras tarefas.
- [x] Filtros da `ClienteSpecification` testados no banco (CT-CLI-18 a 23).
- [x] Testes das dependências escritos e desativados (P-01 e P-03).
- [x] `./mvnw spotless:check` sem pendências de formatação.
- [ ] Pontos P-08 a P-12 comunicados ao responsável pelo front-end e ao grupo.

### Quando as dependências entrarem na `develop`

- [ ] Autenticação: remover o `@Disabled` do `ClienteSegurancaIntegrationTest` e passar CT-CLI-37 a 40 e 42 a 44.
- [ ] Vendas: remover o `@Disabled` do `ClienteExclusaoComVendaIntegrationTest` e passar o CT-CLI-35.
- [ ] Repetir os testes manuais da seção 2 com token, sem desligar a segurança.
