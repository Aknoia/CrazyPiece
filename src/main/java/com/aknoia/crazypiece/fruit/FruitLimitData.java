package com.aknoia.crazypiece.fruit;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.aknoia.crazypiece.CrazyPiece;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Per-world data of the one-fruit-per-world rules: who ate each True Prime Piece fruit, and what was set up once. */
public class FruitLimitData extends SavedData {
    private static final String FILE_NAME = CrazyPiece.MODID + "_fruit_limit";
    private static final String CLAIMS = "tpp_claims";
    private static final String OWNER = "owner";
    private static final String FRUIT = "fruit";
    private static final String MMNM_DEFAULT_APPLIED = "mmnm_default_applied";

    /** One eaten fruit: its eater, and the fruit name True Prime Piece stored for them. */
    public record Claim(UUID owner, String fruit) {}

    /** By fruit item id. */
    private final Map<String, Claim> claims = new HashMap<>();
    private boolean mmnmDefaultApplied;

    public static FruitLimitData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FruitLimitData::load, FruitLimitData::new, FILE_NAME);
    }

    private static FruitLimitData load(CompoundTag tag) {
        FruitLimitData data = new FruitLimitData();
        CompoundTag claims = tag.getCompound(CLAIMS);
        for (String itemId : claims.getAllKeys()) {
            CompoundTag claim = claims.getCompound(itemId);
            if (claim.hasUUID(OWNER)) data.claims.put(itemId, new Claim(claim.getUUID(OWNER), claim.getString(FRUIT)));
        }
        data.mmnmDefaultApplied = tag.getBoolean(MMNM_DEFAULT_APPLIED);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag claimsTag = new CompoundTag();
        claims.forEach((itemId, claim) -> {
            CompoundTag claimTag = new CompoundTag();
            claimTag.putUUID(OWNER, claim.owner());
            claimTag.putString(FRUIT, claim.fruit());
            claimsTag.put(itemId, claimTag);
        });
        tag.put(CLAIMS, claimsTag);
        tag.putBoolean(MMNM_DEFAULT_APPLIED, mmnmDefaultApplied);
        return tag;
    }

    @Nullable
    public Claim claim(String itemId) {
        return claims.get(itemId);
    }

    public Map<String, Claim> claims() {
        return Map.copyOf(claims);
    }

    public void putClaim(String itemId, Claim claim) {
        claims.put(itemId, claim);
        setDirty();
    }

    public void removeClaim(String itemId) {
        if (claims.remove(itemId) != null) setDirty();
    }

    public boolean isMmnmDefaultApplied() {
        return mmnmDefaultApplied;
    }

    public void setMmnmDefaultApplied() {
        mmnmDefaultApplied = true;
        setDirty();
    }
}