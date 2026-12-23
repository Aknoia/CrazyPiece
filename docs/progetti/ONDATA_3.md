# Ondata 3: sostanze che restano

Progetto dell'ondata 3 di `ROADMAP.md`: Suna Suna, Moku Moku, Numa Numa, Gasu Gasu, Yuki Yuki, Doku Doku, Doru Doru e Beta
Beta. **Gli otto frutti sono in gioco** dal 23 dicembre 2026. Che cosa è cambiato rispetto al progetto è in "Com'è andata". Mosse, testi, limiti, prove e fonti di ogni frutto stanno nella sua scheda in `docs/frutti`. Qui c'è ciò
che riguarda più frutti insieme. Il processo resta quello di `guide/GUIDA_FRUTTI.md`.

**In breve.** Cinque Rogia e tre Paramisha. Le mosse sono 52. La novità è che gli attacchi **restano sul campo**: nubi, pozze, fango, neve
e cera. Servono tre pezzi comuni: una zona che dura, un blocco che torna com'era e il conto di ciò che il bersaglio ha addosso.

**Come leggere le fonti.** Ho letto pagine e riassunti di wiki, non le tavole del manga. Un capitolo senza `?` è scritto in almeno una
pagina. Danni, distanze, durate e ricariche sono **proposte** da bilanciare.

## Com'è andata

- **I tre pezzi comuni** si chiamano come previsto: `Zone`, `Borrowed` e `Clinging`, in `crazypiece.combat`. `Clinging` tiene solo ciò che
  sale e scende da sé: torpore, secco, muco e affondamento. Le dosi di Magellan restano sue, perché hanno un'attesa e due colori.
- **Il disegno di una zona** è un soffio che riparte ogni secondo, non un effetto acceso. Così la zona si muove, si spegne e la vede anche chi
  arriva dopo. Ogni giocatore ne tiene aperte sei al massimo: oltre, sparisce la più vecchia.
- **Un colpo che spinge può rovinare un salvataggio.** Numa sceglie un posto sicuro per chi esce, poi la spinta lo buttava nella lava o nel
  vuoto. Ora spinge solo se è sicuro anche dove si arriva.
- **Una zona agisce solo dentro la sua area.** La tempesta di Suna sollevava il nemico oltre la propria altezza e lo perdeva.
- **Il ghiaccio** ferma pozze, sabbie mobili e palude con un tag di blocchi, `crazypiece:frozen`. Vale anche per il ghiaccio di Minecraft.
- **Beta Beta Chain** lega un nemico a te. Accovacciati, lo lega al suolo.
- **Ope contro Numa** non è stato fatto: era una proposta da valutare.
- **Peso**, misurato il 23 dicembre 2026 con `runCheckLoad`: il più pesante è lo scoppio del gas di Gasu, `p95` 2,4 ms e picco 24 ms. Venti nubi e
  pozze insieme stanno a 2,4 ms, viste da fuori e da dentro. La scena vuota sta fra 1,3 e 2,1 ms, il limite è 10.

## Come si giocano

| Frutto | Stile in una frase | Che cosa lascia | Il suo limite | Mosse |
| --- | --- | --- | --- | --- |
| [Suna](../frutti/suna.md) | Prosciugatore: toglie acqua al campo e al nemico | terreno arido | bagnato è di carne | 8 |
| [Moku](../frutti/moku.md) | Cacciatore: il fumo insegue, afferra e tiene | niente, il fumo torna a lui | fuoco, chi si gonfia | 5 |
| [Numa](../frutti/numa.md) | Ladro senza fondo: inghiotte e conserva | palude | spazi stretti | 5 |
| [Gasu](../frutti/gasu.md) | Chimico: riempie l'aria, poi soffoca o fa esplodere | nubi infiammabili | il fuoco degli altri | 6 |
| [Yuki](../frutti/yuki.md) | Predatrice nella tormenta: toglie la vista e morde | tormenta e muri di neve | calore | 8 |
| [Doku](../frutti/doku.md) | Carceriere: chi lo tocca ha già perso | pozze di veleno | ferisce anche gli amici | 6 |
| [Doru](../frutti/doru.md) | Artista vigliacco: trappole, sosia, armatura | oggetti di cera | fuoco | 9 |
| [Beta](../frutti/beta.md) | Imbroglione: incolla, tira, dà fuoco | fili e grumi esplosivi | fuoco, corpo magro | 5 |

Numa ha poche mosse con un nome perché il manga ne mostra una sola. Le altre sono cose che il frutto fa, con un nome della mod.

## I casi che rischiano di somigliarsi

- **Moku e Gasu.** Il fumo è una mano: prende una persona e la tiene. Il gas è una zona: non tocca nessuno e colpisce chi ci resta.
- **Yuki e Hie.** Hie congela e costruisce. Yuki non può congelare: toglie la vista e il calore, e i suoi muri si rompono. Il calore
  ferisce Yuki, mentre su Hie non è confermato.
- **Doru e Beta.** La cera è dura, separata e si scioglie. Il muco è un filo che unisce due cose e il fuoco lo fa esplodere.
- **Numa e Suna.** Le due zone che trattengono i piedi. Quella di Suna serve terreno arido e tira al centro. Quella di Numa punisce chi si
  agita e finisce dentro il corpo di Caribou.
- **Doku e Gasu.** Il veleno liquido resta a terra e agisce tardi. Il gas sta in aria, agisce subito e finisce.
- **Beta e Gomu.** Gomu si tira verso il punto agganciato. Beta tira il bersaglio o lo scaglia.

Tre mosse chiudono un nemico in qualcosa. Il modo di uscire le distingue:

| Mossa | Come si esce |
| --- | --- |
| Kamakura Jussoushi (Yuki) | scavando il pavimento |
| Candle Jacket (Doru) | fuoco o abbastanza colpi |
| Inghiottire (Numa) | colpendo da dentro, o dopo pochi secondi |

## Che cosa tocca il corpo

| Colpo | Suna | Moku | Numa | Gasu | Yuki | Doku | Doru | Beta |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Colpo normale | passa | passa | passa | passa | passa | ferisce | ferisce | nello strato di muco |
| Ambizione, agalmatolite | ferisce | ferisce | ferisce | ferisce | ferisce | ferisce | ferisce | nello strato di muco |
| Fuoco | regola dei Rogia | non ferisce | regola dei Rogia | ferisce, accende il gas intorno | ferisce | ferisce | ferisce, scioglie l'armatura | fa esplodere lo strato |
| Acqua addosso | lo rende di carne | niente | niente | niente | niente | niente | niente | niente |
| Veleno | regola dei Rogia | regola dei Rogia | regola dei Rogia | regola dei Rogia | regola dei Rogia | immune | ferisce | ferisce |

La "regola dei Rogia" è quella già in gioco: passa attraverso ciò che qualcuno o qualcosa colpisce, mentre ciò che agisce da sé, come il
bruciare o l'effetto Veleno di Minecraft, ferisce. Il veleno di Magellan è un suo colpo, quindi attraversa un Rogia nemico. Le fonti lette non dicono altro per questi casi.

## Pezzi comuni

È il progetto di partenza: ciò che è cambiato è in "Com'è andata".

| Pezzo | Possiede | Nasce con | Lo riuserà |
| --- | --- | --- | --- |
| `Zone` | un'area ferma o in movimento, chi l'ha creata, quanto dura | Gasu | Suna, Numa, Yuki, Doku; ondata 9 per magma, foresta e fuliggine |
| `Borrowed` | un blocco temporaneo e ciò che c'era prima | Yuki | Hie, Doru, Suna |
| `Clinging` | che cosa ha addosso un bersaglio e quanto: secco, veleni, muco, cera | Doku | Suna, Beta, Doru |

### Zona

- Una zona chiede ogni pochi tick chi c'è dentro. La forma è una sfera o un disco, mai un elenco di blocchi.
- Sa rispondere a due domande che servono agli altri: "si accende?" e "si disperde?". Così una fiamma della Mera fa esplodere il gas senza che
  Mera e Gasu si conoscano. Il fuoco è già dichiarato in `Heat`.
- Non si salva con il mondo: dura secondi, e alla chiusura sparisce. Solo i blocchi si salvano.
- **Limite fisso** di zone per giocatore. Quando si supera, sparisce la più vecchia.
- **Manca un effetto fermo che dura.** Oggi `Fx.hold` segue un essere vivente e `Fx.burst` parte una volta sola. Va deciso se dare una durata
  a `burst` o aggiungere una tenuta su un punto. È il primo lavoro dell'ondata.

### Blocco che torna com'era

`MeltingIce` lo fa già: ricorda se c'era aria o acqua e il suo tempo è salvato con il mondo. Neve e cera chiedono la stessa cosa. La parte
comune esce da `MeltingIce`, e `runCheckHie` deve restare verde come prima.

Il terreno arido di Suna è diverso: prende il posto di erba, terra e pietra. Proposta: un disegno sopra il suolo più una zona, **senza cambiare
blocchi**. Costa meno e non può rovinare un mondo.

### Che cosa ha addosso

Un conto per ogni sostanza, che sale con i colpi e scende con il tempo. Cosa succede al massimo resta del frutto: secco rallenta, il
veleno misto non si cura, molto muco blocca, molta cera fa statue. Se finisse nel pezzo comune, i frutti tornerebbero uguali.

### Che cosa non mettere in comune

- **Le prese.** Fumo, abbraccio, muco e cera si rompono in modi diversi. Restano dei frutti, con `Blows.canHold` come domanda unica.
- **Il deposito di Numa.** È un inventario salvato, e serve solo a lui fino all'ondata 8.

## Come i frutti si toccano

| Incontro | Che cosa succede | Da dove viene |
| --- | --- | --- |
| Doru contro Doku | la cera ferma il veleno, il Venom Demon la scioglie | manga, 545-547 |
| Mera contro Moku | fuoco e fumo si annullano | manga, 158 |
| Mera contro Gasu | il gas esplode; Karakuni spegne le fiamme | la seconda viene dal 674, contro Usopp |
| Mera contro Doru e Yuki | si sciolgono | manga, 126 per la cera; calore su Monet senza capitolo |
| Mera contro Beta | lo strato esplode | fonte senza capitolo; l'esplosione è al 782 |
| Mera contro Doku | il fuoco consuma il veleno | due fonti, senza capitolo |
| Gomu contro Moku | il Fusen rompe la presa | manga, 168 |
| Gomu contro Suna | con l'acqua addosso lo colpisce | manga, 200 |
| Hie contro Suna, Numa e Doku | il ghiaccio ferma palude e pozze | proposta della mod |
| Sube contro ogni presa | scivola via | regola dell'ondata 2 |
| Bomu contro Gasu | un'esplosione accende la nube | proposta della mod |
| Ope contro Numa | nella Room si può scambiare chi è stato inghiottito | proposta, non fatta |

## Ordine di lavoro

Ogni passo compila e finisce con una prova. Il successivo parte solo se è verde.

| # | Passo | Prova che lo chiude |
| --- | --- | --- |
| 0 | Prova di una nube che dura, solo in `src/dev`: venti zone accese insieme, dentro e fuori, in prima persona | peso misurato, si vede attraverso |
| 1 | `Zone` ed effetto fermo che dura | una zona finisce da sola, anche se chi l'ha fatta esce |
| 2 | Gasu | una fiamma accende la nube; Karakuni spegne le fiamme |
| 3 | Moku | presa su due nemici, rotta dal Fusen |
| 4 | `Borrowed` tolto da `MeltingIce` | `runCheckHie` verde come prima |
| 5 | Yuki | muri che spariscono dopo un riavvio; vista corta solo per gli altri |
| 6 | Doru | cera sciolta dal fuoco; copie senza oggetti persi |
| 7 | `Clinging` e Doku | alleato avvelenato; la cera ferma l'Hydra |
| 8 | Suna | un secchio d'acqua lo rende di carne |
| 9 | Beta | strato, filo che non si allunga, accensione di cento grumi |
| 10 | Numa | chi è inghiottito torna sempre in un posto sicuro |
| 11 | Ondata intera | ogni riga della tabella degli incontri; peso di tutti gli effetti |

Doku viene dopo Doru perché la cera serve a provare il veleno. Numa è ultimo: ha meno fonti e il rischio più alto di perdere oggetti o persone.

## Rischi

| Rischio | Come si affronta |
| --- | --- |
| **Lag**: nubi grandi, trasparenti e sovrapposte sono il caso peggiore per la scheda video | poche particelle grandi e morbide, limite di zone, misura al passo 0. Limite della guida: `p95` sotto 10 ms |
| Tormenta e nubi tolgono la vista e danno fastidio | vista corta, mai schermo pieno di bianco, durata breve |
| Troppe mosse che bloccano: almeno una per frutto | durate brevi sui giocatori e una pausa prima di essere ripresi, come nell'ondata 1 |
| Perdere oggetti nel deposito di Numa | salvato con il giocatore, reso tutto quando il frutto si toglie, prova di duplicazione |
| Il veleno rosso si propaga senza fine | numero fisso di macchie, disegnate e mai blocchi |
| Il fumo disegnato prima di acqua e ghiaccio li cancella | disegnare dopo i blocchi trasparenti, come `BladeTrail` |

## Decisioni per federico

Il codice segue la colonna "Proposta".

| # | Domanda | Proposta |
| --- | --- | --- |
| 1 | Il sangue rende Crocodile di carne (204). Come si traduce? | Chi ha meno di metà vita lo colpisce con i pugni |
| 2 | Karakuni può far svenire un altro giocatore? | Sì, ma ci vogliono 4 secondi dentro la zona e si può uscire |
| 3 | Numa può inghiottire un altro giocatore? | Sì, per 3 secondi al massimo |
| 4 | Il veleno di Doku ferisce gli alleati della stessa squadra? | Sì, è il limite del frutto |
| 5 | Dopo il Venom Demon, il mal di pancia di Magellan? | Sì: 10 secondi di lentezza e fame |

## Che cosa resta da verificare

- **Capitolo mai trovato:** maschera di fango di Numa, calore contro Monet, fuoco contro il veleno, danno del veleno agli alleati, volo
  di Smoker e di Crocodile, Trebol sui muri.
- **Fonti in disaccordo:** Hydra lenta o immediata, Doku Fugu contrattacco o difesa, corpo da Rogia di Caribou, Barchan al 177 o 178.
- **Nomi:** l'arpione di Galdino è tradotto dal tedesco. Le mosse di Smoker cambiano nome fra una pagina e l'altra.
- **Aspetto dei frutti:** trovato per Suna, Moku e Doru. Gli altri cinque hanno un'icona provvisoria.
- **Colori** di muco, gas e fango: scelti dalla mod.

## Fonti

Lette il 23 dicembre 2026. Ogni scheda ha le sue. Le principali sono [OPwiki](https://opwiki.org), in tedesco, per i capitoli, e
[Daddy Jim](https://daddyjim.com), in inglese, per corpo e limiti. La seconda non cita quasi mai un capitolo: ciò che viene solo da lì è
segnato. Quando le due non sono d'accordo la scheda lo dice.
