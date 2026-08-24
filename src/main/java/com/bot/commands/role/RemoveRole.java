package com.bot.commands.role;

import com.bot.entity.RoleEntity;
import com.bot.repository.RoleRepository;
import com.bot.repository.ServerRepository;
import com.bot.utils.Components;
import com.bot.utils.permissions.IsAdm;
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
public class RemoveRole extends SlashCommand {

    private final RoleRepository roleRepository;

    public RemoveRole(RoleRepository roleRepository, ServerRepository serverRepository) {
        this.name = "remove-role-bot-permission";
        this.help = "Este comando remove uma permissão de role para utilizar o bot.";

        this.options.add(
                0, new OptionData(OptionType.ROLE, "role", "Selecione a role", true)
        );

        this.roleRepository = roleRepository;
    }

    @Override
    protected void execute(SlashCommandEvent slashCommandEvent) {
        slashCommandEvent.deferReply(true).queue();

        String guildId = slashCommandEvent.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        Components components = new Components();
        IsAdm permissions = new IsAdm();

        Member member = slashCommandEvent.getMember();
        if(!permissions.isAdmin(member)) {
            EmbedBuilder embed = components.notice("#FF0000", "Você não tem permissão para executar este comando.");
            slashCommandEvent.getHook()
                    .editOriginalEmbeds(embed.build())
                    .queue();
            return;
        }

        String roleid = slashCommandEvent.optString("role");

        Optional<RoleEntity> role = roleRepository.findRoleEntitieByRoleid(roleid);
        if(role.isEmpty()) {
            EmbedBuilder embed = components.notice("#FF0000", "Essa role não está registrada no banco de dados. Utilize o comando **/add-role-bot-permission** para adicioná-la.");
            slashCommandEvent.getHook()
                    .editOriginalEmbeds(embed.build())
                    .queue();
            return;
        }

        roleRepository.deleteById(role.get().getId());

        EmbedBuilder embed = components.notice("#39FF14", "Role deletada com sucesso.");
        slashCommandEvent.getHook()
                .editOriginalEmbeds(embed.build())
                .queue();

    }
}
