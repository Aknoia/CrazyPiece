# True Prime Piece (`trueprimepiecetwo`)

Mod MCreator: nessun registro unico di abilità; ogni frutto/stile ha GUI e overlay propri
(vedi `NOTE_ABILITA_MINEPIECE_TPP.md`).

## Come ci si aggancia
- **Mixin** (`mixin/tpp/`, applicati solo se TPP è installata):
  - disattivati (no-op): `ExpadvancementProcedure`, `Expadvancement2Procedure`, `GeppoontickProcedure`,
    `GepporegenerationProcedure`, `LoadremovesetmovesdupeProcedure`;
  - `CameraswitchprocProcedure` → sempre false (niente immagine galassia / cielo cancellato);
  - `BetterentityaimProcedure` → versione ottimizzata;
  - `CooldowndecreaseProcedure` → sync solo quando il cooldown cambia;
  - `PlayerTickProcedure` → sostituita da `integration/tpp/PatchedPlayerTickLogic`;
  - forzieri (`*ChestTileEntity.predicate`) → animazione mancante fermata.
- **`TppStatsSync`** (reflection): scrive la taglia e azzera Health/Strength/Toughness/Agility di TPP,
  così le sue procedure passive non modificano gli attributi.
- NBT `ForgeCaps."trueprimepiecetwo:player_variables"`: `devilfruit` (tutto minuscolo, il confronto distingue le maiuscole), `hasdevilfruit`, `Slot1..7AbilityType`
  (letti/azzerati in `fruit/`).

## Uso delle abilità
- In TPP: tasto Z → `UseskillMessage` → `UseskillOnKeyPressedProcedure` (combat mode, `MOVEINUSE`) →
  `AbilityUseTriggerProcedure` (slot selezionato, cooldown) → `<Stile>skillsactionProcedure` (mossa scelta con un
  numero: 1, 3, 5...) → `MasteryCallProcedure` (esperienza).
- **`TppAbilities`** (import diretti, solo server) chiama gli ultimi due passi senza usare gli slot TPP.
- Il cooldown è nei dati persistenti del giocatore, con il nome della mossa come chiave. TPP lo scala solo per le mosse
  nei suoi 7 slot, con due procedure da 1 per tick ciascuna (quindi 2 per tick); per le altre lo fa `TppAbilities`.
- Quei dati esistono solo sul server: `TppAbilities` manda il tempo restante al client con `PacketSyncCooldown`.

## Limiti
- Numeri `move` di `TPPAbilitysList`: `spriteIndices` - 1 della schermata skill tree di TPP (tutte le 119 mosse).
- In TPP stessa alcune mosse chiamano la procedura di un altro frutto: Tori 11 e 13 quelle di Gura; Zushi 5, 7, 9 e 11
  quelle di Magu. Dalla hotbar CrazyPiece il comportamento è lo stesso.
- Due stili di accesso convivono: import diretti (mixin, `PatchedPlayerTickLogic`) e reflection (`TppStatsSync`).
