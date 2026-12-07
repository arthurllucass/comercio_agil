# DESIGN.md — Comércio Ágil

Especificação completa de design do **Comércio Ágil**. É um ERP web interno, em pt-BR, de uma microempresa de varejo de informática e acessórios que também presta serviços técnicos. O sistema é administrativo e usado só por administradores e operadores. Não é e-commerce nem site institucional.

> **Fonte de verdade:**
> - Tokens: `comercioagil-web/src/styles/tokens/`, carregados por `src/styles.scss`.
> - Bootstrap personalizado: `comercioagil-web/src/styles/_bootstrap.scss`.
> - Fontes: `comercioagil-web/src/styles/fonts/`. Logos e favicons: `comercioagil-web/public/brand/`.
> - Ícones: Bootstrap Icons (§8).
>
> As medidas e regras visuais vieram do protótipo gerado no claude.design (pacote "Comércio Ágil - Design System", com componentes em React). O pacote não faz parte do repositório: ele é a referência de visual, não de código, pastas ou dependências. Se houver divergência entre este documento e o código do projeto, vale o código.

**Sumário**
1. Princípios
2. Marca e logo
3. Cores
4. Tipografia
5. Espaçamento, layout e grids
6. Raios, sombras, camadas e movimento
7. Estados de interação
8. Iconografia
9. Conteúdo e tom
10. Referência de componentes
11. Classes utilitárias (`ca-*`)
12. Navegação
13. Padrões de tela (todas as telas do mockup)
14. Modais, drawers e diálogos
15. Validação e mensagens
16. Acessibilidade
17. Responsividade
18. Arquivos

---

## 1. Princípios

1. **Densidade com clareza.** É uma tela de trabalho, não uma vitrine. Use texto pequeno (13–13,5px), muita informação e hierarquia por peso e cor.
2. **Estrutura por bordas, não por sombras.** Linhas finas `#ebebf0` organizam a tela; sombra só em camadas flutuantes.
3. **Uma cor de marca, um acento.** Ink `#17162a` para a marca, violeta `#7a5ce0` para destaque. O resto é branco e cinza frio.
4. **Dados que se justificam.** Todo alerta traz o fato, o número, a justificativa e uma ação.
5. **Sem ornamento.** Nada de fotos, ilustrações, emoji ou texturas. Produtos aparecem como ícones do Bootstrap Icons em blocos cinza.
6. **Copiar valores exatos.** Os meios-pixels e os valores fora da grade de 4 (7, 11,5, 13,5, 22…) vêm do mockup e não devem ser arredondados.

---

## 2. Marca e logo

### 2.1 Selo "á" (logo oficial)
- **Selo:** quadrado arredondado (viewBox 64, `rx 16`).
  - Letra "a": círculo `r 10,5` com haste vertical, traço 6,5.
  - Acento agudo: traço 5,5 com pontas arredondadas.
- **Nome:** "comércio ágil", sempre em minúsculas e em uma linha. Poppins SemiBold 600, tracking −0,035em, `line-height 1`.

| Versão | Selo | "a" | Acento | Nome | Uso |
|---|---|---|---|---|---|
| `padrao` | `#17162a` | `#fff` | `#a996f0` | `#17162a` | Fundos claros |
| `invertido` | `#fff` | `#17162a` | `#7a5ce0` | `#fff` | Fundos escuros e sidebar |
| `mono-escuro` | `#17162a` | — | — | `#17162a` | Impressão em uma cor |
| `mono-branco` | `#fff` | — | — | `#fff` | Impressão em uma cor, fundo escuro |

**Formatos.** Em `public/brand/svg/` há quatro formatos, cada um nas quatro versões. O texto está em curvas.
- `simbolo/`: só o selo.
- `horizontal/`: selo e nome em linha.
- `vertical/`: selo acima do nome.
- `nome/`: só o nome.

**Favicon e ícones** (`public/brand/`): `favicon.svg`, `favicon.ico`, `apple-touch-icon.png`, `icon-192.png` e `icon-512.png`. Já estão no `src/index.html`:
```html
<link rel="icon" href="brand/favicon.svg" type="image/svg+xml">
<link rel="icon" href="brand/favicon.ico" sizes="any">
<link rel="apple-touch-icon" href="brand/apple-touch-icon.png">
```

Nas telas, o logo é usado como imagem: `<img src="brand/svg/horizontal/comercio-agil-horizontal-padrao.svg" alt="Comércio Ágil">`.

**Regras de uso**
- **Área de proteção:** no mínimo metade da largura do selo.
- **Tamanho mínimo do selo:** 16px.
- **Cores permitidas:** só `#17162a`, `#ffffff`, `#a996f0` e `#7a5ce0`.
- **Proibido:** distorcer, girar, recolorir, aplicar sombra, gradiente ou contorno, ou separar o acento.

**Componente**

| Prop | Valores | Padrão | Nota |
|---|---|---|---|
| `variant` | `light` \| `dark` | `light` | `light` = invertido (fundo escuro); `dark` = padrao (fundo claro) |
| `size` | `md` \| `lg` | `md` | `md`: selo 38, nome 19, gap 11. `lg`: selo 44, nome 22, gap 13 |
| `showName` | bool | `true` | `false` mostra só o selo |

`Seal` aceita `variant` (`dark` por padrão), `size` em px (40 por padrão) e `title` (aria-label).

**Onde o logo aparece**
- **Sidebar:** `Logo` com variant light, size md, padding `30 28 18`.
- **Card de login:** `Logo` com variant dark, size lg, centralizado.
- **Favicon e thumbnail do projeto.**

Topbar, modais, drawers e estados vazios **não** levam logo.

---

## 3. Cores

### 3.1 Ink (marca)
| Token | Hex | Uso |
|---|---|---|
| `--ink-950` | `#15142a` | Fim do gradiente do login |
| `--ink-900` | `#17162a` | Sidebar, botão primário, painéis escuros, toasts, tooltips, checkbox marcado, item ativo da tab bar |
| `--ink-hover` | `#2a2945` | Hover do primário |
| `--ink-850` | `#1e1d4a` | Meio do gradiente do login |
| `--ink-800` | `#25235f` | Destaques ink |
| `--ink-700` | `#2c2a72` | Início do gradiente do login |

### 3.2 Violeta (acento)
| Token | Hex | Uso |
|---|---|---|
| `--violet-700` | `#5a3ec6` | Links, texto info, ícone de entrada rápida |
| `--violet-600` | `#6a4fd6` | Linha do gráfico, borda do marcador |
| `--violet-500` | `#7a5ce0` | Contadores, barras de ranking, switch ligado, ponto de não lido, ícone de dica |
| `--violet-300` | `#a996f0` | 2ª série dos gráficos, acento do selo padrao |
| `--violet-200` | `#d6ccfa` | Texto do chip de perfil no painel ink |
| `--violet-150` | `#d9d2f7` | Linha-guia do cursor no gráfico |
| `--violet-100` | `#ece8fb` | Avatar 1, hover do botão inverse |
| `--violet-50` | `#efebfc` | Fundo do contador suave |

Outros valores violeta do mockup:
- Filtro ativo: fundo `#f1edfd`, borda `#cfc3f5`, texto `#4b31b8`.
- Alerta não lido: borda `#ddd5f7`, sombra `0 2px 10px rgba(122,92,224,.08)`.
- Chip de perfil no painel ink: `rgba(169,150,240,.18)`.

### 3.3 Neutros de texto
| Token | Hex | Uso |
|---|---|---|
| `--text-primary` (`--gray-900`) | `#1d1c2b` | Texto principal |
| `--text-secondary` (`--gray-800`) | `#3b3a4a` | Células de tabela, texto de corpo secundário, ícones |
| `--text-table-head` (`--gray-700`) | `#4b4a5c` | Cabeçalho de tabela, paginação |
| `--text-label` (`--gray-650`) | `#5d5c6d` | Label de KPI, texto de diálogo |
| `--text-muted` (`--gray-600`) | `#6b6a7c` | Subtítulos, chaves de lista, legendas |
| `--text-subtle` (`--gray-500`) | `#8a8999` | Breadcrumb, overline, datas, notas |
| `--text-axis` (`--gray-450`) | `#9a99aa` | Eixos de gráfico, posição no ranking |
| `--text-placeholder` (`--gray-400`) | `#a3a2b3` | Placeholder, "—", "Nenhum registro." |

### 3.4 Superfícies
| Token | Hex | Uso |
|---|---|---|
| `--surface-page` / `--surface-card` | `#ffffff` | Página e cards |
| `--surface-field` (`--gray-100`) | `#f4f4f6` | Campos preenchidos, campos estáticos |
| `--surface-tile` (`--gray-95`) | `#f4f4f7` | Blocos de ícone, hover de item de menu |
| `--surface-segment` (`--gray-90`) | `#f2f2f5` | Trilho do controle segmentado |
| `--surface-sunken` (`--gray-50`) | `#f8f8fa` | Cabeçalho de tabela, caixa info, justificativa |
| `--surface-hover` (`--gray-25`) | `#fafafc` | Hover de linha |
| `--surface-panel` (`--gray-10`) | `#fcfcfd` | Painel da lista de alertas |
| `--gray-75` | `#f7f7fa` | Hover do botão secundário |

### 3.5 Bordas
| Token | Hex | Uso |
|---|---|---|
| `--border-card` (`--gray-200`) | `#ebebf0` | Cards, cabeçalho de tabela, menus |
| `--border-control` (`--gray-300`) | `#dedde6` | Botões secundários, busca, filtro, stepper |
| `--border-input` (`--gray-275`) | `#e1e0e8` | Inputs contornados (login) |
| `--gray-250` | `#e3e2ea` | Botão voltar |
| `--gray-240` | `#e4e3ea` | Divisória vertical da topbar |
| `--border-axis` (`--gray-230`) | `#e6e5ec` | Eixo-base dos gráficos |
| `--border-divider` (`--gray-150`) | `#f0f0f4` | Rodapé de modal e drawer, página ativa |
| `--gray-140` | `#f1f1f5` | Divisória de linha da DataTable |
| `--border-row` (`--gray-125`) | `#f3f3f6` | Divisória de linha das tabelas simples, seções do drawer |
| `--track` (`--gray-175`) | `#f0eff4` | Trilho de barras de progresso |

Avulsos do mockup: `#ebeaf0` (trilho do stepper), `#c9c8d3` (borda do passo pendente), `#d6d5de` (switch desligado), `#ececf2` (grade tracejada do gráfico de linha). A borda do checkbox usa `--gray-600` `#6b6a7c` (§10.2).

### 3.6 Tons semânticos
Cada tom tem três cores: fundo claro (bg), texto escuro (fg) e ponto saturado (dot).

| Tom (componente) | Tom (mockup) | bg | fg | dot | Exemplos |
|---|---|---|---|---|---|
| `success` | ok | `#e9f7ef` | `#137a45` | `#22a35a` | Ativo, Pago, Disponível, Entrada, Tendências |
| `warning` | warn | `#fdf2df` | `#935400` | `#e3961a` | Pendente, Estoque baixo, Reposição |
| `danger` | err | `#fdecec` | `#c42f37` | `#e5484d` | Sem estoque, Vencida, Cancelada |
| `neutral` | muted | `#f0f0f3` | `#5d5c6c` | `#a4a3b3` | Inativo, Operador, Classe C |
| `info` | info | `#efebfc` | `#5a3ec6` | `#7a5ce0` | Concluída, Saída, Classe B, Oportunidades |
| `blue` | blue | `#e7eefa` | `#2d58a6` | `#4a7ad6` | KPI de vendas, categoria Serviço |
| `rose` | rose | `#f8e8f0` | `#9c3468` | `#cf5c93` | KPI de despesas, categoria Despesa |
| `dark` | dark | `#17162a` | `#ffffff` | `#a996f0` | Administrador, Classe A |

**Danger sólido:**
- Botão: `--danger-solid #d1343a`, hover `--danger-solid-hover #b52a30`.
- Borda do contorno: `--danger-border #f3c2c4`.
- Ícone de excluir: `#d1343a`.

### 3.7 Sobre fundo escuro (sidebar e painéis ink)
| Token | Valor | Uso |
|---|---|---|
| `--on-dark-1` | `#ffffff` | Texto principal |
| `--on-dark-2` | `#c9c8d8` | Texto secundário, descrições, labels do resumo |
| `--on-dark-3` | `#a9a8bd` | Item de nav inativo, chaves de InfoList |
| `--on-dark-4` | `#83829a` | Rótulo de grupo da sidebar |
| `--on-dark-hover` | `rgba(255,255,255,.08)` | Item ativo e hover |
| `--on-dark-border` | `rgba(255,255,255,.1)` | Divisórias |
| `--on-dark-outline` | `rgba(255,255,255,.25)` | Botão contornado no escuro |
| `--on-dark-field` | `rgba(255,255,255,.06)` | Campo e área de imagem no escuro |
| `--on-dark-danger` | `#ff9a9e` | Ícone de excluir no escuro, asterisco |
| `--on-dark-danger-2` | `#ffb3b6` | Texto de erro no escuro |
| `--on-dark-success` | `#8be0ae` | "Ativo" no painel de perfil |

Outros valores: trilho do segmentado escuro `rgba(255,255,255,.07)`; tab ativa e contador da tab bar `rgba(255,255,255,.1)` e `.12`; borda do seletor de cliente `rgba(255,255,255,.14)`.

### 3.8 Avatares (iniciais)
| Índice | bg | fg |
|---|---|---|
| 1 | `#ece8fb` | `#5a3ec6` |
| 2 | `#e3f4ea` | `#137a45` |
| 3 | `#fdf0de` | `#935400` |
| 4 | `#e7eefa` | `#2d58a6` |
| 5 | `#f8e8f0` | `#9c3468` |

A cor segue o índice do registro (`i % 5`). As iniciais são a primeira letra das duas primeiras palavras com mais de 2 letras.

### 3.9 Gráficos, sobreposições e gradiente
- `--chart-1` `#17162a`: série 1.
- `--chart-2` `#a996f0`: série 2.
- `--chart-line` `#6a4fd6`: linha.
- Preenchimento sob a linha: `#7a5ce0` de 22% a 0%.
- `--overlay` `rgba(15,14,30,.45)`: modais. `--overlay-soft` `.3`: drawers.
- `--login-backdrop`: `radial-gradient(120% 90% at 85% 100%, #2c2a72 0%, #1e1d4a 45%, #15142a 100%)`.

### 3.10 Aliases de ação
`--action-primary` = ink-900 · `--action-primary-hover` = ink-hover · `--action-secondary-hover` = gray-75 · `--action-ghost-hover` = gray-100 · `--link` = violet-700 · `--link-hover` = ink-900 · `--accent` = violet-500.

---

## 4. Tipografia

**Família:** Poppins (`--font-sans: 'Poppins', system-ui, sans-serif`). Auto-hospedada em `src/styles/fonts/Poppins-{300,400,500,600,700}.woff2`, subconjunto latino, `font-display: swap`. Nenhuma outra família.

### 4.1 Tokens
- **Pesos:** `--fw-light 300` · `--fw-regular 400` · `--fw-medium 500` · `--fw-semibold 600` · `--fw-bold 700`
- **Tamanhos:** `--fs-10 10.5` · `--fs-11 11` · `--fs-115 11.5` · `--fs-12 12` · `--fs-125 12.5` · `--fs-13 13` · `--fs-135 13.5` · `--fs-14 14` · `--fs-15 15` · `--fs-16 16` · `--fs-17 17` · `--fs-18 18` · `--fs-19 19` · `--fs-20 20` · `--fs-22 22` · `--fs-24 24` · `--fs-26 26`
- **Tracking:** `--ls-tight −.02em` · `--ls-snug −.01em` · `--ls-overline .05em` · `--ls-wordmark −.035em`
- **Altura de linha:** `--lh-tight 1.3` · `--lh-body 1.5` · `--lh-relaxed 1.6`

### 4.2 Papéis (`--type-*`, atalho `font`)
| Token | Valor | Tracking | Uso |
|---|---|---|---|
| `--type-kpi` | 600 24/1.2 | −.02em | Valor de KPI |
| `--type-page-title` | 600 22/1.25 | −.01em | H1 da topbar |
| `--type-modal-title` | 600 18/1.3 | — | Título de modal |
| `--type-card-title` | 600 15/1.35 | — | Título de card |
| `--type-body` | 400 13.5/1.5 | — | Corpo, inputs, botões |
| `--type-table` | 400 13/1.45 | — | Células |
| `--type-label` | 500 12.5/1.4 | — | Label de campo |
| `--type-caption` | 400 11.5/1.4 | — | Legendas, badges, datas |
| `--type-overline` | 600 11.5/1.4 | .04–.05em, MAIÚSCULAS | Seções de drawer, "JUSTIFICATIVA" |
| `--type-wordmark` | 600 19/1 | −.035em | Nome no logo (22 no login) |

### 4.3 Tamanhos específicos do mockup
| Tamanho | Uso |
|---|---|
| 26 / 600 / −.02em | Total da venda (painel de resumo) |
| 24 / 600 | Título do login |
| 20 / 600 | Total no detalhe da venda, valores de estatística do produto |
| 19 / 600 | Código da venda no detalhe, título do modal de movimentação |
| 17 / 600 | Título do ConfirmDialog, nome do produto no painel ink |
| 16 / 600 | Título do drawer, título do painel de resumo |
| 14 / 600 | Título do AlertCard, nome do cliente |
| 12 | Breadcrumb, erro de campo, legenda de gráfico, cabeçalho de tabela simples |
| 11 | Eixos, contadores |
| 10,5 | Rótulo do tooltip do gráfico |

---

## 5. Espaçamento, layout e grids

### 5.1 Escala
`--space-2 2` · `-4 4` · `-6 6` · `-7 7` · `-8 8` · `-10 10` · `-12 12` · `-14 14` · `-16 16` · `-18 18` · `-20 20` · `-22 22` · `-24 24` · `-28 28` · `-32 32` · `-40 40`

### 5.2 Tokens semânticos
| Token | Valor | Uso |
|---|---|---|
| `--page-pad-x` | 32 | Padding lateral do conteúdo e da topbar |
| `--page-pad-top` / `--page-pad-bottom` | 4 / 40 | Conteúdo |
| `--section-gap` | 20 | Entre blocos da página |
| `--card-gap` | 16 | Entre cards |
| `--toolbar-gap` | 10 | Entre controles da barra de ferramentas e botões de rodapé |
| `--card-pad-y` / `--card-pad-x` | 20 / 22 | Padding de card |
| `--field-gap` | 7 | Label ↔ controle |
| `--form-gap` | 16 | Entre campos (12–14 em grids) |
| `--sidebar-w` | 264 | Sidebar |
| `--drawer-w` | 440 | Drawer |
| `--modal-w` | 600 | Modal de formulário (880 no de movimentação) |
| `--confirm-w` | 420 | Diálogo de confirmação |

### 5.3 Alturas
| Token | Valor | Uso |
|---|---|---|
| `--control-h-lg` | 46 | Botão grande (login, resumo da venda) |
| — | 44 | Input contornado (login) |
| `--control-h-md` | 42 | Botão padrão, busca, filtro |
| `--control-h-sm` | 40 | Campo de formulário, botão sm |
| — | 38 | Item de nav, botão voltar e sino, segmentado md |
| `--control-h-xs` | 36 | Botão xs, botão + do catálogo |
| `--control-h-xxs` | 34 | Botão xxs, segmentado sm, stepper, página da paginação |
| — | 32 | Ação de linha (IconButton sm) |
| `--row-h` / `--row-h-compact` | 64 / 52 | Linha da DataTable |
| — | 44 | Cabeçalho da DataTable |

### 5.4 Estrutura do app
```
┌──────────┬──────────────────────────────────────────────┐
│ Sidebar  │ Topbar (22 / 32 / 18 — sem fundo, sem borda) │
│ 264px    ├──────────────────────────────────────────────┤
│ ink      │ Conteúdo (4 / 32 / 40) — coluna, gap 20      │
│ 100vh    │   rolagem vertical própria                   │
└──────────┴──────────────────────────────────────────────┘
```
Login: tela cheia com `--login-backdrop` e card centralizado de até 440px.

### 5.5 Grids recorrentes
- **KPIs:** `repeat(auto-fit, minmax(220px, 1fr))`, gap 16. Em Estoque, 210px; nas estatísticas do produto, 160px.
- **Linhas de cards:** flex-wrap com `flex: <peso> 1 <base>`.
  - Dashboard: `2 1 520px` + `1 1 300px` · `1 1 420px` + `1 1 360px` · `1.6 1 520px` + `1 1 320px`.
- **Painel lateral ink + conteúdo** (detalhe do produto, perfil): `0 1 320px` (mín. 280) + `1 1 460–480px`.
- **Nova venda:** `1 1 560px` + `0 1 360px` (mín. 300, sticky top 16).
- **Formulários de página:** três cards `1 1 300px` lado a lado, com `align-items: stretch`.
- **Campos dentro de modal:** `1fr 1fr`, gap 14. Campo largo com `grid-column: span 2`.
- **Endereço:** `140px 1fr` (CEP, logradouro) e `1fr 1fr 80px` (bairro, cidade, UF).
- **Catálogo da venda:** `repeat(auto-fill, minmax(230px, 1fr))`, gap 10.

---

## 6. Raios, sombras, camadas e movimento

### 6.1 Raios
| Token | Valor | Uso |
|---|---|---|
| `--radius-xs` | 4 | Checkbox |
| `--radius-bar` | 5 | Topo das barras |
| — | 6 | Skeleton, botão "mostrar senha" |
| `--radius-sm` | 7 | Campos, itens de segmentado, ações de linha, itens de menu |
| `--radius-md` | 8 | Botões, filtros, busca, tooltip, Notice |
| `--radius-tile` | 9 | Blocos de ícone 38, trilho do segmentado, botão lg, JUSTIFICATIVA |
| `--radius-lg` | 10 | Menus, TabBar, contador, cards de catálogo, AlertCard compacto |
| `--radius-toast` | 11 | Toast, bloco de ícone 46 |
| `--radius-card` | 12 | Cards, KPIs, área de imagem nos painéis ink |
| `--radius-panel` | 14 | Painéis ink, container de alertas, empty state compacto |
| `--radius-modal` | 16 | Modal, ConfirmDialog, empty state |
| `--radius-modal-lg` | 18 | Modal de movimentação |
| `--radius-pill` | 20 | Badges, delta, chips |
| `--radius-auth` | 36 | Card de login |
| `--radius-full` | 50% | Avatares, pontos, passos, sino |

### 6.2 Sombras
| Token | Valor | Uso |
|---|---|---|
| `--shadow-card` | `0 1px 2px rgba(23,22,42,.04)` | Cards (quase invisível) |
| `--shadow-segment` | `0 1px 3px rgba(23,22,42,.12)` | Item ativo do segmentado |
| `--shadow-menu` | `0 12px 32px rgba(23,22,42,.14)` | Dropdowns |
| `--shadow-toast` | `0 14px 40px rgba(8,8,30,.3)` | Toast |
| `--shadow-modal` | `0 30px 80px rgba(8,8,30,.35)` | Modais |
| `--shadow-auth` | `0 30px 80px rgba(8,8,30,.45)` | Card de login |
| `--shadow-drawer` | `-20px 0 60px rgba(8,8,30,.18)` | Drawer |
| `--ring-focus` | `0 0 0 3px rgba(23,22,42,.08)` | Foco de input contornado |
| `--ring-error` | `0 0 0 1.5px #e5484d` | Erro de campo |

Sombras pontuais:
- Marcador do gráfico: `0 2px 6px rgba(90,60,200,.3)`.
- Botão do switch: `0 1px 2px rgba(0,0,0,.2)`.
- Seletor de cliente aberto: `0 16px 40px rgba(8,8,30,.35)`.

### 6.3 Camadas (z-index)
| z | Camada |
|---|---|
| 2 | Tooltip do gráfico |
| 20 / 30 | Fundo clicável / painel de dropdown (FilterMenu, seletor de cliente) |
| 40 / 41 | Fundo / painel do drawer |
| 50 | Modal de formulário e de movimentação |
| 60 | ConfirmDialog (abre por cima de um modal) |
| 70 | Toast |

### 6.4 Movimento
| Token | Valor | Uso |
|---|---|---|
| `--dur-fast` | .15s | Fundo no hover, cursor e tooltip do gráfico |
| `--dur-base` | .2s | Botão e trilho do switch |
| `--dur-bar` | .4s | Altura de barra, largura de progresso |
| `--dur-chart` | .6s | Donut (`ease`) |
| `ca-spin` | .7s linear infinite | Spinner |
| `ca-shimmer` | 1,3s linear infinite | Skeleton (gradiente `#f1f1f4 → #e7e7ec → #f1f1f4`, 960px) |

**Proibido:** bounce, transição de página, escala no hover ou clique, fade de entrada em modais.

### 6.5 Transparência e gradientes
- **Desfoque:** nunca.
- **Transparência:** só em branco rgba sobre ink e nos fundos de sobreposição.
- **Gradientes permitidos:**
  - Fundo do login.
  - Preenchimento sob a linha do gráfico.
  - Grade de 25% do gráfico de barras (`repeating-linear-gradient` com `#f1f1f5`).
  - Shimmer do skeleton.

---

## 7. Estados de interação

| Elemento | Repouso | Hover | Ativo / selecionado | Foco |
|---|---|---|---|---|
| Botão primário | `#17162a` / branco | `#2a2945` | — | — |
| Botão secundário | branco, borda `#dedde6` | `#f7f7fa` | — | — |
| Botão ghost | transparente, `#5d5c6d` | `#f0f0f4` | — | — |
| Botão link | violeta `#5a3ec6`, 12,5/600 | texto `#17162a` | — | — |
| Danger | `#d1343a` | `#b52a30` | — | — |
| Danger contornado | branco, borda `#f3c2c4`, `#c42f37` | `#fdecec` | — | — |
| Inverse | branco / ink, 600 | `#ece8fb` | — | — |
| Inverse contornado | transparente, borda `.25` | `rgba(255,255,255,.06)` | — | — |
| IconButton ghost | `#3b3a4a` | `#efeff3` (sm) / `#f4f4f6` (md/lg) | — | — |
| IconButton danger | `#d1343a` | `#fdecec` | — | — |
| IconButton contornado | borda `#e3e2ea` | `#f6f6f9` | — | — |
| Linha de tabela | branco | `#fafafc` | — | — |
| Item da sidebar | `#a9a8bd` | texto branco | fundo `.08`, branco 600, chevron visível | — |
| Tab da TabBar | `#a9a8bd` | texto branco | fundo `.1`, branco 600 | — |
| Segmentado | texto `#6b6a7c` | — | pill branca + `shadow-segment`, texto primário | — |
| Item de menu | transparente | `#f4f4f7` | check violeta à direita | — |
| FilterMenu | borda `#dedde6` | — | `#f1edfd` / `#cfc3f5` / `#4b31b8`, rótulo "Label: valor" | — |
| Campo preenchido | `#f4f4f6`, borda transparente | — | — | fundo branco + borda `#17162a` |
| Campo contornado | branco, borda `#e1e0e8` | — | — | borda ink + `ring-focus` |
| Campo com erro | + `ring-error` | — | — | — |
| Checkbox | borda 2px `#6b6a7c` | — | ink + check branco 12px | borda ink + `ring-focus` |
| Switch | `#d6d5de` | — | `#7a5ce0`, botão em x=16 | — |
| Card de alerta | borda `#ebebf0` | — | não lido: borda `#ddd5f7` + brilho violeta + ponto 8px | — |
| Categoria de alerta | transparente | — | `#f5f5f8`, borda direita 3px ink, círculo ink | — |
| Paginação | `#4b4a5c` | — | `#f0f0f4`, 600 | — |
| Desabilitado | opacidade .5, cursor `not-allowed` | — | — | — |
| Sem estoque (botão +) | `#f0f0f4`, ícone `#a3a2b3`, `not-allowed` | — | — | — |

Carregamento: spinner branco 16px no lugar do ícone e rótulo no gerúndio ("Entrando…").

---

## 8. Iconografia

- **Sistema:** Bootstrap Icons **1.13** (pacote npm `bootstrap-icons`, importado em `src/styles.scss`). Uso: `<i class="bi bi-box-seam"></i>`. O ícone é um caractere de fonte: herda `color` e `font-size` do elemento pai.
- **Só a versão de contorno:** nunca usar as variantes `-fill`, para manter o traço fino do design system.
- **Proibido:** emoji, ícones PNG, SVGs desenhados à mão, outra biblioteca.
- O protótipo do claude.design usava Tabler Icons. Os nomes abaixo já estão traduzidos para o Bootstrap Icons. Para ícones novos, pesquisar em `icons.getbootstrap.com`.

| Tamanho | Uso |
|---|---|
| 12–13 | Check do checkbox, ícone do badge, seta do delta |
| 14–15 | Chevrons, stepper −/+, botões xs/xxs, ícones de passo |
| 16 | Itens de segmentado, ícone de campo estático, olho do perfil |
| 17 | Botões md, ações de linha, Notice, cabeçalho de seção de card |
| 18–19 | Sidebar (19), blocos de ícone 38 (19), busca (18), TabBar (18), fechar (19), seletor de cliente |
| 21 | Sino da topbar |
| 22–26 | Bloco de ícone 46, ConfirmDialog (23), cabeçalho do drawer (23), empty states (24–26) |
| 64–72 | Área de "imagem" do produto nos painéis ink |

### Vocabulário fixo
Os nomes são das classes do Bootstrap Icons, sem o prefixo `bi-` (ex.: `cart` = `<i class="bi bi-cart"></i>`).

- **Módulos:** dashboard `grid-1x2` · vendas `cart` · clientes `people` · produtos `box-seam` · serviços `tools` · estoque `building` · movimentações `arrow-left-right` · fornecedores `truck` · despesas `receipt` · relatórios `bar-chart` · alertas `stars` · categorias `tags` · usuários `person-gear` · perfil `person-circle` · sair `box-arrow-right`
- **Produtos:** `laptop`, `mouse`, `keyboard`, `pc-display`, `sd-card`, `camera`, `router`, `cpu`, `headset`, `usb-plug`, `gear-wide-connected` (formatação)
- **Ações:** `plus-lg`, `pencil`, `trash3`, `eye`, `check-lg`, `check-all`, `x-lg`, `arrow-left` / `arrow-right`, `arrow-down-left` (entrada), `arrow-up-right` (saída), `box-arrow-up` (exportar), `cash` (marcar como pago), `x-circle` (cancelar venda), `key`, `plus-square` (entrada rápida)
- **Navegação e busca:** `search`, `bell` (sino da topbar), `chevron-left` / `chevron-right`
- **Filtros:** `funnel`, `grid` (categoria), `tags`, `stack`, `toggle-off` / `toggle-on`, `geo-alt`, `calendar`, `person`, `shield`
- **KPIs:** `cash-coin` (faturamento), `receipt`, `cart`, `clock-history` (a receber), `stack`, `exclamation-triangle`, `slash-circle` (sem estoque), `trophy`, `pie-chart`, `arrow-down-up`, `calendar3`, `graph-up-arrow` / `graph-down-arrow` (delta)
- **Alertas:** `slash-circle` (estoque), `box-arrow-in-down` (reposição), `graph-up-arrow` (despesas), `calendar-x` (vencida), `bar-chart-line` (tendências), `pie-chart` (ABC), `lightbulb` (oportunidade)
- **Formulários:** `person-vcard` (dados cadastrais), `telephone` (contato), `geo-alt` (endereço), `lock` (campo bloqueado), `calendar`, `info-circle`, `exclamation-circle`, `eye` / `eye-slash`, `shield-check`

---

## 9. Conteúdo e tom

**Idioma.** Sempre português do Brasil.

**Formatos**
| Tipo | Formato |
|---|---|
| Moeda | `R$ 84.320,50` (`toLocaleString('pt-BR', {style:'currency', currency:'BRL'})`) |
| Moeda no eixo do gráfico | `R$ 90k`, `R$ 8,3k` |
| Data / hora | `26/11/2026`, `15:42`, "26/11/2026 às 15:42" |
| Milhar | `1.284` |
| Percentual | `+12,4%` / `−4,2%`, com sinal de menos verdadeiro (U+2212) |
| Quantidade | `23 un.`, `+5 un.` / `−2 un.` |
| Documentos | CPF `000.000.000-00`, CNPJ `00.000.000/0000-00`, CEP `00000-000`, telefone `(00) 00000-0000` |
| Códigos | Venda `VD-1052`, produto `NB-00124` / `PER-00311` / `HW-00452` / `MON-00078`, serviço `SRV-0001` |

**Voz.** Neutra, profissional e prestativa. Usa imperativo implícito ("Informe…", "Selecione…") e saudação inclusiva ("Seja bem-vindo(a).").

**Caixa.** Frase em tudo: títulos, botões, nav, colunas. MAIÚSCULAS só em overlines.

**Botões = verbo + objeto**
- Criar: "Adicionar", "Nova venda", "Nova despesa", "Novo usuário", "Nova categoria", "Registrar movimentação".
- Salvar: "Salvar produto", "Salvar cliente", "Salvar alterações", "Atualizar senha".
- Ações: "Confirmar venda", "Marcar como pago", "Cancelar venda", "Registrar entrada", "Registrar saída", "Exportar".
- Navegar: "Ver todos", "Ver relatório", "Limpar filtros", "Marcar todos como lidos".
- Cancelar é sempre "Cancelar". Em diálogo destrutivo, a volta é "Voltar". Nos drawers, "Fechar".

**Subtítulos explicam o dado:** "Unidades vendidas no período", "Valores recebidos e pendentes", "Últimos 6 meses", "Serviços não possuem controle de estoque.", "Dados consolidados até 26/11/2026 às 15:42".

**Placeholders com exemplo real:** "Ex.: Mouse Logitech MX Master 3S", "Ex.: PER-00311", "Ex.: Energia elétrica", "Procure por nome, identificador ou categoria…" (caractere de reticências), "Selecione o fornecedor", "Deixe em branco para manter".

**Mensagens**
| Tipo | Exemplos |
|---|---|
| Erro de campo | "Campo obrigatório.", "Informe um e-mail válido.", "Informe um CEP válido.", "As senhas não coincidem." |
| Erro de formulário | "Adicione ao menos um item à venda.", "Selecione o cliente da venda.", "E-mail ou senha incorretos. Verifique os dados e tente novamente." |
| Toast (passado) | "Venda VD-1053 registrada com sucesso.", "Produto salvo com sucesso.", "Registro excluído com sucesso.", "Todos os alertas foram marcados como lidos." |
| Confirmação | Título: "Excluir registro?". Texto: "“{nome}” será removido permanentemente. Esta ação não poderá ser desfeita." |
| Vazio | "Nenhum registro encontrado" + "Ajuste os termos da pesquisa ou remova os filtros aplicados para ver mais resultados." · "Nenhum item adicionado" · "Tudo em dia por aqui" · "Nenhuma movimentação registrada nos últimos 30 dias." · "Nenhum registro." |
| Regra do sistema | "Quando o estoque ficar abaixo do mínimo, o sistema gera um alerta de reposição automaticamente." · "CPF e perfil de acesso só podem ser alterados por outro administrador." |

**Alertas inteligentes** seguem sempre esta ordem: título com o fato → descrição quantificada → **JUSTIFICATIVA** com dado e sugestão ("Sugestão de compra: 15 unidades.") → categoria + data → uma ação.

**Proibido:** emoji, exclamações e gírias. Unicode só para "·", "…", "–" (intervalo), "—" (vazio) e "→".

---

## 10. Referência de componentes

Esta seção é a **especificação visual** dos componentes: medidas, variações e comportamento. Os nomes de props vieram do protótipo em React e servem como referência para os componentes Angular, criados em `src/app/shared/components/` à medida que as telas precisam deles.

Campos de formulário, checkbox e spinner usam as classes do Bootstrap, com o visual ajustado em `src/styles/_bootstrap.scss` e nas classes globais de `src/styles/_componentes.scss`.

### Componentes Angular já implementados

Antes de criar um componente, confira se ele já existe. Todos ficam em `src/app/shared/components/<pasta>/`, exceto os services, que ficam em `src/app/core/services/`.

| Design system | Angular | Uso |
|---|---|---|
| Button | `app-botao` | Botão de texto: `variante` (`primario`, `secundario`, `perigo`, `perigo-contorno` para "Cancelar venda"), `icone`, `carregando`, `tipo="submit"`, `formulario` (envia um formulário de fora dele) e `bloco` (largura total, dividindo o espaço com os vizinhos) |
| IconButton | `app-botao-icone` | Botão só com ícone: `icone`, `titulo` (vira dica e `aria-label`), `variante` (`neutro`, `perigo`, `contorno`, `destaque` violeta para a ação rápida "Registrar entrada") |
| Badge | `app-badge` | Pílula com `tom` e `ponto`. O texto vai dentro da tag |
| IconTile | `app-bloco-icone` | Bloco cinza com o `icone`; `tamanho` em px (38 nas tabelas, 48 no drawer), com raio e ícone proporcionais |
| TabBar | `app-abas` | Abas com `rotulo`, `valor`, `icone` e `contagem`; `[(valor)]` liga a aba selecionada |
| TabBar de navegação | `app-abas-navegacao` | Mesmo visual do `app-abas`, mas cada aba é um link de rota (`rotulo`, `rota`, `icone`), marcada quando a rota é a atual. As abas de Estoque ficam em `features/estoque/abas-estoque.ts` |
| FilterMenu | `app-filtro` / `app-filtro-situacao` | Menu de filtro com `rotulo`, `icone`, `opcoes` e `[(valor)]`. O de situação já vem com as opções Ativo/Inativo. Listas longas rolam dentro do menu (até 320px de altura). `alinhamento="esquerda"` abre o menu a partir da borda esquerda, para filtros no começo da barra |
| Filtro de período | `app-filtro-periodo` | Botão "Período" (`calendar`) com menu de 300px: campos De e Até, "Limpar" e "Aplicar". `[(valor)]` recebe `{ inicio, fim }` em `aaaa-mm-dd`. Com filtro, o botão mostra "Período: 01/11/2026 – 30/11/2026". Data final antes da inicial mostra o erro e desabilita "Aplicar" |
| Busca da barra de ferramentas | `app-campo-busca` | Campo com lupa; o evento `(buscar)` sai 300 ms depois da última tecla |
| DataTable | `app-tabela` + diretiva `appLinha` | Card, cabeçalho, carregando, vazio, erro, ações e paginação. A tela entrega `colunas` (com `largura`, `centralizada` ou `direita`), o `recurso` (`rxResource`) e o molde da linha (`<ng-template [appLinha]="recurso" let-item>`). `carregando` mostra o estado de carregamento quando os dados vêm de outra fonte. Para paginar no navegador, `paginarLocal(itens, pagina, tamanho)` (`core/utils/paginacao.ts`) devolve a página no mesmo formato da API |
| Pagination | `app-paginacao` | Usado dentro da `app-tabela`; eventos `(mudarPagina)` e `(mudarTamanho)` |
| Modal | `app-modal` | `titulo`, `subtitulo`, `largura` e `(fechar)`. Os botões do rodapé vão com `ngProjectAs="[rodape]"` |
| Field | `app-campo` | Rótulo, asterisco (`obrigatorio`), `erro` e `dica` em volta de qualquer campo; `largo` ocupa as duas colunas. Campo `.ca-input` desabilitado fica com opacidade .5 e cursor `not-allowed` |
| Input com prefixo "R$" | `app-campo-moeda` | Campo de valor em reais com máscara (digitar 15000 mostra "150,00"); funciona com `formControlName` e entrega um número (150) ao formulário |
| Drawer | `app-drawer` | Painel lateral de detalhes: `titulo`, `subtitulo`, `icone` e `(fechar)`. O badge vai com `ngProjectAs="[selo]"`, as seções no corpo e os botões com `ngProjectAs="[rodape]"` |
| KpiCard | `app-kpi` | `rotulo`, `valor`, `icone`, `tom` (`info`, `blue`, `warning`, `danger`, `success`, `rose`) e `rodape`. Grade das telas: `repeat(auto-fit, minmax(210px, 1fr))`, gap 16 |
| Gráfico | `app-grafico` | Envolve o Chart.js: recebe a `configuracao` (barras, ou barras com linha), uma `descricao` para leitores de tela e a `altura` (280 por padrão). As cores e fontes vêm dos tokens por `shared/utils/grafico.ts` (`graficoDeBarras`, `eixoValores`, `dicaDoGrafico`, `corDoTema`): barras `--chart-1`/`--chart-2`, linha `--chart-line`, grade `--border-row`, dica ink |
| Classes de página | `.ca-indicadores`, `.ca-estado`, `.ca-card-cabecalho` | Grade de KPIs (`minmax(210px, 1fr)`), card de carregando/vazio/erro centralizado e cabeçalho de card (título 15/600 e texto auxiliar à direita) |
| ProgressBar | `app-barra-progresso` | `valor` (0 a 100), `tom` (cor do ponto do tom) e `altura` (5 por padrão), trilho `--track` |
| Avatar | `app-avatar` | Iniciais com a cor do avatar pelo `indice` (`id % 5`) e `tamanho` em px (36 por padrão) |
| Segmentado | `app-segmentado` | Escolha entre poucas opções (`opcoes` com `rotulo`, `valor` e `icone`), com `formControlName` ou `[formControl]`. Trilho `--surface-segment`, opção ativa branca. `tema="escuro"` para painéis ink (trilho `rgba(255,255,255,.07)`, ativa `.12`). Usado no tipo de pessoa do cliente, em Entrada/Saída e na situação do pagamento da venda |
| QuantityStepper | `app-quantidade` | − valor +, com `[(valor)]`, `minimo` (1) e `maximo` (o estoque do produto; sem limite para serviço). Os botões no limite ficam com opacidade .35 |
| Endereço | `app-campos-endereco` | Grupo "Endereço" pronto para formulários: CEP com preenchimento automático, Número, Logradouro, Complemento, Bairro, Cidade e UF. Recebe o `grupo` criado com `grupoEndereco(fb)` e entra direto na grade do formulário. `dadosEndereco(grupo)` devolve os valores prontos para a API. Usado em clientes e fornecedores |
| Requisitos da senha (§13.11) | `app-requisitos-senha` | Lista ao vivo das regras da RN-20 (8 a 72 caracteres, maiúscula, minúscula, número e caractere especial) e, se `confirmacao` for informada, "Confirmação igual à senha". As regras ficam em `shared/validators/senha.validator.ts` |

Máscaras e documentos (`src/app/shared/`):
- `directives/mascara.directive.ts`: `<input appMascara="cpf">` (também `cnpj`, `cep` e `telefone`) mostra o valor formatado e entrega ao formulário só os caracteres, sem pontuação, como a API espera. O CNPJ aceita o formato alfanumérico.
- `pipes/documento.pipe.ts`: `{{ cpf | documento: 'cpf' }}` formata na tela.
- `validators/cpf.validator.ts`: confere os dígitos verificadores do CPF no próprio front ("CPF inválido."), sem chamar a API. A validação do backend continua valendo.
- `validators/cnpj.validator.ts`: o mesmo para o CNPJ, numérico ou alfanumérico ("CNPJ inválido.").
- `utils/uf.ts`: lista das 27 UFs, usada no select de UF dos formulários e no filtro de UF.
- `utils/estoque.ts`: `situacaoEstoque(quantidade, minimo)` devolve o badge do estoque (Sem estoque `danger` quando 0, Estoque baixo `warning` quando ≤ mínimo, Normal `success`) e `identificadorCurto(uuid)` devolve os 8 primeiros caracteres do UUID em maiúsculas.

Consultas externas (RN-24), sempre pelo backend (`EnderecoService` e `EmpresaService` em `src/app/core/services/`; mensagens e preenchimento do endereço pelo CNPJ em `shared/utils/consulta-externa.ts`):
- **CEP:** ao completar os 8 dígitos, o formulário consulta o endereço e preenche logradouro, bairro, cidade e UF. A dica do campo muda para "Consultando CEP…" e depois "Endereço preenchido pelo CEP. Confira e informe o número.".
- **CNPJ:** o botão secundário "Consultar CNPJ" (`search`), ao lado do campo, só fica habilitado com um CNPJ válido e preenche os dados que a API retornar. A dica do campo passa a ser "Dados preenchidos pela consulta do CNPJ. Confira antes de salvar.".
- Se a consulta não encontrar o documento ou o serviço estiver fora, a dica avisa ("… não encontrado na consulta. Preencha os dados manualmente." ou "Não foi possível consultar o … agora. Preencha os dados manualmente.") e o cadastro continua. Os campos preenchidos continuam editáveis.

Telas só do ADMIN usam o `perfilGuard('ADMIN')` (`src/app/core/guards/perfil.guard.ts`) na rota: além de sumir do menu, a tela não abre pelo endereço para o OPERADOR.
| ConfirmDialog | `ConfirmacaoService` + `app-confirmacao` | `await confirmacao.confirmar({ titulo, descricao, acao })`, com `rotuloConfirmar` ("Excluir" por padrão) e `icone` (`trash3` por padrão). Já está no `App` |
| Toast | `ToastService` + `app-toast` | `toast.mostrar('…')`. Já está no `App` |

Classes globais (`src/styles/_componentes.scss`): `.ca-barra` (barra de ferramentas), `.ca-card`, `.ca-tabela`, `.ca-celula-principal`, `.ca-texto-principal`, `.ca-texto-secundario`, `.ca-acoes`, `.ca-form-grid` (formulário em duas colunas, uma em telas estreitas), `.ca-input` (campo cinza preenchido), `.ca-aviso` (aviso de erro), `.ca-valor` (valor em negrito, sem quebra), e, no drawer, `.ca-secao`, `.ca-secao-titulo`, `.ca-secao-texto` e `.ca-info-lista` (pares chave e valor em `<dl>`).

Valores e datas usam os pipes do Angular com o formato brasileiro configurado no `app.config.ts`: `{{ valor | currency }}` → "R$ 150,00" e `{{ data | date: 'dd/MM/yyyy' }}` → "06/12/2026".

### 10.1 core/

**Button**
| Prop | Valores | Padrão |
|---|---|---|
| `variant` | `primary`, `secondary`, `ghost`, `link`, `danger`, `danger-outline`, `inverse`, `inverse-outline` | `primary` |
| `size` | `lg` 46/20px pad/9r/14px · `md` 42/18/8r/13,5 · `sm` 40/16/13 · `xs` 36/14/12,5 · `xxs` 34/12/12,5 | `md` |
| `icon` / `iconRight` | classe do Bootstrap Icons (`bi-...`) | — |
| `loading` | bool (spinner) | false |
| `block` | bool (100%) | false |

- Peso 500 (inverse 600), gap 8.
- Use um primário por barra de ferramentas ou rodapé, sempre à direita.

**IconButton**
| Prop | Valores | Padrão |
|---|---|---|
| `icon` | classe do Bootstrap Icons (`bi-...`) | obrigatório |
| `title` | texto pt-BR (vira tooltip e aria-label) | obrigatório |
| `size` | `sm` 32 / 7r / ícone 17 · `md` 34 / 8r / 19 · `lg` 38 / 9r / 21 | `sm` |
| `variant` | `ghost`, `outline`, `danger`, `on-dark` | `ghost` |
| `dot` | ponto vermelho 8px com borda branca 2px (top 8, right 9) | false |
| `iconSize` | px | — |

**Badge**
- `tone`: `success`, `warning`, `danger`, `neutral`, `info`, `blue`, `rose`, `dark`.
- `dot` (padrão true), `icon`.
- Pill com padding 3/10, raio 20, 11,5/500, ponto 6px, gap 6.
- `dot={false}` para tags de tipo ou categoria.

**CountBadge**
- `solid`: mín. 20×20, violeta, branco 11/600 (sidebar, categorias).
- `soft`: 1/8, `#efebfc` / `#5a3ec6` ("4 não lidos").
- `on-dark`: dentro da TabBar.

**Avatar**
- Props: `name`, `initials`, `size` (36 por padrão), `colorIndex` (0–4).
- Tamanhos: 32 menus · 34 seletor de cliente · 36 tabelas · 40 topbar · 44 cliente no detalhe · 48 drawer · 96 perfil.

**IconTile**
- Props: `icon`, `tone` (`neutral`, `inverse`, + tons semânticos), `size` (38), `radius` (≈ size × .24), `iconSize`, `round`.
- Tamanhos:
  - 30 / 8r: seção de form.
  - 34: KPI.
  - 36: alerta compacto.
  - 38 / 9r: linha de tabela.
  - 40 / 10r: alerta.
  - 46 / 11r: recibo da venda.
  - 48 / 12r: drawer.
  - 56 / 16r: empty state.

**Logo / Seal**: ver §2.

### 10.2 forms/

**Field**
- Props: `label`, `required` (asterisco `#e5484d`), `error` (12px `#c42f37`), `hint` (12px `#8a8999`).
- Gap 7.

**Input**
| Prop | Valores |
|---|---|
| `variant` | `filled` (40, `#f4f4f6`, 7r, 13,5) · `outline` (44, branco, borda `#e1e0e8`, 8r, 14) · `search` (42, borda `#dedde6`) |
| `label`, `required`, `hint` | — |
| `error` | bool → ring; string → ring + mensagem |
| `prefix` | ex. "R$" (left 12, padding-left 38) |
| `icon` | ícone à esquerda (left 14, 18px, padding-left 42) |
| `revealable` | senha com olho (padding-right 46) |
| `fieldStyle` | estilo do Field (ex. `gridColumn: 'span 2'`) |

**Select**
- Props: `options` (string ou `{value,label}`), `placeholder`, `label`, `required`, `error`, `hint`.
- Estilo filled, chevron em right 12 / top 12, padding-right 34.

**Textarea**
- Props: `label`, `counter` (com `maxLength` mostra "n/400"), `error`.
- Min-height 90 (220 no form de produto), line-height 1,55, padding 10/12, redimensiona na vertical.

**StaticField**
- Valor somente leitura, 40px `#f4f4f6`, texto `#6b6a7c`.
- `icon`: `bi-calendar` para datas, `bi-lock` para bloqueado.
- `tone`: status calculado (fundo do tom, ponto 7px, 12,5/500, centralizado).

**Checkbox**: `form-check-input` do Bootstrap, no tamanho padrão dele. Raio 4 (`--radius-xs`), borda 2px `#6b6a7c` (`--gray-600`), mais forte que a do protótipo para dar contraste sobre o fundo branco. Marcado = fundo e borda ink com check branco. Foco = borda ink + `ring-focus`. Label 12,5 `#3b3a4a`. É o padrão de todos os checkboxes do sistema.

**Switch**: 34×20, raio 10, botão 16. Ligado = `#7a5ce0`. Transição .2s.

**SegmentedControl**
- Props: `options` (`{value,label,icon}`), `value`, `onChange`, `variant` (`light`/`dark`), `size` (`sm` 34 / `md` 38), `block`.
- Trilho com padding 3, raio 9, gap 2. Itens com raio 7, 13/500.

**QuantityStepper**: 34px, borda `#dedde6`, raio 8, botões 32, valor 13/600 mín. 34. Os limites ficam com opacidade .35. Props `min`/`max`.

### 10.3 data/

**Card**
| Prop | Efeito |
|---|---|
| `title` / `subtitle` | 15/600 · 12,5 muted (margin-top 2) |
| `action` | Slot à direita do cabeçalho (geralmente `Button variant="link"`) |
| `icon` + `iconTone` | Bloco de 30px antes do título (seções de formulário) |
| `flush` | Sem padding; cabeçalho 18/22/14; use quando o corpo é tabela |
| `inverse` | Painel ink: raio 14, padding 24, gap 18, título 16/600 |

Padrão: borda `#ebebf0`, raio 12, `shadow-card`, padding 20/22, gap 16.

**KpiCard**
- Props: `label`, `value`, `icon`, `tone`, `delta`, `deltaTone`, `foot`, `onClick`.
- Padding 18/20, gap 10. Label 13 `#5d5c6d`, valor 24/600 −.02em.
- Delta em pill 2/7: verde se ≥ 0, vermelho se < 0, com `trending-up` / `trending-down`.
- Despesas subindo = `deltaTone="danger"`.

**DataTable**

`columns[]` aceita `key`, `label`, `width` (trilha de grid), `align` (`left`/`center`/`right`), `type` e `render`. Tipos de célula:

| `type` | Formato do valor |
|---|---|
| `main` | `{icon, title, sub}`: bloco de ícone 38, título 13,5/500, sub 12 muted |
| `person` | `{name, sub, colorIndex}`: avatar 36 |
| `badge` | `{label, tone, dot?}` |
| `stock` | `{value, label, pct, tone}`: valor 600, rótulo do tom e barra de 5px |
| `strong` | texto 13/600 |
| `text` | string (até 2 linhas) ou `{text, sub}`. Palavras longas sem espaço quebram dentro da célula; o texto secundário fica limitado a 2 linhas, com "…" |

Outras props:
- `rows`, `rowKey`, `onRowClick`, `minWidth` (rolagem horizontal; 820–1140 conforme a tela).
- `actions(row)` → `[{icon, title, danger, onClick}]`: coluna de 116px à direita, gap 2.
- `density`: `comfortable` (64) ou `compact` (52).
- `loading`: 5 linhas skeleton.
- `empty`: geralmente `<EmptyState/>`. `footer`: geralmente `<Pagination/>`.

Medidas: cabeçalho 44px `#f8f8fa` 12,5/500 `#4b4a5c`; linhas com padding de célula 8/10, divisória `#f1f1f5`, hover `#fafafc`.

**Pagination**
- Props: `page`, `pages`, `info` ("Exibindo 1–10 de 126"), `onChange`.
- Layout: "Anterior" (secundário xs) · páginas 34×34 · "Próximo".
- Elipse "…" acima de 7 páginas. Padding 14/16.
- Ao lado do "Exibindo…", o seletor **"Itens por página"** (10 · 20 · 50, o `size` da API, máximo 100). Trocar o tamanho volta para a primeira página.

**ProgressBar**
- Props: `value` 0–100, `tone`, `color`, `height` (5 listas / 12 nível de estoque), `marker` (traço ink de 2px no % do mínimo).
- Trilho `#f0eff4`.

**EmptyState**
- Props: `icon` (`bi-search`), `tone`, `title`, `description` (máx. 360px), `action`.
- Padrão: padding 56/24, bloco 56 / 16r / ícone 26, título 15/600.
- `compact`: padding 44/24, bloco 52 / 14r / ícone 24, título 14.

**Skeleton**
- Props: `width`, `height` (11), `radius` (6), `shimmer`.
- Linhas principais com shimmer; secundárias estáticas em `#f3f3f6`.

**InfoList**
- Props: `items` `[{k, v, color}]`, `inverse`, `size` (12,5 cards / 13 drawers), `gap` (10 / 11).
- Chave muted à esquerda, valor 500 (600 no inverse) à direita.

### 10.4 charts/

**LineChart**
- Props: `values`, `labels`, `height` (220), `format` (BRL), `axisFormat` ("R$ 8k").
- Curva bezier suave, traço 2,25 `#6a4fd6`, preenchimento violeta 22%→0, 5 ticks (o tick-base é sólido `#e6e5ec`, os demais tracejados `#ececf2`), margem do eixo 52.
- Hover: linha-guia `#d9d2f7`, marcador 12px branco com borda 3 violeta, tooltip ink 6/10 raio 8.
- O rótulo ativo do eixo X fica em negrito.

**BarChart**
- Props: `data` `[{label, values[], tip, max}]`, `series` `[{label, color}]` (ink + lilás), `ticks` (4 rótulos), `height` (200), `barMax` (22).
- Barras com 30% de largura, gap 5, raio `5 5 0 0`.

**ChartLegend**: quadrados de 10px com raio 3, 12px, gap 14.

**Donut**
- Props: `value` 0–1, `size` (148), `stroke` (16), `label`, `caption`, `color` / `track`.
- Centro: 24/600 + legenda 11,5.

**RankList**
- Props: `items` `[{rank, icon, name, pct, value, sub}]`, `onItemClick`.
- Grid `22px 38px 1fr auto`, barra violeta de 5px, padding 9/4.

### 10.5 navigation/

**Sidebar**
- Props: `groups` `[{label, items: [{key, label, icon, badge}]}]`, `active`, `onNavigate`.
- 264px ink. Rótulo de grupo 11,5 `#83829a` (padding 16/12/6).
- Itens de 38px, raio 8, ícone 19, gap 12. Chevron de 14px só no ativo. Badge violeta para contagem.

**Topbar**
- Props: `crumb`, `title`, `onBack` (botão contornado lg), `user` `{name, role}`, `unread`, `onBell`, `onProfile`, `actions`.
- Breadcrumb 12 `#8a8999`, título 22/600.
- Divisória vertical 1×34 `#e4e3ea` com margem 0/10. Chip do usuário: avatar 40 + nome 13,5/600 + perfil 11,5.

**TabBar**
- Props: `tabs` `[{key, label, icon, count}]`, `active`, `onChange`.
- Faixa ink com raio 10 e padding 6. Tabs de 40px, raio 7, ícone 18, gap 9, rolagem horizontal.

**FilterMenu**
- Props: `label`, `icon`, `options`, `value` ('' = sem filtro), `onChange`, `allLabel` ("Todos" ou "Todas").
- Botão de 42px. Menu na posição top 48, mín. 220, raio 10, padding 6, itens de 36.
- O menu abre alinhado à **direita** do botão, porque o filtro costuma ficar perto da borda direita da tela. Fecha ao escolher, com Esc ou clicando fora.

**Stepper**
- Props: `steps` `[{label, sub, state: done|error|todo}]`, `progress` (0–100), `color`.
- Trilho de 3px em top 14. Passos de 30px: done = violeta com check; error = `#e5484d` com x; todo = branco com borda `#c9c8d3`.
- Mín. 120 por passo. As pontas alinham à esquerda e à direita.

### 10.6 feedback/

**Modal**
- Props: `title`, `subtitle`, `onClose`, `footer`, `width` (600), `inline`.
- Cabeçalho 22/24/6, corpo 18/24, rodapé 14/24/22 com borda `#f0f0f4`.
- Altura máx. 92vh, raio 16.

**ConfirmDialog**
- Props: `title`, `description`, `confirmLabel` ("Excluir"), `cancelLabel` ("Voltar"), `onConfirm`, `onCancel`.
- 420px, padding 26, gap 14. Círculo de 48 `#fdecec` com `alert-triangle` 23 `#d1343a`.
- Botões alinhados à direita: "Voltar" (secundário) e "Excluir" (perigo, com `trash3`).
- O diálogo executa a exclusão: "Excluir" mostra o spinner enquanto espera a API. Se a API recusar (por exemplo, 409 de registro vinculado), o diálogo **continua aberto** e mostra a mensagem do backend num aviso de erro, acima dos botões. Só fecha quando a exclusão dá certo ou o usuário volta.

**Drawer**
- Props: `title`, `subtitle`, `badge`, `avatar` ou `icon`, `sections` `[{title, text, items}]`, `footer`, `onClose`.
- 440px. Cabeçalho 24/24/18. Seções 18/0 com overline e divisória `#f3f3f6`.
- Rodapé 16/24: "Fechar" + "Editar" (cada um com flex 1).
- Abre pelo botão "Ver detalhes" (`eye`) da linha. "Editar" fecha o drawer e abre o modal de edição. Fecha com Esc ou clicando fora.

**Toast**
- Prop: `message`.
- Fixo em right 24 / bottom 24. Ink, padding 12/16/12/14, raio 11, círculo verde de 24 com check.
- **Duração: 3s**. Um por vez: o novo substitui o anterior.

**Notice**
| `tone` | Aparência |
|---|---|
| `info` | `#f8f8fa`, raio 9, `info-circle` violeta, 12px `#5d5c6d`, lh 1,5 |
| `tip` | Sem caixa, `bulb` violeta, 12,5 `#3b3a4a` |
| `danger` | `#fdecec` / `#c42f37`, raio 8, padding 10/12, `alert-circle` |
| `danger-on-dark` | `rgba(229,72,77,.15)` / `#ffb3b6` |

**AlertCard**
- Props: `icon`, `tone`, `title`, `description`, `justification`, `category`, `date`, `unread`, `actionLabel`, `onAction`, `onToggleRead`, `compact`, `onClick`.
- **Completo:**
  - Padding 18, gap 12. Bloco de ícone 40, título 14/600.
  - JUSTIFICATIVA recuada 54px (`#f8f8fa`, raio 9, padding 12/14).
  - Rodapé com chip de categoria, "Não visualizado" / "Visualizado", ghost "Marcar como lido" e primário xxs com a ação.
- **Compacto:** borda `#f0eff4`, raio 10, padding 12, bloco 36, linha "categoria · data".

---

## 11. Classes utilitárias (`ca-*`)

Classes do protótipo para estados de hover, foco e carregamento. **Ainda não existem no projeto:** serão criadas em `src/styles/` quando os componentes que as usam forem implementados, ou substituídas pelas classes equivalentes do Bootstrap.

| Classe | Função |
|---|---|
| `.ca-btn` + `--primary/--secondary/--ghost/--link/--danger/--danger-outline/--inverse/--inverse-outline` + `--lg/--sm/--xs/--xxs/--block` | Base dos botões, com hover e disabled |
| `.ca-iconbtn` + `--md/--lg/--outline/--danger/--on-dark`, `.ca-iconbtn__dot` | Botão de ícone e ponto de não lido |
| `.ca-field-input` + `--outline/--search` | Inputs, selects e textareas, com foco |
| `.ca-row`, `.ca-row--click` | Hover de linha e cursor |
| `.ca-nav-item`, `--active` | Item da sidebar |
| `.ca-tab`, `--active` | Tab da TabBar |
| `.ca-menu-item` | Item de dropdown |
| `.ca-skel` | Shimmer |
| `.ca-spinner` | Spinner branco 16px |

A base global (box-sizing, Poppins 13,5px no `body`, cor do texto, placeholder `#a3a2b3`, links violeta com hover ink e sublinhado) vem do reboot do Bootstrap, configurado pelas variáveis de `src/styles/_bootstrap.scss`.

---

## 12. Navegação

### 12.1 Sidebar (6 grupos)
| Grupo | Itens (ícone) |
|---|---|
| Comercial | Vendas (`shopping-cart`) · Clientes (`users`) · Produtos (`package`) · Serviços (`tool`) |
| Estoque | Visão geral (`building-warehouse`) · Movimentações (`arrows-exchange`) · Fornecedores (`truck`) |
| Financeiro | Despesas (`receipt-2`) · Relatórios (`chart-bar`) |
| Inteligência | Alertas e recomendações (`sparkles`) + contador de não lidos |
| Administração | Categorias (`tags`) · Usuários (`user-shield`) |
| Conta | Meu perfil (`user-circle`) · Sair (`logout`) |

### 12.2 Topbar e breadcrumb
- O breadcrumb é o nome do grupo; em subtelas, "Grupo · Tela" (ex.: "Comercial · Vendas").
- Subtelas mostram o botão voltar (38px, contornado, `arrow-left`), definido pelo `voltar` nos `data` da rota: hoje, Nova venda e Detalhe da venda, com o breadcrumb "Comercial · Vendas". Formulário e detalhe de produto e cliente viraram modal e drawer.
- O sino leva a Alertas e mostra o ponto vermelho quando há não lidos. O chip do usuário leva ao Perfil.

### 12.3 Abas
- **Estoque:** a TabBar de navegação (`app-abas-navegacao`: Visão geral `building` · Movimentações `arrow-left-right` · Fornecedores `truck`) fica no topo das três telas e navega entre elas.
- **Clientes, Vendas, Categorias e Relatórios:** a TabBar filtra a própria lista.

---

## 13. Padrões de tela

### 13.1 Login
- Fundo `--login-backdrop`. Card de até 440px, raio 36, padding 52/48/48, gap 18, `shadow-auth`.
- Conteúdo:
  - Logo lg padrao.
  - Título "Entre em sua conta" (24/600).
  - Subtítulo "Seja bem-vindo(a). Informe seus dados de acesso." (13,5 muted).
  - E-mail e Senha (outline 44, senha com olho).
  - Checkbox "Lembrar login". Marcado, a sessão continua ao fechar e reabrir o navegador. Desmarcado (padrão), a sessão termina ao fechar o navegador.
  - Botão lg block "Entrar" ("Entrando…" + spinner, botão desabilitado durante a requisição).
- **Sem "Esqueceu a senha?":** não existe recuperação de senha pelo próprio usuário. Quem redefine a senha é o administrador (RF-26).
- Erro da API: Notice danger acima do botão, com a mensagem devolvida pelo backend ("E-mail ou senha inválidos", "Usuário inativo"). Servidor indisponível: "Não foi possível conectar ao servidor. Tente novamente em instantes.".

### 13.2 Dashboard
O Dashboard não entra agora: o item foi tirado do menu lateral em 07/12/2026 e volta quando a tela for feita (o backend do painel gerencial ainda não existe). A especificação abaixo continua valendo para essa tela.

1. Linha de contexto: "Resumo do desempenho da loja · atualizado hoje às 15:42" + segmentado (7 dias · 30 dias · 12 meses) + chip de período com `bi-calendar` (40px, borda `#dedde6`).
2. KPIs: Faturamento (info) · Despesas (rose, delta danger quando sobe) · Vendas realizadas (blue) · A receber (warning).
3. "Evolução do faturamento" (LineChart, com "Total no período" 18/600 no slot do cabeçalho) + "Recebimentos" (Donut, legenda recebido/pendente, botão secundário "Ver vendas com pagamento pendente").
4. "Receitas x despesas" (BarChart, 6 meses, linha "Resultado de novembro" em verde) + "Produtos mais vendidos" (RankList top 5, link "Ver relatório").
5. "Vendas recentes" (tabela simples: Venda · Cliente · Total · Pagamento) + "Alertas inteligentes" (contador suave "n não lidos" + 3 AlertCards compactos).

### 13.3 Telas de lista (padrão comum)
1. TabBar, opcional.
2. KPIs, opcional (Estoque, Despesas, Relatórios).
3. Barra de ferramentas, nesta ordem:
   - Busca (`flex: 1 1 280px`, `bi-search`).
   - FilterMenus.
   - Botão secundário.
   - Primário à direita.
4. `Card flush` + DataTable + Pagination ("Exibindo 1–10 de N" e "Itens por página").
   - Ordem padrão: **cadastro mais recente primeiro** (`sort=id,desc`, já incluído em `parametrosDeListagem`, em `src/app/core/utils/paginacao.ts`).
5. Ações de linha:
   - Ver detalhes `eye`, Editar `pencil` (`#6b6a7c`), Excluir `trash3` (`#d1343a`).
   - Excluir abre o ConfirmDialog.

| Tela | Abas | Filtros | Botões | Colunas |
|---|---|---|---|---|
| **Produtos** | — | Categoria (opções da API, inclusive as inativas, marcadas "(inativa)") · Situação; a busca procura pelo nome. "Disponibilidade" fica para quando a API filtrar por estoque | Adicionar | Produto (ícone `box-seam`, nome e identificador curto `#A1B2C3D4`) · Categoria · Preço (à direita, em negrito) · Estoque ("12 un." com o badge da situação do estoque abaixo) · Mínimo · Situação · Cadastro. Ações: ver detalhes, editar e excluir (só ADMIN) |
| **Serviços** | — | Categoria (opções vindas da API, inclusive as inativas, marcadas "(inativa)") · Situação | Adicionar | Serviço (ícone e nome) · Descrição (até 2 linhas, com "…") · Categoria · Preço (à direita, em negrito) · Situação · Cadastro. Ações: ver detalhes, editar e excluir |
| **Clientes** | Todos · Pessoa física · Pessoa jurídica (com contador, que acompanha a busca e a situação) | Situação; a busca procura por nome, CPF ou CNPJ | Adicionar | Nome e contato (avatar, nome e e-mail ou "Sem e-mail") · CPF / CNPJ (formatado, com o tipo de pessoa abaixo) · Telefone · Cidade / UF · Situação · Cadastro. O tipo fica abaixo do documento, e não numa coluna própria, para sobrar espaço para o nome. Ações: ver detalhes, editar e excluir (só ADMIN) |
| **Vendas** | Todas · Concluídas · Canceladas · Pagamento pendente (só as concluídas), com contador que acompanha os filtros | Cliente (no lugar da busca, que a API não tem) · Período · Responsável (só ADMIN) | Nova venda | Data e hora · Cliente (avatar e nome) · Itens · Responsável · Total (riscado na cancelada) · Pagamento (Pago `success` / Pendente `warning`) · Situação (Concluída `success` / Cancelada `danger`). A venda não tem código: é identificada pela data e pelo cliente. Ação: ver detalhes (abre `/vendas/:id`) |
| **Estoque** | Visão geral · Movimentações · Fornecedores | Situação do estoque (Normal, Estoque baixo, Sem estoque) · Categoria (só as que têm produto ativo); a busca procura por nome, identificador ou categoria, sem diferenciar acentos | Registrar saída (secundário) · Registrar entrada (primário), que abrem o modal de movimentação no tipo escolhido | Produto (nome e identificador curto) · Categoria · Quantidade atual ("12 un.", situação colorida e barra de 5px até 2× o mínimo) · Mínimo · Valor em estoque (preço de venda × quantidade). Só produtos ativos; KPIs, filtros, ordenação e paginação são calculados no navegador |
| **Movimentações** | (abas de Estoque) | Produto · Tipo · Período · Responsável (só ADMIN, que pode listar usuários); sem busca | Registrar movimentação | Data e hora · Produto · Tipo (badge Entrada `success` / Saída `danger`) · Quantidade (+verde / −vermelho) · Fornecedor (ou "—") · Responsável. Sem coluna de ações nem drawer: movimentação não é editada nem excluída. "Origem/documento" fica de fora porque a API não guarda a origem |
| **Fornecedores** | (abas de Estoque) | UF (27 estados, "Todas") · Situação; a busca procura por razão social ou CNPJ | Adicionar | Razão social (ícone `truck`) · CNPJ (formatado, sem quebra) · Telefone (formatado) · Cidade / UF · Situação · Cadastro. Ações: ver detalhes, editar e excluir (só ADMIN) |
| **Despesas** | — | Categoria · Período · Pagamento | Nova despesa | Despesa · Valor · Data da despesa · Data do pagamento · Pagamento · Responsável |
| **Categorias** | Todas · Produtos · Serviços · Despesas (com contador) | Situação | Nova categoria | Categoria (ícone do tipo, nome e descrição) · Tipo (badge: Produto `info`, Serviço `blue`, Despesa `rose`) · Situação. Sem "Itens vinculados", que a API não informa |
| **Usuários** (só ADMIN) | — | Perfil · Situação; a busca procura por nome, CPF ou e-mail | Novo usuário | Usuário (avatar, nome e e-mail) · CPF (formatado) · Perfil de acesso (badge dark/neutral) · Situação · Cadastro. Ações: editar, redefinir senha (`key`) e excluir. Na linha do próprio usuário logado aparece "(você)" e só a ação de editar |

KPIs por tela:
- **Estoque:** Produtos ativos (`box-seam`, info, "Em N categorias de produto") · Unidades em estoque (`stack`, blue, "Valor de venda: R$ X") · Estoque baixo (`exclamation-triangle`, warning, "No mínimo definido ou abaixo dele") · Sem estoque (`slash-circle`, danger, "Reposição urgente"). A tabela é ordenada pela razão estoque/mínimo (sem estoque primeiro), com a ação rápida `plus-square` violeta "Registrar entrada" e "Ver detalhes" (drawer do produto sem o botão Editar). O valor em estoque usa o preço de venda, porque o produto não tem custo.
- **Despesas:** Total no período · Despesas pagas · Despesas pendentes · Variação mensal.

O clique na linha abre:
- Produto → detalhe do produto.
- Venda → detalhe da venda.
- Cliente, fornecedor, serviço, despesa e movimentação → Drawer.
- Categoria e usuário → modal de edição.

### 13.4 Relatórios (`/relatorios`, só ADMIN)
Decidido em 07/12/2026: a tela tem as 3 abas que o backend atende. As outras do protótipo (Vendas, Despesas, Estoque, Comparativo) ficam pendentes até existirem os relatórios na API.

- **TabBar:** Faturamento (`GET /api/relatorios/faturamento`) · Mais vendidos (`/produtos-mais-vendidos`) · Curva ABC (`/curva-abc`).
- **Período único** para as 3 abas, no topo: atalhos Este mês · Últimos 3 meses · Últimos 6 meses · Últimos 12 meses · Este ano + Personalizado (De/Até). Padrão: **Últimos 12 meses**. O front sempre envia `dataInicio` e `dataFim` (cada relatório tem um padrão diferente no backend).
- Cada aba segue a sequência KPIs → card com gráfico (Chart.js) → tabela. Sem vendas no período, a aba mostra a mensagem da API ("Nenhuma venda concluída no período informado").

| Aba | KPIs | Gráfico | Tabela |
|---|---|---|---|
| Faturamento | Faturamento · Vendas concluídas · Ticket médio · Melhor dia (ou mês) | Barras do faturamento **por dia** em períodos de até 62 dias e **por mês** acima disso (somado no front) | Dia ou Mês · Vendas · Ticket médio · Faturamento, na mesma granularidade do gráfico |
| Mais vendidos | Unidades vendidas · Valor vendido · Produtos vendidos | Barras horizontais com as unidades dos **10 primeiros** | Todos os produtos (posição · produto · unidades · valor vendido · nº de vendas), paginados no navegador, 10 por página |
| Curva ABC | Classe A · Classe B · Classe C (quantidade de produtos e % do valor) · Valor total | Participação de cada produto com a participação acumulada (linha) | Posição · Produto · Quantidade · Valor vendido · Participação · Acumulada · Classe (A = dark, B = info, C = neutral), com a justificativa da API. A regra da API aparece numa nota |

### 13.5 Nova venda (`/vendas/nova`)
- **Coluna esquerda** (`1 1 560px`):
  - Card de catálogo: busca + segmentado (Todos · Produtos · Serviços) + título overline "Catálogo" / "Resultados da pesquisa". Mostra todos os produtos e serviços ativos em ordem alfabética (sem "Mais vendidos": o ranking da API é relatório só do ADMIN). A busca ignora acentos e maiúsculas.
  - Grade de cards de item (`minmax(220px, 1fr)`, rolagem até 420px): bloco 40, nome, "n em estoque" / "Serviço" / "Sem estoque" em vermelho, preço 600, botão + ink de 36. O + fica desabilitado sem estoque ou quando a quantidade na venda chega ao estoque.
  - Card "Itens da venda": Item (com Produto/Serviço abaixo) · Preço unit. · Quantidade (`app-quantidade`, máx. = estoque) · Subtotal · lixeira. Vazio: ícone `cart`, "Nenhum item adicionado".
- **Painel ink "Resumo da venda"** (`app-venda-resumo`, `0 1 360px`, mín. 300, sticky):
  - Seletor de cliente obrigatório: botão de 52px com avatar; menu branco com busca por nome, CPF ou CNPJ e só clientes ativos.
  - Responsável (nome do usuário logado) e Data (hoje).
  - Produtos / Serviços / Total (26/600), calculados só para exibição: o backend recalcula.
  - Situação do pagamento: segmentado escuro Pago · Pendente (Pago por padrão).
  - Notice danger-on-dark: "Selecione o cliente da venda.", "Adicione ao menos um item à venda." ou o erro da API.
  - "Cancelar" (volta para `/vendas`) + "Confirmar venda" (`check`). Sucesso: toast "Venda registrada com sucesso." e abre o detalhe da venda.

### 13.6 Detalhe da venda (`/vendas/:id`)
- **Card de cabeçalho:**
  - Bloco de ícone 46 ink com `receipt`, "Venda para {cliente}" 19/600 + badges de situação e de pagamento, "Registrada em dd/mm/aaaa às hh:mm por {responsável}".
  - Ações: "Marcar como pago" (secundário, `cash`, só em venda concluída e pendente, os dois perfis; toast "Pagamento registrado com sucesso.") e "Cancelar venda" (`perigo-contorno`, `x-circle`, só ADMIN e venda concluída). O cancelamento pede confirmação ("A venda será marcada como cancelada e continuará no histórico. Os itens não voltam para o estoque e o pagamento não é estornado.") e mostra o toast "Venda cancelada.".
  - Etapas: Venda registrada → Venda concluída → Pagamento recebido (check verde quando feita, número cinza quando pendente). Cancelada = segunda etapa "Venda cancelada" em vermelho.
- **Corpo:**
  - Card "Itens comercializados" (Item · Tipo · Preço unit. · Qtd. · Subtotal), com "n itens · n unidades" no cabeçalho e Produtos / Serviços / Total da venda (20/600, riscado se cancelada) à direita.
  - Lateral (340px): card "Cliente" (avatar 44, nome, tipo de pessoa e InfoList com CPF/CNPJ, Telefone, E-mail, Cidade / UF) e card "Informações da venda" (Data, Responsável, Situação, Pagamento).
- Venda inexistente: card "Venda não encontrada" com "Voltar para vendas".

### 13.7 Formulário de produto
O formulário do produto é um modal (§14.1), como nas outras telas, e não uma página separada.

### 13.8 Detalhe do produto
O detalhe do produto é um drawer (§14.3). A página abaixo é a referência do protótipo, guardada para uma versão futura.
- **Painel ink (320):**
  - Área de imagem de 170px `rgba(255,255,255,.06)` com ícone 72.
  - Nome 17/600 + descrição `#c9c8d8`.
  - InfoList inverse.
  - "Editar" (branco, 40px) + lixeira contornada `#ff9a9e`.
- **Conteúdo:**
  - Estatísticas em cards 16/18 com valor 20/600.
  - Card "Nível de estoque": badge, "Registrar saída" / "Registrar entrada" xs, ProgressBar de 12 com marcador do mínimo, escala "0 un. · Mínimo · ideal", Notice tip.
  - Card "Movimentações recentes": Data · Tipo · Qtd. · Origem/fornecedor · Responsável.

### 13.9 Formulário de cliente
O formulário do cliente é um modal (§14.1), como o de fornecedores, e não uma página separada.

### 13.10 Alertas e recomendações
- Container: borda, raio 14, flex-wrap.
- **Trilho de categorias (290):**
  - Categorias: Todos · Estoque · Reposição · Despesas · Tendências · Oportunidades.
  - Cada uma tem círculo de 36, título 13,5/600, sub 11,5 e contador violeta.
- **Lista** (fundo `#fcfcfd`):
  - Cabeçalho: título + "n não lido(s) · gerados automaticamente a partir de vendas, estoque e despesas" + Switch "Somente não lidos" + "Marcar todos como lidos" (secundário xs `checks`).
  - AlertCards completos. Vazio = "Tudo em dia por aqui" (success).

### 13.11 Meu perfil
- **Painel ink (320, padding 28/24):**
  - Avatar 96 (32/600), nome 18/600, e-mail.
  - Chip de perfil (`shield-check`, `rgba(169,150,240,.18)` / `#d6ccfa`).
  - InfoList: CPF · Membro desde · Situação (`#8be0ae`).
  - "Sair do sistema" (inverse-outline 42).
- **Card "Informações pessoais":** Nome · E-mail · CPF (`lock`) · Perfil (`lock`). Nota "CPF e perfil de acesso só podem ser alterados por outro administrador." + "Salvar alterações".
- **Card "Alterar senha":**
  - Link "Mostrar senhas" com olho.
  - Campos: Senha atual · Nova senha · Confirmar.
  - Requisitos ao vivo: "Mínimo de 8 caracteres", "Uma letra maiúscula", "Um número", "Confirmação igual à nova senha" (verde com check quando atendido).
  - Notice danger em caso de erro.
  - "Atualizar senha" (`key`).

---

## 14. Modais, drawers e diálogos

### 14.1 Modais de cadastro (Modal 600, grid 2 colunas)
| Modal | Subtítulo | Campos (* obrigatório, ⟷ ocupa 2 colunas) |
|---|---|---|
| Nova/Editar categoria | Classifique produtos, serviços e despesas. | Nome* · Tipo de categoria* (Produto/Serviço/Despesa) · Situação · Descrição ⟷ (textarea) |
| Novo/Editar produto | Dados comerciais e controle de estoque do produto. | Nome do produto* ⟷ · Categoria* (só ativas; na edição, a atual aparece mesmo inativa, marcada "(inativa)", RN-22) · Preço de venda* · Estoque inicial (em branco = 0; na edição vira "Quantidade em estoque*") · Estoque mínimo* · Situação e Data de cadastro (só na edição) · Descrição* ⟷ (até 1000 caracteres, com contador, RN-01). Se o produto já tem movimentações, a quantidade fica bloqueada com a nota (`lock`) "O produto já possui movimentações. Altere a quantidade em estoque por uma movimentação." (RN-21) |
| Novo/Editar serviço | Serviços não possuem controle de estoque. | Nome do serviço* ⟷ · Categoria* (só ativas; na edição, a atual aparece mesmo inativa, marcada "(inativa)", RN-22) · Preço (R$)* · Situação e Data de cadastro (só na edição) · Descrição* ⟷ (até 1000 caracteres, com contador) |
| Novo/Editar usuário | Defina os dados de acesso e o perfil do usuário. | Nome completo* ⟷ · CPF* (com máscara) · Perfil de acesso* · E-mail* ⟷ · Senha* e Confirmar senha* com a lista de requisitos (só no cadastro) · Situação e Data de cadastro (só na edição). Na própria conta, Perfil e Situação ficam bloqueados, com a nota "Você não pode alterar o próprio perfil de acesso nem a própria situação." |
| Redefinir senha (RF-26) | Defina uma nova senha para {nome}. As sessões abertas dele serão encerradas. | Nova senha* · Confirmar senha* · lista de requisitos. Modal de 520px, botão "Redefinir senha" (`key`). Não aparece para o próprio usuário logado, que troca a senha em "Meu perfil" |
| Nova/Editar despesa | Registre despesas administrativas e operacionais. | Descrição* ⟷ · Categoria* · Valor (R$)* · Data da despesa* · Data do pagamento · Situação do pagamento* · Usuário responsável |
| Novo/Editar cliente | Dados cadastrais, contato e endereço. | Modal de 680px em três grupos. **Dados cadastrais:** Tipo de pessoa (`app-segmentado`: Pessoa física `person` / Pessoa jurídica `building`) ⟷ · Nome completo ou Razão social* ⟷ · CPF ou CNPJ* (máscara e validador conforme o tipo; na pessoa jurídica ocupa as duas colunas e tem o botão "Consultar CNPJ") · Situação e Data de cadastro (só na edição). Trocar o tipo limpa o documento. **Contato:** E-mail · Telefone*. **Endereço:** `app-campos-endereco`. Botão "Salvar cliente" |
| Novo/Editar fornecedor | Dados cadastrais, contato e endereço. | Modal de 680px em dois grupos com título em overline. **Dados cadastrais:** Razão social* ⟷ · CNPJ* ⟷ (com máscara e o botão "Consultar CNPJ") · E-mail · Telefone* · Situação e Data de cadastro (só na edição). **Endereço:** CEP* (preenchimento automático) · Número* · Logradouro* ⟷ · Complemento · Bairro* · Cidade* · UF* (select). Os campos ficam separados porque a API recebe cada um deles |

Rodapé: "Cancelar" + primário ("Salvar alterações" ou "Cadastrar"). A edição de usuário não tem campos de senha, porque a API não altera a senha na edição: a senha de outro usuário muda pelo modal "Redefinir senha".

### 14.2 Registrar movimentação (modal 880, raio 18)
Implementado em `features/movimentacoes/movimentacao-form/` como abaixo, com estas diferenças: sem os campos Data e Observação (a API registra a data do momento e não guarda observação); Fornecedor opcional nos dois tipos, só com fornecedores ativos (a regra do sistema permite fornecedor em entrada e saída); Produto só com produtos ativos, com o saldo ao lado do nome. O modal abre no produto do filtro de Produto da lista, se houver, ou no primeiro produto ativo. As setas do painel percorrem os produtos de forma circular. Saída maior que o saldo mostra "Saldo insuficiente. Estoque atual: X un." na quantidade e não chama a API. Toast: "Movimentação registrada com sucesso.". A nota mostra o e-mail do responsável (o token não traz o nome).
- **Painel ink (290):**
  - Navegação de produto (chevrons 30) e área de imagem de 150px com ícone 64.
  - Nome 15,5/600, InfoList (Identificador · Estoque atual · Estoque mínimo).
  - "Cancelar" (contornado .3) + "Salvar" (branco).
- **Formulário:**
  - Título 19/600 + fechar.
  - Segmentado block md: Entrada (`arrow-down-left`) / Saída (`arrow-up-right`).
  - Card interno (padding 16, grid 2 col): Produto ⟷ · Quantidade* · Data · Fornecedor* ⟷ (só na entrada) · Observação ⟷ · "Estoque após" (`atual → depois un.`) · Status do estoque (StaticField com tom).
  - Notice danger e nota "Responsável pelo registro: …" (12 `#8a8999`).

### 14.3 Drawers de detalhe
| Registro | Cabeçalho | Seções |
|---|---|---|
| Cliente | Ícone (`person` ou `building`) · tipo de pessoa · situação | Dados cadastrais (CPF ou CNPJ, Data de cadastro) · Contato · Endereço · Últimas compras (as 5 vendas mais recentes: data e hora, quantidade de itens, total e badge Pago `success` / Pendente `warning` / Cancelada `danger`, com o total riscado; "Nenhuma compra registrada." quando não há) |
| Fornecedor | Ícone `truck` · "Fornecedor" · situação | Dados cadastrais (CNPJ, Data de cadastro) · Contato (Telefone, E-mail ou "Não informado") · Endereço (CEP, Logradouro com número, Complemento se houver, Bairro, Cidade / UF). "Entradas recentes" fica para quando a API filtrar movimentações por fornecedor |
| Produto | Ícone `box-seam` · categoria · situação | Estoque (Quantidade atual, Estoque mínimo, Situação do estoque) · Informações (Categoria, Preço de venda, Data de cadastro, Identificador com o UUID completo) · Descrição · Movimentações recentes (as 5 mais recentes: data e hora, fornecedor ou "Sem fornecedor" · responsável, e a quantidade em verde "+10 un." na entrada ou vermelho "−3 un." na saída) |
| Serviço | Ícone · "Serviço" · situação (sem código: o modelo não tem) | Informações (Categoria, Preço, Data de cadastro, Controle de estoque: "Não se aplica") · Descrição (texto) |
| Despesa | Ícone · categoria · Pago/Pendente | Informações da despesa |
| Movimentação | (não implementado: a linha da tabela já mostra todos os dados da movimentação) | — |

### 14.4 Confirmação de exclusão
Abre por cima de qualquer camada (z 60). Título "Excluir registro?", texto com o nome entre aspas curvas, botões "Voltar" + "Excluir". Depois de confirmar, mostra o toast "Registro excluído com sucesso.".

---

## 15. Validação e mensagens

- **Quando valida:** a tela abre sem erros. Os erros aparecem na primeira tentativa de envio e, a partir daí, acompanham a digitação: o erro de um campo some assim que o valor fica válido e muda de mensagem se o problema mudar (ex.: de "Informe seu e-mail." para "Informe um e-mail válido.").
- **Erro de campo:** `ring-error` em volta do controle + mensagem 12px `#c42f37` abaixo. A mensagem padrão é "Campo obrigatório.".
- **Erro de formulário ou regra:** `Notice tone="danger"` acima das ações ("danger-on-dark" em painel ink).
- **Login:** e-mail com formato válido e senha preenchida. Credencial inválida → Notice danger.
- **Venda:** pelo menos 1 item e cliente selecionado. A quantidade é limitada ao estoque e produtos sem estoque não podem ser adicionados.
- **Senha:** os quatro requisitos ao vivo (§13.11). Confirmação diferente → "As senhas não coincidem.".
- **Sucesso:** toast de 3s e volta para a lista ou o detalhe.
- **Status de estoque calculado:**
  - `est = 0` → Sem estoque (danger).
  - `est < mínimo` → Estoque baixo (warning).
  - Caso contrário → Disponível (success).

---

## 16. Acessibilidade

- **Contraste:** o texto principal `#1d1c2b` e o muted `#6b6a7c` passam de 4,5:1 sobre branco. O fg de cada tom tem contraste AA sobre o próprio bg. Use `#8a8999` e `#a3a2b3` só para texto auxiliar ou desabilitado. Sobre ink, use `#c9c8d8` ou mais claro para texto informativo; `#83829a` só para rótulos de grupo.
- **Botões só com ícone:** `title` obrigatório em pt-BR. O `IconButton` também o usa como `aria-label`.
- **Logo:** `Seal` tem `role="img"` e `aria-label` ("Comércio Ágil"). Em `<img>`, use `alt="Comércio Ágil"`.
- **Switch:** `role="switch"` + `aria-checked`.
- **Formulários:** o label envolve o controle (`<label>` do Field), e o asterisco indica campo obrigatório.
- **Teclado:** todos os controles são `<button>`, `<input>` ou `<select>` nativos, então recebem foco. Os anéis de foco seguem o §7.
- **Lacuna conhecida:** o mockup não define foco visível para botões nem fechamento por `Esc` em modais e drawers. Implemente em produção usando `--ring-focus`.

---

## 17. Responsividade

- O mockup não define breakpoints. O layout é **fluido** e foi pensado para desktop a partir de 1280px.
- Linhas de cards e grids de KPI quebram naturalmente (flex-wrap / auto-fit).
- Tabelas têm `min-width` (820–1140) e rolam na horizontal dentro do card. A TabBar também rola na horizontal.
- O drawer usa `max-width: 100vw`. Modais têm padding externo de 20 e `max-height` de 92–94vh com rolagem.
- A sidebar é fixa em 264px. **Lacuna conhecida:** não há versão recolhida ou mobile definida. Se for necessária, ela precisa ser desenhada.

---

## 18. Arquivos

Arquivos do design system no projeto (`comercioagil-web/`):

```
src/styles.scss                    ponto de entrada: tokens, Bootstrap e Bootstrap Icons (só @use)
src/styles/tokens/                 _fonts · _colors · _typography · _spacing · _radii · _shadows · _motion (_index junta todos)
src/styles/_bootstrap.scss         variáveis do Bootstrap com os valores do design system + import do Bootstrap
src/styles/fonts/                  Poppins 300–700 (woff2)
public/brand/                      favicons e logos SVG (simbolo · horizontal · vertical · nome, nas quatro versões)
src/app/shared/                    componentes reutilizáveis do §10, criados conforme as telas precisarem
```

Cada tela tem o próprio `.scss`, com estilo isolado, e usa os tokens com `var(--...)`.

O protótipo original (pacote "Comércio Ágil - Design System" do claude.design, com os componentes React, o kit clicável e o mockup completo) fica fora do repositório e serve apenas como referência visual. As telas descritas no §13–14 que ainda não foram implementadas seguem as medidas deste documento.

