package group.aelysium.rustyconnector.modules.family_anchor.common.command;

import group.aelysium.rustyconnector.RC;
import group.aelysium.rustyconnector.common.errors.Error;
import group.aelysium.rustyconnector.modules.family_anchor.common.AnchorRegistry;
import group.aelysium.rustyconnector.proxy.ProxyKernel;
import group.aelysium.rustyconnector.proxy.family.Family;
import group.aelysium.rustyconnector.shaded.group.aelysium.ara.Flux;
import net.kyori.adventure.text.Component;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.TimeUnit;

@Permission("rustyconnector.commands.rc")
public class CommonCommands {

    @Command("anchor")
    public void handleAnchor(@NotNull Client.Player<?> client) {
        try {
            Flux<AnchorRegistry> anchorsFlux = RC.Kernel().fetchModule("AnchorRegistry");
            if (anchorsFlux == null) {
                client.send(RC.Lang("rcm-familyAnchor-missingAnchor").generate());
                return;
            }

            AnchorRegistry anchors = anchorsFlux.get();
            // For demo, we use a blank alias, but in practice, this should be parameterized.
            Flux<AnchorRegistry.Anchor> anchorFlux = anchors.fetch("");
            if (anchorFlux == null) {
                client.send(RC.Lang("rcm-familyAnchor-missingAnchor").generate());
                return;
            }

            AnchorRegistry.Anchor anchor = anchorFlux.get();

            Flux<? extends Family> familyFlux = anchor.resolveFamily().orElse(null);
            if (familyFlux == null) {
                client.send(RC.Lang("rcm-familyAnchor-missingFamily").generate());
                return;
            }

            Family family = familyFlux.get(10, TimeUnit.SECONDS);
            if (family == null) {
                client.send(RC.Lang("rcm-familyAnchor-missingFamily").generate());
                return;
            }

            family.connect(RC.P.Adapter().convertToRCPlayer(client.source), anchor.config().power());
        } catch (Exception e) {
            RC.Error(Error.from(e).urgent(true));
        }
    }
}
