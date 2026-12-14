# Mine Mine no Mi (`mineminenomi`)

Mod con API vera (capability, `AbilityCore`, registri). È l'unica integrata nella hotbar unificata.

## Come ci si aggancia
- **`MineMineNoMiBridge`**: solo reflection, sicuro senza MMNM. Profilo (fazione/razza/stile), scelte del
  personaggio (`CFinishCCPacket`), reset selezione (`SSyncEntityStatsPacket`), nodi abilità, Doriki,
  training points, sblocco nodi (`CUnlockAbilityNodePacket`).
- **`MmnmAbilities`**: importa classi MMNM, come `MmnmLoyaltyBlocker` e `MmnmAbilityTooltips`. Legge il cooldown residuo (client, per HUD e
  pre-controllo), usa l'abilità lato server come `CUseAbilityPacket` (con `AbilityCanUseEvent`), equipaggiandola
  prima in uno slot riservato se serve (vedi sotto).
  Chiamarla solo dopo `Mods.isLoaded(Mods.MINE_MINE_NO_MI)`.
- **`MmnmAbilityTooltips`**: importa classi MMNM. Descrizione e statistiche ufficiali di un'abilità (righe di
  `AbilityCore.getDescription` + `IDescriptiveAbility.appendDescription`, come il tooltip di MMNM), usate nella scheda di
  razze, fazioni e stili. Gli addon mettono le statistiche nelle righe "advanced". Se un'abilità non ne dichiara, si
  mostrano i cooldown letti dalle costanti della classe. Crea un'istanza: non chiamarla a ogni frame.
- **`MmnmReflection`**: helper di reflection condivisi (`call`, `callLogged`, capability, normalizzazione chiavi).
- **`MMNMUtils`, `AbilityInfo`, `AbilityStats`, `AbilityEntry`**: costruiscono il modello mostrato nella hotbar
  (nome, icona, descrizione, statistiche) leggendo NBT (`ForgeCaps."mineminenomi:ability"`) e reflection.
- **`MmnmStatsSync`**: copia la taglia CrazyPiece in `EntityStatsCapability.setBounty`.
- **`MmnmLoyaltyBlocker`**: importa `LoyaltyEvent` di MMNM (registrato in `CrazyPiece.java` solo se MMNM è caricata) e
  annulla ogni `LoyaltyEvent.Pre`: la lealtà è di Crazy Piece (`faction/FactionLoyalty`) e viene riscritta in MMNM
  ogni secondo con `MineMineNoMiBridge.enforceLoyalty` (`setLoyalty`, che non lancia eventi). Vedi `docs/FAZIONI.md`,
  sezione 13.5.
- **`MmnmDisplayData`**: testi fissi (tabella statistiche abilità, descrizioni fazioni) **ancora da localizzare**.
- `fruit/FruitExclusivityHandler` legge `ForgeCaps."mineminenomi:devil_fruit"`; `fruit/VoidFruitHandler`
  esegue il comando `/removedf`.

## Cooldown e stato delle abilità (verificato sul decompilato 0.11.6)
- Lo stato vive sull'istanza dell'abilità: `CooldownComponent` (`cooldown` in tick, `startCooldown`, `isOnCooldown`).
- `AbilityCapability.tick` fa avanzare **solo** le abilità equipaggiate (array di 80 slot = 10 barre da 8) e le
  passive, su client e server. Il cooldown cala di `tpsFactor × TIME_PROGRESSION` a tick (≈ 20 tick al secondo).
- `SStartCooldownPacket` / `SStopCooldownPacket` identificano l'abilità con l'indice dello slot equipaggiato:
  per un'abilità non equipaggiata l'indice è -1 e il client scarta il pacchetto.
- Tutti gli 80 slot vengono salvati in NBT e sincronizzati; le barre MMNM mostrano solo i primi
  `Ability Bars × 8` (config server).
- Per questo `MmnmAbilities.useAbility` equipaggia l'abilità in uno slot riservato (70-79) se il giocatore non
  l'ha già nella barra MMNM, con le stesse chiamate di `CEquipAbilityPacket` (`setEquippedAbility` +
  `SEquipAbilityPacket`). Uno slot riservato viene riusato solo se la sua abilità è "ferma" (stesse condizioni
  di MMNM: niente cooldown, carica, uso continuo, disabilitazione, stack consumati).

## Addon
- Blitz Utility (`blitzutility`), Awaken Path (`mineminenomiawakenpath`), BlackBlades (`blackblades`):
  oggi solo schede informative nella pagina "Extra" (`client/screens/skilltree/ModExtrasPage`).
- Cart's MMNM Addon (`cartaddon`): nessun riferimento nel codice; aggiunge le razze Oni e Lunarian al registro di MMNM,
  quindi compaiono da sole nella selezione della razza.

## Limiti / da verificare
- Gli slot riservati 70-79 sono fuori dalle barre MMNM solo se la config server "Ability Bars" è ≤ 8
  (default 4, massimo 10). Con 9 o 10 barre le ultime mostrano anche le abilità equipaggiate da CrazyPiece.
- La dimensione dell'array (80) è una costante interna di MMNM 0.11.6: da ricontrollare a ogni aggiornamento.
- Se tutti i 10 slot riservati sono occupati da abilità in cooldown/attive, un'undicesima abilità non parte
  finché uno slot non si libera.
- L'overlay mostra solo il cooldown: carica e durata delle abilità continue non sono ancora visualizzate.
- Sorgenti decompilati di riferimento in `decompiled/mineminenomi_src/` (solo consultazione).
