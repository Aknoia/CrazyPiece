package crazypiece.fruit.gomu;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Gomu Gomu. L'arto che si allunga lo disegna {@code client.gomu.StretchLayer}, con gli stessi nomi. */
public final class GomuFx {
    public static final FxCue PISTOL_CHARGE = cue("pistol_charge", 1);
    public static final FxCue PISTOL = cue("pistol", 3);
    public static final FxCue JET_PISTOL = cue("jet_pistol", 1);
    public static final FxCue GATLING = cue("gatling", 1);
    /** Un pugno solo della raffica. */
    public static final FxCue GATLING_FIST = cue("gatling_fist", 1);
    public static final FxCue GATLING_FIST_LEFT = cue("gatling_fist_left", 1);
    public static final FxCue BAZOOKA_CHARGE = cue("bazooka_charge", 1);
    public static final FxCue BAZOOKA = cue("bazooka", 2);
    public static final FxCue MUCHI = cue("muchi", 1);
    public static final FxCue ROCKET = cue("rocket", 3);
    /** In Gear 4 si calcia l'aria, senza afferrare niente. */
    public static final FxCue AIR_KICK = cue("air_kick", 1);
    public static final FxCue FUSEN = cue("fusen", 1);
    public static final FxCue GIGANT_PISTOL_CHARGE = cue("gigant_pistol_charge", 1);
    public static final FxCue GIGANT_PISTOL = cue("gigant_pistol", 5);
    public static final FxCue GEAR_SECOND = cue("gear_second", 1);
    public static final FxCue GEAR_SECOND_AURA = cue("gear_second_aura", 1);
    public static final FxCue GEAR_FOURTH = cue("gear_fourth", 1);
    public static final FxCue GEAR_FOURTH_AURA = cue("gear_fourth_aura", 1);
    public static final FxCue KONG_GUN_CHARGE = cue("kong_gun_charge", 1);
    public static final FxCue KONG_GUN = cue("kong_gun", 2);
    /** Un colpo rimbalza sul corpo. */
    public static final FxCue BOING = cue("boing", 1);

    public static final FxCue[] ALL = {PISTOL_CHARGE, PISTOL, JET_PISTOL, GATLING, GATLING_FIST, GATLING_FIST_LEFT, BAZOOKA_CHARGE,
            BAZOOKA, MUCHI, ROCKET, AIR_KICK, FUSEN, GIGANT_PISTOL_CHARGE, GIGANT_PISTOL, GEAR_SECOND, GEAR_SECOND_AURA, GEAR_FOURTH,
            GEAR_FOURTH_AURA, KONG_GUN_CHARGE, KONG_GUN, BOING};

    private GomuFx() {}

    private static FxCue cue(String name, int travelTicks) {
        return new FxCue(CrazyPiece.id("gomu/" + name), 128, travelTicks);
    }
}
