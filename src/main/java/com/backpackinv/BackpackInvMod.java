package com.backpackinv;

import com.backpackinv.network.BackpackNetwork;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(BackpackInvMod.MODID)
public class BackpackInvMod {
    public static final String MODID = "backpackinv";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BackpackInvMod(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        BackpackNetwork.register();
        MinecraftForge.EVENT_BUS.register(BackpackEvents.class);
    }
}
