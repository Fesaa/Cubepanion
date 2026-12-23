package art.ameliah.laby.addons.cubepanion.v26_4_1;

import art.ameliah.laby.addons.cubepanion.core.Cubepanion;
import art.ameliah.laby.addons.cubepanion.core.external.ChestLocation;
import art.ameliah.laby.addons.cubepanion.core.external.CubepanionAPI;
import art.ameliah.laby.addons.cubepanion.core.versionlinkers.ChestFinderLink;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.inject.Singleton;
import net.labymod.api.models.Implements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jetbrains.annotations.NotNull;

@Singleton
@Implements(ChestFinderLink.class)
public class VersionedChestFinderLink extends ChestFinderLink {

  // Max render distance (32) plus the margin the client keeps loaded
  private static final int DUMP_CHUNK_RADIUS = 35;

  @Override
  public @NotNull List<ChestLocation> getChestLocations() {

    this.clearLocations();

    LocalPlayer player = Minecraft.getInstance().player;
    ClientPacketListener con = Minecraft.getInstance().getConnection();
    if (con == null || player == null) {
      return this.locations;
    }

    var permanentLocations = CubepanionAPI.I().getChestLocations();

    ChunkPos pos = player.chunkPosition();
    ClientLevel level = con.getLevel();
    int range = Cubepanion.get().configuration().getQolConfig().getRange().get();
    for (int x = -range; x <= range; x++) {
      for (int y = -range; y <= range; y++) {
        LevelChunk chunk = level.getChunk(pos.x() + x, pos.z() + y);
        for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
          if (entry.getValue().getType().equals(BlockEntityTypes.CHEST)) {
            ChestLocation loc = new ChestLocation(entry.getKey().getX(), entry.getKey().getY(), entry.getKey().getZ());
            if (!permanentLocations.contains(loc)) {
              this.locations.add(loc);
            }
          }
        }
      }
    }
    return this.locations;
  }

  @Override
  public @NotNull ChestDump dumpChests() {
    List<ChestLocation> chests = new ArrayList<>();

    LocalPlayer player = Minecraft.getInstance().player;
    ClientPacketListener con = Minecraft.getInstance().getConnection();
    if (con == null || player == null) {
      return new ChestDump(0, chests);
    }

    int loadedChunks = 0;
    ChunkPos pos = player.chunkPosition();
    ClientLevel level = con.getLevel();
    for (int x = -DUMP_CHUNK_RADIUS; x <= DUMP_CHUNK_RADIUS; x++) {
      for (int z = -DUMP_CHUNK_RADIUS; z <= DUMP_CHUNK_RADIUS; z++) {
        LevelChunk chunk = level.getChunkSource().getChunk(pos.x() + x, pos.z() + z, ChunkStatus.FULL, false);
        if (chunk == null) {
          continue;
        }
        loadedChunks++;
        for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
          if (entry.getValue().getType().equals(BlockEntityTypes.CHEST)) {
            chests.add(new ChestLocation(entry.getKey().getX(), entry.getKey().getY(), entry.getKey().getZ()));
          }
        }
      }
    }
    return new ChestDump(loadedChunks, chests);
  }
}
