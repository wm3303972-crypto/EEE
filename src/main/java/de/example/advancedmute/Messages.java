package de.example.advancedmute;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public final class Messages {
    private final AdvancedMute plugin;
    private YamlConfiguration config;

    public Messages(AdvancedMute plugin) { this.plugin = plugin; reload(); }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) plugin.saveResource("messages.yml", false);
        config = YamlConfiguration.loadConfiguration(file);
    }

    public String raw(String key) { return config.getString(key, "<red>Missing message: " + key); }

    public Component component(String key, String... replacements) {
        String message = raw(key);
        for (int i = 0; i + 1 < replacements.length; i += 2)
            message = message.replace("%" + replacements[i] + "%", replacements[i + 1]);
        message = message.replace("%prefix%", raw("prefix"));
        if (message.indexOf('<') >= 0) {
            message = message.replaceAll("(?i)&([0-9a-f])", "<legacy-color-$1>")
                    .replaceAll("(?i)&([k-o])", "<legacy-format-$1>")
                    .replaceAll("(?i)&r", "<reset>");
            String[] colors = {"black","dark_blue","dark_green","dark_aqua","dark_red","dark_purple",
                    "gold","gray","dark_gray","blue","green","aqua","red","light_purple","yellow","white"};
            for (int i = 0; i < colors.length; i++) {
                String code = Integer.toHexString(i);
                message = message.replace("<legacy-color-" + code + ">", "<" + colors[i] + ">");
            }
            String[] formats = {"obfuscated","bold","strikethrough","underlined","italic"};
            for (int i = 0; i < formats.length; i++) {
                char code = "klmno".charAt(i);
                message = message.replace("<legacy-format-" + code + ">", "<" + formats[i] + ">");
            }
            return MiniMessage.miniMessage().deserialize(message);
        }
        return LegacyComponentSerializer.legacyAmpersand().deserialize(message);
    }

    public void send(CommandSender sender, String key, String... replacements) {
        sender.sendMessage(component(key, replacements));
    }

    public String plain(String key) { return raw(key); }
}
