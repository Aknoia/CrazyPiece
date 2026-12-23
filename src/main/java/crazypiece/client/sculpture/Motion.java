package crazypiece.client.sculpture;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** Muove le ossa che un giocatore non ha, quando la posa di testa, braccia e gambe è già decisa. */
public interface Motion {
    /**
     * @param age   i tick che ha, fermi per una statua di ghiaccio o di cera
     * @param walk  a che punto è il passo
     * @param speed quanto corre, da 0 a 1
     */
    record Moment(LivingEntity who, float age, float walk, float speed) {}

    void move(SculptedModel<?> body, Moment now);

    /** Una coda: ogni pezzo segue in ritardo quello prima, e correndo si alza. */
    static Motion sway(String chain) {
        return (body, now) -> {
            ModelPart piece;
            for (int i = 0; (piece = body.bone(chain + "_" + i)) != null; i++) {
                var rest = piece.getInitialPose();
                piece.xRot = rest.xRot + (i == 0 ? now.speed() * 0.45f : 0);
                piece.yRot = rest.yRot + Mth.sin(now.age() * 0.09f - i * 0.7f) * 0.13f;
            }
        };
    }

    /** Una chioma: resta appesa anche se la testa si china, e correndo si solleva. */
    static Motion hang(String chain) {
        return (body, now) -> {
            ModelPart piece;
            for (int i = 0; (piece = body.bone(chain + "_" + i)) != null; i++) {
                var rest = piece.getInitialPose();
                float upright = i == 0 ? -Mth.clamp(body.head.xRot, -0.9f, 0.9f) * 0.8f : 0;
                piece.xRot = rest.xRot + upright + now.speed() * 0.12f + Mth.sin(now.age() * 0.07f - i * 0.6f) * 0.02f;
            }
        };
    }
}
