package app.makemods.u746ba6f.new_ai_2;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Меню Speaker Woman: два слота существа + инвентарь игрока + 4 кнопки.
 * Кнопки идут через стандартный clickMenuButton (отдельных пакетов нет, как и в оригинале).
 */
public class SpeakerMenu extends AbstractContainerMenu {
    public static final int BUTTON_CHEEK = 0;
    public static final int BUTTON_LIPS = 1;
    public static final int BUTTON_HUG = 2;
    public static final int BUTTON_CANCEL = 3;

    private final ModPet pet;
    private final Container container;

    /** Клиентский конструктор: id существа приходит в буфере. */
    public SpeakerMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, inventory.player.level().getEntity(buf.readVarInt()) instanceof ModPet p ? p : null);
    }

    public SpeakerMenu(int id, Inventory inventory, ModPet pet) {
        super(ModMenus.SPEAKER_WOMAN_MENU.get(), id);
        this.pet = pet;
        this.container = pet != null ? pet.getInventory() : new SimpleContainer(2);

        // Позиции взяты с текстуры меню (176x166).
        addSlot(new Slot(container, 0, 8, 62));
        addSlot(new Slot(container, 1, 30, 62) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false; // «output»
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer serverPlayer)) return false;
        if (pet == null || !pet.isAlive()) return false;

        switch (id) {
            case BUTTON_CHEEK -> {
                pet.startAction(serverPlayer, ModPet.ANIM_KISS);
                ModEvents.say(serverPlayer, "*Нежно целует в щёку*");
            }
            case BUTTON_LIPS -> {
                pet.startAction(serverPlayer, ModPet.ANIM_KISS);
                // TODO: текст для этой кнопки в оригинале не найден, использован предположительный.
                ModEvents.say(serverPlayer, "*Нежно целует в губы*");
            }
            case BUTTON_HUG -> {
                pet.startAction(serverPlayer, ModPet.ANIM_HUG);
                ModEvents.say(serverPlayer, "*Обнимает тебя*");
            }
            case BUTTON_CANCEL -> serverPlayer.displayClientMessage(Component.literal("Действие отменено"), true);
            default -> {
                return false;
            }
        }
        serverPlayer.closeContainer();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index < 2) {
                if (!moveItemStackTo(stack, 2, slots.size(), true)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return pet != null && pet.isAlive() && player.distanceToSqr(pet) < 64.0;
    }
}
