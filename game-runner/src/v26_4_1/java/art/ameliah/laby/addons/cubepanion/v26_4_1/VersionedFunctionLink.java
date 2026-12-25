package art.ameliah.laby.addons.cubepanion.v26_4_1;

import art.ameliah.laby.addons.cubepanion.core.accessors.CCItemStack;
import art.ameliah.laby.addons.cubepanion.core.external.PlayerCertificate;
import art.ameliah.laby.addons.cubepanion.core.versionlinkers.FunctionLink;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.inject.Singleton;
import net.labymod.api.models.Implements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Singleton
@Implements(FunctionLink.class)
public class VersionedFunctionLink extends FunctionLink {

  @Override
  public CompletableFuture<@Nullable PlayerCertificate> loadPlayerCertificate() {
    Minecraft minecraft = Minecraft.getInstance();
    // The key manager isn't thread safe, only touch it on the main thread
    return CompletableFuture
        .supplyAsync(() -> minecraft.getProfileKeyPairManager().prepareKeyPair(), minecraft)
        .thenCompose(Function.identity())
        .thenApply(optional -> optional.map(keyPair -> {
          var data = keyPair.publicKey().data();
          return new PlayerCertificate(keyPair.privateKey(), data.key(),
              data.expiresAt().toEpochMilli(), data.keySignature());
        }).orElse(null));
  }

  @Override
  public void setCoolDown(@NotNull net.labymod.api.client.world.item.ItemStack itemStack,
      int duration) {
    if (Minecraft.getInstance().player == null) {
      return;
    }
    ItemStack mcItem = (ItemStack) (Object) itemStack;
    if (mcItem == null) {
      return;
    }
    Minecraft.getInstance().player.getCooldowns().addCooldown(mcItem, duration);
  }

  @Override
  public void useItemInHotBar(int hotBarSlotIndex) {
    if (Minecraft.getInstance().gameMode == null || Minecraft.getInstance().player == null) {
      return;
    }

    Minecraft.getInstance().player.getInventory().setSelectedSlot(hotBarSlotIndex);
    Minecraft.getInstance().gameMode.useItem(Minecraft.getInstance().player, InteractionHand.MAIN_HAND);
  }

  @Override
  public void clickSlot(int slotId, int button) {
    if (Minecraft.getInstance().gameMode == null || Minecraft.getInstance().player == null) {
      return;
    }

    int containerId = Minecraft.getInstance().player.containerMenu.containerId;
    Minecraft.getInstance().gameMode.handleContainerInput(containerId, slotId, button, ContainerInput.PICKUP, Minecraft.getInstance().player);
  }

  @Override
  public CompletableFuture<@Nullable MenuContext> loadMenuContext(Predicate<String> titlePredicate, Predicate<List<CCItemStack>> itemPredicate) {
    Minecraft minecraft = Minecraft.getInstance();
    Player player = minecraft.player;
    if (player == null) {
      return CompletableFuture.completedFuture(null);
    }

    return this.try10Times(1, () -> {
      Screen currenScreen = minecraft.gui.screen();
      if (!(currenScreen instanceof ContainerScreen)) {
        return false;
      }

      AbstractContainerMenu menu = player.containerMenu;
      if ((!(menu instanceof ChestMenu))) {
        return false;
      }

      Component title = currenScreen.getTitle();
      var titleCheck = titlePredicate.test(title.getString());
      if (itemPredicate == null || !titleCheck) {
        return titleCheck;
      }

      List<CCItemStack> items = new ArrayList<>();
      for (var item : player.containerMenu.getItems()) {
        items.add((CCItemStack) (Object) item);
      }
      return itemPredicate.test(items);
    }, () -> {
      Screen currenScreen = minecraft.gui.screen();
      if (!(currenScreen instanceof ContainerScreen)) {
        return null;
      }

      var title = currenScreen.getTitle().getString();

      List<CCItemStack> items = new ArrayList<>();
      for (var item : player.containerMenu.getItems()) {
        items.add((CCItemStack) (Object) item);
      }
      return new MenuContext(title, items);
    });
  }

}
