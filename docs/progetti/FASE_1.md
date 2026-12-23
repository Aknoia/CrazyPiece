# Fase 1: architettura della base comune

Progetto per la fase 1 di `ROADMAP.md`, **realizzato il 22 dicembre 2026** e provato in un mondo singolo con
`gradlew runCheck`. Restano da provare un server dedicato e due giocatori insieme. "Oggi" qui sotto indica il codice di prima.

**In breve.** Ogni sistema (frutto, Haki, stili) dice quali mosse dà e quando sono spente. L'elenco del giocatore si
calcola da lì e non si salva mai. Così un frutto tolto porta via le sue mosse senza che nessuno debba ricordarsene.

## Come funziona oggi

```text
tasto R -> MoveKey(posizione) -> DevilFruit.moves()[posizione] -> MoveUse -> mossa -> Fx + danno
                                                                     └─> MoveCooldown(posizione) -> ClientMoves -> schermo
```

| Che cosa blocca la fase 1 | Dove |
| --- | --- |
| Le mosse possibili sono solo quelle del frutto | `MoveUse.canUse`, `MoveKey.handle`, `ClientMoves.all` |
| L'acqua ferma ogni mossa | `MoveUse.canUse` |
| Una mossa si riconosce dalla **posizione** nell'elenco del frutto, che cambierà appena ci sono più origini | `MoveKey`, `MoveCooldown`, `ClientMoves` |
| Solo un `ServerPlayer` può lanciare | `Move`, `MeraMoves`, `MeraFire`, `FireShot`, `Fx.hold` |
| `FireBody` annulla i proiettili **prima** che esista un danno: una freccia con Haki non arriverebbe mai | `FireBody.register` |

Difetti già presenti che questo progetto risolve:

- **Uscire e rientrare azzera le ricariche**, anche i 30 secondi di Entei: `MoveUse` le dimentica all'uscita.
- **Cambiando frutto** le ricariche mostrate finirebbero sulle mosse sbagliate, perché sono legate alla posizione.

## Le due forme confrontate

|  | A. Elenco calcolato (scelta) | B. Elenco salvato |
| --- | --- | --- |
| Idea | Ogni sistema risponde "queste sono le mie mosse" | Il giocatore ha un insieme di mosse, e i sistemi ci scrivono dentro |
| Chi possiede il dato | Solo il sistema: il frutto, il nodo, l'Haki | Due posti: il sistema e l'insieme |
| Void Fruit, azzeramento dell'albero | Nessun lavoro in più | Ognuno deve togliere le mosse giuste |
| Perché una mossa è spenta | Lo sa l'origine | L'insieme non sa da dove viene la mossa |
| Costo | Unisce poche liste a ogni richiesta | Lettura diretta |
| Rischio | Le origini devono rispondere allo stesso modo su server e client | Mosse rimaste dopo aver perso il potere |

Vince A: ogni dato ha un solo padrone. Il costo è trascurabile con qualche decina di mosse.

## Pezzi e responsabilità

```text
crazypiece.move      Move, MoveSource, Moves, MoveUse, Cooldowns, QuickSlots, MoveKey, SetQuickSlot
crazypiece.combat    HitTrait
crazypiece.data      SavedData
crazypiece.fruit     DevilFruit (è un'origine), Sea, mera/...
```

`move` non conosce `fruit`: è `fruit` che si presenta a `move`.

### Origini delle mosse

```java
/** Un sistema che dà mosse. Risponde uguale su server e client: usa solo dati sincronizzati. */
public interface MoveSource {
    List<Move> movesOf(LivingEntity owner);
    default boolean isBlocked(LivingEntity owner) { return false; }
}

public final class Moves {
    public static void addSource(MoveSource source);              // una riga per sistema, all'avvio
    public static List<Move> of(LivingEntity owner);
    public static Optional<Move> find(LivingEntity owner, String name);
    static boolean canUse(LivingEntity owner, Move move);         // viva, mossa conosciuta, origine non spenta
}
```

- Il frutto è la prima origine; il suo `isBlocked` è l'acqua, e in futuro l'agalmatolite. Uno stile non lo ridefinisce.
- `DevilFruit.isActive(owner)` diventa l'unica risposta a "i poteri funzionano?" per `FireBody`, mosse e schermata.
- Una mossa si riconosce dal **nome** (`hiken`), già usato per i testi. I nomi devono quindi essere unici in tutta la mod:
  il "rivestimento" dell'Armatura e quello del re avranno nomi diversi.

### Lancio e ricarica

```java
public final class MoveUse {                                      // dato temporaneo sull'entità, non salvato
    public static void press(LivingEntity owner, Move move);
    public static void release(LivingEntity owner);
}
public record Cooldowns(Map<String, Long> readyAt) {              // salvato, sincronizzato al proprietario
    public static int left(LivingEntity owner, Move move);
    static void start(LivingEntity owner, Move move);
}
/** Vuoto quando il tasto è rilasciato. */
public record MoveKey(Optional<String> pressed) {}
```

- `Cooldowns` scrive **quando** la mossa torna pronta, in tempo del mondo. Lo schermo fa la sottrazione: spariscono il
  pacchetto `MoveCooldown` e il conto alla rovescia di `ClientMoves`.
- `MoveUse` vive sull'entità, quindi vale per giocatori e mob e si pulisce da sola. Avanza con `EntityTickEvent.Post`, che
  arriva anche per giocatori e passeggeri.
- `Move.cast` e `sustain` ricevono un `LivingEntity`. Anche `Fx.hold` e `release`, e `FxHoldView` guarda tutte le entità
  vicine. Le animazioni del corpo restano solo per i giocatori, perché la libreria le fa solo per loro.
- Per la mira serve un solo metodo comune: nei mob `getLookAngle()` segue il corpo, non la testa.

### Caselle rapide

```java
public record QuickSlots(List<String> names) {                    // salvato, sincronizzato al proprietario
    public static List<Optional<Move>> of(Player player);
}
public record SetQuickSlot(int slot, String move) {}              // nome vuoto per svuotare; dal client; il server controlla casella e mossa
```

- V con la rotella sceglie la casella, R la lancia: i tasti non cambiano.
- Finché il giocatore non tocca le caselle, si mostrano le prime mosse conosciute. Un frutto appena mangiato funziona
  subito, e nessun evento deve riempirle.
- Una mossa persa lascia la casella vuota ma ricordata: torna se si riprende il potere.
- Nella pagina delle mosse resta l'elenco completo; in basso le caselle, dove si mette la mossa scelta.
- Il dato sta sul server, così segue il giocatore su ogni PC.

### Natura del colpo

```java
public enum HitTrait {
    HAKI, SEASTONE;
    public static boolean reachesRogia(DamageSource source);
    public static boolean reachesRogia(Projectile projectile);
}
```

- Si legge da: tag del tipo di danno (`crazypiece:haki`, `crazypiece:seastone`) e, solo nei colpi in mischia, tag dell'arma.
- Nella fase 4 si aggiunge qui, in un solo punto, "chi attacca ha l'Armatura attiva". `FireBody` non cambierà più.
- `FireBody` fa la stessa domanda nei suoi due controlli, proiettile e danno. Se la risposta è sì, il colpo passa.
- Ogni Rogia tiene la propria classe del corpo: la domanda è comune, il modo di essere fuoco o fulmine no.

### Dati del giocatore

```java
public final class SavedData {
    /** Salvato, conservato dopo la morte, inviato solo al proprietario. */
    public static <T> DeferredHolder<AttachmentType<?>, AttachmentType<T>> register(
            String name, Supplier<T> initial, Codec<T> codec, StreamCodec<ByteBuf, T> stream);
}
```

Ogni sistema registra il **suo** dato con questa riga, nella sua fase. Niente classe unica con livello, soldi e taglia: la
toccherebbero tutti e ogni modifica rimanderebbe tutto. In questa fase la usano frutto, ricariche e caselle. Il nome
`devil_fruit` non cambia, quindi i mondi già iniziati conservano il potere.

Rango e taglia andranno visti anche dagli altri giocatori: quando serviranno, avranno la loro variante.

## Ordine di lavoro

Dopo ogni passo la mod compila e la Mera Mera si gioca.

| Passo | Che cosa cambia | Prova |
| --- | --- | --- |
| 0 | NeoForge da 21.1.230 a 21.1.268, da solo | `gradlew build`, avvio di client e server, un Hiken |
| 1 | `SavedData`; `DevilFruit` la usa | un mondo già iniziato ha ancora il frutto |
| 2 | Package `move`, origini, nomi al posto delle posizioni, acqua nel frutto | tutte le 12 mosse; in acqua si spengono |
| 3 | `Cooldowns` al posto di `MoveCooldown` | Entei, uscire e rientrare: la ricarica continua |
| 4 | `LivingEntity` in mosse, `Fx` e `FxHoldView` | uno zombi di prova lancia Hiken |
| 5 | `HitTrait` in `FireBody` | un colpo normale attraversa, uno con il tag Haki ferisce |
| 6 | Caselle rapide, schermo e pagina delle mosse | assegnare, morire, rientrare: restano |
| 7 | Mossa di prova, README e guida aggiornati | senza frutto e anche in acqua, la mossa parte |

La mossa di prova sta in `src/dev`, quindi non finisce nel jar: la dà un'origine a chi tiene un bastone in mano. Oggi la mod
di sviluppo parte solo sul client, quindi le serve anche una parte che giri sul server.

Nel passo 2 si possono cancellare `Hiken.java`, `HikenCharge.java` e `HikenKey.java`: contengono solo un commento che dice che
non servono più.

## Che cosa resta fuori

- **Vigore e Haki consumati dalle mosse:** fasi 2 e 4. Il punto giusto sarà `Moves.canUse`.
- **Rivestimento attivo mentre si lancia Hiken:** `MoveUse` fa una mossa alla volta. L'Armatura dovrà essere uno stato che si
  accende e resta, non una mossa tenuta premuta.
- **Oggetti di agalmatolite:** fase 9. Qui c'è solo il tag, vuoto.
- **Intelligenza dei mob:** fase 10. Qui un mob può lanciare, ma non decide quando.

## Numero di caselle

Sono 6. La Mera Mera ha 12 mosse, quindi in combattimento se ne usano 6 senza riaprire la schermata: obbliga a scegliere uno
stile. Il numero è `QuickSlots.COUNT`.
## Rischi

| Rischio | Risposta |
| --- | --- |
| Photon, LDLib2 o la libreria di animazione non vanno con la 21.1.268 | passo 0 separato: si torna alla 230 cambiando una riga |
| Un'origine risponde diversamente su client e server | il server ricontrolla sempre; la regola è scritta in `MoveSource` |
| Due mosse con lo stesso nome | controllo all'avvio sulle mosse dei frutti, errore subito |
| Client e server con versioni diverse della mod | `NETWORK_VERSION` passa a "2" nel passo 2 |
