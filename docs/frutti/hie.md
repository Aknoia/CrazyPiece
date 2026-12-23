# Hie Hie no Mi

Rogia del ghiaccio, di Kuzan. I capitoli vengono da riassunti e risultati di ricerca, non dalle tavole. Danni, distanze e
ricariche sono proposte della mod. Il progetto delle meccaniche sta in `progetti/ONDATA_1.md`.

## Dati

| Campo | Valore |
| --- | --- |
| id | hie |
| nome | Hie Hie no Mi |
| oggetto | hie_hie_no_mi |
| classe | Rogia |
| danno | hie_ice |
| colori | #A9DDF0 #F2FBFF #2F6C93 |

## Stile

Architetto: trasforma il terreno, blocca, poi rompe chi è bloccato.

- **Mera** chiude il campo con fiamme che fanno danno e passano. Hie lo cambia con blocchi veri, su cui si cammina.
- **Goro** colpisce un punto e sparisce. Hie prepara il posto e aspetta.

## Come si usa

- L'acqua che tocca gela sotto i piedi. Ice Age gela anche il mare intorno: il ghiaccio si scioglie da solo in tre o quattro
  minuti, anche se nel frattempo si esce dal mondo, e l'acqua torna com'era.
- Un nemico congelato non si muove e non agisce. Il fuoco lo libera, un colpo forte lo rompe.

## Mosse

| id | Nome | Tipo | Tempo | Ricarica | Portata | Chi | Capitolo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| ice_age | Ice Age | carica | 2 | 30 | 24 | Kuzan | 319, 553 |
| ice_time | Ice Time | tocco | - | 12 | 3 | Kuzan | 320, 321 |
| ice_time_capsule | Ice Time Capsule | tocco | - | 10 | 16 | Kuzan | 397 |
| ice_saber | Ice Saber | tocco | - | 3 | 4 | Kuzan | 320 |
| ice_ball | Ice Ball | tocco | - | 14 | 12 | Kuzan | 567 |
| partisan | Ice Block: Partisan | carica | 1.5 | 7 | 32 | Kuzan | 567 |
| pheasant_beak | Ice Block: Pheasant Beak | carica | 1.5 | 25 | 40 | Kuzan | 572? |

## Come si vedono

Stile **Cristallo**, scelto da federico fra tre proposte ([immagine](../modelli/ghiaccio.png), riga A): blu profondo, venature e
spigoli bianchi, scintille al posto dei fiocchi di neve. Il guscio dei congelati ha le stesse vene. Il ghiaccio a terra è un lago
gelato liscio con poche crepe lunghe, più scuro dove sotto c'è acqua ([proposte](../modelli/pavimento_ghiaccio.png), la 1): il disegno
copre 8x8 blocchi, così la griglia non si vede (`IceModel`).

| id | Gesto e forma | Che cosa fa nella mod | Effetto |
| --- | --- | --- | --- |
| ice_age | tocca il mare e lo gela fino all'orizzonte | gela acqua e suolo ad anelli, raggio 8-24; chi è a terra resta bloccato | il fronte avanza con i blocchi, cristalli 3D sul bordo, nebbia bassa |
| ice_time | tocca o abbraccia, il corpo diventa una statua | congela chi tocca | brina dal punto toccato in 8 tick, guscio traslucido |
| ice_time_capsule | onda di ghiaccio che corre sul terreno, contro Saul | congela il primo che incontra | cresta di cristalli che corre |
| ice_saber | erba strappata e gelata col fiato diventa una lama | un fendente solo, da destra a sinistra, poi la lama si rompe | lama disegnata nella mano, scia lungo il taglio, brina, schegge |
| ice_ball | sfera che chiude il bersaglio, contro Barbabianca | chiude un bersaglio lontano, ma la forza la rompe | sfera solida, crepe quando cede |
| partisan | lance di ghiaccio sospese che partono | da 1 a 6 lance, una dopo l'altra | modelli 3D, schegge all'impatto |
| pheasant_beak | grande uccello di ghiaccio, contro Ace | vola e lascia una scia di ghiaccio; il Kyokaen della Mera lo annulla | modello 3D, vapore se incontra il fuoco |

## Testi

| Chiave | Italiano | Inglese |
| --- | --- | --- |
| power | Crei e comandi il ghiaccio, e il tuo corpo lo diventa: colpi, frecce ed esplosioni ti mandano in pezzi, ma ti ricomponi. | You create and command ice, and your body becomes it: blows, arrows and explosions shatter you, but you come back together. |
| style | Cambia il terreno, blocca il nemico, poi rompilo. | Change the ground, lock the enemy, then break them. |
| limits | L'acqua alta spegne il potere. Il fuoco scioglie il tuo ghiaccio. Ambizione e agalmatolite ti toccano. | Deep water puts the power out. Fire melts your ice. Haki and seastone touch you. |
| death | %1$s è stato congelato | %1$s was frozen solid |
| death.player | %1$s è stato congelato da %2$s | %1$s was frozen solid by %2$s |
| ice_age | Gela acqua e suolo intorno a te. Più la carichi, più arriva lontano. Chi è a terra resta bloccato. | Freezes water and ground around you. The longer you charge, the farther it reaches. Whoever stands on the ground is stuck. |
| ice_time | Congela chi tocchi. Un colpo forte lo rompe. | Freezes whoever you touch. A strong blow shatters them. |
| ice_time_capsule | Un'onda di ghiaccio corre sul terreno e congela il primo che incontra. | A wave of ice runs along the ground and freezes the first one it meets. |
| ice_saber | Una lama di ghiaccio nata da un filo d'erba. Colpisce una volta e si rompe. | A blade of ice born from a tuft of grass. It strikes once and breaks. |
| ice_ball | Chiude un nemico lontano in una sfera di ghiaccio. I più forti la rompono. | Seals a distant enemy in a ball of ice. The strongest break out. |
| partisan | Lance di ghiaccio sospese partono una dopo l'altra. Più carichi, più sono. | Floating spears of ice fire one after another. The longer you charge, the more there are. |
| pheasant_beak | Un grande fagiano di ghiaccio vola avanti e lascia una scia gelata. | A great pheasant of ice flies ahead and leaves a frozen trail. |

## Corpo e limiti

- I colpi lo mandano in pezzi e lui si ricompone (320).
- Camminando gela l'acqua sotto i piedi, se non è accovacciato.
- Il fuoco scioglie ciò che costruisce. Che il calore ferisca il **corpo** non è confermato: non metterlo.
- Il congelato non muore in frantumi al primo tocco, e il ghiaccio si scioglie in tre o quattro minuti: differenze volute.
- L'icona del frutto è inventata: il suo aspetto non risulta mostrato.

## Prove, tutte in `HieChecks`

- Chiudere e riaprire il mondo durante Ice Age: il ghiaccio si scioglie e l'acqua torna.
- Il ghiaccio non sostituisce mai una costruzione.
- Il congelato non si muove, non usa mosse e si libera al momento giusto; un colpo forte fa più danno.
- Il fuoco della Mera libera i congelati e ferma il Pheasant Beak.
- Camminare sull'acqua, e affondare se ci si accovaccia.

## Restano fuori

- **Ice Glove**: trovata dopo il progetto, contro Garp nel 1087, in un articolo uscito prima del capitolo. Kuzan si copre la
  mano di ghiaccio per colpire. Da decidere se aggiungerla.
- **Ice Nail**: solo in una SBS, per scherzo.
- **Phalanx, Avalanche, Ice Star**: risultano solo nei videogiochi.

## Fonti

- [Capitolo 319](https://onepiece.fandom.com/wiki/Chapter_319), [320](https://onepiece.fandom.com/wiki/Chapter_320),
  [321](https://onepiece.fandom.com/wiki/Chapter_321), [553](https://onepiece.fandom.com/wiki/Chapter_553),
  [567](https://onepiece.fandom.com/wiki/Chapter_567): mosse già annotate in `progetti/ONDATA_1.md`.
- [Capitolo 397](https://daddyjim.ai/one-piece/manga-chapter/Chapter-397): Kuzan chiude Saul nel ghiaccio. Il nome della mossa
  viene da un'altra pagina, quella su [Saul](https://sportskeeda.com/anime/one-piece-chapter-1066-why-saul-alive-makes-perfect-sense).
  Un articolo dà a quella scena il nome Partisan.
- [Arco di Marineford](https://onepiece.fandom.com/wiki/Marineford_Arc): Ace ferma una massa di ghiaccio con un muro di fuoco. Il
  nome Pheasant Beak al 572 viene da [una sola raccolta di appassionati](https://ledger.animeintime.com/matchup/kuzan-vs-portgas-d-ace).
- [Capitolo 1087](https://sportskeeda.com/anime/one-piece-chapter-1087-blackbeard-pirates-deal-garp-devastating-injury-fights-kuzan-others): scontro con Garp.
- Aspetto del frutto: una [wiki](https://wiki.sportskeeda.com/one-piece/hie-hie-no-mi-in-one-piece) lo dà per sconosciuto. L'icona sarà
  inventata e va dichiarata provvisoria.
