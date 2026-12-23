package art.ameliah.laby.addons.cubepanion.core.commands.debug;

import art.ameliah.laby.addons.cubepanion.core.Cubepanion;
import net.labymod.api.client.chat.command.SubCommand;
import net.labymod.api.util.logging.Logging;

public class DumpChestsCommand extends SubCommand {

  private static final Logging log = Logging.create(DumpChestsCommand.class.getSimpleName());

  private final Cubepanion addon;

  protected DumpChestsCommand(Cubepanion addon) {
    super("dumpchests", "dc");

    this.addon = addon;
  }

  @Override
  public boolean execute(String prefix, String[] arguments) {
    var link = this.addon.getChestFinderLink();
    if (!this.addon.getManager().onCubeCraft() || link == null) {
      return false;
    }

    var dump = link.dumpChests();
    for (var loc : dump.chests()) {
      var line = String.format("Chest @ X: %d, Y: %d, Z: %d", loc.x(), loc.y(), loc.z());
      log.info(line);
      this.displayMessage(line);
    }

    var summary = String.format("%d chests in %d loaded chunks", dump.chests().size(), dump.loadedChunks());
    log.info(summary);
    this.displayMessage(summary);
    return true;
  }
}
