# Banco de dados

Esta pasta guarda os scripts SQL do PostgreSQL escritos à mão pela equipe. São os objetos do banco que o Hibernate não cria: CHECKs, DEFAULTs, functions, procedures, triggers, views, usuários e permissões.

Os scripts **não são executados pelo Spring**. Eles são rodados direto no banco, depois que o Hibernate cria as tabelas (`ddl-auto: update`). Guardá-los aqui mantém tudo versionado e revisado por pull request, e permite que qualquer integrante recrie os mesmos objetos no próprio banco local.

| Arquivo | Conteúdo |
|---|---|
| `01-constraints.sql` | CHECKs e DEFAULTs das tabelas |
| `02-functions.sql` | Functions |
| `03-procedures.sql` | Stored procedures |
| `04-triggers.sql` | Triggers (usam as functions do arquivo 02) |
| `05-views.sql` | Views, incluindo as dos relatórios gerenciais |
| `06-usuarios-permissoes.sql` | Usuários do PostgreSQL e permissões |

A numeração indica a ordem em que os scripts devem ser executados, porque um arquivo pode depender de objetos criados nos anteriores.

Os relatórios de faturamento (`/api/relatorios/faturamento`) e de produtos mais vendidos (`/api/relatorios/produtos-mais-vendidos`) consultam as views de `05-views.sql`. Sem esse script executado, essas rotas falham.

## Usuários e permissões

O `06-usuarios-permissoes.sql` cria o usuário `comercioagil_app`, usado pela API, apenas com as permissões que ela precisa:

| Pode | Não pode |
|---|---|
| Conectar no banco `comercioagil` | Criar, alterar ou apagar tabelas, schemas e tabelas temporárias |
| `SELECT`, `INSERT`, `UPDATE` e `DELETE` nas tabelas | `DELETE` em `vendas`, `itens_venda` e `movimentacoes_estoque` (vendas são canceladas e movimentações preservam o histórico) |
| Ler as views | `UPDATE` em `movimentacoes_estoque` |
| Executar as functions e procedures | `TRUNCATE` e escrita nas views |

O script também tira de `PUBLIC` o acesso ao banco: só o `comercioagil_app` e os superusuários (como o `postgres`) conectam. Tabelas, sequences e functions criadas depois pelo `postgres` já recebem as permissões do app automaticamente.

A senha não fica no script. Ela é informada ao `psql` na execução; sem ela, o script para sem alterar nada:

```bash
psql -U postgres -d comercioagil -v app_senha=<senha> -f database/06-usuarios-permissoes.sql
```

O script pode ser executado de novo a qualquer momento: ele atualiza a senha e refaz as permissões, inclusive das tabelas novas.

Para rodar a API com esse usuário, defina as variáveis antes de subir:

```bash
DB_USERNAME=comercioagil_app DB_PASSWORD=<senha> ./mvnw spring-boot:run
```

Como o `comercioagil_app` não altera a estrutura do banco, o `ddl-auto: update` só funciona com ele quando as tabelas já estão em dia com as entidades. Depois de criar ou alterar uma entidade, suba a API uma vez com o `postgres` (padrão do `application.yaml`), rode este script de novo e então volte ao `comercioagil_app`.

## Backup, exportação e restauração

Os arquivos gerados ficam em `database/backup/`, que é ignorada pelo Git: **não commite dumps**, porque eles contêm todos os dados do banco, inclusive os hashes de senha.

Os comandos abaixo usam as ferramentas do PostgreSQL 18 (no Windows, em `C:\Program Files\PostgreSQL\18\bin`, fora do PATH) e o usuário `postgres` do ambiente local. Rode a partir da raiz do repositório e troque `<data>` pela data e hora do backup (por exemplo, `20261206_2238`).

### Backup completo

```bash
pg_dump -U postgres -d comercioagil -Fc -f database/backup/comercioagil_<data>.dump
```

O formato custom (`-Fc`) é compactado e é o que o `pg_restore` lê. Ele inclui as tabelas, os dados, as constraints, os índices, as views, as functions e as triggers.

### Exportação

```bash
pg_dump -U postgres -d comercioagil -Fp -f database/backup/comercioagil_<data>.sql
```

O formato SQL (`-Fp`) é um arquivo de texto legível, que pode ser executado com `psql` em outro PostgreSQL.

Para levar uma consulta para planilha, exporte em CSV com o `\copy` do `psql`. Exemplo com as vendas:

```bash
psql -U postgres -d comercioagil -c "\copy (select v.id, v.data_venda, c.nome as cliente, u.nome as vendedor, v.valor_total, v.status, v.status_pagamento from vendas v join clientes c on c.id = v.cliente_id join usuarios u on u.id = v.usuario_id order by v.id) to 'database/backup/vendas_<data>.csv' with (format csv, header, encoding 'UTF8')"
```

### Restauração

Restaure sempre num banco **novo** e confira antes de usar. Nunca restaure por cima do banco em uso.

```bash
createdb -U postgres comercioagil_restore
pg_restore -U postgres -d comercioagil_restore --exit-on-error database/backup/comercioagil_<data>.dump
```

Para usar a cópia restaurada na API, aponte a variável `DB_URL` para ela (`jdbc:postgresql://localhost:5432/comercioagil_restore`).

### Conferência

Compare o banco original com o restaurado:

```sql
SELECT 'vendas', COUNT(*) FROM vendas
UNION ALL SELECT 'itens_venda', COUNT(*) FROM itens_venda
UNION ALL SELECT 'produtos', COUNT(*) FROM produtos
UNION ALL SELECT 'despesas', COUNT(*) FROM despesas
UNION ALL SELECT 'movimentacoes_estoque', COUNT(*) FROM movimentacoes_estoque;

SELECT SUM(valor_total) FROM vendas;
SELECT SUM(valor) FROM despesas;
SELECT SUM(quantidade_estoque) FROM produtos;
```

Os números precisam ser iguais nos dois bancos. Confira também se as views e as functions existem no banco restaurado (`\dv` e `\df` no `psql`) e se as triggers aparecem nas tabelas (`\d produtos`, `\d servicos` e `\d despesas`).
