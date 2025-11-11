package group.aelysium.rustyconnector.modules.family_anchor.common;

import group.aelysium.rustyconnector.RC;
import group.aelysium.rustyconnector.common.errors.Error;
import group.aelysium.rustyconnector.common.modules.ExternalModuleBuilder;
import group.aelysium.rustyconnector.common.modules.Module;
import group.aelysium.rustyconnector.common.modules.ModuleCollection;
import group.aelysium.rustyconnector.common.modules.ModuleHolder;
import group.aelysium.rustyconnector.proxy.ProxyKernel;
import group.aelysium.rustyconnector.proxy.family.Family;
import group.aelysium.rustyconnector.proxy.player.Player;
import group.aelysium.rustyconnector.shaded.group.aelysium.ara.Flux;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static net.kyori.adventure.text.Component.join;

public class AnchorRegistry implements Module, ModuleHolder<AnchorRegistry.Anchor> {
    private final ModuleCollection<Anchor> anchors = new ModuleCollection<>();

    public void unregister(@NotNull String alias) {
        this.anchors.unregisterModule(alias.toLowerCase());
    }

    public void register(@NotNull Module.Builder<Anchor> builder) throws Exception {
        this.anchors.registerModule(builder.name.toLowerCase(), builder);
    }

    public @Nullable Flux<Anchor> fetch(@NotNull String alias) {
        return this.anchors.fetchModule(alias.toLowerCase());
    }

    public @NotNull Map<String, Flux<Anchor>> anchors() {
        return Map.copyOf(this.anchors.modules());
    }

    @Override
    public Map<String, Flux<Anchor>> modules() {
        return Collections.unmodifiableMap(this.anchors.modules());
    }

    @Override
    public void close() throws Exception {
        this.anchors.close();
    }

    @Override
    public @Nullable Component details() {
        return join(
                JoinConfiguration.newlines(),
                RC.Lang("rustyconnector-keyValue").generate("Available Anchors", String.join(", ", this.anchors.modules().keySet()))
        );
    }

    // ============================================================
    // BUILDER
    // ============================================================

    public static class Builder extends ExternalModuleBuilder<AnchorRegistry> {
        private final List<Anchor.Config> configs;

        public Builder(@NotNull List<Anchor.Config> configs) {
            this.configs = configs;
        }

        @Override
        public void bind(@NotNull ProxyKernel kernel, @NotNull AnchorRegistry instance) {
            // optional: bind events or other modules if needed
        }

        @NotNull
        @Override
        public AnchorRegistry onStart(@NotNull Context context) throws Exception {
            AnchorRegistry registry = new AnchorRegistry();

            for (Anchor.Config config : this.configs) {
                registry.register(new Module.Builder<>(config.alias().toLowerCase(), "Anchor for family " + config.family()) {
                    @Override
                    public Anchor get() {
                        try {
                            return new Anchor(config);
                        } catch (Exception e) {
                            RC.Error(Error.from(e).whileAttempting("To generate the anchor " + config.alias()));
                        }
                        return null;
                    }
                });
            }

            return registry;
        }
    }

    // ============================================================
    // ANCHOR MODULE
    // ============================================================

    public static class Anchor implements Module {
        private final Config config;

        public Anchor(@NotNull Config config) {
            this.config = config;
        }

        public @NotNull Config config() {
            return this.config;
        }

        public @NotNull Optional<Flux<? extends Family>> resolveFamily() {
            return Optional.ofNullable(RC.P.Families().find(this.config.family()));
        }

        @Override
        public @Nullable Component details() {
            return Component.text("Family: " + this.config.family() + ", Alias: " + this.config.alias());
        }

        @Override
        public void close() throws Exception {
            // clean up anything if necessary
        }

        public record Config(
                @NotNull String family,
                @NotNull String alias,
                @Nullable Player.Connection.Power power
        ) {}
    }
}
