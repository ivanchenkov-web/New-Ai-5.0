package app.makemods.u746ba6f.new_ai_2;

import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items registry = DeferredRegister.createItems(NewAi2.MODID);

    // TODO: цвета яйца восстановлены предположительно (в байткоде найден только белый 0xFFFFFF).
    public static final DeferredItem<DeferredSpawnEggItem> SPEAKER_WOMAN_SPAWN_EGG =
            registry.registerItem("speaker_woman_spawn_egg",
                    props -> new DeferredSpawnEggItem(ModEntities.SPEAKER_WOMAN, 0xFFFFFF, 0xFF69B4, props));
}
