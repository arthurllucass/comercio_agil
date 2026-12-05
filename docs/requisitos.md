# Especificação de Requisitos de Software (ERS) — Comércio Ágil

| Informação | Descrição |
| --- | --- |
| Projeto | Comércio Ágil — Sistema de Gestão Inteligente para Microempresas |
| Instituição | Faculdade SENAI FATESG — Engenharia de Software, 4º período |
| Projeto Integrador | 2026-2 |
| Versão | 0.1 — consolidação para revisão |
| Data | 28/11/2026 |
| Situação | Especificação em desenvolvimento; não comprova implementação |

## 1. Introdução

### 1.1 Propósito

Este documento especifica os requisitos funcionais e não funcionais, as regras de negócio, as histórias de usuário, os critérios de aceitação e as interfaces do Comércio Ágil. Destina-se aos integrantes do projeto, avaliadores e responsáveis pelo desenvolvimento e validação do sistema.

### 1.2 Convenções

| Prefixo | Artefato |
| --- | --- |
| RF | Requisito funcional |
| RNF | Requisito não funcional |
| RN | Regra de negócio |
| HU | História de usuário |
| CA | Critério de aceitação |
| UC | Caso de uso |
| T | Tela |
| CT | Caso de teste |
| REL | Relatório gerencial |

Prioridades: **Essencial** (necessário ao escopo básico), **Importante** (relevante para a solução) e **Desejável** (complementar). A prioridade não equivale ao estado de implementação. Os identificadores da documentação técnica foram preservados. Propostas e decisões pendentes estão explicitamente identificadas.

## 2. Descrição geral

### 2.1 Contexto e problema

A empresa fictícia Comércio Ágil atua no comércio varejista de informática e acessórios, oferecendo computadores, notebooks, periféricos e componentes de hardware, além de serviços de manutenção, montagem e formatação de computadores. Os controles dispersos em planilhas e anotações geram retrabalho, inconsistências de estoque e dificuldade para acompanhar o desempenho financeiro.

O sistema deverá centralizar a gestão comercial, financeira e de estoque, fornecendo informações gerenciais e recomendações justificadas a partir dos dados cadastrados. A solução será uma aplicação web de uso interno, e não uma loja virtual.

### 2.2 Escopo

Inclui autenticação, controle por perfil, cadastros de usuários, categorias, produtos, serviços, clientes e fornecedores, movimentações de estoque, vendas com itens, situações de pagamento, cancelamento, despesas, indicadores, consultas, relatórios e mecanismos inteligentes.

Serviços compõem um catálogo próprio. Peças utilizadas em atendimentos são registradas como itens de produto na mesma venda, com baixa de estoque na confirmação. Serviços não possuem estoque. Não há módulo independente de ordens de serviço nem de compras.

Fora do escopo: agendamento de serviços, e-commerce, emissão fiscal, gateways de pagamento, parcelamento, múltiplas empresas ou filiais, fluxo de caixa completo e IA generativa.

### 2.3 Usuários

| Perfil | Descrição |
| --- | --- |
| Administrador (ADMIN) | Administração de usuários, cadastros (inclusive exclusão), despesas, cancelamento de vendas e informações gerenciais. |
| Operador (OPERADOR) | Atendimento comercial; consulta, cadastro, edição e inativação de categorias, produtos, serviços, clientes e fornecedores; vendas e movimentações de estoque. |

A matriz de permissões detalhada encontra-se na seção 3.6; permissões ainda não acordadas não devem ser presumidas.

### 2.4 Ambiente operacional e restrições

Aplicação web com Angular, TypeScript, Bootstrap e SCSS; backend Java, Spring Boot, Spring Data JPA e Hibernate; PostgreSQL; autenticação Spring Security com JWT. Integrações ViaCEP e OpenCNPJ. Biblioteca Faker para dados sintéticos de seeders. Versões e configurações devem corresponder ao repositório real. A API usa prefixo `/api` e validação de entrada com Jakarta Bean Validation. O sistema deve ser executável localmente. O acesso às consultas externas depende da conectividade e disponibilidade dos serviços.

## 3. Requisitos

A base abaixo mantém os 23 RFs, 12 RNFs, 19 RNs, 12 HUs e 26 CAs da documentação técnica. As decisões posteriores e os refinamentos estão nas subseções complementares; não renumerar os requisitos originais sem aprovação.

### 3.1 Requisitos funcionais

| ID | Módulo | Requisito | Prioridade |
| --- | --- | --- | --- |
| RF-01 | Autenticação | O sistema deve autenticar usuários por e-mail e senha, bloqueando o acesso de usuários inativos. | Essencial |
| RF-02 | Controle de acesso | O sistema deve restringir as funcionalidades disponíveis conforme o perfil do usuário: administrador ou operador. | Essencial |
| RF-03 | Usuários | O sistema deve permitir ao administrador cadastrar, consultar, editar, inativar e excluir usuários, definindo o perfil de cada um. | Essencial |
| RF-04 | Categorias | O sistema deve permitir cadastrar, consultar, editar, inativar e excluir categorias dos tipos produto, serviço e despesa. | Essencial |
| RF-05 | Produtos | O sistema deve permitir cadastrar, consultar, editar, inativar e excluir produtos, com nome, descrição, preço, categoria, quantidade em estoque e estoque mínimo, validando os campos obrigatórios. A quantidade em estoque é informada no cadastro (zero quando omitida) e só pode ser editada diretamente enquanto o produto não tiver movimentações de estoque (RN-21). | Essencial |
| RF-06 | Serviços | O sistema deve permitir cadastrar, consultar, editar, inativar e excluir serviços, com nome, descrição, preço e categoria, validando os campos obrigatórios. | Essencial |
| RF-07 | Clientes | O sistema deve permitir cadastrar, consultar, editar, inativar e excluir clientes pessoa física ou jurídica, validando o CPF ou o CNPJ conforme o tipo. | Essencial |
| RF-08 | Fornecedores | O sistema deve permitir cadastrar, consultar, editar, inativar e excluir fornecedores, validando o CNPJ. | Essencial |
| RF-09 | Endereço | O sistema deve preencher automaticamente o endereço de clientes e fornecedores a partir do CEP informado. Os campos preenchidos continuam editáveis e, se a consulta não estiver disponível, o usuário preenche o endereço manualmente (RN-24). | Desejável |
| RF-10 | Estoque | O sistema deve registrar entradas e saídas de produtos físicos, identificando o fornecedor quando aplicável (opcional, em entradas e saídas), e atualizar a quantidade em estoque. | Essencial |
| RF-11 | Vendas | O sistema deve permitir registrar vendas para um cliente, contendo produtos e/ou serviços, com quantidade, preço unitário e subtotal de cada item, valor total e data. | Essencial |
| RF-12 | Pagamento da venda | O sistema deve registrar e permitir atualizar a situação de pagamento de cada venda: pendente ou pago. | Importante |
| RF-13 | Cancelamento de venda | O sistema deve permitir cancelar uma venda, alterando sua situação para cancelada e preservando o registro da operação e de seus itens. | Importante |
| RF-14 | Despesas | O sistema deve permitir registrar, consultar, editar e excluir despesas, com categoria, descrição, valor, data da despesa, situação de pagamento e data de pagamento. | Essencial |
| RF-15 | Painel gerencial | O sistema deve apresentar indicadores de faturamento por período, despesas registradas, produtos mais vendidos e itens abaixo do estoque mínimo. | Essencial |
| RF-16 | Alerta de reposição | O sistema deve gerar alerta de reposição quando a quantidade em estoque de um produto for menor ou igual ao seu estoque mínimo. | Essencial |
| RF-17 | Classificação ABC | O sistema deve classificar os produtos nas classes A, B e C pelo valor vendido em um período, apresentando os percentuais acumulados e os itens prioritários. | Essencial |
| RF-18 | Tendência de vendas | O sistema deve calcular a média móvel das vendas de cada produto para estimar a demanda de curto prazo e sinalizar produtos com risco de ruptura. | Importante |
| RF-19 | Despesas atípicas | O sistema deve sinalizar despesas cujo valor ultrapasse a média histórica das despesas da mesma categoria. | Importante |
| RF-20 | Justificativa das recomendações | O sistema deve exibir, em cada alerta ou recomendação, os dados de entrada, a regra ou fórmula aplicada e o resultado obtido. | Essencial |
| RF-21 | Gestão de alertas | O sistema deve listar os alertas ativos e permitir marcá-los como visualizados. | Importante |
| RF-22 | Consultas | O sistema deve permitir consultas com filtros sobre produtos, serviços, clientes, fornecedores, vendas, despesas e movimentações de estoque. | Essencial |
| RF-23 | Relatórios | O sistema deve disponibilizar pelo menos dois relatórios gerenciais baseados em consultas SQL. | Essencial |

#### Complemento aprovado de escopo — OpenCNPJ

| ID proposto | Módulo | Requisito | Prioridade |
| --- | --- | --- | --- |
| RF-24 | Consulta de CNPJ | O sistema deve consultar informações cadastrais de pessoas jurídicas pelo CNPJ, por meio do OpenCNPJ, para auxiliar no cadastro de clientes PJ e fornecedores. Os campos preenchidos continuam editáveis e, se a consulta não estiver disponível, o usuário preenche os dados manualmente (RN-24). | A definir |

A integração está definida; a numeração RF-24 e a prioridade são propostas para sincronização com o DOCX. Os campos preenchidos devem respeitar o modelo existente.

#### Complemento aprovado — troca e redefinição de senha

| ID | Módulo | Requisito | Prioridade |
| --- | --- | --- | --- |
| RF-25 | Troca de senha | O sistema deve permitir que o usuário autenticado altere a própria senha, informando a senha atual e uma nova senha que atenda à RN-20. | Importante |
| RF-26 | Redefinição de senha | O sistema deve permitir ao administrador redefinir a senha de outro usuário, sem informar a senha atual, com uma nova senha que atenda à RN-20, encerrando as sessões abertas desse usuário. | Importante |

### 3.2 Requisitos não funcionais

| ID | Atributo | Requisito | Critério de verificação |
| --- | --- | --- | --- |
| RNF-01 | Segurança | O sistema deve armazenar as senhas dos usuários somente como hash seguro com salt, nunca em texto puro. | Consultar a tabela usuarios e verificar que a coluna senha contém apenas hashes. |
| RNF-02 | Controle de acesso | O sistema deve validar o perfil do usuário no servidor a cada requisição, impedindo o acesso a funcionalidades não permitidas. | Executar requisições com o perfil operador a funcionalidades exclusivas do administrador e verificar a recusa. |
| RNF-03 | Integridade transacional | O sistema deve executar o registro de vendas e de movimentações de estoque em transações, desfazendo todas as alterações em caso de falha. | Simular uma venda com estoque insuficiente e verificar que nenhum dado foi gravado. |
| RNF-04 | Integridade no banco de dados | O banco de dados deve garantir as regras de integridade por meio de chaves primárias e estrangeiras, NOT NULL, UNIQUE, CHECK e triggers. | Inserir dados inválidos diretamente no banco e verificar que as restrições os rejeitam. |
| RNF-05 | Precisão monetária | O sistema deve representar valores monetários com precisão decimal de duas casas, sem uso de ponto flutuante. | Verificar os tipos NUMERIC(12,2) no banco e BigDecimal no código, e conferir o cálculo de totais. |
| RNF-06 | Usabilidade | O sistema deve apresentar interface web intuitiva, permitindo concluir as operações principais sem treinamento prévio. | Solicitar a um usuário que registre uma venda sem orientação e verificar se a conclui sem dificuldades impeditivas. |
| RNF-07 | Mensagens ao usuário | O sistema deve informar, com mensagens claras, o motivo de cada operação recusada por validação ou regra de negócio. | Provocar as rejeições previstas nos critérios de aceitação e verificar as mensagens exibidas. |
| RNF-08 | Compatibilidade | O sistema deve funcionar nas versões atuais dos navegadores Google Chrome, Mozilla Firefox e Microsoft Edge. | Executar o fluxo principal nos três navegadores. |
| RNF-09 | Desempenho | O sistema deve responder às operações principais e às consultas do painel em até 3 segundos com a base de demonstração. | Medir e registrar os tempos de resposta das operações principais. |
| RNF-10 | Privacidade | O sistema deve tratar os dados pessoais de clientes e usuários conforme os princípios da LGPD, coletando apenas os dados necessários e restringindo o acesso por perfil. | Verificar os dados coletados, suas finalidades e as restrições de acesso às informações pessoais. |
| RNF-11 | Confiabilidade e recuperação | O sistema deve permitir a realização de cópias de segurança do banco de dados e a recuperação das informações em caso de falhas. | Realizar um backup e restaurá-lo em ambiente controlado, conferindo os dados. |
| RNF-12 | Implantação | O sistema deve ser executável localmente, sem infraestrutura complexa, seguindo instruções documentadas. | Um integrante que não participou da configuração deve executar o sistema seguindo apenas o guia. |

### 3.3 Regras de negócio

| ID | Regra | Garantida em |
| --- | --- | --- |
| RN-01 | Todo produto deve possuir identificador único, descrição, preço não negativo e categoria do tipo PRODUTO. | UNIQUE (uuid), NOT NULL, CHECK (preco >= 0) e trigger de validação da categoria |
| RN-02 | Todo serviço deve possuir preço não negativo e categoria do tipo SERVICO. | CHECK (preco >= 0) e trigger de validação da categoria |
| RN-03 | Toda despesa deve possuir valor maior que zero e categoria do tipo DESPESA. | CHECK (valor > 0) e trigger de validação da categoria |
| RN-04 | Não podem existir duas categorias com o mesmo nome e o mesmo tipo. | UNIQUE (nome, tipo) |
| RN-05 | Uma venda deve possuir ao menos um item, e seu valor total deve corresponder à soma dos subtotais. | Validação transacional e trigger |
| RN-06 | Cada item de venda deve referenciar exclusivamente um produto ou um serviço. | CHECK XOR entre produto_id e servico_id |
| RN-07 | O subtotal do item é a quantidade multiplicada pelo preço unitário, que preserva o preço praticado no momento da venda. | CHECK (subtotal = quantidade * preco_unitario) e aplicação |
| RN-08 | O estoque de um produto nunca pode ficar negativo; vendas e saídas acima do saldo são bloqueadas com mensagem clara. | CHECK (quantidade_estoque >= 0) e validação transacional |
| RN-09 | A confirmação da venda e a baixa do estoque dos produtos devem ocorrer na mesma transação. | Transação no banco de dados |
| RN-10 | Entradas aumentam e saídas diminuem o estoque; a atualização do saldo e o registro da movimentação ocorrem na mesma transação. | Trigger ou procedure em transação |
| RN-11 | Serviços não possuem controle de estoque nem movimentações de estoque. | Modelagem: movimentacoes_estoque referencia somente produtos |
| RN-12 | Clientes pessoa física devem ter CPF válido; clientes pessoa jurídica e fornecedores, CNPJ válido; documentos e CEP são armazenados sem formatação e a UF deve ser válida. | Validação na aplicação e CHECK de UF |
| RN-13 | Usuários inativos não podem acessar o sistema. | Autenticação |
| RN-14 | Somente administradores gerenciam usuários, excluem registros, cancelam vendas, registram despesas e consultam informações gerenciais. | Controle de acesso por perfil |
| RN-15 | Registros referenciados por operações comerciais não podem ser excluídos; devem ser inativados. Registros sem vínculos podem ser excluídos. | Chaves estrangeiras sem exclusão em cascata, status ATIVO/INATIVO e recusa da exclusão (409) no service |
| RN-16 | Uma venda cancelada mantém seus dados e itens para preservar o histórico da operação. | Alteração de status, sem exclusão |
| RN-17 | Despesas pagas devem possuir data de pagamento; despesas pendentes devem ter data de pagamento nula. | CHECK entre status_pagamento e data_pagamento |
| RN-18 | Alertas e recomendações devem ser recalculados quando os dados relevantes mudarem; alertas cuja condição deixou de existir são inativados. | Trigger ou serviço de alertas |
| RN-19 | Senhas devem ser armazenadas somente como hash seguro. | Aplicação, antes da persistência |
| RN-20 | A senha do usuário deve ter entre 8 e 72 caracteres e conter ao menos uma letra maiúscula, uma letra minúscula, um número e um caractere especial. | Validação na aplicação (DTO de entrada) |
| RN-21 | A quantidade em estoque inicial do produto é informada no cadastro, ou zero quando omitida. Enquanto o produto não tiver movimentações de estoque, a quantidade pode ser corrigida na edição do produto; depois da primeira movimentação, inclusive as geradas por vendas, o saldo só é alterado por movimentações. | Validação no service (`BusinessException`, 400) |
| RN-22 | Produtos e serviços só podem ser vinculados a uma categoria ativa. O cadastro com categoria inativa e a edição que troca a categoria por uma inativa são recusados; produtos e serviços que já pertencem a uma categoria inativada continuam podendo ser editados. | Validação no service (`BusinessException`, 400) |
| RN-23 | Registros inativos (categorias, produtos, serviços, clientes e fornecedores) não podem ser usados em novas operações: cadastros que os referenciam, movimentações de estoque, vendas e despesas. Os registros inativos continuam disponíveis nas consultas e no histórico. A exceção é a da RN-22: produtos e serviços já ligados a uma categoria inativada continuam editáveis. | Validação no service (`BusinessException`, 400) |
| RN-24 | As consultas ao ViaCEP e ao OpenCNPJ apenas sugerem dados: todos os campos preenchidos pela consulta continuam editáveis antes de salvar. Se a consulta falhar (sem conexão, serviço fora do ar ou tempo esgotado), o sistema informa a indisponibilidade, mantém o formulário liberado e o usuário preenche os dados manualmente; o cadastro nunca depende da consulta. Nenhum dado é inventado quando a API não o retorna. | Frontend (campos editáveis) e backend (`ExternalServiceUnavailableException`, 503; validações do cadastro independem da origem dos dados) |

### 3.4 Histórias de usuário e critérios de aceitação

#### 3.4.1 Histórias de usuário

| ID | Como [perfil], quero [ação], para [benefício] | RF |
| --- | --- | --- |
| HU-01 | Como usuário (administrador ou operador), quero acessar o sistema com e-mail e senha, para utilizar com segurança as funcionalidades permitidas ao meu perfil. | RF-01, RF-02 |
| HU-02 | Como administrador, quero gerenciar os usuários e seus perfis, para controlar quem acessa o sistema e o que cada um pode fazer. | RF-03 |
| HU-03 | Como usuário (administrador ou operador), quero cadastrar e manter categorias, produtos e serviços, para manter o catálogo da empresa organizado. | RF-04, RF-05, RF-06 |
| HU-04 | Como usuário (administrador ou operador), quero cadastrar e atualizar clientes com o endereço preenchido pelo CEP, para agilizar o atendimento. | RF-07, RF-09 |
| HU-05 | Como usuário (administrador ou operador), quero cadastrar e manter fornecedores, para identificar a origem das mercadorias. | RF-08, RF-09 |
| HU-06 | Como operador, quero registrar entradas e saídas de produtos no estoque, para manter as quantidades atualizadas. | RF-10 |
| HU-07 | Como operador, quero registrar vendas com produtos e serviços, para atualizar o faturamento e dar baixa automática no estoque. | RF-11, RF-12 |
| HU-08 | Como administrador, quero cancelar uma venda preservando seu histórico, para corrigir operações sem perder a rastreabilidade. | RF-13 |
| HU-09 | Como administrador, quero registrar despesas e acompanhar seus pagamentos, para controlar os gastos da empresa. | RF-14 |
| HU-10 | Como administrador, quero visualizar o painel gerencial, para acompanhar faturamento, despesas, produtos mais vendidos e itens com estoque baixo. | RF-15 |
| HU-11 | Como administrador, quero receber alertas e recomendações justificadas, para agir antes de rupturas de estoque e de gastos fora do padrão. | RF-16, RF-17, RF-18, RF-19, RF-20, RF-21 |
| HU-12 | Como administrador, quero consultar dados com filtros e gerar relatórios gerenciais, para apoiar a tomada de decisão. | RF-22, RF-23 |
| HU-13 | Como usuário (administrador ou operador), quero alterar a minha senha, para manter o meu acesso seguro. | RF-25 |
| HU-14 | Como administrador, quero redefinir a senha de um usuário que a esqueceu, para que ele volte a acessar o sistema. | RF-26 |

#### 3.4.2 Critérios de aceitação existentes

| ID | HU | Dado | Quando | Então |
| --- | --- | --- | --- | --- |
| CA-01.1 | HU-01 | Que o usuário está ativo e possui credenciais válidas | Informar e-mail e senha corretos | O sistema concede o acesso e exibe as funcionalidades do seu perfil |
| CA-01.2 | HU-01 | Que o usuário informa uma senha incorreta | Tentar autenticar no sistema | O sistema bloqueia o acesso e exibe mensagem de credenciais inválidas |
| CA-01.3 | HU-01 | Que o usuário está inativo | Informar e-mail e senha corretos | O sistema bloqueia o acesso e informa que o usuário está inativo |
| CA-01.4 | HU-01 | Que um operador está autenticado | Tentar acessar o painel gerencial | O sistema nega o acesso à funcionalidade |
| CA-02.1 | HU-02 | Que o administrador informa os dados válidos de um novo usuário | Salvar o cadastro | O sistema cria o usuário com o perfil escolhido e armazena a senha como hash |
| CA-02.2 | HU-02 | Que o e-mail ou o CPF informado já está cadastrado | Salvar o cadastro | O sistema impede a operação e informa a duplicidade |
| CA-02.3 | HU-02 | Que o administrador informa uma senha que não atende à política de senhas | Salvar o cadastro | O sistema impede a operação e informa os requisitos da senha |
| CA-02.4 | HU-02 | Que um usuário não possui registros vinculados | O administrador exclui o usuário | O sistema remove o usuário |
| CA-02.5 | HU-02 | Que um usuário possui vendas, despesas ou movimentações registradas | O administrador tenta excluir o usuário | O sistema impede a exclusão e orienta a inativação do usuário |
| CA-03.1 | HU-03 | Que o administrador não informa o preço ou a categoria de um produto | Salvar o cadastro | O sistema impede a operação e destaca os campos obrigatórios |
| CA-03.2 | HU-03 | Que o administrador seleciona para um produto uma categoria do tipo SERVICO ou DESPESA | Salvar o cadastro | O sistema impede a operação e informa que a categoria é incompatível |
| CA-03.3 | HU-03 | Que um produto já foi utilizado em vendas | Solicitar a exclusão do produto | O sistema impede a exclusão e orienta a inativação do produto, preservando o histórico das vendas |
| CA-03.4 | HU-03 | Que um produto ainda não possui movimentações de estoque | O usuário corrige a quantidade em estoque na edição do produto | O sistema grava a nova quantidade |
| CA-03.5 | HU-03 | Que um produto já possui movimentações de estoque | O usuário altera a quantidade em estoque na edição do produto | O sistema impede a operação e informa que o saldo só pode ser alterado por movimentações |
| CA-03.6 | HU-03 | Que a categoria selecionada para o produto está inativa | Salvar o cadastro ou a edição que troca a categoria | O sistema impede a operação e informa que a categoria está inativa |
| CA-03.7 | HU-03 | Que a categoria selecionada para o serviço está inativa | Salvar o cadastro ou a edição que troca a categoria | O sistema impede a operação e informa que a categoria está inativa |
| CA-04.1 | HU-04 | Que o operador cadastra um cliente pessoa física com CPF inválido | Salvar o cadastro | O sistema impede a operação e informa que o documento é inválido |
| CA-04.2 | HU-04 | Que o operador informa um CEP válido | Sair do campo CEP | O sistema preenche logradouro, bairro, cidade e UF, que continuam editáveis |
| CA-04.3 | HU-04 | Que o serviço de consulta de CEP ou de CNPJ está indisponível ou sem conexão | Sair do campo CEP ou CNPJ | O sistema informa que a consulta está indisponível, mantém os campos editáveis e permite preencher e salvar o cadastro manualmente |
| CA-05.1 | HU-05 | Que o CNPJ informado já pertence a outro fornecedor | Salvar o cadastro | O sistema impede a operação e informa a duplicidade |
| CA-05.2 | HU-05 | Que o serviço de consulta de CEP ou de CNPJ está indisponível ou sem conexão | Sair do campo CEP ou CNPJ | O sistema informa que a consulta está indisponível, mantém os campos editáveis e permite preencher e salvar o cadastro manualmente |
| CA-06.1 | HU-06 | Que o operador registra a entrada de 10 unidades de um produto | Confirmar a movimentação | O estoque aumenta em 10 unidades e a movimentação é registrada com usuário e data |
| CA-06.2 | HU-06 | Que a quantidade de saída é maior que o saldo em estoque | Confirmar a movimentação | O sistema recusa a operação e informa saldo insuficiente |
| CA-06.3 | HU-06 | Que o produto ou o fornecedor informado está inativo | Confirmar a movimentação | O sistema recusa a operação e informa que o registro está inativo |
| CA-07.1 | HU-07 | Que as quantidades dos produtos são menores ou iguais ao estoque disponível | Finalizar a venda | O sistema registra a venda, calcula subtotais e total e baixa o estoque dos produtos, sem alterar estoque para serviços |
| CA-07.2 | HU-07 | Que a quantidade de um produto supera o saldo em estoque | Finalizar a venda | O sistema recusa a venda inteira, não grava nenhuma alteração e informa saldo insuficiente |
| CA-07.3 | HU-07 | Que a venda não possui itens | Finalizar a venda | O sistema impede a operação e solicita ao menos um item |
| CA-08.1 | HU-08 | Que existe uma venda concluída | O administrador cancela a venda | A situação passa a cancelada e a venda e seus itens continuam disponíveis para consulta |
| CA-09.1 | HU-09 | Que o administrador marca uma despesa como paga sem informar a data de pagamento | Salvar a despesa | O sistema impede a operação e solicita a data de pagamento |
| CA-09.2 | HU-09 | Que o valor da despesa é zero ou negativo | Salvar a despesa | O sistema impede a operação e informa que o valor deve ser maior que zero |
| CA-10.1 | HU-10 | Que o administrador seleciona um período | Abrir o painel gerencial | O sistema exibe faturamento, despesas, produtos mais vendidos e itens abaixo do estoque mínimo do período |
| CA-11.1 | HU-11 | Que uma venda reduz o estoque de um produto a um valor menor ou igual ao estoque mínimo | A venda é confirmada | O sistema gera um alerta de reposição com a quantidade atual, o estoque mínimo e a regra aplicada |
| CA-11.2 | HU-11 | Que um produto possui alerta de reposição ativo | Uma entrada eleva o estoque acima do mínimo | O sistema inativa o alerta de reposição |
| CA-11.3 | HU-11 | Que uma despesa supera a média histórica da sua categoria | A despesa é registrada | O sistema gera um alerta com o valor da despesa, a média da categoria e a regra aplicada |
| CA-12.1 | HU-12 | Que o administrador seleciona um período e os filtros desejados | Gerar um relatório gerencial | O sistema executa a consulta SQL e apresenta os dados consolidados e filtrados |
| CA-12.2 | HU-12 | Que não existem registros no período selecionado | Gerar um relatório gerencial | O sistema exibe o relatório vazio e informa a ausência de registros no período |
| CA-13.1 | HU-13 | Que o usuário informa a senha atual correta e uma nova senha válida | Salvar a nova senha | O sistema altera a senha e a armazena como hash |
| CA-13.2 | HU-13 | Que o usuário informa a senha atual incorreta | Salvar a nova senha | O sistema impede a operação e informa que a senha atual está incorreta |
| CA-13.3 | HU-13 | Que a nova senha não atende à política de senhas | Salvar a nova senha | O sistema impede a operação e informa os requisitos da senha |
| CA-14.1 | HU-14 | Que o administrador informa uma nova senha válida para outro usuário | Salvar a redefinição | O sistema altera a senha, armazena como hash e encerra as sessões abertas do usuário |
| CA-14.2 | HU-14 | Que o administrador tenta redefinir a própria senha por essa funcionalidade | Salvar a redefinição | O sistema impede a operação e orienta o uso da troca de senha informando a senha atual |
| CA-14.3 | HU-14 | Que um operador tenta redefinir a senha de outro usuário | Salvar a redefinição | O sistema nega o acesso à funcionalidade |

### 3.5 Painel gerencial e relatórios

O PI exige faturamento por período, despesas registradas, produtos mais vendidos e estoque abaixo do mínimo. Definições sugeridas para detalhamento da seção 3.5 da documentação:

| Indicador | Cálculo proposto |
|---|---|
| Faturamento por período | Soma de `venda.valor_total` de vendas CONCLUIDA pela `data_venda` |
| Despesas registradas | Soma de `despesa.valor` por `data_despesa` |
| Produtos mais vendidos | Soma de quantidades de itens de produto em vendas concluídas; excluir itens de serviço |
| Estoque baixo | Produtos ativos com saldo atual menor ou igual ao estoque mínimo |
| Vendas pagas/pendentes | Valor das vendas concluídas do período, segmentado por status_pagamento atual |
| Despesas pagas/pendentes | Valores segmentados pelo status_pagamento e critério de data explicitado |

Não contabilizar vendas canceladas como faturamento válido. O indicador de estoque é atual, não histórico por período. Venda não tem data de pagamento; não confundir vendas pagas do período com recebimentos efetivos na data de pagamento, nem chamar isso de fluxo de caixa completo. Não criar campos novos sem aprovação.

Pelo menos dois relatórios/consultas SQL com valor gerencial são obrigatórios. Propostas: REL-01 faturamento por período; REL-02 produtos mais vendidos/ABC ou estoque para reposição. O nome, filtros, colunas, SQL e critérios definitivos ainda devem ser documentados. Outras consultas de despesas e estoque podem ser disponibilizadas conforme escopo.

### 3.6 Matriz de permissões

O ADMIN gerencia usuários, exclui registros, cancela vendas, registra despesas e consulta informações gerenciais (RN-14). Os dois perfis consultam, cadastram, editam e inativam categorias, produtos, serviços, clientes e fornecedores; a exclusão desses cadastros é exclusiva do ADMIN. Os dois perfis registram vendas, consultam todas as vendas e atualizam a situação de pagamento; o cancelamento é exclusivo do ADMIN.

| Operação | ADMIN | OPERADOR |
|---|---|---|
| Autenticar-se | Sim | Sim |
| Alterar a própria senha | Sim | Sim |
| Redefinir a senha de outro usuário | Sim | Não |
| Gerenciar usuários | Sim | Não |
| Consultar, cadastrar, editar e inativar categorias, produtos, serviços, clientes e fornecedores | Sim | Sim |
| Excluir categorias, produtos, serviços, clientes e fornecedores | Sim | Não |
| Consultar estoque e registrar movimentações | Sim | Sim |
| Registrar e consultar todas as vendas | Sim | Sim |
| Atualizar pagamento de vendas | Sim | Sim |
| Cancelar vendas | Sim | Não |
| Registrar e gerenciar despesas | Sim | Não |
| Dashboard, relatórios e alertas gerenciais | Sim | Não, conforme escopo atual |
| Consultas operacionais e filtros | Sim | Conforme módulos permitidos |

A tela inicial do operador e o acesso a informações do próprio perfil ainda precisam ser definidos. Permissões devem ser coerentes em Spring Security, frontend, casos de uso, RN, HU e CA.

### 3.7 Requisitos de interfaces externas

| Interface | Tipo | Finalidade | Dados envolvidos |
| --- | --- | --- | --- |
| Angular | Interface de usuário | Operações administrativas em português brasileiro | Formulários, listagens, indicadores, filtros e mensagens |
| API REST Spring Boot | Software / comunicação | Comunicação entre frontend e backend por HTTP/HTTPS e JSON | DTOs, JWT, parâmetros, respostas e erros |
| PostgreSQL | Persistência | Armazenamento relacional e consultas gerenciais | Entidades, relacionamentos e transações |
| ViaCEP | API externa | Consulta de endereço pelo CEP | CEP, logradouro, bairro, cidade e UF |
| OpenCNPJ | API externa | Consulta cadastral de clientes PJ e fornecedores | CNPJ e dados cadastrais disponíveis compatíveis com o modelo |

Todos os endpoints de negócio e autenticação devem usar `/api/<caminho>`. Utilizar Jakarta Bean Validation (`spring-boot-starter-validation`, `@Valid`) nos DTOs de entrada; regras de negócio no service e restrições de integridade no banco. Não retornar senhas ou hashes. Preferir integrações externas pelo backend. Tratar entradas inválidas, ausência de resultados e falhas de integração. Os dados retornados pelo ViaCEP e pelo OpenCNPJ continuam editáveis, e em caso de indisponibilidade (503) o usuário preenche os dados manualmente, sem bloquear o cadastro (RN-24). O Faker é uma biblioteca interna de seeders, não uma interface externa.

### 3.8 Detalhamento das funcionalidades inteligentes

O PI exige implementação de pelo menos duas funcionalidades mensuráveis, com dados de entrada, regra/fórmula e resultado apresentados ao usuário; recalcular quando dados relevantes mudarem. Não exige IA generativa ou aprendizado de máquina.

**RF-16 — Alerta de reposição (essencial).** Condição `quantidadeEstoque <= estoqueMinimo`. Exibir produto, saldo, mínimo, condição aplicada e recomendação de reposição. Reavaliar após entradas, saídas, vendas e alteração do mínimo; inativar alerta se a condição deixar de existir (RN-18). Estratégia de deduplicação e alertas para produtos inativos a definir.

**RF-17 — Classificação ABC (essencial).** Para um período, agregar valor vendido por produto (`quantidade * precoUnitario` de itens de vendas concluídas), ordenar em ordem decrescente e calcular participação individual e acumulada. Exibir dados, classificação e justificativa. Proposta de faixas usuais: A até aproximadamente 80%, B até 95%, C restante; limites, tratamento do item que cruza um limite, desempates, período vazio e total zero precisam ser definidos antes de implementar. Não confundir classificação pelo valor com ranking por quantidade.

**RF-18 — Tendência de vendas (importante).** Média móvel por produto para estimar demanda e sinalizar risco de ruptura. Janela temporal, volume mínimo de dados, fórmula e condição de ruptura ainda não definidos.

**RF-19 — Despesas atípicas (importante).** Comparar despesa com média histórica da categoria. Período, limiar, amostra mínima e exclusão da própria despesa da média de referência precisam ser definidos.

Recomendação de prioridade: implementar RF-16 e RF-17 primeiro, pois satisfazem o mínimo. RF-18 e RF-19 continuam na especificação disponível e não foram formalmente retirados. Se não forem entregues, atualizar escopo, requisitos, HU, CA e documentação com aprovação do grupo. Não inventar algoritmos, regras de classificação ou resultados como se já tivessem sido validados.

**RF-20/RF-21 — Justificativa e gestão de alertas.** O modelo Alerta contém título, descrição/justificativa, tipo String, data de geração, visualizado e status, com Produto opcional. Não pressupor que todo relatório ABC precisa virar alerta persistido. Estratégia de persistência e tipos de alertas ainda a definir; não adicionar campos sem aprovação. `visualizado` é um estado global no modelo atual, não por usuário.

## 4. Casos de uso

A tabela abaixo é uma proposta de identificação e rastreabilidade para preencher a seção 4.5 do DOCX. Não substitui o diagrama UML nem define novas permissões.

| UC | Caso de uso | RF | HU |
| --- | --- | --- | --- |
| UC-01 | Autenticar usuário e autorizar acesso | RF-01, RF-02 | HU-01 |
| UC-02 | Gerenciar usuários | RF-03 | HU-02 |
| UC-03 | Gerenciar categorias | RF-04 | HU-03 |
| UC-04 | Gerenciar produtos | RF-05 | HU-03 |
| UC-05 | Gerenciar serviços | RF-06 | HU-03 |
| UC-06 | Gerenciar clientes | RF-07, RF-09 | HU-04 |
| UC-07 | Gerenciar fornecedores | RF-08, RF-09 | HU-05 |
| UC-08 | Registrar movimentação de estoque | RF-10 | HU-06 |
| UC-09 | Registrar venda | RF-11, RF-12 | HU-07 |
| UC-10 | Cancelar venda | RF-13 | HU-08 |
| UC-11 | Gerenciar despesas | RF-14 | HU-09 |
| UC-12 | Consultar painel gerencial | RF-15 | HU-10 |
| UC-13 | Consultar alertas e recomendações | RF-16 a RF-21 | HU-11 |
| UC-14 | Consultar e gerar relatórios | RF-22, RF-23 | HU-12 |
| UC-15 | Consultar CNPJ | RF-24 (proposto) | HU-04, HU-05 |
| UC-16 | Alterar a própria senha | RF-25 | HU-13 |
| UC-17 | Redefinir a senha de outro usuário | RF-26 | HU-14 |

### 4.1 UC-09 — Registrar venda

- **Atores:** administrador e operador autorizado.
- **Pré-condições:** usuário autenticado; cliente cadastrado; produtos e/ou serviços disponíveis para seleção.
- **Fluxo principal:** selecionar cliente; adicionar itens; informar quantidades; calcular preços, subtotais e total no servidor; informar situação do pagamento; confirmar; validar disponibilidade; persistir venda e itens e atualizar estoque na mesma transação; apresentar confirmação.
- **Fluxo alternativo:** venda exclusivamente de serviços, sem movimentação de estoque.
- **Exceções:** venda sem itens, quantidade inválida, estoque insuficiente ou falha de persistência; rejeitar a operação sem gravação parcial.
- **Pós-condições:** venda registrada, preços históricos preservados, saldo e movimentações consistentes.
- **Regras:** RN-05 a RN-11.
- **Aceitação:** CA-07.1, CA-07.2, CA-07.3.

## 5. Interfaces de usuário


O usuário escolheu referências visuais por imagens. A identidade visual deve seguir **rigorosamente as imagens e o DESIGN.md aprovado no repositório**, se disponível. Shopify Admin/Polaris foi considerado como referência administrativa anteriormente; não substituir as imagens escolhidas pelo design do site institucional da Shopify, por outro template ou por uma paleta inventada. As imagens finais não estão anexadas a este arquivo; se o agente não tiver acesso a elas, sinalizar essa limitação antes de decidir o visual.

Interface web de gestão moderna, limpa, premium, sofisticada, com hierarquia clara, consistência, responsividade e acessibilidade. Personalizar Bootstrap com SCSS e design tokens conforme referências. Usar componentes reutilizáveis, formulários organizados, estados de carregamento/erro/vazio, filtros, paginação, confirmação de operações e indicadores de status consistentes. UI em português brasileiro, valores em R$ e datas exibidas no padrão brasileiro. Não introduzir funcionalidades de e-commerce.

| Módulo/tela | Conteúdo e operações previstas |
|---|---|
| Login | E-mail, senha, visibilidade da senha, validações e acesso por perfil |
| Dashboard | Indicadores, gráficos, filtros por período, produtos mais vendidos, vendas recentes e alertas; acesso gerencial |
| Produtos | Listagem, pesquisa, filtros, cadastro, edição e detalhes; nome, UUID, descrição, categoria, preço, saldo, mínimo, status e data |
| Serviços | Listagem, cadastro, edição e detalhes; nome, descrição, categoria, preço, status e data; sem estoque |
| Categorias | Listagem, cadastro e edição; nome, descrição, tipo e status; uma tabela compartilhada |
| Clientes | Listagem, cadastro, edição e detalhes; PF/PJ, documento, contato e endereço; ViaCEP e OpenCNPJ para PJ |
| Fornecedores | Listagem, cadastro, edição e detalhes; razão social, CNPJ, contato, endereço; ViaCEP e OpenCNPJ |
| Vendas | Listagem, detalhes, registro de venda; cliente, itens, quantidades, preços, subtotal, total, pagamento; cancelamento conforme regra aprovada |
| Estoque | Visão geral, saldo/mínimo, histórico de entradas/saídas, registro de movimentações com fornecedor quando aplicável |
| Despesas | Listagem, cadastro, edição, detalhes e filtros de categoria/período/pagamento |
| Relatórios | Consultas gerenciais, filtros, tabelas e gráficos de vendas, despesas e estoque |
| Alertas e recomendações | Alertas ativos, justificativa, situação de visualização e resultados inteligentes |
| Usuários | Administração de cadastro, edição, inativação, exclusão, perfil, status e redefinição de senha (RF-26); nunca exibir senha armazenada |
| Meu perfil | Proposta de interface para dados do usuário, logout e troca da própria senha (RF-25); alteração do próprio perfil precisa de requisito aprovado |

Agrupamento de navegação sugerido (adaptar ao layout escolhido): Visão geral; Comercial (vendas, clientes, produtos, serviços); Estoque (saldo, movimentações, fornecedores); Financeiro (despesas, relatórios); Inteligência (alertas); Administração (categorias, usuários); Conta (perfil, sair). Exibir módulos conforme permissões. A tela inicial do operador não foi definida.

## 6. Modelo de dados e integridade

O modelo contém 12 entidades: Usuario, Categoria, Produto, Servico, Cliente, Fornecedor, Venda, ItemVenda, Despesa, MovimentacaoEstoque, Alerta e RefreshToken. A entidade RefreshToken (tabela `refresh_tokens`) armazena o hash do token de renovação do JWT, com data de expiração e usuário associado. Utiliza sete enums: Status, UserRole, CategoryType, ClientType, SaleStatus, PaymentStatus e MovementType. A especificação completa dos atributos, tipos, nulabilidade e relacionamentos está no dicionário de dados da documentação técnica e no diagrama de classes (`docs/uml/diagrama_de_classes_UML_V2.png`). Não criar tabelas para enums, Perfil, OrdemServico, Compra ou ItemCompra sem aprovação.

### 6.1 Regras de implementação e integridade

- Uma venda exige cliente, usuário responsável e pelo menos um item. A identidade do usuário responsável deve vir da autenticação, não de um ID arbitrário informado pelo cliente da API.
- ItemVenda referencia exatamente um Produto ou um Servico (XOR). Quantidade positiva, preço não negativo e subtotal calculado no backend; preservar o preço unitário histórico. O total da venda é a soma dos subtotais. Não aceitar total/subtotal do frontend como fonte de verdade.
- Para venda de produtos, validar estoque somando quantidades repetidas do mesmo produto, registrar a venda e as movimentações e atualizar saldo na mesma transação. Vendas exclusivamente de serviços não alteram estoque.
- MovimentacaoEstoque possui tipo ENTRADA/SAIDA e quantidade positiva; fornecedor opcional, em entradas e saídas. Entradas aumentam e saídas reduzem saldo; impedir estoque negativo.
- Concorrência no saldo: duas operações simultâneas sobre o mesmo produto podem consumir o mesmo saldo, porque uma transação isoladamente não impede isso. Decisão de 03/12/2026: não tratar por enquanto (sem bloqueio); a proteção final é o `CHECK (quantidade_estoque >= 0)` do banco. Se for tratar, usar bloqueio pessimista ao buscar o produto na movimentação e na venda.
- O saldo do estoque tem um único responsável: o `MovimentacaoEstoqueService` (Java), que atualiza `quantidade_estoque` na mesma transação da movimentação; a venda usa o mesmo service. Nenhum trigger ou procedure altera o saldo. A stored procedure `gerar_alertas_reposicao` (database/03-procedures.sql), chamada pelo backend depois de cada alteração de saldo, gera e inativa o alerta de reposição (RF-16, RN-18).
- Inativação de cadastros preserva histórico; evitar cascatas de exclusão que destruam vendas ou movimentações. A regra de inativação aplica-se às entidades com status cadastral; não inventar `Status` em entidades que não o possuem.
- Despesa: valor positivo, categoria DESPESA, pagamento PAGO exige data de pagamento, PENDENTE exige data nula.

## 7. Rastreabilidade e validação

A matriz associa os requisitos às histórias e aos critérios já documentados. Os casos de uso constam da seção 4. A associação a identificadores de telas (T) e testes (CT) deverá ser completada quando os respectivos artefatos forem definidos. Nenhum teste é declarado executado neste documento.

| RF | HU | CA existente relacionado | Observação |
| --- | --- | --- | --- |
| RF-01 | HU-01 | CA-01.1 a CA-01.3 | Autenticação |
| RF-02 | HU-01 | CA-01.1, CA-01.4 | Complementar permissões por operação |
| RF-03 | HU-02 | CA-02.1 a CA-02.5 | Complementar edição/inativação |
| RF-04 | HU-03 | — | Criar critérios de categoria |
| RF-05 | HU-03 | CA-03.1 a CA-03.6 | Produtos, estoque inicial (RN-21) e categoria ativa (RN-22) |
| RF-06 | HU-03 | CA-03.7 | Categoria ativa (RN-22); criar os demais critérios de serviço |
| RF-07 | HU-04 | CA-04.1 | Complementar PJ, duplicidade e manutenção |
| RF-08 | HU-05 | CA-05.1 | Complementar validação e manutenção |
| RF-09 | HU-04, HU-05 | CA-04.2, CA-04.3, CA-05.2 | Campos editáveis e preenchimento manual (RN-24) |
| RF-10 | HU-06 | CA-06.1 a CA-06.3 | Estoque e registros inativos (RN-23) |
| RF-11 | HU-07 | CA-07.1 a CA-07.3 | Venda |
| RF-12 | HU-07 | — | Criar critério de atualização de pagamento |
| RF-13 | HU-08 | CA-08.1 | Estorno e restrições pendentes |
| RF-14 | HU-09 | CA-09.1, CA-09.2 | Complementar cadastro válido e edição |
| RF-15 | HU-10 | CA-10.1 | Revisar indicador de estoque atual |
| RF-16 | HU-11 | CA-11.1, CA-11.2 | Alerta de reposição |
| RF-17 | HU-11 | — | Definir limites e critérios ABC |
| RF-18 | HU-11 | — | Definir algoritmo e critérios |
| RF-19 | HU-11 | CA-11.3 | Definir média e limiar |
| RF-20 | HU-11 | CA-11.1, CA-11.3 | Complementar justificativa dos demais mecanismos |
| RF-21 | HU-11 | — | Criar critério de visualização |
| RF-22 | HU-12 | CA-12.1 (parcial) | Complementar filtros por módulo |
| RF-23 | HU-12 | CA-12.1, CA-12.2 | Definir dois relatórios SQL |
| RF-24 (proposto) | HU-04, HU-05 | — | Criar critérios de consulta CNPJ |
| RF-25 | HU-13 | CA-13.1 a CA-13.3 | Troca da própria senha |
| RF-26 | HU-14 | CA-14.1 a CA-14.3 | Redefinição de senha pelo administrador |

### 7.1 Critérios complementares propostos

Estes cenários são sugestões para revisão e inclusão no documento oficial; não recebem identificadores definitivos até aprovação.

| Requisito | Dado / Quando | Resultado esperado |
| --- | --- | --- |
| RF-04 | Categoria de mesmo nome e tipo já cadastrada; tentar salvar | Rejeitar duplicidade |
| RF-06 | Serviço vinculado a categoria PRODUTO ou DESPESA; tentar salvar | Rejeitar categoria incompatível |
| RF-07 | Documento de cliente duplicado; tentar salvar | Rejeitar duplicidade |
| RF-12 | Venda pendente elegível; atualizar pagamento | Registrar situação PAGO |
| RF-17 | Dados de vendas válidos; consultar classificação ABC | Exibir valor vendido, percentuais e classe conforme limites aprovados |
| RF-21 | Alerta disponível; marcar como visualizado | Atualizar estado de visualização |
| RF-24 (proposto) | CNPJ válido e consulta bem-sucedida | Apresentar dados compatíveis para conferência no cadastro |
| RF-09 / RF-24 (proposto) | Serviço externo indisponível | Informar a indisponibilidade (503) sem inventar dados e manter os campos editáveis para preenchimento manual (RN-24) |

### 7.2 Testes obrigatórios do fluxo principal

| Cenário | Critério | Resultado esperado |
| --- | --- | --- |
| Registrar venda válida | CA-07.1 | Venda, itens e movimentações gravados; estoque atualizado corretamente |
| Rejeitar venda por estoque insuficiente | CA-07.2 | Nenhum dado parcialmente gravado; mensagem clara |

Resultados obtidos e evidências devem ser registrados em `testes.md` após execução real.

## 8. Pendências de especificação

### 8.1 Regras de negócio a validar

1. Categoria: impedir alteração de `tipo` enquanto houver registros vinculados; garantir integridade também quando a própria categoria é editada.
2. Cancelamento: preservar dados e itens; definir se e quando os produtos retornam ao estoque, como registrar estorno na mesma transação, impedir cancelamento repetido e decidir tratamento de vendas pagas. Proposta de simplificação: cancelamento direto apenas para pagamento pendente, se o grupo aprovar. Não implementar reembolso automático nem simplesmente manter saldo incorreto sem decisão.
3. Rastreabilidade: modelo atual não tem `venda_id` em `movimentacoes_estoque`; considerar FK opcional futuramente somente com aprovação. Não adicionar coluna agora.
4. Definir como gerar UUID do produto (Java `UUID.randomUUID()` sugerido ou geração no banco); escolher um mecanismo consistente.
5. Definir precisão/arredondamento de entradas monetárias e política de alteração de pagamentos; não inventar data de recebimento em Venda.
6. Completar critérios de aceitação de duplicidade de categorias/documentos, categoria de serviço, ViaCEP/OpenCNPJ, atualização de pagamento, cancelamento/estorno, classificação ABC, visualização de alertas, inativação e permissões.
7. Definir se funcionalidades inteligentes RF-18/RF-19 serão entregues ou movidas formalmente para evolução futura. Não eliminar requisitos sem autorização.

### 8.2 Pontos adicionais

- Verificação pendente da RN-21: o módulo de movimentações de estoque ainda não existe, então a edição do produto ainda não confere se há movimentações. Quem implementar o módulo deve acrescentar a verificação no `ProdutoService.update` e retirar este item.
- Resolver conflito entre permissões antigas do operador e RN-14; definir matriz final e tela inicial.
- Sincronizar RF-24 proposto, histórias e critérios de OpenCNPJ com a documentação acadêmica.
- Revisar CA-10.1: estoque atual não representa automaticamente um saldo histórico filtrado por período.
- Definir janela, limiares e tratamento de dados insuficientes dos algoritmos; confirmar entrega de RF-18 e RF-19.
- Definir contratos de API e, quando necessário, o tratamento de concorrência no saldo do estoque (seção 6.1).
- Definir os casos de uso restantes, relatórios, identificadores das telas e testes e completar a rastreabilidade.

## 9. Referências e documentação relacionada

- Documento oficial do Projeto Integrador 2026-2, seções 3 e 4.
- Comércio Ágil — Documentação Técnica, especialmente capítulos 2, 3, 4 e 6.
- Artefatos previstos: `design.md`, `testes.md`, `implantacao.md`, diagramas UML e relatórios acadêmicos específicos.

O PI exige, além dos requisitos desta ERS, documentação e implementação de recursos SQL, transações e recuperação; aplicação de uma estrutura de dados do tipo árvore; relatório de lógica matemática e criptografia; diagramas, evidências de testes e implantação. Esses entregáveis devem permanecer nos documentos técnicos correspondentes.

> Controle de mudanças: atualizar esta ERS, o DOCX, a modelagem, os testes e a rastreabilidade de forma coordenada sempre que uma decisão for aprovada. Não interpretar uma proposta como requisito definitivo.
