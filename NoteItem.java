package dev.oleg.mod.item;

import dev.oleg.mod.data.OlegSavedData;
import dev.oleg.mod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public final class NoteItem extends Item {
    public static final int COUNT = 4;
    private static final String TAG = "NoteId";

    public NoteItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(int id) {
        ItemStack stack = new ItemStack(ModItems.NOTE.get());
        stack.getOrCreateTag().putInt(TAG, id);
        return stack;
    }

    private static int id(ItemStack stack) {
        int id = stack.getTag() == null ? 1 : stack.getTag().getInt(TAG);
        return Math.max(1, Math.min(COUNT, id));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            int id = id(stack);
            serverPlayer.sendSystemMessage(Component.translatable("note.oleg." + id + ".title")
                    .withStyle(ChatFormatting.GOLD));
            serverPlayer.sendSystemMessage(Component.translatable("note.oleg." + id + ".text")
                    .withStyle(ChatFormatting.GRAY));
            OlegSavedData data = OlegSavedData.get(serverPlayer.server);
            if (data.progress(serverPlayer.getUUID()).notes.add(id)) {
                data.setDirty();
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("note.oleg." + id(stack) + ".title").withStyle(ChatFormatting.DARK_GRAY));
    }
}
