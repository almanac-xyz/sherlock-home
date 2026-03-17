package com.bot.commands;

import com.bot.dto.request.MethodCreateReqDto;
import com.bot.dto.request.PlanCreateReqDto;
import com.bot.dto.request.ServerCreateReqDto;
import com.bot.dto.request.SubscriptionCreateReqDto;
import com.bot.entity.MethodEntity;
import com.bot.entity.PlanEntity;
import com.bot.entity.SubscriptionEntity;
import com.bot.mapper.MethodMapper;
import com.bot.mapper.PlanMapper;
import com.bot.mapper.SubscriptionMapper;
import com.bot.repository.MethodRepository;
import com.bot.repository.PlanRepository;
import com.bot.repository.SubscriptionRepository;
import com.bot.tenant.TenantContext;
import com.bot.utils.Components;
import com.bot.entity.ServerEntity;
import com.bot.mapper.ServerMapper;
import com.bot.repository.ServerRepository;
import com.bot.utils.SchemaContext;
import com.bot.utils.Validations;
import com.jagrosh.jdautilities.command.Command;
import com.jagrosh.jdautilities.command.CommandEvent;
import net.dv8tion.jda.api.EmbedBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;

@Component
public class ServerRegister extends Command {

    private final ServerRepository serverRepository;
    private final ServerMapper serverMapper;
    private final PlanRepository planRepository;
    private final PlanMapper planMapper;
    private final MethodRepository methodRepository;
    private final MethodMapper methodMapper;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;

    @Autowired
    public ServerRegister(ServerRepository serverRepository, ServerMapper serverMapper, PlanRepository planRepository, PlanMapper planMapper, MethodRepository methodRepository, MethodMapper methodMapper, SubscriptionRepository subscriptionRepository, SubscriptionMapper subscriptionMapper) {
        this.name = "register";
        this.serverRepository = serverRepository;
        this.serverMapper = serverMapper;
        this.planRepository = planRepository;
        this.planMapper = planMapper;
        this.methodRepository = methodRepository;
        this.methodMapper = methodMapper;
        this.subscriptionRepository = subscriptionRepository;
        this.subscriptionMapper = subscriptionMapper;
    }

    @Override
    protected void execute(CommandEvent event) {

        String guildId = event.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        String guildName = event.getGuild().getName();

        try {
            Validations validations = new Validations(serverRepository);
            Components components = new Components();

            if(validations.isGuildDb(guildId)) {
                EmbedBuilder embed = components.notice("#FF0000", "Esse servidor já está registrado");
                event.reply(embed.build());
                return;
            }

            ServerEntity server = serverMapper.toEntity(new ServerCreateReqDto(guildId, guildName));
            serverRepository.save(server);

            PlanEntity plan = planMapper.toEntity(new PlanCreateReqDto("premium", 2279, PlanEntity.BillingCycle.MONTHLY));
            planRepository.save(plan);

            MethodEntity method = methodMapper.toEntity(new MethodCreateReqDto(MethodEntity.Method.PIX_QRCODE));
            methodRepository.save(method);

            LocalDateTime currentperiodstart = LocalDateTime.now();
            LocalDateTime currentperiodend = currentperiodstart.plusMonths(1);

            System.out.println(server.getName() + " currentperiodstart " + currentperiodstart);
            System.out.println(server.getName() + " currentperiodend " + currentperiodend);

            SubscriptionEntity subscription = subscriptionMapper.toEntity(new SubscriptionCreateReqDto(
                    server,
                    method,
                    plan,
                    SubscriptionEntity.Status.TRIAL,
                    currentperiodstart,
                    currentperiodend
            ));
            subscriptionRepository.save(subscription);

            EmbedBuilder embed = components.notice("#008000","Seu servidor " + name + " foi registrado com sucesso");
            event.reply(embed.build());
        } catch (Exception e) {
            System.out.println("Error in:");
            e.printStackTrace();
        } finally {
            TenantContext.clear();
        }

    }
}
