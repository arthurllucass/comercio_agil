# ADR-002 — Modelagem de domínio e padronização técnica

- **Projeto:** Comércio Ágil — Projeto Integrador II
- **Data da decisão:** 26/11/2026
- **Status:** Aceito para a estrutura inicial, com pontos de implementação em aberto
- **Participantes:** Arthur Lucas, Artur Akira, Augusto Alencar, Fabrício Oliveira e Welder Arantes
- **Relacionado:** [ADR-001 — Definição da stack e da arquitetura inicial](ADR-001-stack-arquitetura-inicial.md)

## Contexto

Após a definição inicial da stack, do escopo gerencial e da arquitetura em camadas, a equipe reuniu-se para revisar a modelagem de domínio, estabelecer padrões de segurança e comunicação da API e organizar o desenvolvimento colaborativo.

Arthur Lucas apresentou um diagrama de entidades para validação do grupo. A equipe concordou em utilizá-lo como base evolutiva, preservando os requisitos acadêmicos e evitando funcionalidades adicionais que comprometam o prazo de entrega.

Na reunião, Arthur Lucas relatou que o professor autorizou a abordagem com ORM desde que os requisitos do documento sejam contemplados. Esse relato resolve a ressalva registrada no ADR-001, mantendo a condição acadêmica. A mensagem original do professor não integra as fontes analisadas.

## Decisão

### 1. Modelagem de domínio

Adotar a estrutura inicial apresentada na reunião, com os seguintes elementos explicitamente descritos:

| Entidade | Atributos e responsabilidades discutidos |
| --- | --- |
| Usuário | ID, nome, CPF de 11 dígitos numéricos, e-mail, senha armazenada como hash, papel, status e data de criação. |
| Cliente | ID, nome, documento (CPF ou CNPJ), tipo de cliente, e-mail, telefone, CEP, status e data de criação. |
| Fornecedor | ID, razão social, CNPJ, e-mail, telefone, CEP, status e data de criação. |
| Venda | ID, cliente, usuário responsável, lista de itens de venda, data, valor total, status da venda e status do pagamento. |
| Item de venda | ID, venda associada, produto ou serviço, quantidade, preço unitário e subtotal. |
| Serviço | Nome, descrição, preço, categoria, status e data de criação. |
| Produto | ID relacional, UUID como código de identificação, nome, descrição, preço, quantidade em estoque e estoque mínimo. |
| Categoria | Nome, descrição, tipo, status e data de criação. |
| Movimentação de estoque | Produto, fornecedor, usuário responsável, tipo de movimentação, quantidade e data. |

O domínio também contempla despesas, mencionadas na definição das categorias. Seus atributos não foram detalhados nessa apresentação oral; devem ser confirmados no dicionário de dados. A tabela acima não pretende substituir o diagrama apresentado na reunião, que não foi anexado às transcrições.

Regras de modelagem acordadas ou apresentadas como base:

- O usuário terá papel de administrador ou operador, representado por enum.
- O status ativo/inativo será representado por um enum reutilizável.
- Clientes poderão ser pessoas físicas ou jurídicas, diferenciadas por tipo e documento.
- Categorias serão classificadas em produto, serviço ou despesa.
- Uma venda conterá uma lista de itens, permitindo registrar produtos ou serviços e suas quantidades. O subtotal corresponde à quantidade multiplicada pelo preço unitário; o total da venda corresponde à soma dos subtotais.
- O status da venda (concluída ou cancelada) será separado do status de pagamento (pendente ou pago).
- Entradas e saídas de estoque serão registradas em movimentações.

### 2. Segurança e autenticação

Utilizar Spring Security e JWT para autenticação e autorização, com filtros para validação de tokens e controle de acesso conforme o papel do usuário.

As senhas serão armazenadas exclusivamente como hashes BCrypt, sem armazenamento em texto puro ou uso de criptografia reversível para esse fim. A autenticação deverá verificar a senha fornecida contra o hash armazenado.

Foram apresentados exemplos de login, logout, registro e renovação de token, mas as permissões específicas dessas rotas e o ciclo de vida dos tokens não foram consolidados. A implementação de segurança ficará sob responsabilidade de Arthur Lucas.

### 3. API, arquitetura em camadas e DTOs

Manter a arquitetura `Controller → Service → Repository`, com entidades representando o domínio e persistência via Spring Data JPA.

Adotar DTOs para controlar os dados recebidos e retornados pela API, evitando exposição direta de entidades e de informações confidenciais. Os exemplos apresentados incluem `UserResponse` e `UpdateUserDto`; a atualização de usuário exemplificada aceita apenas nome e e-mail, sem permitir alteração indevida de papel ou datas por esse fluxo.

Implementar paginação nas consultas GET que retornam coleções, evitando a transferência integral de grandes volumes de registros. Foi demonstrado um exemplo com tamanho padrão de 15 registros por página; o valor definitivo e os limites deverão ser confirmados. Consultas por identificador único não exigem paginação.

### 4. Integração de endereços

Utilizar a API ViaCEP para preencher automaticamente os dados de endereço de clientes e fornecedores a partir do CEP. Na ausência de internet ou de resposta da API, permitir o preenchimento manual. A consulta complementar de dados cadastrais por CNPJ foi sugerida, mas não definida como obrigatória.

### 5. Persistência e convenções de banco de dados

- Utilizar PostgreSQL e Spring Data JPA, respeitando os requisitos acadêmicos.
- Utilizar `Long` em Java e `BIGINT` no banco para o identificador de usuário, conforme a modelagem apresentada.
- Nomear chaves primárias como `id` e chaves estrangeiras como `<tabela>_id`, por exemplo `cliente_id`.
- Manter no produto um ID relacional e um UUID distinto para identificação comercial. Ao final da discussão, definiu-se a geração do UUID pelo PostgreSQL.
- Não adotar ferramentas de migração como Flyway nesta etapa, para reduzir a complexidade.
- Implementar triggers e views diretamente no PostgreSQL, conforme as exigências acadêmicas.

O tipo monetário foi discutido entre `BigDecimal` (recomendado na reunião) e `double` (admitido na discussão), sem uma decisão exclusiva registrada.

### 6. Frontend

Utilizar Angular e Bootstrap para a construção das telas. Um design system será elaborado por Arthur Lucas e submetido à aprovação da equipe, permitindo a divisão das telas sem perda de consistência visual.

### 7. Fluxo de versionamento

Adotar um fluxo simplificado baseado em Git Flow:

1. Atualizar a branch `develop` antes de começar uma tarefa.
2. Criar uma branch específica a partir de `develop`, identificando a funcionalidade ou tarefa.
3. Desenvolver e realizar commits na própria branch, com mensagens descritivas em letras minúsculas.
4. Enviar as alterações e abrir um pull request para `develop`.
5. Submeter as alterações à revisão de Arthur Lucas e corrigir eventuais problemas antes da integração.
6. Integrar a versão final de `develop` em `main` quando o projeto estiver concluído.

Foram propostos scripts de verificação antes dos commits para conferir formatação e padrões de código. A ferramenta e as regras exatas ainda precisam ser configuradas.

## Alternativas consideradas

| Alternativa | Avaliação |
| --- | --- |
| Cadastro apenas de pessoas físicas | Não adotado como base; a inclusão de pessoas jurídicas preserva o escopo discutido e permite filtros por tipo. |
| Criptografia reversível de senhas | Rejeitada em favor do hash BCrypt. |
| Retorno direto de entidades | Não adotado devido ao risco de expor atributos confidenciais e à falta de controle sobre os contratos da API. |
| Consultas de coleções sem paginação | Rejeitadas por gerar tráfego e processamento desnecessários. |
| Flyway para migrations | Dispensado nesta etapa por ampliar a complexidade e exigir tempo adicional de aprendizado. |
| Digitação exclusivamente manual de endereços | Mantida como contingência à integração ViaCEP. |
| Trabalho diretamente em branches compartilhadas ou troca de arquivos ZIP | Não adotado devido aos problemas de integração do projeto anterior. |

## Consequências

### Positivas

- Modelo de domínio compartilhado para orientar a implementação das funcionalidades.
- Melhor proteção das credenciais e controle dos dados trafegados pela API.
- Consultas de coleções mais eficientes e previsíveis.
- Menor esforço de cadastro de endereços quando a integração estiver disponível.
- Maior consistência visual e rastreabilidade das alterações de código.

### Negativas e riscos

- DTOs, filtros de segurança e paginação aumentam o esforço inicial de implementação.
- ViaCEP depende de serviço externo e conectividade; exige tratamento de indisponibilidade.
- Ausência de ferramenta de migrations aumenta a necessidade de coordenação manual das alterações no banco.
- Git Flow e revisão por pull request exigem disciplina da equipe e não eliminam conflitos de integração.
- A ampliação do escopo pode comprometer o prazo acadêmico.

## Pendências e encaminhamentos

- Atualizar o dicionário de dados e confirmar o modelo relacional definitivo, especialmente despesas, cardinalidades e restrições dos itens de venda.
- Consolidar o tipo monetário, o tamanho padrão e os limites de paginação.
- Definir algoritmo de assinatura JWT, expiração, renovação, revogação e permissões das rotas de autenticação.
- Confirmar a matriz completa de permissões e a estratégia de inativação/exclusão.
- Elaborar o design system e submetê-lo à validação do grupo.
- Configurar branches, regras de revisão e scripts de verificação de código.
- Arthur Lucas ficará responsável pela segurança, criação do board, documentação técnica e parte das telas; a equipe compartilhará a implementação das demais funcionalidades conforme as tarefas atribuídas.
- Elaborar um arquivo Markdown de contexto para orientar o uso de ferramentas de IA durante o desenvolvimento.

## Referências

- Transcrição da reunião de 26/11/2026, iniciada às 20:02 BRT: entidades e segurança (00:03:59–00:51:05), paginação e DTOs (00:52:01–01:00:43), autorização docente relatada (01:01:46), frontend e banco (01:06:47–01:10:44), Git Flow (01:12:56–01:19:20).
- [ADR-001 — Definição da stack e da arquitetura inicial](ADR-001-stack-arquitetura-inicial.md).

> Nota de interpretação técnica: a transcrição contém explicações informais sobre BCrypt e JWT. Este registro preserva a decisão de utilizar essas tecnologias, sem tratar assinatura JWT como criptografia de conteúdo nem presumir que um hash de senha seja impossível de atacar. A limitação da paginação às consultas de coleções é uma interpretação técnica da decisão sobre métodos GET.
