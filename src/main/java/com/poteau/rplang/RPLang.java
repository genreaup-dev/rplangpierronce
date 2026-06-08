package com.poteau.rplang;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class RPLang extends JavaPlugin implements Listener {

    // Langue parlée actuellement par chaque joueur (UUID -> nom de langue)
    private final Map<UUID, String> playerLang = new HashMap<>();
    // Langues déclarées dans le config : nom -> clé de police du resource pack
    private final Map<String, Key> languages = new HashMap<>();
    private String defaultLang;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadLanguages();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("RPLang activé : " + languages.size() + " langue(s) chargée(s).");
    }

    private void loadLanguages() {
        languages.clear();
        defaultLang = getConfig().getString("default-language", "commun").toLowerCase(Locale.ROOT);

        ConfigurationSection section = getConfig().getConfigurationSection("languages");
        if (section != null) {
            for (String name : section.getKeys(false)) {
                String fontId = getConfig().getString("languages." + name + ".font");
                if (fontId != null && !fontId.isBlank()) {
                    // fontId au format "namespace:nom", ex: "rpglang:elfique"
                    languages.put(name.toLowerCase(Locale.ROOT), Key.key(fontId));
                }
            }
        }
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        Player sender = event.getPlayer();
        String lang = playerLang.getOrDefault(sender.getUniqueId(), defaultLang);
        Key font = languages.get(lang);

        // Langue par défaut (commun) ou langue sans police déclarée : rendu normal
        if (font == null) return;

        // On reconstruit le message en appliquant la police custom au texte tapé.
        // displayName = pseudo (avec préfixes éventuels), message = ce que le joueur a tapé.
        event.renderer((source, displayName, message, viewer) ->
                Component.text()
                        .append(displayName)
                        .append(Component.text(": "))
                        .append(message.font(font))
                        .build());
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] args) {
        if (!(s instanceof Player p)) {
            s.sendMessage("Commande réservée aux joueurs.");
            return true;
        }

        if (args.length == 0) {
            p.sendMessage("Langues disponibles : commun, " + String.join(", ", languages.keySet()));
            p.sendMessage("Usage : /lang <langue>");
            return true;
        }

        String choix = args[0].toLowerCase(Locale.ROOT);

        // Revenir au commun
        if (choix.equals("commun") || choix.equals(defaultLang)) {
            playerLang.remove(p.getUniqueId());
            p.sendMessage("Tu t'exprimes maintenant en commun.");
            return true;
        }

        if (!languages.containsKey(choix)) {
            p.sendMessage("Langue inconnue : " + choix);
            return true;
        }

        // Gating RP : il faut "connaître" la langue (permission rplang.speak.<langue>)
        if (!p.hasPermission("rplang.speak." + choix)) {
            p.sendMessage("Tu ne maîtrises pas cette langue.");
            return true;
        }

        playerLang.put(p.getUniqueId(), choix);
        p.sendMessage("Tu t'exprimes maintenant en " + choix + ".");
        return true;
    }
}
