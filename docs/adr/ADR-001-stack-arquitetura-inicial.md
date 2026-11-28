# ADR-001 — Definição da stack e da arquitetura inicial

- **Projeto:** Comércio Ágil — Projeto Integrador II
- **Data da decisão:** 25/11/2026
- **Status:** Aceito, com ressalva sobre a adoção do ORM (na data da reunião)
- **Participantes:** Arthur Lucas, Artur Akira, Augusto Alencar, Fabrício Oliveira e Welder Arantes

## Contexto

O projeto consiste em um sistema de gestão interna para um comércio de informática, abrangendo produtos de hardware, periféricos, acessórios e serviços técnicos, como montagem, formatação e limpeza. A equipe precisa entregar uma aplicação integrada em prazo acadêmico limitado, atendendo aos requisitos das disciplinas e evitando os problemas de integração e divergência de código observados no projeto anterior.

A equipe discutiu a adoção de frameworks para reduzir o trabalho repetitivo, especialmente na persistência de dados e na construção das interfaces. Entretanto, surgiu a preocupação de que o uso de ORM pudesse divergir da abordagem ensinada na disciplina de banco de dados.

## Decisão

### 1. Escopo e controle de acesso

O Comércio Ágil será um sistema gerencial de uso interno, e não um e-commerce. Clientes serão cadastrados para fins de gestão e registro de vendas, sem acesso próprio à plataforma.

Serão utilizados dois perfis de acesso: administrador e operador. Ambos deverão se autenticar. O gerenciamento administrativo de usuários será reservado ao administrador, enquanto o operador terá permissões restritas. O controle de acesso deverá ser aplicado no backend, não apenas na interface.

### 2. Stack tecnológica

| Componente | Tecnologia definida |
| --- | --- |
| Backend | Java 25 e Spring Boot |
| Frontend | Angular |
| Estilização | Bootstrap, HTML e CSS |
| Banco de dados | PostgreSQL |
| Persistência | Spring Data JPA, condicionada à autorização docente |
| Segurança | Spring Security e autenticação por token |
| Validação | Bean Validation, com validações declarativas como `@NotBlank`, `@Email` e padrões regex |
| Versionamento e gestão | Git e GitHub |

A versão 24 do Node.js foi indicada na abertura da reunião como referência para o ambiente de desenvolvimento, com menção à versão 22 como mínimo. A compatibilidade exata com a versão do Angular deverá ser verificada.

### 3. Arquitetura do backend

Será utilizada uma API HTTP organizada em camadas:

- `Entity` (ou `Model`): representação do domínio e mapeamento de persistência.
- `Repository`: acesso ao banco de dados.
- `Service`: regras de negócio e coordenação das operações.
- `Controller`: recebimento das requisições HTTP e retorno das respostas.

Fluxo conceitual: `Angular → Controller → Service → Repository → PostgreSQL`.

A proposta de persistência utiliza interfaces do Spring Data JPA para operações CRUD e consultas derivadas de nomes de métodos. Triggers, views e demais recursos SQL exigidos pela disciplina continuam fazendo parte do escopo.

### 4. Modelagem e documentação

A documentação de requisitos e o modelo de dados serão revisados antes do início da implementação. O levantamento inicial apresentado por Artur Akira contém onze entidades candidatas: Perfil, Usuário, Cliente, Fornecedor, Categoria, Produto, Venda, Movimentação, Estoque, Despesa e Ordem de Serviço. A lista não representa uma modelagem definitiva.

### 5. Versionamento e organização

O repositório adotará `main` para versões finais e `develop` para integração do desenvolvimento. O GitHub será utilizado para organizar tarefas, responsáveis, prazos e acompanhamento de atividades pendentes, em andamento e concluídas. A distribuição definitiva das tarefas será realizada no encontro seguinte.

## Alternativas consideradas

| Alternativa | Avaliação |
| --- | --- |
| JDBC e SQL manual | Alternativa de contingência caso o professor não autorize ORM; exige mais código de persistência e gerenciamento explícito de recursos. |
| Spring Data JPA | Preferido por reduzir código repetitivo e facilitar CRUD e mapeamentos; depende de autorização docente. |
| E-commerce aberto ao público | Não adotado, pois o escopo definido é a gestão interna. |
| Estilização manual sem Bootstrap | Não priorizada, por demandar mais esforço de construção e padronização visual. |

## Consequências

### Positivas

- Redução do trabalho repetitivo e maior potencial de reutilização de código.
- Separação das responsabilidades entre interface, regras de negócio e persistência.
- Escopo mais delimitado e controle de acesso coerente com a operação interna.
- Melhor organização do desenvolvimento colaborativo.

### Negativas e riscos

- Curva de aprendizado dos frameworks para os integrantes.
- Dependência da autorização acadêmica para o ORM e necessidade de demonstrar conhecimento de SQL.
- Possibilidade de retrabalho na modelagem após a revisão dos requisitos.
- Necessidade de manter documentação e código sincronizados durante a evolução do projeto.

## Pendências na data da reunião

- Arthur Lucas consultará o professor sobre a autorização do ORM; se não permitido, será adotada persistência manual.
- Revisar as onze entidades candidatas, seus relacionamentos e a nomenclatura de chaves primárias e estrangeiras.
- Detalhar a matriz de permissões, regras de exclusão e eventual adoção de soft delete, que foi discutido, mas não aprovado como obrigatório.
- Definir responsáveis e prazos no board do GitHub.

## Referências e continuidade

- Transcrição da reunião de 25/11/2026, iniciada às 20:08 BRT: stack (00:00:00–00:16:16), ORM (00:25:54–00:31:40), segurança e escopo (00:34:17–00:52:13), modelagem e organização (01:06:21–01:29:52).
- [ADR-002](ADR-002-modelagem-padroes-tecnicos.md): detalhamento e consolidação das decisões na reunião de 26/11/2026, incluindo o retorno relatado do professor sobre ORM.
