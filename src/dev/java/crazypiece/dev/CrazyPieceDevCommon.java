package crazypiece.dev;

import net.neoforged.fml.common.Mod;

/** La parte che serve anche su un server dedicato. */
@Mod(CrazyPieceDev.ID)
public final class CrazyPieceDevCommon {
    public CrazyPieceDevCommon() {
        TrialMove.register();
    }
}
