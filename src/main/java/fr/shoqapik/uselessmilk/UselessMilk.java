package fr.shoqapik.uselessmilk;

import com.mojang.logging.LogUtils;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(UselessMilk.MODID)
public class UselessMilk {

    public static final String MODID = "uselessmilk";
    private static final Logger LOGGER = LogUtils.getLogger();

    public UselessMilk() {
        MinecraftForge.EVENT_BUS.register(this);
        LOGGER.info("[UselessMilk] Mod initialized.");
    }

    @SubscribeEvent
    public void onMilkTick(LivingEntityUseItemEvent.Tick event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if (event.getDuration() > 1) return;

        String itemName = event.getItem().toString();

        if (itemName.contains("milk_bottle")) {
            player.setItemInHand(InteractionHand.MAIN_HAND, handleMilkBottle(player, event.getItem()));
            event.setDuration(40);

        } else if (itemName.contains("milkshake")) {
            event.setDuration(40);
            handleMilkshake(player, event.getItem());

        } else if (itemName.contains("milk_bucket")) {
            player.setItemInHand(InteractionHand.MAIN_HAND, handleMilkBucket(player, event.getItem()));
            event.setDuration(32);
        }
    }

    private ItemStack handleMilkBucket(LivingEntity entity, ItemStack stack) {
        if (entity instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
            serverPlayer.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        }

        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        return stack.isEmpty() ? new ItemStack(Items.BUCKET) : stack;
    }

    private void handleMilkshake(Player player, ItemStack item) {
        item.shrink(1);
    }

    private ItemStack handleMilkBottle(LivingEntity entity, ItemStack stack) {
        if (entity instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
            serverPlayer.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        }

        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        if (stack.isEmpty()) {
            return new ItemStack(Items.GLASS_BOTTLE);
        } else {
            if (entity instanceof Player player) {
                if (!player.getAbilities().instabuild) {
                    ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
                    if (!player.getInventory().add(bottle)) {
                        player.drop(bottle, false);
                    }
                }
            }
            return stack;
        }
    }
}
