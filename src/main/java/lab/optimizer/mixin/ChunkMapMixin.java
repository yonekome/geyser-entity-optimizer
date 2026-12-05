package lab.optimizer.mixin;

import java.util.*;
import lab.optimizer.FarmPolicy;
import lab.optimizer.AutoPolicy;
import lab.optimizer.FarmPolicy.Tracked;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ChunkMap.class, remap = false)
public abstract class ChunkMapMixin {

    @Shadow @Final
    private ServerLevel level;

    @Shadow @Final
    private Int2ObjectMap<?> entityMap;

    @Unique
    private int optimizer$ticks;

    @Unique
    private int optimizer$reports;

    @Unique
    private Set<Integer> optimizer$previous = new HashSet<>();

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void optimizer$refresh(CallbackInfo ci) {
        var config = FarmPolicy.CONFIG;

        if (!config.enabled()) return;
        if (++optimizer$ticks < config.refreshIntervalTicks()) {
            return;
        }

        optimizer$ticks = 0;

        if (config.regions().isEmpty()
            && optimizer$previous.isEmpty()) {
            FarmPolicy.clear(level);
            return;
        }

        List<ServerPlayer> targets = new ArrayList<>();

        for (ServerPlayer p : level.players()) {
            if (FarmPolicy.target(p)) targets.add(p);
        }

        if (targets.isEmpty()) {
            FarmPolicy.clear(level);
            optimizer$previous.clear();
            return;
        }

        int count = config.regions().size();

        Set<Integer> current = new HashSet<>();
        List<Tracked> exits = new ArrayList<>();
        List<List<Tracked>> buckets = new ArrayList<>();
        List<TreeSet<Integer>> selected = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            buckets.add(new ArrayList<>());
            selected.add(new TreeSet<>());
        }

        for (Object obj : entityMap.values()) {
            if (!(obj instanceof Tracked tracked)) continue;

            Entity e = tracked.optimizer$entity();
            int id = e.getId();
            int region = FarmPolicy.region(e);

            if (region >= 0) {
                current.add(id);
                buckets.get(region).add(tracked);

                if (e.isAlive()) {
                    TreeSet<Integer> ids = selected.get(region);
                    ids.add(id);

                    if (ids.size() >
                        config.regions().get(region).maxVisible()) {
                        ids.pollLast();
                    }
                }

            } else if (optimizer$previous.contains(id)) {
                exits.add(tracked);
            }
        }

        FarmPolicy.update(level, selected);

        boolean report = ++optimizer$reports >= 20;
        if (report) optimizer$reports = 0;
        List<String> snapshots = new ArrayList<>();

        for (ServerPlayer target : targets) {
            int[] updates = new int[count];

            // Hide entities before revealing replacements.
            for (int i = 0; i < count; i++) {
                for (Tracked tracked : buckets.get(i)) {
                    int id = tracked.optimizer$entity().getId();

                    if (!selected.get(i).contains(id)
                        && tracked.optimizer$isTracking(target)) {
                        tracked.optimizer$update(target);
                        updates[i]++;
                    }
                }
            }

            // Reveal selected entities.
            for (int i = 0; i < count; i++) {
                int visible = 0;

                for (Tracked tracked : buckets.get(i)) {
                    int id = tracked.optimizer$entity().getId();

                    if (selected.get(i).contains(id)
                        && !tracked.optimizer$isTracking(target)) {
                        tracked.optimizer$update(target);
                        updates[i]++;
                    }

                    if (report
                        && tracked.optimizer$isTracking(target)) {
                        visible++;
                    }
                }

                if (report && !buckets.get(i).isEmpty()) {
                    String summary = "Region="
                        + config.regions().get(i).name()
                        + " Player=" + target.getScoreboardName()
                        + " Eligible=" + buckets.get(i).size()
                        + " Selected=" + selected.get(i).size()
                        + " Visible=" + visible
                        + " Refresh=" + updates[i];

                    snapshots.add(summary);
                    System.out.println(
                        "[EntityOptimizer] " + summary);
                }
            }

            for (Tracked tracked : exits) {
                tracked.optimizer$update(target);
            }
        }

        if (report) {
            FarmPolicy.recordStats(level, snapshots);
        }

        optimizer$previous = current;
    }

    @Unique
    private int optimizer$autoTicks;

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void optimizer$autoRefresh(CallbackInfo ci) {
        if (!AutoPolicy.enabled()) return;
        if (++optimizer$autoTicks < 10) return;

        optimizer$autoTicks = 0;

        AutoPolicy.refresh(level, entityMap.values());
    }
}
