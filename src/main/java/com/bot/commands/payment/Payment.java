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
import com.bot.entity.MethodEntity;
import com.bot.entity.PaymentEntity;
import com.bot.entity.ServerEntity;
import com.bot.entity.SubscriptionEntity;
import com.bot.entity.TransactionQrCodePixEntity;
import com.bot.mapper.TransactionQrCodePixMapper;
import com.bot.repository.MethodRepository;
import com.bot.repository.PaymentRepository;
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
    private final PaymentRepository paymentRepository;
    private final MethodRepository methodRepository;
    private final RoleRepository roleRepository;

    public Payment(
            TransactionQrCodePixRepository transactionQrCodePixRepository,
            ServerRepository serverRepository,
            TransactionQrCodePixMapper transactionQrCodePixMapper,
            SubscriptionRepository subscriptionRepository,
            @Value("api.abacatepay.dev") String abacateapi,
            PaymentRepository paymentRepository,
            MethodRepository methodRepository, RoleRepository roleRepository
    ) {
        this.name = "payment";
        this.help = "Generates a PIX QR code to pay for your selected plan.";
        this.options.add(
                0, new OptionData(OptionType.STRING, "plan", "Select the desired plan", true)
                        .addChoice("PRO - R$ 22,79 /month", "pro")
        );
        this.options.add(
                1, new OptionData(OptionType.STRING, "method", "Select the payment method", true)
                        .addChoice("PIX", "pix")
        );
        this.transactionQrCodePixRepository = transactionQrCodePixRepository;
        this.serverRepository = serverRepository;
        this.transactionQrCodePixMapper = transactionQrCodePixMapper;
        this.subscriptionRepository = subscriptionRepository;
        this.abacateapi = abacateapi;
        this.paymentRepository = paymentRepository;
        this.methodRepository = methodRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    protected void execute(SlashCommandEvent slashCommandEvent) {
        slashCommandEvent.deferReply(true).queue();

        String guildId = slashCommandEvent.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        HasPermission hasPermission = new HasPermission(roleRepository, serverRepository, subscriptionRepository);

        if(hasPermission.hasPermissionCommand(slashCommandEvent) == false) {
            Components components = new Components();
            EmbedBuilder embed = components.notice("#FF0000", "You do not have permission to run this command.");
            slashCommandEvent.getHook().editOriginalEmbeds(embed.build()).queue();
            return;
        }

        String method = slashCommandEvent.optString("method");

        if(method.equals("pix")) {

            String url = "https://api.abacatepay.com/v2/transparents/create";
            String accessToken = "Bearer " + abacateapi;

            Optional<ServerEntity> serverEntity = serverRepository.findServerEntityByGuildid(guildId);
            if(!serverEntity.isPresent()) {
                slashCommandEvent.getHook().editOriginal("Server not found.").queue();
                return;
            }

            Optional<SubscriptionEntity> subscriptionEntity = subscriptionRepository.findByServer(serverEntity.get());
            if(!subscriptionEntity.isPresent()) {
                slashCommandEvent.getHook().editOriginal("Subscription not found.").queue();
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

            slashCommandEvent.getHook()
                            .editOriginalEmbeds(embed.build())
                            .setFiles(FileUpload.fromData(qrInputStream, "qrcode.png"))
                            .queue();

            Optional<MethodEntity> methodEntity = methodRepository.findMethodEntityByDescription(MethodEntity.Method.PIX_QRCODE);

            PaymentEntity payment = new PaymentEntity();
            payment.setServer(serverEntity.get());
            payment.setSubscriptionEntity(subscriptionEntity.get());
            payment.setMethod(methodEntity.get());
            payment.setTransactionQrCodePixEntity(transactionQrCodePixEntity);

            paymentRepository.save(payment);
        }
    }

}
