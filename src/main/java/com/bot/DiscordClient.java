package com.bot;

import com.bot.commands.Version;
import com.bot.commands.payment.Pay;
import com.bot.commands.payment.Payment;
import com.bot.commands.role.AddRole;
import com.bot.commands.role.RemoveRole;
import com.bot.event.Listener;
import com.bot.mapper.*;
import com.bot.repository.*;
import com.bot.service.SchemaService;
import com.bot.commands.audit.MembrosInativos;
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

    @Value("${api.abacatepay.dev}")
    public String abacateapi;

    @Value("${api.resend.prod}")
    private String resendKey;

    @Value("${resend.from}")
    private String resendFrom;

    @Value("${resend.to}")
    private String resendTo;

    private final ServerRepository serverRepository;
    private final ServerMapper serverMapper;
    private final PlayerRepository playerRepository;
    private final PlayerMapper playerMapper;
    private final SchemaService schemaService;
    private final PlanRepository planRepository;
    private final PlanMapper planMapper;
    private final MethodRepository methodRepository;
    private final MethodMapper methodMapper;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;
    private final TransactionQrCodePixRepository transactionQrCodePixRepository;
    private final TransactionQrCodePixMapper transactionQrCodePixMapper;
    private final PaymentMapper paymentMapper;
    private final PaymentRepository paymentRepository;
    private final RoleRepository roleRepository;

    public DiscordClient(ServerRepository serverRepository, ServerMapper serverMapper, PlayerRepository playerRepository, PlayerMapper playerMapper, SchemaService schemaService, PlanRepository planRepository, PlanMapper planMapper, MethodRepository methodRepository, MethodMapper methodMapper, SubscriptionRepository subscriptionRepository, SubscriptionMapper subscriptionMapper, TransactionQrCodePixRepository transactionQrCodePixRepository, TransactionQrCodePixMapper transactionQrCodePixMapper, PaymentMapper paymentMapper, PaymentRepository paymentRepository, RoleRepository roleRepository) {
        this.serverRepository = serverRepository;
        this.serverMapper = serverMapper;
        this.playerRepository = playerRepository;
        this.playerMapper = playerMapper;
        this.schemaService = schemaService;
        this.planRepository = planRepository;
        this.planMapper = planMapper;
        this.methodRepository = methodRepository;
        this.methodMapper = methodMapper;
        this.subscriptionRepository = subscriptionRepository;
        this.subscriptionMapper = subscriptionMapper;
        this.transactionQrCodePixRepository = transactionQrCodePixRepository;
        this.transactionQrCodePixMapper = transactionQrCodePixMapper;
        this.paymentMapper = paymentMapper;
        this.paymentRepository = paymentRepository;
        this.roleRepository = roleRepository;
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
                    .addEventListeners(getClient().build(), eventWaiter, new Listener(playerRepository, schemaService, serverRepository, serverMapper, planRepository, planMapper, methodRepository, methodMapper, subscriptionRepository, subscriptionMapper, resendKey, resendFrom, resendTo))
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
                        new Version()
                )
                .addSlashCommands(
                        new MembrosInativos(playerRepository, serverRepository, subscriptionRepository, roleRepository),
                        new Payment(transactionQrCodePixRepository, serverRepository, transactionQrCodePixMapper, subscriptionRepository, abacateapi, paymentMapper, paymentRepository, methodRepository),
                        new Pay(transactionQrCodePixRepository, serverRepository, abacateapi, subscriptionRepository),
                        new AddRole(roleRepository, serverRepository),
                        new RemoveRole(roleRepository, serverRepository)
                );
    }

}
