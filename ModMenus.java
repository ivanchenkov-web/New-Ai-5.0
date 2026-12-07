package app.makemods.u746ba6f.new_ai_2;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> registry =
            DeferredRegister.create(Registries.MENU, NewAi2.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<SpeakerMenu>> SPEAKER_WOMAN_MENU =
            registry.register("speaker_woman_menu", () -> IMenuTypeExtension.create(SpeakerMenu::new));
}
