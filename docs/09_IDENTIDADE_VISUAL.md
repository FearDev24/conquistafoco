# 09 — Identidade visual

## Direção oficial: DIORAMA JARDIM SERENO

A identidade combina:

- interface moderna e limpa;
- pixel art aconchegante;
- pequeno jardim fechado por muro;
- Capi como elemento emocional;
- evolução visual lenta;
- natureza, calma e foco sem pressão.

O app não deve parecer um jogo infantil nem um painel corporativo.

## Conceito verbal

**Conquista Foco**  
**Recupere seu tempo. Cultive seu espaço.**

Frases secundárias possíveis:

- “Menos automático. Mais presente.”
- “Seu tempo de volta.”
- “Guarde o pensamento. Volte ao foco.”
- “Um pouco de foco por vez.”

## Diorama

O espaço principal é um jardim horizontal compacto.

### Começo

Visual simples, limpo e intencionalmente pouco decorado:

- muro de pedra/parede clara;
- grama;
- prateleiras vazias;
- caminha básica;
- laguinho básico.

### Evolução

Com o progresso surgem:

- plantas nas prateleiras;
- flores;
- vasos;
- arbustos;
- pequenas estátuas;
- ornamentos;
- novos revestimentos de muro;
- novas aparências de cama e lago.

A evolução deve parecer **o mesmo espaço ficando mais bonito**, e não troca de mapa.

## Mascote

Capi deve transmitir:

- tranquilidade;
- estabilidade;
- gentileza;
- curiosidade leve;
- zero julgamento.

Evitar expressão exageradamente infantil ou olhos gigantes de mascote genérica.

## Ícone — direção atual

Referência conceitual em `/references/icon_concept.png`.

Elementos:

- Capi como foco principal;
- elemento de planta/crescimento;
- referência visual discreta a tempo/foco;
- formas simples o suficiente para leitura em tamanho pequeno.

O ícone final da Play Store não deve conter texto.

## Paleta principal

| Papel | Cor |
|---|---|
| Verde principal | `#356859` |
| Verde suave | `#9EC5A3` |
| Creme de fundo | `#F4ECDD` |
| Marrom madeira | `#765846` |
| Dourado suave / destaque | `#E7B665` |
| Texto escuro | `#24312C` |
| Erro/atenção suave | `#B95F55` |
| Superfície clara | `#FFF9EF` |

O pixel art pode usar variações próximas para iluminação, muro, grama, água e Capi.

## Tipografia

### UI

Preferir tipografia moderna e altamente legível:

- Nunito Sans;
- Atkinson Hyperlegible;
- ou Roboto.

### Fonte pixel

Usar apenas em pequenos elementos opcionais do diorama, nunca em textos longos ou configurações.

## Interface x arte

### Interface

- moderna;
- limpa;
- cards arredondados;
- textos legíveis;
- ícones simples;
- poucos CTAs.

### Diorama

- pixel art;
- acolhedor;
- horizontal;
- detalhes suficientes para personalidade, mas sem poluição visual;
- animação concentrada principalmente na Capi.

## Movimento

UI:

- transições discretas;
- nada piscando continuamente;
- haptics opcionais.

Capi:

- movimentos lentos;
- caminhada curta;
- dormir;
- nadar;
- sentar;
- reação feliz breve.

Diorama:

- objetos decorativos permanecem estáticos na V1;
- efeitos ambientais opcionais devem ser mínimos.

## Linguagem da interface

Tom:

- calmo;
- curto;
- não paternalista;
- não clínico;
- não punitivo.

### Bom

> “Você está há 20 min por aqui.”

> “Quer voltar ao foco?”

> “Guardei isso. Pode voltar.”

> “Hoje foram 32 min a menos que sua média.”

### Evitar

> “Você falhou de novo.”

> “Pare agora!”

> “Seu vício está piorando.”

> “Capi está triste porque você não focou.”

## Screenshots de loja — direção futura

1. “Veja onde seu tempo está indo.”
2. “Receba um toque antes de se perder no feed.”
3. “Comece uma sessão de foco.”
4. “Enquanto você foca, Capi descansa.”
5. “Tire pensamentos da cabeça em segundos.”
6. “Cultive seu espaço com o tempo que você conquista.”

## Referência visual do estado inicial

Usar `/references/diorama_initial_reference.png` somente como **referência de composição e atmosfera**.

Na implementação, Capi deve ser separada e objetos desbloqueáveis não devem ser achatados permanentemente no background.

## Composição da Home — decisão congelada

- aplicativo em portrait;
- diorama ocupa aproximadamente metade superior;
- panorama completo tem aproximadamente 2× a largura visível;
- usuário pode deslizar apenas horizontalmente;
- a interface/timer permanece estável e não acompanha o pan do mundo;
- o estado inicial deve ser visualmente simples para que a evolução por decoração seja evidente.

