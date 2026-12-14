package com.aknoia.crazypiece.client.gui;

/**
 * ARGB palette shared by the CrazyPiece screens (dark slate panels with gold and cyan accents).
 */
public final class UiColors {
    private UiColors() {}

    public static final int WHITE = 0xFFFFFFFF;

    // Outer frame and top bar
    public static final int FRAME_BG = 0xF20F151A;
    public static final int FRAME_BORDER = 0xFF947747;
    public static final int TOPBAR_TOP = 0xFF1A2229;
    public static final int TOPBAR_BOTTOM = 0xFF11171C;
    public static final int DIVIDER = 0xFF343D42;
    public static final int BRAND_MARK_BG = 0xFF24251F;
    public static final int BRAND_MARK_BORDER = 0xFF927441;

    // Text
    public static final int GOLD = 0xFFD7B15E;
    public static final int GOLD_PALE = 0xFFF0D998;
    public static final int TEXT = 0xFFEEE9DC;
    public static final int TEXT_BODY = 0xFFBEC6C3;
    public static final int TEXT_MUTED = 0xFF8C989D;
    public static final int TEXT_FAINT = 0xFF6C7C82;
    public static final int TEXT_DISABLED = 0xFF7A858A;
    public static final int TEXT_LABEL = 0xFF849198;
    public static final int TEXT_SECONDARY = 0xFF8D9A9F;

    // Points / info badge
    public static final int BADGE_BG = 0xFF211F18;
    public static final int BADGE_BORDER = 0xFF655632;
    public static final int BADGE_DIAMOND = 0xFFF3D578;

    // Side inspector
    public static final int INSPECTOR_TOP = 0xFF192127;
    public static final int INSPECTOR_BOTTOM = 0xFF131A1F;
    public static final int INSPECTOR_BORDER = 0xFF3C4241;
    public static final int HEADER_BG = 0xFF151D23;
    public static final int TOOLBAR_BORDER = 0xFF2C373E;

    // Big icon preview box
    public static final int ICON_BOX_BG = 0xFF11191F;
    public static final int ICON_BOX_BORDER = 0xFF6C5A35;

    // Flat buttons
    public static final int BUTTON_BG = 0xFF1C252C;
    public static final int BUTTON_BG_HOVER = 0xFF2A3740;
    public static final int BUTTON_BORDER = 0xFF354149;
    public static final int BUTTON_TEXT = 0xFFAEB7B8;
    public static final int BUTTON_TEXT_HOVER = 0xFFF4EAD2;
    public static final int BUTTON_DISABLED_BG = 0xFF22292E;
    public static final int BUTTON_DISABLED_BORDER = 0xFF3D474D;

    // Accents and state colors
    public static final int CYAN = 0xFF69B7C5;
    public static final int CYAN_PALE = 0xFFB8E5ED;
    public static final int CYAN_MUTED = 0xFF528193;
    public static final int AVAILABLE = 0xFF7BC9E4;
    public static final int UNLOCKED = 0xFF7ED5A0;
    public static final int LOCKED_BORDER = 0xFF455259;
    public static final int SELECTION_GLOW = 0x44D7B15E;
    public static final int HOVER_FILL = 0xFF1F2D36;
    public static final int SLOT_EMPTY_FILL = 0xFF13191D;
    public static final int SLOT_FILLED_FILL = 0xFF182B22;
    public static final int CANVAS_BG = 0xFF0F171C;
    public static final int CANVAS_BORDER = 0xFF333E44;

    // Tabs / filter chips
    public static final int TAB_BG = 0xFF182127;
    public static final int TAB_BG_ACTIVE = 0xFF192C36;
    public static final int TAB_BORDER = 0xFF3A454B;

    // Status pills
    public static final int PILL_AVAILABLE_BG = 0xFF172E36;
    public static final int PILL_AVAILABLE_BORDER = 0xFF37535E;
    public static final int PILL_AVAILABLE_TEXT = 0xFFA9E4F6;

    // Danger (missing requirement / clear slot)
    public static final int DANGER_BG = 0xFF2A1618;
    public static final int DANGER_BORDER = 0xFF7A3A3F;
    public static final int DANGER_TEXT = 0xFFE08A8A;

    // Character selection cards
    public static final int CARD_BG = 0xFF171F27;
    public static final int CARD_BG_HOVER = 0xFF222D36;
    public static final int CARD_BG_SELECTED = 0xFF302A1C;
    public static final int CARD_BORDER = 0xFF34404A;
    public static final int CARD_BORDER_SELECTED = 0xFFD4AA58;
    public static final int ERROR_TEXT = 0xFFFF7777;

    /** Empty part of a progress bar. */
    public static final int BAR_BG = 0xFF0B1014;

    /** Initials shown in place of a missing ability icon. */
    public static final int ABILITY_INITIALS = 0xFFE8D9A8;
}
