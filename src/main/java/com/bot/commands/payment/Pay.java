package com.bot.commands.payment;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.bot.dto.response.CheckPayResDto;
import com.bot.entity.ServerEntity;
import com.bot.entity.SubscriptionEntity;
import com.bot.entity.TransactionQrCodePixEntity;
import com.bot.repository.RoleRepository;
import com.bot.repository.ServerRepository;
import com.bot.repository.SubscriptionRepository;
import com.bot.repository.TransactionQrCodePixRepository;
import com.bot.utils.Components;
import com.bot.utils.SchemaContext;
import com.bot.utils.permissions.HasPermission;
import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;

import net.dv8tion.jda.api.EmbedBuilder;

@Service
public class Pay extends SlashCommand {

    private final TransactionQrCodePixRepository transactionQrCodePixRepository;
    private  final ServerRepository serverRepository;
    private final String abacateapi;
    private final SubscriptionRepository subscriptionRepository;
    private final RoleRepository roleRepository;

    public Pay(
            TransactionQrCodePixRepository transactionQrCodePixRepository, ServerRepository serverRepository,
            @Value("api.abacatepay.dev") String abacateapi,
            SubscriptionRepository subscriptionRepository, RoleRepository roleRepository
    ) {
        this.name = "pay-now";
        this.help = "Checks whether the payment for your selected plan has been confirmed.";
        this.transactionQrCodePixRepository = transactionQrCodePixRepository;
        this.serverRepository = serverRepository;
        this.abacateapi = abacateapi;
        this.subscriptionRepository = subscriptionRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    protected void execute(SlashCommandEvent slashCommandEvent) {
        String guildId = slashCommandEvent.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        HasPermission hasPermission = new HasPermission(roleRepository, serverRepository, subscriptionRepository);

        if(hasPermission.hasPermissionCommand(slashCommandEvent) == false) {
            Components components = new Components();
            EmbedBuilder embed = components.notice("#FF0000", "You do not have permission to run this command.");
            slashCommandEvent.getHook().editOriginalEmbeds(embed.build()).queue();
            return;
        }

        Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(slashCommandEvent.getGuild().getId());

        OffsetDateTime now = OffsetDateTime.now();
        Optional<TransactionQrCodePixEntity> transactionQrCodePix = transactionQrCodePixRepository.findTransactionQrCodePixValid(now, server.get());

        if(transactionQrCodePix.isEmpty()) {
            Components components = new Components();

            EmbedBuilder embed = components.notice("#EE4B2B", "You need to select a plan first using the following command: `/payment`");

            slashCommandEvent.replyEmbeds(embed.build()).setEphemeral(true).queue();
        }

        RestClient restClient = RestClient.builder().build();

        String transactionId = transactionQrCodePix.get().getIdtransaction();

        String url = "https://api.abacatepay.com/v2/transparents/check?id=" + transactionId;
        String accessToken = "Bearer " + abacateapi;

        CheckPayResDto response = restClient
                .get()
                .uri(url)
                .header("Authorization", accessToken)
                .retrieve()
                .body(CheckPayResDto.class);

        Integer amount = transactionQrCodePix.get().getAmount();
        String formattedAmount = NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(amount / 100.0);

        switch (response.data().status()) {
            case "PAID":
                EmbedBuilder embedPaymentConfirmed = new Components().paymentConfirmed("PRO", formattedAmount);
                slashCommandEvent.replyEmbeds(embedPaymentConfirmed.build()).setEphemeral(true).queue();

                Optional<SubscriptionEntity> subscriptionEntity = subscriptionRepository.findSubscriptionEntitiesByGuildId(guildId);

                if(subscriptionEntity.isPresent()) {
                    LocalDateTime currentperiodstart = LocalDateTime.now();
                    LocalDateTime currentperiodend = subscriptionEntity.get().getCurrentperiodend().plusMonths(1);

                    SubscriptionEntity subscription = subscriptionEntity.get();
                    subscription.setStatus(SubscriptionEntity.Status.ACTIVE);
                    subscription.setCurrentperiodstart(currentperiodstart);
                    subscription.setCurrentperiodend(currentperiodend);

                    subscriptionRepository.save(subscription);

                    TransactionQrCodePixEntity transactionQrCodePixEntity = transactionQrCodePix.get();
                    transactionQrCodePixEntity.setPaid(true);
                    transactionQrCodePixEntity.setStatus("PAID");
                    transactionQrCodePixEntity.setCreatedAt(now);
                    transactionQrCodePixEntity.setUpdatedAt(now);
                    transactionQrCodePixEntity.setExpiresAt(now);

                    transactionQrCodePixRepository.save(transactionQrCodePixEntity);
                }
                break;
            case "PENDING":
                EmbedBuilder embedPendingPayment = new Components().pendingPayment("PRO", formattedAmount);
                slashCommandEvent.replyEmbeds(embedPendingPayment.build()).setEphemeral(true).queue();
                break;
            case "CANCELLED":
                EmbedBuilder embedCancelledPayment = new Components().cancelledPayment("PRO", formattedAmount);
                slashCommandEvent.replyEmbeds(embedCancelledPayment.build()).setEphemeral(true).queue();
                break;
            default:
                EmbedBuilder embedPaymentError = new Components().paymentError();
                slashCommandEvent.replyEmbeds(embedPaymentError.build()).setEphemeral(true).queue();
        }
    }
}
