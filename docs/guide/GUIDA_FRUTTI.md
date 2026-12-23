# Come si crea un frutto

Questo è il processo con cui è nata la Mera Mera no Mi, scritto per rifare lo stesso lavoro con gli altri frutti. Le
regole di fondo stanno in `CLAUDE.md`, il progetto del sistema di effetti in `progetti/EFFETTI.md`, i comandi in `README.md`.

L'ordine conta: ogni passo decide qualcosa che serve al successivo.

1. Ricerca nel manga
2. Stile del frutto in una frase
3. Scheda delle mosse con le misure
4. Codice: mosse, corpo, limiti
5. Animazioni
6. Effetti
7. Oggetto, testi e schermata del giocatore
8. Prove in due
9. Consegna

## La via breve

Le parti uguali per ogni frutto si creano da sole.

1. Copia `docs/frutti/MODELLO.md` in `docs/frutti/<id>.md` e compilala con i passi 1, 2 e 3 qui sotto. `hie.md` è un esempio.
   Conviene cercare insieme tutti i frutti di un'ondata.
2. `gradlew nuovoFrutto -Pscheda=<id>` crea mosse, effetti e corpo da riempire, oggetto con icona provvisoria, testi, tipo di
   danno, registrazioni e prova automatica. Se la scheda ha errori li elenca e non scrive niente. Non tocca un frutto già creato.
3. `gradlew runAuthorFx -Pfx=<id>/`, poi `gradlew runCheck<Id>`. Le prove comuni devono essere verdi; quelle di ogni mossa restano
   rosse, "still to be written", finché non le scrivi.
4. Riempi ciò che è segnato `DA FARE`: meccaniche, effetti, animazioni e prove. **Questa parte resta a mano**, perché è quella che rende
   un frutto diverso dagli altri. Mentre lavori a una mossa prova solo quella, con `"-Pparte=<mossa>"`. Ogni prova nuova va in un
   metodo chiamato con `part(this::planX, "x", "<mossa>")` e si prepara da sé ciò che le serve. Il giro intero si fa alla fine.

Lo script è `gradle/nuovo-frutto.gradle`. Dopo la creazione la scheda resta il documento della ricerca, mentre i testi si
cambiano nei file `lang`.

### Quale strumento in quale passo

È la direttiva 3 di `CLAUDE.md`. Prima di cominciare guarda che cosa ha la sessione. Alla consegna scrivi quali di questi hai usato, quali no e perché.

| Passo | Strumenti |
| --- | --- |
| Ricerca | ricerca sul web, un sottoagente per frutto che legge le fonti, browser per le pagine che non si aprono |
| Stile e aspetto | due o tre immagini di proposta, da far scegliere a federico prima di scrivere il codice |
| Scheletro | `nuovoFrutto` |
| Codice | sottoagenti solo per frutti o parti che non toccano gli stessi file, poi una rilettura con la skill `code-review` |
| Effetti e animazioni | `runAuthorFx`, foto della prova guardate a ogni modifica |
| Prove | `-Pparte` per una mossa, `runCheckFruits` per più frutti in un solo gioco, `runCheckLoad` da sola per il peso (direttiva 4) |

## 1. Ricerca

Raccogli tutte le mosse del frutto viste nel manga, di ogni persona che lo ha avuto. Per ognuna annota:

- chi la usa, contro chi e in quale **capitolo**;
- la **posa**: quale mano, quale gesto, se è fermo o in corsa;
- la **forma**: colonna, sfera, muro, proiettili, croce;
- la **misura**: a che cosa si può paragonare nella vignetta (una persona, una nave, un palazzo, un'isola);
- **che cosa ha distrutto o fermato**: è il miglior indizio sulla potenza;
- **colore e materia**, e che cosa resta dopo;
- i **limiti**: che cosa la ferma, che cosa costa a chi la usa.

Dove cercare, su onepiece.fandom.com:

- la pagina del frutto, e se non si apre la stessa pagina in un'altra lingua (per la Mera Mera ha funzionato quella
  spagnola, `/es/wiki/`);
- la pagina "Abilities and Powers" di chi lo usa;
- la pagina del **capitolo** e quella dello **scontro**, che dicono che cosa è successo e che cosa è andato distrutto.

Scarta ciò che esiste solo in anime, film o videogiochi. Le pagine dei capitoli dell'anime servono soltanto a capire le
proporzioni di una mossa che c'è anche nel manga. Se due fonti non sono d'accordo o ce n'è una sola, scrivilo nella scheda
invece di scegliere in silenzio. Se una mossa non è verificabile, non si inventa.

## 2. Stile

Prima del codice, scrivi una frase su come si gioca e confrontala con i frutti già fatti. Mera Mera:

> Padrone del campo. Con le barriere decide dove si combatte, e colpisce da lontano chi resta chiuso dentro.

La frase serve a fare le scelte dopo. È il motivo per cui Enjomo non fa molti danni ma spinge chi prova a passare.
I frutti da fare e quelli che rischiano di somigliarsi sono nelle ondate di `ROADMAP.md`, sezione 9.
Se la frase del nuovo frutto somiglia a una già scritta, torna alla ricerca e parti da ciò che nel manga è diverso.

Decidi qui anche la **firma visiva**: tre colori, una materia, un modo di muoversi. Due frutti non devono condividerla.

| | Mera Mera | Goro Goro |
| --- | --- | --- |
| Colori | giallo caldo, arancione, rosso scuro; verde solo per le lucciole | bianco azzurro, azzurro elettrico, giallo pallido |
| Materia | nubi che si gonfiano e lingue che si consumano | linee spezzate e ramificate, mai nubi |
| Movimento | esplode in fretta, sale, si spegne in fumo | c'è tutto insieme e sparisce in pochi tick |
| Che cosa lascia | fuochi bassi sul terreno | scintille e archi sul terreno |

## 3. Scheda delle mosse

Un blocco vale un metro. Traduci il paragone della ricerca in blocchi, poi usa **le stesse misure per l'effetto e per il
colpo**: chi sta nel fuoco viene colpito, chi sta fuori no.

| Che cosa si vede nel manga | Misura nella mod |
| --- | --- |
| Colpo piccolo e veloce | largo 1, scoppio 1-2 |
| Colpo contro una persona | largo 2-3, scoppio 4-5 |
| Colpo che affonda una nave | largo 6, scoppio 8 |
| Colpo che distrugge un palazzo | raggio 5-6, alto 24 |
| Mossa finale, scala di un'isola | sfera di raggio 7, scoppio 20 |

Un'isola intera non ci sta: la mossa finale deve solo essere molto più grande di tutte le altre.

La scheda della Mera Mera:

| Mossa | Riferimento | Portata | In volo o durante | Impatto |
| --- | --- | --- | --- | --- |
| Hiken | una colonna affonda una fila di navi (159) | 48 | raggio 3 | raggio 8 |
| Higan | proiettili dalle dita (440) | 48 | raggio 0,6 | scintille |
| Kagero | missile di fuoco contro il fumo di Smoker (158) | 24 | raggio 1,3; brucia i proiettili entro 2 | raggio 3,5 |
| Shinka: Shiranui | due lance lunghe (440-441) | 56 | raggio 1,6, lunghe 9 | trapassano |
| Otebisha | due getti, destra e sinistra (1085) | 44 | raggio 1,5 | raggio 5 |
| Jujika | croce che si allarga ed esplode (441) | 40 | croce di 9 | croce alta 17, raggio 8 |
| Kaen Ryuo | afferra, fa girare, scaraventa attraverso palazzi (787) | 4 | un giro in 10 tick | soffio lungo 14 |
| Hotarubi: Hidaruma | lucciole che poi esplodono (441) | 32 | sciame di raggio 6,5 | raggio 7 |
| Enkai: Hibashira | colonna a fungo che distrugge un palazzo (440) | intorno a sé | raggio 5,5 | alta 24 |
| Enjomo | barriera intorno a un'area (552) | intorno a sé | anello di raggio 14 | alto 9, dura 8 s |
| Kyokaen | muro enorme che gira e ferma il ghiaccio (572) | 5 davanti | raggio 6,5 | ferma i proiettili |
| Dai Enkai: Entei | un sole sopra la testa (441) | 72 | sfera di raggio 7, 12 blocchi più in alto | raggio 20 |

Danni, durate e ricariche sono scelte nostre. Regola usata: più la mossa è grande, più è lunga la preparazione o la
ricarica, così chi la subisce ha il tempo di vederla arrivare.

## 4. Codice

Tutto ciò che è di un frutto sta in `crazypiece.fruit.<frutto>`. Per la Mera Mera:

| File | Compito |
| --- | --- |
| `MeraMoves` | Una classe per mossa e l'elenco `ALL` |
| `MeraFx` | Una riga `FxCue` per effetto: nome, distanza da cui si vede, tick di volo |
| `MeraFire` | Ciò che il fuoco sa fare: bruciare chi tocca e i proiettili |
| `Aim`, `Hits`, `Ongoing` | Comuni a tutti, da riusare: mirare, colpire e spingere, durare nel tempo |
| `FireShot` | Un colpo che vola insieme al suo effetto |
| `FireBody` | Ciò che del corpo è solo del fuoco: spegnersi, temere la lava |

Pezzi comuni già pronti, da usare invece di riscriverli:

| Pezzo | Compito |
| --- | --- |
| `RogiaBody` | I colpi attraversano il corpo. Riceve l'effetto, ciò che vince sull'elemento e ciò che non lo tocca |
| `Form`, `Forms` | Una forma con attributi, aura e durata. Finisce da sola con morte, uscita, mare e frutto tolto |
| `Form.Life` | Quando una forma deve finire e che cosa costa: vita, Ambizione |
| `Helpless` | Uno stato che toglie ogni azione: svenuto, congelato. Uno solo alla volta |
| `Heat` | Che cosa scalda, per ciò che il fuoco scioglie |
| `Wound` e il tag `body_blow` | La natura di un colpo, una sola fra sei, e se viene dal corpo: solo quelli li riveste l'Armatura |
| `Toughness` | Quanta parte di ogni natura passa, per un frutto. L'Armatura e l'agalmatolite passano intere |
| `BodyTrait` | Ciò che un corpo fa in più quando viene colpito, solo se il frutto è acceso |
| `Blows` | Colpire, trattenere, chiedere se qualcuno si può afferrare, avvisare chi lancia la mossa |
| `Motion` | Il movimento che il gioco del giocatore calcola da sé, come la scivolata e la salita |
| `Zone` | Un'area che resta sul campo per secondi: nube, pozza, palude. Non si salva con il mondo |
| `Borrowed` | Un blocco temporaneo che poi rimette ciò che c'era |
| `Clinging` | Ciò che un corpo ha addosso, e quanto: sale con le mosse e scende da sé |
| `PerBody` | Un appunto per ogni corpo. Mai una `WeakHashMap`: per Minecraft client e server, o chi rinasce e chi è morto, sono uguali |
| `LimbView`, `Solid` | Arti trasformati e oggetti disegnati dalla mod, anche in prima persona: lame, aculei, molle, ombrello |
| `Relocate` | L'unico modo per spostare o scambiare qualcuno all'istante: mai dentro un muro |
| parte `reach` di un effetto | Un raggio lungo quanto la distanza dal bersaglio |

Scegli il tipo di ogni mossa in base al manga:

- `Move.Quick` parte subito: un gesto solo;
- `Move.Charged` si carica e parte al rilascio: chi la usa raccoglie qualcosa prima;
- `Move.Sustained` dura finché si tiene premuto: raffiche e scudi.

Regole che hanno funzionato:

- Danni e colpi si decidono **solo sul server**. L'effetto non fa mai danno.
- Un colpo che vola avanza un pezzo per tick, con gli stessi `travelTicks` dell'effetto. Così colpisce quando il fuoco
  arriva, non quando si preme il tasto.
- Ogni bersaglio viene colpito una volta sola per colpo. Per ciò che dura, un tempo minimo fra due bruciature **per
  vittima**.
- La spinta è parte della potenza: senza, anche un'esplosione enorme sembra leggera.
- Una meccanica propria del frutto non si condivide con altri. `Fx`, il package `crazypiece.move`, `HitTrait` e `Sea` invece
  sono di tutti.
- Il corpo di un Rogia chiede a `HitTrait.reachesRogia` se un colpo lo tocca, sia per il danno sia per il proiettile.
- Il nome di una mossa è unico in tutta la mod: due uguali fermano l'avvio.
- Il tipo di danno del frutto va nel tag `crazypiece:devil_fruit`, così cresce con il Potere del frutto. Nel codice delle
  mosse si scrive il danno senza TP.
- Limiti e debolezze si scrivono insieme ai poteri. Tutti i frutti hanno già l'acqua (`Sea`); il resto è del frutto.

Per aggiungere il frutto al gioco (lo fa `nuovoFrutto`):

1. una voce in `DevilFruit`, con nome, nome dell'oggetto, `<Frutto>Moves.ALL` e il metodo che registra il corpo. Oggetto,
   scheda creativa ed eventi vengono da lì;
2. `FxClient.preload(<Frutto>Fx.ALL)` in `CrazyPieceClient`;
3. il tipo di danno in `data/crazypiece/damage_type`, con il suo messaggio di morte.

## 5. Animazioni

Stanno in `assets/crazypiece/player_animations/<frutto>.json`, con lo stesso nome dell'effetto. Una mossa tenuta ne ha due:
`<mossa>.windup` e `<mossa>.loop`.

- Parti dalla posa della vignetta. Il gesto deve riconoscersi anche senza effetto: dita a pistola, dita incrociate, artiglio.
- Muovi anche busto, gambe e braccio opposto. Un braccio da solo sembra un errore.
- Ritmo: preparazione corta, scatto in uno o due tick, posa tenuta circa mezzo secondo, ritorno morbido.
- In **prima persona** le braccia alzate coprono la vista. Con le braccia a circa -165 gradi, aprile di 28 gradi in fuori.

## 6. Effetti

### Le parti di un effetto

Un effetto è potente quando ha tutte queste parti, non quando ha molte particelle. Una mossa piccola può saltarne qualcuna.

| Parte | A che cosa serve | Nella Mera Mera |
| --- | --- | --- |
| Preparazione | avverte e crea attesa | Enkai: il fuoco corre verso i piedi |
| Nucleo | il punto più luminoso, dice dove guardare | `glow` |
| Corpo | la massa, cioè la dimensione che si percepisce | `blaze` |
| Lingue | i bordi vivi, il dettaglio | `flame` |
| Scia | la velocità | `comet`, `trail` |
| Luce | illumina il terreno e i giocatori | `light`, `flashLight` |
| Calore | deforma l'aria | materiale `HEAT_HAZE` |
| Impatto | lampo, esplosione, onda, scintille | `blast`, `shockwave`, `sparks` |
| Residuo | la prova che è successo davvero | `scorch`, `darkSmoke` |
| Scossa | il peso | `shake` |
| Suono | almeno due, uno acuto e uno grave | `sound` |

### Come si costruisce

Gli effetti nascono da ricette Java in `src/dev/java/crazypiece/dev`. Gli strumenti comuni sono in `FxRecipe`, un file per
frutto li usa, come `MeraRecipes`. Ogni nuova ricetta va anche nell'elenco di `FxAuthor`.

```
gradlew runAuthorFx -Pfx=mera/hiken,mera/entei
```

riscrive solo quei file `.fx`. Se ne hai ritoccato uno nell'editor di Photon, non rigenerarlo.

Assi: X avanti, Y in alto, Z a destra. L'oggetto `travel` vola al bersaglio nei `travelTicks`, `impact` è già lì. Gli
effetti tenuti hanno le sezioni `windup`, `loop` e rilascio.

Un esempio, il cuore di un colpo che vola ed esplode:

```java
var travel = r.group("travel");
r.comet(travel, flight, 1.3f, 0.5f);                       // testa, coda, fumo, faville

var impact = r.group("impact");
r.blast("blast", impact, blaze(), 1.6f, flight, 46, 10, 22, 3, 10, 2.4f, 4.4f);
r.sparks("sparks", impact, 1, flight, 70, 16, 38, 5, 18, 0.08f, 0.2f);
r.shockwave("shockwave", impact, flight, 14, 9);
r.scorch(impact, flight, 3.5f, 50);                        // fuochi sul terreno, solo grafica
r.flashLight(impact, flight, 18, 80, 26);
r.shake(impact, flight, 1.2f, 11, 32);                     // gradi, tick, distanza
```

### Renderlo imponente

1. **Particelle più grandi, non di più.** Resta sotto circa 2.000 particelle vive per mossa, e misura il peso con
   `gradlew runCheckLoad -Pload=mera/hiken`: il `p95` deve restare sotto i 10 ms a 1080p su una RTX 3060. Pesano le nubi
   grandi che si coprono a vicenda vicino alla camera. Una nube di Entei è larga da 6
   a 11 blocchi.
2. **Un materiale con corpo.** `blaze` copre ciò che ha dietro: cento nubi sovrapposte restano arancioni e se ne vedono i
   rilievi. Con la sola luce sommata lo stesso fuoco diventava una macchia bianca e piatta. Per un altro elemento, copia
   l'idea e cambia i colori: `colors(...)` va dal punto più freddo al più caldo.
3. **Il colore cambia nel tempo.** Appena nato è chiaro, poi si raffredda e finisce in fumo.
4. **Contrasto di scala.** Faville minuscole accanto a nubi enormi: è il confronto a far sembrare grandi le nubi.
5. **Tempi diversi.** Lampo in 2-9 tick, corpo in 20-40, fumo e residui in 60-130.
6. **Le due viste.** Da fuori conta la sagoma, in prima persona conta poter ancora mirare.

### Errori già fatti

| Si vede | Causa | Rimedio |
| --- | --- | --- |
| Macchia bianca | troppa luce sommata | `blaze`, oppure `flame` con meno luce |
| Buco scuro al centro dell'esplosione | il fumo è disegnato sopra al fuoco | ordine: calore -2, fumo -1, fiamme 0 (`emitter` lo fa già) |
| Le fiamme spariscono vicino al calore | la distorsione ridisegna la scena | stesso ordine di sopra |
| Colonna spezzata in palline | il colpo fa più blocchi per tick di quanto è larga la nube | far nascere le particelle in un `Box` lungo quanto il tratto |
| Schermo coperto in prima persona | particelle addosso alla camera | `near` per le mani, `clearOfCamera` di norma, `huge` se chi lancia sta dentro al fuoco |
| Fiamme tagliate di netto dal terreno | nessuna sfumatura | `depth`, già attivo nei materiali comuni |
| Metà effetto sottoterra | si mira spesso ai piedi del nemico | sollevare le forme alte rispetto a `impact`, come la croce di Jujika |
| Carica che sparisce di colpo al rilascio | sezione di rilascio vuota | aggiungere qualcosa che si spegne, come `goOut` |
| Muro buio lontano dal centro | una luce sola | più luci lungo la forma |
| Rettangolo nero al posto di un'onda scura | i materiali di Photon sommano luce, il nero non si somma | un'immagine già colorata con trasparenza, come `drawn` in `FxRecipe` |
| Una bestia di fulmine sembra un groviglio | da dietro la copre chi la lancia | modello OBJ con una sagoma chiara, e foto di lato |
| L'anello al polso copre la mira | in prima persona è a un blocco dalla camera | portarlo a due blocchi e renderlo tenue |
| Un effetto acceso a lungo pesa | particelle rinnovate di continuo | una mesh disegnata dal client a partire da un dato, come `RoomView` |
| Una scossa che non colpisce chi è vicino | il contraccolpo ha già spostato chi la emette | misurare la distanza nella prova, non solo il danno |

## 7. Oggetto, testi e schermata

- **Icona**: 16x16 in `textures/item/<nome>.png`, con la forma e i ghirigori del frutto nel manga, più il modello in
  `models/item`.
- **Icone delle mosse**: una da 16x16 per mossa in `textures/gui/sprites/move/<mossa>.png`. Mostra il gesto del manga, non un
  simbolo generico. Si disegnano in `GuiIcons` e si scrivono con `gradlew runAuthorFx -Pfx=gui/textures`. Finché manca appare
  una sigla, e `runCheckGui` elenca quelle che mancano.
- **Colore del frutto** in `DevilFruit`: lo hanno il nome e le mosse nell'interfaccia. Si deve leggere sul fondo scuro delle
  righe, `#151C2B`, con contrasto di almeno 4,5. `nuovoFrutto` ci mette il primo colore della scheda.
- **Testi** in `it_it.json` e `en_us.json`:
  - `item.crazypiece.<oggetto>` e i messaggi di morte;
  - `move.crazypiece.<mossa>` con `.source` (chi la usa e in quale capitolo) e `.description` (una frase);
  - `fruit.crazypiece.<frutto>` con `.type`, `.power`, `.style` e `.limits`.
- **Schermata del giocatore** (tasto K): non si tocca. Legge mosse, tempi e ricariche dal codice e il resto da quelle chiavi,
  quindi un frutto registrato in `DevilFruit` compare da solo.
- **Scheda**: la tabella delle mosse con i capitoli e i dubbi rimasti. Nel README basta una riga nella tabella dei frutti.

## 8. Prove

Un effetto si giudica guardandolo, non leggendo il codice. Servono un server e due giocatori, così si vede ogni mossa da
fuori e in prima persona. I comandi sono nel README.

Il modo più rapido è una prova automatica del frutto, che `nuovoFrutto` prepara. Estende
`FruitChecks`, che contiene già mosse note, corpo da Rogia, mare, morte, salvataggio, pagine e foto di lato di ogni mossa. Tu
aggiungi in `planMoves` le prove del frutto, con `shot` per salvare un'immagine per tick. `GoroChecks` è nata prima e fa da sé.
`beforeShot` prepara ciò che serve a ogni foto, come una forma o una stanza aperta.

Controlla che ogni prova passi per il motivo giusto. Casi già successi:

- un nemico con ancora in mano l'agalmatolite falsava la prova del mare;
- un nemico con l'intelligenza spenta non si muove nemmeno se lo si spinge: per tirarlo o lanciarlo serve `loose`, non `tough`;
- una prova verde non dice se una cosa si vede: guarda le foto cercando ogni elemento della scheda. Il cerchio della Room non era
  mai stato disegnato e nessuno se n'era accorto;
- per provare con Sodium, Iris o altre mod, metti i loro jar in `run/<prova>/mods`;
- con la telecamera su un altro corpo Minecraft non dice più al server dove va il giocatore: ci pensa `Checks`;
- a stomaco pieno la vita ricresce in fretta e può nascondere un costo che nel gioco non si sentirebbe.

Per provare senza mani, `runClient` e `runClient2` con `-PdevServer` leggono la cartella `run/frames/<client>`: finché esiste il file `record`
salvano un'immagine per tick, `hold` tiene premuto R, `choose` tiene V, `use` il tasto destro, e `scroll` contiene gli scatti della
rotella. Rallenta il gioco con `/tick rate 8` e metti la seconda camera a 20-60 blocchi, di notte: gli errori di luce si vedono lì.

Per ogni mossa:

- [ ] colpisce il bersaglio alla distanza prevista e non colpisce fuori dalla forma che si vede
- [ ] si riconosce dalla sagoma, a confronto con la vignetta
- [ ] non ha macchie bianche, buchi scuri o parti sottoterra
- [ ] in prima persona si riesce ancora a mirare
- [ ] chi guarda la vede intera, e chi arriva a metà vede una carica già accesa
- [ ] il gesto si legge anche da lontano

Per il frutto:

- [ ] senza frutto i tasti non fanno nulla, un secondo frutto uccide, il potere resta dopo la morte
- [ ] in acqua alta i poteri si spengono
- [ ] ciò che nel manga lo ferisce lo ferisce, e il resto no
- [ ] il potere c'è ancora dopo aver chiuso e riaperto il mondo
- [ ] nessun errore nel log e la schermata del giocatore mostra tutti i testi, il colore e le icone

Suono e fluidità vanno provati su un PC vero, con audio e scheda grafica.

## 9. Consegna

1. `gradlew build` e controlla che nel jar non ci siano le classi di `crazypiece.dev`.
2. Aggiorna README e, se hai imparato qualcosa di nuovo, questa guida.
3. Mostra le mosse in un filmato, da fuori e in prima persona, e scrivi che cosa non è stato possibile verificare.

## Fonti usate per la Mera Mera

Su onepiece.fandom.com: `/es/wiki/Fruta_Mera_Mera`, `/wiki/Portgas_D._Ace/Abilities_and_Powers`,
`/wiki/Duel_on_Banaro_Island`, `/wiki/Chapter_159`, `/wiki/Chapter_441`, `/wiki/Chapter_552`, `/wiki/Chapter_572`,
`/wiki/Chapter_787`, `/wiki/Episode_95`. Per Otebisha solo `onepiecewiki.org/devil-fruits/mera-mera-no-mi`.
