package art.ameliah.laby.addons.cubepanion.v26_1_1.mixins;

import art.ameliah.laby.addons.cubepanion.core.Cubepanion;
import art.ameliah.laby.addons.cubepanion.core.external.GameFlag;
import art.ameliah.laby.addons.cubepanion.core.utils.Colours;
import net.labymod.api.client.component.Component;
import net.labymod.api.util.logging.Logging;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {

  private static final Logging log = Logging.create(Cubepanion.class.getSimpleName());

  @Unique
  private Cubepanion cubepanion$addon = null;

  @Inject(at = @At("HEAD"), method = "handleContainerInput", cancellable = true)
  private void handleInventoryMouseClick(int containerId, int slotNum, int buttonNum, ContainerInput containerInput, Player player,
      CallbackInfo ci) {
    if (cubepanion$addon == null) {
      cubepanion$addon = Cubepanion.get();
    }
    if (!cubepanion$addon.configuration().getQolConfig().getNoDropSkyBlock().get()) {
      return;
    }
    if (!cubepanion$addon.getManager().getGame().hasFlagEnabled(GameFlag.DONT_DROP_TOOLS)) {
      return;
    }
    if (containerInput != ContainerInput.THROW) {
      return;
    }
    AbstractContainerMenu inv = player.containerMenu;
    Slot slot;
    try {
      slot = inv.getSlot(slotNum);
    } catch (IndexOutOfBoundsException e) {
      log.debug("Ignoring handleInventoryMouseClick as the index is out of bounds {}", slotNum);
      return;
    }
    ItemStack itemStack = slot.getItem();
    if ((itemStack.is(ItemTags.PICKAXES)
        || itemStack.is(ItemTags.AXES)
        || itemStack.is(ItemTags.SHOVELS)
        || itemStack.is(ItemTags.HOES)
        || itemStack.is(ItemTags.SWORDS)
        || itemStack.is(Items.BOW)
        || itemStack.is(ItemTags.SPEARS)
        || itemStack.is(ItemTags.FOOT_ARMOR)
        || itemStack.is(ItemTags.LEG_ARMOR)
        || itemStack.is(ItemTags.CHEST_ARMOR)
        || itemStack.is(ItemTags.HEAD_ARMOR)
    )) {
      ci.cancel();
      cubepanion$addon.labyAPI().minecraft().chatExecutor().displayClientMessage(
          Component.translatable("cubepanion.messages.preventedDrop").color(Colours.Error), true);
    }
  }

  @Inject(at = @At("HEAD"), method = {"startDestroyBlock", "continueDestroyBlock"}, cancellable = true)
  private void cubepanion$preventLowDurabilityMining(BlockPos pos, Direction direction,
      CallbackInfoReturnable<Boolean> cir) {
    if (cubepanion$addon == null) {
      cubepanion$addon = Cubepanion.get();
    }
    if (!cubepanion$addon.configuration().getQolConfig().getNoMineLowDurability().get()) {
      return;
    }
    if (!cubepanion$addon.getManager().getGame().hasFlagEnabled(GameFlag.DONT_DROP_TOOLS)) {
      return;
    }
    LocalPlayer player = Minecraft.getInstance().player;
    if (player == null) {
      return;
    }
    ItemStack itemStack = player.getMainHandItem();
    boolean isTool = itemStack.is(ItemTags.PICKAXES)
        || itemStack.is(ItemTags.AXES)
        || itemStack.is(ItemTags.SHOVELS)
        || itemStack.is(ItemTags.HOES)
        || itemStack.is(ItemTags.SWORDS)
        || itemStack.is(ItemTags.SPEARS)
        || itemStack.is(Items.SHEARS);
    if (!isTool || !itemStack.isDamageableItem()) {
      return;
    }
    if (itemStack.getEnchantments().size() < 2) {
      return;
    }
    if (itemStack.getMaxDamage() - itemStack.getDamageValue() >= 10) {
      return;
    }
    cir.setReturnValue(false);
    cubepanion$addon.labyAPI().minecraft().chatExecutor().displayClientMessage(
        Component.translatable("cubepanion.messages.preventedMining").color(Colours.Error), true);
  }
}
