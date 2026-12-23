# Bomu Bomu no Mi

Il Paramisha di Mr. 5: ogni parte del corpo esplode, e nessuna esplosione lo ferisce. I capitoli vengono da riassunti di
wiki, non dalle tavole. Danni, distanze e ricariche sono proposte della mod.

## Dati

| Campo | Valore |
| --- | --- |
| id | bomu |
| nome | Bomu Bomu no Mi |
| oggetto | bomu_bomu_no_mi |
| classe | Paramisha |
| danno | bomu_blast |
| colori | #F2E25C #FF7A1A #3B3530 |

## Stile

Artificiere: sta dentro le proprie esplosioni, dove nessun altro può stare.

- **Mera** riempie un'area di fuoco che dura. Qui ogni colpo è un istante: scoppio, spinta, fumo. Niente resta acceso.
- **Goro** colpisce un punto e sparisce. Questo resta vicino, perché lo scoppio non lo tocca.
- Toglie le esplosioni agli altri: le ingoia.

## Come si usa

Le esplosioni non lo toccano, e i suoi pugni esplodono. Non rompono mai blocchi. Swallow Blast
ingoia TNT, creeper accesi e palle di fuoco; il fuoco però brucia. Colpi esplosivi fa scoppiare pugni e spade per 12 secondi.

## Mosse

| id | Nome | Tipo | Tempo | Ricarica | Portata | Chi | Capitolo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| nose_fancy_cannon | Nose Fancy Cannon | tocco | - | 2 | 28 | Mr. 5 | 110 |
| nose_fancy_double | Nose Fancy Double Cannon | tocco | - | 8 | 28 | Mr. 5 | 124 |
| kicky_bomb | Kicky Bomb | tocco | - | 5 | 3 | Mr. 5 | 120 |
| breeze_breath_bomb | Breeze Breath Bomb | tenuta | 3 | 14 | 40 | Mr. 5 | 124 |
| zenshin_kibaku | Zenshin Kibaku | tocco | - | 30 | 2.5 | Mr. 5 | 126 |
| swallow_blast | Ingoia l'esplosivo | tocco | - | 4 | 5 | Mr. 5 | 123 |
| blast_fists | Colpi esplosivi | tocco | 12 | 25 | - | richiesta di federico | dal pugno del 111 |

"Ingoia l'esplosivo" è un nome della mod: nel manga il gesto non ha un nome.

Colpi esplosivi l'ha chiesta federico il 22 dicembre 2026. Parte dal pugno esplosivo di Mr. 5, ma le spade che scoppiano **non vengono
dal manga**.

## Come si vedono

Lo scoppio è `bomu_blast.png`: sedici fotogrammi disegnati da `MarkTextures`, dal lampo alla palla di nubi al fumo.

| id | Gesto e forma | Che cosa fa nella mod | Effetto |
| --- | --- | --- | --- |
| nose_fancy_cannon | dito al naso, poi uno schiocco verso il nemico | proiettile piccolo e veloce, scoppio di raggio 3 al contatto | puntino quasi invisibile, poi uno scoppio molto più grande |
| nose_fancy_double | due mani insieme | due proiettili: il primo sbalza, il secondo arriva mentre il nemico è in aria | due scoppi sfalsati di 4 tick |
| kicky_bomb | calcio alto, la gamba scoppia sul bersaglio | poco raggio e spinta enorme | lampo sul piede, anello d'aria, fumo |
| breeze_breath_bomb | soffia nel tamburo della rivoltella, poi spara | sei colpi invisibili in tre secondi. Li tradisce solo l'aria che trema | alito che entra nel tamburo, distorsione lungo il tiro |
| zenshin_kibaku | abbraccia il nemico e scoppia tutto insieme | afferra, aspetta un secondo, esplode con raggio 6. Chi colpisce Mr. 5 in quel secondo libera la vittima | corpo che brilla a scatti, poi lo scoppio più grande |
| swallow_blast | apre la bocca | mangia un esplosivo vicino: TNT accesa, palla di fuoco del ghast, un Nose Fancy Cannon altrui | la pancia si gonfia, scoppio sordo, fumo dalla bocca |
| blast_fists | batte i pugni, che si accendono | per 12 secondi ogni pugno o colpo di spada dato a piena forza scoppia: 2 danni in più e uno scoppio da 6, raggio 1,8. Altre armi no | braccia che pulsano d'arancio, scintille di miccia, lo stesso scoppio delle altre mosse |

## Testi

| Chiave | Italiano | Inglese |
| --- | --- | --- |
| power | Ogni parte del tuo corpo può esplodere, anche il respiro. Le esplosioni non ti fanno niente. | Every part of your body can explode, even your breath. Explosions do nothing to you. |
| style | Resta vicino e fai saltare tutto: lo scoppio ferisce solo gli altri. | Stay close and blow everything up: the blast only hurts the others. |
| limits | L'acqua alta spegne il potere. Il fuoco ti brucia, e ogni altro colpo ti ferisce come chiunque. | Deep water puts the power out. Fire burns you, and any other blow hurts you like anyone else. |
| death | %1$s è saltato in aria | %1$s was blown up |
| death.player | %1$s è saltato in aria per mano di %2$s | %1$s was blown up by %2$s |
| nose_fancy_cannon | Un proiettile piccolo e disgustoso, con uno scoppio enorme. | A small, disgusting projectile with a huge blast. |
| nose_fancy_double | Due insieme: il primo lancia in aria, il secondo colpisce lì. | Two at once: the first throws them up, the second hits them there. |
| kicky_bomb | Un calcio che esplode: chi lo prende vola via. | A kick that explodes: whoever takes it flies away. |
| breeze_breath_bomb | Tieni premuto: spari sei respiri esplosivi che nessuno vede arrivare. | Hold: you fire six explosive breaths that no one sees coming. |
| zenshin_kibaku | Abbraccia un nemico e dopo un secondo esplodi con tutto il corpo. Un colpo lo può liberare. | Hug an enemy and after one second explode with your whole body. A blow can free them. |
| swallow_blast | Mangi un esplosivo vicino prima che scoppi. Se invece era solo fuoco, ti bruci. | You eat a nearby explosive before it goes off. If it was only fire, you get burned. |
| blast_fists | Per 12 secondi ogni pugno e ogni colpo di spada pieno esplode e fa più male. | For 12 seconds every punch and every full sword blow explodes and hurts more. |

## Corpo e limiti

- **Esplosioni: nessun danno e nessuna spinta**, sue e di altri.
- **Pugno esplosivo.** Un pugno a mani nude scoppia, al massimo una volta al secondo. Mr. 5 atterra così Miss Monday (111).
- **Fuoco: danno pieno.** Nessuna fonte gli dà una resistenza.
- Il corpo non esplode da solo quando viene colpito: Zoro e Rufy lo colpiscono senza scoppio.
- Ingoiare vuole un esplosivo vero. La palla di fuoco piccola del blaze brucia e basta: è la trappola di Usop, che gli fa
  ingoiare Tabasco (126).
- La rivoltella compare solo durante la mossa, come i tamburi di Enel. Non è un oggetto.
- Le esplosioni **non rompono blocchi**. È una differenza voluta, per non rovinare i mondi.

## Prove

- Un creeper e una TNT fanno 0 e non spostano. Il fuoco ferisce.
- Zenshin Kibaku: un colpo durante l'attesa libera la vittima e annulla lo scoppio.
- La TNT ingoiata sparisce, non rompe niente e non ferisce chi è vicino.
- La palla di fuoco del blaze ingoiata ferisce Mr. 5.
- Con i Colpi esplosivi spada e pugno scoppiano, una pala no, e dopo 12 secondi finisce.
- Nessuna mossa cambia un blocco.

## Restano fuori

- **Skysnake Red Cannon** di Ganzui, il possessore precedente: una sola fonte, senza capitolo. Da verificare.
- **Esplosione che solleva Miss Valentine**: più fonti la raccontano, nessuna dice il capitolo. Nella mod nasce da sola, perché
  un corpo da un chilo viene spinto di più. Vedi `kiro.md`.

## Fonti

- [Attacchi di Mr. 5, OPwiki](https://opwiki.org/wiki/Mr.5s_Attacken): capitoli, gesti e bersagli.
- [Gem, OPwiki](https://opwiki.org/wiki/Gem): esplosivo ingoiato (123), Tabasco (126), Miss Monday (111).
- [Bomu Bomu no Mi, Daddy Jim](https://daddyjim.com/one-piece/ability/Bomu-Bomu-no-Mi): fuoco, scoppio solo volontario.
- Zenshin Kibaku nel manga non riesce mai: Zoro lo ferma prima. La potenza è una stima della mod.
- Aspetto del frutto: non trovato. L'icona è provvisoria.
