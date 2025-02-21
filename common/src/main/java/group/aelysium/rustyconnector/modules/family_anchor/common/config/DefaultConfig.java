package group.aelysium.rustyconnector.modules.family_anchor.common.config;

import group.aelysium.declarative_yaml.*;
import group.aelysium.declarative_yaml.annotations.Config;
import group.aelysium.declarative_yaml.annotations.Namespace;
import group.aelysium.rustyconnector.RC;
import group.aelysium.rustyconnector.common.crypt.AES;
import group.aelysium.rustyconnector.common.errors.Error;
import group.aelysium.rustyconnector.modules.family_anchor.common.AnchorRegistry;
import group.aelysium.rustyconnector.proxy.player.Player;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Namespace("rustyconnector-modules")
@Config("/rcm-familyAnchor/config.yml")
public class DefaultConfig {
    protected List<AnchorRegistry.Config> anchors = List.of(
            new AnchorRegistry.Config(
                    "lobby",
                    "hub",
                    Player.Connection.Power.MINIMAL
            ),
            new AnchorRegistry.Config(
                    "lobby",
                    "spawn",
                    Player.Connection.Power.MINIMAL
            )
    );

    public AnchorRegistry.Tinder tinder() {
        return new AnchorRegistry.Tinder(this.anchors);
    }

    public static DefaultConfig New() throws IOException {
        return DeclarativeYAML.From(DefaultConfig.class);
    }
}
