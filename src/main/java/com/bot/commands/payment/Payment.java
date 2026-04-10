package com.bot.commands.payment;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.text.NumberFormat;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.bot.dto.request.TransactionQrCodePixCreateReqDto;
import com.bot.dto.response.PixPaymentResDto;
import com.bot.entity.ServerEntity;
import com.bot.entity.SubscriptionEntity;
import com.bot.entity.TransactionQrCodePixEntity;
import com.bot.mapper.TransactionQrCodePixMapper;
import com.bot.repository.ServerRepository;
import com.bot.repository.SubscriptionRepository;
import com.bot.repository.TransactionQrCodePixRepository;
import com.bot.utils.Components;
import com.bot.utils.SchemaContext;
import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import net.dv8tion.jda.api.utils.FileUpload;

@Service
public class Payment extends SlashCommand {

    private final TransactionQrCodePixRepository transactionQrCodePixRepository;
    private final ServerRepository serverRepository;
    private final TransactionQrCodePixMapper transactionQrCodePixMapper;
    private final SubscriptionRepository subscriptionRepository;
    private final String abacateapi;

    public Payment(
        TransactionQrCodePixRepository transactionQrCodePixRepository,
        ServerRepository serverRepository, 
        TransactionQrCodePixMapper transactionQrCodePixMapper, 
        SubscriptionRepository subscriptionRepository, 
        @Value("api.abacatepay.dev") String abacateapi) {

        this.name = "payment";
        
        this.options.add(
                0, new OptionData(OptionType.STRING, "plan", "Selecione o plano desejado", true)
                        .addChoice("PRO - R$ 22,79 /mês", "pro")
        );
        this.options.add(
                1, new OptionData(OptionType.STRING, "method", "Selecione o método de pagamento", true)
                        .addChoice("PIX", "pix")
        );
        this.transactionQrCodePixRepository = transactionQrCodePixRepository;
        this.serverRepository = serverRepository;
        this.transactionQrCodePixMapper = transactionQrCodePixMapper;
        this.subscriptionRepository = subscriptionRepository;
        this.abacateapi = abacateapi;
    }

    @Override
    protected void execute(SlashCommandEvent slashCommandEvent) {
        String guildId = slashCommandEvent.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        String method = slashCommandEvent.optString("method");

        if(method.equals("pix")) {

            String url = "https://api.abacatepay.com/v2/transparents/create";
            String accessToken = "Bearer " + abacateapi;
            
            Optional<ServerEntity> serverEntity = serverRepository.findServerEntityByGuildid(guildId);
            if(!serverEntity.isPresent()) {
                slashCommandEvent.reply("Servidor não encontrado.").setEphemeral(true).queue();
                return;
            }

            Optional<SubscriptionEntity> subscriptionEntity = subscriptionRepository.findByServer(serverEntity.get());
            if(!subscriptionEntity.isPresent()) {
                slashCommandEvent.reply("Assinatura não encontrada.").setEphemeral(true).queue();
                return;
            }

            Integer amount = subscriptionEntity.get().getPlan().getPrice();

            JSONObject data = new JSONObject();
            data.put("amount", amount);

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("method", "PIX");
            jsonObject.put("data", data);

            RestClient restClient = RestClient.builder().build();

            PixPaymentResDto response = restClient
                    .post()
                    .uri(url)
                    .header("Authorization", accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(jsonObject.toString())
                    .retrieve()
                    .body(PixPaymentResDto.class);

            Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(slashCommandEvent.getGuild().getId());

            TransactionQrCodePixEntity transactionQrCodePixEntity = transactionQrCodePixMapper.toEntity(new TransactionQrCodePixCreateReqDto(
                    response.data().id(),
                    response.data().amount(),
                    response.data().status(),
                    response.data().devMode(),
                    response.data().brCode(),
                    response.data().brCodeBase64(),
                    response.data().platformFee(),
                    response.data().createdAt(),
                    response.data().updatedAt(),
                    response.data().expiresAt(),
                    false,
                    server.get()
            ));

            transactionQrCodePixRepository.save(transactionQrCodePixEntity);

            String uriBase64 = response.data().brCodeBase64();

            byte[] qrCodeBytes = Base64.getDecoder().decode(uriBase64.substring(uriBase64.indexOf(",") + 1));
            InputStream qrInputStream = new ByteArrayInputStream(qrCodeBytes);

            String formattedAmount = NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(amount / 100.0);

            Components components = new Components();

            EmbedBuilder embed = components.pixPaymentEmbed(formattedAmount, response.data().id());

            slashCommandEvent.getChannel().sendMessageEmbeds(embed.build())
                    .addFiles(FileUpload.fromData(qrInputStream, "qrcode.png"))
                    .queue();
        }
    }

}
