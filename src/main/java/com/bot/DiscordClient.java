package com.bot;

import com.bot.commands.PresencePlayer;
import com.bot.commands.ServerRegister;
import com.bot.commands.Version;
import com.bot.event.Listener;
import com.bot.mapper.PlayerMapper;
import com.bot.mapper.ServerMapper;
import com.bot.repository.PlayerRepository;
import com.bot.repository.ServerRepository;
import com.bot.utils.TESTE;
import com.bot.utils.relatorio.MetricsPlayersTxt;
import com.jagrosh.jdautilities.command.CommandClientBuilder;
import com.jagrosh.jdautilities.commons.waiter.EventWaiter;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.sharding.DefaultShardManagerBuilder;
import net.dv8tion.jda.api.sharding.ShardManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DiscordClient {

    @Value("${bot.token}")
    public String token;

    @Value("${bot.author}")
    public String author;

    @Value("${bot.prefix}")
    public String prefix;

    private final ServerRepository serverRepository;
    private final ServerMapper serverMapper;
    private final PlayerRepository playerRepository;
    private final PlayerMapper playerMapper;

    public DiscordClient(ServerRepository serverRepository, ServerMapper serverMapper, PlayerRepository playerRepository, PlayerMapper playerMapper) {
        this.serverRepository = serverRepository;
        this.serverMapper = serverMapper;
        this.playerRepository = playerRepository;
        this.playerMapper = playerMapper;
    }

    @Bean
    public EventWaiter eventWaiter() {
        return new EventWaiter();
    }

    @Bean
    public ShardManager buildShared(EventWaiter eventWaiter) {
        try {
            return DefaultShardManagerBuilder
                    .create(
                            GatewayIntent.DIRECT_MESSAGES,
                            GatewayIntent.DIRECT_MESSAGE_REACTIONS,
                            GatewayIntent.GUILD_MESSAGES,
                            GatewayIntent.GUILD_MESSAGE_REACTIONS,
                            GatewayIntent.GUILD_MEMBERS,
                            GatewayIntent.GUILD_PRESENCES,
                            GatewayIntent.GUILD_INVITES,
                            GatewayIntent.GUILD_VOICE_STATES,
                            GatewayIntent.MESSAGE_CONTENT,
                            GatewayIntent.DIRECT_MESSAGES
                    )
                    .setToken(token)
                    .setShardsTotal(-1)
                    .addEventListeners(getClient().build(), eventWaiter, new Listener())
                    .setStatus(OnlineStatus.ONLINE)
                    .build();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Bean
    public CommandClientBuilder getClient() {
        return new CommandClientBuilder()
                .setOwnerId(author)
                .setPrefix(prefix)
                .addCommands(
                        new Version(),
                        new PresencePlayer(playerRepository, serverRepository, playerMapper),
                        new ServerRegister(serverRepository, serverMapper),
                        new TESTE(playerRepository)
                )
                .addSlashCommands(
                        new MetricsPlayersTxt(playerRepository)
                );
    }

}
