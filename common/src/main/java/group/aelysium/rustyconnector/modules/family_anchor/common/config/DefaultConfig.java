package group.aelysium.rustyconnector.modules.family_anchor.common.config;

import group.aelysium.rustyconnector.modules.family_anchor.common.AnchorRegistry;
import group.aelysium.rustyconnector.proxy.player.Player;
import group.aelysium.rustyconnector.shaded.group.aelysium.declarative_yaml.DeclarativeYAML;
import group.aelysium.rustyconnector.shaded.group.aelysium.declarative_yaml.annotations.Config;
import group.aelysium.rustyconnector.shaded.group.aelysium.declarative_yaml.annotations.Namespace;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Namespace("rustyconnector-modules")
@Config("/rcm-familyAnchor/config.yml")
public class DefaultConfig {
    protected List<AnchorRegistry.Anchor.Config> anchors = List.of(
            new AnchorRegistry.Anchor.Config(
                    "lobby",
                    "hub",
                    Player.Connection.Power.MINIMAL
            ),
            new AnchorRegistry.Anchor.Config(
                    "lobby",
                    "spawn",
                    Player.Connection.Power.MINIMAL
            )
    );

    public static DefaultConfig New() throws IOException {
        return DeclarativeYAML.From(DefaultConfig.class);
    }
}
