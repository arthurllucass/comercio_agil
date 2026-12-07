# Comércio Ágil: como baixar e rodar o projeto

Este guia ensina, do zero, a instalar tudo o que é necessário e colocar o projeto para rodar no **Linux (Ubuntu e derivados)** e no **Windows**.

Siga os passos **na ordem**. Em cada passo, use só a parte do seu sistema.

---

## Visão geral

O projeto tem duas aplicações que rodam ao mesmo tempo, mais um banco de dados:

| Parte | Pasta | Tecnologia | Endereço |
|---|---|---|---|
| Back-end (API) | `comercioagil-api/` | Java + Spring Boot | http://localhost:8080 |
| Front-end (telas) | `comercioagil-web/` | Angular + Bootstrap | http://localhost:4200 |
| Banco de dados | (instalado no computador) | PostgreSQL | localhost:5432 |

## Requisitos

| Programa | Versão | Para que serve |
|---|---|---|
| JDK (Java) | **25** | Compilar e rodar a API |
| Node.js (inclui o npm) | **LTS mais recente** | Rodar o Angular |
| Angular CLI | **22** | Comando `ng`, para rodar e gerar código do Angular |
| PostgreSQL | **18** | Banco de dados |

## Sumário

1. [Java (JDK 25)](#passo-1-java-jdk-25)
2. [Node.js e npm](#passo-2-nodejs-e-npm)
3. [Angular CLI](#passo-3-angular-cli)
4. [PostgreSQL (banco de dados)](#passo-4-postgresql-banco-de-dados)
5. [Baixar o projeto](#passo-5-baixar-o-projeto)
6. [Instalar as dependências do front-end](#passo-6-instalar-as-dependências-do-front-end)
7. [Rodar o projeto](#passo-7-rodar-o-projeto)
8. [Dia a dia](#dia-a-dia)

---

## Passo 1: Java (JDK 25)

### Linux

```bash
sudo apt update
sudo apt install -y openjdk-25-jdk
```

### Windows

1. Acesse https://adoptium.net/temurin/releases/
2. Escolha **Operating System: Windows**, **Architecture: x64**, **Package Type: JDK**, **Version: 25**.
3. Baixe o arquivo **`.msi`** e execute.
4. Na tela **Custom Setup**, clique nos itens abaixo e escolha **"Will be installed on local hard drive"**:
   - **Add to PATH**
   - **Set JAVA_HOME variable**
5. Conclua a instalação.

### Conferir (Linux e Windows)

```bash
java -version
```

Deve aparecer `openjdk version "25..."`.

> **Linux:** se aparecer outra versão (ex.: 21), escolha o Java 25 com `sudo update-alternatives --config java`, digitando o número da linha que tem `25`.

---

## Passo 2: Node.js e npm

O **Node.js** é o que roda o Angular durante o desenvolvimento. O **npm** é o gerenciador de bibliotecas do Node (parecido com o Maven do Java) e vem junto com ele.

### Linux

Vamos instalar pelo **nvm** (*Node Version Manager*), que evita problemas de permissão:

```bash
curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.40.3/install.sh | bash
```

**Feche o terminal e abra outro**, depois:

```bash
nvm install --lts
```

O `--lts` instala a versão estável mais recente (*Long Term Support*).

### Windows

1. Acesse https://nodejs.org
2. Baixe a versão **LTS** (botão da esquerda).
3. Execute o instalador e clique em **Next** em todas as telas.

### Conferir (Linux e Windows)

```bash
node -v
npm -v
```

Deve aparecer a versão LTS mais recente do Node.

---

## Passo 3: Angular CLI

### Windows (fazer antes de instalar)

Por segurança, o PowerShell bloqueia scripts por padrão, e isso impede o comando `ng` de funcionar. Libere para o seu usuário:

```powershell
Set-ExecutionPolicy -Scope CurrentUser -ExecutionPolicy RemoteSigned
```

Responda `S` (ou `Y`) se perguntar.

### Instalar (Linux e Windows)

```bash
npm install -g @angular/cli@22
```

- O `-g` (*global*) instala o comando `ng` para o computador todo.
- O `@22` fixa a versão 22, a mesma usada no projeto.

### Conferir (Linux e Windows)

```bash
ng version
```

Deve aparecer `Angular CLI: 22...`.

Se perguntar *"Would you like to share pseudonymous usage data..."*, pode responder `N`.

---

## Passo 4: PostgreSQL (banco de dados)

A API espera encontrar:

| Configuração | Valor |
|---|---|
| Endereço | `localhost:5432` |
| Banco | `comercioagil` |
| Usuário | `postgres` |
| Senha | `postgres` |

### Linux

**Adicionar o repositório oficial do PostgreSQL** (o `apt` padrão do Ubuntu traz uma versão mais antiga):

```bash
sudo apt install -y postgresql-common
sudo /usr/share/postgresql-common/pgdg/apt.postgresql.org.sh
```

Aperte `Enter` quando o script pedir confirmação.

**Instalar e ligar:**

```bash
sudo apt install -y postgresql-18
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

- `start` liga o banco agora.
- `enable` faz ele ligar sozinho sempre que o computador iniciar.

**Conferir:**

```bash
psql --version
```

Deve aparecer `psql (PostgreSQL) 18...`.

**Definir a senha do usuário `postgres`** (no Linux ele vem sem senha):

```bash
sudo -u postgres psql -c "ALTER USER postgres WITH PASSWORD 'postgres';"
```

Deve aparecer `ALTER ROLE`.

**Criar o banco:**

```bash
sudo -u postgres createdb comercioagil
```

### Windows

1. Acesse https://www.postgresql.org/download/windows/ e clique em **Download the installer**.
2. Na tabela, baixe a versão **18** para **Windows x86-64** e execute.
3. Durante a instalação:
   - **Select Components:** deixe tudo marcado (inclui o **pgAdmin**, a interface gráfica do banco).
   - **Password:** digite `postgres` (e repita).
   - **Port:** deixe `5432`.
   - Nas demais telas, clique em **Next**.
4. No final, **desmarque** a opção do *Stack Builder* e clique em **Finish**.

**Criar o banco pelo pgAdmin:**

1. Abra o **pgAdmin 4** pelo menu Iniciar.
2. No painel da esquerda, clique em **Servers** → **PostgreSQL** e digite a senha `postgres`.
3. Clique com o botão direito em **Databases** → **Create** → **Database...**
4. Em **Database**, digite `comercioagil` e clique em **Save**.

> **As tabelas não precisam ser criadas à mão:** a API cria automaticamente quando sobe pela primeira vez.

---

## Passo 5: Baixar o projeto

Escolha uma pasta para guardar o projeto e entre nela pelo terminal:

### Linux

```bash
cd ~/Documentos
git clone https://github.com/arthurllucass/comercio_agil.git comercioagil
cd comercioagil
```

### Windows

```powershell
cd $HOME\Documents
git clone https://github.com/arthurllucass/comercio_agil.git comercioagil
cd comercioagil
```

- `cd` entra em uma pasta.
- `git clone` baixa o projeto para uma pasta nova chamada `comercioagil`.

### Ativar a formatação automática (Linux e Windows)

Ainda dentro da pasta `comercioagil`, rode uma única vez:

```bash
git config core.hooksPath .githooks
```

A partir daí, a cada `git commit`, os arquivos Java do back-end que estiverem no commit são formatados automaticamente com o Spotless (padrão palantir-java-format). Commits sem arquivos Java não são afetados.

### Configurar o segredo do token (Linux e Windows)

A API assina os tokens de login com um segredo que **nunca vai para o Git**. O comando abaixo gera um segredo aleatório e o salva na sua máquina, numa variável de ambiente chamada `JWT_SECRET`. Rode **uma única vez**. Sem ele, a API não sobe.

**Linux:**

```bash
echo "export JWT_SECRET=$(openssl rand -base64 48)" >> ~/.bashrc
source ~/.bashrc
```

- O `openssl rand -base64 48` gera o segredo aleatório.
- O `>> ~/.bashrc` acrescenta a linha `export JWT_SECRET=...` no final do arquivo `~/.bashrc`, que todo terminal novo lê ao abrir.
- O `source ~/.bashrc` faz a variável valer também no terminal que já está aberto.
- Quem usa zsh troca `~/.bashrc` por `~/.zshrc` nos dois comandos.

**Windows (PowerShell):**

```powershell
$bytes = New-Object byte[] 48; [System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
[Environment]::SetEnvironmentVariable("JWT_SECRET", [Convert]::ToBase64String($bytes), "User")
```

Depois, feche e abra o terminal para a variável passar a valer.

**Conferir (Linux e Windows):**

```bash
echo $JWT_SECRET
```

No PowerShell: `echo $env:JWT_SECRET`. Deve aparecer um texto longo e aleatório.

- Cada pessoa tem um segredo diferente, e está tudo certo: o token gerado no seu computador só vale na API do seu computador.
- Não rode o comando de novo. Se rodar, os tokens emitidos antes deixam de valer e é só fazer login outra vez.
- Se você roda a API pela IDE (VS Code, IntelliJ), abra a IDE pelo terminal (`code .`) ou cadastre o `JWT_SECRET` na configuração de execução dela. Aberta pelo menu do sistema, a IDE pode não enxergar a variável.

---

## Passo 6: Instalar as dependências do front-end

Dentro da pasta `comercioagil` (Linux e Windows):

```bash
cd comercioagil-web
npm install
cd ..
```

O `npm install` lê o `package.json` e baixa tudo o que o front usa (Angular, Bootstrap etc.) para a pasta `node_modules/`.

- Na primeira vez demora alguns minutos.
- A pasta `node_modules/` **não vai para o Git**: cada pessoa gera a sua com esse comando.
- Rode de novo sempre que o `package.json` mudar depois de um `git pull`.

---

## Passo 7: Rodar o projeto

São **dois terminais abertos ao mesmo tempo**: um para a API e outro para o front.

### Terminal 1: API (Spring Boot)

**Linux:**

```bash
cd ~/Documentos/comercioagil/comercioagil-api
./mvnw spring-boot:run
```

**Windows:**

```powershell
cd $HOME\Documents\comercioagil\comercioagil-api
.\mvnw spring-boot:run
```

- Na primeira vez demora bastante: o Maven Wrapper está baixando todas as bibliotecas do Java.
- Quando aparecer `Started ComercioagilApiApplication`, a API está no ar em http://localhost:8080.
- **Deixe esse terminal aberto.** Para parar a API: `Ctrl + C`.


### Executar os scripts SQL do banco

Na primeira vez que a API sobe, o Hibernate cria as tabelas. Os outros objetos do banco (índices, functions, procedures, triggers e views) ficam nos scripts da pasta `database/` e **não são criados pela API**: é preciso executá-los à mão, na ordem numérica descrita em [database/README.md](database/README.md) (`01-constraints.sql` até `06-usuarios-permissoes.sql`).

Sem esses scripts, operações como cadastrar produtos e registrar movimentações de estoque falham, porque chamam a procedure de alertas de reposição.

Primeiro, suba a API normalmente pelo Terminal 1, conforme as instruções acima. Depois que aparecer `Started ComercioagilApiApplication`, pare a API com `Ctrl + C`. Em seguida, com as tabelas já criadas, rode os scripts em outro terminal, na pasta `comercioagil`:

**Linux:**

```bash
cd ~/Documentos/comercioagil
for arquivo in database/0*.sql; do
  psql -h localhost -U postgres -d comercioagil -v ON_ERROR_STOP=1 -f "$arquivo" || break
done
```

**Windows (PowerShell):**

```powershell
cd $HOME\Documents\comercioagil
$env:PGCLIENTENCODING = 'UTF8'
Get-ChildItem database\0*.sql | Sort-Object Name | ForEach-Object {
  & "C:\Program Files\PostgreSQL\18\bin\psql.exe" -h localhost -U postgres -d comercioagil -v ON_ERROR_STOP=1 -f $_.FullName
  if ($LASTEXITCODE -ne 0) { break }
}
```

- O `psql` pede a senha do usuário `postgres` a cada arquivo.
- O `ON_ERROR_STOP=1` interrompe o script no primeiro erro, e o laço para nos arquivos seguintes, para que nada fique pela metade sem aviso.
- No Windows, o `PGCLIENTENCODING` evita que os acentos dos scripts sejam gravados errados.

**Alternativa pelo pgAdmin (Windows):**

1. No painel da esquerda, abra **Servers** → **PostgreSQL** → **Databases** e clique no banco `comercioagil`.
2. Abra o **Query Tool** (menu **Tools** → **Query Tool**).
3. Clique em **Open File**, escolha `database/01-constraints.sql` e execute com **F5**.
4. Repita o passo 3 para os demais arquivos, na ordem numérica.

Os scripts podem ser executados mais de uma vez. Execute-os de novo sempre que algum arquivo da pasta `database/` mudar, por exemplo depois de um `git pull`.

### Popular o banco com dados de teste (opcional)

Com as tabelas e os scripts SQL já preparados, e com o banco vazio, não há usuário para entrar no sistema. Para criar usuários de teste e um histórico fictício de 12 meses (categorias, produtos, serviços, clientes, fornecedores, vendas, movimentações de estoque e despesas), suba a API **uma vez** com o perfil `dev`, informando as senhas dos dois usuários de teste.

As senhas seguem a regra do sistema: de 8 a 72 caracteres, com letra maiúscula, letra minúscula, número e caractere especial. Elas não ficam salvas em nenhum arquivo do projeto.

**Linux:**

```bash
cd ~/Documentos/comercioagil/comercioagil-api
SEED_ADMIN_PASSWORD='SuaSenha@1' SEED_OPERADOR_PASSWORD='OutraSenha@2' ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

**Windows:**

```powershell
cd $HOME\Documents\comercioagil\comercioagil-api
$env:SEED_ADMIN_PASSWORD='SuaSenha@1'; $env:SEED_OPERADOR_PASSWORD='OutraSenha@2'
.\mvnw spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Quando aparecer `Seed de desenvolvimento aplicado`, entre no sistema com:

| Perfil | E-mail | Senha |
|---|---|---|
| ADMIN | `admin@comercioagil.test` | a que você definiu em `SEED_ADMIN_PASSWORD` |
| OPERADOR | `operador@comercioagil.test` | a que você definiu em `SEED_OPERADOR_PASSWORD` |

- Todos os dados são fictícios (gerados com o Datafaker), com CPF e CNPJ válidos e e-mails `@example.com`.
- Se o usuário `admin@comercioagil.test` já existir, o seed não faz nada. Rodar de novo não duplica dados.
- Sem o perfil `dev` (o `./mvnw spring-boot:run` de sempre), o seed não roda e as variáveis `SEED_*` não são necessárias.
- Para gerar os dados de novo do zero, é preciso recriar o banco `comercioagil` (apagando tudo o que existe nele) e subir a API com o perfil `dev` outra vez.


### Terminal 2: Front-end (Angular)

Abra **outro** terminal.

**Linux:**

```bash
cd ~/Documentos/comercioagil/comercioagil-web
npm start
```

**Windows:**

```powershell
cd $HOME\Documents\comercioagil\comercioagil-web
npm start
```

Quando aparecer `Local: http://localhost:4200/`, abra esse endereço no navegador.

- Ao salvar um arquivo do front, a página atualiza sozinha.
- Para parar: `Ctrl + C`.

> Em desenvolvimento, o front repassa as chamadas de `/api/...` para a API em `localhost:8080` (configurado no `proxy.conf.json`). Por isso a API precisa estar rodando para as telas carregarem dados.

---

## Dia a dia

Sempre que for começar a trabalhar:

```bash
# 1. Pegar as alterações dos colegas (na pasta comercioagil)
git pull

# 2. Se o package.json mudou, atualizar as dependências do front
cd comercioagil-web
npm install
cd ..

# 3. Subir a API (terminal 1) e o front (terminal 2), como no Passo 7
```

Antes de cada commit, confira o que vai ser enviado:

```bash
git status
```

Nunca devem ir para o Git: `node_modules/`, `target/`, `dist/`, `.idea/`, `.vscode/` e senhas pessoais. Os arquivos `.gitignore` do projeto já cuidam disso.
