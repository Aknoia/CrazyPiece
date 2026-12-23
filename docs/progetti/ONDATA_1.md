# Ondata 1: progetto dei cinque frutti

Progetto per l'ondata 1 di `ROADMAP.md`: Gomu Gomu, Ope Ope, Goro Goro, Hie Hie e Neko Neko modello leopardo. La Mera Mera
c'è già. **Tutti e cinque sono in gioco.** Per il lavoro su ogni frutto vale `guide/GUIDA_FRUTTI.md`;
qui c'è ciò che la guida non può sapere.

**In breve.** Ogni frutto ha un suo pacchetto con le sue meccaniche. In comune restano solo sette pezzi piccoli, ognuno
padrone di un dato, e ciascuno si costruisce insieme al primo frutto che lo usa. Ordine: prova del braccio di gomma, base,
Goro, Hie, Gomu, leopardo, Ope.

**Come leggere le fonti.** ✔ indica un capitolo trovato in un riassunto. "Da verificare" indica una mossa che risulta
esistere, ma con capitolo o dettaglio non confermato. Ho letto risultati di ricerca sulle pagine della wiki, non le tavole
del manga: prima del codice ogni riga va ricontrollata. Danni, distanze e ricariche sono **proposte mie** da bilanciare.

## A che punto siamo

| Passo | Stato | Esito |
| --- | --- | --- |
| 0. Braccio | fatto | Scelto il **tubo**, un livello di disegno nostro: il pugno resta giusto a 3, 8 e 14 blocchi, in prima e terza persona, e l'Haki lo copre di nero. Scartato l'osso scalato, che allunga anche il pugno e sporge dietro |
| 1. Base | fatto | Mera spostata sui pezzi comuni |
| 2. Goro | fatto | Otto mosse, corpo, cuore, Amaru, 16 effetti. `runCheckGoro`: 48 prove su 48, poi 5 su 5 rientrando nel mondo |
| 3. Hie | fatto | `runCheckHie`: 54 prove su 54. Dopo il rientro nel mondo il ghiaccio c'è ancora tutto, poi si scioglie da solo e l'acqua torna |
| 4. Gomu | fatto | Dieci mosse e tre marce. `runCheckGomu`: 50 su 50, compreso il fulmine che fa 0 e il pugno a segno a 3, 8 e 13 blocchi |
| 5. Leopardo | fatto | Otto mosse e tre forme: aggiunte Kami-e Bushin e Sbranata. `runCheckLeopard`: 46 su 46 |
| 6. Ope | fatto | Nove mosse, Room, parti staccate, cuore. `runCheckOpe`: 44 su 44, compresa la Room contro un Rogia, anche con Sodium, Iris e Create |
| 7. Insieme | fatto | Peso misurato e prove vecchie ripetute, vedi "Peso degli effetti" |

Che cosa è cambiato rispetto al progetto:

- `Power` non esiste: a ogni voce di `DevilFruit` bastano l'elenco delle mosse e il metodo che registra il corpo;
- `RogiaBody` è una classe, perché ricorda quando ha mostrato l'ultimo effetto;
- il cuore che riparte sta in `GoroBody`, senza una classe sua. Chi cade resta sul posto, altrimenti il contraccolpo lo portava a 6
  blocchi e la scossa, che ne copre 4, non arrivava a chi l'aveva ucciso;
- le braccia nere dell'Haki non si vedevano in prima persona durante una mossa: corretto insieme alla prova del braccio;
- la prova del braccio e `runCheckArm` non ci sono più: li ha sostituiti `Stretch`, che disegna l'arto vero;
- **la Room non è un'entità.** È un dato di chi l'ha aperta, e ogni client disegna la sfera da quello. Così non serve un effetto
  continuo su un'entità, né uno slot nuovo, e pesa quasi niente. In cambio si chiude se chi l'ha aperta ne esce;
- le parti staccate valgono per giocatori e mob dal corpo umano. Gli altri perdono la capacità, ma si vede solo il taglio;
- `Relocate.swap` scambia due corpi solo se c'è posto per tutti e due;
- Gamma Knife non toglie i colori allo schermo: fa sentire il colpo con suono e scossa, solo ai due coinvolti;
- il leopardo usa forme senza durata e perde la vita in più quando torna umano, senza morire;
- il Gear 2 blocca le cure: a stomaco pieno la vita tornava più in fretta di quanto la marcia la consumasse.

## Come si giocano

| Frutto | Stile in una frase | Si muove | Difende | Il suo limite |
| --- | --- | --- | --- | --- |
| Mera (c'è già) | Padrone del campo, chiude e colpisce da lontano | poco | Rogia di fuoco | la lava |
| **Goro** | Assassino: sceglie un punto lontano, colpisce e non è più lì | scatto istantaneo | Rogia di fulmine, riparte dopo la morte | la gomma |
| **Hie** | Architetto: trasforma il terreno, blocca, poi rompe chi è bloccato | cammina sull'acqua | Rogia di ghiaccio, muri | il fuoco scioglie ciò che costruisce |
| **Gomu** | Pugile elastico: la distanza del colpo è anche il suo modo di muoversi | si aggancia e si lancia | i colpi contundenti non lo toccano | tagli e punte |
| **Leopardo** | Predatore: sceglie una preda, la raggiunge e la tiene | corsa e balzi | corpo più robusto | nessun attacco a distanza |
| **Ope** | Chirurgo: fuori dalla stanza vale poco, dentro decide dove sta ogni cosa | scambi di posto | sposta il colpo o sé stesso | la stanza si consuma |

I casi che rischiano di somigliarsi:

- **Goro e Mera** sono Rogia che colpiscono da lontano. Mera riempie un'area che dura. Goro colpisce un punto solo, subito.
- **Goro e Ope** si spostano all'istante. Goro va dove guarda, sempre. Ope scambia due cose, e solo nella stanza.
- **Gomu e leopardo** stanno in mischia. Gomu colpisce da 12 blocchi. Il leopardo deve arrivare addosso, poi non molla.

## Che cosa blocca l'ondata oggi

| Che cosa | Dove |
| --- | --- |
| Un effetto continuo vive solo su un essere vivo, ma la Room resta ferma nel mondo | `Fx.hold`, `FxHoldView` |
| `progetti/EFFETTI.md` mette la Room nello slot `AURA`, che ora è del rivestimento del re: una spegnerebbe l'altro | `Haki`, `FxSlot` |
| Qualsiasi effetto nello slot `STATUS` stende il corpo a terra: un congelato cadrebbe come uno svenuto | `HakiView.isDown` |
| Lo svenimento toglie lo slot `STATUS` quando finisce, anche se nel frattempo lo usa altro | `Unconscious.wake` |
| `Ongoing` si perde alla chiusura del server: un blocco provvisorio resterebbe per sempre | `Ongoing` |

## Le due forme confrontate

|  | A. Un pacchetto per frutto e pezzi comuni piccoli (scelta) | B. Motore unico di abilità |
| --- | --- | --- |
| Idea | Il frutto scrive le sue meccaniche e chiama i pezzi che gli servono | Ogni mossa è una somma di componenti (scatto, proiettile, area, stato) descritta con dati |
| Chi possiede lo stato | Il pezzo: la forma sta in `Forms`, la stanza nella sua entità, il ghiaccio nel suo blocco | Un solo `FruitState` con dentro forma, stanza, arto, cuore rubato |
| Aggiungere un frutto | Un pacchetto nuovo e una riga in `DevilFruit` | Dati nuovi, e quasi sempre un componente nuovo nel motore |
| Che cosa deve sapere chi scrive una mossa | `Move`, `Hits`, `Fx` e il pezzo che usa | Tutti i componenti e come si combinano |
| Unicità dei frutti | Ogni frutto può fare cose che gli altri non sanno fare | I frutti diventano combinazioni degli stessi mattoni |
| Costo | Qualche riga simile fra frutti | Un motore da progettare prima di avere un frutto |
| Rischio | Un pezzo comune cresce troppo | 149 frutti piegati a un modello scelto dopo averne visti sei |

Vince A. B va contro la direttiva 2: Room, arto elastico e ghiaccio non hanno mattoni in comune. In A ogni stato ha un solo
padrone e un frutto si toglie cancellando il suo pacchetto.

## Pezzi e responsabilità

```text
crazypiece.fruit          DevilFruit, Power, RogiaBody, Forms
crazypiece.combat         Helpless, Wound, Relocate
crazypiece.fx             FxHolds su ogni entità, parte "reach"
crazypiece.fruit.goro     GoroMoves, GoroFx, Lightning, HeartRestart
crazypiece.fruit.hie      HieMoves, HieFx, MeltingIce, Frozen, IceWalk
crazypiece.fruit.gomu     GomuMoves, GomuFx, RubberBody, Stretch
crazypiece.fruit.leopard  LeopardMoves, LeopardFx, TailGrip
crazypiece.fruit.ope      OpeMoves, OpeFx, Room, Severed, StolenHeart
crazypiece.client         gomu/StretchLayer, leopard/LeopardView, ope/SeveredView
```

I nomi sono proposte. La colonna "nasce con" evita di costruire basi che nessuno usa ancora.

| Pezzo | Possiede | Nasce con | Lo riuserà |
| --- | --- | --- | --- |
| `Power` | mosse, effetti e regole passive di un frutto | base | tutti |
| `RogiaBody` | la regola "i colpi lo attraversano" | base | i Rogia |
| `Helpless` | chi è fermo e non può agire | Hie | ondata 5 |
| `Relocate` | lo spostamento istantaneo sicuro | Goro | Ope, ondata 6 |
| `Forms` | la forma attiva | Goro (Amaru) | Gomu, leopardo, tutti gli Zoo Zoo |
| `Wound` | se un colpo è contundente, da taglio o da punta | Gomu | ondata 2 |
| parte `reach` | l'effetto lungo quanto la distanza | Goro | raggi e fili |

### Frutto

```java
/** Che cosa dà un frutto. Lo stato resta nei pezzi del frutto, non qui. */
public interface Power {
    List<Move> moves();                              // sempre tutte: una forma le cambia, non le nasconde
    default void register(IEventBus gameBus) {}      // le regole passive
}
```

- `DevilFruit` prende nome, id dell'oggetto e `Power`. `DevilFruits` registra oggetti, scheda creativa e regole passive
  scorrendo `values()`. La Mera passa di qui nello stesso passaggio e le righe a mano spariscono.
- **Le mosse non dipendono dalla forma.** Con il Gear 2 acceso il Pistol diventa un Jet Pistol nello stesso posto della
  barra. Così le caselle rapide non si svuotano e i tasti restano gli stessi.
- `CrazyPieceClient` continua a caricare in anticipo gli effetti, con una riga per frutto.

### Corpo da Rogia

```java
/** I colpi attraversano il corpo, tranne Ambizione, agalmatolite e ciò che vince su quell'elemento. */
public record RogiaBody(DevilFruit fruit, FxCue passing, Predicate<DamageSource> beatenBy, Predicate<DamageSource> harmless) {
    public void register(IEventBus gameBus);
}
```

Prende il codice di `FireBody`, che resta solo con ciò che è del fuoco (spegnersi). La regola è della classe Rogia e quindi
si condivide. Che cosa succede quando il colpo passa è diverso per ogni frutto.

### Chi è fermo

```java
/** Uno stato che toglie ogni azione. Se ne ha uno alla volta: il nuovo sostituisce il vecchio. */
public abstract class Helpless extends MobEffect {
    public static boolean is(LivingEntity who);
    public static void apply(LivingEntity victim, Helpless state, int ticks);   // accende anche lo slot STATUS
    protected abstract FxCue cue();
}
```

`Unconscious` e `Frozen` lo estendono. `Moves`, `Haki`, `Observation` e `LivingEntityMixin` chiedono a `Helpless`. `HakiView`
stende il corpo solo per lo svenimento, guardando quale effetto c'è nello slot. Contro un giocatore gli stati durano poco e
non si possono ripetere subito: stare fermi per molto non è un gioco.

### Forme

```java
public enum Form { NONE, GEAR_SECOND, GEAR_FOURTH, AMARU, LEOPARD_HYBRID, LEOPARD_BEAST; /* attributi, effetto nello slot FORM */ }

public final class Forms {
    public static Form of(LivingEntity owner);                  // visibile a tutti, non salvata
    public static void set(LivingEntity owner, Form form);      // toglie attributi ed effetto di prima, mette i nuovi
}
```

La forma torna `NONE` da sola con morte, uscita, mare e frutto tolto: un solo controllo in `Forms`, non uno per frutto. La
misura usa gli attributi di Minecraft, `SCALE` compreso, così corpo e area colpibile restano d'accordo.

### Pezzi di un solo frutto

- **`Room`** è un'entità invisibile e mai salvata, con centro, raggio e proprietario. L'effetto le sta addosso, quindi lo vede
  anche chi arriva dopo. `Fx.hold` e `FxHoldView` passano da `LivingEntity` a `Entity`. Una stanza a testa: aprirne un'altra
  chiude la prima.
- **`MeltingIce`** è un blocco che ricorda da solo se sotto c'era acqua o aria, e si scioglie con il proprio tick
  programmato, come il ghiaccio di Frost Walker. Il tick lo salva Minecraft con il chunk, quindi un crash non lascia ghiaccio
  eterno. Prende il posto **solo di aria e acqua ferma**: nessuna costruzione viene mai sostituita e nessun oggetto cade.
- **`Stretch`** dice quale arto è allungato, verso dove e da quando. È visibile a tutti e serve a disegnare l'arto.

### Il braccio di gomma

| Modo | Pro | Contro |
| --- | --- | --- |
| Scalare l'osso con l'animazione | La libreria sa farlo | A 12 blocchi il pugno si deforma quanto il braccio, circa 16 volte. La lunghezza è fissa nel file |
| Modello 3D nell'effetto Photon | Facile da orientare | Non ha la skin, la manica né il braccio nero dell'Haki |
| **Livello di disegno nostro (proposto)** | Usa la skin, si allunga solo il braccio, il pugno resta giusto e riceve il nero | Codice nuovo, da provare in prima persona |

Il terzo modo assomiglia a `BlackArms`, che già disegna sopra le braccia. **Va provato per primo**: è il punto meno certo di
tutta l'ondata. Se non funziona si passa al modello 3D, senza toccare il server, perché `Stretch` resta uguale.

## Goro Goro, Rogia (Enel)

**Firma visiva.** Bianco azzurro `#EAF6FF`, azzurro elettrico `#6FC8FF`, giallo pallido `#FFF0A0`. Linee spezzate che durano
2-4 tick. Prima il lampo, poi il tuono. Lascia bruciature ramificate e scintille.

| Mossa | Nome nel codice | Capitolo | Come si usa | Misure nella mod |
| --- | --- | --- | --- | --- |
| Passo del fulmine (nome mio) | `lightning_step` | 265 ✔ appare alle spalle in un istante | Tocco: arriva dove guarda, dietro il bersaglio se c'è | 24 blocchi, 3 s |
| Vari | `vari` | da verificare | Carica: scarica dalle mani, da 1 a 200 milioni di volt | 5 blocchi, 2,5 s |
| Kari | `kari` | da verificare | Tocco: lampo che scalda l'aria e spazza fuoco e proiettili | raggio 6, 8 s |
| El Thor | `el_thor` | da verificare | Carica: colonna dal cielo, oppure raggio in avanti se mira in alto | 64 blocchi, raggio 3, 12 s |
| Hino | `hino` | da verificare, 30 milioni | Aquila veloce che piega verso il bersaglio | 40 blocchi, 7 s |
| Kiten | `kiten` | contro Zoro, da verificare | Bestia che corre sul terreno e sale i gradini, un muro la ferma | 25 blocchi, 8 s |
| Jamboule | `jamboule` | da verificare, 60 milioni | Drago che attraversa tutti in linea | 34 blocchi, 14 s |
| Amaru | `amaru` | da verificare, 200 milioni | Forma: gigante di fulmine, lento e con scariche più forti | 20 s, 90 s |

**Corpo.** I colpi passano e il corpo si ricompone (275 ✔, 280 ✔). **Il cuore riparte** (275 ✔): un colpo mortale lo lascia a
terra e dopo un attimo si rialza, una volta ogni 10 minuti e mai se il mare lo indebolisce. Prende il posto della morte.

**Limiti.** La gomma non conduce il fulmine (279 ✔, 280 ✔): contro un Gomu fa danno solo in mischia. Hino, Kiten e Jamboule
nascono dai tamburi sulla schiena: l'effetto li mostra durante la mossa, non sono un oggetto.

**Effetti**

- *El Thor:* cerchio a terra e aria che si carica (12 tick), colonna `reach` in tre strati (anima bianca, guaina azzurra, rami),
  onda bassa, detriti, bruciatura ramificata, tuono in ritardo con la distanza, scossa.
- *Passo:* sagoma bianca che resta 3 tick, linea spezzata fra partenza e arrivo, scintille all'arrivo. Niente nubi.
- *Hino, Kiten, Jamboule:* tre sagome 3D diverse per forma e andatura, fatte di rami di fulmine, più il colpo di tamburo.
- *Amaru:* corpo ingrandito con texture elettrica propria e archi fra le spalle. In prima persona solo le braccia.

**Peso misurato** (`runCheckLoad`, p95 del fotogramma, scena vuota 1,3-1,4 ms): El Thor 2,7 ms, la sua carica 3,9, Amaru 2,5, tutti
gli altri sotto 2,8. Amaru aggiunge circa 1,1 ms alla scena vuota e resta nel limite delle forme.

**Non verificato:** i capitoli delle sette mosse segnate sopra e l'aspetto del frutto, che nella mod è provvisorio.

**Fuori:** Raigo (294 ✔, 295 ✔), Mamaragan e Deathpiea (285 ✔) usano l'Arca Maxim. Tornano quando ci saranno le navi. Sango
non è comparsa nelle ricerche: va verificata prima di aggiungerla.

## Hie Hie, Rogia (Kuzan)

**La scheda aggiornata è `frutti/hie.md`**, con due capitoli trovati dopo: Ice Time Capsule al 397 e Pheasant Beak forse al 572.

**Firma visiva.** Bianco ghiaccio `#F2FBFF`, celeste `#A9DDF0`, blu profondo `#2F6C93`. Forme solide e sfaccettate, crescita a
scatti e poi immobilità. Lascia ghiaccio vero, nebbia bassa e brina.

| Mossa | Nome nel codice | Capitolo | Come si usa | Misure proposte |
| --- | --- | --- | --- | --- |
| Ice Age | `ice_age` | 319 ✔, 553 ✔ | Carica: gela acqua e suolo ad anelli, chi è a terra resta bloccato | raggio 8-24, 30 s |
| Ice Time | `ice_time` | 320 ✔ Robin, 321 ✔ Rufy | Tocco: congela chi tocca | 3 blocchi, 12 s |
| Ice Time Capsule | `ice_time_capsule` | contro Saul, da verificare | Onda sul terreno che congela il primo che incontra | 16 blocchi, 10 s |
| Ice Saber | `ice_saber` | 320 ✔ | Fendente con una lama fatta d'erba e ghiaccio, che si rompe | 4 blocchi, 3 s |
| Ice Ball | `ice_ball` | 567 ✔ | Chiude in una sfera un bersaglio lontano, ma la forza la rompe | 12 blocchi, 14 s |
| Ice Block: Partisan | `partisan` | 567 ✔ | Carica: 1-6 lance sospese che partono una dopo l'altra | 32 blocchi, 7 s |
| Ice Block: Pheasant Beak | `pheasant_beak` | contro Ace, da verificare | Carica: grande fagiano che lascia una scia di ghiaccio | 40 blocchi, 25 s |

**Corpo.** I colpi lo mandano in pezzi e lui si ricompone (320 ✔). Camminando gela l'acqua sotto i piedi, se non è accovacciato.

**Congelato.** Il congelato è vivo ma fermo. Un colpo forte lo rompe: danno moltiplicato e fine dello stato. Nel manga la
statua va in frantumi e la persona muore; qui sarebbe una morte certa al primo tocco, quindi **è una differenza voluta**.
Durata proposta: 6 s contro i mob, 2 s contro i giocatori. L'Haki del re ferma il congelamento (Garp, da verificare).

**Limiti.** Il fuoco scioglie il ghiaccio e il Pheasant Beak si annulla con il Kyokaen della Mera (572 ✔: Ace ferma una massa di
ghiaccio con un muro di fuoco). Nel manga il mare resta gelato più di una settimana; qui si scioglie in 3-5 minuti, per non
rovinare i mondi.

**Effetti**

- *Ice Age:* il fronte avanza insieme ai blocchi veri, un anello per tick. Cristalli 3D sul bordo, brina sul suolo solido, nebbia
  bassa, un solo suono che si allarga e gli scricchiolii dopo. Limite di blocchi per tick, così il server non si blocca.
- *Ice Time:* brina che sale dal punto toccato in 8 tick, guscio traslucido sul corpo, respiro che si ferma. Rottura in schegge.
- *Partisan e Pheasant Beak:* modelli 3D, non particelle. Schegge e polvere all'impatto, blocchi di ghiaccio dove arrivano.

**Fuori:** Phalanx, Avalanche e Ice Star, che risultano solo nei videogiochi. Ice Glove, non trovato nelle ricerche.

## Gomu Gomu, Zoo Zoo mitologico creduto Paramisha (Rufy)

**Firma visiva.** Color pelle della skin, rosso `#D8342B`, bianco dell'aria `#F4F4F4`. Quasi niente particelle: contano arto,
compressione e contraccolpo. Lascia crepe rotonde e polvere. Gear 2: vapore rosato. Gear 4: nero dell'Armatura con fiamme.

| Mossa | Nome nel codice | Capitolo | Come si usa | Gear 2 |
| --- | --- | --- | --- | --- |
| Pistol | `pistol` | 1 ✔ | Carica: pugno da 6 a 14 blocchi, più tiri più va lontano | Jet: senza carica |
| Gatling | `gatling` | 30 ✔, 65 ✔ | Tieni premuto: raffica a ventaglio | Jet: più fitta (da verificare) |
| Bazooka | `bazooka` | 65 ✔ | Carica: due mani, poco danno in più e grande spinta | Jet, 418 ✔ |
| Muchi | `muchi` | da verificare | Calcio a frusta che spazza a mezzo cerchio | più veloce |
| Rocket | `rocket` | 2, da verificare | Si aggancia a un blocco o a un nemico e si lancia lì | più veloce |
| Fusen | `fusen` | 260 ✔ | Tieni premuto: si gonfia, rimanda i proiettili, attutisce la caduta | uguale |
| Gigant Pistol | `gigant_pistol` | Gear 3, 403 o 421 | Carica lunga: pugno enorme, poi resta piccolo e debole | uguale |
| Gear Second | `gear_second` | 387 ✔ | Forma: più veloce, consuma la vita piano | |
| Gear Fourth | `gear_fourth` | 784 ✔ | Forma Boundman: rimbalza, vola a balzi | |
| Kong Gun | `kong_gun` | 784, da verificare | Carica: solo in Gear 4, il pugno rientra nel braccio e parte | |

**Corpo.** I colpi contundenti non fanno danno, il fulmine nemmeno (279 ✔). Tagli, punte e Haki sì. Le cadute rimbalzano.
`Wound` decide dal tipo di danno e dall'arma: pugno e caduta sono contundenti, spada e ascia tagliano, freccia e tridente pungono.

**Limiti.** Il Gear 2 consuma la vita. Dopo la Gigant Pistol si resta piccoli per qualche secondo. Il Gear 4 vuole l'Haki
dell'armatura attivo; quando finisce, Haki ed energia restano fuori uso per un po' (durata da verificare).

**Effetti**

- *Pistol:* il braccio si tende all'indietro, parte in 3 tick, si ferma un tick sul colpo e torna in 5. Un anello d'aria al
  polso e uno sul bersaglio. Suono di elastico, poi schiocco.
- *Gatling:* 2 braccia vere e le altre come scie sfocate, per non disegnare venti arti.
- *Rocket:* il braccio resta agganciato mentre il corpo vola, con linee di velocità ai lati.
- *Gear Second:* pelle arrossata, vapore, contorno più luminoso. Vapore scarso in prima persona.
- *Gigant Pistol:* lo stesso `Stretch` con larghezza 5; ombra a terra prima dell'impatto e crepa larga.
- *Gear Fourth:* livello nero dell'Armatura su braccia e gambe, busto gonfio, fiamma bianca sulle spalle, rimbalzo da fermo.

**Fuori:** Gear 5 (1044 ✔), che è il risveglio.

## Neko Neko modello leopardo, Zoo Zoo (Lucci)

**Firma visiva.** Giallo ocra `#D9A441`, marrone scuro `#3A2716`, rosso `#A3231F` per i graffi. Nessuna energia: pelo, muscoli,
tagli d'aria sottili. Lascia tre solchi paralleli.

Il manga mostra poche mosse solo del frutto: quasi tutte quelle di Lucci sono Rokushiki. Le righe senza nome proprio hanno un
nome descrittivo mio e copiano un gesto mostrato.

| Mossa | Nome nel codice | Capitolo | Come si usa | Misure proposte |
| --- | --- | --- | --- | --- |
| Forma ibrida | `leopard_hybrid` | 349 ✔ | Forma: più grande, artigli, coda | finché vuole |
| Forma leopardo | `leopard_beast` | da verificare | Forma: quattro zampe, la più veloce, solo morso e balzo | finché vuole |
| Artigli | `leopard_claws` | 349 ✔ le unghie affilate | Tre colpi; dopo il terzo la preda è segnata e lui le corre incontro più veloce | 3,5 blocchi, 2 s |
| Balzo | `leopard_pounce` | da verificare | Carica: salta sulla preda e la butta a terra | 14 blocchi, 7 s |
| Morso | `leopard_bite` | da verificare, alla spalla di Rufy | Si attacca alla preda e resta su di lei finché premi | 2,5 blocchi, 9 s |
| Presa di coda | `tail_grip` | prima del Rokuogan, da verificare | Avvolge e trattiene: la preda non può allontanarsi | 4 blocchi, 12 s |

In forma umana le ultime quattro non partono e un messaggio dice quale forma serve. Un solo tasto basta per combattere: in
ibrida si usano tutte, da leopardo solo balzo e morso.

**Corpo.** Più vita, forza e velocità in ibrida; velocità e salto da leopardo, con un corpo basso che passa in un blocco. Nessuna
immunità: è l'unico dell'ondata che i colpi li prende tutti.

**Effetti**

- *Trasformazione:* 12 tick. Il corpo cresce a scatti, il pelo appare da mani e schiena, le ombre si allungano. Niente nuvola che
  nasconde: il cambio si deve vedere.
- *Ibrida:* testa, coda e artigli come modelli sopra il corpo, pelo macchiato sulla skin. Funziona con le animazioni già pronte.
- *Leopardo:* modello intero a quattro zampe al posto del giocatore. Prima persona con le zampe.
- *Artigli e balzo:* tre archi sottili, polvere alla partenza e all'arrivo. *Presa:* la coda avvolge davvero il bersaglio.

**Fuori:** Shigan, Rankyaku e Rokuogan arrivano con la fase 5 e useranno la forma ibrida. Il risveglio (1069, da verificare), con
recupero e criniera di fiamme scure, resta con gli altri risvegli.

## Ope Ope, Paramisha (Law)

**Firma visiva.** Azzurro `#5CC8E8`, bianco freddo `#EAFBFF`, viola scuro `#2B1B4D` per i raggi gamma. Linee pulite e geometria:
sfera, cubi, tagli perfetti. Non lascia segni, perché taglia senza ferire.

| Mossa | Nome nel codice | Capitolo | Come si usa | Misure proposte |
| --- | --- | --- | --- | --- |
| Room | `room` | 504 ✔ | Carica: più tieni, più è grande. Di nuovo per chiuderla | raggio 8-24, consuma la riserva |
| Shambles | `shambles` | 505 o 506, 768 ✔ | Scambia sé con ciò che guarda; da accovacciato, i due bersagli scelti | nella stanza, 1,5 s |
| Amputate | `amputate` | da verificare | Taglio con la spada: stacca braccia o gambe, senza danno | nella stanza, 8 s |
| Takt | `takt` | contro il G-5, da verificare | Tieni premuto: solleva e lancia esseri, proiettili e blocchi caduti | nella stanza, 9 s |
| Mes | `mes` | 662 ✔ | Toglie il cuore a chi tocca; di nuovo lo stringe da lontano | 3 blocchi, 40 s |
| Injection Shot | `injection_shot` | 768 ✔ | Affondo dritto con la spada | 6 blocchi, 5 s |
| Counter Shock | `counter_shock` | 781 ✔ | Scossa con le due mani | 3 blocchi, 8 s |
| Radio Knife | `radio_knife` | 759 ✔, 760 ✔ | Come un taglio, ma le parti non si riattaccano per molto | nella stanza, 25 s |
| Gamma Knife | `gamma_knife` | 781 ✔ | Danno dentro il corpo, ignora armatura e scudo | nella stanza, 30 s |

**Regole della stanza.** Fuori dalla Room le mosse segnate "nella stanza" non partono. La stanza resta dove è nata. Vale ciò che
si trova dentro, non da dove si guarda. Tenerla aperta consuma la riserva per le tecniche: nel manga logora chi la usa (da
verificare). Le mosse di spada vogliono una spada in mano.

**Sezionato.** Guardando alto si staccano le braccia, e la vittima non colpisce. Guardando basso si staccano le gambe, e non
cammina. Non muore. Contro i giocatori dura 3 s, con il Radio Knife 8 s.

**Cuore rubato.** Lega vittima e chirurgo per 60 s, non è un oggetto e quindi non si duplica né si perde. Finisce con la morte
di uno dei due. Nel manga stringerlo può uccidere; qui fa danno a ogni stretta. Non funziona sui boss.

**Effetti**

- *Room:* sfera con bordo luminoso, parete più scura del cielo e un velo che la percorre, fascia di luce dove tocca il terreno, un suono d'apertura e poi un
  ronzio basso. Resta accesa a lungo: deve pesare molto meno delle altre.
- *Shambles:* nei due posti compare per 2 tick un contorno azzurro e lo scambio è netto, senza fumo né volo.
- *Amputate e Radio Knife:* una linea sottile nell'aria, poi il pezzo si sposta di mezzo blocco e resta sospeso, con il taglio
  azzurro pieno. Per i mob non umani c'è solo la linea. Radio Knife aggiunge scariche sul taglio.
- *Mes:* il cubo con il cuore che batte esce dalla schiena e va in mano; il petto resta con un vuoto a forma di cubo.
- *Gamma Knife:* lama corta che vibra, all'impatto il mondo perde colore per 3 tick solo per i due, poi il colpo di tosse.

**Fuori:** K-Room, Shock Wille (1030 ✔), Puncture Wille, Silent e Anesthesia, che sono del risveglio. Lo scambio delle
personalità (661 ✔) e l'operazione dell'eterna giovinezza restano da decidere. Scan aspetta gli oggetti da nascondere.

## Come i frutti si toccano

| Incontro | Che cosa succede | Dove sta la regola |
| --- | --- | --- |
| Goro contro Gomu | Il fulmine non fa danno, neanche quello del temporale | `RubberBody`, sul tag dei fulmini di Minecraft |
| Mera contro Hie | Il fuoco scioglie `MeltingIce` e libera i congelati | `MeltingIce` e `Frozen`, sul tag del fuoco |
| Haki dell'armatura | Colpisce tutti i corpi speciali | `HitTrait`, già pronto |
| Mare | Spegne mosse, forme e Room | `Sea`, più `Forms` e `Room` |
| Room contro Rogia | Sposta il corpo e gli toglie il cuore, come a Smoker (662); i danni passano solo con Haki | `HitTrait` |

Nessun frutto conosce la classe di un altro: la regola guarda il tipo di danno. Così vale anche per i frutti futuri.

## Ordine di lavoro

Ogni passo compila e finisce con una prova. Il successivo parte solo se è verde.

| # | Passo | Prova che lo chiude |
| --- | --- | --- |
| 0 | Prova del braccio, solo in `src/dev`: 3, 8 e 14 blocchi, prima e terza persona, con e senza nero | foto; si sceglie il modo di disegnarlo |
| 1 | Base: `Power`, `RogiaBody`, registrazione in ciclo, Mera spostata | `runCheck`, `runCheckLevels`, `runCheckHaki` verdi come oggi |
| 2 | Goro: `Relocate`, `reach`, mosse, cuore, `Forms` con Amaru | mai dentro un muro; colpi che passano; morte evitata una volta sola; forma persa in mare, alla morte e all'uscita |
| 3 | Hie: `Helpless`, `MeltingIce`, `Frozen` | chiudi e riapri il mondo durante Ice Age: il ghiaccio si scioglie e l'acqua torna |
| 4 | Gomu: `Wound`, `Stretch`, mosse base, poi Gear 2, Gear 3 e Gear 4 | El Thor su un Gomu fa 0; pugno a segno a 3, 8 e 14 blocchi; ritorno normale dopo ogni Gear |
| 5 | Leopardo: modelli, presa | la preda non esce dalla presa; area colpibile giusta in ogni forma |
| 6 | Ope: `Room`, scambi, tagli, cuore | si vede entrando dopo; scambio sicuro; niente fuori dalla stanza |
| 7 | Ondata intera: scontri incrociati e peso | ogni coppia della tabella qui sopra; carico di tutti gli effetti |

Goro viene per primo perché cambia meno cose. Ope è ultimo perché usa `Relocate` e chiede il lavoro nuovo più grande.
Ogni frutto porta la sua prova automatica (`runCheckGoro` e così via), una riga in `build.gradle`, e i suoi oggetto, testi e icona.

## Peso degli effetti

Il limite resta quello della guida: `p95` sotto 10 ms a 1080p su RTX 3060 e circa 2000 particelle per mossa. In più:

| Che cosa | Limite proposto | Perché |
| --- | --- | --- |
| Room, forme, brina, segni sulla preda | 2 ms | restano accesi per minuti |
| El Thor, Pheasant Beak, Ice Age | 8 ms | grandi e vicini alla camera |
| Ice Age sul server | 200 blocchi per tick | cambiare molti blocchi insieme blocca il gioco |
| Due effetti grandi insieme | nessuno scatto oltre 50 ms | è il caso vero di uno scontro |

Si misura ogni effetto appena è pronto, con `runCheckLoad`, non alla fine.

Misure finali, una sola istanza, `p95` in millisecondi per fotogramma. La scena vuota sta fra 1,1 e 1,4, con un caso a 3,3
subito dopo la prova dei due effetti insieme.

| Che cosa | p95 | Peggiore |
| --- | --- | --- |
| Ice Age, il più pesante dei quattro frutti | 5,6 | 11,6 |
| Carica di Ice Age | 4,5 | 25,6 |
| Counter Shock, il più pesante della Ope | 2,3 | 24,9 |
| Room aperta | 1,7 | 4,2 |
| Gear 2 | 2,1 | 6,2 |
| Leopardo ibrido | 1,9 | 5,0 |
| Ice Age e El Thor insieme | 6,2 | 18,1 |

## Rischi

| Rischio | Come si affronta |
| --- | --- |
| Il braccio allungato non convince | Passo 0, prima di tutto il resto |
| Ghiaccio che rovina una costruzione | Mai al posto di blocchi solidi; rispetto della protezione dei terreni |
| Spostarsi dentro un muro o fuori dal mondo | `Relocate` è l'unico modo per farlo e rifiuta i posti non validi |
| Tre Rogia e la gomma ignorano i nemici comuni | È il manga. Si bilancia con mob che hanno Haki, nella sezione 10 della roadmap |
| Congelare, sezionare e trattenere annoiano chi li subisce | Durate brevi contro i giocatori e una pausa prima di ripetere |
| Capitoli sbagliati | Ogni riga "da verificare" si chiude nel passo del suo frutto; se non si trova, la mossa resta fuori |
| Server dedicato, due giocatori veri, Iris | Restano da provare, come per i lavori precedenti |

## Fonti

Trovate con la ricerca il 22 dicembre 2026, su onepiece.fandom.com quando non è indicato altro.

- **Goro:** [frutto](https://onepiece.fandom.com/wiki/Goro_Goro_no_Mi), capitoli [265](https://onepiece.fandom.com/wiki/Chapter_265),
  [275](https://onepiece.fandom.com/wiki/Chapter_275), [279](https://onepiece.fandom.com/wiki/Chapter_279),
  [280](https://onepiece.fandom.com/wiki/Chapter_280), [285](https://onepiece.fandom.com/wiki/Chapter_285),
  [294](https://onepiece.fandom.com/wiki/Chapter_294), [295](https://onepiece.fandom.com/wiki/Chapter_295)
- **Hie:** [frutto](https://onepiece.fandom.com/wiki/Hie_Hie_no_Mi), [discussione](https://onepiece.fandom.com/wiki/Talk:Hie_Hie_no_Mi),
  capitoli [319](https://onepiece.fandom.com/wiki/Chapter_319), [320](https://onepiece.fandom.com/wiki/Chapter_320),
  [321](https://onepiece.fandom.com/wiki/Chapter_321), [553](https://onepiece.fandom.com/wiki/Chapter_553),
  [567](https://onepiece.fandom.com/wiki/Chapter_567), [572](https://onepiece.fandom.com/wiki/Chapter_572)
- **Gomu:** [frutto](https://onepiece.fandom.com/wiki/Gomu_Gomu_no_Mi), tecniche
  [Gear 3](https://onepiece.fandom.com/wiki/Gomu_Gomu_no_Mi/Gear_3_Techniques) e
  [Gear 4](https://onepiece.fandom.com/wiki/Gomu_Gomu_no_Mi/Gear_4_Techniques), capitoli
  [1](https://onepiece.fandom.com/wiki/Chapter_1), [30](https://onepiece.fandom.com/wiki/Chapter_30),
  [65](https://onepiece.fandom.com/wiki/Chapter_65), [260](https://onepiece.fandom.com/wiki/Chapter_260),
  [418](https://onepiece.fandom.com/wiki/Chapter_418); i Gear su
  [Crunchyroll](https://www.crunchyroll.com/news/guides/2023/9/23/all-luffys-gears). Sul Gear 3 le fonti dicono 403 oppure 421.
- **Leopardo:** [frutto](https://onepiece.fandom.com/wiki/Neko_Neko_no_Mi,_Model:_Leopard),
  [Lucci](https://onepiece.fandom.com/wiki/Rob_Lucci), capitolo [349](https://onepiece.fandom.com/wiki/Chapter_349). Il morso è
  confermato solo dall'[episodio 305](https://onepiece.fandom.com/wiki/Episode_305): serve il capitolo.
- **Ope:** [frutto](https://onepiece.fandom.com/wiki/Ope_Ope_no_Mi),
  [poteri di Law](https://onepiece.fandom.com/wiki/Trafalgar_D._Water_Law/Abilities_and_Powers), capitoli
  [661](https://onepiece.fandom.com/wiki/Chapter_661), [662](https://onepiece.fandom.com/wiki/Chapter_662),
  [759](https://onepiece.fandom.com/wiki/Chapter_759), [760](https://onepiece.fandom.com/wiki/Chapter_760),
  [768](https://onepiece.fandom.com/wiki/Chapter_768), [781](https://onepiece.fandom.com/wiki/Chapter_781),
  [1030](https://onepiece.fandom.com/wiki/Chapter_1030); Room e Shambles su
  [CBR](https://www.cbr.com/one-piece-trafalgar-laws-ope-ope-fruit-explained/).
