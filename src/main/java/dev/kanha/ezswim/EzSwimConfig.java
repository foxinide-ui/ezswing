package dev.kanha.ezswim;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class EzSwimConfig {

    // how many ticks the pose survives after a sprint reset / band entry
    public static int stickyTicks = 6;

    // how many ticks we tolerate a full exit from water before forcing the player upright
    public static int exitGraceTicks = 3;

    // how many blocks above water still count as "surface band"
    public static int blocksAboveWater = 1;

    // let go of the pose while sneaking
    public static boolean releaseOnSneak = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE =
            FabricLoader.getInstance().getConfigDir().resolve("ezswim.json");

    public static void load() {
        try {
            if (!Files.exists(FILE)) {
                save();
                return;
            }
            Snapshot s = GSON.fromJson(Files.readString(FILE), Snapshot.class);
            if (s == null) return;
            stickyTicks = Math.max(0, s.stickyTicks);
            exitGraceTicks = Math.max(0, s.exitGraceTicks);
            blocksAboveWater = Math.max(0, s.blocksAboveWater);
            releaseOnSneak = s.releaseOnSneak;
        } catch (IOException e) {
            EzSwim.LOG.warn("[EZSwim] config read failed, using defaults", e);
        }
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Snapshot s = new Snapshot();
            s.stickyTicks = stickyTicks;
            s.exitGraceTicks = exitGraceTicks;
            s.blocksAboveWater = blocksAboveWater;
            s.releaseOnSneak = releaseOnSneak;
            Files.writeString(FILE, GSON.toJson(s));
        } catch (IOException e) {
            EzSwim.LOG.warn("[EZSwim] config write failed", e);
        }
    }

    private static final class Snapshot {
        int stickyTicks = 6;
        int exitGraceTicks = 3;
        int blocksAboveWater = 1;
        boolean releaseOnSneak = true;
    }

    private EzSwimConfig() {}
}
