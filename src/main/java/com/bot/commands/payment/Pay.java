package com.bot.commands.payment;

import com.bot.dto.response.CheckPayResDto;
import com.bot.entity.ServerEntity;
import com.bot.entity.TransactionQrCodePixEntity;
import com.bot.repository.ServerRepository;
import com.bot.repository.TransactionQrCodePixRepository;
import com.bot.utils.Components;
import com.bot.utils.SchemaContext;
import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import net.dv8tion.jda.api.EmbedBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Optional;

@Service
public class Pay extends SlashCommand {

    // validar pagamento
    // ativar plano PRO

    private final TransactionQrCodePixRepository transactionQrCodePixRepository;
    private  final ServerRepository serverRepository;
    private final String abacateapi;

    public Pay(
            TransactionQrCodePixRepository transactionQrCodePixRepository, ServerRepository serverRepository,
            @Value("api.abacatepay.dev") String abacateapi
    ) {
        this.name = "pay";
        this.transactionQrCodePixRepository = transactionQrCodePixRepository;
        this.serverRepository = serverRepository;
        this.abacateapi = abacateapi;
    }

    @Override
    protected void execute(SlashCommandEvent slashCommandEvent) {
        String guildId = slashCommandEvent.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(slashCommandEvent.getGuild().getId());

        OffsetDateTime now = OffsetDateTime.now();
        Optional<TransactionQrCodePixEntity> transactionQrCodePix = transactionQrCodePixRepository.findTransactionQrCodePixValid(now, server.get());

        System.out.println(transactionQrCodePix.get());

        if(transactionQrCodePix.isEmpty()) {
            Components components = new Components();

            EmbedBuilder embed = components.notice("#EE4B2B", "Você precisa selecionar um plano utilizando o seguinte comando: `/payment`");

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

        System.out.println(response);

        // validar status se PENDING pessoa ainda não pagou
    }
}
