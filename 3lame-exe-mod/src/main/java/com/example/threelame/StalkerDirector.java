package com.example.threelame;

import net.minecraft.block.BlockStandingSign;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Spawns the stalker near players and leaves clues around while it is out there. */
public class StalkerDirector {
    private final Map<UUID, Integer> clueTimers = new HashMap<>();

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.world.isRemote || e.world.provider.getDimension() != 0) {
            return;
        }
        World w = e.world;
        if (w.getTotalWorldTime() % 200 != 0) {
            return;
        }

        boolean stalkerExists = false;
        for (Entity ent : w.loadedEntityList) {
            if (ent instanceof EntityStalker) {
                stalkerExists = true;
                break;
            }
        }

        for (EntityPlayer p : w.playerEntities) {
            if (p.isCreative() || p.isSpectator()) {
                continue;
            }
            if (!stalkerExists) {
                // Roughly a 1 in 6 chance every 10 seconds, at night or in the dark.
                boolean dark = !w.isDaytime() || w.getLight(p.getPosition()) < 7;
                if (dark && w.rand.nextInt(6) == 0) {
                    if (spawnStalker(w, p)) {
                        stalkerExists = true;
                        clueTimers.put(p.getUniqueID(), 600);
                    }
                }
            } else {
                int t = clueTimers.getOrDefault(p.getUniqueID(), 1200) - 200;
                if (t <= 0) {
                    placeClue(w, p);
                    t = 1200 + w.rand.nextInt(2400); // next clue in 1 to 3 minutes
                }
                clueTimers.put(p.getUniqueID(), t);
            }
        }
    }

    public static boolean spawnStalker(World w, EntityPlayer p) {
        for (int i = 0; i < 12; i++) {
            double a = w.rand.nextDouble() * Math.PI * 2;
            int x = MathHelper.floor(p.posX + Math.cos(a) * 30);
            int z = MathHelper.floor(p.posZ + Math.sin(a) * 30);
            BlockPos bp = new BlockPos(x, 0, z);
            if (!w.isBlockLoaded(bp)) {
                continue;
            }
            BlockPos top = w.getHeight(bp);
            if (w.getBlockState(top.down()).getMaterial().isLiquid()) {
                continue;
            }
            EntityStalker s = new EntityStalker(w);
            s.setLocationAndAngles(x + 0.5, top.getY(), z + 0.5, w.rand.nextFloat() * 360F, 0F);
            if (!w.getCollisionBoxes(s, s.getEntityBoundingBox()).isEmpty()) {
                continue;
            }
            w.spawnEntity(s);
            return true;
        }
        return false;
    }

    public static void placeClue(World w, EntityPlayer p) {
        w.playSound(null, p.posX, p.posY, p.posZ, SoundEvents.AMBIENT_CAVE, SoundCategory.AMBIENT, 1.0F, 1.0F);
        switch (w.rand.nextInt(6)) {
            case 0:
            case 1:
                placeSign(w, p, "my name is", "harley mizen", "winsley");
                break;
            case 2:
                TextComponentString msg = new TextComponentString("<3 lame.exe> " + ThreeLameMod.NAME_LINE);
                msg.getStyle().setColor(TextFormatting.DARK_RED);
                p.sendMessage(msg);
                break;
            case 3:
                placeSign(w, p, "behind you");
                break;
            case 4:
                placeSign(w, p, "dont look", "back");
                break;
            default:
                placeSign(w, p, "3 lame.exe", "is watching");
                break;
        }
    }

    private static void placeSign(World w, EntityPlayer p, String... lines) {
        for (int i = 0; i < 16; i++) {
            double a = w.rand.nextDouble() * Math.PI * 2;
            double d = 6 + w.rand.nextDouble() * 8;
            int x = MathHelper.floor(p.posX + Math.cos(a) * d);
            int z = MathHelper.floor(p.posZ + Math.sin(a) * d);
            BlockPos bp = new BlockPos(x, 0, z);
            if (!w.isBlockLoaded(bp)) {
                continue;
            }
            bp = w.getHeight(bp);
            if (!w.isAirBlock(bp) || !w.getBlockState(bp.down()).isOpaqueCube()) {
                continue;
            }
            IBlockState state = Blocks.STANDING_SIGN.getDefaultState()
                    .withProperty(BlockStandingSign.ROTATION, w.rand.nextInt(16));
            w.setBlockState(bp, state, 3);
            TileEntity te = w.getTileEntity(bp);
            if (te instanceof TileEntitySign) {
                TileEntitySign sign = (TileEntitySign) te;
                for (int l = 0; l < 4; l++) {
                    sign.signText[l] = new TextComponentString(l < lines.length ? lines[l] : "");
                }
                sign.markDirty();
                w.notifyBlockUpdate(bp, state, state, 3);
            }
            return;
        }
    }
}
