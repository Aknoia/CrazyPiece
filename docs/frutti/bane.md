# Bane Bane no Mi

Il Paramisha di Bellamy: gambe e braccia diventano molle. I capitoli vengono da riassunti di wiki, non dalle tavole. Danni,
distanze e ricariche sono proposte della mod.

## Dati

| Campo | Valore |
| --- | --- |
| id | bane |
| nome | Bane Bane no Mi |
| oggetto | bane_bane_no_mi |
| classe | Paramisha |
| danno | bane_spring |
| colori | #D98E5F #F6D6B8 #5A3218 |

## Stile

Pallina da flipper: ogni superficie lo rende più veloce. Fra i muri è imprendibile, in campo aperto vale poco.

- **Gomu** si aggancia a un punto lontano con il braccio e sceglie dove arrivare. Qui serve una superficie sotto i piedi, si parte
  dritti e la velocità si accumula.
- **Gomu** ignora i colpi contundenti. Questo no: un pugno preso in volo gli fa più male.
- **Goro** non ha traiettoria. Questa si vede e si può leggere, come fa Rufy.

## Come si usa

Si lancia solo da una superficie, e ogni rimbalzo lo accelera. In volo un colpo gli fa il doppio.
Spring Death Knock resta carico tre secondi e parte da solo sul primo nemico a tiro.

## Mosse

| id | Nome | Tipo | Tempo | Ricarica | Portata | Chi | Capitolo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| spring_snipe | Spring Snipe | carica | 0.6 | 4 | 20 | Bellamy | 231 |
| spring_hopper | Spring Hopper | tenuta | 7 | 18 | 24 | Bellamy | 232 |
| spring_death_knock | Spring Death Knock | carica | 1 | 12 | 7 | Bellamy | 707 |

Sono tre mosse perché il manga ne mostra tre.

## Come si vedono

Molle vere al posto di gambe e braccio, con spire che si schiacciano e si aprono. Poche particelle: detriti sulla superficie di
partenza.

| id | Gesto e forma | Che cosa fa nella mod | Effetto |
| --- | --- | --- | --- |
| spring_snipe | gambe a molla schiacciate contro una superficie | scatto in linea retta con un pugno alla fine. Parte da terreno, muro o soffitto, mai dal vuoto | spire che si chiudono, crepa dove è partito, linee dritte |
| spring_hopper | rimbalza da una parete all'altra | tieni premuto: ogni rimbalzo su una superficie aumenta la velocità, fino a cinque. Al rilascio si lancia dove guardi, con danno pari ai rimbalzi | rumore di molla che si infittisce, al quinto rimbalzo resta solo la scia |
| spring_death_knock | un braccio diventa una molla compressa | carica che non si perde: si cammina con il braccio pronto fino a 3 secondi, poi un solo pugno che scaraventa via | braccio corto e grosso, scatto in 2 tick, onda d'aria |

## Testi

| Chiave | Italiano | Inglese |
| --- | --- | --- |
| power | Gambe e braccia diventano molle: ti schiacci e scatti. | Your legs and arms become springs: you compress and launch. |
| style | Combatti fra i muri: ogni rimbalzo ti rende più veloce. | Fight between walls: every bounce makes you faster. |
| limits | L'acqua alta spegne il potere. Voli solo in linea retta, e un colpo preso in volo ti fa più male. | Deep water puts the power out. You only fly in a straight line, and a blow taken mid-flight hurts you more. |
| death | %1$s è stato centrato da una molla umana | %1$s was hit by a human spring |
| death.player | %1$s è stato centrato in pieno da %2$s | %1$s was hit head-on by %2$s |
| spring_snipe | Schiaccia le gambe contro una superficie e lanciati dritto con un pugno. | Compress your legs against a surface and launch straight ahead with a punch. |
| spring_hopper | Tieni premuto: rimbalzi fra le pareti sempre più veloce. Rilascia per lanciarti dove guardi. | Hold: you bounce between walls faster and faster. Release to launch where you look. |
| spring_death_knock | Comprimi un braccio e tienilo pronto, poi scaricalo in un solo pugno. | Compress an arm and keep it ready, then release it in a single punch. |

## Corpo e limiti

- **Nessuna resistenza ai colpi.**
- **Le cadute non fanno danno**: le gambe le assorbono e la carica successiva parte già a metà. L'ho dedotto dallo Spring Hopper,
  nessuna fonte lo dice: da verificare.
- **Colpito in volo prende danno doppio** e cade. È così che perde: Rufy ferma lo Spring Hopper con un pugno (232).
- Un volo iniziato non cambia direzione fino alla superficie successiva.
- Senza una superficie entro 24 blocchi lo Spring Hopper non prende velocità e finisce.
- Con l'Armatura accesa il pugno la usa: Bellamy la mostra al 770. Vale già per tutti i colpi dati con il corpo.

## Prove

- Spring Snipe a mezz'aria non parte. Da terra, muro e soffitto sì.
- Spring Hopper in una stanza arriva a cinque rimbalzi, su un prato piatto resta a uno o due.
- Non entra mai in un muro e non esce dal mondo a velocità massima.
- Un colpo in volo fa il doppio e lo ferma.
- Spring Death Knock carico si perde dopo 3 secondi, o quando il mare lo spegne.

## Restano fuori

- **Gambe unite in una molla sola** e arti allungati come quelli di Rufy: citati senza capitolo né nome. Il secondo somiglierebbe
  alla Gomu Gomu.

## Fonti

- [Attacchi di Bellamy, OPwiki](https://opwiki.org/index.php?title=Bellamys_Attacken&useskin=wptouch): capitoli e gesti.
- [Bellamy, OPwiki](https://opwiki.org/wiki/Bellamy): sconfitta al 232, Armatura al 770.
- [Bane Bane no Mi, Daddy Jim](https://daddyjim.com/one-piece/ability/Bane-Bane-no-Mi): linea retta, contraccolpo alla propria velocità, bisogno di spazio e appoggio.
- Chi colpisce con il primo Spring Snipe è dubbio: OPwiki dice Masira in una pagina e Shojo in un'altra.
- Aspetto del frutto: non trovato. L'icona è provvisoria.
