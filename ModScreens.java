package app.makemods.u746ba6f.new_ai_2;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** Только клиент. ВОССТАНОВЛЕНО: расположение кнопок — предположительное. */
@EventBusSubscriber(modid = NewAi2.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModScreens {
    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.SPEAKER_WOMAN_MENU.get(), SpeakerScreen::new);
    }

    public static class SpeakerScreen extends AbstractContainerScreen<SpeakerMenu> {
        private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
                NewAi2.MODID, "textures/gui/container/speaker_woman_menu.png");

        public SpeakerScreen(SpeakerMenu menu, Inventory inventory, Component title) {
            super(menu, inventory, title);
            this.imageWidth = 176;
            this.imageHeight = 166;
        }

        @Override
        protected void init() {
            super.init();
            for (int i = 0; i < 4; i++) {
                final int buttonId = i;
                int x = leftPos + 8 + (i % 2) * 82;
                int y = topPos + 18 + (i / 2) * 20;
                addRenderableWidget(Button.builder(
                                Component.translatable("container.new_ai_2.speaker_woman_menu.button" + i),
                                b -> {
                                    if (minecraft != null && minecraft.gameMode != null) {
                                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
                                    }
                                })
                        .bounds(x, y, 78, 20)
                        .build());
            }
        }

        @Override
        protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
            g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        }

        @Override
        protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
            g.drawString(font, Component.translatable("container.new_ai_2.speaker_woman_menu.label0"),
                    8, 6, 0x404040, false);
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            super.render(g, mouseX, mouseY, partialTick);
            renderTooltip(g, mouseX, mouseY);
        }
    }
}
