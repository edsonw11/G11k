# Pesquisa de mercado: jogo de corrida mobile (Android primeiro)

Data da coleta: 2026-11-28. Escrito em português. Dados brutos e scripts em `raw/`.

Legenda de origem de cada número:
- [BAIXADO] = baixado por script da loja (Google Play ou Apple) e contado/processado por script.
- [LIDO] = li individualmente uma avaliação ou página (citação).
- [MEU CONHECIMENTO] = conhecimento geral meu, NÃO verificado nesta pesquisa. Tratar como hipótese.

## 0. Método e limites (leia primeiro)

- Google Play: segui o método do arquivo `FINANCE-GOAL-1300K/.../F-googleplay-e-passos.md` seção 1: página de detalhes (JSON-LD `ratingValue`/`ratingCount`, mais a faixa "Downloads"), busca da loja para achar o id do pacote, `POST batchexecute` rpc `UsvDTd` para avaliações (ordem 2 = mais recentes, 1 = mais relevantes, paginação por token). Idioma `hl=en&gl=US`. Script: `raw/gp.py`.
- Apple App Store: RSS público `itunes.apple.com/us/rss/customerreviews/page=N/id=<id>/sortby=mostrecent/json` (máximo 10 páginas, ~500 por app) e API de busca do iTunes para ids, nota e contagem. Script: `raw/ios.py`.
- Amostra [BAIXADO]: 19.008 avaliações únicas com texto: 14.323 do Google Play (17 apps; 3 páginas "mais recentes" + 2 "mais relevantes" por app) e 4.685 da App Store (10 apps). Dessas, 5.114 têm 1 a 3 estrelas e 13.894 têm 4 a 5 estrelas. Contagens por app em `raw/gp_review_counts.txt` e `raw/ios_review_counts.txt`.
- Classificação por palavra-chave (regex em `raw/analyze.py`): uma avaliação pode contar em mais de uma categoria; palavras genéricas geram ruído (por exemplo "ad" casa com "add", "lag" casa com controles). Os números são de FREQUÊNCIA NA AMOSTRA, não percentuais da base de usuários. A categoria "energia/timers" tem precisão baixa (muitos falsos positivos); o resto foi conferido por amostragem de citações.
- A amostra mistura "mais recentes" e "mais relevantes": favorece avaliações populares e antigas, e jogos com muita reclamação recente pesam mais.
- Não usei a skill de busca web (as lojas deram o que precisava). Todas as afirmações sobre "estilo de sessão" e "controles" na tabela vêm de [MEU CONHECIMENTO] e estão marcadas.
- Nenhum nome, email ou empresa foi enviado nas requisições (User-Agent genérico de navegador, pausas de 1 a 1,5 s).

Achados de cobertura:
- Real Racing 3: não encontrado na busca da Play nem da App Store nesta data (a busca devolveu outros jogos). Provável retirada das lojas [MEU CONHECIMENTO, não confirmado]. Fora da amostra. Substituí por Asphalt Legends, NFS No Limits, CarX Highway.
- Mario Kart Tour: ainda listado, mas as avaliações recentes dizem que foi ENCERRADO ("This game is shut down as of 09/2026", [LIDO] Play, 1 estrela). Boa lição sobre dependência de servidor (seção 3).
- "Asphalt 9 / Legends Unite": hoje a loja lista "Asphalt Legends - Racing Game" (id `com.gameloft.android.ANMP.GloftA9HM`).
- Acrescentei Traffic Rider, CarX Highway Racing, Retro Highway, Pixel Car Racer, Race Craft (Budge, infantil), Kids Racing, Math Race 3D, Math Racing 2 (iOS) e Birdy bird (clone de Flappy).

## 1. Tabela dos apps

Nota e contagem: Google Play = JSON-LD da página de detalhes [BAIXADO 2026-11-28]; App Store = API de busca do iTunes [BAIXADO]. Downloads = faixa exibida na Play [BAIXADO]. "Sessão" e "controles" = [MEU CONHECIMENTO].

| App | Loja | Nota | Notas (contagem) | Downloads (Play) | Sessão (estilo) | Controles |
|---|---|---|---|---|---|---|
| Hill Climb Racing | Play | 4,28 | 10.525.717 | 1B+ | 1 a 3 min por tentativa, "só mais uma" | 2 botões (gás/freio) |
| Hill Climb Racing | iOS | 4,58 | 139.889 | n/d | idem | idem |
| Hill Climb Racing 2 | Play | 4,49 | 4.719.826 | 100M+ | 1 a 2 min, online com copas | 2 botões |
| Hill Climb Racing 2 | iOS | 4,67 | 188.518 | n/d | idem | idem |
| Traffic Racer | Play | 4,57 | 6.103.697 | 100M+ | 2 a 5 min, rodada contínua | tilt/botões, desvio de tráfego |
| Traffic Racer | iOS | 4,34 | 7.986 | n/d | idem | idem |
| Traffic Rider (extra) | Play | 4,51 | 8.878.867 | 500M+ | missão curta 1 a 3 min | botões, 1ª pessoa |
| Subway Surfers | Play | 4,56 | 41.354.825 | 1B+ | corrida infinita 1 a 5 min | swipe, uma mão |
| Subway Surfers | iOS | 4,64 | 3.889.823 | n/d | idem | idem |
| Asphalt Legends (ex 9) | Play | 4,35 | 2.864.510 | 100M+ | corrida 2 a 4 min + menus longos | toque/tilt, auto-acelera |
| Asphalt Legends | iOS | 4,77 | 1.074.550 | n/d | idem | idem |
| Mario Kart Tour (ENCERRADO) | Play | 4,31 | 2.179.739 | 100M+ | corrida 2 a 3 min | arrastar + toque, uma mão em retrato |
| Mario Kart Tour | iOS | 4,70 | 1.036.861 | n/d | idem | idem |
| Need for Speed No Limits | Play | 4,38 | 5.242.195 | 100M+ | corrida 30 s a 2 min, muitos timers | swipe/toque |
| Need for Speed No Limits | iOS | 4,75 | 400.446 | n/d | idem | idem |
| Beach Buggy Racing 2 | Play | 4,50 | 932.788 | 100M+ | corrida 2 a 3 min, kart com power-ups | tilt/botões |
| Beach Buggy Racing 2 | iOS | 4,58 | 34.621 | n/d | idem | idem |
| Rush Rally 3 (pago) | Play | 4,75 | 31.222 | 500K+ | etapa 1 a 3 min | tilt/botões |
| CarX Highway Racing (extra) | Play | 4,70 | 1.960.474 | 100M+ | corrida 2 a 4 min | toque/tilt |
| Crossy Road | Play | 4,44 | 4.572.023 | 100M+ | 30 s a 3 min por rodada | toque único e swipe, uma mão |
| Crossy Road | iOS | 4,67 | 742.808 | n/d | idem | idem |
| Retro Highway (pixel, estilo Enduro) | Play | 4,61 | 7.061 | 1M+ | rodada 1 a 3 min | toque/swipe |
| Retro Highway | iOS | 4,52 | 5.634 | n/d | idem | idem |
| Pixel Car Racer | Play | 4,45 | 385.431 | 10M+ | arrancada curta + garagem | botões |
| Birdy bird (clone de Flappy) | Play | 4,84 | 17.187 | 1M+ | 30 s a 2 min | um toque |
| Race Craft, Kids Car Games (Budge) | Play | 4,63 | 38.192 | 10M+ | sessões de construir pista | 2 botões |
| Kids Racing, Racecar Boy Girl | Play | 3,38 | 4.384 | 5M+ | desvio de obstáculos | arrastar |
| Math Race 3D: Play & Learn | Play | 4,47 | 291 | 100K+ | corrida com contas | tilt/toque |
| Math Racing 2 | iOS | 4,48 | 1.589 | n/d | corrida com contas | tilt/toque |
| Real Racing 3 | ambas | não encontrado | n/d | n/d | n/d | n/d |

Parcela de avaliações de 1 a 3 estrelas na amostra baixada (mais baixa = melhor retido) [BAIXADO]: Rush Rally 3 11%; Birdy 16%; Traffic Racer 18%; Subway 18%; Crossy 19%; Pixel Car Racer 19%; Race Craft 21%; CarX Highway 22%; Retro Highway 24%; Asphalt 27%; BBR2 30%; Kids Racing 31%; HCR2 36%; HCR1 37%; Mario Kart Tour 41%; NFS No Limits 44%. (Cuidado: a amostra de Mario Kart Tour inclui as queixas do encerramento.)

Observação: Subway Surfers e Hill Climb Racing 1 passam de 1 bilhão de downloads; HCR1 e Crossy têm controle de 2 botões ou 1 toque. Os jogos mais simples de controlar dominam os números de downloads [BAIXADO: faixas da Play].

## 2. Por que os melhores são baixados e mantidos (dinâmicas que prendem)

Frequência entre as 13.894 avaliações de 4 a 5 estrelas [BAIXADO + regex]; citações [LIDO].

| # | Dinâmica | Contagem | Evidência |
|---|---|---|---|
| 1 | Diversão "viciante", "uma partida a mais" | 2.759 (19,9%) | "A little addicting to do better after each collision" (Traffic Racer, 5*); "Pick up and play for 5 minutes ends up turning into an hour" (Rush Rally 3, 5*) |
| 2 | Visual com personalidade e estilo próprio | 1.038 | "I love the old school graphics... fun, challenging at the same time simple" (Retro Highway, 5*) |
| 3 | Nostalgia / marca de infância | 973 | "My Childhood!... Nostalgia!" (Race Craft); "replaying this is like a warm hug" (Subway) |
| 4 | Progressão: desbloquear carros/mapas/upgrades | 876 | "after unlocking every vehicle and map there's nothing left to do" (HCR1, 5*, 775 votos) |
| 5 | Sensação de física/direção (feel) | 687 | "Nails the feel of a classic rally game" (Rush Rally 3) |
| 6 | Desafio de habilidade, recorde, amigos | 664 | "it's kinda hard so there's a challenge" (Birdy); "beat your high score" |
| 7 | Recompensa diária / missões / conquistas | 460 | "tournaments, ranks, daily rewards you name it. the best bit, it is offline!" (Subway) |
| 8 | Jogo para matar tempo em qualquer lugar | 449 | "Best game to kill time and can be played offline... weaving against traffic" (Traffic Racer, 206 votos); "time waster... waiting" |
| 9 | Variedade: eventos, mapas, clima, cidades | 373 | "travel to cities in different countries without leaving my home city" (Subway, 289 votos); "different characters, different levels... a new adventure every time" (Crossy) |
| 10 | Pai/mãe e filho jogando juntos | 334 | "Both me and my 4 year old son love to play this game together" (Traffic Racer); "My son and I play it daily..." (BBR2) |
| 11 | Funciona offline | 276 | "perfect offline game" (Race Craft); "can be played offline" (Traffic Racer) |
| 12 | Controle simples, fácil de aprender | 245 | "simple and relaxing... movements of the bird sprite is satisfying" (Birdy, 217 votos) |

Leitura: o gancho número 1 é o ciclo "bati, tento de novo agora" (falha curta, sem punição) e o 2 é identidade visual. Os jogos com menor % de reclamação (Rush Rally 3, Birdy, Traffic Racer) são os que têm loop simples e poucas camadas de monetização. Atenção: avaliadores adultos citam filhos pequenos jogando (334 menções), mas também reclamam de anúncios inadequados (seção 3), então "para criança E adulto" é um nicho real e mal servido.

## 3. Reclamações, ordenadas por frequência na amostra

Base: 5.114 avaliações de 1 a 3 estrelas [BAIXADO]. Entre parênteses: quantas são só de 1 a 2 estrelas.

| # | Reclamação | Contagem (% de 5.114) | Exemplos [LIDO] |
|---|---|---|---|
| 1 | Anúncios (banner no meio do jogo, anúncios após toda corrida, recompensa que não entrega) | 1.036 = 20,3% (805) | "banner advertising at gameplay really suck" (HCR1, 657 votos); "ads every 10 secs" (Kids Racing); "Now have adverts after every race, DELETED" (NFSNL) |
| 2 | Controles ruins ou sem customização (botões cobertos, só 2 botões, lag) | 563 = 11,0% (356) | "ads covering the buttons" (HCR1); "you just push buttons to race... Quite tiring" (Race Craft, 890 votos); "no customisation option" (Asphalt) |
| 3 | Pay to win / paywall / grind forçado | 551 = 10,8% (416) | "grind for months to get a few upgrades or buy them" (HCR1, 604 votos); "Garbage sandbox behind paywall... pieces locked in 4.99 bundles" (Race Craft) |
| 4 | Crashes, travamentos, bugs | 534 = 10,4% (396) | "multi ads not working... freezes" (HCR1); "black screen" (Rush Rally 3); "very laggy and glitches" (Crossy) |
| 5 | Dificuldade injusta / IA que trapaceia | 423 = 8,3% (304) | "The ai tends to cheat" (Rush Rally 3); "bots are ridiculous" (BBR2); "you lose more than win" (NFSNL) |
| 6 | Repetição / tédio / grind | 298 = 5,8% (202) | "all the same thing different cars... one straight path... boring" (Kids Racing, 271 votos); "bored of the same track pieces" (Race Craft) |
| 7 | Progresso perdido / conta / login | 276 = 5,4% (227) | "No cloud saving? ... everything's gone" (Retro Highway); "cloud saves are gone" (Traffic Racer); "lost 50m coins" (HCR1) |
| 8 | Exige internet / servidor fora do ar / jogo encerrado | 221 = 4,3% (180) | "The endless loading at startup... servers" (NFSNL, 65 votos); "servers are down very often" (HCR2); Mario Kart Tour: "shut down service" (54 votos) |
| 9 | Desempenho, bateria, tamanho | 175 = 3,4% (121) | "ridiculously laggy" (BBR2); baixa citação explícita de bateria/tamanho |
| 10 | Energia / combustível / tickets / timers | 168 = 3,3% (123) (impreciso: regex ruidoso) | "10/10 for fuel. get lost with that garbage" (NFSNL); "waiting for the story mode" (falso positivo) |
| 11 | Conteúdo/anúncios inadequados para crianças, golpe de compra | 98 = 1,9% (81) | "Inappropriate adds... not suitable to kids age" (Kids Racing); "claims no ads... shows ads to my kid" (Race Craft); "stole my money" (compra de criança) |

Taxa por app (anúncios, de 1 a 3 estrelas) [BAIXADO]: HCR2 246 de 515; HCR1 179 de 547; NFS No Limits 100 de 604; Crossy 90 de 262; Subway 86 de 258; Retro Highway 64 de 195. Pay to win: NFS No Limits 96; HCR1 90; HCR2 89; Mario Kart Tour 79 (não conferi o motivo exato). Arquivo: `raw/analysis_perapp.txt`.

Um dado que muda o desenho: avaliações de 4 a 5 estrelas também citam anúncios com perdão ("I hate there are ads but not too bad"), mas anúncio no meio da corrida ou após toda corrida mata a nota. Anúncio que bloqueia botões é o pior caso.

## 4. Correção que nosso jogo deve embutir, por reclamação

| Reclamação | O que construir |
|---|---|
| 1. Anúncios | Zero anúncios. Modelo: jogo pago único (ou "grátis com 1 compra de desbloqueio total"). Rush Rally 3 (pago, sem IAP) tem a menor taxa de queixas (11%) [BAIXADO]. Se algum dia houver anúncio: nunca durante a corrida, nunca cobrindo controles, nunca após toda corrida, nada de recompensa em vídeo obrigatória. Para crianças: sem rede de anúncios de terceiros. |
| 2. Controles | Uma mão, em retrato, 1 gesto: arrastar/tocar metade esquerda/direita para trocar de faixa. Sem botões cobertos. Sensibilidade ajustável, canhoto/destro e tela cheia. Teste de latência de toque como critério de aceite. |
| 3. Pay to win | Sem moeda premium nem caixa de sorte. Tudo se ganha jogando; compras só cosméticas ou o pacote único. Nada de upgrade que dê vantagem vendida. |
| 4. Crashes | Orçamento de desempenho: 60 fps em aparelhos Android antigos (pixel art ajuda); sem dependência de rede para iniciar; teste em aparelhos baratos antes de lançar. |
| 5. Dificuldade injusta | IA sem "rubber band" visível; dificuldade por habilidade (velocidade cresce se não bate); seed do percurso visível ("mesma pista, tente de novo") para o jogador sentir que a derrota foi dele. |
| 6. Repetição | Pistas e clima que mudam por país; eventos curtos; modificadores aleatórios por rodada (noite/neblina/túnel); metas de ultrapassagens. |
| 7. Progresso perdido | Salvar localmente sempre + backup em nuvem opcional (Google Play Games). Exportar/importar código de progresso. |
| 8. Internet | 100% offline (sem login). Mario Kart Tour foi encerrado e sumiu para todo mundo: jogo offline não morre com o servidor. |
| 9. Desempenho/bateria | Resolução baixa (pixel art 320x180 escalado), 30/60 fps travado, modo economia, APK pequeno (alvo menor que 50 MB). |
| 10. Energia/timers | Sem energia, combustível ou espera. Jogue quando quiser; nada para "voltar mais tarde" que gere culpa. |
| 11. Crianças | Sem anúncio de terceiros, sem compra acidental (portão para pais), sem coleta de dados, sem texto assustador. Selo "Designed for Families" na Play como meta. |

## 5. Jogos educativos de corrida: o que funciona e o que é chato

Evidência: Math Race 3D (291 notas, 14 avaliações baixadas), Math Racing 2 (iOS, 30 avaliações baixadas), Kids Racing e Race Craft (infantis, sem conteúdo escolar), e ruído sobre "learn/educational" no resto da amostra. A amostra educativa é PEQUENA: tratar como indício, não como prova [BAIXADO + LIDO].

O que funciona:
- Resolver a conta DENTRO da corrida, sem parar: "I love how you are solving when race and get new cars instead of just picking the right answer" (Math Racing 2, iOS, 5*) [LIDO]. A resposta certa vira escolha de faixa/portão, não um quiz que congela o jogo.
- Sem anúncios é elogiado: "thanks for no ads!!" (Math Racing 2) [LIDO]. Pais pedem "no ads, no bait".
- Faixa de idade clara: "best for ages 4-8" (Math Racing 2) [LIDO]. Pais veem utilidade quando a criança "quer fazer todos os problemas" ("I WANT TO DO ALL MATH PROBLEMS").
- Dificuldade crescente: "easy then hard then harder... so much fun" (Math Racing 2) [LIDO].
- Pai e filho jogando juntos e jogando para treinar digitação e ortografia: "My son and I play it daily... he can work on his typing and spelling" (BBR2, 5*) [LIDO]. Aprendizado vem do uso social, não do conteúdo escolar.
- Opção de múltipla escolha em vez de digitar: "have an option of multiple choice answers so you don't have to type it up every time" (Math Race 3D, 4*) [LIDO].

O que é chato ou falha:
- Controles imprecisos nas respostas: "in the TILT mode, it's easy to go in the wrong answer" e "Sometimes I don't even touch the answers, and I get slowed down" (Math Racing 2) [LIDO]. Resposta por tilt gera erro de controle, não de conta.
- Paywall de pistas e carros: "you have to be $10 to get all the tracks" (Math Racing 2); "I don't get cars" [LIDO].
- Jogo "para criança" sem profundidade: "soo boring for little kids in grade one... too boring for ten to teenagers" (Kids Racing, 558 votos); "Too easy... boring" [LIDO]. Esse é o risco de "babyish". Kids Racing tem 3,38 de nota e 31% de queixas [BAIXADO].
- Anúncios e compras mal posicionados em jogos infantis (seção 3, item 11).
- Quiz que para a corrida: não achei avaliações defendendo isso. A reclamação equivalente é o jogo ficar "lento" ou "quebrado" quando a conta atrapalha a corrida. Hipótese a validar em teste com crianças.

Não há na amostra nenhum corredor educativo com milhões de downloads (Math Race 3D tem 100K+, Math Racing 2 tem ~1,6 mil notas) [BAIXADO]. Isso é o nicho vazio: corrida divertida o bastante para adultos E aprendizado que não interrompe.

## 6. Regras de design para o nosso jogo (por impacto)

1. A rodada começa em menos de 3 segundos e termina em 30 s a 3 min; cair/bater reinicia na hora, sem tela de menu no meio ("só mais uma").
2. Um gesto, uma mão, retrato: arrastar ou tocar esquerda/direita para mudar de faixa. Sem botão pequeno, sem tilt obrigatório.
3. Zero anúncios, zero energia, zero espera, zero moeda premium; compra única ou grátis completo. Sem rede de terceiros em jogo com crianças.
4. 100% offline, sem login, salvamento local mais backup opcional. Nunca depender de servidor.
5. A velocidade sobe enquanto você não bate (Enduro): a tensão vem do ritmo, não de punição. Bater custa velocidade e combo, não "vidas".
6. Aprendizado dentro da pista: inglês/espanhol/conta aparecem como portões/placas que você escolhe com a mesma mudança de faixa; errar só custa velocidade, nunca para a corrida nem abre pop-up.
7. País muda pista, clima e palavras: cada país tem visual, clima (dia, noite, chuva, neve, neblina, túnel com faróis) e um vocabulário curto; viajar é o gancho de variedade (Subway é elogiado por isso).
8. Pai e filho na mesma picape: o menino pode ser o "copiloto" que lê a palavra/conta em voz alta; sem modo separado, o jogo vale para os dois.
9. Meta visível a cada rodada: ultrapassagens, recorde pessoal e um marco curto por rodada (ex. "passe 20 carros"), mais um fantasma opcional do recorde.
10. Dificuldade justa e legível: sem IA que trapaceia, mesma pista pode ser repetida (seed), e a causa da batida deve ser clara na tela.
11. Estilo pixel 16/32 bits com identidade forte (carro original elétrico, faróis em túnel, efeitos de chuva/neve) e 60 fps em aparelhos antigos.
12. Progressão leve e cosmética: cores/adesivos da picape, pistas por país, selos; nada que dê vantagem comprada e nada que force grind.
13. Conteúdo educativo adaptável sem parecer escola: dificuldade da conta/palavra sobe com a idade escolhida em um toque; adultos podem desligar ou trocar para "só correr" sem culpa; sem texto infantilizado.
14. Segurança familiar: sem coleta de dados, portão para pais em qualquer compra, sem links externos, sem conteúdo assustador.
15. Primeira rodada de 60 segundos como tutorial invisível (sem telas de texto), com sensibilidade e canhoto/destro ajustáveis num único toque.

## 7. Lacunas e próximos passos

- Validar com crianças de 5 a 8 anos se escolher faixa para responder é compreensível; e com adultos se o conteúdo educativo não incomoda.
- Faltou medir "tempo médio de sessão" (nenhuma loja entrega); colunas de sessão e controle são [MEU CONHECIMENTO].
- Faltaram avaliações de jogos educativos de inglês/espanhol em corrida (só encontrei matemática); a busca de "Spanish learning kids game" trouxe apps de lição, não corrida.
- Se quiser mais precisão: refinar a classificação (regex) com leitura manual de 200 avaliações, e coletar avaliações em português do Brasil (`gl=BR`) para o mercado local.

## 8. Arquivos brutos (`raw/`)

- `gp.py`: busca, detalhes (JSON-LD) e avaliações da Play (rpc `UsvDTd`). `ios.py`: RSS e busca do iTunes.
- `gp_details.jsonl`, `gp_search2.txt`, `ios_search.txt`: ids, notas e contagens.
- `gp_reviews_*.json`, `ios_reviews_*.json`: avaliações baixadas.
- `gp_review_counts.txt`, `ios_review_counts.txt`, `analysis_counts.txt`, `analysis_perapp.txt`: contagens.
- `analyze.py`, `quotes.py`: classificador por palavra-chave e extração de citações.
