# Roadmap: le meccaniche di One Piece nel gameplay

Elenca le parti da costruire e in quale ordine. Le regole di fondo sono in `CLAUDE.md`, il processo per un frutto in
`guide/GUIDA_FRUTTI.md`, il sistema di effetti in `progetti/EFFETTI.md`.

**Riferimenti al manga.** Dove c'è un capitolo con ✔, l'ho trovato in una fonte online o nei documenti della mod. Dove
c'è **(da verificare)**, la meccanica è scritta a memoria: va cercato il capitolo prima di scrivere il codice.
Numeri, costi e durate sono scelte della mod, da decidere durante le prove.

## Stato e ordine

| Fase | Parte | Dipende da | Stato |
| --- | --- | --- | --- |
| 0 | Effetti, sistema delle mosse, Mera Mera no Mi, schermata del giocatore | | fatto |
| 1 | Base comune: mosse di ogni origine, danni riconoscibili | 0 | fatto |
| 2 | Livello e statistiche | 1 | fatto |
| 3 | Skill tree | 1, 2 | da fare |
| 4 | Haki | 1, 2; 3 per le forme avanzate | fatto, tranne il ramo nello skill tree |
| 5 | Abilità: stili di combattimento e Rokushiki | 1, 2, 3 | da fare |
| 6 | Soldi | | saldo e negozio fatti; contanti, guadagni e scambio da fare |
| 7 | Fazioni e ranghi | 1, 2 | fazione, ranghi e incarichi fatti; posti limitati, ciurme e Draghi Celesti da fare |
| 8 | Taglie | 6, 7 | taglia, manifesto e riscossione fatti; conseguenze e Cross Guild da fare |
| 9 | Altri frutti, a ondate | 1; Haki per i Rogia | ondate 1, 2 e 3 in gioco: 22 frutti |
| 10 | Nemici e luoghi | 2, 4, 5, 7, 8 | da fare |

La fase 1 viene prima di tutto perché prima una mossa poteva appartenere solo a un frutto. L'Haki viene prima dei nuovi
Rogia, perché senza di esso quasi nulla può colpirli.

## 1. Base comune

Il progetto è in `progetti/FASE_1.md`.

- [x] **Mosse di ogni origine.** Ogni sistema dice quali mosse dà; l'elenco del giocatore si calcola da lì.
- [x] **Limiti dell'origine.** L'acqua spegne i poteri del frutto, non le altre mosse.
- [x] **Scelta delle mosse.** Sei caselle rapide, riempite dal giocatore nella schermata K.
- [x] **Natura del colpo.** Haki e agalmatolite si dichiarano con un tag, e il corpo di fuoco li sente.
- [x] **Dati del giocatore.** Un solo modo per salvarli, sincronizzarli e conservarli dopo la morte. Livello, soldi, fazione e
  taglia arrivano ognuno con la propria fase.
- [x] **Usabile dai nemici.** Le mosse accettano ogni essere vivente. Decidere quando usarle è della fase 10.

**Fatto quando:** un giocatore senza frutto può usare una mossa di prova, e la Mera Mera funziona come prima.

## 2. Livello e statistiche

Deciso da federico: il giocatore ha un **livello**, che sale con gli **XP presi uccidendo mob ostili**. Ogni livello
dà dei **TP**, che il giocatore distribuisce fra le statistiche: 1 TP vale 1 punto. Nel manga
i livelli non esistono: è una scelta della mod. Il **Doriki**, che nel manga misura la forza fisica (numeri e capitolo da
verificare), può riassumerle nella schermata.

| Statistica | Che cosa cambia mettendoci TP |
| --- | --- |
| Forza | danno in mischia, spinta |
| Resistenza | vita massima, difesa |
| Agilità | velocità, salto |
| Spirito | riserva per stili e tecniche, riserva di Haki |
| Potere del frutto | danno delle mosse del frutto |

Nessuna statistica sale da sola. I TP non sono i punti abilità: quelli dello skill tree si prendono dai maestri. Le
differenze fra i giocatori vengono da come spendono i TP, da skill tree, frutto e fazione.

- [x] XP della mod separati da quelli di Minecraft, che si spendono per incantare.
- [x] XP al giocatore che uccide un mob ostile, anche con una mossa. Animali e giocatori non ne danno.
- [x] XP in base alla forza del mob: uno zombi vale poco, un boss molto. Valori in un file di dati, con un valore di base
  per i mob di altre mod.
- [x] XP divisi fra chi ha partecipato, in base al danno fatto.
- [x] Meno XP dai mob nati da un generatore, contro le fattorie automatiche.
- [x] Ogni livello chiede più XP del precedente, con un livello massimo configurabile.
- [x] TP a ogni livello, distribuiti dal giocatore nella schermata K e controllati dal server.
- [x] Livello e TP spesi restano dopo la morte.
- [x] Effetto su attributi di Minecraft e sul danno delle mosse, da un solo punto del codice.
- [x] Barra degli XP, avviso di nuovo livello, barre di Vigore e Haki.
- [x] Pagine nella schermata K con livello, XP mancanti e statistiche.
- [x] Comandi per leggere e impostare livello e XP durante le prove.

Le scelte della mod, da ritoccare giocando:

- livello massimo 50, e passare dal livello L al successivo chiede 20 × L XP. Uno zombi ne dà 5, il drago 1.500;
- ogni livello dà 3 TP e una statistica arriva al massimo a 50 punti. Al livello 50 si hanno 147 TP, quindi si riempiono
  quasi tre statistiche su cinque: bisogna scegliere;
- con 50 punti mischia o mosse del frutto fanno il doppio, la vita passa da 20 a 40, velocità e slancio +20%;
- Spirito alza insieme le due riserve, deciso da federico: prima il Vigore era una statistica a parte. I TP messi lì tornano
  liberi da soli;
- un TP speso non si riprende. Tornano tutti se il livello scende sotto quelli spesi, o con il comando di prova;
- un mob assente dal file vale un quarto della sua vita, uno nato da un generatore un quarto dei suoi XP;
- un mob che muore da solo conta fino a 10 secondi dopo l'ultimo colpo di un giocatore, per esempio se brucia;
- le barre di Vigore e Haki compaiono solo quando non sono piene. L'Haki la usa già la fase 4, il Vigore lo userà la 5;
- il Doriki non c'è: numeri e capitolo restano da verificare.

**Fatto quando:** uccidere mob ostili fa salire il livello, la differenza si sente in combattimento e tutto resta dopo
morte e riavvio.

## 3. Skill tree

Chiesto da federico: è **in più rispetto ai frutti**. Lo ha ogni giocatore, con o senza frutto, e non contiene mosse dei
frutti. Nel manga non esiste: è il modo in cui la mod rappresenta l'allenamento. Le tecniche dentro ai nodi seguono il manga.

| Ramo | Che cosa contiene | Si apre con |
| --- | --- | --- |
| Corpo | tecniche passive: recupero, schivata, resistenza alle cadute, nuoto | subito |
| Rokushiki | le sei tecniche e, in fondo, Rokuogan | un maestro |
| Spada | tagli in mischia e a distanza, fino al Santoryu | un maestro |
| Gamba nera | calci e concatenazioni | un maestro |
| Karate degli uomini-pesce | colpi attraverso l'acqua | un maestro |
| Cecchino | mira, munizioni, trappole | un maestro |
| Armatura | rivestimento, emissione, distruzione interna | risveglio di questo Haki |
| Percezione | presenze, schivata, visione del futuro | risveglio di questo Haki |
| Re conquistatore | esplosione di volontà, rivestimento | risveglio di questo Haki |

Come funziona:

- **I punti abilità si prendono dai maestri**, deciso da federico. Un maestro li dà a chi supera una sua prova; salire di
  livello non ne dà, ma le prove più difficili chiedono un livello minimo.
- **Ogni prova dà punti una volta sola** per giocatore. Per averne altri si passa alla prova successiva o a un altro
  maestro, quindi conviene viaggiare.
- **I punti valgono per ogni ramo aperto**, anche Corpo e Haki, non solo per quello del maestro che li ha dati.
- **Il ramo si apre nel gioco, i nodi si comprano con i punti.** I punti da soli non danno l'Haki né uno stile.
- **Ogni nodo ha un costo**, un livello minimo e i nodi precedenti da avere. Rokuogan chiede tutte e sei le tecniche.
- **Un nodo cambia il modo di giocare:** una mossa nuova o una variante. Niente nodi "+2% di danno", perché la forza
  viene già dalle statistiche.
- **I punti non bastano per tutto**, neanche superando ogni prova: bisogna scegliere da che parte crescere.

Da costruire:

- [ ] Un primo maestro, con dialogo e prova: serve già in questa fase, perché senza maestri non ci sono punti.
- [ ] Prove dei maestri in file di dati: livello minimo, obiettivo, punti dati.
- [ ] Punti abilità, prove superate e nodi sbloccati salvati e conservati dopo la morte.
- [ ] Nodi descritti in file di dati: ramo, costo, livello, nodi richiesti, mossa o effetto passivo.
- [ ] Acquisto controllato dal server: punti, livello, nodi precedenti e ramo aperto.
- [ ] Mosse sbloccate aggiunte all'elenco del giocatore e assegnabili alle caselle rapide.
- [ ] Pagina nella schermata K: albero da scorrere, nodi presi, disponibili e bloccati, con il motivo del blocco.
- [ ] Azzeramento da un maestro, a pagamento: restituisce i punti e lascia aperti i rami.
- [ ] Il Void Fruit non tocca l'albero.
- [ ] Comandi per dare punti, aprire rami e azzerare durante le prove.

Il ramo Corpo non aggira i limiti: chi ha un frutto non può nuotare, quindi per lui il nodo del nuoto resta bloccato.

**Fatto quando:** due giocatori dello stesso livello, senza frutto, combattono in modo diverso perché hanno scelto rami
diversi.

## 4. Haki

Rayleigh ne spiega i tre tipi nel capitolo 597 ✔. Non è un frutto: può averlo chiunque, si allena e si esaurisce. Come si
usa è in `README.md`.

### Comune ai tre tipi

- [x] Riserva legata allo Spirito, che si consuma con l'uso e si ricarica lentamente.
- [x] Esaurimento: a zero l'Haki si spegne per un po'. Dopo il Gear 4 Luffy non può usarlo per dieci minuti (786 ✔).
- [x] Risveglio con un livello minimo e uno scontro difficile, non con un oggetto.
- [ ] Il risveglio dà la forma base e apre il ramo nello skill tree. Le forme avanzate si sbloccano lì. **A metà:** la forma
  base c'è, l'albero no (fase 3). Per ora le forme avanzate si aprono da sole a un certo livello; quando nascerà
  l'albero basterà cambiare `HakiForm.isKnown`.
- [x] Scontro fra Haki: vince il più forte, l'altro riduce soltanto.

### Armatura (Busoshoku)

- [x] **Rivestimento:** più danno e più difesa, con braccia o arma nere. Il pugno rivestito è nel capitolo 644 ✔.
- [x] **Tocca i Rogia:** il corpo elementale non fa più passare il colpo (597 ✔).
- [x] **Emissione** (Ryuo, a Wano): colpisce senza contatto. Hyogoro la mostra nel 939 ✔, Luffy la impara entro il 955 ✔.
- [x] **Distruzione interna:** supera la difesa dell'avversario. Nel 947 ✔ l'Haki entra nei collari e li rompe da dentro.
  Deciso da federico: è una sfumatura rossa sopra l'Armatura, esiste solo insieme a lei e aumenta il danno dell'Haki.

### Percezione (Kenbunshoku)

- [x] **Presenze:** sente gli esseri viventi vicini, anche dietro i muri (597 ✔).
- [x] **Schivata:** evita un colpo consumando Haki, se non è occupato in altro.
- [x] **Visione del futuro:** livello più alto; mostra per un attimo dove arriverà il colpo. Katakuri, 891 ✔.
- [x] Limite: chi perde la calma la usa male (capitolo da verificare). Si indebolisce dopo molti danni ravvicinati.

### Re conquistatore (Haoshoku)

- [x] **Sbloccabile da tutti**, deciso da federico. Nel manga lo ha una persona su milioni e non si ottiene allenandosi (da
  verificare): è una differenza voluta. Resta l'ultimo dei tre da sbloccare, con livello alto e una grande impresa.
- [x] **Esplosione di volontà:** fa svenire chi è molto più debole, senza uccidere (434 ✔, 634 ✔).
- [x] **Scontro fra re:** due usi vicini si contrastano, con un effetto proprio. Shanks e Barbabianca, 434 ✔.
- [x] **Rivestimento:** colpi avvolti nell'Haki del re, che arrivano senza toccare. Capitolo 1010 ✔.

Le scelte della mod, da ritoccare giocando:

- **Risveglio.** Si vince contro un mob ostile o un giocatore restando con non più del 35% della vita. Il primo è la
  Percezione (livello 10), poi l'Armatura (15), poi il Re (35). Il Re chiede di abbattere un boss o un Warden.
- **Forme avanzate.** Emissione al livello 25, distruzione interna e visione del futuro al 35, rivestimento del Re al 45.
- **Distruzione interna.** Accesa, porta il bonus dei colpi rivestiti e dell'onda da +30% a +60%. Al massimo una volta al
  secondo un colpo entra nel bersaglio e fa altri danni che ignorano corazza e scudo. Consuma più Haki.
- **Esaurimento di 30 secondi**, non dieci minuti: in Minecraft sarebbero metà di una giornata di gioco.
- **Forza dell'Haki.** Per un giocatore è livello più TP in Spirito, da 1 a 100. Per un mob è un quarto della vita massima: uno
  zombi 5, un golem di ferro 25, il Warden 125.
- **Chi è svenuto si risveglia se colpito.** Nel manga resta a terra a lungo, ma qui svenire vorrebbe dire morire. Un
  giocatore si rialza da solo dopo 5 secondi, un mob dopo 10. I boss non svengono.
- **La schivata è automatica**, una ogni mezzo secondo: circondati, qualche colpo arriva. Le esplosioni non si evitano.
- **Tre nomi sono descrizioni**, non nomi che ho trovato nel manga: distruzione interna (*naibu hakai*), emissione e
  rivestimento del Re.
- **Non verificati:** il primo capitolo in cui il rivestimento è nero e quello sulla calma.
**Fatto quando:** due giocatori possono combattere un Rogia con l'Armatura, finire l'Haki e trovarsi scoperti.

## 5. Abilità: stili di combattimento

Qui "abilità" indica ciò che si impara **senza frutto**. Ogni stile ha un modo di giocare diverso, come i frutti, e va
ricercato con lo stesso processo.

| Stile | Come si gioca | Requisito o limite |
| --- | --- | --- |
| Rokushiki | Mobilità, difesa e colpi precisi: sei tecniche separate | livello alto per le tecniche finali |
| Santoryu | Mischia pesante e tagli a distanza | tre spade |
| Gamba nera | Solo calci, concatenati e in movimento | mani mai usate per colpire |
| Karate degli uomini-pesce | Colpisce attraverso l'acqua, anche quella nel corpo | più forte vicino all'acqua |
| Cecchino | Distanza, trappole e munizioni diverse | munizioni, debole da vicino |

Le sei tecniche del Rokushiki:

- [ ] **Soru:** scatto velocissimo.
- [ ] **Geppo:** salti nell'aria.
- [ ] **Tekkai:** corpo duro come il ferro, da fermi.
- [ ] **Kami-e:** corpo molle che schiva.
- [ ] **Shigan:** dito che trafigge da vicino.
- [ ] **Rankyaku:** calcio che lancia una lama d'aria.
- [ ] **Rokuogan:** tecnica finale, solo per chi padroneggia le altre sei.

Parti comuni:

- [ ] Un maestro per ogni stile, con le sue prove, sulla base costruita nella fase 3.
- [ ] Il maestro apre il ramo dello stile nello skill tree; le mosse si sbloccano lì con i punti abilità.
- [ ] Stile, Haki e frutto combinabili nello stesso colpo quando il manga lo mostra.

Primo stile consigliato: il **Rokushiki**, perché ha sei gesti semplici e mette alla prova movimento, difesa e attacco.

**Fatto quando:** un giocatore senza frutto può affrontarne uno con il frutto, giocando in modo diverso.

## 6. Soldi

Progetto delle fasi 6, 7 e 8, con ordine di lavoro e prove: `progetti/FASI_6_7_8.md`. I passi con la ★ sono nel codice.

La moneta è il **Belly** (o Berry). Tagli conosciuti ✔: monete da 1, 5, 10, 50, 100 e 500, banconote da 1.000, 5.000 e
10.000.

- [x] Saldo del giocatore con numeri a 64 bit: le taglie superano i 2,1 miliardi, il limite di un `int`.
- [x] Monete e banconote come oggetti, da depositare e ritirare.
- [x] Guadagni: nemici, tesori, taglie, vendita di merci.
- [ ] Spese: cibo, armi, navi, allenamento dai maestri, frutti. **A metà:** mancano navi (fase 10) e maestri (fase 3).
- [x] Negozi e scambio fra giocatori, sempre decisi dal server.
- [x] Frutti molto cari: una fonte indica circa 100 milioni di Belly (capitolo da verificare).
- [x] Perdita di una parte del denaro alla morte: scelta della mod, disattivabile.

**Fatto quando:** nessuna operazione può duplicare denaro, neanche disconnettendosi a metà.

## 7. Fazioni e ranghi

Progetto: `progetti/FASI_6_7_8.md`, che corregge alcuni titoli delle tabelle qui sotto.

Cinque fazioni, scelte da federico. Un giocatore ne ha una sola, oppure nessuna: in quel caso è un civile.
Il livello dice quanto sei forte; il **rango** dice quanto conti nella tua fazione, e sale con le imprese giuste per lei.

I titoli nelle tabelle sono scritti a memoria e vanno verificati nel manga. Dal più basso al più alto.

**Pirati.** Il rango segue la taglia e la fama. Nel manga non è una carriera ufficiale.

| Rango | Come si ottiene |
| --- | --- |
| Novellino | issando la propria bandiera |
| Pirata ricercato | prima taglia |
| Supernova | taglia da 100 milioni |
| Comandante di una grande flotta | taglia molto alta, oppure nominato da un Imperatore |
| Imperatore | pochi posti: si conquista e si difende |
| Re dei Pirati | uno solo, completando il viaggio fino all'ultima isola |

**Marines.** Gradi militari, promossi per meriti: pirati arrestati e basi difese.

| Rango | Come si ottiene |
| --- | --- |
| Recluta, soldato semplice, sergente | arruolamento e primi incarichi |
| Guardiamarina, tenente, capitano | arresti di ricercati |
| Commodoro, contrammiraglio, viceammiraglio | arresti importanti e livello alto |
| Ammiraglio | tre posti |
| Grand'ammiraglio | un posto |

**Rivoluzionari.** Restano nascosti: contano missioni segrete e luoghi liberati.

| Rango | Come si ottiene |
| --- | --- |
| Simpatizzante, soldato | contatto segreto e prima missione |
| Ufficiale | missioni contro il Governo Mondiale |
| Comandante d'armata | un posto per ogni mare |
| Capo di stato maggiore | un posto |
| Comandante supremo | un posto, in origine di Dragon |

**Bounty hunters.** Nel manga non hanno gradi: questi sono inventati per la mod e seguono i Belly riscossi.

| Rango | Come si ottiene |
| --- | --- |
| Cacciatore novizio | prima taglia riscossa |
| Cacciatore esperto | totale riscosso medio |
| Cacciatore rinomato | totale alto e un ricercato famoso |
| Cacciatore leggendario | totale altissimo |

**Draghi Celesti.** Nel manga lo si è per nascita. Hanno autorità più che forza: comandano la Marina, ma sono odiati.

| Rango | Come si ottiene |
| --- | --- |
| Nobile Mondiale | estrazione a sorte, solo fra chi ha chiesto di partecipare |
| Cavaliere di Dio | livello alto e servizio alla Terra Santa |
| Comandante dei Cavalieri di Dio | un posto |
| Cinque Astri di Saggezza | cinque posti |

Imu, sopra a tutti, resta un personaggio del gioco.

### Che cosa dà ogni fazione

| Fazione | Vantaggio | Prezzo |
| --- | --- | --- |
| Pirati | tesori e ciurma | taglia, cacciati da Marina e cacciatori |
| Marines | stipendio, rinforzi, maestri di Rokushiki | niente saccheggi, ordini da seguire |
| Rivoluzionari | identità nascosta, rifugi | se scoperti, taglia e caccia |
| Bounty hunters | riscuotono taglie, liberi da ordini | niente protezione |
| Draghi Celesti | ricchezza, scorta; chi li colpisce attira un ammiraglio | nemici ovunque, deboli da soli |

### Da costruire

- [x] Scelta della fazione parlando con un personaggio, non da un menu iniziale.
- [x] Estrazione dei Draghi Celesti: ci si iscrive con una richiesta esplicita, che si può ritirare. Chi non la fa non
  viene mai estratto. Pochi posti per server, numero configurabile; si estrae quando un posto è libero.
- [x] Punti merito separati dagli XP: ogni fazione premia azioni diverse.
- [x] Promozioni con punti, livello minimo e una prova per i ranghi alti.
- [ ] Posti limitati per i ranghi più alti, con sfida al titolare e perdita del posto dopo lunga assenza. I posti liberi
  sono tenuti da personaggi del gioco. **A metà:** posti, sfide e assenza ci sono, i personaggi arrivano con la fase 10.
- [x] Relazioni fra fazioni: alleate, neutrali, nemiche. Le leggono mob, guardie e mercanti.
- [x] Cambio di fazione: si perde il rango. Chi lascia la Marina riceve una taglia da disertore.
- [x] Ciurme per i pirati, con capitano, ruoli e bandiera.
- [x] Rango accanto al nome e nella schermata K. Quello dei rivoluzionari resta segreto.
- [x] Comandi per impostare fazione e rango durante le prove.

**Fatto quando:** due giocatori di fazioni nemiche salgono di rango con azioni diverse, e guardie e mercanti li trattano in
modo diverso.

## 8. Taglie

Progetto: `progetti/FASI_6_7_8.md`.

La taglia misura la **minaccia vista dal Governo Mondiale**, non la forza. Per questo resta separata dal livello.

- [x] **Chi può averla:** pirati e rivoluzionari scoperti, e chiunque attacchi il Governo. Marines e Draghi Celesti no,
  salvo quelle della Cross Guild sui marines.
- [ ] **Che cosa la fa salire:** sconfiggere marine o pirati famosi, attaccare basi e navi del Governo, azioni viste da
  testimoni. Un'azione senza testimoni non conta. **A metà:** mancano le basi e le navi, che sono della fase 10.
- [x] **Annuncio:** la nuova taglia arriva con il giornale, non appena succede il fatto.
- [x] **Manifesto:** oggetto e blocco da appendere, con volto, nome, epiteto e cifra.
- [x] **Riscossione:** chi sconfigge un ricercato lo consegna alla Marina. Vivo rende di più che morto: il 30% in meno per
  un morto è da verificare.
- [x] **Conseguenze:** taglie alte attirano cacciatori e marine più forti, e cambiano come reagiscono i civili.
- [x] **Cross Guild:** taglie sui marine, compare nel capitolo 1058 ✔. Dà un obiettivo ai pirati contro la Marina.
- [x] **Contro gli abusi:** niente guadagno se due amici si sconfiggono a ripetizione.

**Fatto quando:** un'impresa vista produce un manifesto, e un altro giocatore può riscuoterlo.

## 9. Frutti

Regole già presenti: un frutto a testa, il secondo uccide, il mare spegne i poteri. Deciso da federico: il potere **resta
dopo la morte** e si toglie solo con il Void Fruit.

### Meccaniche comuni

- [ ] **Agalmatolite:** armi e manette che spengono i poteri (da verificare).
- [ ] **Trovarli nel mondo:** molto rari, in forzieri, mercati e premi. Oggi esistono solo in creativa e con `/give`.
- [ ] **Void Fruit:** mangiarlo toglie il potere e lascia liberi di mangiare un altro frutto. È l'unica eccezione alla
  regola del secondo frutto, quindi non uccide. Non esiste nel manga: è una scelta della mod.
  - raro e caro, così cambiare frutto resta una scelta pesante;
  - avviso chiaro prima di mangiarlo; chi non ha un potere non può consumarlo;
  - il frutto tolto non torna come oggetto, così non si può scambiare;
  - spegne subito mosse e forme attive. Livello, Haki e stili restano.
- [ ] **Più esemplari:** il potere non si perde, quindi due giocatori possono avere lo stesso frutto. Nel manga ne esiste
  uno alla volta (da verificare): è una differenza voluta.
- [ ] **Enciclopedia:** il giocatore riconosce il frutto solo se lo ha studiato.
- [ ] **Risveglio:** si sblocca a un livello molto alto. Nel Paramisha cambia l'ambiente, nello Zoo Zoo rafforza corpo e
  recupero (da verificare).
- [ ] **Zoo Zoo:** forma umana, ibrida e animale nello slot `FORM` degli effetti.

### Ondate

Chiesto da federico: tutti i frutti del manga, divisi in ondate da fare **una alla volta**. Una nuova ondata comincia solo
quando la precedente è finita.

Ogni ondata aggiunge **una base comune** e la usa con frutti che si giocano in modo diverso. Non sono divise per classe o
per saga: verrebbero dodici Rogia di fila, difficili da distinguere, e tutte le basi servirebbero subito.

Come leggerle:

- Nomi, persone e poteri vengono dalle fonti in fondo. La frase accanto al frutto è una **bozza**: alcuni dettagli sono a
  memoria. Mosse, capitoli e limiti si cercano con `guide/GUIDA_FRUTTI.md` quando arriva il suo turno.
- **Da distinguere** indica i frutti che rischiano di somigliarsi. Prima del codice serve una frase di stile diversa per ognuno.
- Un frutto con pochi poteri nel manga avrà poche mosse. Non si inventano per arrivare a un numero.
- Fra parentesi c'è chi lo ha avuto. L'ordine dentro un'ondata è libero.

**Un'ondata è finita quando** ogni suo frutto supera le prove della guida, il peso degli effetti è misurato e due frutti
qualsiasi dell'ondata si riconoscono da come si giocano.

#### Ondata 1: le fondamenta

Progetto con mosse, effetti, pezzi comuni e ordine di lavoro: `progetti/ONDATA_1.md`.

Base comune: arti che si allungano, aree con regole proprie, spostamento istantaneo, blocchi temporanei, tre forme Zoo Zoo.

- [x] **Mera Mera**, Rogia (Ace, Sabo): padrone del campo, chiude e colpisce da lontano.
- [x] **Gomu Gomu**, Zoo Zoo mitologico creduto Paramisha, vero nome Hito Hito modello Nika (Rufy): mischia a distanza
  variabile, rimbalza e si lancia. Il Gear 5 è il suo risveglio.
- [x] **Ope Ope**, Paramisha (Law): stratega, apre una stanza e dentro sposta tutto.
- [x] **Goro Goro**, Rogia (Enel): assassino veloce, colpisce un punto e sparisce. Restano da verificare i capitoli di sette
  mosse e l'aspetto del frutto.
- [x] **Hie Hie**, Rogia (Kuzan): trasforma il terreno e blocca, cammina sul mare.
- [x] **Neko Neko, modello leopardo**, Zoo Zoo (Lucci): predatore, insegue e non lascia andare. Si unisce al Rokushiki quando
  ci sarà la fase 5.

Gomu Gomu e Goro Goro vanno anche provati per gli effetti, come previsto in `progetti/EFFETTI.md`. La gomma non conduce il fulmine:
è il primo caso di vantaggio fra due frutti (capitolo da verificare).

#### Ondata 2: il corpo che cambia

Progetto con stili, resistenze, pezzi comuni e ordine di lavoro: `progetti/ONDATA_2.md`. Ricerca e schede sono scritte, il codice no.

Base comune: resistenze diverse per tipo di colpo, parti del corpo staccate o deformate.

- [x] **Bara Bara**, Paramisha (Buggy): si divide in pezzi volanti, i tagli non lo toccano.
- [x] **Bomu Bomu**, Paramisha (Mr. 5): ogni parte del corpo esplode, anche il respiro.
- [x] **Kiro Kiro**, Paramisha (Miss Valentine): plana leggera e cade pesante, da 1 a 10.000 kg.
- [x] **Supa Supa**, Paramisha (Mr. 1): corpo di lame d'acciaio, difende e taglia insieme.
- [x] **Toge Toge**, Paramisha (Miss Doublefinger): aculei da ogni punto, punisce chi si avvicina.
- [x] **Bane Bane**, Paramisha (Bellamy): gambe a molla, prende velocità rimbalzando.
- [x] **Kira Kira**, Paramisha (Jozu): corpo di diamante, muro che avanza.
- [x] **Sube Sube**, Paramisha (Alvida): pelle liscia, i colpi scivolano via e lei scivola sul terreno.

Da distinguere: Supa Supa, Toge Toge e Kira Kira; Bane Bane e Gomu Gomu.

#### Ondata 3: sostanze che restano

Base comune: zone sul terreno e nubi che durano, si muovono e cambiano chi le attraversa. Progetto e resoconto in `progetti/ONDATA_3.md`,
mosse e fonti nelle schede di `docs/frutti`.

- [x] **Suna Suna**, Rogia (Crocodile): sabbia che prosciuga ciò che tocca; bagnato, perde la difesa.
- [x] **Moku Moku**, Rogia (Smoker): fumo che afferra e trattiene.
- [x] **Numa Numa**, Rogia (Caribou): palude senza fondo, inghiotte e conserva oggetti e nemici.
- [x] **Gasu Gasu**, Rogia (Caesar): gas con effetti diversi, toglie l'aria.
- [x] **Yuki Yuki**, Rogia (Monet): neve che nasconde e raffredda, combattente mimetica.
- [x] **Doku Doku**, Paramisha (Magellan): veleni che si propagano, pericoloso anche per chi gli sta accanto.
- [x] **Doru Doru**, Paramisha (Mr. 3): cera che indurisce, costruisce oggetti e blocca; il fuoco la scioglie.
- [x] **Beta Beta**, Paramisha (Trebol): muco che incolla e prende fuoco.

Da distinguere: Moku Moku e Gasu Gasu; Yuki Yuki e Hie Hie; Doru Doru e Beta Beta.

#### Ondata 4: Zoo Zoo, prima parte

Base comune: volo, scavo e corpi lunghi o grandi, sulle tre forme della prima ondata.

- [ ] **Ushi Ushi, modello bisonte** (Dalton): carica in linea retta.
- [ ] **Ushi Ushi, modello giraffa** (Kaku): collo e gambe lunghi, colpisce dall'alto.
- [ ] **Inu Inu, modello lupo** (Jabra): duellante di artigli, finge e contrattacca.
- [ ] **Inu Inu, modello sciacallo** (Chaka): guardiano veloce, un colpo solo e deciso.
- [ ] **Tori Tori, modello falco** (Pell): attacchi in picchiata.
- [ ] **Hebi Hebi, modello cobra reale** (Marigold): sputa veleno.
- [ ] **Hebi Hebi, modello anaconda** (Sandersonia): avvolge e stringe.
- [ ] **Mogu Mogu**, talpa (Miss Merry Christmas): scava e attacca da sotto.

Da distinguere: lupo, sciacallo e leopardo; cobra e anaconda.

#### Ondata 5: controllo dell'avversario

Base comune: stati imposti a un altro, cioè fermato, rallentato, legato o mosso contro la sua volontà. Con un limite di
durata, perché nessun giocatore resti bloccato a lungo.

- [ ] **Ito Ito**, Paramisha (Doflamingo): fili che tagliano, muovono altri come burattini e lo fanno spostare in aria.
- [ ] **Kage Kage**, Paramisha (Moria): ruba ombre e scambia posto con la propria.
- [ ] **Mero Mero**, Paramisha (Hancock): pietrifica chi ne è attratto. In gioco serve una condizione diversa dall'attrazione.
- [ ] **Noro Noro**, Paramisha (Foxy): raggio che rallenta per 30 secondi, da accorciare in gioco.
- [ ] **Ori Ori**, Paramisha (Hina): chi le passa attraverso resta legato nel ferro.
- [ ] **Hana Hana**, Paramisha (Robin): fa spuntare arti dove vuole, prese a distanza.
- [ ] **Aro Aro**, Paramisha (Gunko): frecce che decidono la direzione di chi le tocca.
- [ ] **Iba Iba**, Paramisha (Sommers): rovi spinosi, più ci si muove più feriscono.

Da distinguere: Ito Ito, Iba Iba e Ori Ori; Hana Hana e Moku Moku.

#### Ondata 6: inganno e spostamento

Base comune: invisibilità, travestimento, passaggi fra due punti e attraverso i muri.

- [ ] **Suke Suke**, Paramisha (Absalom, Shiryu): invisibile, anche ciò che tocca.
- [ ] **Mane Mane**, Paramisha (Mr. 2, Higurashi): prende l'aspetto di chi ha toccato in volto.
- [ ] **Nagi Nagi**, Paramisha (Corazon): cancella i suoni, suoi o di una zona.
- [ ] **Doa Doa**, Paramisha (Blueno): apre porte nei muri e nell'aria.
- [ ] **Mira Mira**, Paramisha (Brûlée): riflette i colpi e viaggia nel mondo degli specchi.
- [ ] **Sui Sui**, Paramisha (Señor Pink): nuota in terra e muri.
- [ ] **Wapu Wapu**, Paramisha (Van Augur): teletrasporta sé e gli altri.
- [ ] **Giro Giro**, Paramisha (Viola): vede lontano e attraverso i muri, legge i pensieri.
- [ ] **Nori Nori**, Paramisha (Bluegrass): comanda ciò che cavalca, qualunque cosa sia.

Da distinguere: Doa Doa, Mira Mira, Wapu Wapu e Goro Goro; Sui Sui e Mogu Mogu; Giro Giro e l'Haki della Percezione.

#### Ondata 7: il corpo come arma

Base comune: arti che diventano armi, colpi che inseguono, slancio accumulato.

- [ ] **Buki Buki**, Paramisha (Baby 5): si trasforma in armi diverse, anche in mano a un alleato.
- [ ] **Guru Guru**, Paramisha (Buffalo): arti a elica, vola e porta passeggeri.
- [ ] **Shari Shari**, Paramisha (Sharinguru): ruote, investe.
- [ ] **Choki Choki**, Paramisha (Inazuma): forbici che tagliano e ripiegano il terreno come carta.
- [ ] **Pamu Pamu**, Paramisha (Gladius): gonfia e fa scoppiare sé e gli oggetti inanimati.
- [ ] **Mato Mato**, Paramisha (Vander Decken): marca un bersaglio, poi ogni lancio lo insegue.
- [ ] **Tsutsu Tsutsu**, Paramisha (Urban): cannoni dal corpo. Una fonte dice dalla testa, una dagli arti: da verificare.
- [ ] **Hira Hira**, Paramisha (Diamante): rende flessibili come stoffa sé, le armi e il terreno.

Da distinguere: Pamu Pamu e Bomu Bomu; Choki Choki e Supa Supa; Guru Guru e Shari Shari.

#### Ondata 8: difesa e riserve

Base comune: contenitori salvati con il giocatore, danno deviato, assorbito o restituito.

- [ ] **Bari Bari**, Paramisha (Bartolomeo, Semimaru): barriera che non si rompe, da usare anche come arma e scala.
- [ ] **Shiro Shiro**, Paramisha (Bege): corpo fortezza, ospita alleati e cannoni.
- [ ] **Poke Poke**, Paramisha (Blamenco): tasche sul corpo per oggetti enormi.
- [ ] **Maki Maki**, Paramisha (Raizo): chiude un attacco in un rotolo e lo rilascia dopo.
- [ ] **Wara Wara**, Paramisha (Hawkins): bambole di paglia che passano i danni ad altri.
- [ ] **Nikyu Nikyu**, Paramisha (Kuma): respinge tutto con i palmi, anche il dolore.
- [ ] **Baku Baku**, Paramisha (Wapol): mangia oggetti e ne prende le proprietà.
- [ ] **Riki Riki**, Paramisha (Burgess): forza enorme. Nel manga è ancora mostrato poco.

Da distinguere: Bari Bari, Nikyu Nikyu e Maki Maki; Shiro Shiro, Poke Poke e Numa Numa.

#### Ondata 9: le grandi potenze

Base comune: effetti su un'area enorme, con il terreno che torna com'era e un interruttore del server per non rovinarlo.
Vanno misurati per il lag più di tutti gli altri.

- [ ] **Gura Gura**, Paramisha (Barbabianca, Barbanera): onde d'urto, terremoti, maremoti.
- [ ] **Zushi Zushi**, Paramisha (Fujitora): gravità, schiaccia, solleva e chiama meteoriti.
- [ ] **Magu Magu**, Rogia (Akainu): magma, pochi colpi che lasciano il campo inabitabile.
- [ ] **Pika Pika**, Rogia (Kizaru): luce, velocità in linea retta e laser.
- [ ] **Yami Yami**, Rogia (Barbanera): attira e spegne i frutti al contatto. Non lascia passare i colpi: sente più dolore.
- [ ] **Mori Mori**, Rogia (Ryokugyu): foresta che cresce e prosciuga chi la attraversa.
- [ ] **Susu Susu**, Rogia (Karasu): fuliggine, si divide in stormi.
- [ ] **Jiki Jiki**, Paramisha (Kid, John): attira il metallo e ne fa braccia giganti; il risveglio magnetizza altri.

Da distinguere: Magu Magu e Mera Mera; Pika Pika e Goro Goro; Susu Susu e Moku Moku; Mori Mori e Iba Iba.

#### Ondata 10: Zoo Zoo antichi

Base comune: corpi enormi, molto resistenti e che recuperano in fretta.

- [ ] **Ryu Ryu, modello allosauro** (X Drake): morso e inseguimento.
- [ ] **Ryu Ryu, modello spinosauro** (Page One): mascelle e vela, tiene la posizione.
- [ ] **Ryu Ryu, modello pteranodonte** (King): plana e si lancia con la cresta tesa come una fionda.
- [ ] **Ryu Ryu, modello brachiosauro** (Queen): stacca collo e coda dal corpo.
- [ ] **Ryu Ryu, modello pachicefalosauro** (Ulti): testate caricate.
- [ ] **Ryu Ryu, modello triceratopo** (Sasaki): fa girare il collare e si alza in volo.
- [ ] **Zou Zou, modello mammut** (Jack): peso e proboscide, abbatte strutture.
- [ ] **Kumo Kumo, modello Rosamygale Grauvogeli**, ragno (Black Maria): ragnatele e trappole.
- [ ] **Neko Neko, modello tigre dai denti a sciabola** (Who's-Who): balzi e zanne.

Da distinguere: allosauro e spinosauro; tigre e leopardo; pachicefalosauro e bisonte; ragno e Ito Ito.

#### Ondata 11: la cucina di Totto Land

Base comune: materie create a volontà, che diventano muri, armi o soldati.

- [ ] **Mochi Mochi**, Paramisha speciale (Katakuri): corpo e terreno di mochi, si apre per evitare i colpi.
- [ ] **Pero Pero**, Paramisha (Perospero): caramella dura, costruisce ponti e ricopre i nemici.
- [ ] **Bisu Bisu**, Paramisha (Cracker): soldati di biscotto, da nascondersi dentro.
- [ ] **Bata Bata**, Paramisha (Galette): burro che scivola e trattiene.
- [ ] **Kuri Kuri**, Paramisha (Opera): panna che avvolge e brucia.
- [ ] **Kuku Kuku**, Paramisha (Streusen): trasforma oggetti e terreno in cibo.
- [ ] **Shibo Shibo**, Paramisha (Smoothie): strizza i liquidi da esseri e oggetti, cresce assorbendoli.
- [ ] **Netsu Netsu**, Paramisha (Oven): corpo rovente, scalda ciò che tocca, anche l'acqua.
- [ ] **Hoya Hoya**, Paramisha (Daifuku): evoca un genio che combatte al suo posto.

Da distinguere: Pero Pero, Doru Doru e Bata Bata; Netsu Netsu e Mera Mera; Shibo Shibo e Suna Suna.

#### Ondata 12: menti, anime e alleati

Base comune: creature che obbediscono, oggetti animati, effetti sulla volontà.

- [ ] **Soru Soru**, Paramisha (Big Mom, Carmel): prende anni di vita a chi ha paura e anima gli oggetti.
- [ ] **Horo Horo**, Paramisha (Perona): fantasmi che tolgono la voglia di combattere, proiezione fuori dal corpo.
- [ ] **Hobi Hobi**, Paramisha (Sugar): trasforma in giocattoli che obbediscono.
- [ ] **Memo Memo**, Paramisha (Pudding): estrae e modifica i ricordi come pellicole.
- [ ] **Buku Buku**, Paramisha (Mont-d'Or): imprigiona nei libri e li fa volare.
- [ ] **Kibi Kibi**, Paramisha (Tama): dolcetti che rendono docili gli animali.
- [ ] **Muchi Muchi**, Paramisha (Kujaku): ciò che frusta obbedisce, anche un edificio.
- [ ] **Kobu Kobu**, Paramisha (Belo Betty): incoraggia gli alleati e ne risveglia la forza.
- [ ] **Fude Fude**, Paramisha (Kanjuro): dà vita ai propri disegni.

Da distinguere: Hobi Hobi, Kibi Kibi, Muchi Muchi e Soru Soru, cioè quattro modi di avere servitori. Su un giocatore vero
Hobi Hobi e Memo Memo possono dare solo effetti brevi: nessuno perde il controllo del personaggio o i propri dati.

#### Ondata 13: vita, età e tempo

Base comune: cure, malattie, età e ritorno dalla morte.

- [ ] **Yomi Yomi**, Paramisha (Brook): torna in vita una volta, poi scheletro con gelo e anima.
- [ ] **Toshi Toshi**, Paramisha (Bonney): cambia l'età propria e altrui, prova i futuri possibili.
- [ ] **Toki Toki**, Paramisha (Toki): manda avanti nel tempo, senza ritorno.
- [ ] **Juku Juku**, Paramisha (Shinobu): fa maturare e marcire, anche il terreno.
- [ ] **Chiyu Chiyu**, Paramisha (Mansherry): guarisce; per curare molti paga con la propria vita (da verificare).
- [ ] **Horu Horu**, Paramisha (Ivankov): ormoni che potenziano o cambiano il corpo.
- [ ] **Shiku Shiku**, Paramisha (Doc Q): malattie che si trasmettono.
- [ ] **Nomi Nomi**, Paramisha (Vegapunk): memoria senza limiti, frutto da studioso più che da lotta.
- [ ] **Woshu Woshu**, Paramisha (Tsuru): lava e stende i nemici come panni.

Da distinguere: Shiku Shiku e Doku Doku; Horu Horu e Kobu Kobu; Juku Juku e Toshi Toshi.

#### Ondata 14: Zoo Zoo, seconda parte

Base comune: nessuna nuova. Usa volo e scavo dell'ondata 4, quindi è un'ondata leggera.

- [ ] **Kame Kame**, tartaruga (Pekoms): si chiude nel guscio e gira.
- [ ] **Tama Tama**, uovo, pulcino e gallo (Tamago): ogni volta che il guscio si rompe passa alla forma dopo.
- [ ] **Mushi Mushi, modello scarabeo rinoceronte** (Kabu): vola e sfonda con il corno.
- [ ] **Mushi Mushi, modello calabrone** (Bian): vola e punge.
- [ ] **Tori Tori, modello albatro** (Morgans): lunghe traversate in volo.
- [ ] **Batto Batto**, pipistrello (Stussy): morde e addormenta (da verificare).
- [ ] **Rako Rako**, lontra marina (Pomsky): nel manga si è visto poco.
- [ ] **Inu Inu, modello segugio** (Hound): fiuta e segue le tracce. Viene dalle SBS del volume 110, non da un capitolo.

Da distinguere: scarabeo, calabrone, albatro, pipistrello e falco, cinque modi di volare; segugio, lupo e sciacallo.

#### Ondata 15: peso, misura e terreno

Base comune: dimensioni che cambiano, oggetti sollevati, terreno rimodellato.

- [ ] **Ton Ton**, Paramisha (Machvise): pesa migliaia di tonnellate, tutto sta nella caduta.
- [ ] **Deka Deka**, Paramisha (Sanjuan Wolf): diventa gigantesco, lento e visibile da lontano.
- [ ] **Iku Iku**, Paramisha (Biblo): fa crescere gli oggetti che custodisce.
- [ ] **Fuwa Fuwa**, Paramisha (Shiki): vola e solleva ciò che ha toccato, purché non sia vivo. Nel manga: capitoli 0 e 1157. Le
  mosse viste solo nel film non contano.
- [ ] **Oshi Oshi**, Paramisha (Morley): spinge e modella il suolo come argilla.
- [ ] **Ishi Ishi**, Paramisha (Pica): si fonde con la pietra e diventa un colosso.
- [ ] **Shima Shima**, Paramisha (Pizarro): si fonde con un'isola intera e la comanda.
- [ ] **Gunyo Gunyo**, classe non stabilita (Prince Grus): argilla molle, plasma forme.

Da distinguere: Ton Ton e Kiro Kiro; Oshi Oshi, Ishi Ishi, Shima Shima e Gunyo Gunyo; Fuwa Fuwa e Zushi Zushi.

#### Ondata 16: stoffe, suoni e stranezze

Base comune: aspetto cambiato, abiti e legami fra due corpi.

- [ ] **Oto Oto**, Paramisha (Apoo): il corpo è uno strumento, colpisce chi sente.
- [ ] **Ato Ato**, Paramisha (Giolla): riduce tutto ad arte astratta, armi comprese.
- [ ] **Nui Nui**, Paramisha (Leo): cuce persone e oggetti fra loro.
- [ ] **Jake Jake**, Paramisha (Kelly Funk): diventa una giacca e guida chi la indossa.
- [ ] **Fuku Fuku**, Paramisha (Kin'emon): crea vestiti e travestimenti.
- [ ] **Gocha Gocha**, Paramisha (Newshi): si fonde con altri in un corpo solo.
- [ ] **Beri Beri**, Paramisha (Very Good): si divide in sfere.
- [ ] **Sabi Sabi**, Paramisha (Shu): arrugginisce il metallo, consuma armi e armature.
- [ ] **Awa Awa**, Paramisha (Kalifa): bolle che lavano via la forza.

Da distinguere: Beri Beri e Bara Bara; Fuku Fuku e Mane Mane; Awa Awa e Woshu Woshu; Jake Jake e Gocha Gocha. Su un giocatore
vero Jake Jake e Gocha Gocha chiedono il suo consenso.

#### Ondata 17: frutti mangiati da oggetti e animali

Base comune: un'arma o un animale che ha mangiato un frutto e lo usa. Se li mangia un giocatore restano frutti normali.

- [ ] **Inu Inu, modello bassotto** (il bazooka Lassoo): cane che spara.
- [ ] **Zou Zou**, elefante (la spada Funkfreed): spada che diventa elefante.
- [ ] **Sara Sara, modello axolotl** (il gas Smiley): massa velenosa che si ricompone.
- [ ] **Inu Inu, modello tanuki** (la teiera Bunbuku): compagno buffo, si trasforma in oggetto.
- [ ] **Risu Risu, modello Ratatoskr**, mitologico (il martello Ragnir): ghiaccio e neve.
- [ ] **Uma Uma**, cavallo (l'uccello Pierre): cavalcatura; un uccello diventa un cavallo alato.
- [ ] **Uma Uma, modello pegaso**, mitologico (il cavallo Stronger): cavalcatura che vola.
- [ ] **Hito Hito**, umano (Chopper): dà mente e parola a un animale. A un giocatore, già umano, dà poco: va deciso.
- [ ] **Hito Hito, modello Onyudo**, mitologico (Onimaru): come sopra, con la forma di un monaco gigante.

Da distinguere: i due Uma Uma; i due Hito Hito; Ratatoskr e Hie Hie; axolotl e Doku Doku.

#### Ondata 18: Zoo Zoo mitologici

Base comune: forme leggendarie con poteri propri oltre al corpo. Sono fra i frutti più forti, quindi arrivano quando Haki e
livelli sono già bilanciati.

- [ ] **Tori Tori, modello fenice** (Marco): fiamme azzurre che guariscono, resiste a tutto e aiuta gli altri.
- [ ] **Hito Hito, modello Daibutsu** (Sengoku): Buddha dorato, onde d'urto dai palmi.
- [ ] **Uo Uo, modello Seiryu**, drago azzurro (Kaido; una copia artificiale a Momonosuke): vola su nubi, soffia fuoco, vento e
  fulmini.
- [ ] **Inu Inu, modello Kyubi no Kitsune** (Catarina Devon): volpe a nove code, prende l'aspetto altrui.
- [ ] **Hebi Hebi, modello Yamata no Orochi** (Orochi): otto teste, ogni testa persa è una vita persa.
- [ ] **Inu Inu, modello Okuchi no Makami** (Yamato): lupo divino, gelo e difesa di chi protegge.
- [ ] **Ryu Ryu, modello Kirin** (Killingham): addormenta e dà corpo ai sogni.
- [ ] **Ryu Ryu, modello Nidhöggr** (Loki): il drago più grande, soffia fulmini.

Da distinguere: Seiryu e Nidhöggr; Kyubi e Mane Mane; Okuchi no Makami, Hie Hie e Ratatoskr; Daibutsu e Gura Gura.

#### Ondata 19: gli SMILE

Base comune: Zoo Zoo artificiali, un sistema solo invece di decine di frutti separati.

- [ ] **Forma parziale:** l'animale spunta in un punto del corpo e non c'è la trasformazione completa (da verificare).
- [ ] **SMILE fallito:** nessun potere, resta la debolezza al mare e si può solo ridere (da verificare).
- [ ] **Animali descritti in file di dati**, ognuno con una sola capacità. Quelli visti, 44: alpaca, armadillo, caimano,
  calabrone, carlino, cavalletta cinese, cavalletta Gastrimargus, cavallo, cervo volante, coniglio, elefante, falco, falco
  pellegrino, farfalla, gazzella, giraffa, gorilla, granchio, gufo, insetto stecco, ippopotamo, leone, lupo, mantide, panda,
  pecora, pipistrello, pitone, pollo, ratto, riccio, rinoceronte, scarabeo Caucasus, scarabeo kabutomushi, scimmia,
  scoiattolo volante, scorpione, serpente, serpente a sonagli, serpente bianco, serpente dal muso a porcello, struzzo,
  tartaruga gigante, topo.

Sono molto comuni e deboli: un modo economico per avere un potere, non un'alternativa ai frutti veri.

#### In attesa del manga

Questi esistono, ma il manga non dice ancora abbastanza. Si spostano in un'ondata quando nome e poteri sono chiari.

| Chi | Che cosa si sa |
| --- | --- |
| Imu | Akuma no Mi, classe non stabilita. Nominato nel 1179, poteri mostrati nel 1181 |
| Vasco Shot | Gabu Gabu: un potere legato all'alcol, visto appena |
| Saturn | forma di ushi-oni (1094 ✔), nome del frutto ignoto |
| Ju Peter | forma di verme delle sabbie, nome ignoto |
| Warcury, Nusjuro, Mars | forme mostrate dal 1110 ✔, nomi ignoti |
| Cerberus, la spada di Shamrock | Zoo Zoo probabile, nome ignoto |
| Urouge | Paramisha che trasforma i danni subiti in forza, nome ignoto |
| Laffitte | ali, classe e nome ignoti |
| Dalmatian, Onigumo, Epoida, un viceammiraglio senza nome | Zoo Zoo, nome ignoto |
| Minotaurus, Minokoala, Minorhinoceros, Minozebra, Minochihuahua | Zoo Zoo risvegliati di Impel Down, nome ignoto |

#### Esclusi

- **Solo film, anime, speciali, romanzi e giochi**, per la prima direttiva: Ame Ame, Ami Ami, Atsu Atsu, Bijo Bijo, Dero Dero,
  Gasha Gasha, Goe Goe, Goru Goru, Gutsu Gutsu, Hiso Hiso, Iro Iro, Jara Jara, Kachi Kachi, Kama Kama, Koro Koro, Kote Kote,
  Kyubu Kyubu, Meta Meta, Moa Moa, Modo Modo, Mosa Mosa, Noko Noko, Nuke Nuke, Peto Peto, Raki Raki, Toro Toro, Uta Uta; Batto
  Batto modello vampiro, Inu Inu modello bake-danuki.
- **Copie, non frutti nuovi:** il Seiryu di Momonosuke e i poteri dei Serafini (Mero Mero, Nikyu Nikyu, Supa Supa, Sui Sui, Doku
  Doku).

## 10. Nemici e luoghi

Servono a dare uno scopo al resto. Qui c'è solo ciò che le altre parti richiedono; luoghi e trama meritano un documento.

- [ ] Marine e pirati di forza crescente, con stili e Haki veri.
- [ ] Maestri nei luoghi giusti, mercanti e uffici della Marina per riscuotere.
- [ ] Avversari principali presi dal manga, ognuno nel proprio luogo.
- [ ] Mare, navi e isole: rendono importante la debolezza all'acqua.

## Decisioni di federico

Prese il 22 dicembre 2026:

1. Il frutto non si perde alla morte. Si toglie con il Void Fruit.
2. Tutti possono sbloccare l'Haki del re.
3. Il livello sale con gli XP dei mob ostili uccisi. Le statistiche non crescono da sole: ogni livello dà dei TP, che il
   giocatore distribuisce, 1 TP per punto.
4. Le fazioni sono pirati, marines, rivoluzionari, bounty hunters e Draghi Celesti, ognuna con i suoi ranghi.
5. Draghi Celesti si diventa per estrazione, solo se si è chiesto di essere inseriti. Nel manga ci si nasce: è una
   differenza voluta. I posti sono pochi e non danno vantaggi di forza.
6. C'è uno skill tree, in più rispetto ai frutti. I punti per le abilità si prendono dai maestri e
   valgono per tutti i rami.
7. I frutti si aggiungono a ondate, una alla volta.
8. Sette mosse vengono da una sua richiesta e non dal manga: Scatto felino e Ruota del leopardo (leopardo), Pugno sismico, Calcio,
   Lancio e Caduta di diamante (Kira Kira), Colpi esplosivi (Bomu Bomu). È una differenza voluta.
9. Soldi, fazioni e taglie: sette scelte, elencate in `progetti/FASI_6_7_8.md`. Le differenze volute dal manga sono che chi viene preso resta
   ricercato, che non c'è prigione e che l'epiteto lo scrive il giocatore.

## Prima versione giocabile

Il pezzo più piccolo che unisce tutto, prima di allargare ogni parte:

1. mosse di ogni origine;
2. livello, XP dai mob ostili e statistiche;
3. skill tree con i rami Rokushiki e Armatura, e un maestro che dà i punti;
4. Armatura: solo rivestimento, che colpisce la Mera Mera;
5. Soru e Shigan;
6. saldo in Belly;
7. fazioni pirati e bounty hunters, con i primi due ranghi;
8. taglia e manifesto da riscuotere fra due giocatori;
9. Void Fruit.

Si prova con un server e due giocatori: uno con la Mera Mera e una taglia, l'altro che gli dà la caccia con Rokushiki e
Haki.

## Fonti

Il wiki di Fandom rifiuta la lettura automatica, quindi molti capitoli restano da controllare.

- Haki, capitolo 597: [Sportskeeda](https://sportskeeda.com/anime/one-piece-when-luffy-learn-haki),
  [We Got This Covered](https://wegotthiscovered.com/?p=1211624)
- Haki, gli altri capitoli segnati ✔ (434, 634, 644, 786, 891, 939, 947, 955, 1010): riassunti di
  [Daddy Jim](https://daddyjim.com/one-piece/)
- Haki e Gear 4: [Medium](https://medium.com/@kznwebsite/theory-4-reasons-luffy-may-no-longer-need-to-use-gear-4-one-piece-1feefa636043)
- Taglie: [Sportskeeda](https://sportskeeda.com/anime/one-piece-how-bounty-system-work); Cross Guild:
  [Sportskeeda](https://sportskeeda.com/anime/one-piece-1058-reveals-everything-cross-guild)
- Belly, tagli e prezzi: [ONE Esports](https://www.oneesports.gg/anime/how-much-is-a-one-piece-berry/)
- Elenco dei frutti: [listfist](https://listfist.com/list-of-one-piece-devil-fruits) confrontato con la guida di
  [Manga Horizon](https://www.mangahorizon.fr/en/blogs/actualites/fruits-du-demon-liste-complete), aggiornata al capitolo 1198; per i
  frutti esclusi anche [onepiecewiki](https://onepiecewiki.org/devil-fruits/)
- Forme dei Cinque Astri: [Yahoo](https://www.yahoo.com/entertainment/one-piece-gorosei-devil-fruits-133442436.html); Imu:
  [CBR](https://www.cbr.com/one-piece-elbaph-arc-imu-devil-fruit-full-reveal/); Kirin e gli altri Cavalieri di Dio:
  [GameRant](https://gamerant.com/one-piece-all-holy-knights-devil-fruits-ranked-by-power/)
- Rokushiki e Doriki: [Sportskeeda](https://sportskeeda.com/anime/one-piece-1068-brings-back-lucci-s-rokuogan)

Ho letto la sintesi dei risultati di ricerca, non le pagine intere né il manga. Anche ✔ vuol dire solo questo: prima di
scrivere il codice, conferma il capitolo e che la pagina indicata dica davvero la cosa citata.

## Progresso attuale

Aggiornato il 22 dicembre 2026. È il riassunto delle fasi: il dettaglio sta nelle caselle di ogni sezione, contate qui fra
parentesi. Quando una fase avanza, aggiorna entrambe.

### Fasi

- [x] **0. Effetti, mosse, Mera Mera e schermata del giocatore**
- [x] **Rifacimento dell'interfaccia**, con un solo stile per ogni pannello (stile e pezzi in `gui/GUI.md`)
- [x] **1. Base comune** (6 su 6)
- [x] **2. Livello, TP e statistiche** (12 su 12)
- [ ] **3. Skill tree** (0 su 10), la prossima
- [ ] **4. Haki** (16 su 17): manca il ramo nello skill tree, che è della fase 3
- [ ] **5. Stili di combattimento** (0 su 10)
- [ ] **6. Soldi** (6 su 7): mancano navi e maestri, delle fasi 10 e 3
- [ ] **7. Fazioni e ranghi** (9 su 10): mancano i titolari del manga, della fase 10
- [ ] **8. Taglie** (7 su 8): mancano basi e navi, della fase 10
- [ ] **9. Frutti**: meccaniche comuni (0 su 7), poi le ondate. L'elenco dei frutti sta solo nella sezione 9
  - [x] Ondata 1, le fondamenta (6 su 6). Che cosa resta fuori da ogni frutto è nelle schede in `docs/frutti`
  - [x] Ondata 2, il corpo che cambia (8 su 8). Che cosa resta fuori da ogni frutto è nelle schede in `docs/frutti`
  - [x] Ondata 3, sostanze che restano (8 su 8). Che cosa resta fuori da ogni frutto è nelle schede in `docs/frutti`
  - [ ] Ondata 4, Zoo Zoo, prima parte (0 su 8)
  - [ ] Ondata 5, controllo dell'avversario (0 su 8)
  - [ ] Ondata 6, inganno e spostamento (0 su 9)
  - [ ] Ondata 7, il corpo come arma (0 su 8)
  - [ ] Ondata 8, difesa e riserve (0 su 8)
  - [ ] Ondata 9, le grandi potenze (0 su 8)
  - [ ] Ondata 10, Zoo Zoo antichi (0 su 9)
  - [ ] Ondata 11, la cucina di Totto Land (0 su 9)
  - [ ] Ondata 12, menti, anime e alleati (0 su 9)
  - [ ] Ondata 13, vita, età e tempo (0 su 9)
  - [ ] Ondata 14, Zoo Zoo, seconda parte (0 su 8)
  - [ ] Ondata 15, peso, misura e terreno (0 su 8)
  - [ ] Ondata 16, stoffe, suoni e stranezze (0 su 9)
  - [ ] Ondata 17, frutti mangiati da oggetti e animali (0 su 9)
  - [ ] Ondata 18, Zoo Zoo mitologici (0 su 8)
  - [ ] Ondata 19, gli SMILE (0 su 3)
- [ ] **10. Nemici e luoghi** (0 su 4)

### Prima versione giocabile

- [x] Mosse di ogni origine
- [x] Livello, XP dai mob ostili e statistiche
- [ ] Skill tree con Rokushiki e Armatura, e un maestro
- [x] Armatura: rivestimento
- [ ] Soru e Shigan
- [x] Saldo in Belly
- [x] Pirati e bounty hunters, primi due ranghi
- [x] Taglia e manifesto da riscuotere
- [ ] Void Fruit

### Già pronto per le fasi successive

- [x] Riserva di Vigore, con la barra: nessuna mossa vera la consuma ancora (fase 5)
- [x] Agalmatolite riconosciuta dal corpo di fuoco: manca l'oggetto che la usa (fase 9)
- [x] Svenimento, usabile da altre mosse: `Unconscious` (fasi 5 e 9)
- [x] Mosse usabili dai mob: manca la scelta di quando usarle (fase 10)

### Prove ancora da fare

- [ ] Server dedicato: serve che federico accetti l'EULA di Mojang
- [ ] Due giocatori veri insieme, compresi la divisione degli XP e lo scontro fra Haki. Finora l'avversario era un mob o
  un giocatore finto
