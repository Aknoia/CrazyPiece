package crazypiece.client.sculpture;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import crazypiece.CrazyPiece;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Un corpo letto da {@code sculptures/<nome>.geo.json}, il formato di Blockbench, con la sua texture in {@code textures/entity}.
 * Nel file i piedi stanno a zero e l'alto è positivo; in Minecraft i piedi stanno a 24 e l'alto è negativo.
 *
 * @param bones ogni osso con il nome che ha nel file
 */
record Sculpture(ModelPart root, Map<String, ModelPart> bones, ResourceLocation texture) {
    private static final float FEET = 24;
    /** Le parti che Minecraft pretende in un giocatore: quelle che il file non ha nascono vuote. */
    private static final String[] PLAYER_PARTS = {"head", "hat", "body", "jacket", "right_arm", "right_sleeve", "left_arm", "left_sleeve",
            "right_leg", "right_pants", "left_leg", "left_pants", "ear", "cloak"};

    private record Bone(ModelPart part, Map<String, ModelPart> children, Vector3f pivot) {}

    static Sculpture load(ResourceManager resources, String name) {
        try (var reader = resources.getResourceOrThrow(CrazyPiece.id("sculptures/" + name + ".geo.json")).openAsReader()) {
            JsonObject geometry = GsonHelper.parse(reader).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            return read(geometry, CrazyPiece.id("textures/entity/" + name + ".png"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Sculpture read(JsonObject geometry, ResourceLocation texture) {
        JsonObject size = geometry.getAsJsonObject("description");
        float width = size.get("texture_width").getAsInt(), height = size.get("texture_height").getAsInt();
        Bone root = new Bone(null, new LinkedHashMap<>(), new Vector3f(0, FEET, 0));
        Map<String, Bone> read = new LinkedHashMap<>();
        for (JsonElement element : geometry.getAsJsonArray("bones")) {
            JsonObject json = element.getAsJsonObject();
            String name = json.get("name").getAsString();
            Bone above = json.has("parent") ? read.get(json.get("parent").getAsString()) : root;
            Vector3f pivot = vector(json, "pivot"), turn = radians(vector(json, "rotation"));
            List<Clump.Box> boxes = new ArrayList<>();
            for (JsonElement cube : GsonHelper.getAsJsonArray(json, "cubes", new JsonArray())) boxes.add(box(cube.getAsJsonObject(), pivot));
            var bone = part(boxes.isEmpty() ? List.of() : List.of(new Clump(boxes, width, height)), pivot,
                    PartPose.offsetAndRotation(pivot.x - above.pivot.x, above.pivot.y - pivot.y, pivot.z - above.pivot.z, turn.x, turn.y, turn.z));
            above.children.put(name, bone.part);
            read.put(name, bone);
        }
        for (String part : PLAYER_PARTS) root.children.computeIfAbsent(part, name -> part(List.of(), new Vector3f(), PartPose.ZERO).part);
        Map<String, ModelPart> bones = new HashMap<>();
        read.forEach((name, bone) -> bones.put(name, bone.part));
        return new Sculpture(new ModelPart(List.of(), root.children), bones, texture);
    }

    private static Bone part(List<ModelPart.Cube> cubes, Vector3f pivot, PartPose rest) {
        Map<String, ModelPart> children = new LinkedHashMap<>();
        var part = new ModelPart(cubes, children);
        part.setInitialPose(rest);
        part.resetPose();
        return new Bone(part, children, pivot);
    }

    private static Clump.Box box(JsonObject json, Vector3f pivot) {
        Vector3f origin = vector(json, "origin"), size = vector(json, "size"), turn = radians(vector(json, "rotation"));
        // Un cubo diritto non ha un perno suo.
        Vector3f center = json.has("pivot") ? vector(json, "pivot") : pivot;
        var turned = new Matrix4f().translate(center.x - pivot.x, pivot.y - center.y, center.z - pivot.z).rotateZYX(turn.z, turn.y, turn.x);
        float grow = GsonHelper.getAsFloat(json, "inflate", 0);
        Vector3f min = new Vector3f(origin.x - center.x, center.y - origin.y - size.y, origin.z - center.z);
        Vector3f max = new Vector3f(min).add(size).add(grow, grow, grow);
        JsonArray uv = json.getAsJsonArray("uv");
        return new Clump.Box(min.sub(grow, grow, grow), max, uv.get(0).getAsInt(), uv.get(1).getAsInt(),
                (int) size.x, (int) size.y, (int) size.z, turned);
    }

    private static Vector3f radians(Vector3f degrees) {
        return degrees.mul((float) Math.PI / 180);
    }

    private static Vector3f vector(JsonObject json, String name) {
        if (!json.has(name)) return new Vector3f();
        JsonArray numbers = json.getAsJsonArray(name);
        return new Vector3f(numbers.get(0).getAsFloat(), numbers.get(1).getAsFloat(), numbers.get(2).getAsFloat());
    }
}
