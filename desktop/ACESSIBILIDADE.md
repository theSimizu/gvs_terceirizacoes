# Aparência e acessibilidade visual

Os controles ficam no topo no login e cadastro; na área autenticada, compartilham uma faixa compacta com a marca, alinhados à direita. As mudanças são imediatas: trocar a aparência não recarrega a página nem substitui o formulário em edição.

| Controle | Comportamento |
|---|---|
| Tema | Claro ou escuro |
| A− e A+ | Texto entre 80% e 200%, em passos de 10% |
| Acessibilidade → Alto contraste | Reforça texto, contornos e foco |
| Paleta alternativa | Usa azul, laranja e roxo nos status/gráficos e muda o destaque dos botões; os status continuam escritos por extenso |
| Reduzir animações | Reduz efeitos decorativos; a atualização de dados dos gráficos permanece sem animação para estabilizar escala e cores |
| Restaurar padrão | Tema claro, texto em 100% e opções adicionais desmarcadas |

Use Tab e Shift+Tab para percorrer os controles; Enter ou Espaço os acionam conforme o tipo do controle. O foco tem contorno visível ao usar o teclado; o contorno de navegação é ocultado ao clicar com o mouse, preservando os indicadores de edição dos campos. Os atalhos Ctrl+mais/Ctrl+menos ajustam a fonte; Ctrl+0 restaura somente o tamanho do texto, e Ctrl+vírgula abre as opções de acessibilidade.

As preferências ficam em `%USERPROFILE%/.gvs-terceirizacoes/appearance.properties`, separadas da configuração do servidor e da sessão. O arquivo contém apenas tema, porcentagem da fonte e as três opções visuais. Vale para esse computador, inclusive antes de entrar; não é uma configuração da conta nem do banco. Se não for possível gravar o arquivo, a escolha continua ativa na sessão e uma mensagem informa o problema. Arquivo ausente ou inválido usa o padrão sem impedir a abertura.

A partir de 150%, o acesso usa uma disposição compacta e o painel empilha indicadores e gráficos. A lateral fica fixa e não rola com o conteúdo. Com fonte a partir de 150% ou altura inferior a 620 px, ela usa ícones com nomes acessíveis e dicas de texto para manter todas as seções alcançáveis. Área principal e formulários continuam podendo rolar quando necessário. O painel de acessibilidade usa duas colunas sem rolagem interna. As escolhas também são aplicadas aos modais e alertas. A barra nativa da janela continua seguindo o Windows.

## Como foi implementado

- `UiSettings`: valores e limites das escolhas.
- `UiPreferences`: carregamento, gravação e atualização das telas abertas. Uma gravação temporária seguida de substituição preserva o arquivo anterior se a preparação falhar.
- `AppearanceControls`: barra de controles, atalhos e painel de opções.
- `preferences.css`: paletas e indicadores de foco. Os outros estilos usam cores semânticas e tamanhos de texto relativos.
- `AuthLayout`, `AppShell` e `DialogDesign`: adaptação dos layouts e integração das preferências.
- `DashboardPage`: gráficos com categorias/quantidades em texto e controle da animação.

O PNG original da marca foi preservado. Sua superfície de apresentação mantém contraste nos dois temas; o restante da interface muda de paleta.

## Referências e limites

A suíte passou com **147 testes**, sem falhas, erros ou testes ignorados. Os testes novos verificam persistência e restauração das preferências, arquivo inválido, falha de gravação, limites da fonte, atalhos, preservação de texto digitado e ampliação efetiva do texto até 200%. Amostras de orientação, botão e status tiveram contraste mínimo de 4,5:1 conferido nas oito combinações de tema, alto contraste e paleta alternativa; isso não cobre todos os elementos da aplicação.

Em prévia isolada, foram conferidos a tela de entrada e o painel de acessibilidade com tema escuro, alto contraste, paleta alternativa e fonte em 200%. O restante das combinações e formulários ainda precisa de revisão visual completa.

A orientação de identificar informação também por texto vem de [Uso de cor — W3C](https://www.w3.org/WAI/WCAG22/Understanding/use-of-color.html). A ampliação até 200% e o foco visível usam como referências [Redimensionamento de texto](https://www.w3.org/WAI/WCAG22/Understanding/resize-text.html) e [Foco visível](https://www.w3.org/WAI/WCAG22/Understanding/focus-visible.html). Os recursos de estilos seguem a [referência CSS do JavaFX 25](https://openjfx.io/javadoc/25/javafx.graphics/javafx/scene/doc-files/cssref.html).

Essas referências orientam as decisões; não representam certificação WCAG deste aplicativo desktop. A paleta alternativa não simula nem corrige todos os tipos de daltonismo. Ainda são necessários testes com pessoas com diferentes necessidades, tecnologias assistivas e monitores. Em particular, o uso com leitor de tela e a ausência de cortes em todos os formulários/combinações de escala precisam de validação própria.

## Revisão de usabilidade de 29/11/2026

O seletor de tema e seu dropdown usam as superfícies e cores do tema. A paleta alternativa altera também a cor dos botões principais, com teste de mudança efetiva nos modos claro e escuro. O gráfico de ordens não usa rótulos flutuantes: uma legenda com quebra de linha exibe status e quantidades abaixo da pizza. O gráfico de especialidades usa eixo numérico explícito: sem dados fica entre 0 e 1, e atualizações repetidas não fazem a escala crescer. As cores de ordens são associadas ao status, não à ordem de inclusão das fatias. Quantidades continuam disponíveis em texto.

Cards de indicadores aceitam clique, Enter e Espaço e levam à seção correspondente. Calendários de contratos incluem botão Hoje. Erros nos formulários aparecem em aviso modal ligado à janela de edição, sem exigir procurar a mensagem no fim do conteúdo. Botões administrativos têm fundo/borda. Quando as colunas não cabem, a listagem apresenta registros com os campos identificados e ações completas, sem exigir rolagem horizontal. Em janelas largas, mantém tabelas com divisórias sutis nos cabeçalhos e padding alinhado ao conteúdo.

As verificações desta revisão foram realizadas por CLI, incluindo controles, CSS e layout JavaFX sem exibir janelas. Uma revisão visual completa com usuários, leitores de tela e diferentes monitores continua necessária; não equivale a certificação de acessibilidade.

## Ajustes da segunda revisão de 29/11/2026

Logo original preservado na interface e no ícone nativo: o ícone é renderizado em superfície quadrada, com escala proporcional e margens, sem esticar o PNG. A lateral mantém navegação fixa; Perfis de acesso sai da lista principal e fica no menu do perfil Administrador, acessível também por teclado. Sobre usa a marca gráfica do GitHub.

A tela de Clientes não cria um segundo ScrollPane: cartões e tabela crescem conforme os registros da página. As demais listagens compartilham ResponsiveTable, que escolhe tabela ou blocos de campos de acordo com o espaço disponível e a fonte. Estado de carregamento também desabilita as ações na apresentação compacta. Cabeçalhos e células usam o mesmo recuo lateral.

Contratos e Auditoria usam o mesmo DateControls, com formato brasileiro e Hoje, preservando o conteúdo nativo do DatePicker. A seleção de cliente/prestador nos contratos pode ser pesquisada por nome, documento e especialidade, sem depender de acentos/pontuação. As ordens têm Limpar para busca e status, além de menus mais largos. O endereço do cliente é exibido nos cartões e pode ser mantido pelo formulário.

Na revisão final, calendários confirmam também o texto digitado antes de gravar; Auditoria tem Aplicar período para confirmar edição manual. Avisos gerais ficam alcançáveis no topo da página. Consultas antigas que terminam depois de uma navegação não substituem resultados atuais; isso preserva também os estados dos controles ao voltar a uma seção.
