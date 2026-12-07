package app.makemods.u746ba6f.new_ai_2;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = NewAi2.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModEntities {
    public static final DeferredRegister<EntityType<?>> registry =
            DeferredRegister.create(Registries.ENTITY_TYPE, NewAi2.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<ModPet>> SPEAKER_WOMAN =
            registry.register("speaker_woman", () ->
                    EntityType.Builder.of(ModPet::new, MobCategory.CREATURE)
                            .sized(0.6f, 1.8f)
                            .build("speaker_woman"));

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(SPEAKER_WOMAN.get(), ModPet.createAttributes().build());
    }

    @SubscribeEvent
    public static void spawnEggs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.SPEAKER_WOMAN_SPAWN_EGG.get());
        }
    }
}
