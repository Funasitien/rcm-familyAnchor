package group.aelysium.rustyconnector.modules.family_anchor.commands;

import group.aelysium.rustyconnector.RC;
import group.aelysium.rustyconnector.common.errors.Error;
import group.aelysium.rustyconnector.modules.family_anchor.common.command.Client;
import group.aelysium.rustyconnector.proxy.family.Family;
import group.aelysium.rustyconnector.proxy.family.Server;
import group.aelysium.rustyconnector.proxy.player.Player;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.format.NamedTextColor.DARK_BLUE;

@Command("rc")
@Permission("rustyconnector.commands.rc")
public final class CommandRusty {
    @Command("send <playerTarget> <target>")
    public void qxeafgbinengqytu(Client.Console<?> client, String playerTarget, String target) {
        Player player = findPlayer(client, playerTarget);
        if (player == null) return;

        boolean isServer = RC.P.Server(target).isPresent();
        boolean isFamily = RC.P.Family(target).isPresent();

        if(isServer && isFamily) {
            client.send(text("Both a server and family have the id `"+target+"`. Please clarify if you want to send the player to a family or a server.", DARK_BLUE));
            return;
        }

        Player.Connectable connectable = null;
        if(isServer) connectable = RC.P.Server(target).orElseThrow();
        if(isFamily) connectable = RC.P.Family(target).orElseThrow();

        if(connectable == null) {
            client.send(RC.Lang("rustyconnector-sendFail").generate(target));
            return;
        }

        try {
            Player.Connection.Request request = connectable.connect(player);
            Player.Connection.Result result = request.result().get(30, TimeUnit.SECONDS);

            if (result.connected()) return;

            client.send(result.message());
        } catch (Exception e) {
            RC.Error(Error.from(e).urgent(true));
        }
    }

    @Command("send <playerTarget> <target> family")
    public void mgwsedhgsmudghug(Client.Console<?> client, String playerTarget, String target) {
        Player player = findPlayer(client, playerTarget);
        if (player == null) return;

        Player.Connectable connectable = RC.P.Family(target).orElseThrow();

        try {
            Player.Connection.Request request = connectable.connect(player);
            Player.Connection.Result result = request.result().get(30, TimeUnit.SECONDS);

            if (result.connected()) return;

            client.send(result.message());
        } catch (Exception e) {
            RC.Error(Error.from(e).urgent(true));
        }
    }
    @Command("send <playerTarget> <target> server")
    public void zmasuiymddiumgsa(Client.Console<?> client, String playerTarget, String target) {
        Player player = findPlayer(client, playerTarget);
        if (player == null) return;

        Player.Connectable connectable =  RC.P.Server(target).orElseThrow();

        try {
            Player.Connection.Request request = connectable.connect(player);
            Player.Connection.Result result = request.result().get(30, TimeUnit.SECONDS);

            if (result.connected()) return;

            client.send(result.message());
        } catch (Exception e) {
            RC.Error(Error.from(e).urgent(true));
        }
    }

    @Command("server")
    @Command("servers")
    public void ftuynemwdiuemhid(Client.Console<?> client) {
        client.send(RC.Lang("rustyconnector-servers").generate());
    }

    @Command("server <serverID>")
    @Command("servers <serverID>")
    public void fneriygwehmigimh(Client.Console<?> client, String serverID) {
        try {
            Server server = RC.P.Server(serverID)
                    .orElseThrow(()->new NoSuchElementException("No server with the id '"+serverID+"' exists."));
            client.send(RC.Lang("rustyconnector-serverDetails").generate(server));
        } catch (Exception e) {
            RC.Error(Error.from(e).urgent(true));
        }
    }

    @Command("family")
    @Command("families")
    public void tdrdolhxvcjhaskb(Client.Console<?> client) {
        client.send(RC.Lang("rustyconnector-details").generate("Families", "All of the families currently registered to on the proxy.", Optional.of(RC.P.Families())));
    }

    @Command("family <id>")
    @Command("families <id>")
    public void mfndwqqzuiqmesyn(Client.Console<?> client, String id) {
        try {
            Family family = RC.P.Family(id)
                    .orElseThrow(()->new NoSuchElementException("No family with the id ["+id+"] exists."));
            
            client.send(RC.Lang("rustyconnector-details").generate(family.id(), "", Optional.of(family)));
        } catch (Exception e) {
            RC.Error(Error.from(e).urgent(true));
        }
    }
    @Command("family <id> reload")
    @Command("families <id> reload")
    public void mfndwqqzwodmesyn(Client.Console<?> client, String id) {
        try {
            client.send(RC.Lang("rustyconnector-waiting").generate());

            // Retrieve the module flux for the specified family ID
            RC.ModuleFlux(id).rebuild();

            client.send(RC.Lang("rustyconnector-finished").generate());
        } catch (Exception e) {
            RC.Error(Error.from(e).urgent(true));
        }
    }



    private Player findPlayer(Client.Console<?> client, String playerTarget) {
        Player player = null;
        try {
            player = RC.P.PlayerFromID(playerTarget).orElse(null);
        } catch (Exception ignored) {}
        if (player == null) player = RC.P.PlayerFromUsername(playerTarget).orElse(null);

        if (player == null) {
            client.send(text("No player " + playerTarget + " could be found.", DARK_BLUE));
            return null;
        }
        if (!player.online()) {
            client.send(text(player.username() + " isn't online.", DARK_BLUE));
            return null;
        }

        return player;
    }
}