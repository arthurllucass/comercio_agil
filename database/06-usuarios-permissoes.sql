\set ON_ERROR_STOP on

\if :{?app_senha}
\else
    \echo 'Informe a senha do usuario da API: psql -U postgres -d comercioagil -v app_senha=<senha> -f database/06-usuarios-permissoes.sql'
    \quit
\endif

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'comercioagil_app') THEN
        CREATE ROLE comercioagil_app;
    END IF;
END
$$;

ALTER ROLE comercioagil_app WITH LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS
    PASSWORD :'app_senha';

DO $$
BEGIN
    EXECUTE format('REVOKE ALL ON DATABASE %I FROM PUBLIC', current_database());
    EXECUTE format('REVOKE ALL ON DATABASE %I FROM comercioagil_app', current_database());
    EXECUTE format('GRANT CONNECT ON DATABASE %I TO comercioagil_app', current_database());
END
$$;

REVOKE CREATE ON SCHEMA public FROM PUBLIC;
REVOKE ALL ON SCHEMA public FROM comercioagil_app;
GRANT USAGE ON SCHEMA public TO comercioagil_app;

REVOKE ALL ON ALL TABLES IN SCHEMA public FROM comercioagil_app;
REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM comercioagil_app;

DO $$
DECLARE
    tabela RECORD;
BEGIN
    FOR tabela IN SELECT tablename FROM pg_tables WHERE schemaname = 'public' LOOP
        EXECUTE format('GRANT SELECT, INSERT, UPDATE, DELETE ON public.%I TO comercioagil_app', tabela.tablename);
    END LOOP;

    FOR tabela IN SELECT viewname FROM pg_views WHERE schemaname = 'public' LOOP
        EXECUTE format('GRANT SELECT ON public.%I TO comercioagil_app', tabela.viewname);
    END LOOP;
END
$$;

REVOKE DELETE ON vendas, itens_venda, movimentacoes_estoque FROM comercioagil_app;
REVOKE UPDATE ON movimentacoes_estoque FROM comercioagil_app;

GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO comercioagil_app;
GRANT EXECUTE ON ALL ROUTINES IN SCHEMA public TO comercioagil_app;

ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO comercioagil_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE, SELECT ON SEQUENCES TO comercioagil_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT EXECUTE ON ROUTINES TO comercioagil_app;
