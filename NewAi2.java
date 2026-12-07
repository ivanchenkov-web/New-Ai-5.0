package app.makemods.u746ba6f.new_ai_2;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(NewAi2.MODID)
public class NewAi2 {
    public static final String MODID = "new_ai_2";

    public NewAi2(IEventBus modBus) {
        ModBlocks.registry.register(modBus);
        ModItems.registry.register(modBus);
        ModTabs.registry.register(modBus);
        ModEntities.registry.register(modBus);
        ModMenus.registry.register(modBus);
    }
}
