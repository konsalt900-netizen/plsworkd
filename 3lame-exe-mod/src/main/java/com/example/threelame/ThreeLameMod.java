package com.example.threelame;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;

@Mod(modid = ThreeLameMod.MODID, name = "3 lame.exe", version = "1.0", acceptedMinecraftVersions = "[1.12.2]")
public class ThreeLameMod {
    public static final String MODID = "threelame";
    public static final String NAME_LINE = "my name is harley mizen winsley";

    @Mod.Instance(MODID)
    public static ThreeLameMod instance;

    @SidedProxy(clientSide = "com.example.threelame.ClientProxy", serverSide = "com.example.threelame.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "stalker"), EntityStalker.class,
                "stalker", 0, this, 96, 3, true);
        MinecraftForge.EVENT_BUS.register(new StalkerDirector());
        proxy.preInit();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent e) {
        e.registerServerCommand(new CommandThreeLame());
    }
}
