
package dev.magicstaffs;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class MagicStaffs implements ModInitializer {
    public static final String MOD_ID = "magic_staffs";

    public static final Item STORM_STAFF = register("storm_staff");
    public static final Item NATURE_STAFF = register("nature_staff");
    public static final Item FLAME_STAFF = register("flame_staff");
    public static final Item APPRENTICE_STAFF = register("apprentice_staff");

    private static Item register(String name) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);

        return Registry.register(
            Registries.ITEM,
            id,
            new Item(new Item.Settings().registryKey(key).maxCount(1))
        );
    }

    private static boolean isStaff(ItemStack stack) {
        return stack.isOf(STORM_STAFF)
            || stack.isOf(NATURE_STAFF)
            || stack.isOf(FLAME_STAFF)
            || stack.isOf(APPRENTICE_STAFF);
    }

    @Override
    public void onInitialize() {
        AttackEntityCallback.EVENT.register(
            (player, world, hand, entity, hitResult) -> {
                ItemStack stack = player.getStackInHand(hand);

                if (!isStaff(stack)) {
                    return ActionResult.PASS;
                }

                if (!world.isClient()) {
                    activate(player, world, stack, entity.getEntityPos());
                }

                return ActionResult.SUCCESS;
            }
        );

        AttackBlockCallback.EVENT.register(
            (player, world, hand, pos, direction) -> {
                ItemStack stack = player.getStackInHand(hand);

                if (!isStaff(stack)) {
                    return ActionResult.PASS;
                }

                if (!world.isClient()) {
                    Vec3d target = Vec3d.ofCenter(pos);
                    activate(player, world, stack, target);
                }

                return ActionResult.SUCCESS;
            }
        );

        System.out.println("Magic Staffs loaded!");
    }

    private static void activate(
        PlayerEntity player,
        World world,
        ItemStack stack,
        Vec3d target
    ) {
        if (!(world instanceof ServerWorld serverWorld)) {
            return;
        }

        double x = target.x;
        double y = target.y;
        double z = target.z;

        if (stack.isOf(STORM_STAFF)) {
            // Посох бури: вспышки электрических частиц и гром
            serverWorld.spawnParticles(
                ParticleTypes.ELECTRIC_SPARK,
                x, y + 1, z,
                35, 0.7, 0.8, 0.7, 0.08
            );

            world.playSound(
                null, BlockPos.ofFloored(target),
                SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                SoundCategory.PLAYERS, 0.7F, 1.2F
            );
        }

        else if (stack.isOf(NATURE_STAFF)) {
            // Посох природы: лечит игрока и игроков рядом
            for (PlayerEntity ally : world.getEntitiesByClass(
                PlayerEntity.class,
                player.getBoundingBox().expand(6),
                PlayerEntity::isAlive
            )) {
                ally.heal(4.0F);

                serverWorld.spawnParticles(
                    ParticleTypes.HEART,
                    ally.getX(), ally.getY() + 1, ally.getZ(),
                    5, 0.4, 0.5, 0.4, 0.02
                );
            }

            world.playSound(
                null, player.getBlockPos(),
                SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                SoundCategory.PLAYERS, 1.0F, 1.0F
            );
        }

        else if (stack.isOf(FLAME_STAFF)) {
            // Огненный посох: красивые огненные частицы без поджога
            serverWorld.spawnParticles(
                ParticleTypes.FLAME,
                x, y + 1, z,
                35, 0.5, 0.7, 0.5, 0.03
            );

            serverWorld.spawnParticles(
                ParticleTypes.LAVA,
                x, y + 1, z,
                8, 0.3, 0.4, 0.3, 0.02
            );

            world.playSound(
                null, BlockPos.ofFloored(target),
                SoundEvents.BLOCK_FIRE_AMBIENT,
                SoundCategory.PLAYERS, 1.0F, 1.0F
            );
        }
else if (stack.isOf(APPRENTICE_STAFF)) {
    // Телепортация до 8 блоков вперёд по горизонтали
    Vec3d look = player.getRotationVec(1.0F);
    Vec3d horizontal = new Vec3d(look.x, 0, look.z).normalize();

    for (int distance = 8; distance >= 1; distance--) {
        double testX = player.getX() + horizontal.x * distance;
        double testY = player.getY();
        double testZ = player.getZ() + horizontal.z * distance;

        BlockPos pos = BlockPos.ofFloored(testX, testY, testZ);

        if (world.getBlockState(pos).isAir()
            && world.getBlockState(pos.up()).isAir()
            && !world.getBlockState(pos.down()).isAir()) {

            serverWorld.spawnParticles(
                ParticleTypes.PORTAL,
                player.getX(), player.getY() + 1, player.getZ(),
                25, 0.4, 0.7, 0.4, 0.2
            );

            player.requestTeleport(testX, testY, testZ);

            serverWorld.spawnParticles(
                ParticleTypes.PORTAL,
                testX, testY + 1, testZ,
                25, 0.4, 0.7, 0.4, 0.2
            );
            break;
        }
    }
}
        }
    }

    if (found) {
        serverWorld.spawnParticles(
            ParticleTypes.PORTAL,
            player.getX(), player.getY() + 1,
            player.getZ(),
            25, 0.4, 0.7, 0.4, 0.2
        );

        player.requestTeleport(newX, newY, newZ);

        serverWorld.spawnParticles(
            ParticleTypes.PORTAL,
            newX, newY + 1, newZ,
            25, 0.4, 0.7, 0.4, 0.2
        );
    }       
    } // закрывает блок посоха ученика
    } // закрывает метод activate
} // закрывает класс MagicStaffs
