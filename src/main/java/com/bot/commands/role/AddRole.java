package com.bot.commands.role;

import com.bot.entity.RoleEntity;
import com.bot.entity.ServerEntity;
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
public class AddRole extends SlashCommand {

    private final RoleRepository roleRepository;
    private final ServerRepository serverRepository;

    public AddRole(RoleRepository roleRepository, ServerRepository serverRepository) {
        this.name = "add-role-bot-permission";
        this.help = "Anyone with this role will be able to run this bot's commands.";

        this.options.add(
                0, new OptionData(OptionType.ROLE, "role", "Select the role", true)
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
        IsAdm permissions = new IsAdm();

        Member member = slashCommandEvent.getMember();
        if(!permissions.isAdmin(member)) {
            EmbedBuilder embed = components.notice("#FF0000", "You do not have permission to run this command.");
            slashCommandEvent.getHook()
                    .editOriginalEmbeds(embed.build())
                    .queue();
            return;
        }

        String roleid = slashCommandEvent.optString("role");

        Optional<RoleEntity> role = roleRepository.findRoleEntitieByRoleid(roleid);

        if(role.isPresent()) {
            EmbedBuilder embed = components.notice("#FF0000", "This role is already registered in the database. Use the **/remove-role-bot-permission** command to remove it.");
            slashCommandEvent.getHook()
                    .editOriginalEmbeds(embed.build())
                    .queue();
            return;
        }

        Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(guildId);

        if(server.isEmpty()) {
            slashCommandEvent.getHook().editOriginal("Server not found.").queue();
            return;
        }

        RoleEntity roleEntity = new RoleEntity();
        roleEntity.setServer(server.get());
        roleEntity.setRoleid(roleid);

        roleRepository.save(roleEntity);

        String roleName = slashCommandEvent.getGuild().getRoleById(roleid).getName();

        EmbedBuilder embed = components.notice("#FF8C00", "Any member with the role **" + roleName + "** can now run the bot's commands.");
        slashCommandEvent.getHook()
                .editOriginalEmbeds(embed.build())
                .queue();
    }
}
