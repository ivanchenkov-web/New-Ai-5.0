package app.makemods.u746ba6f.new_ai_2;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Только клиент. Гуманоидная модель с текстурой 64x64 и тремя анимациями:
 * объятие, приветствие (машет рукой), поцелуй в щёку.
 * Позы подобраны по Mine-imator-видео, присланным пользователем (приблизительно).
 */
@EventBusSubscriber(modid = NewAi2.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModRenderers {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SPEAKER_WOMAN.get(), SpeakerWomanRenderer::new);
    }

    public static class SpeakerWomanRenderer extends HumanoidMobRenderer<ModPet, SpeakerWomanModel> {
        private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
                NewAi2.MODID, "textures/entity/speaker_woman.png");

        public SpeakerWomanRenderer(EntityRendererProvider.Context context) {
            super(context, new SpeakerWomanModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        }

        @Override
        public ResourceLocation getTextureLocation(ModPet entity) {
            return TEXTURE;
        }
    }

    /**
     * Углы в радианах. Знаки:
     * - xRot руки: отрицательное = рука поднимается вперёд;
     * - yRot правой руки: положительное = в сторону, отрицательное = к центру (у левой наоборот);
     * - zRot правой руки: положительное = в сторону и вверх (отведение);
     * - zRot головы: положительное = наклон к её левому плечу.
     */
    public static class SpeakerWomanModel extends PlayerModel<ModPet> {

        // ================= ОБЪЯТИЕ (видео 1) =================
        /** Доля времени на «обнять» (руки раскрываются, потом смыкаются). */
        private static final float HUG_IN_END = 0.35f;
        /** С какого момента руки отпускают. */
        private static final float HUG_OUT_START = 0.80f;
        /** Раскрытые руки: подъём вперёд и разведение в стороны. */
        private static final float HUG_OPEN_PITCH = -1.15f;
        private static final float HUG_OPEN_SPREAD = 0.75f;
        /** Обнимающие руки: подъём вперёд и сведение к центру. */
        private static final float HUG_CLOSE_PITCH = -1.05f;
        private static final float HUG_CLOSE_INWARD = 0.55f;
        /** Наклон головы в сторону (на видео около 25-30 градусов). */
        private static final float HUG_HEAD_ROLL = 0.45f;
        private static final float HUG_HEAD_NOD = 0.1f;

        // ================= ПРИВЕТ (видео 2) =================
        private static final float WAVE_IN_END = 0.30f;
        private static final float WAVE_OUT_START = 0.80f;
        /** Подъём правой руки вбок (около 150 градусов). */
        private static final float WAVE_ARM_LIFT = 2.6f;
        private static final float WAVE_ARM_FORWARD = -0.3f;
        /** Размах помахивания и число взмахов за всю анимацию. */
        private static final float WAVE_SWING = 0.35f;
        private static final float WAVE_CYCLES = 2.5f;

        // ================= ПОЦЕЛУЙ В ЩЁКУ (видео 3) =================
        private static final float KISS_IN_END = 0.35f;
        private static final float KISS_OUT_START = 0.65f;
        /** Наклон головы вперёд, к щеке игрока. */
        private static final float KISS_HEAD_NOD = 0.30f;
        private static final float KISS_HEAD_TURN = 0.25f;
        private static final float KISS_HEAD_ROLL = -0.20f;

        public SpeakerWomanModel(ModelPart root, boolean slim) {
            super(root, slim);
        }

        @Override
        public void setupAnim(ModPet entity, float limbSwing, float limbSwingAmount,
                              float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

            int anim = entity.getAnimState();
            if (anim == ModPet.ANIM_NONE) return;

            float t = Mth.clamp(entity.getAnimElapsed(ageInTicks) / ModPet.durationOf(anim), 0.0f, 1.0f);
            switch (anim) {
                case ModPet.ANIM_HUG -> applyHug(presence(t, HUG_IN_END, HUG_OUT_START));
                case ModPet.ANIM_WAVE -> applyWave(presence(t, WAVE_IN_END, WAVE_OUT_START), t);
                case ModPet.ANIM_KISS -> applyKiss(presence(t, KISS_IN_END, KISS_OUT_START));
                default -> { }
            }

            // super уже скопировал позы в слои одежды, обновляем их заново
            leftSleeve.copyFrom(leftArm);
            rightSleeve.copyFrom(rightArm);
            hat.copyFrom(head);
        }

        private static float ease(float x) {
            x = Mth.clamp(x, 0.0f, 1.0f);
            return x * x * (3.0f - 2.0f * x);
        }

        /** 0 -> 1 к моменту inEnd, держится 1 до outStart, потом 1 -> 0 к концу. Со сглаживанием. */
        private static float presence(float t, float inEnd, float outStart) {
            float in = ease(t / inEnd);
            float out = 1.0f - ease((t - outStart) / (1.0f - outStart));
            return Math.min(in, out);
        }

        private void applyHug(float u) {
            // Первая половина: руки раскрываются. Вторая: смыкаются, голова наклоняется.
            float open = ease(u / 0.5f);
            float close = ease((u - 0.5f) / 0.5f);

            float pitch = Mth.lerp(close, Mth.lerp(open, rightArm.xRot, HUG_OPEN_PITCH), HUG_CLOSE_PITCH);

            rightArm.xRot = pitch;
            leftArm.xRot = pitch;
            rightArm.yRot = Mth.lerp(close, Mth.lerp(open, rightArm.yRot, HUG_OPEN_SPREAD), -HUG_CLOSE_INWARD);
            leftArm.yRot = Mth.lerp(close, Mth.lerp(open, leftArm.yRot, -HUG_OPEN_SPREAD), HUG_CLOSE_INWARD);
            rightArm.zRot = Mth.lerp(open, rightArm.zRot, 0.0f);
            leftArm.zRot = Mth.lerp(open, leftArm.zRot, 0.0f);

            float headLean = ease((u - 0.4f) / 0.6f);
            head.zRot += HUG_HEAD_ROLL * headLean;
            head.xRot += HUG_HEAD_NOD * headLean;
        }

        private void applyWave(float u, float t) {
            // Машет правой рукой (на видео это рука слева в кадре).
            float swing = Mth.sin(t * Mth.TWO_PI * WAVE_CYCLES) * WAVE_SWING * u;
            rightArm.xRot = Mth.lerp(u, rightArm.xRot, WAVE_ARM_FORWARD);
            rightArm.yRot = Mth.lerp(u, rightArm.yRot, 0.0f);
            rightArm.zRot = Mth.lerp(u, rightArm.zRot, WAVE_ARM_LIFT) + swing;
        }

        private void applyKiss(float u) {
            head.xRot += KISS_HEAD_NOD * u;
            head.yRot += KISS_HEAD_TURN * u;
            head.zRot += KISS_HEAD_ROLL * u;
        }
    }
}
