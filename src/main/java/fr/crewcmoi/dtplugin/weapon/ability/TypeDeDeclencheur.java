package fr.crewcmoi.dtplugin.weapon.ability;

public enum TypeDeDeclencheur {
    CLIC_DROIT,
    CLIC_DROIT_ACCROUPI;

    public static TypeDeDeclencheur depuis(boolean joueurAccroupi) {
        if (joueurAccroupi) {
            return CLIC_DROIT_ACCROUPI;
        }
        return CLIC_DROIT;
    }
}
