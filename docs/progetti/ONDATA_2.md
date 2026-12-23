# Ondata 2: il corpo che cambia

Progetto per l'ondata 2 di `ROADMAP.md`: Bara Bara, Bomu Bomu, Kiro Kiro, Supa Supa, Toge Toge, Bane Bane, Kira Kira e Sube Sube.
**Gli otto frutti sono in gioco** dal 22 dicembre 2026. Che cosa è cambiato rispetto al progetto è in "Com'è andata". Mosse, testi, limiti, prove e fonti di ogni frutto stanno nella sua
scheda in `docs/frutti`. Qui c'è ciò che riguarda più frutti insieme. Il processo resta quello di `guide/GUIDA_FRUTTI.md`.

**In breve.** Otto Paramisha senza elementi: conta il corpo. I pezzi comuni dicono la natura di un colpo, quanto ne passa e come si
disegna un arto trasformato.

**Come leggere le fonti.** Ho letto pagine e riassunti di wiki, non le tavole del manga. Un capitolo scritto senza `?` è stato
trovato in almeno una pagina letta per intero. Danni, distanze, durate e ricariche sono **proposte** da bilanciare.

## Com'è andata

- **Nomi.** `LimbShape` non esiste. Quale arto è trasformato lo dicono già la mossa o la forma accesa, e `LimbView` disegna leggendo quelle.
  Ai pezzi comuni si sono aggiunti `BodyTrait`, `Blows`, `Motion` e `PerBody`; che cosa fanno è in `guide/GUIDA_FRUTTI.md`.
- **`PerBody` nasce da un errore vero.** In Minecraft due entità con lo stesso numero sono uguali. Una mappa comune confondeva il giocatore
  del client con quello del server, e chi rinasce con chi è morto.
- **Le cinque corse** sono rimaste separate.
- **La mano di Bara** è un'entità che si può colpire. L'oggetto resta sempre nell'inventario di Buggy, e la mano lo disegna soltanto.
  Se lui muore, cambia mondo o entra in acqua, la mano è di nuovo attaccata.
- **Ope contro Bara.** Con le braccia tolte da Amputate la mano non parte. È la proposta della tabella degli incontri.

## Come si giocano

| Frutto | Stile in una frase | Si muove | Difende | Il suo limite | Mosse |
| --- | --- | --- | --- | --- | --- |
| [Bara](../frutti/bara.md) | Illusionista a pezzi: colpisce da dove non guardi | macchinina | le lame non lo feriscono | pugni, pezzi lontani esposti | 8 |
| [Bomu](../frutti/bomu.md) | Artificiere: sta dentro le proprie esplosioni | poco | nessuna esplosione lo tocca | fuoco | 6 |
| [Kiro](../frutti/kiro.md) | Bombardiere: sale leggera, cade pesante | in verticale | nessuna | in caduta non sterza | 4 |
| [Supa](../frutti/supa.md) | Duellante d'acciaio: la spada rimbalza, poi taglia | pattina dritto | lame deboli e proiettili | un taglio abbastanza forte | 7 |
| [Toge](../frutti/toge.md) | Assassina da vicino: il muro non ti ripara | trampoli, riccio | punge chi la tocca | lana, distanza | 8 |
| [Bane](../frutti/bane.md) | Pallina da flipper: ogni parete lo accelera | rimbalzi in linea retta | nessuna | campo aperto, colpi presi in volo | 3 |
| [Kira](../frutti/kira.md) | Muro che avanza: prende il colpo per gli altri | lento, una carica | quasi tutto, da diamante | ghiaccio, vigore | 3 |
| [Sube](../frutti/sube.md) | Pattinatrice intoccabile: devia tutto, non si ferma | scivola in discesa | armi e prese scivolano via | elementi, stivali, nessun freno | 1 |

Bane, Kira e Sube hanno poche mosse perché il manga ne mostra poche. È la regola della roadmap: non si inventano per arrivare a
un numero.

## Chi resiste a che cosa

È la tabella che distingue l'ondata. Il numero è quanta parte del danno passa.

| Colpo | Bara | Bomu | Kiro | Supa | Toge | Bane | Kira da diamante | Sube |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Contundente | 1 | 1 | 1 | 0,5 | 1 | 1 | 0,1 | 0 |
| Taglio | 0 | 1 | 1 | 0 sotto 12 danni | 1 | 1 | 0,1 | 0 |
| Punta in mischia | 0 | 1 | 1 | 0 sotto 12 danni | 1 | 1 | 0,1 | 0 |
| Proiettile | 1 | 1 | 1 | 0 | 1 | 1 | 0,1 | 0, deviato |
| Esplosione | 1 | 0 | 1 | 1 | 1 | 1 | 0,1 | 1 |
| Fuoco, fulmine, ghiaccio | 1 | 1 | 1 | 1 | 1 | 1 | 1 | 1 |
| Caduta | 1 | 1 | 0 la propria | 1 | 1 | 0 | 1 | 1 |
| Con l'Armatura accesa | 1 | 1 | 1 | 1 | 1 | 1 | 0,4 | 1 |

Che cosa viene dal manga e che cosa no:

- **Trovati nelle fonti:** Bara e le lame, Bomu e le esplosioni, Supa con lame e pallottole, Kira contro Mihawk, Sube con armi e pugni.
- **Scelte della mod, da verificare:** la metà dei contundenti su Supa, la soglia di 12, i decimi di Kira, le cadute di Bane, le
  esplosioni su Sube, l'Armatura contro tutti.

## I casi che rischiano di somigliarsi

- **Supa, Toge e Kira.** Supa para e taglia, anche da lontano. Toge non para niente ma colpisce attraverso la pietra. Kira non
  attacca quasi mai e protegge un alleato.
- **Kira e Sube** ignorano quasi tutte le armi. Kira è lento, sceglie quando, e paga vigore. Sube è sempre protetta, ma non sa
  fermarsi e fa danno solo in corsa.
- **Bane e Gomu.** Gomu si aggancia dove vuole con il braccio. Bane ha bisogno di una superficie sotto i piedi, va dritto e
  accelera a ogni rimbalzo. Il suo pugno a molla si porta carico mentre si cammina, il Pistol no.
- **Bara e Ope.** Ope smonta gli altri dentro la Room. Bara smonta sé stesso ovunque, e resta senza la mano che ha lanciato.
- **Bomu e Mera.** Mera lascia fuoco sul campo. Bomu lascia solo fumo e spinta.
- **Kiro e leopardo** cadono addosso. Il leopardo segue la preda, Kiro scende in verticale e può mancarla.

Cinque mosse sono corse in linea retta, e sono il rischio più grande:

| Mossa | Che cosa la rende diversa | Come si evita |
| --- | --- | --- |
| Atomic Spurt (Supa) | attraversa tutti e taglia, solo sul terreno | saltare |
| Brilliant Punk (Kira) | parte piano, nessun colpo la ferma, il primo colpito vola via | spostarsi durante la carica |
| Spring Snipe (Bane) | parte anche da muri e soffitti, velocissima | colpirlo in volo: fa il doppio |
| Sea Urchin Stinger (Toge) | breve, 7 blocchi, a testa bassa | allontanarsi, o lana |
| Sube Sube Spur (Sube) | non è uno scatto: è un modo di muoversi che dipende dalla pendenza | salite, elementi |

## Che cosa bloccava l'ondata

Era lo stato del codice prima di cominciare. Tutte le righe sono risolte.

| Che cosa | Dove |
| --- | --- |
| `Wound` sa dire solo se un colpo è contundente. Taglio, punta, proiettile ed esplosione non si distinguono | `Wound.isBlunt`, usato da `GomuBody` |
| Il tridente è fra le armi da taglio. Per Bara e Supa non cambia, ma la natura giusta è "punta" | tag `crazypiece:cutting` |
| Le lame di Supa, gli aculei di Toge e la mano armata di Bara vengono dal corpo: i danni nuovi vanno in `body_blow` e non in `blunt`, come `leopard_claw` | tag dei tipi di danno |
| Una freccia deviata deve proseguire: `ProjectileImpactEvent` annullato la lascia passare dritta | come in `RogiaBody`; `GomuMoves.sendBack` già cambia la direzione |
| La mano di Bara porta l'oggetto impugnato, che non deve duplicarsi né perdersi | da progettare con il frutto |
| Nessun oggetto dice "sono di stoffa" | serve un tag di blocchi, per esempio `crazypiece:cloth` |

## Pezzi comuni

Restano piccoli e ognuno possiede un dato solo, come nell'ondata 1. È il progetto di partenza: ciò che è cambiato è in "Com'è andata".

| Pezzo | Possiede | Nasce con | Lo riuserà |
| --- | --- | --- | --- |
| `Wound` allargato | la natura di un colpo, una sola fra sei | Sube | ogni corpo che resiste |
| `Toughness` | quanta parte di ogni natura passa, per un frutto | Sube | Bara, Bomu, Supa, Kira; ondate 8, 10 e 11 |
| `LimbShape` | quale arto è diventato che cosa | Supa | Toge, Bane; ondata 7 |

### Natura del colpo

```java
/** Che ferita fa un colpo. Ne ha sempre una sola. */
public enum Wound {
    BLUNT, CUT, PIERCE, SHOT, BLAST, OTHER;    // OTHER: fuoco, fulmine, ghiaccio, magia, fame

    public static Wound of(DamageSource source);
}
```

`GomuBody` passa da `Wound.isBlunt(source)` a `Wound.of(source) == BLUNT` nello stesso passo, e il vecchio metodo sparisce.
`runCheckGomu` deve dare lo stesso risultato di prima.

### Resistenza

```java
/** Quanto danno passa per ogni natura. Chi non c'è passa intero. */
public record Toughness(DevilFruit fruit, Map<Wound, Float> passing, FxCue shrug) {
    public void register(IEventBus gameBus);
}
```

- L'Ambizione e l'agalmatolite le chiede a `HitTrait.reachesRogia`, come i Rogia: se il colpo le porta, passa intero.
- Agisce prima di `Armament.strike`, che ascolta con priorità `LOWEST`. Così il bonus dell'Armatura si conta sul danno giusto.
- **Che cosa succede dopo il colpo resta del frutto.** Sube devia, Supa scopre chi colpisce, Bara si divide. Se finisse qui, i
  frutti tornerebbero a somigliarsi.
- La soglia di Supa e il diamante di Kira, compresi i quattro decimi contro l'Ambizione, dipendono dal colpo o dallo stato: li
  decidono i loro corpi, non questo pezzo.

### Arti trasformati

`LimbShape` dice a tutti quale arto è diventato lama, aculeo o molla. Il disegno è uno strato `ArmLayer` per frutto, come
`StretchLayer` e `BlackArms`, quindi si vede anche in prima persona. In comune c'è il dato, non il modello.

Kira non lo usa: il diamante è un materiale sopra la skin. Bara nemmeno: i suoi pezzi stanno lontani dal corpo.

### Che cosa non mettere in comune

- **Le cinque corse.** Due di loro divideranno qualche riga, ma un motore unico le renderebbe uguali. Si valuta dopo la terza.
- **I pezzi di Bara e `Operated` di Ope.** Uno dice che cosa manca a una vittima, l'altro dove vola un pezzo che obbedisce.
  Possono dividersi solo il disegno del taglio.

## Come i frutti si toccano

Nessun frutto conosce la classe di un altro: la regola guarda la natura del colpo o il peso.

| Incontro | Che cosa succede | Dove sta la regola |
| --- | --- | --- |
| Supa, Toge o Bara armato contro Gomu | feriscono: sono lame e punte | `Wound` |
| Bane, Kiro o Kira contro Gomu | niente danno, solo spinta | `Wound`: sono contundenti |
| Bomu contro Kiro da un chilo | vola in alto, pronta a cadere | la spinta vale il triplo |
| Bomu contro Bomu | niente danno, e uno può ingoiare i colpi dell'altro | `Toughness`, `swallow_blast` |
| Hie contro Kira | il ghiaccio lo ferma e spegne il diamante, come al 568-569 | `Helpless` |
| Presa contro Sube | scivola via: Tail Grip, Chi wo Hau Bara Bara Ho, Zenshin Kibaku | una domanda sola, "si può afferrare?" |
| Ope contro Bara | le lame non fanno danno, ma Amputate gli toglie comunque il controllo delle braccia | `Operated`; proposta di Claude, federico può cambiarla |
| Supa contro Kira | il diamante vince. Nel manga è rimasta una battuta di Mr. 1 a Zoro (195) | `Wound` |

Ogni riga ha la sua prova in gioco, nei `runCheck` dei frutti.

## Ordine di lavoro

Ogni passo compila e finisce con una prova. Il successivo parte solo se è verde.

| # | Passo | Prova che lo chiude |
| --- | --- | --- |
| 0 | Prova dei pezzi di Bara, solo in `src/dev`: mano che vola con una spada, festival a cento pezzi, prima e terza persona | fatta: un centinaio di pezzi veri, vedi "Esito della prova dei pezzi di Bara" |
| 1 | `Wound` a sei nature, Gomu spostata | `runCheckGomu` verde come prima |
| 2 | Sube: `Toughness`, deviazione, scivolata | tabella delle resistenze; freccia che prosegue |
| 3 | Kira: diamante, scudo per un alleato | Hie contro Kira; alleato protetto |
| 4 | Bomu: esplosioni che non rompono blocchi | nessun blocco cambiato; creeper a 0 |
| 5 | Supa: `LimbShape`, soglia del taglio | ferro 0, netherite critica piena |
| 6 | Toge: aculei attraverso la pietra, tag della stoffa | pietra sì, lana no |
| 7 | Bane: rimbalzi | mai dentro un muro a velocità massima |
| 8 | Kiro: peso, caduta | altezza e danno; Bomu la solleva |
| 9 | Bara | l'oggetto in mano non si duplica mai |
| 10 | Ondata intera | ogni riga della tabella degli incontri; peso di tutti gli effetti |

La prova di Bara viene per prima perché è il punto meno certo. Il frutto viene per ultimo perché chiede il lavoro più grande.
Bomu precede Kiro perché serve a provare la spinta su un corpo leggero.

## Peso degli effetti

Vale il limite della guida: `p95` sotto 10 ms a 1080p su RTX 3060, misurato con `runCheckLoad` appena l'effetto è pronto. Massimo due
istanze insieme. Tre casi da guardare:

| Che cosa | Limite proposto | Perché |
| --- | --- | --- |
| Corpo di diamante | 2 ms | resta acceso a lungo, e i riflessi costano |
| Bara Bara Festival | 6 ms | cento pezzi con la skin vera, vicini alla camera |
| Sei scoppi del Breeze Breath in tre secondi | nessuno scatto oltre 50 ms | gli scoppi si sovrappongono |

Misure finali del 22 dicembre 2026, una sola istanza. La scena vuota sta fra 1,1 e 1,4 ms, con un caso a 3,3 subito dopo due effetti
grandi insieme.

| Che cosa | `p95` | Fotogramma peggiore |
| --- | --- | --- |
| Tutti gli effetti degli otto frutti | da 1,1 a 2,1 ms | 19,6 ms, Sube Sube Spur |
| Corpo di diamante | 1,2 ms | 10,1 ms |
| Festival in terza persona | 1,6 ms | 6,4 ms |
| Festival in prima persona | 1,4 ms | 17,7 ms |
| Stinger Hedgehog sul giocatore | 2,1 ms | 8,5 ms |
| Bara Bara Car | da 1,6 a 2,4 ms | 9,0 ms |

`runCheckLoad` accende Festival, aculei, lame e molle su un giocatore, perché su un mob non si disegnano. Controlla anche che siano
accesi fino alla fine della misura, e dopo salva le immagini.

### Esito della prova dei pezzi di Bara

Passo 0, fatto il 22 dicembre 2026 in una copia separata: il codice di prova non è nel progetto. **Il Festival usa un centinaio di pezzi
veri.** Il peso non è il limite, purché tutti i pezzi stiano in un disegno solo.

| Scena | `p95` nei tre giri |
| --- | --- |
| Vuota | 0,59-0,73 ms |
| 98 pezzi, taglio rosso con una texture a parte | 2,39-3,26 ms |
| 98 pezzi, taglio preso dalla skin | 0,73-0,75 ms |
| 194 pezzi, taglio preso dalla skin | 0,78-0,87 ms |
| 61 pezzi, testa e mani intere | 0,63-0,75 ms |
| Quattro nugoli da 61 insieme | 0,89-1,05 ms |

Misure senza altre istanze aperte, ma in una finestra da 854x480 e su un pavimento vuoto. Il frutto vero va rimisurato a 1080p con
`runCheckLoad`.

- **Un disegno solo.** Con due texture alternate per ogni pezzo il fotogramma dura circa quattro volte quello vuoto. Il taglio usa quindi la
  texture della skin, scurita. Con il rosso il nugolo sembrava fatto di coriandoli.
- **Testa e mani intere, il resto minuto.** La testa intera fa riconoscere il giocatore, ma 61 pezzi sono radi. Da provare con il frutto: testa e
  mani intere e cubetti di 2 pixel per il resto, circa 117 pezzi secondo il conto.
- **La mano si disegna nel mondo**, non in uno strato del corpo: altrimenti sparisce quando Buggy è fuori dall'inquadratura e in prima persona.
- **La mano vola con la lama in avanti.** Di lato si legge come un affondo. Con il pugno in avanti la spada resta dritta verso l'alto.

Da risolvere con il frutto: in terza persona il corpo copre la mano che vola dritta, in prima persona la mano lontana è piccolissima, e i
pezzi che passano davanti alla camera coprono parte dello schermo. La faccia tagliata dell'avambraccio non si è vista in nessuna foto.

## Rischi

| Rischio | Come si affronta |
| --- | --- |
| Sube e Kira ignorano i nemici comuni, come i Rogia | È il manga. Sube perde gli stivali e fa danno solo in corsa, Kira paga vigore. Il resto si bilancia con mob che hanno Haki |
| Un frutto con una mossa sola sembra povero | Sube si prova per prima: se scivolare non diverte da solo, si rivede il corpo, non si aggiungono mosse inventate |
| Trattenere e sollevare annoia chi lo subisce | Durate brevi sui giocatori e una pausa prima di ripetere, come nell'ondata 1 |
| Colpire attraverso i muri sembra scorretto | Un blocco solo, foro visibile sulla parete, e la lana come riparo |
| Velocità alte dentro muri o fuori dal mondo | Corse e rimbalzi fermati dalle collisioni di Minecraft, mai spostamenti diretti |
| Aspetto dei frutti | Trovata una descrizione solo per Bara e Supa. Gli altri sei avranno un'icona provvisoria |

## Decisioni di federico

Prese il 22 dicembre 2026. Le schede le seguono già.

1. **Armatura contro Sube, Bara e Supa:** passa intera, come contro i Rogia. Le fonti non chiariscono, quindi è una scelta della mod.
2. **Lancio dell'iceberg di Jozu:** escluso, perché è forza sua e non del frutto. Resta possibile nello skill tree.
3. **Stivali e Sube:** con gli stivali non si scivola. È fedele al manga e costa un pezzo di armatura.
4. **Esplosioni di Bomu:** non rompono blocchi, nemmeno con un'opzione del server.

## Che cosa resta da verificare

- **Capitoli in conflitto:** 10.000 Kilo Press (112 in una fonte, 111 o 122 nell'altra), Spiral Hollow (195 o 194), bersaglio del primo
  Spring Snipe. Le schede dicono quale ho scelto e perché.
- **Mosse mai riuscite nel manga:** Zenshin Kibaku e Kilo Guillotine vengono fermate prima. La loro potenza è una stima.
- **Capitolo mai trovato:** l'esplosione di Mr. 5 che solleva Miss Valentine, i proiettili contro Buggy, il fumo di Smoker contro Alvida.
- **Peso minimo di Kiro:** 1 chilo o 1 grammo.

## Fonti

Lette il 22 dicembre 2026. Ogni scheda ha le sue. Le principali sono [OPwiki](https://opwiki.org), in tedesco, che dà il capitolo di ogni
mossa, e Daddy Jim, in inglese, per corpo, limiti e riassunti dei capitoli. Quando le due non sono d'accordo la scheda
lo dice. Le pagine di Fandom si leggono solo attraverso i risultati di ricerca.
