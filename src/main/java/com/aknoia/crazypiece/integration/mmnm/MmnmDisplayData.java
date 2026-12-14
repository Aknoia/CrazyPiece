package com.aknoia.crazypiece.integration.mmnm;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge.AbilityStat;

/**
 * Hardcoded display data for the Mine Mine no Mi integration (ability stat sheets, faction
 * summaries, stat labels and units).
 * <p>
 * TODO: pending localisation. These texts (mixed Italian/English) are returned to the screens as
 * plain {@code String}s and are also loaded on the dedicated server, where {@code I18n} is not
 * available, so they cannot simply become translation keys without changing the callers.
 */
final class MmnmDisplayData {
    /** Placeholder shown when a profile entry (faction, race, style) is not set. */
    static final String MISSING_VALUE = "—";
    /** Fallback name when an MMNM registry entry exposes no name at all. */
    static final String UNKNOWN_NAME = "?";

    /** Prefix of the sub-race list in the character creator details. */
    static final String SUB_RACES_PREFIX = "Varianti ";
    /** Prefix of the training affinity in the character creator details. */
    static final String TRAINING_AFFINITY_PREFIX = "Affinità ";

    // Faction summaries: MMNM's character creator entries do not provide faction prose.
    static final String FACTION_PIRATE = "Naviga liberamente per i mari alla ricerca di tesori e gloria. Guadagna una taglia per ogni crimine ed è bersaglio costante di Marina e Cacciatori.";
    static final String FACTION_MARINE = "Milita nei ranghi della Marina per far trionfare la Giustizia nel mondo. Scala i gradi militari, sblocca ordini tattici e assolda marinai alleati.";
    static final String FACTION_BOUNTY_HUNTER = "Cacciatore solitario o mercenario che cattura criminali per riscuotere taglie d'oro. Alleato naturale della Marina e ostile ai fuorilegge.";
    static final String FACTION_REVOLUTIONARY = "Membro dell'Armata Rivoluzionaria di Dragon: lotta in segreto contro la corruzione e la tirannia del Governo Mondiale e dei Nobili Mondiali.";
    static final String FACTION_CIVILIAN = "Cittadino e viandante pacifico dei mari. Non è coinvolto nei conflitti armati e gode di neutralità con tutte le altre fazioni del mondo.";
    static final String FACTION_DEFAULT = "Fazione del mondo di One Piece.";

    /**
     * Known labels for the static constants of an MMNM ability class; unknown constants are shown
     * with a "cleaned up" version of their name. Note: {@code AbilityInfo}'s hidden-label filter
     * matches on these texts.
     */
    static final Map<String, String> CONSTANT_LABELS = Map.ofEntries(
            Map.entry("COOLDOWN", "Cooldown"),
            Map.entry("LONG_COOLDOWN", "Long Cooldown"),
            Map.entry("SHORT_COOLDOWN", "Short Cooldown"),
            Map.entry("MAX_COOLDOWN", "Cooldown"),
            Map.entry("CHARGE_TIME", "Charge Time"),
            Map.entry("DURATION", "Duration"),
            Map.entry("STACKS", "Charges"),
            Map.entry("DAMAGE", "Damage"),
            Map.entry("RANGE", "Range"),
            Map.entry("BLEED TICKS", "Bleed")
    );

    /** Unit suffix appended to time values (seconds). */
    static final String SECONDS_SUFFIX = " s";
    /** Unit suffix appended to distance values. */
    static final String BLOCKS_SUFFIX = " Blocks";

    /**
     * Stat sheets of the abilities shown in the character creator, keyed by normalised ability id
     * (or normalised name).
     */
    static final Map<String, List<AbilityStat>> ABILITY_STATS = Map.ofEntries(
            Map.entry("soru", stats("Cooldown", "2 Seconds")),
            Map.entry("tekkai", stats("Guard", "40%", "Cooldown", "3–13 Seconds")),
            Map.entry("geppo", stats("Stacks", "6", "Cooldown", "2.5 Seconds")),
            Map.entry("kamie", stats("Cooldown", "5–20 Seconds", "Duration", "3 Seconds")),
            Map.entry("rankyaku", stats("Cooldown", "12 Seconds", "Damage", "15", "Portata", "3 Blocks")),
            Map.entry("shigan", stats("Cooldown", "5 Seconds", "Damage", "15", "Tipo", "Attacco perforante")),
            Map.entry("kamisori", stats("Cooldown", "4 Seconds", "Tipo", "Scatto aereo rapido")),
            Map.entry("rokuogan", stats("Cooldown", "30 Seconds", "Charge", "2 Seconds", "Damage", "80", "Range", "6 Blocks")),
            Map.entry("uchimizu", stats("Cooldown", "4 Seconds", "Damage in acqua", "×2")),
            Map.entry("samehadashotei", stats("Cooldown", "5–20 Seconds", "Damage", "15", "Respingimento", "Forte")),
            Map.entry("kachiagehaisoku", stats("Cooldown", "8 Seconds", "Damage", "20", "Damage in acqua", "×2")),
            Map.entry("twofishengine", stats("Cooldown", "5–15 Seconds", "Bonus nuoto", "+300%")),
            Map.entry("yarinami", stats("Cooldown", "12 Seconds", "Charge", "3 Seconds", "Damage", "60", "Portata", "4 Blocks")),
            Map.entry("karakusagawaraseiken", stats("Cooldown", "25 Seconds", "Charge", "2 Seconds", "Damage", "20 · ×2,5 in acqua", "Range", "10 Blocks")),
            Map.entry("strongright", stats("Cooldown", "5 Seconds", "Tipo", "Pugno a distanza")),
            Map.entry("radicalbeam", stats("Cooldown", "13 Seconds", "Charge", "3 Seconds", "Damage", "50", "Portata", "4 Blocks")),
            Map.entry("coupdevent", stats("Cooldown", "12 Seconds", "Effect", "Soffio d'aria compressa")),
            Map.entry("freshfire", stats("Cooldown", "5 Seconds", "Effect", "Lanciafiamme a cono")),
            Map.entry("coupdeboo", stats("Cooldown", "10 Seconds", "Range Effect", "5 Blocks", "Effect", "Balzo e veleno")),
            Map.entry("colaoverdrive", stats("Cooldown", "5–20 Seconds", "Consumo cola", "Variabile con la durata")),
            Map.entry("eleclaw", stats("Cooldown", "2,5–9 Seconds", "Effect", "Paralisi e shock")),
            Map.entry("electricalshower", stats("Cooldown", "12 Seconds", "Charge", "3 Seconds", "Damage", "20", "Sulong · cooldown", "×0,3 (-70%)", "Sulong · Damage", "×1,25 (+25%)")),
            Map.entry("electricalluna", stats("Cooldown", "10 Seconds", "Charge", "2 Seconds", "Damage", "40", "Sulong · cooldown", "×0,3 (-70%)", "Sulong · Damage", "×2")),
            Map.entry("electricalmissile", stats("Cooldown", "9 Seconds", "Damage", "20", "Range Effect", "1,6 Blocks", "Sulong · cooldown", "×0,5 (-50%)", "Sulong · Damage", "×2,5")),
            Map.entry("sulong", stats("Cooldown", "5–60 Seconds", "Bonus forza", "+10")),
            Map.entry("shishishisonson", stats("Cooldown", "9 Seconds", "Charge", "1 Seconds", "Damage", "30", "Portata", "30 Blocks · linea")),
            Map.entry("yakkodori", stats("Cooldown", "10 Seconds", "Damage", "15 + 5", "Range impatto", "1 blocco")),
            Map.entry("sanbyakurokujupoundho", stats("Cooldown", "16 Seconds", "Damage", "25 + 10 area", "Range impatto", "2 Blocks")),
            Map.entry("otatsumaki", stats("Cooldown", "12 Seconds", "Damage", "30", "Range", "5,5 Blocks")),
            Map.entry("hiryukaen", stats("Cooldown", "12 Seconds", "Damage", "20", "Effect", "Incendiario")),
            Map.entry("hinotoriboshi", stats("Cooldown", "5 Seconds", "Damage", "25 + 10 area", "Range impatto", "4 Blocks")),
            Map.entry("kemuriboshi", stats("Cooldown", "6 Seconds", "Damage", "3", "Effect", "Fumo e cecità")),
            Map.entry("nemuriboshi", stats("Cooldown", "20 Seconds", "Damage", "2", "Effect", "Sonno temporaneo")),
            Map.entry("tokuyoaburaboshi", stats("Cooldown", "7 Seconds", "Damage", "4", "Effect", "Olio infiammabile")),
            Map.entry("sakuretsusabotenboshi", stats("Cooldown", "10 Seconds", "Damage", "15", "Effect", "Spine di cactus")),
            Map.entry("hissatsu", stats("Cooldown", "15 Seconds", "Effect", "Mira perfetta garantita")),
            Map.entry("firstaid", stats("Cooldown", "15–65 Seconds", "Cura", "5–50 HP")),
            Map.entry("failedexperiment", stats("Cooldown", "12 Seconds", "Effect", "Pozione debuff casuale")),
            Map.entry("doping", stats("Cooldown", "25 Seconds", "Effect", "Potenziamento temporaneo")),
            Map.entry("viruszone", stats("Cooldown", "20 Seconds", "Effect", "Area contaminata da virus")),
            Map.entry("antidoteshoot", stats("Cooldown", "15 Seconds", "Effect", "Cura effetti e immunità")),
            Map.entry("medicbagexplosion", stats("Cooldown", "40 Seconds", "Cura", "5–50 HP", "Range Effect", "10 Blocks")),
            Map.entry("weatheregg", stats("Cooldown", "16 Seconds", "Effect", "Attivazione nube climatica")),
            Map.entry("gustsword", stats("Cooldown", "0,5 Seconds", "Damage", "2", "Effect", "Lama d'aria")),
            Map.entry("thunderstormtempo", stats("Range", "25 Blocks", "Effect", "Fulmini a catena")),
            Map.entry("cyclonetempo", stats("Range", "6 Blocks", "Effect", "Respingimento e vortice")),
            Map.entry("thunderlancetempo", stats("Charge", "8 Seconds", "Damage", "60", "Effect", "Lancia elettrica esplosiva")),
            Map.entry("fogtempo", stats("Range", "10 Blocks", "Effect", "Coltre di nebbia")),
            Map.entry("heateggtempo", stats("Bonus Clima-Tact", "×2 Damage fisico")),
            Map.entry("suplex", stats("Cooldown", "7 Seconds", "Charge", "1 Seconds", "Damage", "20 + 6 esplosione", "Range esplosione", "1 blocco")),
            Map.entry("genkotsumeteor", stats("Cooldown normale", "3 Seconds", "Cooldown Ryuseigun", "10 Seconds", "Damage per palla", "16", "Ryuseigun", "10 palle · intervallo 0,2 Seconds")),
            Map.entry("spinningbrawl", stats("Cooldown", "12 Seconds", "Charge", "3 Seconds", "Damage rotazione", "10", "Damage finale", "30")),
            Map.entry("hakaiho", stats("Cooldown", "12 Seconds", "Damage pugno", "20", "Damage area", "10", "Range", "2 Blocks")),
            Map.entry("jishinho", stats("Cooldown", "15 Seconds", "Damage", "25", "Range", "7 Blocks")),
            Map.entry("kingpunch", stats("Charge massima", "50 Seconds", "Cooldown", "20–70 Seconds", "Damage", "33,3–83,3", "Range esplosione", "1–15,3 Blocks")),
            Map.entry("concasse", stats("Cooldown", "15 Seconds", "Damage", "15", "Range", "1,7 Blocks")),
            Map.entry("antimannerkickcourse", stats("Cooldown", "12 Seconds", "Effect", "Calcio ascensionale")),
            Map.entry("partytablekickcourse", stats("Cooldown", "12 Seconds", "Damage", "25", "Range", "2,5 Blocks")),
            Map.entry("skywalk", stats("Cooldown breve", "0,5 Seconds", "Cooldown lungo", "2,5 Seconds")),
            Map.entry("diablejambe", stats("Cooldown", "4–34 Seconds", "Effect", "Fuoco sui calci")),
            Map.entry("biencuitgrillshot", stats("Cooldown", "20 Seconds", "Damage", "30", "Range", "1,8 Blocks")),
            Map.entry("smallmuster", stats("Cooldown", "30 Seconds", "Effect", "2–3 marinai di supporto")),
            Map.entry("muster", stats("Cooldown", "45 Seconds", "Effect", "Squadra della Marina")),
            Map.entry("command", stats("Tipo", "Comando tattico", "Opzioni", "Idle, Attacco, Segui, Fermo, Difesa")),
            Map.entry("fishmanswimspeed", stats("Velocità nuoto", "+300%")),
            Map.entry("fishmandamage", stats("Damage pugni", "+3")),
            Map.entry("cyborgarmor", stats("Armatura", "+10", "Damage pugni", "+2")),
            Map.entry("minkspeed", stats("Velocità movimento", "+25%", "Clima caldo", "Disattivato")),
            Map.entry("minkjump", stats("Altezza salto", "+0,75 Blocks", "Clima caldo", "Disattivato")),
            Map.entry("swordsmandamage", stats("Damage spade", "+20%")),
            Map.entry("sniperaccuracy", stats("Precisione proiettili", "×2")),
            Map.entry("snipergoggles", stats("Precisione con goggles", "×4")),
            Map.entry("brawlerdamage", stats("Damage pugni", "+0–5 in base al Doriki")),
            Map.entry("blacklegdamage", stats("Damage calci", "+0–4 in base al Doriki")),
            Map.entry("blacklegattackspeed", stats("Velocità calci", "+30%")),
            Map.entry("axestyle", stats("Tipo", "Stile due asce", "Effect", "Fendenti pesanti")),
            Map.entry("bisentostyle", stats("Tipo", "Stile asta e bisento", "Portata", "Aumentata")),
            Map.entry("nitoryu", stats("Tipo", "Stile due spade", "Effect", "Fendenti incrociati")),
            Map.entry("okamakenpo", stats("Tipo", "Okama Kenpo", "Effect", "Arti marziali acrobatiche"))
    );

    private MmnmDisplayData() {}

    /** Builds a stat list from alternating label/value pairs (a trailing odd element is ignored). */
    private static List<AbilityStat> stats(String... labelValues) {
        List<AbilityStat> result = new ArrayList<>(labelValues.length / 2);
        for (int i = 0; i + 1 < labelValues.length; i += 2) {
            result.add(new AbilityStat(labelValues[i], labelValues[i + 1]));
        }
        return List.copyOf(result);
    }
}
