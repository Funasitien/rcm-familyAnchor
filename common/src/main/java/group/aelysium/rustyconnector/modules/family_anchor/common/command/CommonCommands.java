package group.aelysium.rustyconnector.modules.family_anchor.common.command;

import group.aelysium.rustyconnector.RC;
import group.aelysium.rustyconnector.RustyConnector;
import group.aelysium.rustyconnector.common.crypt.NanoID;
import group.aelysium.rustyconnector.common.errors.Error;
import group.aelysium.rustyconnector.common.magic_link.packet.Packet;
import group.aelysium.rustyconnector.common.modules.ModuleHolder;
import group.aelysium.rustyconnector.modules.family_anchor.common.AnchorRegistry;
import group.aelysium.rustyconnector.modules.family_anchor.common.lang.CommonLang;
import group.aelysium.rustyconnector.proxy.family.Family;
import group.aelysium.rustyconnector.shaded.group.aelysium.ara.Particle;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jetbrains.annotations.Nullable;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@Permission("rustyconnector.commands.rc")
public class CommonCommands {
    @Command("anchor")
    public void zvddfvxuzzxvjaon(Client.Player<?> client) {
        try {
            Particle.Flux<?> anchorsFlux = RC.Kernel().fetchModule("AnchorRegistry");
            if(anchorsFlux == null) {
                client.send(RC.Lang("rcm-familyAnchor-missingAnchor").generate());
                return;
            }

            AnchorRegistry anchors = anchorsFlux.getNow().orElse(null);
            if(anchors == null) {
                client.send(RC.Lang("rcm-familyAnchor-missingAnchor").generate());
                return;
            }

            AnchorRegistry.Config anchor = anchors.fetch("").orElse(null);
            if(anchor == null) {
                client.send(RC.Lang("rcm-familyAnchor-missingAnchor").generate());
                return;
            }

            Particle.Flux<? extends Family> familyFlux = anchor.resolveFamily().orElse(null);
            if(familyFlux == null) {
                client.send(RC.Lang("rcm-familyAnchor-missingFamily").generate());
                return;
            }

            Family family = familyFlux.observe(10, TimeUnit.SECONDS);
            if(family == null) {
                client.send(RC.Lang("rcm-familyAnchor-missingFamily").generate());
                return;
            }

            family.connect(RC.P.Adapter().convertToRCPlayer(client.source), anchor.power());
        } catch (Exception e) {
            RC.Error(Error.from(e).urgent(true));
        }
    }
}