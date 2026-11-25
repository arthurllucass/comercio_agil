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
| Node.js (inclui o npm) | **24 LTS** (mínimo 22.22.3) | Rodar o Angular |
| Angular CLI | a mais recente | Comando `ng`, para rodar e gerar código do Angular |
| PostgreSQL | 16 ou maior | Banco de dados |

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
sudo apt install -y openjdk-25-jdk
```

Se aparecer `Unable to locate package openjdk-25-jdk`, sua versão do Ubuntu não tem o Java 25 no `apt`. Instale pelo SDKMAN:

```bash
sudo apt install -y zip unzip
curl -s "https://get.sdkman.io" | bash
# Feche e abra o terminal de novo, depois:
sdk install java 25-tem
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

O Node deve ser **v24** (o Angular não funciona com versões abaixo da 22.22.3).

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
npm install -g @angular/cli
```

O `-g` (*global*) instala o comando `ng` para o computador todo.

### Conferir (Linux e Windows)

```bash
ng version
```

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

**Instalar e ligar:**

```bash
sudo apt install -y postgresql
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

- `start` liga o banco agora.
- `enable` faz ele ligar sozinho sempre que o computador iniciar.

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
2. Baixe a versão mais recente para **Windows x86-64** e execute.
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
git clone <url-do-repositorio> comercioagil
cd comercioagil
```

### Windows

```powershell
cd $HOME\Documents
git clone <url-do-repositorio> comercioagil
cd comercioagil
```

- `cd` entra em uma pasta.
- `git clone` baixa o projeto para uma pasta nova chamada `comercioagil`.
- Troque `<url-do-repositorio>` pelo link do repositório (botão **Code** no GitHub).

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
