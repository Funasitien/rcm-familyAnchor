package group.aelysium.rustyconnector.modules.family_anchor;

import com.google.inject.Inject;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.plugin.PluginDescription;
import com.velocitypowered.api.proxy.ConsoleCommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import group.aelysium.rustyconnector.modules.family_anchor.common.command.Client;
import group.aelysium.rustyconnector.modules.family_anchor.common.command.CommonCommands;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.annotations.AnnotationParser;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.velocity.VelocityCommandManager;

import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RCMFamilyAnchor implements PluginContainer {
    private final ExecutorService commandExecutor = Executors.newCachedThreadPool();

    @Inject
    public RCMFamilyAnchor(ProxyServer server) {

        CommandManager<Client> commandManager = new VelocityCommandManager<>(
                this,
                server,
                ExecutionCoordinator.asyncCoordinator(),
                SenderMapper.create(
                        sender -> {
                            if(sender instanceof ConsoleCommandSource console) return new VelocityClient.Console(console);
                            if(sender instanceof Player player) return new VelocityClient.Player(player);
                            return new VelocityClient.Other(sender);
                        },
                        Client::toSender
                )
        );
        AnnotationParser<Client> annotationParser = new AnnotationParser<>(
                commandManager,
                Client.class
        );

        annotationParser.parse(new CommonCommands());
    }

    @Subscribe
    public void onLoad(ProxyInitializeEvent event) throws Exception {
    }

    @Subscribe
    public void onUnload(ProxyShutdownEvent event) {
    }

    @Override
    public PluginDescription getDescription() {
        return () -> "rustyconnector-rcm-familyAnchor";
    }

    @Override
    public Optional<?> getInstance() {
        return Optional.of(this);
    }

    @Override
    public ExecutorService getExecutorService() {
        return this.commandExecutor;
    }
}
