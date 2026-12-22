package dev.oleg.mod.registry;

import dev.oleg.mod.OlegMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, OlegMod.MOD_ID);

    public static final RegistryObject<SoundEvent> FOOTSTEPS = register("footsteps");
    public static final RegistryObject<SoundEvent> KNOCK = register("knock");
    public static final RegistryObject<SoundEvent> WHISPER = register("whisper");
    public static final RegistryObject<SoundEvent> DRONE = register("drone");

    public static final RegistryObject<SoundEvent> HUNTER_GROWL = register("hunter_growl");
    public static final RegistryObject<SoundEvent> HUNTER_SCREECH = register("hunter_screech");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name,
                () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(OlegMod.MOD_ID, name)));
    }

    private ModSounds() {}
}
