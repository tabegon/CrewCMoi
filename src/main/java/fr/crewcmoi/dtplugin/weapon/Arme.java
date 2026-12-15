package fr.crewcmoi.dtplugin.weapon;

import java.util.List;
import org.bukkit.Material;

public record Arme(IdentifiantArme identifiant, String nom, boolean nomSurLItem, Material materiau,
                   List<String> description) {
}
