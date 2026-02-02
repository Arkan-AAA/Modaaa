package com.example.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.TntBlock;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;
import org.jetbrains.annotations.Nullable;

public class UraniumTntBlock extends TntBlock {

    public UraniumTntBlock(Settings settings) {
        super(settings);
    }

    // 💥 Метод взрыва с корректными параметрами для 1.21
    private void explode(World world, BlockPos pos, @Nullable LivingEntity igniter) {
        if (!world.isClient()) {
            world.createExplosion(
                    igniter,
                    pos.getX() + 0.5,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5,
                    28.0F, // Мощность
                    true,  // Создает ли огонь
                    World.ExplosionSourceType.TNT
            );
        }
    }

    // 🔥 Использование зажигалки (onUseWithItem)
    @Override
    protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!stack.isOf(Items.FLINT_AND_STEEL) && !stack.isOf(Items.FIRE_CHARGE)) {
            return super.onUseWithItem(stack, state, world, pos, player, hand, hit);
        }

        if (!world.isClient()) {
            explode(world, pos, player);
            world.removeBlock(pos, false);

            if (!player.isCreative()) {
                if (stack.isOf(Items.FLINT_AND_STEEL)) {
                    // Исправленная поломка предмета
                    stack.damage(1, player, hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                } else {
                    stack.decrement(1);
                }
            }
        }
        return ActionResult.SUCCESS;
    }

    // 🔴 Активация редстоуном
    protected void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
        // Проверяем наличие сигнала, игнорируя неиспользуемые параметры state/sourceBlock
        if (world.isReceivingRedstonePower(pos)) {
            explode(world, pos, null);
            world.removeBlock(pos, false);
        }
    }

    // 💥 Детонация от другого взрыва
    public void onDestroyedByExplosion(World world, BlockPos pos, Explosion explosion) {
        if (!world.isClient()) {
            explode(world, pos, explosion.getCausingEntity());
        }
    }
}