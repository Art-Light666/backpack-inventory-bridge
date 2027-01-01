package com.backpackinv;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public final class Config {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.BooleanValue TICK_CONTENTS;
    public static final ForgeConfigSpec.BooleanValue TICK_ON_CLIENT;
    public static final ForgeConfigSpec.BooleanValue TOTEM_FROM_BACKPACK;
    public static final ForgeConfigSpec.BooleanValue TOUHOU_LITTLE_MAID_FAN_COMPAT;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BACKPACK_FILTERS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> TOTEM_ITEMS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("general");
        ENABLED = builder
                .comment("Master switch for this mod.")
                .define("enabled", true);
        TICK_CONTENTS = builder
                .comment("Call ItemStack#inventoryTick for items stored in carried backpacks so inventory-tick based passives keep working from inside the backpack.")
                .define("tickBackpackContents", true);
        TICK_ON_CLIENT = builder
                .comment("Also simulate the inventory tick on the client side, matching how vanilla ticks real inventory items. Disable to tick backpack contents server-side only.")
                .define("tickOnClientSide", true);
        TOTEM_FROM_BACKPACK = builder
                .comment("When the player would die and no inventory/Curios totem was used, consume a configured totem from a carried backpack. The game's own totem logic is invoked first so modded totem behaviour is preserved; otherwise vanilla totem effects are applied.")
                .define("totemFromBackpack", true);
        TOUHOU_LITTLE_MAID_FAN_COMPAT = builder
                .comment("When the Touhou Little Maid addon 'tlm_silent_blade' (Toyohime's Fan of Mountains & Seas) is installed, let the fan read and update soul charms (smart slabs) stored in carried backpacks without moving them out of the backpack. Requires a game restart to take effect.")
                .define("touhouLittleMaidFanCompat", true);
        builder.pop();

        builder.push("items");
        BACKPACK_FILTERS = builder
                .comment("Registry id prefixes treated as backpacks. The default covers every Sophisticated Backpacks tier. Add prefixes for other carried items that expose a Forge IItemHandler capability.")
                .defineList("backpackItemFilters", List.of("sophisticatedbackpacks:"), o -> o instanceof String);
        TOTEM_ITEMS = builder
                .comment("Registry ids of items that can save the player from death when found in a backpack.")
                .defineList("totemItems", List.of("minecraft:totem_of_undying"), o -> o instanceof String);
        builder.pop();

        SPEC = builder.build();
    }

    private Config() {
    }
}
