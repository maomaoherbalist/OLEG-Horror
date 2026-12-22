package dev.oleg.mod;

import dev.oleg.mod.registry.ModEntities;
import dev.oleg.mod.registry.ModItems;
import dev.oleg.mod.registry.ModSounds;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(OlegMod.MOD_ID)
public final class OlegMod {
    public static final String MOD_ID = "oleg";

    public OlegMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(bus);
        ModSounds.SOUNDS.register(bus);
        ModEntities.ENTITIES.register(bus);
        bus.addListener(ModEntities::attributes);
        bus.addListener(ModItems::addToCreativeTab);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, OlegConfig.SPEC);
    }
}
