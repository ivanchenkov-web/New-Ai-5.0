package app.makemods.u746ba6f.new_ai_2;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Speaker Woman. ВОССТАНОВЛЕНО по байткоду оригинального jar (не оригинальный код).
 */
public class ModPet extends TamableAnimal {
    public static final int ANIM_NONE = 0;
    // ID-порядок соответствует присланным пользователем видео:
    // 1 — объятие, 2 — приветствие, 3 — поцелуй.
    public static final int ANIM_HUG = 1;
    public static final int ANIM_WAVE = 2;
    public static final int ANIM_KISS = 3;

    /** Длительность анимаций в тиках (20 тиков = 1 секунда). */
    public static final int HUG_TICKS = 40;
    public static final int KISS_TICKS = 50;
    public static final int WAVE_TICKS = 30;

    public static int durationOf(int anim) {
        return switch (anim) {
            case ANIM_HUG -> HUG_TICKS;
            case ANIM_KISS -> KISS_TICKS;
            case ANIM_WAVE -> WAVE_TICKS;
            default -> 0;
        };
    }

    /** Квадрат расстояния до игрока, на котором она начинает объятие/поцелуй. */
    private static double reachSqFor(int anim) {
        return anim == ANIM_KISS ? 1.44 : 2.25; // 1.2 и 1.5 блока
    }

    private static final EntityDataAccessor<Integer> ANIM_STATE =
            SynchedEntityData.defineId(ModPet.class, EntityDataSerializers.INT);

    // В оригинале у существа есть два слота: «input» и «output» (см. текстуру меню).
    private final SimpleContainer inventory = new SimpleContainer(2);
    private int actionTicks;

    // Сервер: действие, ожидающее, пока она подойдёт к игроку.
    private int pendingAnim = ANIM_NONE;
    private int pendingTimeout;
    private UUID actionPlayer;

    // Клиент: когда началась текущая анимация (для плавного движения модели).
    private int clientAnimStart;
    private boolean clientAnimating;

    public ModPet(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.ATTACK_DAMAGE, 3.0);
    }

    public SimpleContainer getInventory() {
        return inventory;
    }

    public int getAnimState() {
        return entityData.get(ANIM_STATE);
    }

    /** Сколько тиков (с дробной частью) идёт текущая анимация. Только клиент, используется в модели. */
    public float getAnimElapsed(float ageInTicks) {
        return Math.max(0.0f, ageInTicks - clientAnimStart);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.0, 10.0f, 2.0f));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ANIM_STATE, ANIM_NONE);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("sv_anim_state", entityData.get(ANIM_STATE));
        tag.put("Inventory", inventory.createTag(registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(ANIM_STATE, tag.getInt("sv_anim_state"));
        if (tag.contains("Inventory", 9)) {
            inventory.fromTag(tag.getList("Inventory", 10), registryAccess());
        }
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        if (!level().isClientSide) {
            Containers.dropContents(level(), this, inventory);
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.getFoodProperties(this) != null;
    }

    private boolean tamesWith(ItemStack stack) {
        return stack.is(Items.ROSE_BUSH);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!isTame()) {
            if (tamesWith(stack)) {
                if (!level().isClientSide) {
                    usePlayerItem(player, hand, stack);
                    // TODO: шанс приручения предположительный (1 из 3).
                    if (random.nextInt(3) == 0) {
                        tame(player);
                        navigation.stop();
                        setTarget(null);
                        setOrderedToSit(true);
                        level().broadcastEntityEvent(this, (byte) 7);
                    } else {
                        level().broadcastEntityEvent(this, (byte) 6);
                    }
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            return super.mobInteract(player, hand);
        }

        if (!isOwnedBy(player)) {
            return super.mobInteract(player, hand);
        }

        if (isFood(stack) && getHealth() < getMaxHealth()) {
            if (!level().isClientSide) {
                usePlayerItem(player, hand, stack);
                heal(4.0f); // TODO: значение лечения предположительное
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        if (player.isSecondaryUseActive()) {
            if (!level().isClientSide) {
                setOrderedToSit(!isOrderedToSit());
                navigation.stop();
                setTarget(null);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        if (!level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(
                    new SimpleMenuProvider(
                            (id, inv, p) -> new SpeakerMenu(id, inv, this),
                            Component.translatable("container.new_ai_2.speaker_woman_menu")),
                    buf -> buf.writeVarInt(getId()));
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /**
     * Подойти к игроку и сыграть анимацию. Анимация начинается, когда она подошла (или через 5 секунд).
     */
    public void startAction(ServerPlayer player, int anim) {
        setOrderedToSit(false);
        getNavigation().moveTo(player, 1.2);
        getLookControl().setLookAt(player);
        entityData.set(ANIM_STATE, ANIM_NONE);
        actionTicks = 0;
        pendingAnim = anim;
        pendingTimeout = 100;
        actionPlayer = player.getUUID();
    }

    private void beginAnimation(Player player, int anim) {
        getNavigation().stop();
        getLookControl().setLookAt(player);
        entityData.set(ANIM_STATE, anim);
        actionTicks = durationOf(anim);
        if (anim != ANIM_WAVE) {
            ((ServerLevel) level()).sendParticles(ParticleTypes.HEART,
                    getX(), getY() + 1.5, getZ(), 7, 0.3, 0.3, 0.3, 0.02);
        }
    }

    /** Помахать рукой на месте (без подхода к игроку). */
    public void startWave(ServerPlayer player) {
        pendingAnim = ANIM_NONE;
        actionPlayer = player.getUUID();
        beginAnimation(player, ANIM_WAVE);
    }

    @Override
    public void tick() {
        super.tick();

        if (level().isClientSide) {
            boolean animating = getAnimState() != ANIM_NONE;
            if (animating && !clientAnimating) {
                clientAnimStart = tickCount;
            }
            clientAnimating = animating;
            return;
        }

        Player target = actionPlayer != null ? level().getPlayerByUUID(actionPlayer) : null;

        if (pendingAnim != ANIM_NONE) {
            if (target == null) {
                pendingAnim = ANIM_NONE;
            } else if (distanceToSqr(target) <= reachSqFor(pendingAnim) || --pendingTimeout <= 0) {
                int anim = pendingAnim;
                pendingAnim = ANIM_NONE;
                if (distanceToSqr(target) <= 36.0) {
                    beginAnimation(target, anim);
                }
            } else {
                getLookControl().setLookAt(target);
            }
        } else if (actionTicks > 0) {
            if (target != null) {
                getLookControl().setLookAt(target);
            }
            if (--actionTicks == 0) {
                entityData.set(ANIM_STATE, ANIM_NONE);
            }
        }
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null;
    }
}
