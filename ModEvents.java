package app.makemods.u746ba6f.new_ai_2;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;

/** ВОССТАНОВЛЕНО по байткоду: вход в мир и команды через чат. */
@EventBusSubscriber(modid = NewAi2.MODID)
public class ModEvents {
    /** Метка игрока из оригинала (чтобы не создавать спутницу повторно). */
    private static final String JOINED_TAG = "new_ai_2.joined.7";
    private static final double RANGE = 32.0;

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.getTags().contains(JOINED_TAG)) return;
        player.addTag(JOINED_TAG);

        ServerLevel level = player.serverLevel();
        ModPet pet = ModEntities.SPEAKER_WOMAN.get().spawn(level, player.blockPosition(), MobSpawnType.MOB_SUMMONED);
        if (pet != null) {
            pet.tame(player);
            pet.setOrderedToSit(false);
        }
        // TODO: в оригинале ещё ведётся счётчик scoreboard "new_ai_2.v.player_has_speaker"
        // и, судя по коду, уже существующая спутница телепортируется к игроку.
    }

    @SubscribeEvent
    public static void onChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        String text = event.getRawText().toLowerCase(Locale.ROOT);
        player.server.execute(() -> handleCommand(player, text));
    }

    private static void handleCommand(ServerPlayer player, String text) {
        Optional<ModPet> found = player.serverLevel()
                .getEntitiesOfClass(ModPet.class, player.getBoundingBox().inflate(RANGE), p -> p.isOwnedBy(player))
                .stream()
                .min(Comparator.comparingDouble(p -> p.distanceToSqr(player)));
        if (found.isEmpty()) return;
        ModPet pet = found.get();

        // TODO: в оригинале сравнение тоже через contains — слово внутри фразы срабатывает.
        if (text.contains("привет")) {
            pet.startWave(player);
            say(player, "Привет, {player}! Я рядом.".replace("{player}", player.getName().getString()));
        } else if (text.contains("ко мне")) {
            pet.setOrderedToSit(false);
            pet.getNavigation().moveTo(player, 1.2);
            say(player, "Уже иду к тебе!");
        } else if (text.contains("стой")) {
            pet.getNavigation().stop();
            pet.setOrderedToSit(true);
            say(player, "Хорошо, жду здесь.");
        } else if (text.contains("обними")) {
            pet.startAction(player, ModPet.ANIM_HUG);
            say(player, "*Обнимает тебя*");
        } else if (text.contains("поцелуй")) {
            pet.startAction(player, ModPet.ANIM_KISS);
            say(player, "*Нежно целует в щёку*");
        }
    }

    public static void say(ServerPlayer player, String message) {
        player.sendSystemMessage(Component.literal(message).withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
