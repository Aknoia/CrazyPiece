# Analisi del Codice — Bug e Migliorie (`CrazyPiece`)

> **Nota:** Documento di sola analisi statica. Nessun file sorgente è stato modificato.
> Ogni segnalazione si riferisce a comportamenti direttamente osservati nei file del repository.

---

## 1. Bug Critici / Alta Priorità

### 1.1 Ricaricamento completo del player via NBT nel `VoidFruitHandler`
- **File:** `src/main/java/com/aknoia/crazypiece/voidFruitHandler/VoidFruitHandler.java` (righe 60–104)
- **Problema:** Per azzerare due capability (`trueprimepiecetwo:player_variables` e `hakminepiece:player_variables`), `clearOtherModsFruits()` serializza tutto il `ServerPlayer` con `player.saveWithoutId(new CompoundTag())` e poi invoca `player.load(fullData)` sul giocatore vivo. Inoltre, se la chiave `"devilFruit"` non esiste nell'NBT (`getString` restituisce `""`), `!"".equals("None")` risulta `true` e attiva comunque `player.load(fullData)`.
- **Impatto:** `player.load(...)` ricarica inventario, posizione, effetti, salute e tutte le capability dell'entità in-game, introducendo overhead elevato e possibili desincronizzazioni o sovrascritture di stato nello stesso tick.
- **Soluzione consigliata:** Accedere e modificare direttamente le capability target via `player.getCapability(...)` (o reflection, come già fatto in `StatsSyncHandler`), evitando `saveWithoutId`/`load`.

---

## 2. Bug Medi / Comportamenti Inattesi

### 2.1 `RenderInspector` vs `canAffordNode` per `UnlockOption` (`MineMineNoMiScreen.java`)
- **File:** `src/main/java/com/aknoia/crazypiece/client/MineMineNoMiScreen.java` (righe 1231–1256 vs 1266–1293)
- **Problema:** `canAffordNode()` supporta i nodi con `node.options` (opzioni alternative in OR), verificando `spent + optTotalCost <= limit`. Tuttavia `renderInspector()` (riga 1236) calcola `totalCost` solo su `node.costs`, ignorando `node.options`.
- **Impatto:** Per nodi che usano `options`, `limitExceeded` può risultare `false` anche quando il limite di Training Points è superato, mostrando sul bottone `"Punti insufficienti"` al posto di `"Limite Training Point raggiunto"`.

### 2.2 Doppia serializzazione NBT e filtro frutti troppo permissivo (`CrazyPiece.java`)
- **File:** `src/main/java/com/aknoia/crazypiece/CrazyPiece.java` (righe 37–44, 52–75, 104–109)
- **Problemi:**
  1. In `hasFruitOf(player, MMNM)` (riga 60) viene invocato nuovamente `player.saveWithoutId(new CompoundTag())` nonostante `nbt` fosse già stato serializzato alla riga 52.
  2. In `isFruit()`, la condizione `id.getPath().contains("nomi")` può intercettare falsi positivi (qualsiasi item con `"nomi"` nel path delle 3 mod).
  3. In `blocked()`, `ForgeRegistries.ITEMS.getKey(stack.getItem()).getNamespace()` (riga 109) ripete il lookup già effettuato alla riga 104.
- **File:** `VoidFruitHandler.java` (riga 27): `event.setCanceled(false)` a priorità `HIGHEST` è inefficace rispetto a listener successivi (`NORMAL`/`LOW`) che possono comunque cancellare l'evento.

### 2.3 Forzatura continua dei valori base e rimozione buff lunghi (`StatsSyncHandler.java`)
- **File:** `src/main/java/com/aknoia/crazypiece/stats/StatsSyncHandler.java`
- **Problemi:**
  1. **Sovrascrittura `baseValue` (righe 56, 74, 116, 248–266):** Impostare `MAX_HEALTH = 20.0`, `ATTACK_DAMAGE = 1.0`, `MOVEMENT_SPEED = 0.1` in `applyStats()` e ogni secondo in `neutralizePassiveBuffs()` annulla eventuali bonus al valore base applicati da razze di MMNM o altre mod.
  2. **Rimozione effetti con durata > 72000 tick (righe 205, 231, 237, 243):** Bloccare/rimuovere qualsiasi `HEALTH_BOOST`, `DAMAGE_RESISTANCE` o `DAMAGE_BOOST` con durata superiore a 1 ora (oltre a quelli infiniti) può rimuovere buff legittimi di beacon, comandi o mod terze.
  3. **Taglia e EXP su mob passivi (righe 295–315):** `onEntityDeath()` assegna EXP e Bounty (`Math.round(gainedExp * 10)`) per l'uccisione di qualunque `LivingEntity` non-giocatore, inclusi animali passivi o villager.

### 2.4 Tab `Skill Tree` rotto senza MMNM e upgrade ottimistico client (`StatsScreen.java`)
- **File:** `src/main/java/com/aknoia/crazypiece/client/StatsScreen.java`
- **Problemi:**
  1. **Righe 54–57 e 225–229:** Se `MineMineNoMiBridge.isLoaded()` è `false`, cliccando il tab `Skill Tree` viene mostrato il vecchio pannello TODO `"Skill Tree in arrivo..."`. Conviene disabilitare/nascondere il tab o mostrare un messaggio chiaro che richiede Mine Mine no Mi.
  2. **Riga 119:** Nel click del bottone `+`, `stats.upgradeStat(type)` viene eseguito subito anche sul client prima della risposta del server. Se il pacchetto viene rifiutato o ritardato, client e server risultano temporaneamente disallineati.

---

## 3. Migliorie Architetturali e Pulizia del Codice

1. **Modularizzazione di `MineMineNoMiScreen.java` (~4.520 righe):**
   - Attualmente un'unica classe gestisce 4 schermate (`PROFILE`, `CHOICES`, `EXTRAS`, `TREE`), la definizione statica dei 14 skill tree, il rendering del grafo pan/zoom, la barra multiclasse, il popup e l'inspector.
   - Estrarre almeno `SkillTreeDefinitions` (dati nodi/alberi) e `SkillTreeCanvasRenderer` / `CharacterSelectionView` migliorerebbe leggibilità, manutenzione e velocità di analisi.
2. **Esternalizzazione di testi e statistiche (`MineMineNoMiBridge.java`):**
   - `ABILITY_STATS` e `ABILITY_DESCRIPTIONS` sono hardcoded in italiano dentro `MineMineNoMiBridge`. Spostarli in file JSON o chiavi di localizzazione (`lang/it_it.json`, `lang/en_us.json`) eviterebbe ricompilazioni per modifiche ai testi e supporterebbe il multilingua.
3. **Rimozione codice morto / placeholder:**
   - `StatsScreen.java` riga 225 (`renderSkillTreePanel` placeholder TODO).
4. **Warning di compilazione (`ResourceLocation` deprecato in MC 1.20.1):**
   - In `Config.java` (righe 49, 61), `CrazyPiece.java` (riga 48), `ModNetwork.java` (riga 12) e `PlayerStatsProvider.java` (riga 22) viene usato `new ResourceLocation(...)` invece di `ResourceLocation.fromNamespaceAndPath(...)` / `ResourceLocation.tryParse(...)`.
5. **File `Config.java` non utilizzato:**
   - `Config.java` definisce solo proprietà di esempio (`logDirtBlock`, `magicNumber`, `items`) del template Forge e non viene registrato nel costruttore di `CrazyPiece`. Se non serve, può essere rimosso o sostituito con opzioni reali (es. moltiplicatore EXP/Bounty, abilitazione protezione navi, permessi reset selezione).
