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

Backups gerados pelo `pg_dump` ficam em `database/backup/`, que é ignorada pelo Git.
