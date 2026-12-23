# Modelli dettagliati

Progetto per costruire corpi ricchi come quelli di True Prime Piece: trasformazioni, personaggi, bestie. Scritto il 23 dicembre 2026.
**I passi 1 e 2 sono fatti, il 4 quasi**: il leopardo ibrido e quello a quattro zampe sono nel gioco, anche in prima persona e con gli stati degli
altri frutti. Manca il corpo di Kami-e Bushin. Il passo 3 è rimandato a prima dei personaggi: per due corpi basta il prototipo.

![Il leopardo ibrido scolpito da una ricetta: la mod usa la versione a petto nudo](leopardo_ibrido_v2.png)

![Lo stesso corpo in Minecraft: con la spada, da dietro, con l'Armatura e con gli artigli](leopardo_ibrido_in_gioco.png)

**In breve.** Una **scultura** è un file di Blockbench più una texture. La scrive una ricetta in `src/dev`, come già succede per gli effetti, oppure
una persona con Blockbench. In gioco la scultura **prende il posto del corpo del giocatore**, non ci si appoggia sopra: così animazioni, oggetti in
mano, ghiaccio e muco la seguono senza codice nuovo.

## Che cosa rende ricchi quei modelli

Misurato sul file `trueprimepiecetwo-infusedrocknroll.jar`, leggendo solo la struttura.

| | True Prime Piece | La mod prima | La mod oggi |
| --- | --- | --- | --- |
| Cubi di un ibrido leopardo | 35 | 30, di cui 12 della skin | 207 |
| Cubi inclinati nel leopardo | 14 | solo la coda | 153 |
| Texture del leopardo | dipinta apposta, 256 px | pelo uguale ovunque, 64 px | dipinta apposta, 512 px |
| Modello più ricco | drago, 228 cubi, 1024 px | | |
| Metà dei loro 171 modelli | fino a 15 cubi | | |

I cubi contano meno di quanto sembri. Guardando i loro modelli, il dettaglio viene da quattro cose:

1. **La sagoma**: spalle larghe, vita stretta, gambe da animale. Si riconosce anche in nero.
2. **I pezzi inclinati**, che tolgono l'aria da scatola.
3. **La texture dipinta sul pezzo**: muscoli, pieghe e ombre, non un motivo ripetuto.
4. **I piani ritagliati**, sottili come carta, per capelli e criniere.

**Regola:** si guarda e si misura, non si copia. Il loro `mods.toml` dichiara una licenza aperta, ma la pagina CurseForge dice "All Rights
Reserved". Nessun file, texture o misura loro entra nella mod.

## Le due forme possibili

**A. GeckoLib, come fanno loro.** Il modello è un oggetto a parte, con un suo renderer.

```java
class LeopardAnimatable implements GeoReplacedEntity { ... }           // uno per forma
class LeopardGeoModel extends GeoModel<LeopardAnimatable> { ... }
class LeopardRenderer extends GeoReplacedEntityRenderer<AbstractClientPlayer, LeopardAnimatable> { ... }
// e poi, a mano: posa del giocatore copiata osso per osso, armatura nera, ghiaccio, oggetti in mano, prima persona
```

**B. La scultura è un `PlayerModel`.** Il file diventa l'albero di `ModelPart` che Minecraft usa già per il giocatore.

```java
var model = new SculptedModel<>(Sculpture.load(resources, "leopard_hybrid"), Motion.sway("tail"), Motion.sway("lock"));
```

| | A. GeckoLib | B. La scultura è il corpo |
| --- | --- | --- |
| Gesti già fatti con Player Animation Library | da copiare su altre ossa | funzionano: la libreria lavora su ogni `HumanoidModel` |
| Armatura nera, ghiaccio, cera, muco, corpo operato | da rifare per ogni strato | gli strati chiedono il modello al renderer, e ricevono la scultura |
| Dipendenza in più per chi gioca | sì | no |
| Animazioni a fotogrammi | già pronte | `AnimationLoader` di NeoForge, più i movimenti in codice |
| Personaggi e nemici | un renderer nuovo | `FighterRenderer` cambia una riga |

**Scelta: B.** Tutto ciò che la mod ha già costruito sul corpo del giocatore continua a valere. Il file resta lo stesso formato che legge GeckoLib:
se un giorno servisse, si cambia chi lo legge e le sculture restano.

## Pezzi e padroni

| Cosa | Padrone unico |
| --- | --- |
| La forma e i colori | la ricetta, **oppure** il file di Blockbench. Mai tutti e due |
| Che corpo ha una forma | la tabella `Costumes` |
| La posa di braccia, gambe e testa | `PlayerModel` e Player Animation Library, come oggi |
| Il movimento di coda, orecchie, mascella, capelli | `Motion` |

### In gioco: `crazypiece.client.sculpture`

```java
/** Una scultura letta dai file. La parte che brilla si aggiunge quando un corpo ne avrà una. */
record Sculpture(ModelPart root, Map<String, ModelPart> bones, ResourceLocation texture) {
    static Sculpture load(ResourceManager resources, String name);
}

/** Un corpo scolpito. Le parti con i nomi del giocatore seguono le sue animazioni; le altre le muove Motion. */
class SculptedModel<T extends LivingEntity> extends PlayerModel<T> {
    SculptedModel(Sculpture sculpture, Motion... motions);
}

/** Muove le ossa che un giocatore non ha. */
interface Motion {
    void move(SculptedModel<?> body, float age, float speed);
    static Motion sway(String chain);      // una coda: ogni pezzo segue in ritardo quello prima
    static Motion hang(String chain);      // una chioma: resta appesa anche se la testa si china
    // da scrivere al passo 4
    static Motion fourLegs();
    static Motion clip(FxCue cue, ResourceLocation animation);   // un gesto a fotogrammi, quando parte una mossa
}

/** Quale corpo mostra ogni forma. Nessuna riga: resta la skin. */
final class Costumes {
    static @Nullable SculptedModel<AbstractClientPlayer> of(AbstractClientPlayer player);
}
```

- `PlayerRendererMixin` mette il corpo giusto in `model` prima del disegno e rimette quello di prima alla fine. È **l'unico** punto che lo fa.
- I file si leggono in `EntityRenderersEvent.AddLayers`, che riparte a ogni `F3+T`: una modifica si vede senza riavviare.
- Le parti che mancano nel file (`hat`, `jacket`, maniche) nascono vuote. Una bestia a quattro zampe ha vuote tutte quelle umane.
- Le ossa `right_item` e `left_item` dicono dove il pugno stringe un oggetto.
- `Clump` fonde i cubi di un osso in un pezzo solo e toglie le facce sepolte. Il corpo si disegna pieno, senza trasparenze: vedi Peso.
- Chi si mette qualcosa **sopra** la propria skin, come l'armatura di cera, resta uno strato: può usare una `Sculpture`, ma non cambia corpo.

### Il file: `assets/crazypiece/sculptures/<nome>.geo.json`

Formato Bedrock 1.12 di Blockbench, con quattro limiti controllati quando si scrive. Chi li rompe ferma la scrittura, con il nome del pezzo.

| Limite | Perché |
| --- | --- |
| misure intere, e `inflate` per ingrossare o assottigliare | le texture a scatola di Blockbench contano pixel interi |
| solo texture a scatola, non faccia per faccia | è ciò che `ModelPart.Cube` sa leggere |
| `head`, `body`, braccia e gambe hanno i perni del giocatore | `HumanoidModel` li riscrive a ogni posa. Per spalle larghe si spostano i cubi, non il perno |
| al massimo 250 cubi e 512 px | vedi Peso |

Da file a Minecraft: `x` e rotazioni uguali, `y` diventa `24 - y`.

### Lo scultore: `crazypiece.dev.sculpt`

```java
/** Una scultura scritta in codice. */
interface SculptureRecipe { String name(); void shape(Clay clay); }

clay.bone("jaw", "head", 0, 25.6f, -1).rest(16, 0, 0)
    .of(CREAM).box(0, 24.6f, -3.4f, 4, 1, 5)
    .of(CLAW).puff(-0.25f).pair(-1.3f, 25.6f, -5.4f, 1, 1, 1);          // pair: anche a specchio
clay.of(HAIR).strand("lock", "head", ...);                               // una ciocca che può ondeggiare

/** Il colore di un punto del corpo. Riceve la posizione vera, quindi un disegno passa da un cubo all'altro senza stacchi. */
interface Material { int color(Vector3f at, Vector3f normal, Random random); }
```

Chi scrive la ricetta sceglie **forme e materiali**. Lo scultore fa il resto da solo: dispone la texture, la dipinge due pixel per unità, scurisce le
pieghe guardando i cubi vicini, separa ciò che brilla.

`gradlew sculpt -Pscultura=<nome>` scrive i file **e un foglio di foto**: quattro lati, primo piano, in posa. Non apre Minecraft: nel
prototipo ci mette due secondi. È questo a rendere possibile il dettaglio: si guarda, si corregge e si riguarda decine di volte, senza
toccare il limite di una sola istanza.

**Mai due padroni.** Lo scultore segna i file che scrive e si rifiuta di riscriverne uno senza quel segno. Per passare un modello a Blockbench si
cancella la ricetta e si toglie il segno.

## Come si scolpisce

1. **Riferimenti.** Dalla scheda del frutto: capitolo, forma, vestiti. Ciò che non è verificato si scrive.
2. **Sagoma** con 15-20 cubi. Si guarda il foglio in nero: se non si riconosce, non si aggiunge altro.
3. **Volumi**: muscoli, vestiti, muso. Qui si inclinano i pezzi.
4. **Volto**: metà del tempo. Le sopracciglia decidono l'espressione.
5. **Dettagli che si muovono**: ciocche, coda, orecchie, lembi di stoffa.
6. **Materiali**, poi una foto accanto alla versione di prima.

Il prototipo ha già insegnato due cose. Le sopracciglia inclinate dal lato sbagliato facevano un leopardo triste. Le spalle quadrate da cinque
pixel lo facevano sembrare un orso: abbassarle verso l'esterno e stringere la vita ha contato più di tutti i cubi piccoli.

## Peso

Limite: dieci corpi scolpiti in vista aggiungono al massimo 1 ms al `p95`, rispetto a dieci giocatori con la skin. Si misura con
`gradlew runCheckLoad -Pload=sculptures`, da solo. Misurato il 23 dicembre 2026 su questo PC, tre giri alternati:

| Dieci in vista | Media | `p95` nei tre giri |
| --- | --- | --- |
| leopardi, un osso per ogni cubo inclinato | 3,3 ms | 4,4 / 4,3 / 4,4 ms |
| skin, stessa prova | 1,4-1,5 ms | 1,9 / 1,7 / 1,6 ms |
| leopardi, cubi fusi e corpo pieno | 2,3-2,5 ms | 3,9 / 2,8 / 2,7 ms |
| skin, stessa prova | 1,5-1,6 ms | 2,0 / 1,8 / 1,7 ms |
| leopardi, con i gesti delle mosse corretti | 2,2-2,3 ms | 2,7 / 3,0 / 2,8 ms |
| skin, stessa prova | 1,4-1,5 ms | 1,9 / 1,7 / 1,7 ms |

Il leopardo sta **sul limite**: nell'ultima prova aggiunge 0,8, 1,3 e 1,1 ms, in media circa 1,1.
Un corpo che si vede in gruppo, come un marine, deve avere molti meno cubi.

## Ordine di lavoro

| # | Passo | Dipende da |
| --- | --- | --- |
| 1 | **Fatto.** Un corpo scolpito in gioco: leopardo ibrido | |
| 2 | **Fatto.** Strati e prima persona | 1 |
| 3 | Lo scultore in `src/dev` | |
| 4 | **Quasi fatto.** Leopardo a quattro zampe e movimenti | 1 |
| 5 | Personaggi e combattenti | 1, 3 |
| 6 | Guida e altri corpi | 2, 4 |

### 1. Un corpo scolpito in gioco

- **File:** nuovi `client/sculpture/Sculpture`, `Clump`, `SculptedModel`, `Costumes`, `Motion`; modificati `PlayerRendererMixin`,
  `LivingEntityRendererMixin`, `LeopardView`, `LeopardModel`, `BlackArms`. Si prova con `gradlew runCheckLeopard -Pparte=sculpted`.
- [x] Le stesse coordinate del file: gli angoli di tutte le facce disegnate, a meno di 0,001 pixel.
- [x] Artigli, balzo e Ruota muovono il corpo scolpito. Un oggetto in mano sta nella mano.
- [x] Un altro giocatore accanto, senza forma, conserva la sua skin.
- [x] Peso misurato, come sopra.

### 2. Strati e prima persona

- **File:** `BlackArms`, `LeopardView.drawArm`, `PlayerRendererMixin.renderHand`.
- [x] In prima persona si vede il braccio scolpito, con gli artigli, fermo e durante una mossa. Si prova con `-Pparte=hand`.
- [x] Armatura nera senza buchi, in terza e in prima persona: sui corpi scolpiti `BlackArms` usa un nero pieno.
- [x] L'armatura indossata, zucche e teste comprese, non si vede quando il corpo diventa un altro: lo ha deciso federico il 23 dicembre 2026.
  Protegge ancora. L'elenco delle forme è `Form.hidesArmor`: una trasformazione nuova va aggiunta lì. Si prova con `-Pparte=armor`.
- [x] Ghiaccio e cera (`FrozenView`) coprono il corpo intero. I tagli di Ope (`OperatedView.SCULPTED`) sono misurati sul leopardo: un corpo con
  un'altra corporatura avrà bisogno dei suoi. Si prova con `-Pparte=states`.
- [x] Muco: addosso a una vittima è solo un effetto. Lo strato è di chi ha il frutto di Trebol, e i pezzi della Bara Bara di chi ha quello: su un
  corpo scolpito non capitano.

### 3. Lo scultore

- **File:** nuovi in `src/dev/.../sculpt`: `Clay`, `Material`, `Painter`, `Atlas`, `Photo`, `SculptureRecipe`, `LeopardSculptures`; attività `sculpt` in
  `build.gradle`, un `JavaExec` senza Minecraft. Si parte da `docs/modelli/Sculpt.java`, riscritto pulito.
- [ ] La ricetta riscrive gli stessi file, byte per byte, due volte di seguito.
- [ ] Ognuno dei quattro limiti, violato apposta, ferma la scrittura e dice dove. Un file senza segno non viene toccato.
- [ ] Piani ritagliati spessi zero, per i capelli: nel prototipo non ci sono.

### 4. Leopardo a quattro zampe

![Il leopardo intero in gioco: fermo, al galoppo, in balzo e mentre sbrana](leopardo_intero_in_gioco.png)

- **File:** nuovo `client/leopard/LeopardGait`; `leopard_beast.geo.json` e `.png`; ricetta in `SculptBeast.java`. Si prova con `-Pparte=paws` e
  `-Pparte=states`.
- [x] Passo, galoppo, balzo e la preda sbranata, in `LeopardGait`. Coda, orecchie e mascella si muovono.
- [x] Le zampe davanti sono `right_arm` e `left_arm`, quelle dietro `right_leg` e `left_leg`: così Armatura nera, prima persona, oggetti e tagli di
  Ope funzionano senza codice nuovo. Vale per ogni bestia futura. `HumanoidModel` le rimette dove le ha un uomo, e `SculptedModel.settle` le
  riporta al loro posto subito dopo la posa.
- [x] La misura di un corpo sta in `Costumes`: il leopardo è 1,75 perché il giocatore, in quella forma, è dimezzato.
- [x] Dieci in vista aggiungono al `p95` -0,1, 0,2 e 1,3 ms, in media circa 0,5. Nella stessa prova l'ibrido aggiunge 1,0, 1,7 e 1,5, circa 1,4.
- [x] Sparito `LeopardModel.beast`. La coda che si allunga nella Presa resta dov'è.
- [ ] Kami-e Bushin riceve un corpo suo, più snello, come chiede `leopard.md`.

### 5. Personaggi e combattenti

- [ ] Marine, ufficiale e pirata: berretto, cappotto sulle spalle, bandana, capelli. Il cappotto ondeggia.
- [ ] Venti combattenti in vista pesano come in `progetti/FASI_6_7_8.md`, passo 9.

### 6. Guida e altri corpi

- [ ] "Come si scolpisce" entra in `guide/GUIDA_FRUTTI.md`.
- [ ] Poi, in ordine di quanto cambiano: Venom Demon, armatura di cera, Boundman. Le Zoo Zoo delle prossime ondate nascono già scolpite.

## Restano fuori

- **Oggetti e spade**: hanno già il formato di Minecraft, che Blockbench scrive da solo.
- **Superfici curve**: Minecraft è fatto di cubi. Lame e molle continuano a usare `Solid`.
- **Strutture e navi**: fase 10.

## Da verificare

- **L'aspetto di Lucci** viene da immagini dell'anime a Enies Lobby e da qualche disegno di fan, non dalle tavole. Va confrontato con il capitolo
  349. Il tatuaggio su tutte e due le spalle è un'ipotesi: le immagini ne mostrano una alla volta.
- Che Blockbench apra il file senza correzioni: sul PC non è installato.

**Da non rifare:** `SculptedModel` non deve ridefinire `setupAnim`. Player Animation Library si aggancia al metodo ponte di `PlayerModel`, e una
sottoclasse con il proprio lo salta: braccia e gambe restano ferme e in prima persona si guarda da dentro la testa. È successo al passo 1.
