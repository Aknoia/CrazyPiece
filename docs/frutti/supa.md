# Supa Supa no Mi

Il Paramisha di Mr. 1, Daz Bones: il corpo è d'acciaio e ogni sua parte può diventare una lama. I capitoli vengono da
riassunti di wiki, non dalle tavole. Danni, distanze e ricariche sono proposte della mod.

## Dati

| Campo | Valore |
| --- | --- |
| id | supa |
| nome | Supa Supa no Mi |
| oggetto | supa_supa_no_mi |
| classe | Paramisha |
| danno | supa_blade |
| colori | #AEB8C4 #F5F8FA #3D4652 |

## Stile

Duellante d'acciaio: lascia che la spada del nemico rimbalzi, poi taglia mentre è scoperto.

- **Leopardo** insegue e trattiene. Questo aspetta il colpo, lo para con il corpo e risponde.
- **Kira** ferma tutto ma è lento e ha una sola carica. Qui la difesa cede a un taglio abbastanza forte, e l'attacco è continuo.
- **Toge** punge attraverso i muri da vicino. Questo taglia, anche da lontano.

## Come si usa

Lame deboli e proiettili rimbalzano, un taglio da 12 danni in su passa intero. Spar Break parte solo
subito dopo uno Spiral Hollow andato a segno.

## Mosse

| id | Nome | Tipo | Tempo | Ricarica | Portata | Chi | Capitolo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| spider | Spider | tenuta | 4 | 10 | 0 | Mr. 1 | 193 |
| sparkling_daisy | Sparkling Daisy | carica | 0.6 | 8 | 14 | Mr. 1 | 194 |
| spar_claw | Spar Claw | tocco | - | 3 | 3.5 | Mr. 1 | 194 |
| spiral_hollow | Spiral Hollow | tenuta | 2.5 | 10 | 3 | Mr. 1 | 195 |
| spar_break | Spar Break | tocco | - | 12 | 4 | Mr. 1 | 195 |
| atomic_spar | Atomic Spar | tocco | - | 9 | 28 | Mr. 1 | 195 |
| atomic_spurt | Atomic Spurt | carica | 0.8 | 20 | 40 | Mr. 1 | 195 |

## Come si vedono

Acciaio opaco sulla skin e riflessi netti. Le lame sono modelli 3D che escono dagli arti, non archi di luce.

| id | Gesto e forma | Che cosa fa nella mod | Effetto |
| --- | --- | --- | --- |
| spider | fermo, braccia aperte, nessuna guardia | immobile: nessun taglio lo ferisce, nemmeno forte. Chi lo colpisce con un'arma resta scoperto per mezzo secondo | corpo tutto d'acciaio, scintille e suono di incudine |
| sparkling_daisy | palmi uniti, dita aperte come una margherita | ventaglio di tagli che volano davanti | petali di lama sottili, solchi sul terreno |
| spar_claw | mano che si chiude ad artiglio | taglia e afferra per mezzo secondo. Parare con lo scudo la ferma | cinque linee che si stringono |
| spiral_hollow | lame rotonde che girano intorno agli avambracci | trapano a contatto: colpi continui che consumano in fretta l'armatura indossata | seghe che girano, scintille arancioni, stridio |
| spar_break | dieci tagli orizzontali con le due braccia | parte solo entro 2 secondi da un Spiral Hollow a segno | raffica di linee orizzontali |
| atomic_spar | braccia incrociate che si aprono | taglio a X che vola e distrugge ciò che gli lanciano contro | X sottile, i proiettili cadono divisi |
| atomic_spurt | lame sotto i piedi, corsa come sui pattini | corre in linea retta sul terreno, attraversa i nemici e li taglia. Non salta e non curva | due solchi dritti, scintille basse |

## Testi

| Chiave | Italiano | Inglese |
| --- | --- | --- |
| power | Il tuo corpo è d'acciaio e ogni sua parte può diventare una lama. | Your body is steel and every part of it can become a blade. |
| style | Lascia che la spada rimbalzi su di te, poi taglia. | Let the sword bounce off you, then cut. |
| limits | L'acqua alta spegne il potere. Un taglio capace di aprire l'acciaio ti ferisce, e così l'Ambizione, il fuoco e i fulmini. | Deep water puts the power out. A cut able to open steel wounds you, and so do Haki, fire and lightning. |
| death | %1$s è stato affettato | %1$s was sliced |
| death.player | %1$s è stato affettato da %2$s | %1$s was sliced by %2$s |
| spider | Tieni premuto: resti immobile e nessuna lama ti ferisce. Chi colpisce resta scoperto. | Hold: you stand still and no blade wounds you. Whoever strikes is left open. |
| sparkling_daisy | Dieci dita, dieci tagli che volano davanti a te. | Ten fingers, ten cuts flying ahead of you. |
| spar_claw | Un artiglio di lame che taglia e afferra per un istante. | A claw of blades that cuts and grabs for a moment. |
| spiral_hollow | Tieni premuto: le lame girano intorno alle braccia e scavano nell'armatura. | Hold: blades spin around your arms and dig through armor. |
| spar_break | Subito dopo Spiral Hollow: dieci tagli in un respiro. | Right after Spiral Hollow: ten cuts in one breath. |
| atomic_spar | Un taglio a croce che vola lontano e divide ciò che incontra. | A crossed cut that flies far and splits whatever it meets. |
| atomic_spurt | Lame sotto i piedi: corri dritto e tagli tutti quelli che attraversi. | Blades under your feet: you race straight ahead and cut everyone you pass. |

## Corpo e limiti

- **Tagli e punte sotto 12 danni: 0.** Sopra, passa tutto il danno. Rappresenta "un taglio capace di aprire l'acciaio", come quello
  di Zoro (195). Il numero è una proposta: una spada di ferro non basta, un critico con la netherite affilata sì.
- **Proiettili: 0.** Le pallottole non lo preoccupano (547).
- **Contundenti: metà.** Nessuna fonte lo dice: è una scelta mia per un corpo d'acciaio, da verificare.
- **Fuoco, fulmine, esplosioni e Ambizione: danno pieno.**
- I pugni a mani nude tagliano: contano come lama per la gomma e per gli altri corpi.
- Contro Mihawk para un taglio e cade al secondo (570). Spider quindi non ferma l'Ambizione.

## Prove

- Spada di ferro 0, critico di netherite affilata pieno, freccia 0, spada con l'Armatura accesa piena.
- Spider ferma anche il taglio forte, ma non l'Ambizione.
- Spar Break non parte da solo.
- Atomic Spar cancella una freccia e una palla di neve in volo.
- Atomic Spurt si ferma contro un muro e sul bordo di un burrone cade, senza volare.
- Le mosse di Supa feriscono un corpo di gomma.

## Restano fuori

- **Calci di S-Hawk** (1076): la copia dei Serafini usa mosse sue, ancora poco descritte. Le copie non sono frutti nuovi.

## Fonti

- [Attacchi di Mr. 1, OPwiki](https://opwiki.org/index.php?title=Jazz_Boners_Attacken&useskin=wptouch): capitoli, gesti e forme.
- [Capitolo 195, Daddy Jim](https://daddyjim.com/one-piece/manga-chapter/Chapter-195): ordine delle ultime mosse e Shishi Sonson.
- [Capitolo 570, OPwiki](https://opwiki.org/wiki/Manga:Kapitel_570): Mihawk.
- [Supa Supa no Mi, Daddy Jim](https://daddyjim.com/one-piece/ability/Supa-Supa-no-Mi): non regola la durezza dell'acciaio.
- I nomi oscillano fra Spar, Spur e Spa: la mod usa Spar. Spiral Hollow è al 195, ma una pagina lo mette al 194.
- Aspetto del frutto: una wiki dice un casco di banane a forma di lama. Da verificare.
