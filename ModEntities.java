package dev.oleg.mod.registry;

import dev.oleg.mod.OlegMod;
import dev.oleg.mod.entity.HunterEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, OlegMod.MOD_ID);

    public static final RegistryObject<EntityType<HunterEntity>> HUNTER = ENTITIES.register("hunter",
            () -> EntityType.Builder.of(HunterEntity::new, MobCategory.MONSTER)
                    .sized(0.7F, 2.4F).clientTrackingRange(8).build("hunter"));

    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(HUNTER.get(), HunterEntity.createAttributes().build());
    }

    private ModEntities() {}
}
