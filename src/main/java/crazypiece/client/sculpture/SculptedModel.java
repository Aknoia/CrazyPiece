package crazypiece.client.sculpture;

import com.mojang.blaze3d.vertex.PoseStack;
import crazypiece.fruit.doru.Waxed;
import crazypiece.fruit.hie.Frozen;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/** Un corpo scolpito. Le parti con i nomi del giocatore seguono le sue animazioni, le altre le muove {@link Motion}. */
public final class SculptedModel<T extends LivingEntity> extends PlayerModel<T> {
    /** Dove Minecraft mette il pugno di un giocatore, dalla spalla. */
    private static final float FIST_X = 1, FIST_Y = 10;

    private final Sculpture sculpture;
    private final Motion[] motions;
    private final float size;
    private Motion.Moment now;

    /** @param size quanto ingrandire il corpo, oltre alla statura del giocatore */
    SculptedModel(Sculpture sculpture, float size, Motion... motions) {
        super(sculpture.root(), false);
        this.sculpture = sculpture;
        this.motions = motions;
        this.size = size;
    }

    public float size() {
        return size;
    }

    public ResourceLocation texture() {
        return sculpture.texture();
    }

    public @Nullable ModelPart bone(String name) {
        return sculpture.bones().get(name);
    }

    /**
     * Qui non si ridefinisce {@code setupAnim}: Player Animation Library si aggancia al suo metodo ponte in {@link PlayerModel}, e una
     * sottoclasse che ne ha uno proprio lo salta. Braccia e gambe non seguirebbero più le mosse.
     */
    @Override
    public void prepareMobModel(T body, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(body, limbSwing, limbSwingAmount, partialTick);
        float age = Frozen.isFrozen(body) || Waxed.isWaxed(body) ? body.getId() : body.tickCount + partialTick;
        now = new Motion.Moment(body, age, limbSwing, Mth.clamp(limbSwingAmount, 0, 1));
    }

    /** Coda, capelli e zampe: dopo la posa della mossa e prima di ciò che la guarda, come i tagli della Ope Ope. */
    public void settle() {
        for (Motion motion : motions) motion.move(this, now);
    }

    /** Il pugno di una scultura può stare più in basso o più in fuori: l'osso {@code right_item} o {@code left_item} dice dove. */
    @Override
    public void translateToHand(HumanoidArm side, PoseStack pose) {
        super.translateToHand(side, pose);
        shiftToFist(side, pose, 1);
    }

    /**
     * Mette in posa il braccio per la prima persona, con il pugno dove Minecraft mette quello di un giocatore.
     *
     * @return il braccio da disegnare
     */
    public ModelPart poseFirstPersonArm(T body, HumanoidArm side, PoseStack pose) {
        attackTime = 0;
        crouching = false;
        swimAmount = 0;
        ModelPart arm = getArm(side);
        // Una zampa ha anche i pezzi sotto il gomito, rimasti come nell'ultimo passo.
        arm.getAllParts().forEach(ModelPart::resetPose);
        setupAnim(body, 0, 0, 0, 0, 0);
        arm.xRot = 0;
        arm.visible = true;
        shiftToFist(side, pose, -1);
        return arm;
    }

    private void shiftToFist(HumanoidArm side, PoseStack pose, int way) {
        boolean right = side == HumanoidArm.RIGHT;
        ModelPart fist = bone(right ? "right_item" : "left_item");
        if (fist == null) return;
        pose.translate(way * (fist.x + (right ? FIST_X : -FIST_X)) / 16, way * (fist.y - FIST_Y) / 16, way * fist.z / 16);
    }

    /** Le frecce si piantano nelle parti intere: un pezzo inclinato, da solo, non sa dove si trova. */
    @Override
    public ModelPart getRandomModelPart(RandomSource random) {
        ModelPart[] whole = {head, body, rightArm, leftArm, rightLeg, leftLeg};
        return whole[random.nextInt(whole.length)];
    }
}
