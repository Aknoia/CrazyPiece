# Sistema FX per i frutti del diavolo

22 dicembre 2026 · [documento originale](https://claude.ai/artifact/BbF414qJCX6j9q5VqovWYT)

Ogni mossa di un frutto chiede al sistema un solo effetto per nome. Il server decide quando parte e in che fase è; il client decide come appare, usando Photon per la grafica e Player Animation Library per il corpo del giocatore.

## Architettura scelta

La mod usa NeoForge 1.21.1 e un piccolo strato nostro sopra Photon, un editor di effetti che gira dentro il gioco. Non scriviamo un motore grafico.

|  | A. Motore nostro | B. Strato sottile su Photon (scelta) |
| --- | --- | --- |
| Chi disegna | Shader e particelle scritti da noi | Photon: particelle, scie, raggi, luci, post-processing |
| Come si crea un effetto | Codice Java e GLSL, poi si ricompila | Editor in gioco con timeline e grafi di shader |
| Chi compone la mossa | L’abilità lancia a mano particelle, suono, scossa e animazione | L’abilità dà un nome; la timeline dell’effetto contiene il resto |
| Con gli shader pack di Iris | Da risolvere noi: Iris può saltare gli shader delle mod o deviarli su un altro buffer | Photon ha già un modulo dedicato con più modalità di composizione |
| Costo | Mesi prima di vedere un effetto rifinito | Dipendenza esterna e licenza non commerciale |

Vince B perché ogni mossa ha un solo punto d’ingresso e il tempo va speso sugli effetti. La condizione è la licenza: Photon si può includere solo se la mod non è venduta o monetizzata direttamente.

## Come funziona

Il server dice cosa succede, il client decide come appare.

```text
SERVER
  Abilità del frutto        decide tempi, colpi e danni; conosce solo il nome dell'effetto
    └─> Fx                  burst, hold, release: unico ingresso del sistema
          │
          ├─ burst: un pacchetto a chi è vicino ───────────> FxClient
          └─ hold: stato sincronizzato, anche per chi
                   arriva dopo ────────────────────────────> FxHoldView

CLIENT
  FxClient                  avvia una volta l'effetto, su un corpo o in un punto del mondo
  FxHoldView                a ogni tick allinea ciò che si vede allo stato del server
    entrambi usano:
    ├─> Photon              particelle, raggi, luci, suoni e post-processing su una timeline
    ├─> FxAnimations        muove il corpo del giocatore con Player Animation Library
    └─> CameraShake         scuote la camera quando la timeline di Photon manda il segnale
```

Esistono due soli modi di accendere un effetto: `burst` per ciò che finisce da solo e `hold` per ciò che resta acceso finché il server non lo chiude.

## Tipi e firme

Chi scrive un frutto vede solo la classe `Fx`, con tre metodi. Tutto il resto è interno.

```java
// package crazypiece.fx: comune, nessun import di Photon o del client

/** Il nome di un effetto e la distanza in blocchi da cui si vede. */
public record FxCue(ResourceLocation id, int range) {}

public sealed interface FxAnchor {
    record Body(int entityId) implements FxAnchor {}
    record Point(Vec3 pos, float yRot, float xRot) implements FxAnchor {}
}

/** Un effetto continuo per slot: accendere il secondo spegne il primo. */
public enum FxSlot { MOVE, FORM, AURA }

/** Stessi nomi delle sezioni nella timeline di Photon. */
public enum FxPhase { WINDUP, LOOP }

public final class Fx {
    /** Effetto che finisce da solo: pugno, esplosione, fulmine. */
    public static void burst(ServerLevel level, FxCue cue, FxAnchor anchor,
                             @Nullable Vec3 target, float power);

    /** Effetto che dura: carica, trasformazione, aura. */
    public static void hold(ServerPlayer player, FxSlot slot, FxCue cue,
                            FxPhase phase, float power);

    /** Chiude lo slot; il client riproduce la sezione "release". */
    public static void release(ServerPlayer player, FxSlot slot);
}

// Interni: come viaggiano i dati
record FxBurst(ResourceLocation cue, FxAnchor anchor,
               Optional<Vec3> target, float power) implements CustomPacketPayload {}
record FxHold(ResourceLocation cue, FxPhase phase, float power) {}
record FxHolds(Map<FxSlot, FxHold> active) {}   // attachment sincronizzato, non salvato
```

```java
// package crazypiece.client.fx: l'unico che importa Photon e PAL

final class FxClient        { static void play(FxBurst burst); }
final class FxHoldView      { static void tick(ClientLevel level); }
final class WorldFxExecutor extends FXEffectExecutor {}
final class FxAnimations    { static void play(AbstractClientPlayer p, ResourceLocation anim); }
final class CameraShake     implements PhotonSignals.Listener {}
```

### Regole che evitano bug

- **Il server possiede lo stato.** `FxHolds` è l’unica fonte per gli effetti continui. A ogni tick `FxHoldView` confronta quello stato con ciò che sta girando e corregge la differenza.
- **Chi arriva dopo vede tutto.** NeoForge invia l’attachment a chi inizia a vedere il giocatore, quindi una trasformazione già attiva parte dalla fase corrente.
- **Gli effetti non fanno danno.** Colpi e raggio d’azione restano nell’abilità sul server.
- **Niente `BlockEffectExecutor` per i colpi.** In Photon quell’esecutore si chiude quando il blocco cambia, quindi un’esplosione che rompe il terreno spegnerebbe il proprio effetto. Per questo esiste `WorldFxExecutor`.
- **`setAllowMulti(true)` per ogni `burst`.** Senza, Photon ignora una seconda copia dello stesso effetto sulla stessa entità.

## File e moduli

Il nome dell’effetto decide i file, quindi non serve una tabella di configurazione. `crazypiece:mera/hiken` trova da solo i suoi pezzi.

| Cosa | Dove | Si crea con |
| --- | --- | --- |
| Effetto, suoni, luci, post-processing | `assets/crazypiece/fx/mera/hiken.fx` | Photon, `/photon_editor` |
| Animazioni del corpo | `assets/crazypiece/player_animations/mera.json`, con nomi come `mera/hiken` e `mera/charge.loop` | Blockbench |
| Texture e flipbook | `assets/crazypiece/textures/fx/mera/` | Qualsiasi editor di immagini |
| Nomi e raggio di visibilità | `crazypiece.fruit.mera.MeraFx` | Java, una riga per effetto |

Se manca l’animazione, l’effetto parte lo stesso. Se manca il file `.fx`, il client scrive un errore nel log una sola volta e la mossa funziona senza grafica.

## Esempio: Hiken del Mera Mera

Tre chiamate bastano per carica, mantenimento e pugno di fuoco.

```java
public final class MeraFx {
    public static final FxCue CHARGE = new FxCue(id("mera/charge"), 48);
    public static final FxCue HIKEN  = new FxCue(id("mera/hiken"), 96);
}

// tasto premuto
Fx.hold(player, FxSlot.MOVE, MeraFx.CHARGE, FxPhase.WINDUP, 1f);

// carica completa
Fx.hold(player, FxSlot.MOVE, MeraFx.CHARGE, FxPhase.LOOP, 1f);

// tasto rilasciato
Fx.release(player, FxSlot.MOVE);
Fx.burst(level, MeraFx.HIKEN, new FxAnchor.Body(player.getId()), hitPos, power);
```

La scossa della camera è un segnale sulla timeline: canale `camera`, nome `shake`, con forza e durata. `CameraShake` la riduce con la distanza.

Le stesse tre chiamate coprono frutti molto diversi:

| Frutto | Mossa | Come si realizza |
| --- | --- | --- |
| Mera Mera | Hiken | `burst` con fiamme procedurali, scia, luce dinamica e distorsione da calore |
| Goro Goro | El Thor | `burst` con `target`: raggio lungo 1 blocco, scalato alla distanza reale |
| Hie Hie | Ice Age | `burst` a terra con decal di ghiaccio, cristalli 3D e nebbia bassa |
| Ope Ope | Room | `hold` su un'entità ferma nel mondo (vedi `progetti/ONDATA_1.md`): sfera con bordo luminoso e sezione `release` |
| Gomu Gomu | Pistol | Animazione che allunga l’osso del braccio, più scia d’aria |

Gomu Gomu è il caso meno certo: le animazioni possono scalare le ossa, ma allungare il braccio fino a un bersaglio a distanza variabile va provato.

## Alta risoluzione

La nitidezza viene prima di tutto dagli shader procedurali, che si calcolano alla risoluzione dello schermo e non sgranano da vicino. Le texture servono per forme disegnate a mano.

| Elemento | Regola iniziale |
| --- | --- |
| Fuoco, fulmini, ghiaccio, energia | Rumore procedurale in un grafo di shader, colore HDR e bloom |
| Flipbook (fumo, esplosioni) | Foglio 2048 × 2048, 8 × 8 fotogrammi da 256 px |
| Texture singole (onde d’urto, simboli) | 512 o 1024 px, con filtro lineare e bordi sfumati |
| Forme solide (cristalli, pugni giganti) | Modelli 3D `.glb` o `.obj`, non particelle piatte |
| Animazioni del corpo | Curve con easing, interpolate a ogni fotogramma |

Un foglio 2048 × 2048 non compresso occupa 16 MB di memoria video, uno da 4096 × 4096 ne occupa 64. Per questo il limite è 2048.

Obiettivi da misurare sul tuo PC, scelti da me come punto di partenza: massimo 2.000 particelle per mossa e 2 ms di GPU a 1080p. Un’opzione client riduce particelle, luci e scossa della camera.

## Ordine di lavoro

1. **Hiken con `burst`.** Progetto NeoForge, dipendenze, pacchetto di rete e un effetto completo visibile da due giocatori.
2. **Carica con `hold`.** Attachment, fasi, animazione del corpo in prima e terza persona, prova di chi si collega a metà.
3. **El Thor.** Raggio verso un bersaglio, scossa della camera, terreno che si rompe sotto l’effetto.
4. **Prova con Iris.** Le stesse tre mosse con almeno due shader pack diversi, prima di produrre altri frutti.
5. **Gomu Gomu Pistol.** Decide se il braccio allungato si fa con le ossa o con un modello 3D.

## Rischi

| Rischio | Risposta |
| --- | --- |
| Monetizzazione della mod | Serve il permesso scritto dell’autore di Photon, oppure si torna all’opzione A |
| Alcuni shader pack mostrano gli effetti senza il proprio bloom | Accettato: Photon li compone dopo il pacchetto quando non può farlo prima |
| Photon si aggiorna spesso | Versione fissata e import di Photon in un solo package |
| Class del client caricate su un server dedicato | Package separati e avvio di un server dedicato a ogni passo |

Le firme sono state controllate leggendo i sorgenti, non ancora compilate né provate in gioco.

## Versioni e fonti

| Libreria | Versione letta | Licenza |
| --- | --- | --- |
| [NeoForge](https://github.com/neoforged/NeoForge/tree/1.21.1) | ramo 1.21.1; versione fissata: 21.1.268 |  |
| [Photon](https://github.com/Low-Drag-MC/Photon) | 2.2.14, richiede LDLib2 2.2.52 | [CC BY-NC-SA 4.0](https://github.com/Low-Drag-MC/Photon/blob/1.21/LICENSE) |
| [Player Animation Library](https://github.com/ZigyTheBird/PlayerAnimationLibrary/tree/1.21.1) | 1.1.7 | MIT |
| [Iris](https://github.com/IrisShaders/Iris/tree/1.21.1) | ramo 1.21.1, solo per le prove |  |

Per imparare l’editor: [guida di Photon](https://low-drag-mc.github.io/LowDragMC-Doc/en/photon2/getting-started.html).
