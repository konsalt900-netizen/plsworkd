package com.example.threelame;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * The 3 lame.exe stalker.
 * Phase 1 (stalking): keeps its distance, freezes when looked at, blinks behind you if stared at too long.
 * Phase 2 (aggressive): hunts the player down and attacks.
 * It cannot be hurt by normal damage (hitting it makes it blink away). /kill removes it.
 */
public class EntityStalker extends EntityMob {
    private boolean aggressive;
    private int stalkTicks;
    private int aggroAfter;
    private int aggressiveTicks;
    private int watchedTicks;
    private int attackCooldown;
    private int lifeTicks;

    public EntityStalker(World world) {
        super(world);
        setSize(0.8F, 2.0F);
        enablePersistence();
        this.experienceValue = 0;
        // 1.5 to 4 minutes of stalking before it turns aggressive.
        this.aggroAfter = 20 * (90 + this.rand.nextInt(150));
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new AIStalk(this));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(60.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.3D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(6.0D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(64.0D);
    }

    @Nullable
    private EntityPlayer getTargetPlayer() {
        EntityPlayer p = this.world.getClosestPlayerToEntity(this, 96.0D);
        if (p == null || p.isCreative() || p.isSpectator()) {
            return null;
        }
        return p;
    }

    private boolean isWatchedBy(EntityPlayer p) {
        Vec3d look = p.getLook(1.0F).normalize();
        Vec3d to = new Vec3d(this.posX - p.posX,
                (this.posY + this.getEyeHeight()) - (p.posY + p.getEyeHeight()),
                this.posZ - p.posZ).normalize();
        return look.dotProduct(to) > 0.92D && p.canEntityBeSeen(this);
    }

    /** Teleports behind the player (relative to where they are looking). */
    void blinkBehind(EntityPlayer p, double dist) {
        Vec3d look = p.getLook(1.0F);
        Vec3d flat = new Vec3d(look.x, 0, look.z).normalize();
        double tx = p.posX - flat.x * dist;
        double tz = p.posZ - flat.z * dist;
        BlockPos bp = new BlockPos(tx, 0, tz);
        if (!this.world.isBlockLoaded(bp)) {
            return;
        }
        int ty = this.world.getHeight(bp).getY();
        setPositionAndUpdate(tx, ty, tz);
        getNavigator().clearPath();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.world.isRemote) {
            return;
        }
        this.lifeTicks++;
        if (this.world.getClosestPlayerToEntity(this, 128.0D) == null) {
            setDead();
            return;
        }
        if (!this.aggressive && this.lifeTicks > 20 * 60 * 12) {
            setDead();
            return;
        }
        if (this.aggressive && ++this.aggressiveTicks > 20 * 75) {
            // Back off and go back to stalking.
            this.aggressive = false;
            this.aggressiveTicks = 0;
            this.stalkTicks = 0;
            this.aggroAfter = 20 * (60 + this.rand.nextInt(120));
            EntityPlayer p = getTargetPlayer();
            if (p != null) {
                blinkBehind(p, 40.0D);
            }
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.canHarmInCreative()) {
            return super.attackEntityFrom(source, amount); // /kill and the void still work
        }
        if (!this.world.isRemote && source.getTrueSource() instanceof EntityPlayer) {
            blinkBehind((EntityPlayer) source.getTrueSource(), 26.0D);
        }
        return false;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound c) {
        super.writeEntityToNBT(c);
        c.setBoolean("Aggressive", this.aggressive);
        c.setInteger("StalkTicks", this.stalkTicks);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound c) {
        super.readEntityFromNBT(c);
        this.aggressive = c.getBoolean("Aggressive");
        this.stalkTicks = c.getInteger("StalkTicks");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_ENDERMEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.ENTITY_ENDERMEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_ENDERMEN_DEATH;
    }

    static class AIStalk extends EntityAIBase {
        private final EntityStalker s;

        AIStalk(EntityStalker s) {
            this.s = s;
            setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            return s.getTargetPlayer() != null;
        }

        @Override
        public boolean shouldContinueExecuting() {
            return shouldExecute();
        }

        @Override
        public void updateTask() {
            EntityPlayer p = s.getTargetPlayer();
            if (p == null) {
                return;
            }
            s.getLookHelper().setLookPositionWithEntity(p, 30.0F, 30.0F);
            double dist = s.getDistance(p);
            s.stalkTicks++;

            if (!s.aggressive && s.stalkTicks > s.aggroAfter) {
                s.aggressive = true;
                s.aggressiveTicks = 0;
                s.playSound(SoundEvents.ENTITY_ENDERMEN_SCREAM, 2.0F, 0.5F);
            }

            if (s.aggressive) {
                chase(p, dist);
            } else {
                stalk(p, dist);
            }
        }

        private void stalk(EntityPlayer p, double dist) {
            if (s.isWatchedBy(p)) {
                // Freeze while being looked at; blink behind the player if stared at too long.
                s.getNavigator().clearPath();
                s.watchedTicks++;
                if (s.watchedTicks > 80) {
                    s.watchedTicks = 0;
                    s.blinkBehind(p, 22.0D);
                }
                return;
            }
            s.watchedTicks = Math.max(0, s.watchedTicks - 2);
            if (dist > 18.0D) {
                s.getNavigator().tryMoveToEntityLiving(p, 1.0D);
            } else if (dist < 10.0D) {
                Vec3d away = RandomPositionGenerator.findRandomTargetBlockAwayFrom(s, 16, 7, p.getPositionVector());
                if (away != null) {
                    s.getNavigator().tryMoveToXYZ(away.x, away.y, away.z, 1.0D);
                }
            } else {
                s.getNavigator().clearPath();
            }
        }

        private void chase(EntityPlayer p, double dist) {
            s.getNavigator().tryMoveToEntityLiving(p, 1.35D);
            if (s.attackCooldown > 0) {
                s.attackCooldown--;
            }
            if (s.getDistanceSq(p) < 4.0D && s.attackCooldown <= 0 && s.canEntityBeSeen(p)) {
                s.attackCooldown = 20;
                s.swingArm(EnumHand.MAIN_HAND);
                if (s.attackEntityAsMob(p)) {
                    s.playSound(SoundEvents.ENTITY_GHAST_SCREAM, 1.5F, 0.6F);
                    p.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 60));
                }
            }
        }
    }
}
