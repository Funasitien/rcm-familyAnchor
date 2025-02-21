package group.aelysium.rustyconnector.modules.family_anchor.common;

import group.aelysium.rustyconnector.RC;
import group.aelysium.rustyconnector.common.modules.ModuleParticle;
import group.aelysium.rustyconnector.common.modules.ModuleTinder;
import group.aelysium.rustyconnector.proxy.family.Family;
import group.aelysium.rustyconnector.proxy.player.Player;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class AnchorRegistry implements ModuleParticle {
    private final Map<String, Config> anchors = new ConcurrentHashMap<>();

    protected AnchorRegistry(@NotNull List<Config> anchors) {
        // If people make overlapping aliases they can go fuck themselves
        anchors.forEach(a -> this.anchors.put(a.alias.toLowerCase(), a));
    }

    /**
     * @return A collection containing all the currently active anchors.
     */
    public Collection<Config> anchors() {
        return this.anchors.values();
    }

    /**
     * Searches the anchor registry for the specific alias.
     * @param alias The alias to search for. Case-insensitive.
     * @return An Optional containing the anchor, if it exists. Otherwise, it's empty.
     */
    public Optional<Config> fetch(@NotNull String alias) {
        return Optional.ofNullable(this.anchors.get(alias.toLowerCase()));
    }

    /**
     * Registers a new anchor to the registry.
     * @param alias The alias to register.
     * @param config The anchor to register with the alias.
     */
    public void register(@NotNull String alias, @NotNull Config config) {
        this.anchors.put(alias.toLowerCase(), config);
    }

    /**
     * Removes an anchor from the registry.
     * @param alias The alias of the anchor to remove.
     */
    public void unregister(@NotNull String alias) {
        this.anchors.remove(alias);
    }

    @Override
    public @Nullable Component details() {
        return null;
    }

    @Override
    public void close() throws Exception {
        this.anchors.clear();
    }

    public static class Tinder extends ModuleTinder<AnchorRegistry> {
        private final List<Config> anchors;

        public Tinder(@NotNull List<Config> anchors) {
            super(
                    "AnchorRegistry",
                    "Provides player facing commands for accessing Families."
            );
            this.anchors = anchors;
        }

        @NotNull
        @Override
        public AnchorRegistry ignite() throws Exception {
            return new AnchorRegistry(this.anchors);
        }
    }

    public record Config (
            @NotNull String family,
            @NotNull String alias,
            @Nullable Player.Connection.Power power
    ) {
        public @NotNull Optional<Flux<? extends Family>> resolveFamily() {
            return RC.P.Families().find(this.family);
        }
    }
}
