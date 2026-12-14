package com.aknoia.crazypiece.integration.minepiece;

/**
 * One MinePiece technique of the player, as listed by the server.
 *
 * @param id                     full ability id, e.g. {@code minepiece:style_1/5}
 * @param name                   display name (may contain formatting codes)
 * @param cost                   energy needed
 * @param physical               whether it uses MinePiece's combat cooldown instead of the technique one
 * @param requiredBountyMillions 0 if the player can use it now; otherwise the bounty, in millions, that
 *                               MinePiece asks for a technique of this cost
 */
public record MinePieceTechnique(String id, String name, int cost, boolean physical, int requiredBountyMillions) {

    /** Whether MinePiece lets the player use it now (it is not held back by the bounty). */
    public boolean usable() {
        return requiredBountyMillions == 0;
    }
}
