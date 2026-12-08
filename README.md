<div align="center">

# 🛒 Comércio Ágil

**ERP web para a gestão de uma loja de informática que vende produtos e presta serviços.**

Vendas, estoque, clientes, fornecedores, despesas, relatórios e alertas inteligentes em um só lugar.

![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F?logo=springboot&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-22-DD0031?logo=angular&logoColor=white)
![TypeScript](https://img.shields.io/badge/TypeScript-6.0-3178C6?logo=typescript&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4169E1?logo=postgresql&logoColor=white)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-7952B3?logo=bootstrap&logoColor=white)

Projeto Integrador 2026-2 · Engenharia de Software (4º período) · Faculdade SENAI FATESG

</div>

---

## 📌 Sobre o projeto

O **Comércio Ágil** é um sistema de uso interno para uma microempresa de varejo de informática e acessórios (computadores, notebooks, periféricos e hardware) que também presta serviços de manutenção, montagem e formatação.

Ele substitui planilhas e anotações por um fluxo único: o funcionário registra a venda, o estoque baixa na mesma transação, o pagamento fica rastreado e o administrador acompanha faturamento, produtos mais vendidos, curva ABC e alertas de reposição.

O sistema é usado só por funcionários, com dois perfis:

| Perfil | O que faz |
|---|---|
| **Administrador** | Tudo, incluindo usuários, despesas, cancelamento de vendas, exclusões, relatórios e alertas |
| **Operador** | Atendimento: vendas, cadastros, movimentações de estoque e consultas |

## 🧩 Funcionalidades

- **Vendas** de produtos e serviços no mesmo pedido, com subtotal e total calculados no servidor, baixa de estoque na mesma transação e controle da situação do pagamento (pago ou pendente).
- **Estoque** com visão geral, entradas e saídas registradas com responsável e fornecedor, bloqueio de saldo negativo e indicação de produtos abaixo do mínimo.
- **Cadastros** de categorias, produtos, serviços, clientes (pessoa física e jurídica) e fornecedores, com inativação e exclusão protegida quando há vínculos.
- **Preenchimento automático** de endereço pelo CEP ([ViaCEP](https://viacep.com.br)) e de dados da empresa pelo CNPJ ([OpenCNPJ](https://opencnpj.org)), chamados pelo back-end e sempre editáveis.
- **Despesas** por categoria, com controle de pagamento.
- **Relatórios** de faturamento por dia ou mês, produtos mais vendidos e **curva ABC**, com gráficos.
- **Alertas e recomendações** de reposição de estoque, gerados por stored procedure no banco, com contador de não lidos no menu.
- **Segurança** com JWT, refresh token rotacionado e guardado em hash, senhas com BCrypt e permissões por perfil validadas no back-end.

## 🖥️ Telas

![Lista de vendas](docs/img/02-vendas.png)

| | |
|---|---|
| ![Nova venda](docs/img/04-nova-venda.png) | ![Detalhe da venda](docs/img/03-venda-detalhe.png) |
| **Nova venda:** catálogo de produtos e serviços com resumo em tempo real | **Detalhe da venda:** itens, cliente e linha do tempo da operação |
| ![Relatório de faturamento](docs/img/06-relatorio-faturamento.png) | ![Curva ABC](docs/img/07-curva-abc.png) |
| **Faturamento:** indicadores e gráfico por mês | **Curva ABC:** classificação dos produtos pela árvore AVL |
| ![Alertas](docs/img/08-alertas.png) | ![Estoque](docs/img/05-estoque.png) |
| **Alertas:** reposição gerada pelo banco, com justificativa | **Estoque:** indicadores, produtos em estoque baixo ou sem estoque e atalhos para entrada e saída |
| ![Clientes](docs/img/09-clientes.png) | ![Login](docs/img/01-login.png) |
| **Clientes:** pessoa física e jurídica, com busca e filtros | **Login:** acesso com JWT e opção de lembrar o login |

## 🛠️ Tecnologias

### Back-end

| Tecnologia | Uso |
|---|---|
| **Java 25** | Linguagem da API |
| **Spring Boot 4.2** | Web MVC, Data JPA (Hibernate), Validation, Security e RestClient |
| **Spring Security + JWT** (`java-jwt` 4.4) | Autenticação stateless, refresh token rotacionado e autorização por perfil |
| **BCrypt** | Hash de senhas |
| **MapStruct 1.6** | Mapeamento entre entidades e DTOs |
| **PostgreSQL 18** | Banco relacional com constraints, functions, procedures, triggers e views |
| **Datafaker 2.7** | Geração de dados fictícios para desenvolvimento |
| **Maven + Spotless** | Build e padronização do código (palantir-java-format) |

### Front-end

| Tecnologia | Uso |
|---|---|
| **Angular 22** | SPA com componentes standalone, Signals e lazy loading |
| **TypeScript 6** | Linguagem do front-end |
| **Bootstrap 5.3 (SCSS)** | Base do layout, personalizada com tema próprio |

### Integrações

| Serviço | Uso |
|---|---|
| **ViaCEP** | Preenchimento do endereço pelo CEP |
| **OpenCNPJ** | Consulta dos dados de empresas pelo CNPJ |

## 🧱 Arquitetura

```mermaid
flowchart LR
    U([Funcionário]) --> W["Angular 22<br/>(porta 4200)"]
    W -- "/api · JWT" --> A["Spring Boot 4.2<br/>(porta 8080)"]
    A -- "JPA / Hibernate" --> D[("PostgreSQL 18<br/>(porta 5432)")]
    A -- "RestClient" --> V[ViaCEP]
    A -- "RestClient" --> C[OpenCNPJ]
```

O back-end segue camadas bem definidas: **Controller → Service → Repository → Banco**. As regras de negócio ficam nos services; o banco garante a integridade final com CHECKs, chaves, triggers e procedures.

| Camada | Destaques |
|---|---|
| **Back-end** | API REST stateless com autenticação JWT e refresh token rotacionado, autorização por perfil com Spring Security, regras de negócio transacionais, consultas dinâmicas com JPA Specification, paginação, mapeamento com MapStruct e tratamento global de exceções |
| **Front-end** | SPA com componentes standalone e Signals, rotas com lazy loading, interceptor HTTP com renovação automática do token, guards por perfil e formulários reativos com validação de CPF e CNPJ |
| **Banco** | Constraints, functions, stored procedure de alertas, triggers de validação de categoria, views para os relatórios e usuário da aplicação com permissões mínimas |

## 🌳 Estrutura de dados: árvore AVL na curva ABC

A curva ABC usa uma **árvore AVL própria** (`datastructure/ArvoreAvlCurvaAbc`), que recebe do banco o valor vendido de cada produto. Ela mantém os produtos ordenados pelo valor vendido, com inserção, busca e remoção em O(log n). O percurso em ordem entrega a lista já classificada e o valor acumulado de cada produto define a faixa A, B ou C.

## 🗂️ Modelo de dados

São 12 entidades: Usuário, Categoria, Produto, Serviço, Cliente, Fornecedor, Venda, Item da venda, Despesa, Movimentação de estoque, Alerta e Refresh token.

<details>
<summary>Ver o diagrama de classes</summary>

![Diagrama de classes](docs/uml/diagrama_de_classes_UML_V2.png)

</details>

## 🚀 Como rodar

Pré-requisitos: **JDK 25**, **Node.js LTS**, **Angular CLI 22** e **PostgreSQL 18**. O passo a passo completo, para Linux e Windows, está no [SETUP.md](SETUP.md).

**1. Criar o banco**

```bash
sudo -u postgres createdb comercioagil
```

**2. Subir a API** (na primeira execução, o Hibernate cria as tabelas)

```bash
export JWT_SECRET=$(openssl rand -base64 48)
cd comercioagil-api
./mvnw spring-boot:run
```

**3. Criar os objetos do banco** (em outro terminal, na raiz do projeto, com a API já iniciada)

```bash
psql -h localhost -U postgres -d comercioagil -f database/01-constraints.sql
psql -h localhost -U postgres -d comercioagil -f database/02-functions.sql
psql -h localhost -U postgres -d comercioagil -f database/03-procedures.sql
psql -h localhost -U postgres -d comercioagil -f database/04-triggers.sql
psql -h localhost -U postgres -d comercioagil -f database/05-views.sql
psql -h localhost -U postgres -d comercioagil -v app_senha='<senha do usuário da API>' -f database/06-usuarios-permissoes.sql
```

**4. Subir o front-end**

```bash
cd comercioagil-web
npm install
npm start
```

Acesse **http://localhost:4200**.

> 💡 Para popular o banco com dados fictícios, depois do passo 3, pare a API e suba de novo com o perfil `dev`:
>
> ```bash
> export SEED_ADMIN_PASSWORD='<senha do admin>' SEED_OPERADOR_PASSWORD='<senha do operador>'
> ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
> ```
>
> Use senhas com 8 a 72 caracteres, letra maiúscula, letra minúscula, número e caractere especial. Depois, entre com `admin@comercioagil.test` ou `operador@comercioagil.test`.

## 📁 Estrutura do repositório

```
comercioagil/
├── comercioagil-api/   API REST (Java 25 + Spring Boot)
├── comercioagil-web/   Front-end (Angular 22 + Bootstrap)
├── database/           Scripts SQL executados direto no banco
├── docs/               Requisitos, design system, ADRs e diagramas UML
├── SETUP.md            Instalação do ambiente
└── AGENTS.md           Padrões do projeto para a equipe e ferramentas de IA
```

## 📚 Documentação

| Documento | Conteúdo |
|---|---|
| [Requisitos](docs/requisitos.md) | Requisitos funcionais e não funcionais, regras de negócio, histórias de usuário e critérios de aceitação |
| [Design system](docs/DESIGN.md) | Cores, tipografia, componentes e telas |
| [ADRs](docs/adr) | Decisões de arquitetura e de padrões técnicos |
| [UML](docs/uml) | Diagramas do sistema |

## 👥 Equipe

| Integrante | GitHub |
|---|---|
| **Arthur Lucas** | [@arthurllucass](https://github.com/arthurllucass) |
| **Augusto Alencar** | [@WarBlack258](https://github.com/WarBlack258) |
| **Artur Akira** | [@Akira-ggg](https://github.com/Akira-ggg) |
