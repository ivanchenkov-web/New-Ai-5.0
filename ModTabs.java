package app.makemods.u746ba6f.new_ai_2;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredRegister;

/** В оригинале реестр вкладок пустой (яйцо лежит во вкладке яиц призыва). */
public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> registry =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NewAi2.MODID);
}
