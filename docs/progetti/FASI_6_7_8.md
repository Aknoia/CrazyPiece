# Fasi 6, 7 e 8: soldi, fazioni, taglie

Progetto per le fasi 6, 7 e 8 di `ROADMAP.md`, scritto il 22 dicembre 2026. **I passi con la ★ sono nel codice** dal 23 dicembre 2026,
gli altri no. Chi continua segue i passi in fondo, in ordine, e spunta le caselle qui e nella roadmap. Le differenze dal progetto sono in "Che cosa è cambiato scrivendo il codice".

**In breve.** Le tre fasi formano un giro solo: un'impresa vista fa salire la taglia, un cacciatore sconfigge il ricercato, la Marina
paga, i Belly si spendono. Le regole che tengono in piedi tutto sono quattro:

1. il saldo sta con il giocatore, le taglie e i posti stanno con il mondo;
2. ogni Belly di una taglia si paga **una volta sola**, per sempre;
3. gli altri vedono solo il **volto pubblico** di un giocatore, così un rivoluzionario resta segreto anche in rete;
4. ogni prezzo, distanza e permesso lo decide il server.

## Che cosa c'è già e che cosa manca

| Serve | Oggi | Che cosa fare |
| --- | --- | --- |
| Dato salvato del giocatore | `SavedData.register`, visto solo dal proprietario | si usa così |
| Dato visto da tutti | `SavedData.registerVisible`, che non si salva | basta: il volto pubblico si ricalcola all'ingresso |
| Dato del mondo, anche per chi è uscito | non esiste | `WorldData`, passo 1 |
| Chi ha sconfitto chi | `Kills`, chiusa in `level`, conta solo i `Mob` | `Defeats` in `combat`, passo 1 |
| Personaggi con cui parlare | non esistono | `Resident`, passo 4 |
| Marine e pirati da combattere | non esistono | `Fighter`, passo 9 |
| Sezione Fazione nella schermata K | prevista in `gui/GUI.md`, rosso `#FF6A5E`, pagine Rango e Taglia | passi 6 e 12 |
| Avvisi | `Notices` confronta i dati del client, senza messaggi | le notizie su altri giocatori non sono dati del client: serve un messaggio |

**La fase 3 e la fase 10 non ci sono ancora.** Per questo:

- Il primo maestro (fase 3) e i primi personaggi (qui) sono lo stesso pezzo. Chi arriva prima lo costruisce, l'altro lo riusa: vale per
  `Resident` e per `Assignment`, che ha la stessa forma delle prove dei maestri.
- Luoghi, basi e avversari del manga sono della fase 10. Qui i personaggi stanno nei villaggi di Minecraft e i combattenti arrivano in
  pattuglia. Sono senza nome: nessun personaggio del manga viene inventato o anticipato.

## Che cosa dice il manga

"Pagina letta" vuol dire che ho aperto un riassunto del capitolo, non il manga. "Sintesi" vuol dire solo il risultato di una ricerca.

| Fatto | Capitolo | Quanto è sicuro |
| --- | --- | --- |
| Un frutto si vende ad almeno 100 milioni di Belly, dice Shanks | 19 | pagina letta |
| Prima taglia di Rufy, 30 milioni, con il manifesto. La presenta il tenente comandante Brannew | 96 | pagina letta |
| Supernova: novellini con una taglia sopra i 100 milioni | 498 | pagina letta |
| Chi colpisce un Drago Celeste fa arrivare un ammiraglio | 502 | pagina letta |
| Cross Guild: taglie sui marine | 1058 | pagina letta, senza cifre |
| Una stella vale 100 milioni, una corona 1 miliardo. Koby 5 stelle, Garp 3 corone, ammiragli 3 miliardi, Sakazuki 5 | nessuno trovato | sintesi |
| Le taglie superano i 4 miliardi: Shanks 4,0489 | 1053 | sintesi |
| Chi consegna un morto può perdere **fino al** 30%, secondo la Baroque Works | nessuno trovato | sintesi di una wiki |
| Rivoluzionari: comandante supremo Dragon, capo di stato maggiore Sabo, cinque comandanti d'armata con un vice | nessuno trovato | pagina letta |
| Cavalieri di Dio: il capo era Garling, che poi è diventato uno degli Astri; dopo di lui Shamrock | 1086, 1137 | sintesi |
| Tagli della moneta; giornale 100, cavolo 150, pranzo completo al Baratie 13.000 | nessuno trovato | pagina letta |

**Correzioni alla roadmap**

- I gradi bassi della Marina sono da marina militare, non da esercito: "soldato semplice" e "sergente" diventano marinaio e sottufficiale.
- Fra tenente e capitano la fonte mette anche il comandante. Lo salto per avere meno gradi: è una differenza voluta.
- I tre posti da ammiraglio tornano con i tre nomi della fonte.
- "Comandante di una grande flotta" viene dalla flotta di Rufy: farne un rango per tutti è una scelta della mod.

## Pezzi comuni

### Dati e padroni

| Dato | Padrone | Perché lì |
| --- | --- | --- |
| `Wallet`: saldo e taglie già riscosse | giocatore | spendere, depositare e ritirare toccano solo lui, quindi un solo file |
| `Membership`: fazione, rango, merito, incarico | giocatore | lo segue |
| `PublicFace`: che cosa vedono gli altri | giocatore, non salvato | si calcola da fazione, posti e taglia |
| `WantedList`: taglie, riscossioni, manifesti | mondo | si legge anche se il ricercato è uscito |
| `Seats`: posti limitati e iscritti all'estrazione | mondo | un posto è di uno solo, anche se è assente |
| `Crews`: ciurme | mondo | i membri non sono mai tutti presenti |

Un rango con posto limitato **non** si scrive nella `Membership`: chi lo ha lo dice solo `Seats`. Così due dati non possono contraddirsi.

```java
// crazypiece.data
/** Un dato del mondo, nel salvataggio dell'Overworld. Non confonderlo con SavedData della mod, che è del giocatore. */
public final class WorldData<T> {
    public static <T> WorldData<T> define(String name, Supplier<T> initial, Codec<T> codec);
    public T get(MinecraftServer server);
    public void set(MinecraftServer server, T value);      // segna da salvare: non c'è altro modo di cambiarlo
    /** Torna solo quando i dati del mondo sono sul disco. */
    public static void flush(MinecraftServer server);
}

// crazypiece.combat
/** Chi ha sconfitto qualcuno e con quale parte del danno, da 0 a 1. Una volta sola per sconfitta. */
public record Defeat(LivingEntity loser, DamageSource last, Map<ServerPlayer, Float> shares) {}
public final class Defeats {
    public static void addListener(Consumer<Defeat> listener);
    static void announce(Defeat defeat);                    // anche per un arresto, dove la morte viene annullata
}
```

`Kills` diventa il primo ascoltatore di `Defeats`: tiene solo il valore in XP. Restano uguali il limite sulla vita rimasta, i dieci secondi
di credito e il quarto dei generatori. Il conto dei danni vale ora anche se lo sconfitto è un giocatore, che però continua a non dare XP.

### Personaggi

`Resident` è un'entità sola, ferma, con un `Job`: mercante, ufficio della Marina, reclutatore di una fazione, contatto della Cross Guild.
Non si può uccidere, non dorme, guarda chi gli parla. Il clic destro apre la schermata del suo lavoro.

- **Dove nasce.** Un `CustomSpawner` aggiunto con `ModifyCustomSpawnersEvent`, come il mercante ambulante. Ogni minuto cerca una campana di villaggio
  vicino a un giocatore; se entro 64 blocchi manca uno dei personaggi previsti, lo mette. Niente strutture nuove: le fa la fase 10.
- **Schermata.** Quella descritta in `gui/GUI.md` per negozi e maestri: cornice senza linguette, il personaggio sulla pedana.
- **Regola.** Ogni richiesta porta l'id del personaggio. Il server controlla che esista, che faccia quel lavoro e che sia entro 6 blocchi.

## Fase 6: soldi

```java
// crazypiece.money
/** @param collected i numeri delle taglie già pagate a questo giocatore */
public record Wallet(long belly, Set<Long> collected) {
    public static long of(Player player);
    static boolean pay(ServerPlayer player, long price);    // falso se non basta: non tocca nulla
    static void earn(ServerPlayer player, long amount);     // si ferma a Long.MAX_VALUE, non torna sotto zero
    static boolean collect(ServerPlayer player, long claim, long amount);   // falso se quel numero è già stato pagato
}
```

`belly` non è mai negativo e un importo negativo è un errore, non uno sconto. Nessun altro codice scrive il saldo.

### Perché il denaro non si duplica

Tutto avviene sul thread del server, dentro un solo tick: una disconnessione non può cadere a metà. Resta il caso del server che si
spegne di colpo fra un salvataggio e l'altro. Dai sorgenti di NeoForge 21.1.268:

- chi esce viene salvato **subito**, i dati del mondo solo ogni cinque minuti, e dopo i giocatori;
- `SavedData.save` di Minecraft non scrive: mette in coda. Per sapere che è sul disco serve `IOUtilities.waitUntilIOWorkerComplete()`.

| Operazione | Che cosa tocca | Perché è sicura |
| --- | --- | --- |
| Deposito, ritiro, negozio, morte | saldo e inventario dello stesso giocatore | stesso file: o c'è tutto o niente |
| Soldi o oggetti fra due giocatori | due file | scambio in un tick, poi `PlayerList.saveAll()` subito |
| Riscossione di una taglia | mondo e giocatore | prima `WorldData.flush`, poi il pagamento: nessuno riceve soldi per una taglia che il disco non conosce. Il numero finisce nel `Wallet` insieme ai soldi, quindi la stessa taglia non si paga due volte |

**L'ordine conta.** Senza `flush`, chi riscuote ed esce prima di un crash avrebbe i soldi salvati e la taglia di nuovo intera nel mondo. `flush` ferma
il server per il tempo di una scrittura, e solo quando qualcuno riscuote: il passo 14 lo misura.

**Un limite che resta:** se il computer si spegne proprio fra la scrittura dei due file di uno scambio, uno dei due può tornare indietro. Vale
già oggi per ogni oggetto che un giocatore passa a un altro in Minecraft. `saveAll` riduce quel tempo da cinque minuti a un istante.

### Contanti

- Nove oggetti: monete da 1, 5, 10, 50, 100, 500 e banconote da 1.000, 5.000, 10.000.
- Una **borsa di Belly**, che contiene una cifra qualunque in un componente dell'oggetto. Serve perché cento milioni in banconote sono 157 pile.
  Non si impila. È una scelta della mod.
- Si deposita con il clic destro, l'intera pila da accovacciati. Si ritira dalla Panoramica della schermata K, scegliendo un taglio o una borsa.
- Il ritiro toglie prima il saldo e poi dà l'oggetto. Se l'inventario è pieno l'oggetto cade a terra, come fa `/give`.

### Guadagni e spese

Tutti i numeri sono scelte della mod, da ritoccare giocando.

| Guadagno | Quanto | Dove sta |
| --- | --- | --- |
| Nemici che portano soldi | 100 Belly per ogni XP che valgono: 800 un saccheggiatore, 3.000 un evocatore | tag `crazypiece:carries_belly`, `bellyPerXp` nella configurazione |
| Forzieri | una borsa da 500 a 20.000 | un `LootModifier` sulle casse |
| Merci | secondo il listino | dati |
| Stipendio della Marina | 10.000 al giorno di gioco per ogni grado, da ritirare all'ufficio. I giorni persi non si sommano | `marinePay` |
| Taglie | vedi fase 8 | |

Uno zombi non porta soldi: solo chi ha tasche. Il numero parte dagli XP, così non nasce una seconda tabella da tenere uguale alla prima.

| Spesa | Prezzo |
| --- | --- |
| Giornale | 100 |
| Cibo | da 150 a 13.000 |
| Armi | da 20.000 a 2 milioni |
| Manette | 10.000 |
| Frutto | da 100 milioni: uno solo, a caso, diverso ogni giorno di gioco. Si può spegnere |
| Navi, allenamento | con le fasi 10 e 3: chiamano `Wallet.pay` |

- **Listino.** `data/<namespace>/shop/<nome>.json`: oggetto, prezzo a cui il mercante vende, prezzo a cui compra, chi può comprarlo. Ne manca uno se il
  mercante non fa quella cosa. Al caricamento, un oggetto comprato a più di quanto è venduto è un errore e si scarta.
- **Acquisto.** Il client manda personaggio, voce e quantità, **mai il prezzo**. Il server paga e consegna nello stesso passo.
- **Scambio fra giocatori.** Gli oggetti offerti restano nell'inventario di chi li offre: la finestra mostra solo quali caselle ha scelto. Quando
  tutti e due confermano, il server ricontrolla che caselle, quantità e saldo siano ancora quelli e scambia. Ogni modifica toglie le
  conferme. Così chi si disconnette non ha nulla da riavere e nulla da perdere.
- **Morte.** Cade a terra una borsa con il 10% del saldo. Con `keepInventory` non cade nulla. `deathLoss` a 0 lo spegne. Chi viene
  arrestato non la perde.

**Dove si vede il saldo.** Un riquadro accanto ai TP nella schermata K, e la Panoramica. Non nella targa durante il gioco: l'HUD costa già
0,167 ms sui 0,2 permessi.

## Fase 7: fazioni e ranghi

```java
// crazypiece.faction
public enum Faction { PIRATES, MARINES, REVOLUTIONARIES, BOUNTY_HUNTERS, CELESTIAL_DRAGONS }   // nessuna = civile
/** Un gradino. seats vale 0 se non c'è limite. */
public record Rank(Faction faction, String name, long needed, int minLevel, int seats, boolean trial) {}
public record Membership(Optional<Faction> faction, String rank, long merit, long joinedAt, long paidOn, Optional<Progress> assignment) {}
/** Ciò che gli altri vedono, mob compresi. Un rivoluzionario nascosto ha il volto di un civile. */
public record PublicFace(Optional<Faction> faction, String rank, long bounty) {}
public enum Stance { ALLY, NEUTRAL, ENEMY }
```

`needed` si misura in modo diverso, e questa è la differenza fra le fazioni:

| Fazione | Che cosa si conta | Chi lo possiede |
| --- | --- | --- |
| Pirati | la taglia | `WantedList` |
| Marines | merito: ricercati presi, incarichi | `Membership.merit` |
| Rivoluzionari | merito: missioni riuscite **senza testimoni** | `Membership.merit` |
| Bounty hunters | Belly riscossi in tutto | `Membership.merit`, che sale con ogni riscossione |
| Draghi Celesti | tributi versati alla Terra Santa, in Belly | `Membership.merit` |

### Ranghi

I ranghi stanno in una tabella nel codice, perché nomi e ordine sono regole della mod. Soglie e livelli si cambiano dalla configurazione.

| Fazione | Rango: soglia, livello minimo |
| --- | --- |
| Pirati | Novellino: bandiera · Ricercato: prima taglia · Supernova: 100 milioni, 25 · Comandante di flotta: 500 milioni, 35, prova · Imperatore: 1 miliardo, 45, prova, **4 posti** · Re dei Pirati: 1 posto, chiuso |
| Marines | Recluta: 0 · Marinaio: 20 · Sottufficiale: 60 · Guardiamarina: 150, 10 · Tenente: 300, 15 · Capitano: 600, 20 · Commodoro: 1.000, 25 · Contrammiraglio: 1.600, 30 · Viceammiraglio: 2.500, 35, prova · Ammiraglio: 4.000, 45, prova, **3 posti** · Grand'ammiraglio: 6.000, 50, prova, **1 posto** |
| Rivoluzionari | Simpatizzante: 0 · Soldato: 30 · Ufficiale: 300, 15 · Vicecomandante: 1.000, 25 · Comandante d'armata: 2.500, 35, prova, **5 posti** · Capo di stato maggiore: 5.000, 45, prova, **1 posto** · Comandante supremo: 1 posto, chiuso |
| Bounty hunters | Novizio: prima riscossione · Esperto: 10 milioni, 15 · Rinomato: 100 milioni e un ricercato da 50, 30 · Leggendario: 1 miliardo, 45 |
| Draghi Celesti | Nobile Mondiale: estrazione, **3 posti** · Cavaliere di Dio: 50 milioni, 35, prova · Comandante dei Cavalieri: 200 milioni, 45, prova, **1 posto** · Astro di Saggezza: 500 milioni, 50, prova, **5 posti** |

- **Chiuso** vuol dire che la pagina lo mostra con il lucchetto e il motivo. Il Re dei Pirati chiede l'ultima isola e il posto di Dragon è di Dragon:
  tutti e due arrivano con la fase 10.
- **Vicecomandante** è un'aggiunta alla roadmap: nella fonte ogni comandante d'armata ha un vice.
- I comandanti d'armata sono cinque nella fonte. La roadmap diceva uno per mare.

### Entrare, salire, uscire

- **Entrare.** Parlando con un reclutatore. Per i pirati si porta uno stendardo, che diventa la bandiera della ciurma. La Marina rifiuta chi ha una
  taglia. I cacciatori vogliono una prima riscossione, fatta da civile. Il contatto dei rivoluzionari sembra un mercante qualunque, e si rivela a chi compra il giornale tre volte: scelta della mod.
- **Salire.** Le promozioni con una prova si chiedono; le altre arrivano da sole appena soglia e livello bastano.
- **Prova.** Un `Assignment` con un solo tentativo al giorno.
- **Uscire.** Si perdono rango, merito e posto. Chi lascia la Marina riceve una taglia da disertore: 1 milione per ogni grado. Si può
  cambiare fazione una volta ogni sette giorni di gioco.

```java
/** Un incarico, in data/<namespace>/assignment/<nome>.json. La fase 3 userà la stessa forma per le prove dei maestri. */
public record Assignment(Optional<Faction> faction, String minRank, int minLevel, Goal goal, boolean unseen, long merit, long belly) {}
public sealed interface Goal {
    record Defeat(HolderSet<EntityType<?>> who, int count) implements Goal {}
    record Deliver(Ingredient what, int count) implements Goal {}
}
```

### Posti limitati

1. **Posto libero:** si supera la prova e lo si prende. Finché la fase 10 non porta i personaggi del manga, "libero" vuol dire che lo tiene nessuno.
2. **Posto occupato:** si sfida il titolare dalla pagina Rango. Se accetta, chi dei due viene sconfitto dall'altro entro dieci minuti lo perde o
   non lo prende. Tre rifiuti in sette giorni reali valgono come una sconfitta.
3. **Assenza:** dopo 14 giorni reali senza entrare il posto torna libero. Il controllo si fa quando qualcuno chiede il posto, non a ogni tick.

Le modifiche a `Seats` passano da un metodo solo, che rifiuta un posto già preso: due richieste nello stesso tick non possono vincere entrambe.

### Draghi Celesti

Ci si iscrive e ci si ritira dalla pagina Rango. Se un posto è libero, si estrae una volta per giorno di gioco **solo fra gli iscritti
presenti**. Il vincitore riceve una domanda e ha un minuto per accettare; altrimenti si estrae di nuovo il giorno dopo. Entrare fa perdere
la fazione di prima, e la domanda lo dice. Un ricercato non può essere estratto.

**Vantaggi, mai di forza:** 1 milione di Belly al giorno, due marine di scorta che si chiamano da qui. Chi li colpisce subisce la
risposta della Marina: qui è una pattuglia guidata da un ufficiale, più una taglia. **L'ammiraglio del capitolo 502 arriva con la fase 10.**

### Relazioni

Una tabella sola in `Relations`, letta da mob, mercanti e uffici. Guarda il volto pubblico, quindi un rivoluzionario nascosto passa.

| | Civile | Pirati | Marines | Rivoluz. | Cacciatori | Draghi |
| --- | --- | --- | --- | --- | --- | --- |
| **Civile** | neutrale | neutrale | neutrale | neutrale | neutrale | neutrale |
| **Pirati** | | neutrale | nemica | neutrale | nemica | nemica |
| **Marines** | | | alleata | nemica | neutrale | alleata |
| **Rivoluz.** | | | | alleata | neutrale | nemica |
| **Cacciatori** | | | | | neutrale | neutrale |
| **Draghi** | | | | | | alleata |

- Un ricercato è nemico della Marina e dei cacciatori, qualunque sia la sua fazione.
- La ciurma e l'alleanza valgono più della tabella: fra pirati della stessa ciurma non ci si ferisce, se il capitano non lo permette.
- **Mercanti:** a un ricercato sopra i 50 milioni chiedono il 25% in più. Gli uffici della Marina non servono i nemici.

### Combattenti e pattuglie

`Fighter` è la classe dei mob con una fazione: `marine_soldier`, `marine_officer`, `pirate`. Hanno corpo da giocatore, spada o fucile, e attaccano
chi per `Relations` è nemico. Alcuni pirati nascono ricercati, con una taglia da 50.000 a 500.000 Belly: così un cacciatore gioca anche da solo.

Uno `CustomSpawner` manda circa ogni dieci minuti di gioco una pattuglia di 3-5 vicino a un giocatore, su terreno aperto e mai entro 24 blocchi
da lui. Il massimo è otto combattenti per giocatore. Stili e Haki veri arrivano con la fase 10: qui non usano mosse.

### Ciurme

`Crew`: nome, bandiera (lo stendardo), capitano, membri con un ruolo a testo libero. Si invita e si accetta dalla pagina Rango; massimo dieci. Se
il capitano esce, passa al membro da più tempo; se resta vuota, sparisce. Solo i pirati ne hanno una.

## Fase 8: taglie

```java
// crazypiece.bounty
/** @param amount quanto è ricercato. Non scende mai.  @param paid quanto di quella cifra è già stato pagato a qualcuno */
public record Wanted(UUID who, GameProfile profile, String epithet, long amount, long paid, Issuer issuer) {
    public long owed() { return amount - paid; }
}
public enum Issuer { WORLD_GOVERNMENT, CROSS_GUILD }
/** Una consegna riuscita, ancora da pagare. Il numero è unico nel mondo e non si riusa. */
public record Claim(long number, UUID hunter, long amount, Issuer issuer) {}
```

### Che cosa la fa salire

| Impresa | Aumento | Vale per |
| --- | --- | --- |
| Sconfiggere un marine del gioco | 20.000 per ogni XP che vale: 200.000 un soldato, 800.000 un ufficiale | tutti |
| Sconfiggere un giocatore marine | 1 milione per ogni suo grado | tutti |
| Sconfiggere un ricercato | un decimo della sua taglia | pirati |
| Colpire un Drago Celeste | 50 milioni, una volta per giorno di gioco | tutti |
| Lasciare la Marina | 1 milione per ogni grado | disertori |
| Farsi scoprire da rivoluzionario | 5 milioni, e il volto pubblico cambia | rivoluzionari |

- Il primo manifesto esce quando la somma arriva a **1 milione**. Prima la minaccia si accumula in silenzio.
- **Testimoni.** Conta solo un'impresa vista da un abitante, un marine o un giocatore che non sia della tua ciurma, entro 32 blocchi e senza muri in
  mezzo. La vittima non è un testimone. Se tutti i testimoni sono sconfitti entro dieci secondi, l'impresa non è mai avvenuta.
- Marines e Draghi Celesti non ne ricevono dal Governo.
- **Rivoluzionario scoperto:** succede quando un'impresa contro il Governo ha un testimone. Resta scoperto finché non cambia fazione.

### Chi riscuote

| Chi sconfigge un ricercato | Che cosa ottiene |
| --- | --- |
| Civile senza taglia, bounty hunter | Belly, all'ufficio della Marina |
| Marine | merito: 1 punto ogni 100.000 Belly da pagare. Niente Belly della taglia, ha lo stipendio |
| Pirata | sale la sua taglia |
| Rivoluzionario | nulla |

Se hanno partecipato in più, la cifra si divide secondo il danno, come gli XP. Anche le parti di chi non riceve Belly contano come pagate.

**Vivo o morto.** Chi tiene le **manette** nell'altra mano e dà il colpo finale non uccide: arresta. Il ricercato non muore, non perde oggetti né
Belly, e ricompare al suo punto di rinascita con mezzo cuore. Vivo vale il 100%, morto il 70%. Tenere le manette costa lo scudo. Un pirata del
gioco arrestato sparisce. L'arresto annulla `LivingDeathEvent` **dopo** il cuore di Goro Goro, che lavora a priorità alta, e chiama `Defeats` da sé,
perché chi ascolta la morte a priorità bassa non la vede più.

Non c'è prigione: togliere il gioco a qualcuno per punizione non diverte nessuno. Le manette sono di ferro normale; quelle di agalmatolite sono
della fase 9.

### Contro gli abusi

**Ogni Belly di taglia si paga una volta sola.** Chi viene preso resta famoso, ma l'ufficio paga solo `amount - paid`, cioè quanto è cresciuta dall'ultima
volta. Due amici che si sconfiggono a ripetizione prendono la cifra una volta e poi zero. Non servono attese né liste di coppie sospette.

- Consegnare da morto paga il 70% ma segna pagato il 100%: il resto è perso.
- Lo stesso giocatore sconfitto fa salire la taglia di chi lo batte una volta per giorno di gioco.
- I mob contano per la taglia fino a 20 per giorno di gioco, e un quarto se vengono da un generatore.
- La somma pagata nel mondo non può superare la somma delle taglie. È la regola che la prova del passo 14 controlla.

### Giornale e manifesto

- **Notizia.** Quando una taglia nasce o sale di almeno il 10%, tutti ricevono un avviso in alto, con un messaggio `NewsFlash`. Gli avvisi già
  esistenti continuano a non usare messaggi.
- **Giornale.** Un oggetto da 100 Belly dal mercante: apre le ultime dieci notizie del mondo al momento dell'acquisto.
- **Manifesto.** Oggetto e blocco da appendere al muro, di carta. Mostra volto, nome, epiteto e cifra **del giorno in cui è stato stampato**: quelli
  vecchi restano vecchi. L'ufficio lo dà gratis per chi si sceglie nell'elenco dei ricercati.
- **Volto.** È la faccia della skin, quadrata, presa da `profile`. Il mondo salva il profilo, così funziona anche per chi è uscito.
- **Epiteto.** Lo scrive il giocatore, 24 caratteri al massimo, quando la taglia nasce o sale. Passa dal filtro di Minecraft. Un operatore può cambiarlo.

### Conseguenze

| Taglia | Che cosa succede |
| --- | --- |
| da 1 milione | la Marina attacca a vista |
| da 10 milioni | nelle pattuglie c'è un ufficiale |
| da 50 milioni | arrivano cacciatori; i mercanti chiedono di più |
| da 100 milioni | pattuglie doppie; gli abitanti di un villaggio corrono in casa |

### Cross Guild

Mette taglie sui marine a partire da Capitano. Le cifre note vengono dalle fonti in fondo, senza capitolo; le altre le ho scelte in mezzo.

| Grado | Taglia | Origine |
| --- | --- | --- |
| Capitano | 5 stelle, 500 milioni | Koby |
| Commodoro, Contrammiraglio | 7 e 9 stelle | scelta della mod |
| Viceammiraglio | 1 corona | scelta della mod: le 3 corone di Garp sono sue |
| Ammiraglio | 3 corone, 3 miliardi | fonte |
| Grand'ammiraglio | 5 corone, 5 miliardi | Sakazuki |

Il manifesto mostra stelle e corone. Riscuotono solo i pirati, dal contatto della Cross Guild, e ricevono **un centesimo**: 5 milioni per un Capitano. Con
la cifra intera un solo marine varrebbe cinque frutti. La quota è `crossGuildShare`. Anche qui si paga una volta sola per ogni
grado raggiunto.

## Che cosa è cambiato scrivendo il codice

- **Stipendio dei marine** nel passo 7, insieme agli incarichi: 10.000 Belly al giorno per ogni grado, configurabile. I giorni saltati non si sommano.
- **Prove per i ranghi alti.** Chi muore o viene arrestato durante la prova la perde. Si riprova il giorno dopo.
- **Ranghi a posti limitati.** Chi tiene il posto sta scritto solo in `faction/Seats`, mai nel dato del giocatore: così due elenchi non possono dirsi il
  contrario. Il vero rango si chiede a `Membership.rankOf`. Re dei Pirati e Comandante supremo restano chiusi fino alla fase 10.
- **Draghi Celesti.** Non hanno incarichi. Un marine estratto non prende la taglia da disertore. Chi perde il posto torna civile quando rientra.
- **Combattenti.** Usano spada o fucile, senza stili né Haki: quelli arrivano con la fase 10. Il proiettile è un oggetto che vola, quindi si schiva e si para.
- **Cross Guild.** Nel manga si vedono poche cifre. I valori dei gradi fra Capitano e Grandammiraglio sono scelte della mod.
- **Ufficio della Marina.** Non serve chi è ricercato o suo nemico: niente riscossioni e niente manifesti. Il manifesto lo può chiedere un altro.
- **Peso misurato.** Venti combattenti in vista: p95 di 3,1 ms, contro 4,2 e 2,8 di venti zombi prima e dopo.
- **Nomi delle classi.** Lo scambio è `money/Exchange` e `ExchangeScreen`: `Trade` è l'acquisto dal mercante.
- **Manette** in vendita dal mercante a 10.000 Belly. Nell'altra mano non si consumano.
- **Nome sul manifesto.** L'epiteto ha una riga sua, sopra il nome.

## Configurazione e comandi

`WorldConfig`, un secondo file `crazypiece-world.toml`. Lo stesso mod non può registrare due file `SERVER` con il nome predefinito: si passa il nome.

`/crazypiece` riceve, tutti per operatori:

| Comando | Che cosa fa |
| --- | --- |
| `soldi [chi [cifra]]` | legge o imposta il saldo |
| `fazione [chi [nome\|nessuna]]` | legge o imposta la fazione |
| `rango [chi [nome]]` | legge o imposta il rango, posti compresi |
| `merito [chi [numero]]` | legge o imposta il merito |
| `taglia [chi [cifra]]` | legge o imposta la taglia; `taglia <chi> epiteto <testo>` |
| `estrai` | fa subito l'estrazione |
| `personaggio <lavoro>` | mette un personaggio dove ti trovi |
| `pattuglia <fazione>` | la fa arrivare subito |

## Ordine di lavoro

Un passo alla volta. Ogni passo compila, ha la sua prova verde e lascia verdi `runCheck` e `runCheckLevels`. ★ segna la strada più corta verso la
"Prima versione giocabile" della roadmap: chi vuole vedere presto il giro intero fa prima quelli, nello stesso ordine.

| # | Passo | Dipende da |
| --- | --- | --- |
| 0 ★ | Punto di partenza | |
| 1 ★ | `Defeats` e `WorldData` | 0 |
| 2 ★ | Saldo, comando, riquadro nella schermata K | 1 |
| 3 | Contanti, borsa, morte | 2 |
| 4 ★ | Personaggi e negozio | 2 |
| 5 | Guadagni e scambio fra giocatori | 3, 4 |
| 6 ★ | Fazione, volto pubblico, sezione Fazione | 1, 4 |
| 7 ★ | Merito, promozioni, incarichi | 6 |
| 8 | Posti limitati e sfide | 7 |
| 9 | Combattenti, relazioni, pattuglie | 6 |
| 10 | Ciurme | 6 |
| 11 | Draghi Celesti | 8, 9 |
| 12 ★ | Taglia e imprese | 1, 7 |
| 13 ★ | Notizia e manifesto | 12 |
| 14 ★ | Riscossione, manette | 4, 7, 12 |
| 15 | Conseguenze | 9, 12 |
| 16 | Cross Guild | 8, 14 |
| 17 | Giro intero e due giocatori veri | tutti |

Il lavoro si può fermare dopo il 5, dopo l'11 o dopo i passi ★: in quei punti la mod è completa e si gioca.
I ranghi dei pirati dal secondo in su si accendono al passo 12, perché si misurano in taglia. L'ingresso dei cacciatori e il merito dei marine per i ricercati, al 14: prima si provano con i comandi.

### 0. Punto di partenza ★

- [x] Rileggere `build.gradle`, `Checks.java`, `Section.java` e `CrazyPiece.java`: altre sessioni li modificano.
- [x] `runCheck`, `runCheckLevels`, `runCheckHaki` e `runCheckGui` verdi **prima** di toccare il codice. Un rosso già presente va scritto qui.
      Nessun rosso vero: l'HUD superava 0,2 ms solo perché altri giochi erano aperti. Da solo misura 0,194 ms.
- [x] Cercare un modo di provare con due client e **senza** un terzo programma: il limite è di due istanze. Provare "Apri in LAN" da `runClient` e
      l'ingresso di `runClient2`. Funziona con `gradlew runClient -Pporta=25599` e poi
      `gradlew runClient2 -PdevServer=localhost:25599`: il gioco di sviluppo accetta un client senza account.

### 1. `Defeats` e `WorldData` ★

- **File:** nuovi `combat/Defeats`, `combat/Defeat`, `data/WorldData`; modificati `level/Kills`, `CrazyPiece`.
- [x] `Kills` ascolta `Defeats` e non registra più eventi suoi.
- [x] Prova: `runCheckLevels` verde **senza toccare le sue prove**. È questa che dimostra che gli XP non sono cambiati.
- [x] Prova nuova in `runCheckLevels`: un giocatore sconfitto da due avversari dà quote giuste e zero XP; un dato del mondo resta dopo il riavvio.

### 2. Saldo ★

- **File:** nuovi `money/Wallet`, `money/Belly` (formato della cifra), `WorldConfig`; modificati `CrazyPiece`, `PlayerScreen`, `OverviewPage`, `lang`.
- [x] Nuova prova `runCheckMoney`, chiave `money`: voce in `build.gradle`, caso in `Checks`, mondo `Prova` copiato nella sua cartella.
- [x] Il saldo passa 5 miliardi, resta dopo morte e riavvio, rifiuta di scendere sotto zero e non supera `Long.MAX_VALUE`.
- [x] Il client di un altro giocatore non riceve il saldo.
- [x] Foto del riquadro alle tre misure con `runCheckGui`, in italiano e in inglese, con una cifra da dieci miliardi.

### 3. Contanti

- **File:** nuovi `money/Cash` (oggetti), `money/PouchItem`; modelli, icone, `lang`.
- [x] Mille depositi e ritiri a caso, con inventario pieno e vuoto: la somma di saldo, inventario e oggetti a terra non cambia mai.
- [x] Pacchetti con taglio inesistente, quantità negativa o enorme: nessun effetto.
- [x] Morte con e senza `keepInventory`: borsa più saldo fanno la cifra di prima.

### 4. Personaggi e negozio ★

- **File:** nuovi `people/Resident`, `people/Job`, `people/VillagePeople` (lo spawner), `money/Shop`, `client/screen/ResidentScreen`,
  `client/people/ResidentRenderer`; `data/crazypiece/shop/*.json`.
- [x] Un acquisto toglie il prezzo e consegna. Senza soldi, da 7 blocchi, o con un personaggio di altro lavoro: nulla.
- [x] Un listino che compra a più di quanto vende viene scartato, e il log dice quale voce.
- [x] Un villaggio riceve i suoi personaggi una volta sola, anche dopo il riavvio.
- [x] Il frutto del giorno costa 100 milioni e resta uno.
- [x] Foto del negozio alle tre misure.

### 5. Guadagni e scambio

- **File:** nuovi `money/Earnings`, `money/TreasureModifier`, `money/Trade`, `client/screen/TradeScreen`; tag `carries_belly`.
- [x] Un evocatore paga 3.000 divisi per danno; uno zombi zero; da un generatore un quarto.
- [x] Scambio: conferma, poi cambio di casella; oggetto gettato dopo la conferma; saldo speso dopo la conferma; uscita di uno dei due in ogni
      stato. La somma di Belly e oggetti dei due resta uguale ogni volta.

**Qui la fase 6 è finita.** Spuntare nella roadmap, tranne navi e allenamento.

### 6. Fazione e volto pubblico ★

- **File:** nuovi `faction/Faction`, `Rank`, `Membership`, `PublicFace`, `Factions` (eventi e comandi), `client/screen/RankPage`; modificati `Section`,
  `Checks.openTab` (elenca le sezioni a mano: aggiungere `section.faction`), icone in `GuiIcons`.
- [x] Nuova prova `runCheckFactions`, chiave `factions`.
- [x] Si entra parlando, si esce perdendo rango e merito, tutto resta dopo morte e riavvio.
- [x] Un rivoluzionario nascosto risulta civile **nel client dell'altro**, non solo sullo schermo: si controlla il dato ricevuto.
- [x] Il rango compare accanto al nome. Guida resta ultima. Foto alle tre misure: nella disposizione compatta quattro linguette arrivano a
      410 unità su 427, quindi ci stanno appena. Se c'è già anche Abilità (fase 3) sono cinque: solo quella aperta tiene il nome, come dice `gui/GUI.md`.

### 7. Merito e incarichi ★

- **File:** nuovi `faction/Assignment`, `faction/Goal`, `faction/Promotions`, `combat/Witnesses` (chi ha visto, usato anche dalle taglie); `data/crazypiece/assignment/*.json`, almeno tre per fazione.
- [x] La promozione arriva alla soglia giusta e mai sotto il livello minimo.
- [x] Un incarico `unseen` visto da un testimone fallisce. Uno a metà continua dopo il riavvio.
- [x] Il pulsante bloccato dice che cosa manca.

### 8. Posti limitati

- **File:** nuovi `faction/Seats`, `faction/Challenge`.
- [x] Due richieste nello stesso tick per l'ultimo posto: una vince, l'altra no.
- [x] Sfida vinta, persa, rifiutata tre volte, scaduta. Un titolare assente da 14 giorni lo perde. La data si passa da fuori, così la prova non aspetta.
- [x] Un posto tolto si vede anche nel volto pubblico.

### 9. Combattenti e relazioni

- **File:** nuovi `people/Fighter`, `people/Patrols`, `faction/Relations`, `client/people/FighterRenderer`; skin disegnate da zero; `xp.json`, 10 un soldato o un pirata, 40 un ufficiale.
- [x] Tutte e 21 le coppie della tabella, lette nei due versi.
- [x] Un marine attacca un pirata, ignora un civile e un rivoluzionario nascosto, lo attacca appena scoperto.
- [x] La pattuglia non nasce a meno di 24 blocchi, né oltre gli otto combattenti.
- [x] Peso: venti combattenti in vista contro venti zombi, con `runCheckLoad` da solo. Il `p95` non supera quello degli zombi di oltre 1 ms.

### 10. Ciurme

- **File:** nuovi `faction/Crew`, `faction/Crews`.
- [x] Invito, uscita, passaggio del capitano, ciurma vuota che sparisce, undicesimo membro rifiutato.
- [x] Fra compagni non ci si ferisce, neanche con le mosse dei frutti. Tutti i danni passano da `LivingIncomingDamageEvent`: si ferma lì, in un punto solo.

### 11. Draghi Celesti

- **File:** nuovo `faction/Lottery`; pagina Rango.
- [x] Chi non si è iscritto non esce mai, in mille estrazioni. Chi si ritira nemmeno, né chi è ricercato o assente.
- [x] Domanda rifiutata o scaduta: resta tutto com'era.
- [x] Colpirne uno fa arrivare la pattuglia e la scorta lo difende. La taglia per chi lo colpisce si aggiunge al passo 12.

**Qui la fase 7 è finita**, tranne i posti chiusi, i titolari del manga e l'ammiraglio, che sono della fase 10.

### 12. Taglia e imprese ★

- **File:** nuovi `bounty/Wanted`, `WantedList`, `Deed`, `client/screen/BountyPage`. `Witnesses` c'è dal passo 7.
- [x] Nuova prova `runCheckBounty`, chiave `bounty`.
- [x] Impresa vista: sale. Dietro un muro o a 33 blocchi: no. "Vista solo da un compagno" si prova al passo 10, quando ci sono le ciurme. Testimone sconfitto dopo 5 secondi: no; dopo 15: sì.
- [x] Lo stesso giocatore battuto due volte nello stesso giorno conta una volta. Il ventunesimo mob non conta.
- [x] La taglia passa i 2,1 miliardi e si legge anche con il ricercato uscito dal gioco.
- [x] A 100 milioni e livello 25 il pirata diventa Supernova.

### 13. Notizia e manifesto ★

- **File:** nuovi `bounty/NewsFlash`, `bounty/News`, `bounty/PosterBlock`, `PosterBlockEntity`, `client/bounty/PosterRenderer`; modificato `Notices`.
- [x] Il manifesto appeso tiene cifra e volto dopo il riavvio e dopo che la taglia è salita.
- [x] Rotto, ridà lo stesso manifesto. Senza rete mostra il volto predefinito e non blocca il gioco. Provato con un nome senza account, non staccando la rete.
- [x] Foto da 2 e da 8 blocchi, di giorno e di notte: la cifra si legge da 2.
- [x] Peso: cinquanta manifesti in vista aggiungono meno di 1 ms al `p95`.
- [x] HUD ancora sotto 0,2 ms in `runCheckGui`.

### 14. Riscossione ★

- **File:** nuovi `bounty/Claim`, `bounty/Arrest`, oggetto `handcuffs`; modificati `Wallet`, `Resident`.
- [x] Morto 70%, vivo 100%, diviso fra due cacciatori. Il cuore di Goro Goro riparte prima dell'arresto.
- [x] Preso due volte di seguito: la seconda paga zero. Salita di 5 milioni e ripreso: paga 5 milioni.
- [x] **Interruzione.** Copiare i file del mondo subito dopo il pagamento, senza altri salvataggi, e ripartire da lì: la taglia risulta già pagata e
      `collect` rifiuta lo stesso numero. Poi mondo nuovo e giocatore vecchio: si può ancora riscuotere, una volta.
- [x] Il tempo di `flush` con mille ricercati: sotto 50 ms, cioè un tick.
- [x] Cento sconfitte a caso fra tre giocatori: i Belly creati non superano mai la somma delle taglie.
- [x] Pirata e marine non ricevono Belly.

Perché il secondo caso funzioni, una `Claim` pagata **non si cancella subito**. Si toglie al successivo ingresso del cacciatore, se il suo `Wallet`
salvato contiene già il numero. I numeri nel `Wallet` restano: sono otto byte l'uno.

### 15. Conseguenze

- [x] Ogni soglia della tabella: composizione della pattuglia, prezzo del mercante, abitanti che scappano. Un civile non ne sente nessuna.

### 16. Cross Guild

- [x] Un Capitano appena promosso riceve 5 stelle. Un pirata riscuote 5 milioni, un cacciatore nulla. Alla promozione dopo si paga solo la differenza.

### 17. Giro intero

- [x] Una prova sola dall'inizio: il pirata alza la bandiera, sconfigge marine davanti a un abitante, esce il manifesto; il rivale lo arresta con le
      manette, riscuote e compra un oggetto.
- [x] Lo stesso con **due client veri**, compresi scambio, disconnessione a metà, volto pubblico e nome sopra la testa. Un giocatore finto non è
      nell'elenco dei giocatori del server, quindi le prove automatiche non coprono questa parte.
- [ ] Tutte le prove `runCheck*` verdi, due alla volta al massimo; `runCheckGui` e `runCheckLoad` da sole. **Manca** `runCheckKiro`: la riga
      "a blast lifts her when light" è rossa nel giro intero anche senza queste fasi. I frutti dell'ondata 3 li prova chi li scrive.
- [x] `README.md`, `gui/GUI.md` e `ROADMAP.md` aggiornati, `NETWORK_VERSION` aumentata.

## Alternative scartate

| Domanda | Scartata | Perché |
| --- | --- | --- |
| Dove sta il saldo | in un file del mondo, come una banca | ogni acquisto toccherebbe due file: lì il denaro si può duplicare |
| Come si prova una sconfitta | un oggetto da portare all'ufficio | un oggetto si duplica in creativa, si perde e si ruba. Il numero nel mondo no |
| Fermare gli amici che si alternano | un'attesa fra due stessi giocatori | si aggira con un terzo amico. Pagare una volta sola non si aggira |
| Finestra di scambio | caselle vere dove posare gli oggetti | vanno ridati a chi si disconnette: è il punto classico delle duplicazioni |
| Un'entità per ogni mestiere | mercante, ufficiale e reclutatore separati | cambia solo che cosa apre il clic |

## Rischi

| Rischio | Risposta |
| --- | --- |
| Un'altra sessione costruisce il primo maestro nello stesso momento | `people` è di chi comincia prima. Controllare al passo 0 |
| `Fighter` e personaggi sembrano mob di Minecraft con un'altra skin | nella prima versione va bene. Le foto si guardano comunque |
| Il giocatore più forte tiene un posto per sempre | sfide che non si possono rifiutare all'infinito e assenza di 14 giorni |
| Da soli, posti e taglie servono a poco | pirati ricercati del gioco e incarichi: ogni fazione tranne i Draghi si gioca senza altri |
| Prezzi sbagliati | tutto in configurazione e listini. Vanno provati giocando: queste cifre sono stime |
| Epiteti offensivi | filtro di Minecraft, 24 caratteri, comando per cambiarli |

## Decisioni di federico

Confermate tutte il 22 dicembre 2026. Il progetto le segue già.

| # | Deciso | Alternativa scartata |
| --- | --- | --- |
| 1 | Chi viene preso **resta ricercato**, e si paga solo ciò che è cresciuto dopo | la taglia torna a zero: più vicino a un arresto vero, ma un solo scontro perso cancella rango e fama |
| 2 | Alla morte cade il 10% dei Belly | 0, nessuna perdita |
| 3 | Con le manette il ricercato non muore e non perde nulla. **Niente prigione** | prigione di qualche minuto, con la fase 10 |
| 4 | Un marine che prende un ricercato riceve merito, non Belly | anche una parte della taglia |
| 5 | La Cross Guild paga un centesimo della cifra scritta | la cifra intera, con frutti molto più cari |
| 6 | L'epiteto lo scrive il giocatore | lo sceglie un operatore, come fa il Governo nel manga |
| 7 | Il frutto del mercante costa 100 milioni | nessun frutto in vendita fino alla fase 9 |

## Restano da verificare

- Il capitolo del 30% in meno per un morto, e se vale sempre: la fonte dice "fino al".
- I capitoli di stelle e corone, dei titoli rivoluzionari e della moneta.
- Se nel manga marines e pirati possono riscuotere una taglia: non l'ho trovato, quindi la tabella "Chi riscuote" è una scelta della mod.
- La differenza fra Comandante e Comandante supremo dei Cavalieri di Dio: le fonti usano nomi diversi per Garling e Shamrock.

## Fonti

- Capitoli [19](https://daddyjim.com/one-piece/manga-chapter/Chapter-19), [96](https://daddyjim.com/one-piece/manga-chapter/Chapter-96),
  [498](https://daddyjim.com/one-piece/manga-chapter/Chapter-498), [502](https://daddyjim.com/one-piece/manga-chapter/Chapter-502),
  [1058](https://daddyjim.com/one-piece/manga-chapter/Chapter-1058); [Armata Rivoluzionaria](https://daddyjim.com/one-piece/group/Revolutionary-Army)
- Gradi della Marina: [Beebom](https://beebom.com/one-piece-marine-ranking-system-explained). La pagina si contraddice sul numero dei gradi.
- Cavalieri di Dio: [Beebom](https://beebom.com/one-piece-gods-knights-and-its-members-explained/amp/),
  [Sportskeeda sul 1086](https://sportskeeda.com/anime/one-piece-chapter-1086-as-holy-knights-leader-garling-figarland-shanks-teased-celestial-dragon),
  [sul 1137](https://sportskeeda.com/anime/one-piece-chapter-1137-holy-knights-leader-figarland-shamrock-introduced-romance-dawn-trio-learns-king-harald)
- Moneta e prezzi: [ONE Esports](https://www.oneesports.gg/anime/how-much-is-a-one-piece-berry/)
- Solo dalla sintesi della ricerca: [Bounties](https://onepiece.fandom.com/wiki/Bounties) per il 30%; per la Cross Guild
  [Sportskeeda](https://sportskeeda.com/anime/oda-s-latest-one-piece-interview-finally-explains-cross-guild-bounty-system) e
  [GamePro](https://www.gamepro.de/artikel/one-piece-cross-guild-kopfgelder-fuer-marine,3422229.html); per Shanks
  [ScreenRant](https://screenrant.com/one-piece-1053-most-wanted-pirate-shanks-luffy/)
