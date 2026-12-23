# CrazyPiece

Mod NeoForge 1.21.1 sui frutti del diavolo. Il progetto del sistema di effetti è in [progetti/EFFETTI.md](progetti/EFFETTI.md);
il processo per creare un frutto nuovo, dalla ricerca alle prove, è in [guide/GUIDA_FRUTTI.md](guide/GUIDA_FRUTTI.md).

Stato: si possono giocare ventidue frutti. Ondata 1: Mera Mera, Goro Goro, Hie Hie, Gomu Gomu, Neko Neko modello leopardo e
Ope Ope. Ondata 2: Sube Sube, Kira Kira, Bomu Bomu, Supa Supa, Toge Toge, Bane Bane, Kiro Kiro e Bara Bara.
Ondata 3: Gasu Gasu, Moku Moku, Yuki Yuki, Doru Doru, Doku Doku, Suna Suna, Beta Beta e Numa Numa. Le mosse non dipendono più da un frutto
(fase 1 di [ROADMAP.md](ROADMAP.md)). I mob ostili uccisi danno XP e livelli, con TP da distribuire
fra le statistiche (fase 2). I tre tipi di Haki si risvegliano combattendo (fase 4). Ci sono i Belly, le
fazioni e le taglie, fino alla riscossione (fasi 6, 7 e 8, in parte). Serve un JDK 21: se `java -version` mostra un'altra versione, imposta `JAVA_HOME` sul
JDK 21, perché Gradle non parte con Java 27.

## Dove trovare le cose

- [ROADMAP.md](ROADMAP.md): che cosa manca e in quale ordine.
- [guide](guide): come si crea un frutto.
- [progetti](progetti): i progetti di fasi, ondate ed effetti, con le scelte fatte.
- [frutti](frutti): una scheda per frutto, più `MODELLO.md` per quelle nuove.
- [personaggi](personaggi): i personaggi da implementare, in ordine di importanza.
- [gui](gui): lo stile dell'interfaccia, con schermate e riferimenti.
- [modelli](modelli): il progetto dei modelli dettagliati e le immagini delle proposte.

## Provare la mod

```
gradlew runClient
```

Prendi un frutto: in creativa è tra i cibi, oppure scrivi `/give @s crazypiece:<nome>`, dove il nome è `mera_mera_no_mi`,
`goro_goro_no_mi`, `hie_hie_no_mi`, `gomu_gomu_no_mi`, `neko_neko_no_mi_leopard`, `ope_ope_no_mi`, `sube_sube_no_mi`,
`kira_kira_no_mi`, `bomu_bomu_no_mi`, `supa_supa_no_mi`, `toge_toge_no_mi`, `bane_bane_no_mi`, `kiro_kiro_no_mi`,
`bara_bara_no_mi`, `gasu_gasu_no_mi`, `moku_moku_no_mi`, `yuki_yuki_no_mi`, `doru_doru_no_mi`, `doku_doku_no_mi`, `suna_suna_no_mi`,
`beta_beta_no_mi` o `numa_numa_no_mi`. Mangialo, poi:

- **V con la rotella** sceglie una delle sei caselle rapide. All'inizio contengono le prime sei mosse;
- **R** lancia la mossa della casella. Hiken e Dai Enkai: Entei si caricano tenendo premuto, Higan e Kyokaen durano finché tieni premuto;
- **K** apre la schermata del giocatore, con quattro sezioni: Personaggio, Poteri, Fazione e Guida. **Q** ed **E** cambiano sezione. In
  Poteri, pagina Tecniche, scegli una mossa e premi un numero da 1 a 6, o clicca una casella, per mettercela. Il pulsante
  oro la toglie.

I tasti si cambiano nelle opzioni dei controlli. Il potere resta dopo la morte e un secondo frutto uccide.
`/crazypiece togli_frutto` toglie il potere.

Per provarla in due sullo stesso PC, avvia tre terminali. Al primo avvio il server chiede di accettare
l'EULA in `run/server/eula.txt`, e in `run/server/server.properties` va messo `online-mode=false`.

```
gradlew runServer
gradlew runClient  -PdevServer=localhost:25565
gradlew runClient2 -PdevServer=localhost:25565
```

`gradlew build` crea il jar in `build/libs`. Chi gioca deve avere anche Photon, LDLib2 e Player Animation Library;
un server dedicato ha bisogno di CrazyPiece, Photon e LDLib2.

### Prove automatiche

- `gradlew runCheck` prova mosse, caselle, acqua, corpo di fuoco e morte.
- `gradlew runCheckLevels` prova XP, livello, TP, statistiche, riserve e morte.
- `gradlew runCheckHaki` prova risveglio, i tre tipi di Haki, esaurimento, scontri, svenimento e morte. Salva anche le
  immagini di ogni effetto in `run/frames/checkHaki`.
- `gradlew runCheckGoro` prova mosse, corpo di fulmine, cuore, Amaru e dati salvati della Goro Goro. Salva le immagini in
  `run/frames/checkGoro`.
- `gradlew runCheckHie`, `runCheckGomu`, `runCheckLeopard`, `runCheckOpe`, `runCheckSube`, `runCheckKira`, `runCheckBomu`,
  `runCheckSupa`, `runCheckToge`, `runCheckBane`, `runCheckKiro`, `runCheckBara`, `runCheckGasu`, `runCheckMoku`,
  `runCheckYuki`, `runCheckDoru`, `runCheckDoku`, `runCheckSuna`, `runCheckBeta` e `runCheckNuma` fanno lo stesso per gli altri frutti.
  Quelle delle ondate 2 e 3 provano anche gli incontri fra frutti.
- `gradlew runCheckFruits "-Pfrutti=gasu,moku,yuki"` prova più frutti in un solo gioco: ognuno nella sua copia del mondo, con uscita e
  rientro per i dati salvati. Se il gioco si ferma saltano anche i frutti dopo. Le immagini portano davanti il nome del frutto.
- Con `-Pparte` le prove dei frutti lanciano solo ciò che serve: `gradlew runCheckKira "-Pparte=diamond_kick"` prova quella
  mossa, la sua foto di lato e i suoi incontri. Basta un pezzo del nome, e più nomi si separano con la virgola. La riga
  `CHECK PARTS` del log elenca che cosa è stato provato e che cosa no. Un nome che non esiste fa fallire la prova.
- `gradlew runCheckMoney`, `runCheckShop`, `runCheckFactions`, `runCheckBounty` e `runCheckClaims` provano saldo, negozio, fazioni,
  taglie e riscossione. `runCheckEarnings` prova guadagni e scambio, `runCheckSeats` i posti limitati, `runCheckFighters` combattenti e
  conseguenze, `runCheckCrews` ciurme, Draghi e Cross Guild, `runCheckRound` il giro intero.
- `gradlew runCheckLan` prova due giocatori veri: appena il mondo è aperto si lancia `gradlew runClient2 -PdevServer=localhost:25599`.
- Il primo giro di `runCheckClaims` spegne il gioco di colpo apposta, quindi Gradle lo segna come fallito: conta la
  riga `CHECK DONE`. Il secondo giro controlla che dopo il crash nessuno sia pagato due volte.
- `gradlew runCheckGui` prova la schermata K alle tre misure di finestra, con mouse e tastiera, la targa, gli avvisi e le
  icone delle mosse. Misura anche quanto pesa l'HUD, quindi va lanciato da solo. Salva le immagini di ogni pagina, in italiano
  e in inglese, in `run/frames/checkGui`.
- `gradlew runCheckLoad` misura quanto pesa ogni effetto: scrive nel log righe `LOAD` con il tempo per fotogramma. Con
  `-Pload=mera/hiken` misura solo quello e poi lo fotografa al rallentatore, con `-Pload=ope/` tutta la cartella con
  `-Pload=states` la Room e le forme, che la mod disegna da sé, con `-Pload=posters` cinquanta manifesti
  e con `-Pload=sculptures` dieci leopardi scolpiti contro dieci giocatori con la skin. Va lanciato da solo, senza limite di fotogrammi.

Ognuno apre il mondo singolo `Prova` nella propria cartella (`run/check/saves`, `run/checkLevels/saves` e così via), scrive
righe `CHECK PASS` o `CHECK FAIL` nel log e chiude il gioco. Dura uno o due minuti e può usare fino a 3 GB di memoria: due
insieme solo se bastano. Lanciato una
seconda volta controlla che cosa si è salvato uscendo. Il mondo va creato una volta, anche copiandone uno: usane uno di
prova, perché ci costruisce una piattaforma e toglie mob e oggetti caricati.
Con gli strumenti di sviluppo, chi tiene un **bastone** in mano conosce lo Scatto di prova, una mossa senza frutto che spende
Vigore.

## Livello e statistiche

Il livello sale con gli XP dei mob ostili uccisi, separati da quelli di Minecraft. Ogni livello dà 3 TP:
si spendono con i pulsanti **+** nella pagina Statistiche della schermata K, 1 TP per punto. Per darne 10 o tutti insieme il
pulsante va tenuto premuto, perché non si torna indietro. La targa in basso a sinistra mostra livello e TP liberi. Spirito alza sia la riserva per stili e tecniche sia quella dell'Haki.

- `/crazypiece livello [giocatore [numero]]` legge o imposta il livello.
- `/crazypiece xp [giocatore [totale]]` legge o imposta gli XP totali.
- `/crazypiece azzera_tp [giocatore]` restituisce i TP spesi.
- `config/crazypiece-server.toml` contiene livello massimo, XP richiesti, quota dei generatori, TP per livello e massimo per
  statistica.
- `data/crazypiece/data_maps/entity_type/xp.json` dice quanto vale ogni mob. Un datapack può cambiarlo.

Il codice è in `crazypiece.level`. Le statistiche sono una tabella in `Stat` e agiscono solo tramite attributi. Una tecnica
che consuma una riserva chiama `Reserve.VIGOR.spend` o `Reserve.SPIRIT.spend`.

## Haki

Ce l'ha chiunque, con o senza frutto. Si risveglia vincendo uno scontro con poca vita, non con un oggetto: prima la Percezione
(livello 10), poi l'Armatura (15), infine il Re conquistatore (35, abbattendo un boss o un Warden). Le sue mosse compaiono
nella pagina Tecniche, da mettere nelle caselle rapide; la pagina Haki dice che cosa è risvegliato e che cosa manca.

| Mossa | Tipo | Dal livello | Nella mod |
| --- | --- | --- | --- |
| Kenbunshoku | Percezione | risveglio | Si accende e si spegne. Contorno intorno agli esseri vivi, rosso se vogliono attaccare; schiva da sola |
| (visione del futuro) | Percezione | 35 | Mostra in rosso la traiettoria dei colpi in arrivo |
| Busoshoku: Koka | Armatura | risveglio | Si accende e si spegne. Braccia e arma nere, più danno e difesa, tocca i Rogia |
| Ryuo: Emissione | Armatura | 25 | Si carica: un'onda che colpisce da lontano |
| Ryuo: Distruzione interna | Armatura | 35 | Si accende solo sopra l'Armatura, la sfuma di rosso e si spegne con lei. Colpi di Haki da +30% a +60%; una volta al secondo un colpo rompe da dentro, ignorando corazza e scudo |
| Haoshoku | Re | risveglio | Si carica: sviene chi ha meno della metà della tua forza. Due re insieme si scontrano |
| Haoshoku: Rivestimento | Re | 45 | Si accende e si spegne. Colpi più forti e più lunghi |

Tutto consuma la barra viola, legata allo Spirito. A zero l'Haki si spegne per 30 secondi e lo si vede in basso a sinistra.

- `/crazypiece haki risveglia <observation|armament|conqueror> [chi]` lo dà subito.
- `/crazypiece haki recupera [chi]` riempie la riserva e toglie l'esaurimento.
- `/crazypiece haki dimentica [chi]` lo toglie.

I comandi valgono anche per i mob, utili come avversari. Il codice è in `crazypiece.haki`; i boss che valgono come grande
impresa sono nel tag `crazypiece:great_feat`.

## Belly, fazioni e taglie

Nei villaggi abitano un mercante, un ufficio della Marina, i reclutatori e un contatto della Cross Guild. Clic destro per parlare.

- **Belly.** Il saldo si vede nella schermata K e resta dopo la morte. Il mercante vende cibo, armi, giornali, manette e un frutto
  diverso ogni giorno a 100 milioni.
- **Contanti.** Dalla Panoramica si preleva in monete, banconote o in una borsa con la cifra che vuoi. Clic destro deposita, accovacciati
  tutta la pila. Alla morte cade il 10% del saldo in una borsa, niente con `keepInventory`.
- **Guadagni.** Chi ha le tasche, come saccheggiatori, piglin, pirati e marine, paga 100 Belly per ogni XP che vale. Le casse dei tesori ne
  hanno da 500 a 20.000.
- **Scambio.** Accovacciati, mano vuota, clic destro su un altro giocatore. Quando lo fa anche lui si apre la finestra. Si conclude
  solo se tutti e due confermano la stessa offerta.
- **Fazione.** Si entra parlando. I pirati vogliono uno stendardo nell'inventario, la Marina nessuna taglia, i cacciatori una prima
  riscossione. I rivoluzionari si trovano da sé, e per gli altri restano civili finché nessuno li scopre. Lasciare la fazione fa
  perdere rango e merito, e un marine diventa ricercato.
- **Rango.** Sale con gli incarichi, tre o quattro per fazione. Quello dei pirati si misura in taglia. I gradini più alti hanno pochi
  posti: con un posto libero basta la prova, altrimenti si sfida chi lo tiene. Tre rifiuti in sette giorni, o 14 giorni senza entrare,
  fanno perdere il posto.
- **Ciurma.** Solo per pirati, dalla pagina Ciurma, con uno stendardo. Al massimo dieci. Fra compagni non ci si ferisce, finché il capitano
  non lo permette, e nessuno di loro ti denuncia.
- **Draghi Celesti.** Ci si iscrive dalla pagina Rango e una volta al giorno si estrae fra gli iscritti presenti. Danno una rendita e una
  scorta, mai forza. Chi li colpisce trova la Marina.
- **Pattuglie.** Ogni dieci minuti circa arrivano marine, pirati o cacciatori. Attaccano solo chi è loro nemico. Un pirata su quattro è
  ricercato.
- **Taglia.** Sale solo se un testimone vede e resta in piedi dieci secondi. Da un milione c'è il manifesto, che l'ufficio regala a chi non è ricercato.
- **Riscossione.** Chi sconfigge un ricercato riscuote all'ufficio: 70% da morto, 100% da vivo. Per prenderlo vivo si tengono le **manette**
  nell'altra mano. Ogni Belly di taglia si paga una volta sola.
- **Più sei ricercato, peggio va.** Da 10 milioni c'è un ufficiale nella pattuglia, da 50 arrivano i cacciatori e il mercante chiede un quarto in
  più, da 100 le pattuglie raddoppiano e gli abitanti scappano in casa.
- **Cross Guild.** Mette taglie in stelle e corone sui marine da Capitano in su. Le riscuotono solo i pirati, e ricevono un centesimo.

Comandi per gli operatori: `/crazypiece soldi`, `fazione`, `rango`, `merito`, `taglia`, `estrai`, `pattuglia` e `personaggio`. Prezzi, soglie e posti sono in
`config/crazypiece-world.toml`, i listini in `data/crazypiece/shop`, gli incarichi in `data/crazypiece/assignment`. Il codice è in
`crazypiece.money`, `people`, `faction` e `bounty`.

## I frutti

Mosse, capitoli, limiti e dubbi di ogni frutto stanno nella sua scheda. Chi resiste a che cosa è in
[progetti/ONDATA_2.md](progetti/ONDATA_2.md) e [progetti/ONDATA_3.md](progetti/ONDATA_3.md).

| Frutto | Chi | Come si gioca |
| --- | --- | --- |
| [Mera Mera](frutti/mera.md) | Ace, Sabo | Padrone del campo: chiude con le fiamme e colpisce da lontano |
| [Goro Goro](frutti/goro.md) | Enel | Assassino: colpisce un punto lontano e non è già più lì |
| [Hie Hie](frutti/hie.md) | Kuzan | Architetto: trasforma il terreno, blocca e poi rompe |
| [Gomu Gomu](frutti/gomu.md) | Rufy | Pugile elastico: la distanza del colpo è anche il modo di muoversi |
| [Neko Neko, leopardo](frutti/leopard.md) | Lucci | Predatore: sceglie una preda, la raggiunge e non la lascia |
| [Ope Ope](frutti/ope.md) | Law | Chirurgo: dentro la stanza decide dove sta ogni cosa |
| [Sube Sube](frutti/sube.md) | Alvida | Pattinatrice intoccabile: devia tutto e non si ferma |
| [Kira Kira](frutti/kira.md) | Jozu | Muro che avanza: prende il colpo per gli altri |
| [Bomu Bomu](frutti/bomu.md) | Mr. 5 | Artificiere: sta dentro le proprie esplosioni |
| [Supa Supa](frutti/supa.md) | Mr. 1 | Duellante d'acciaio: la spada rimbalza, poi taglia |
| [Toge Toge](frutti/toge.md) | Miss Doublefinger | Assassina da vicino: il muro non ripara |
| [Bane Bane](frutti/bane.md) | Bellamy | Pallina da flipper: ogni parete lo accelera |
| [Kiro Kiro](frutti/kiro.md) | Miss Valentine | Bombardiere: sale leggera, cade pesante |
| [Bara Bara](frutti/bara.md) | Buggy | Illusionista a pezzi: colpisce da dove non guardi |
| [Gasu Gasu](frutti/gasu.md) | Caesar | Chimico: riempie l'aria, poi soffoca o fa esplodere |
| [Moku Moku](frutti/moku.md) | Smoker | Cacciatore: il fumo insegue, afferra e tiene |
| [Yuki Yuki](frutti/yuki.md) | Monet | Predatrice nella tormenta: toglie la vista e morde |
| [Doru Doru](frutti/doru.md) | Mr. 3 | Artista vigliacco: trappole, sosia, armatura |
| [Doku Doku](frutti/doku.md) | Magellan | Carceriere: il veleno arriva dopo e resta ovunque |
| [Suna Suna](frutti/suna.md) | Crocodile | Prosciugatore: toglie acqua al campo e al nemico |
| [Beta Beta](frutti/beta.md) | Trebol | Imbroglione: incolla, tira, dà fuoco |
| [Numa Numa](frutti/numa.md) | Caribou | Ladro senza fondo: inghiotte e conserva |

## Aggiungere un frutto

`gradlew nuovoFrutto -Pscheda=<id>` ne crea lo scheletro dalla scheda in `docs/frutti`. I passi sono in
[guide/GUIDA_FRUTTI.md](guide/GUIDA_FRUTTI.md).

## Aggiungere una mossa

Una mossa estende `Move.Quick` (parte subito), `Move.Charged` (si carica) o `Move.Sustained` (dura) e riceve chi la lancia, che
può essere anche un mob: per la mira usa `Aim`. Il suo nome è unico in tutta la mod, perché la riconosce in rete e nei
salvataggi. In `lang` si scrive come `move.crazypiece.<nome>`, con `.source` (chi la usa e in quale capitolo) e
`.description`. La sua icona è `textures/gui/sprites/move/<nome>.png`, 16 per 16: senza, nell'interfaccia appare una sigla.
Tasti, ricarica, caselle e stato sono già gestiti da `crazypiece.move`.

Una mossa appartiene a un'origine:

- per un frutto va nel suo elenco, come `MeraMoves.ALL`. La pagina del frutto legge `fruit.crazypiece.<frutto>` con `.type`,
  `.power`, `.style` e `.limits`, quindi un frutto nuovo compare da solo;
- per tutto il resto si registra una `MoveSource` con `Moves.addSource`. Dice quali mosse conosce qualcuno e quando sono
  spente. Deve usare solo dati sincronizzati, perché la risposta serve anche al client.

## Aggiungere una pagina alla schermata K

Una pagina estende `Page` in `crazypiece.client.screen`, elenca pannelli e blocchi e si aggiunge alla sua `Section`. Colori e
forme vengono da `crazypiece.client.gui`. Le regole dello stile sono in [gui/GUI.md](gui/GUI.md).

## Aggiungere un dato del giocatore

`SavedData.register(nome, valore iniziale, codec, stream codec)` crea un dato salvato, che resta dopo la morte e arriva solo
al suo proprietario. Ogni sistema tiene il suo, come `Cooldowns` e `QuickSlots`.

## Far sentire un colpo a un Rogia

Un colpo in mischia di chi ha l'Armatura accesa, un tipo di danno o un'arma da mischia con il tag `crazypiece:haki` o
`crazypiece:seastone` tocca il corpo di fuoco. La
domanda sta in `HitTrait.reachesRogia`: ogni nuovo Rogia usa quella.

## Aggiungere un effetto

1. Una riga `FxCue` nel frutto, per esempio in `MeraFx`, anche nell'elenco `MeraFx.ALL`.
2. Il file `assets/crazypiece/fx/<frutto>/<mossa>.fx`, fatto con `/photon_editor` in gioco.
3. Se serve, l'animazione `<frutto>/<mossa>` in `assets/crazypiece/player_animations/<frutto>.json`.
4. `Fx.burst(...)` nell'abilità, sul server.

## Aggiungere una carica

Sul server, `Fx.hold(caster, FxSlot.MOVE, cue, FxPhase.WINDUP, power)` la avvia, la stessa chiamata con `FxPhase.LOOP` la
passa al ciclo e `Fx.release(player, FxSlot.MOVE)` la chiude. Lo stato è sincronizzato, quindi lo vede anche chi arriva a
metà. Nel `.fx` la timeline ha le sezioni `windup`, `loop` (ripetuta) e quella di rilascio; le animazioni si chiamano
`<frutto>/<mossa>.windup` e `<frutto>/<mossa>.loop`.

## Regole per i file .fx

Negli effetti con un bersaglio l'asse X punta al bersaglio. Un oggetto chiamato `travel` ci vola nei tick scritti in `FxCue`, uno chiamato
`impact` sta già lì, uno chiamato `reach` parte da chi lancia e si allunga fino a lì: 1 sull'asse X è tutta la distanza. Le distorsioni vanno disegnate per prime, poi il fumo, poi le fiamme (`order in layer` -2, -1 e 0).

I file `.fx` nascono da `HikenRecipe`, `ChargeRecipe`, `MeraRecipes`, `HakiRecipes` e una classe `<Frutto>Recipes` per ogni altro frutto, in `src/dev/java/crazypiece/dev`.
`gradlew runAuthorFx -Pfx=mera/charge` riscrive solo quel file (o più, separati da virgole), `-Pfx=haki/` tutta la cartella, senza `-Pfx` li riscrive tutti. Se ne modifichi uno
nell'editor di Photon, non rigenerarlo o perdi le modifiche.
