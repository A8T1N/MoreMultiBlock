package moremultiblock.common;

import mekanism.api.text.ILangEntry;
import moremultiblock.MoreMultiblock;
import net.minecraft.Util;

public enum MMBLang implements ILangEntry {
    RADIOACTIVE_WASTE_VAULT("gui", "radioactive_waste_vault"),
    DESCRIPTION_RADIOACTIVE_WASTE_VAULT("description", "radioactive_waste_vault"),
    DESCRIPTION_RADIOACTIVE_WASTE_VALVE("description", "radioactive_waste_valve"),

    RADIATION_DECONTAMINATION("decontamination", "radiation_decontamination"),
    RADIATION_DECONTAMINATION_STATS("decontamination", "stats"),
    DECONTAMINATION_ACTIVE("decontamination", "active"),
    DECONTAMINATION_PORT_MODE_CHANGE("decontamination", "port_mode_change"),
    DECONTAMINATION_PORT_MODE_INPUT("decontamination", "port_mode_input"),
    DECONTAMINATION_PORT_MODE_OUTPUT_WASTE("decontamination", "port_mode_output_waste"),
    DECONTAMINATION_PORT_EJECT("decontamination", "configurator.port_eject");

    private final String key;

    MMBLang(String type, String path) {
        this(Util.makeDescriptionId(type, MoreMultiblock.rl(path)));
    }

    MMBLang(String key) {
        this.key = key;
    }

    @Override
    public String getTranslationKey() {
        return key;
    }
}
