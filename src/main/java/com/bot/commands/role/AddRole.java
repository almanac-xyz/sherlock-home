package com.bot.commands.role;

import com.bot.entity.RoleEntity;
import com.bot.entity.ServerEntity;
import com.bot.repository.RoleRepository;
import com.bot.repository.ServerRepository;
import com.bot.utils.Components;
import com.bot.utils.Permissions;
import com.bot.utils.SchemaContext;
import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AddRole extends SlashCommand {

    private final RoleRepository roleRepository;
    private final ServerRepository serverRepository;

    public AddRole(RoleRepository roleRepository, ServerRepository serverRepository) {
        this.name = "add-role-bot-permission";
        this.help = "Qualquer um com esse role vai conseguir executar os comandos deste bot.";

        this.options.add(
                0, new OptionData(OptionType.ROLE, "role", "Selecione a role", true)
        );

        this.roleRepository = roleRepository;
        this.serverRepository = serverRepository;
    }

    @Override
    protected void execute(SlashCommandEvent slashCommandEvent) {
        slashCommandEvent.deferReply(true).queue();

        String guildId = slashCommandEvent.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        Components components = new Components();
        Permissions permissions = new Permissions();

        Member member = slashCommandEvent.getMember();
        if(!permissions.isAdm(member)) {
            EmbedBuilder embed = components.notice("#FF0000", "Você não tem permissão para executar esse comando.");
            slashCommandEvent.getHook()
                    .editOriginalEmbeds(embed.build())
                    .queue();
            return;
        }

        String roleid = slashCommandEvent.optString("role");

        Optional<RoleEntity> role = roleRepository.findRoleEntitieByRoleid(roleid);

        if(role.isPresent()) {
            EmbedBuilder embed = components.notice("#FF0000", "Essa role já está registrada no banco de dados. Utilize o comando **/remove-role-bot-permission** para removê-la.");
            slashCommandEvent.getHook()
                    .editOriginalEmbeds(embed.build())
                    .queue();
            return;
        }

        Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(guildId);

        if(server.isEmpty()) {
            slashCommandEvent.getHook().editOriginal("Servidor não encontrado.").queue();
            return;
        }

        RoleEntity roleEntity = new RoleEntity();
        roleEntity.setServer(server.get());
        roleEntity.setRoleid(roleid);

        roleRepository.save(roleEntity);

        String roleName = slashCommandEvent.getGuild().getRoleById(roleid).getName();

        EmbedBuilder embed = components.notice("#FF8C00", "Agora, qualquer membro com a role **" + roleName + "** possui permissão para executar os comandos do bot.");
        slashCommandEvent.getHook()
                .editOriginalEmbeds(embed.build())
                .queue();
    }
}
