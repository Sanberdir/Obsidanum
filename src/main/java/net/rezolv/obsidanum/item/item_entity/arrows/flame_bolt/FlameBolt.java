package net.rezolv.obsidanum.item.item_entity.arrows.flame_bolt;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;
import net.rezolv.obsidanum.block.custom.NetherFireBlock;
import net.rezolv.obsidanum.entity.ModItemEntities;
import net.rezolv.obsidanum.entity.projectile_entity.NetherFlameEntityMini;
import net.rezolv.obsidanum.item.ItemsObs;
import net.rezolv.obsidanum.item.item_entity.arrows.EntityTypeInit;
import net.rezolv.obsidanum.particle.ParticlesObs;

public class FlameBolt extends AbstractArrow {

    public FlameBolt(EntityType<? extends FlameBolt> entityType, Level level) {
        super(entityType, level);
    }

    public FlameBolt(Level level, LivingEntity shooter) {
        super(EntityTypeInit.FLAME_ARROW.get(), shooter, level);
    }

    public FlameBolt(Level level, double x, double y, double z) {
        super(EntityTypeInit.FLAME_ARROW.get(), x, y, z, level);
    }

    public FlameBolt(PlayMessages.SpawnEntity spawnPacket, Level level) {
        this(EntityTypeInit.FLAME_ARROW.get(), level);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && !this.inGround) {
            this.level().addParticle(ParticlesObs.NETHER_FLAME_PROJECTILE_PARTICLES.get(),
                    this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ItemsObs.FLAME_BOLT.get());
    }

    protected void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        if (!this.level().isClientSide) {
            Entity owner = this.getOwner();
            if (!(owner instanceof Mob) || net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(this.level(), owner)) {
                BlockPos adjacentPos = blockHitResult.getBlockPos().relative(blockHitResult.getDirection());
                if (this.level().isEmptyBlock(adjacentPos)) {
                    this.level().setBlockAndUpdate(adjacentPos, NetherFireBlock.getState(this.level(), adjacentPos));
                }
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        Entity target = hitResult.getEntity();

        if (random.nextFloat() < 0.12) { // 12% chance
            target.setSecondsOnFire(8); // Set on fire for 8 seconds
        } else {
            target.setSecondsOnFire(4); // Set on fire for 4 seconds
        }
        target.hurt(this.damageSources().arrow(this, this), 7.0F);
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);

        if (!this.level().isClientSide) {
            Vec3 hitDirection = new Vec3(0, 1, 0);
            if (hitResult instanceof BlockHitResult blockHit) {
                hitDirection = Vec3.atLowerCornerOf(blockHit.getDirection().getNormal());
            } else if (hitResult instanceof EntityHitResult entityHit) {
                Vec3 entityCenter = entityHit.getEntity().getBoundingBox().getCenter();
                hitDirection = this.position().subtract(entityCenter).normalize();
            }
            this.discard();

            // Количество проектилей
            int miniProjectileCount = 12 + this.random.nextInt(24);

            for (int i = 0; i < miniProjectileCount; i++) {
                NetherFlameEntityMini miniProjectile = new NetherFlameEntityMini(
                        ModItemEntities.NETHER_FLAME_ENTITY_MINI.get(), this.level());
                miniProjectile.setOwner(this.getOwner());
                miniProjectile.setPos(this.getX(), this.getY(), this.getZ());

                // Равномерное распределение по кругу с уменьшенным радиусом (0.25 вместо 0.5)
                double angle = 2 * Math.PI * i / miniProjectileCount;
                double offsetX = Math.cos(angle) * 0.25;  // Уменьшенный радиус
                double offsetZ = Math.sin(angle) * 0.25;  // Уменьшенный радиус

                // Небольшая вертикальная компонента
                double offsetY = (this.random.nextDouble() - 0.5) * 0.15; // -0.075 до +0.075

                Vec3 scatterDirection = new Vec3(offsetX, offsetY, offsetZ);

                // Добавляем влияние направления попадания
                scatterDirection = scatterDirection.add(
                        hitDirection.x * 0.15,
                        hitDirection.y * 0.1,
                        hitDirection.z * 0.15
                ).normalize();

                // Скорость с вариативностью
                double speed = 0.4 + this.random.nextDouble() * 0.3;
                scatterDirection = scatterDirection.scale(speed);

                miniProjectile.shoot(scatterDirection.x, scatterDirection.y, scatterDirection.z, 0.25f, 0.1f);
                this.level().addFreshEntity(miniProjectile);
            }

            // Звуковой эффект
            this.level().playSound(
                    null,
                    this.getX(), this.getY(), this.getZ(),
                    SoundEvents.LAVA_POP,
                    SoundSource.PLAYERS,
                    1.0f,
                    0.8f + this.random.nextFloat() * 0.4f
            );
            this.level().broadcastEntityEvent(this, (byte) 3);
        }
    }
}