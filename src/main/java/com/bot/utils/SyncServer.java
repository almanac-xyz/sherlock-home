package com.bot.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.bot.dto.request.MethodCreateReqDto;
import com.bot.dto.request.PlanCreateReqDto;
import com.bot.dto.request.ServerCreateReqDto;
import com.bot.dto.request.SubscriptionCreateReqDto;
import com.bot.entity.MethodEntity;
import com.bot.entity.PlanEntity;
import com.bot.entity.PlayerEntity;
import com.bot.entity.ServerEntity;
import com.bot.entity.SubscriptionEntity;
import com.bot.mapper.MethodMapper;
import com.bot.mapper.PlanMapper;
import com.bot.mapper.ServerMapper;
import com.bot.mapper.SubscriptionMapper;
import com.bot.repository.MethodRepository;
import com.bot.repository.PlanRepository;
import com.bot.repository.PlayerRepository;
import com.bot.repository.ServerRepository;
import com.bot.repository.SubscriptionRepository;
import com.bot.tenant.TenantContext;
import com.bot.utils.email.ResendClient;

import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;

public class SyncServer {

    private final PlayerRepository playerRepository;
    private final ServerRepository serverRepository;
    private final ServerMapper serverMapper;
    private final PlanRepository planRepository;
    private final PlanMapper planMapper;
    private final MethodRepository methodRepository;
    private final MethodMapper methodMapper;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;

    private final String resendKey;
    private final String resendFrom;
    private final String resendTo;

    public SyncServer(
            PlayerRepository playerRepository,
            ServerRepository serverRepository,
            ServerMapper serverMapper,
            PlanRepository planRepository,
            PlanMapper planMapper,
            MethodRepository methodRepository,
            MethodMapper methodMapper,
            SubscriptionRepository subscriptionRepository,
            SubscriptionMapper subscriptionMapper,
            String resendKey,
            String resendFrom,
            String resendTo
    ) {
        this.playerRepository = playerRepository;
        this.serverRepository = serverRepository;
        this.serverMapper = serverMapper;
        this.planRepository = planRepository;
        this.planMapper = planMapper;
        this.methodRepository = methodRepository;
        this.methodMapper = methodMapper;
        this.subscriptionRepository = subscriptionRepository;
        this.subscriptionMapper = subscriptionMapper;
        this.resendKey = resendKey;
        this.resendFrom = resendFrom;
        this.resendTo = resendTo;
    }

    public void syncExistingMembers(Guild guild) {

        String guildId = guild.getId();
        new SchemaContext().setSchema(guildId);

        try {
            List<Member> members = guild.getMembers();
            Set<String> currentMemberIds = members.stream()
                    .map(m -> m.getUser().getId())
                    .collect(Collectors.toSet());

            Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(guildId);

            List<String> existingIds = playerRepository.findAllMemberId().get();
            Set<String> existingSet = new HashSet<>(existingIds);

            List<PlayerEntity> toSave = new ArrayList<>();
            for (Member member : members) {
                if (existingSet.contains(member.getUser().getId()))  {
                    Optional<PlayerEntity> player = playerRepository.findPlayerEntityBymemberid(member.getId());

                    PlayerEntity.Status playerStatusCurrent;

                    playerStatusCurrent = PlayerEntity.Status.OFF;

                    if(!member.getOnlineStatus().equals(OnlineStatus.OFFLINE)) {
                        playerStatusCurrent = PlayerEntity.Status.ON;
                    }

                    if(!playerStatusCurrent.toString().equals(player.get().getStatus())) {

                        LoggerTemplate loggerTemplate = new LoggerTemplate();

                        switch (playerStatusCurrent) {
                            case ON -> {
                                PlayerEntity playerEntity = player.get();
                                playerEntity.setStatus(PlayerEntity.Status.ON.toString());
                                playerEntity.setLastoffline(null);

                                playerRepository.save(playerEntity);

                                loggerTemplate.statusResolve(PlayerEntity.Status.OFF.toString(), PlayerEntity.Status.ON.toString(), member);
                            }
                            case OFF -> {
                                PlayerEntity playerEntity = player.get();
                                playerEntity.setStatus(PlayerEntity.Status.OFF.toString());
                                playerEntity.setLastoffline(new Date());

                                playerRepository.save(playerEntity);

                                loggerTemplate.statusResolve(PlayerEntity.Status.ON.toString(), PlayerEntity.Status.OFF.toString(), member);
                            }
                        }
                    }
                    continue;
                };

                String status = PlayerEntity.Status.ON.toString();

                PlayerEntity playerEntity = new PlayerEntity();

                if (member.getOnlineStatus().equals(OnlineStatus.OFFLINE)) {
                    status = PlayerEntity.Status.OFF.toString();
                    playerEntity.setLastoffline(new Date());
                }

                playerEntity.setMemberid(member.getUser().getId());
                playerEntity.setUsername(member.getUser().getName());
                playerEntity.setGuildname(member.getUser().isBot() ? "isBot" : member.getUser().getGlobalName());
                playerEntity.setStatus(status);
                playerEntity.setIsguildmembrer(true);
                playerEntity.setServer(server.get());
                toSave.add(playerEntity);

                if (toSave.size() == 500) {
                    playerRepository.saveAll(toSave);
                    toSave.clear();
                }
            }

            if (!toSave.isEmpty()) playerRepository.saveAll(toSave);

            List<String> leftMembersList = existingIds.stream()
                    .filter(id -> !currentMemberIds.contains(id))
                    .toList();

            if (!leftMembersList.isEmpty()) {
                playerRepository.markMembersAsLeft(leftMembersList);
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            TenantContext.clear();
        }
    }

    public void registerServer(Guild guild) {
        String guildId = guild.getId();
        new SchemaContext().setSchema(guildId);

        String guildName = guild.getName();

        try {
            Validations validations = new Validations(serverRepository);

            if (validations.isGuildDb(guildId)) {
                System.out.println("Esse servidor já está registrado.");
                return;
            }

            ServerEntity server = serverMapper.toEntity(new ServerCreateReqDto(guildId, guildName));
            serverRepository.save(server);

            PlanEntity plan = planMapper.toEntity(new PlanCreateReqDto("pro", 2279, PlanEntity.BillingCycle.MONTHLY));
            planRepository.save(plan);

            MethodEntity method = methodMapper.toEntity(new MethodCreateReqDto(MethodEntity.Method.PIX_QRCODE));
            methodRepository.save(method);

            LocalDateTime currentperiodstart = LocalDateTime.now();
            LocalDateTime currentperiodend = currentperiodstart.plusMonths(1);

            SubscriptionEntity subscription = subscriptionMapper.toEntity(new SubscriptionCreateReqDto(
                    server,
                    plan,
                    SubscriptionEntity.Status.TRIAL,
                    currentperiodstart,
                    currentperiodend
            ));
            subscriptionRepository.save(subscription);

            System.out.println(guild.getName() + " foi registrado com sucesso.");

            // Disparar email
            ResendClient resendClient = new ResendClient();

            String iconUrl = guild.getIconUrl();

            String initials = guild.getName().length() >= 2
                    ? guild.getName().substring(0, 2).toUpperCase()
                    : guild.getName().toUpperCase();

            String iconHtml = iconUrl != null
                    ? "<img src=\"" + iconUrl + "\" width=\"56\" height=\"56\" "
                      + "style=\"border-radius:50%%;object-fit:cover;display:block;\">"
                    : "<div style=\"width:56px;height:56px;border-radius:50%%;background:#E6F1FB;"
                      + "display:flex;align-items:center;justify-content:center;font-size:16px;"
                      + "font-weight:500;color:#185FA5;flex-shrink:0;\">" + initials + "</div>";

            String boostTierLabel = switch (guild.getBoostTier()) {
                case TIER_1 -> "Nível 1";
                case TIER_2 -> "Nível 2";
                case TIER_3 -> "Nível 3";
                default     -> "Nenhum";
            };
            int boostCount = guild.getBoostCount();

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String createdAt    = guild.getTimeCreated().format(fmt);
            String registeredAt = LocalDateTime.now().format(fmt);
            String trialEnd     = LocalDateTime.now().plusDays(30).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            String ownerName = guild.getOwner() != null
                    ? guild.getOwner().getUser().getName()
                    : "N/A";

            String html = """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:20px;background:#f0f4f8;font-family:sans-serif;">
                <div style="max-width:520px;margin:0 auto;">
                
                  <div style="background:#185FA5;padding:22px 28px;border-radius:12px 12px 0 0;">
                    <p style="margin:0;font-size:11px;color:#B5D4F4;letter-spacing:0.08em;text-transform:uppercase;">Bot Dashboard</p>
                    <p style="margin:6px 0 0;font-size:19px;font-weight:500;color:#ffffff;">Novo servidor registrado</p>
                  </div>
                
                  <div style="background:#ffffff;border:1px solid #e5e7eb;border-top:none;padding:28px;">
                
                    <table style="width:100%%;border-collapse:collapse;margin-bottom:28px;padding-bottom:24px;border-bottom:1px solid #e5e7eb;">
                      <tr>
                        <td style="width:72px;vertical-align:middle;padding-right:16px;">%s</td>
                        <td style="vertical-align:middle;">
                          <p style="margin:0;font-size:17px;font-weight:500;color:#111;">%s</p>
                          <p style="margin:4px 0 0;font-size:13px;color:#888;font-family:monospace;">%s</p>
                        </td>
                      </tr>
                    </table>
                
                    <table style="width:100%%;border-collapse:separate;border-spacing:10px;margin-bottom:18px;">
                      <tr>
                        <td style="background:#E6F1FB;border-radius:8px;padding:14px 16px;width:33%%;">
                          <p style="margin:0;font-size:12px;color:#185FA5;">Membros</p>
                          <p style="margin:6px 0 0;font-size:24px;font-weight:500;color:#0C447C;">%d</p>
                        </td>
                        <td style="background:#E6F1FB;border-radius:8px;padding:14px 16px;width:33%%;">
                          <p style="margin:0;font-size:12px;color:#185FA5;">Canais</p>
                          <p style="margin:6px 0 0;font-size:24px;font-weight:500;color:#0C447C;">%d</p>
                        </td>
                        <td style="background:#f8f8f8;border-radius:8px;padding:14px 16px;width:33%%;">
                          <p style="margin:0;font-size:12px;color:#888;">Boost</p>
                          <p style="margin:6px 0 0;font-size:14px;font-weight:500;color:#111;">%s</p>
                          <p style="margin:2px 0 0;font-size:12px;color:#aaa;">%d boosts</p>
                        </td>
                      </tr>
                    </table>
                
                    <table style="width:100%%;border-collapse:collapse;border:1px solid #e5e7eb;border-radius:8px;overflow:hidden;margin-bottom:24px;">
                      <tr style="border-bottom:1px solid #e5e7eb;">
                        <td style="padding:12px 16px;font-size:13px;color:#888;">Dono</td>
                        <td style="padding:12px 16px;font-size:13px;font-weight:500;color:#111;text-align:right;">%s</td>
                      </tr>
                      <tr style="border-bottom:1px solid #e5e7eb;">
                        <td style="padding:12px 16px;font-size:13px;color:#888;">Criado em</td>
                        <td style="padding:12px 16px;font-size:13px;color:#111;text-align:right;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:12px 16px;font-size:13px;color:#888;">Registrado em</td>
                        <td style="padding:12px 16px;font-size:13px;color:#111;text-align:right;">%s</td>
                      </tr>
                    </table>
                
                    <div style="background:#E6F1FB;border-radius:8px;padding:14px 16px;">
                      <p style="margin:0;font-size:13px;color:#0C447C;"><strong>Trial</strong> ativo por 30 dias — encerra em <strong>%s</strong>.</p>
                    </div>
                
                  </div>
                
                  <div style="background:#f8f8f8;border:1px solid #e5e7eb;border-top:none;padding:12px 28px;border-radius:0 0 12px 12px;">
                    <p style="margin:0;font-size:12px;color:#aaa;">Gerado automaticamente pelo bot.</p>
                  </div>
                
                </div>
                </body>
                </html>
                """.formatted(
                    iconHtml,           // %s  ícone ou iniciais
                    guild.getName(),    // %s  nome do servidor
                    guild.getId(),      // %s  ID (monospace)
                    guild.getMemberCount(),         // %d  membros
                    guild.getChannels().size(),     // %d  canais
                    boostTierLabel,     // %s  tier do boost
                    boostCount,         // %d  quantidade de boosts
                    ownerName,           // %s  dono
                    createdAt,          // %s  criado em
                    registeredAt,       // %s  registrado em
                    trialEnd            // %s  fim do trial
            );

             resendClient.sendEmail(resendKey, resendFrom, resendTo, "Novo servidor registrado no bot.", html);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
