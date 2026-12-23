# Gasu Gasu no Mi

Rogia del gas, di Caesar Clown. I capitoli vengono da pagine di wiki, non dalle tavole. Danni, distanze e ricariche sono proposte della
mod. Le meccaniche comuni stanno in `progetti/ONDATA_3.md`.

## Dati

| Campo | Valore |
| --- | --- |
| id | gasu |
| nome | Gasu Gasu no Mi |
| oggetto | gasu_gasu_no_mi |
| classe | Rogia |
| danno | gasu_gas |
| colori | #B892D6 #E9D8F5 #5B3A78 |

## Stile

Chimico pericoloso: riempie l'aria di qualcosa e poi decide se soffocarti o farla esplodere.

- **Moku** afferra con il fumo. Gasu non tocca nessuno: è l'aria intorno a diventare il problema.
- **Bomu** è l'esplosione. Gasu la prepara: prima la nube, poi la scintilla, e chiunque può accenderla.
- **Doku** resta sul terreno. Il gas sta nell'aria, si sposta e finisce.

## Come si usa

Riempie l'aria di gas, poi lo accende o toglie il respiro. La fiamma di un altro accende la nube, e
se ci sta dentro brucia anche lui.

## Mosse

| id | Nome | Tipo | Tempo | Ricarica | Portata | Chi | Capitolo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| gas_robe | Gas Robe | tocco | - | 9 | 14 | Caesar Clown | 671 |
| gastanet | Gastanet | tocco | - | 7 | 12 | Caesar Clown | 671, 674, 710 |
| karakuni | Karakuni | tenuta | 4 | 30 | 8 | Caesar Clown | 671, 674, 681 |
| miok_gas | Nenshokei: Miok Gas | carica | 1.5 | 20 | 20 | Caesar Clown | 681 |
| blue_sword | Blue Sword | tocco | - | 10 | 4 | Caesar Clown | 681 |
| gastille | Gastille | carica | 1.2 | 16 | 40 | Caesar Clown | 690, 710 |

## Come si vedono

Materia: vapori viola leggeri che si arricciano. Quando brucia il gas diventa azzurro.

| id | Gesto e forma | Che cosa fa nella mod | Effetto |
| --- | --- | --- | --- |
| gas_robe | nube velenosa che avvolge il nemico | nube che avanza piano e avvelena chi ci sta dentro. Prende fuoco | manto viola che si chiude |
| gastanet | batte due nacchere piene di gas infiammabile | esplosione davanti, più forte se intorno c'è già gas | scintilla fra le mani, scoppio |
| karakuni | toglie l'ossigeno intorno a sé | chi è dentro perde aria e poi sviene. Spegne i fuochi. Un colpo forte la interrompe | l'aria trema, i suoni si abbassano |
| miok_gas | riempie l'aria di gas e accende un fiammifero | nube invisibile per chi non guarda bene, poi una palla di fuoco | bagliori deboli, poi fiammata azzurra e arancione |
| blue_sword | da un accendino senza lama esce una fiamma blu | spada di fuoco per pochi secondi. Accende il gas | lama azzurra che vibra |
| gastille | raggio di gas dalla bocca, scioglie l'acciaio | raggio dritto che esplode dove arriva | raggio sottile, scoppio all'impatto |

## Testi

| Chiave | Italiano | Inglese |
| --- | --- | --- |
| power | Il tuo corpo è gas e comandi l'aria intorno a te, compreso l'ossigeno. | Your body is gas and you command the air around you, oxygen included. |
| style | Riempi il campo di gas, poi scegli: soffocare o far esplodere. | Fill the field with gas, then choose: smother or blow up. |
| limits | Il fuoco degli altri accende il tuo gas, anche vicino a te. L'acqua alta spegne il potere. Ambizione e agalmatolite ti toccano. | Other people's fire lights your gas, even next to you. Deep water puts the power out. Haki and seastone touch you. |
| death | %1$s è rimasto senza aria | %1$s ran out of air |
| death.player | %1$s è rimasto senza aria per colpa di %2$s | %1$s ran out of air because of %2$s |
| gas_robe | Una nube velenosa avvolge il nemico. Prende fuoco facilmente. | A poisonous cloud wraps the enemy. It catches fire easily. |
| gastanet | Batti le nacchere e il gas esplode davanti a te. | You clap the castanets and the gas explodes in front of you. |
| karakuni | Tieni premuto: togli l'ossigeno intorno a te. Chi resta dentro sviene. | Hold: you remove the oxygen around you. Whoever stays inside faints. |
| miok_gas | Riempi l'aria di gas e accendi: una grande palla di fuoco. | You fill the air with gas and light it: a great ball of fire. |
| blue_sword | Una spada di fiamma blu per pochi secondi. | A sword of blue flame for a few seconds. |
| gastille | Un raggio di gas dalla bocca che esplode all'impatto. | A beam of gas from the mouth that explodes on impact. |

## Corpo e limiti

- I colpi lo attraversano, tranne Ambizione e agalmatolite. Luffy lo colpisce al 671 e al 681.
- **Il fuoco accende il gas.** Una fonte dice che il fuoco è la sua debolezza da gas, e che lui la evita togliendo l'ossigeno.
- **Karakuni spegne le fiamme**, come la stella di fuoco di Usopp (674). Nella mod spegne anche la Mera Mera dentro la zona. È un
  incontro da provare.
- **Karakuni si interrompe** se lo colpiscono: Brownbeard libera così Nami e Usopp (674).
- **Vento forte** disperde il corpo: una fonte sola, senza capitolo. Fuori.
- Karakuni usa lo svenimento che c'è già (`Unconscious`). Sui giocatori serve più tempo e si può uscire.

## Prove da scrivere

- Un fuoco dentro Gas Robe la fa esplodere, anche se lo accende un altro giocatore.
- Karakuni: chi esce in tempo respira subito. Un colpo ferma la mossa. Una torcia o una fiamma della Mera si spegne.
- Chi sta sott'acqua o non respira, come uno scheletro, non sviene.
- Gastille non rompe blocchi.

## Restano fuori

- **Shinokuni gigante** (676?): nasce da un gas chimico già presente a Punk Hazard, non dal frutto da solo. Possibile più avanti
  assorbendo nubi già sul campo.
- **Koro e Roko** (811): sostanze di laboratorio.

## Fonti

- [Attacchi di Caesar Clown, OPwiki](https://opwiki.org/index.php?title=Caesar_Clowns_Attacken&useskin=wptouch): capitoli e gesti.
- [Caesar Clown, OPwiki](https://opwiki.org/index.php?title=Caesar_Clown&useskin=wptouch): scontri. L'ultima parte è stata letta solo in riassunto.
- [Gasu Gasu no Mi, Daddy Jim](https://daddyjim.com/one-piece/ability/Gasu-Gasu-no-Mi): ossigeno, fuoco, Brownbeard. L'aspetto del frutto lì è
  un'interpretazione del sito, quindi non vale.
