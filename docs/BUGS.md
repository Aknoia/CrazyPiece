# Bug noti

Raccolti durante la pulizia del 2026-12-07. Vanno sistemati uno alla volta, con test in gioco.
I bug corretti sono marcati **[CORRETTO data]** (corretti nel codice, da verificare in gioco).
**[VOLUTO]** = comportamento confermato dall'utente, non è un bug.

Priorità: **A** = rompe il gameplay o la sicurezza, **B** = comportamento sbagliato visibile,
**C** = minore / prestazioni / robustezza.

## Statistiche e combattimento

| # | P | Dove | Problema |
|---|---|------|----------|
| 1 | A | `stats/StatsEvents` vs `stats/StatAttributes` + `stats/CombatStatsEvents` | Statistiche applicate **due volte**: due modificatori HP (transient + permanente), schivata tirata due volte, DEF applicata due volte, STR sommata sia come attributo sia come danno piatto. **[CORRETTO 2026-12-08]** rimossa `StatsEvents`: restano `StatAttributes` (VIT/STR) e `CombatStatsEvents` (AGI/DEF). |
| 2 | — | `stats/StatAttributes`, `stats/PassiveBuffLimiter` | Ogni secondo forza i valori base (vita 20, attacco 1.0, velocità 0.1). **[VOLUTO 2026-12-08]** i potenziamenti del giocatore devono scalare solo dal codice CrazyPiece: MinePiece e le altre mod aggiungono bonus che vanno annullati. |
| 3 | — | `stats/PassiveBuffLimiter` | Rimuove qualsiasi Health Boost / Resistance / Strength infinito o > 1 ora, da qualsiasi fonte; dal 2026-12-11 anche Speed / Jump Boost / Haste / Night Vision infiniti o con particelle nascoste. **[VOLUTO 2026-12-08]** stesso motivo del #2. |
| 4 | B | `stats/KillRewardHandler` | EXP e taglia anche per l'uccisione di animali passivi e villager. **[CORRETTO 2026-12-08]** ricompensa solo se la vittima è un mostro ostile (`Enemy`) o un giocatore diverso dall'uccisore (`isRewardedKill`); il moltiplicatore ostili si applica sempre. |
| 5 | C | `stats/PlayerStats.Stat.AGI` | Nome mostrato "Ability" invece di "Agility". **[CORRETTO 2026-12-08]** enum e file di lingua (Agility / Agilità). |
| 6 | C | `stats/PlayerStats.getInfo(Info.BOUNTY)` | Restituiva sempre 0. **[CORRETTO 2026-12-08]** `getInfo`/`setInfo`/`addInfo` gestiscono anche `BOUNTY` (limitata a `int`). |
| 7 | C | `stats/PlayerStats.addExp` | `exp` è int e `amount` long: possibile overflow. **[CORRETTO 2026-12-08]** calcolo in `long`. |
| 8 | C | `stats/haki/HakiHelper` | Cache statica a voce singola condivisa tra tutti i giocatori e tra thread client/server integrato. Chiave HakMinePiece `HAK_FLAG` "da verificare". Conqueror non collegato a nessuna mod. **[CORRETTO in parte 2026-12-08]** cache per giocatore (`WeakHashMap` sincronizzata, oggetti giocatore diversi tra client e server). `logic_armament_haki2` esiste nelle variabili HakMinePiece (visto in un salvataggio di prova), ma il significato resta da confermare. **Aperto:** Conqueror (e Observation per HakMinePiece) non collegati: serve sapere quale chiave/attributo usare. |

## Interfaccia

| # | P | Dove | Problema |
|---|---|------|----------|
| 9 | B | `client/screens/StatsScreen` (barra EXP) | Divisione intera: la barra resta vuota fino al livello successivo. **[CORRETTO 2026-12-08]** |
| 10 | B | `client/screens/HakiScreen` | Barra sempre piena (`expPrev == expNext`); "maxed" a `rank >= 10` ma i gradi sono 5. **[CORRETTO 2026-12-08]** barra = exp / `MAX_XP_PER_HAKI`, massimo a `HakiType.MAX_RANK` (4). |
| 11 | B | `client/screens/StatsScreen` (pulsanti "+") | Upgrade applicato sul client prima della risposta del server. **[CORRETTO 2026-12-08]** il "+" invia solo `PacketUpgradeStat` e disattiva i pulsanti; la schermata si aggiorna quando arriva `PacketSyncStats` (`onStatsSynced`) o dopo 2 s senza risposta. |
| 12 | B | `client/screens/skilltree/SkillTreeData.unlock` | Sblocco ottimistico: segna il nodo sbloccato e scala i punti anche se il server rifiuta o non c'è nodo MMNM. **[CORRETTO 2026-12-08]** `SkillTreeData.requestUnlock` invia solo la richiesta (serve un nodo MMNM collegato); il nodo diventa sbloccato quando MMNM lo conferma (`SUnlockAbilityNodePacket` sblocca il nodo live sul client, controllato ogni tick da `NodeInspector.tickPendingUnlock`). Il server non risponde ai rifiuti: dopo 2 s l'attesa finisce e il nodo resta com'era. Pulsante "Sblocco in corso..." durante l'attesa. |
| 13 | B | `client/screens/skilltree/*` | Chiave albero primario minuscola (`brawler`) contro chiavi mappa maiuscole (`BRAWLER`). Default `"martial"` / `"spinning"` inesistenti. **[CORRETTO 2026-12-08]** `SkillTreeData.findTreeKey` (ignora maiuscole e `_`); default `null`, li sceglie `SkillTreePage.init`. |
| 14 | B | `skilltree/UnlockOption` vs `SkillTreeDef` | Chiavi punti maiuscole (`MARTIAL`) contro minuscole (`martial`) nel ramo legacy di `canAfford`/`unlock`. **[CORRETTO 2026-12-08]** `SkillTreeData.resourceKey`. |
| 15 | C | `client/screens/skilltree/SkillTreeData` | `refreshResources` sovrascriveva ogni tick il merge di `syncWithPlayer`. **[CORRETTO 2026-12-08]** `syncWithPlayer` usa `refreshResources` (unica lettura da MMNM). `"MARTIAL_ARTS"` e `toTrainingPointEnumName("martial")` coincidono (verificato). |
| 16 | C | `client/screens/skilltree/TreeToolbar` | Etichetta "(18)" ma gli alberi sono 19. Tab con nome tutto maiuscolo (`BLACKLEG`). **[CORRETTO 2026-12-08]** conteggio reale; titoli tipo "Blackleg", "Twin Barrel". |
| 17 | C | `client/screens/skilltree/ModExtrasPage` | Nessuna tab di categoria: si torna indietro solo con "Selezione". **[CORRETTO 2026-12-08]** la pagina Progressioni mostra e gestisce le stesse tab della selezione (ultima tab attiva); titolo e griglia spostati sotto le tab. |
| 18 | C | `client/screens/AbilityHotbarScreen` | L'inspector al passaggio del mouse mostrava l'id dell'abilità invece del nome. **[CORRETTO 2026-12-08]** |
| 19 | C | `client/screens/StatsScreen` | Senza Mine Mine no Mi la tab Skill Tree apre un pannello vuoto. Numeri formattati sempre con `Locale.ITALY` (anche `SkillTreePage`, `StatsCommand`). **[CORRETTO in parte 2026-12-08]** senza MMNM le tab Skill Tree e Abilità sono disattivate (con tooltip). Le schermate formattano i numeri nella lingua del gioco (`client/gui/ClientNumberFormat`). **Aperto:** i comandi (`StatsCommand`, `BountyCommand`) restano in `Locale.ITALY`, perché il server non conosce con certezza la lingua del client. |
| 20 | B | `client/hud/AbilityHotbarOverlay` | Gli slot della hotbar non vengono salvati: si perdono al riavvio e restano uguali cambiando mondo/server. **[CORRETTO 2026-12-08]** salvati sul server in `PlayerStats` (`PacketSetHotbarSlot` / `PacketSyncHotbar`), svuotati all'uscita dal server (vedi `decisions.md`). |
| 38 | B | `integration/tpp/TPPAbilityProvider` | Icone delle abilità True Prime Piece mancanti: percorso `textures/gui/abilities/tpp/` invece di `textures/abilities/tpp/`. **[CORRETTO 2026-12-11]** |
| 39 | B | `integration/mmnm/MMNMAbilityProvider` | ID delle abilità MMNM con doppio prefisso (`mmnm:mineminenomi:...`): tasto R senza effetto, cooldown non mostrato, slot non salvati (`PacketSetHotbarSlot` scarta l'ID). **[CORRETTO 2026-12-11]** ID senza prefisso aggiuntivo; `AbilityBarInput` e `AbilityHotbarOverlay` usano `rawId()`. |
| 21 | C | `mixin/client/MinecraftAttackMixin` vs `client/camera/ThirdPersonTargeting` | Controllo distanza diverso (piedi-piedi vs occhi-centro). `matricesReady` mai resettato cambiando mondo. **[CORRETTO 2026-12-08]** un solo controllo, `ThirdPersonTargeting.isInRange` (occhi → centro del bersaglio), usato da entrambi; bersaglio e matrici azzerati all'uscita dal mondo e quando il giocatore non c'è. |

## Comandi

| # | P | Dove | Problema |
|---|---|------|----------|
| 22 | A | `command/sub/HakiDumpCommand`, `NbtDumpCommand` | **Nessun controllo permessi**: qualsiasi giocatore può leggere l'NBT completo di chiunque e scrivere file sul server. **[CORRETTO 2026-12-08]** richiesto livello permessi 2 (`CommandUtils.ADMIN_PERMISSION`), come gli altri comandi admin. |
| 23 | B | `command/sub/LevelCommand` | Nessun limite `MAX_LEVEL`; 5 TP per livello fissi. **[CORRETTO 2026-12-08]** livello limitato a `MAX_LEVEL`, TP = `TP_PER_LEVEL` × livelli realmente aggiunti. |
| 24 | B | `command/sub/StatsCommand` | Help/errori citavano "vitality … stamina"; `reset` con `refund` non restituiva punti; formule del riepilogo obsolete. **[CORRETTO 2026-12-08]** accetta `vit`/`vitality` ecc.; il rimborso restituisce il costo in TP dei punti investiti (`PlayerStats.investedCost`); riepilogo con i valori reali (HP, danno, % riduzione, % schivata). |
| 25 | C | `command/sub/HelpCommand` | Elencava `exp add` (inesistente) e il giocatore come opzionale nei dump. **[CORRETTO 2026-12-08]** |

## Frutti, arena, integrazioni

| # | P | Dove | Problema |
|---|---|------|----------|
| 26 | B | `fruit/VoidFruitHandler` | `player.load(fullData)` ricarica tutto il giocatore da uno snapshot NBT (rischio di stato sovrascritto). `setCanceled(false)` a priorità HIGHEST non serve. Messaggio inviato anche se non è stato rimosso nulla. **[CORRETTO 2026-12-08]** si ricaricano solo le capability TPP/HMP modificate, con `CapabilityProvider.deserializeCaps` via reflection (se il metodo manca: errore nel log, niente crash). Tolto il gestore `setCanceled(false)`. `removedf` parte solo se il giocatore ha un frutto MMNM; il messaggio arriva solo se qualcosa è stato rimosso. |
| 27 | C | `fruit/FruitExclusivityHandler`, `integration/mmnm/AbilityEntry` | `saveWithoutId` di tutto il giocatore a ogni click/apertura schermata (prestazioni). **[CORRETTO 2026-12-08]** nuovo `util/CapabilityNbt`: legge/scrive solo le capability (`serializeCaps`/`deserializeCaps` via reflection, con ripiego su `saveWithoutId`), usato da `FruitExclusivityHandler`, `VoidFruitHandler`, `AbilityEntry`, `HakiHelper`. Il controllo frutto TPP ora legge la variabile di TPP invece di cercare `devilFruit` in tutto l'NBT (poteva trovare quella di MMNM). |
| 28 | B | `arena/ArenaManager`, `ArenaRepair` | Stato del raid e snapshot dell'arena solo in memoria: persi al riavvio. `leaveArena` non pulisce `arena_return`. Se nessun nemico spawna, dopo l'errore arriva comunque "Raid completato". **[CORRETTO 2026-12-08]** lo snapshot non si perdeva (rifatto a ogni avvio da `ArenaProtection`). Il raid interrotto da un riavvio viene annullato: i nemici hanno il tag `crazypiece_raid_enemy` e vengono rimossi se si caricano senza raid attivo; chi entra nell'arena senza raid riceve un avviso. `leaveArena` cancella `arena_return` e, senza punto di ritorno, porta allo spawn dell'Overworld. Senza nemici il raid viene annullato. |
| 29 | C | `arena/ArenaLayout` | Coordinate incoerenti: riparazione fino a y=90 ma confini fino a y=76; confini da y=55 ma struttura da y=64. **[ANALIZZATO 2026-12-08, valori non cambiati]** la struttura `arena.nbt` è 47×12×47 (x/z -25..21, y 64..75): la riparazione controlla anche aria intorno e sopra, i confini arrivano sotto il pavimento. Nessun effetto visibile; cambiare i valori cambia il gameplay, quindi serve una decisione. |
| 30 | B | `integration/tpp/PatchedPlayerTickLogic` | Effetto Photon (classi client) chiamato lato server: probabilmente non si vede mai. **[CORRETTO 2026-12-08]** la scia del Venom si crea sul client (ramo client della procedura, con le variabili TPP sincronizzate e `DistExecutor`); `PhotonDemonTrailHelper` è `@OnlyIn(Dist.CLIENT)`. Probabilmente la vede solo il giocatore trasformato (TPP sincronizza le variabili solo al proprietario: da verificare). |
| 31 | C | `integration/mmnm/MmnmDisplayData` ("soru") | `stats("Cooldown 2 Seconds")` passava una sola stringa. **[CORRETTO 2026-12-08]** |
| 32 | C | `integration/mmnm/MineMineNoMiBridge.unlockNode` | NPE se `getRight` restituisce null; icona di fallback `.png` vuota. **[CORRETTO 2026-12-08]** `unlockNode` restituisce `false` e non lancia eccezioni; nessuna icona se id e nome sono vuoti. |
| 33 | C | `integration/mmnm/MMNMUtils` | Possibile spam di warning nel log a ogni apertura della schermata per abilità con reflection fallita. **[CORRETTO 2026-12-08]** `MmnmReflection.warnOnce`: ogni warning (chiamata, factory, statistiche dinamiche, abilità non registrata) compare una sola volta per classe/metodo/abilità. |
| 34 | C | vari (`toUpperCase()`/`toLowerCase()` senza `Locale.ROOT`) | Comportamento errato con lingua di sistema turca. **[CORRETTO 2026-12-08]** nessuna chiamata senza `Locale` rimasta. |
| 35 | C | `mixin/minepiece/KnockbackProcedureMixin` | Il backup `"tuomod_orig_"` restava nell'NBT se la procedura andava in eccezione. **[CORRETTO 2026-12-08]** un backup rimasto viene ripristinato alla chiamata successiva. |
| 36 | C | `config/CrazyConfig` | Config registrata come CLIENT: va bene finché contiene solo impostazioni client (oggi sì). |
| 37 | B | `integration/mmnm/MmnmStatsSync` | Controllava `instanceof LazyOptional`, ma `EntityStatsCapability.get` restituisce `java.util.Optional`: la taglia non arrivava mai a MMNM. **[CORRETTO 2026-12-08]** gestiti entrambi (verificato sul decompilato 0.11.6). |
