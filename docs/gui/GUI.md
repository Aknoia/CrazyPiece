# Interfaccia

Lo stile di tutti i pannelli della mod, moderno e da gioco di ruolo, preso dalle immagini che federico ha messo in
[`riferimenti`](riferimenti). È nel codice dal 22 dicembre 2026. Ogni pannello nuovo segue questo documento.

**In breve.** La schermata K occupa tutto lo schermo. Ogni sezione ha il suo colore. Il personaggio sta in piedi su una pedana
luminosa a sinistra, e i dati stanno in pannelli scuri con gli angoli tagliati. In fondo c'è sempre la riga dei tasti. Lo
stesso stile vale durante il gioco. Le pagine non calcolano le posizioni: elencano dei blocchi, e il resto lo fa un pezzo solo.

Le immagini qui sotto sono foto del gioco, salvate da `gradlew runCheckGui`.

![Personaggio, Panoramica](panoramica.png)

![Personaggio, Statistiche](statistiche.png)

![Poteri, Tecniche](tecniche.png)

![Poteri, Haki](haki.png)

![Durante il gioco, con V premuto](schermo.png)

## Che cosa prendiamo dalle immagini

| Nelle immagini | Da noi |
| --- | --- |
| Targa in alto a sinistra con numero, titolo grande e una riga di spiegazione | uguale |
| Fascia con nome e identità | nome, livello e frutto, nel colore del frutto |
| Riquadri con TP e soldi | uguale, TP e Belly |
| Linguette larghe, una per sezione, ognuna con il suo colore | uguale, solo per le sezioni che esistono |
| Rombo giallo sulla linguetta | c'è qualcosa da fare lì, per esempio TP liberi |
| Pillole sotto le linguette | le pagine della sezione |
| Personaggio sulla pedana, con la targhetta sotto | uguale. La targhetta dice che cosa è scelto |
| Pannelli con testata sfumata, quello principale più luminoso | uguale |
| Righe inclinate, quella scelta piena di colore | uguale, per le mosse |
| Catena di forme con il lucchetto e il motivo | forme dell'Haki, poi skill tree |
| Pulsante oro per confermare, grigio con il motivo quando è bloccato | uguale |
| Tasti in fondo allo schermo | uguale, cambiano con la pagina |

**Che cosa non prendiamo.** Contenuti e nomi di quelle immagini sono di un altro gioco. Le immagini della nostra
interfaccia si disegnano da zero. Non ci sono pagine per cose che la mod non ha: niente obiettivi, allenamento o mondo.

Le immagini non mostrano lo schermo durante il gioco. Quella parte è una mia proposta nello stesso stile.

## Che cosa comprende

| Pannello | Dove |
| --- | --- |
| Schermata K, a tutto schermo | `PlayerScreen` e le pagine in `client/screen` |
| Targa: livello, riserve, Haki acceso | `LevelHud` |
| Mossa scelta, e le sei caselle con V | `MoveHud` |
| Sotto il mirino, la carica della mossa tenuta: al massimo è oro con la scritta MASSIMA; di una mossa continua, il tempo che resta | `ChargeHud` |
| Livello raggiunto, Haki risvegliato, nuovo rango, notizie sulle taglie | `Notices` |
| Negozio e dialoghi | `ResidentScreen` e `ResidentPage` |
| Scambio fra due giocatori | `ExchangeScreen` e `ExchangePage` |
| Suggerimenti al passaggio del mouse, solo dentro la schermata K | `PlayerScreen` |
| Skill tree, maestri | non esistono ancora: nascono con questi pezzi |

**Resta fuori:** cuori, fame, barra degli oggetti, inventario e menu di Minecraft. Restano fuori anche il buio dello
svenimento, che è un effetto e non un pannello, il manifesto della taglia, che è un foglio di carta appeso al muro, e il giornale,
che si apre come un libro.

## Sezioni e pagine

| Sezione | Colore | Pagine | Quando |
| --- | --- | --- | --- |
| **Personaggio** | verde `#62E38C` | Panoramica, Statistiche | subito |
| **Poteri** | azzurro `#45C8FF` | Frutto, Tecniche, Haki | subito |
| **Abilità** | viola, da scegliere | un albero per ramo | fase 3 |
| **Fazione** | rosso `#FF6A5E` | Rango, Ciurma, Taglia | subito |
| **Guida** | arancio `#FFA84A` | Tasti, Regole | subito, sempre ultima |

La pagina delle mosse si chiama **Tecniche**, così "Abilità" resta libero per lo skill tree.

**Panoramica.** Quattro pannelli: identità, condizioni, imprese e prossimi passi. I prossimi passi si ricavano da dati che il
client ha già: TP liberi, prossimo Haki o forma da sbloccare, caselle vuote. Un clic porta alla pagina giusta.

**Statistiche.** Le cinque caratteristiche con barra e pulsante **+**. In alto si sceglie quanto dare: 1, 10 o tutto. A destra
gli effetti: passando su una caratteristica si vede in verde come cambierebbero. I TP spesi non tornano indietro, quindi per 10
e per tutto il pulsante va **tenuto premuto**.

**Frutto.** Il personaggio a sinistra. A destra icona grande, nome, tipo, poi potere, stile e limiti. Senza frutto spiega che
cosa sono e dice che chi ne mangia uno non può più nuotare.

**Tecniche.** Una fascia divide le mosse per origine: frutto e Haki, più avanti gli stili. Elenco, dettaglio e sei caselle sempre in vista. Si
clicca una casella, o si preme un numero da 1 a 6, per metterci la mossa scelta. Il pulsante oro la toglie.

**Haki.** Tre colonne. A sinistra i tre tipi con le forme ottenute, al centro la catena delle forme, a destra il dettaglio con
i requisiti. Il lucchetto dice sempre che cosa manca.

**Guida.** Tasti veri, presi dalle opzioni del giocatore, e regole dei frutti.

**Skill tree** (fase 3). Un ramo piccolo usa la catena dell'Haki. Uno grande è un albero da trascinare nel pannello al centro.
Il dettaglio a destra e il pulsante oro da tenere premuto restano uguali.

**Rango.** La scala della fazione al centro, dal posto più alto, con il proprio segnato in oro. A destra che cosa serve per il rango scelto e
l'incarico in corso. Un civile legge come si entra in ogni fazione.

I gradini con pochi posti dicono chi li tiene, e da lì si sfida o si risponde a una sfida. I Draghi Celesti trovano rendita, scorta e tributo.

**Ciurma.** Senza ciurma spiega come si fonda. Con una ciurma mostra bandiera, compagni e ruoli; i comandi del capitano li vede solo il capitano.

**Scambio.** Due colonne, la propria e quella dell'altro, con oggetti e Belly. Se un'offerta cambia, le conferme cadono e si vede.

**Taglia.** Il proprio manifesto con cifra ed epiteto, e che cosa fa salire la taglia. Mentre si scrive l'epiteto le lettere e i numeri non
cambiano pagina.

**Negozi e maestri.** I negozi ci sono, i maestri arrivano con la fase 3. Si aprono parlando con un personaggio. Usano la stessa cornice senza linguette, con il
personaggio sulla pedana al posto del giocatore.

## Durante il gioco

Tre pezzi, ognuno in un posto suo:

- in basso a sinistra la targa: livello, XP, TP liberi. Vigore e Haki compaiono solo se non sono pieni. Sopra stanno gli
  Haki accesi, uno per riga, e al loro posto il conto alla rovescia quando l'Haki è esaurito. La targa si stringe per stare
  accanto alla barra degli oggetti. Se non c'è posto sale sopra i cuori. Gli Haki accesi coprono l'inizio delle ultime righe
  della chat, e solo finché sono accesi;
- in basso a destra la mossa scelta, con la ricarica. Tenendo **V** si apre la colonna delle sei caselle con i nomi;
- in alto al centro gli avvisi, uno alla volta, per circa 3 secondi. Scendono sotto le barre dei boss, se ci sono.

Gli errori brevi, come "Non hai abbastanza Haki", restano sopra la barra degli oggetti: servono lì, dove si guarda.

## Lo stile

1. **Il colore dice dove sei.** Sfondo, bordi, pedana e scelta prendono il colore della sezione.
2. **L'oro dice che cosa conta.** Numeri da spendere, casella scelta, pulsante che conferma. Mai decorazione.
3. **Il colore del frutto resta al frutto.** Lo hanno il suo nome e le icone delle sue mosse, in ogni sezione.
4. **Un pannello solo comanda.** Il principale ha il bordo più chiaro e gli angoli tagliati più grandi.

| Nome | Colore | Uso | Contrasto |
| --- | --- | --- | --- |
| `BASE` | `#05080E` | fondo dello schermo e testo sui colori pieni | |
| `PANEL` | `#0A101C` | interno dei pannelli | |
| `ROW` | `#151C2B` | righe | |
| `VIOLET` | `#6A4FD8` | parte bassa dei bordi, che sfumano dal colore della sezione | |
| `TEXT` | `#F2F6FB` | testo | 15,7 |
| `MUTED` | `#A3AFC2` | etichette | 7,7 |
| `OFF` | `#7C879A` | spiegazioni e cose bloccate | 4,7 |
| `GOLD` | `#FFD34E` | ciò che conta | 11,9 |
| `GOOD` | `#5FE39A` | pronto, attivo | 10,5 |
| `BAD` | `#FF6B62` | attesa, esaurito, vita | 6,1 |
| `VIGOR` | `#7BDB5C` | riserva di Vigore | solo barre |
| `HAKI` | `#B796FF` | Haki | 7,2 |
| Frutto | Mera `#FF8A3D`, Goro `#6FC8FF` | nome e mosse | 7,3 e 9,2 |

Il contrasto è calcolato con la formula WCAG sul colore delle righe, il caso peggiore. Per il testo normale servono almeno 4,5.
Ogni frutto nuovo deve superarlo. Il colore non è mai l'unico segnale: c'è sempre anche una parola, un'icona o un bordo.

**Forme.** Angoli tagliati a 45 gradi, 4 unità nei pannelli e 8 in quello principale. Righe inclinate. Rombi piccoli come segni.

**Testo.** Resta il font di Minecraft, che ha gli accenti e le altre lingue. I titoli sono grandi il doppio, in maiuscolo. Una
scala non intera sgranerebbe le lettere.

**Movimento.** Breve: cambiando sezione i pannelli entrano in 120 ms, le barre scorrono fino al nuovo valore, una mossa che
torna pronta lampeggia una volta. Nulla ritarda un clic.

**Suoni.** Quelli dei pulsanti di Minecraft.

## Tasti

| Tasto | Che cosa fa |
| --- | --- |
| **Q**, **E** | sezione prima e dopo |
| **Tab** | passa da un pulsante all'altro, come in ogni schermata di Minecraft |
| Frecce | scelgono nell'elenco |
| **Invio** | conferma, da tenere premuto dove non si torna indietro |
| **1**-**6** | nella pagina Tecniche, mette la mossa nella casella |
| Rotella, Pag su, Pag giù | scorrono |
| **Esc** o **K** | chiudono |

Le linguette non mostrano un numero, a differenza delle immagini: qui i numeri servono alle caselle. Tutto si può fare
anche solo con il mouse.

## Misure

Le immagini sono a 1920 per 1080 con scala 2, quindi con 960 per 540 unità di spazio. La scala automatica di Minecraft a quella
risoluzione è 4 e ne dà un quarto. Perciò **la schermata K sceglie da sé la propria scala** e la rimette a posto quando si chiude:

- è il numero intero più grande che lascia almeno 853 per 480 unità, ma non meno di 2;
- non supera mai la scala automatica di Minecraft, così anche una finestra molto piccola funziona.

| Schermo | Scala | Spazio | Disposizione |
| --- | --- | --- | --- |
| 4K | 4 | 960 per 540 | completa |
| 1440p | 3 | 853 per 480 | completa |
| 1080p | 2 | 960 per 540 | completa, come nelle immagini |
| 720p | 2 | 640 per 360 | senza personaggio nelle Tecniche, senza effetti nelle Statistiche |
| finestra iniziale, 854 per 480 | 2 | 427 per 240 | compatta: senza personaggio, fascia e tasti |

Le soglie sono due, in `Page.Size`: 840 e 640 unità di larghezza. Quando le sezioni saranno cinque, nella disposizione compatta solo quella aperta avrà il nome.

![Tecniche a 720p](tecniche-720p.png)

![Statistiche nella disposizione compatta](statistiche-minimo.png)

La targa, le caselle e gli avvisi durante il gioco seguono invece la scala scelta dal giocatore, come il resto dell'HUD.

**Come si cambia scala.** `PlayerScreen` usa `Window.setGuiScale` aprendosi e chiudendosi, e il gioco ricalcola da solo mouse
e ritaglio. Due punti da rispettare: `init` riceve le misure vecchie e deve rileggerle, e ogni ridimensionamento della finestra
rimette la scala normale prima di chiamare la schermata. `runCheckGui` controlla che la scala torni quella di prima dopo
chiusura, ridimensionamento, morte e uscita dal mondo.

## Icone

Sono 16 per 16. Le disegna il codice in `GuiIcons`, in `src/dev`: `gradlew runAuthorFx -Pfx=gui/textures` le riscrive tutte.

- **Mosse**, in `textures/gui/sprites/move/<nome>.png`, a colori. Ci sono tutte: 12 della Mera, 8 della Goro e 6 dell'Haki. Se una manca
  appare una sigla nel colore del frutto, e `runCheckGui` fallisce dicendo quale.
- **Segni**, in `textures/gui/sprites/icon/<nome>.png`, bianchi perché prendono il colore mentre si disegnano: 3 sezioni, 3 tipi
  di Haki, 5 caratteristiche.
- L'icona di una mossa mostra il gesto del manga, non un simbolo generico: un pugno di fuoco per Hiken, due lance per Shiranui.
- Ogni frutto nuovo porta le sue icone e il suo colore.

## Come è fatta

Una pagina dice quali pannelli vuole e come dividersi lo spazio. Un blocco sa quanto è alto e come si disegna. Un pannello
impila i blocchi, li ritaglia e scorre. Così scorrimento, andare a capo e le tre disposizioni sono scritti una volta sola. Le
alternative scartate erano due: far calcolare ogni posizione alle pagine, e i componenti di LDLib2, che avrebbero legato ogni
pannello a una libreria che oggi serve solo agli effetti.

In `client/gui` c'è ciò che usano schermata, HUD e avvisi:

| Tipo | Che cosa fa |
| --- | --- |
| `Ink` | i colori e i loro significati |
| `Area` | un rettangolo, che si divide in parti |
| `Glide` | un valore che scorre fino a quello nuovo |
| `Brush` | disegna targhe, pannelli, righe, barre, caselle, testi. `Brush.paint(graphics, colore, brush -> …)` |

In `client/screen` c'è la schermata K:

| Tipo | Che cosa fa |
| --- | --- |
| `PlayerScreen` | cornice, scala, sezioni, pagine e tasti |
| `Section` | colore di una sezione, le sue pagine, e se c'è qualcosa da fare |
| `Page` | `layout` restituisce i pannelli, `keys` i tasti da mostrare in fondo, `watched` i dati che la fanno ricostruire se cambiano |
| `Panel` | testata, blocchi impilati, ritaglio e scorrimento. Un pulsante fuori vista non riceve clic |
| `Block`, `Blocks` | un pezzo di pannello, e quelli comuni: paragrafo, titolo, riga, misuratore |
| `Stage` | la pedana con il personaggio e la targhetta |
| `StyledButton`, `ActionButton` | i pulsanti. Se `needsHold()` è vero va tenuto premuto 700 ms |

**Una pagina nuova** è una classe che estende `Page`, una voce in `Section` e i testi `screen.crazypiece.page.<nome>`.

Bordi sfumati, angoli tagliati e pedana sono geometria, non immagini: cambiano colore con la sezione e vanno bene a ogni
misura.

### Chi possiede che cosa

| Dato | Padrone |
| --- | --- |
| Colori e significati | `Ink`, e `Section` per il colore della sezione |
| Colore del frutto | `DevilFruit`, accanto a nome e mosse |
| Scala della schermata | `PlayerScreen`: la imposta aprendosi e la rimette chiudendosi |
| Sezione e pagina aperte | `PlayerScreen`, ricordate fino all'uscita dal mondo |
| Quanto si è scorso | il `Panel`, finché la pagina è aperta |
| Casella scelta, ricariche | `ClientMoves` |
| Avvisi in coda | `Notices` |
| Livello, TP, Haki, mosse | il server |

**Gli avvisi su di sé non chiedono messaggi nuovi.** Quelli sulle taglie degli altri sì, `NewsFlash`, perché il client non ha quei dati. Il client riceve già livello e tipi di Haki risvegliati. `Notices` li confronta
con quelli di prima e mostra la differenza. Il primo valore ricevuto entrando nel mondo non è una novità e non dà avvisi.

Anche "tutto" nelle Statistiche non chiede messaggi nuovi: `SpendPoints` porta già una quantità, e decide il server.

## Prove

`gradlew runCheckGui` va lanciato da solo, perché misura anche il tempo dell'HUD. Controlla:

- la scala e la sua rimessa a posto, a 1920 per 1080, 1280 per 720 e 854 per 480;
- mouse, tastiera, scorrimento, pulsanti nascosti e pulsanti da tenere premuti;
- che ogni mossa abbia la sua icona;
- che l'HUD costi meno di 0,2 ms per fotogramma. Misurato da solo: 0,179 ms.

Salva le foto di ogni pagina alle tre misure, in italiano e in inglese, e quelle della targa e degli avvisi. Quelle vanno
**guardate**: nessuna prova si accorge di un testo che copre un altro.

**Un limite noto.** A 1080p la schermata K usa la scala 2, quindi per chi gioca con una scala più grande le lettere diventano
più piccole del solito. Se dà fastidio, si aggiunge un'opzione "testo grande".

## Decisioni di federico

Lo stile delle immagini è deciso, e federico ha approvato il progetto. Queste scelte sono mie e si possono ancora cambiare:

1. Le sezioni erano tre all'inizio, e le altre compaiono con le loro fasi: ora c'è anche Fazione.
2. La pagina delle mosse si chiama Tecniche, e "Abilità" passa allo skill tree.
3. Per spendere 10 o tutti i TP bisogna tenere premuto.
4. Durante il gioco si vede solo la mossa scelta. Le altre cinque appaiono tenendo V.
