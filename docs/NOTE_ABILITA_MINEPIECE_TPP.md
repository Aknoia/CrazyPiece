# Dubbi e limiti per l'integrazione abilità di MinePiece e True Prime Piece

A differenza di **Mine Mine no Mi** (che espone `AbilityCapability`, `AbilityCore`, `AbilityType.ACTION / PASSIVE` e `AbilityDescriptionLine`), **MinePiece** e **True Prime Piece** sono mod realizzate con **MCreator** e **non** dispongono di un registro unico di abilità con descrizioni e distinzione tra attive e passive.

## Situazione tecnica nelle due mod
- **MinePiece (`minepiece`)**:
  - Le abilità/tecniche sono gestite tramite l'item `SkillSelectorItem`, variabili MCreator su `MinepieceModVariables.PlayerVariables` e pacchetti di keybind (`KeyStartTechniqueMessage`, `KeySwitchTechniqueMessage`, `KeyChangeTechniqueMessage`, ecc.).
- **True Prime Piece (`trueprimepiecetwo`)**:
  - Ogni frutto/stile di combattimento ha una propria GUI MCreator separata (`GomuskilltreeScreen`, `FlameskilltreeScreen`, `OpeskilltreeScreen`, ecc.) e un proprio overlay (`MoveSwitchOverlayOverlay`), senza una lista unificata di abilità con descrizione o flag attiva/passiva.

## Punti aperti da decidere in futuro
1. **Censimento delle abilità**:
   - Serve un bridge dedicato (simile a `MineMineNoMiBridge`) che legga le variabili/frutti/stili sbloccati del player in MinePiece e True Prime Piece, abbinato a un **catalogo/JSON in CrazyPiece** che associ a ogni mossa: `mod`, `nome`, `icona`, `descrizione` e `tipo (attiva/passiva)`.
   - In alternativa, decidere se mappare solo un sottoinsieme di frutti/mosse principali.
2. **Attivazione dalla hotbar di CrazyPiece**:
   - Impostare una mossa di MinePiece o True Prime Piece nella hotbar di CrazyPiece richiede poi di implementare l'esecuzione effettiva alla pressione del tasto (es. invocando la procedura/pacchetto specifico di quella mod per quella mossa).
3. **Gestione delle Passive**:
   - Stabilire se le abilità passive di MinePiece/TPP debbano comparire solo a scopo informativo nella lista (con descrizione) o restare escluse dalla hotbar.
