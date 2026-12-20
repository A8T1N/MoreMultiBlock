package moremultiblock.common.config;

import mekanism.common.config.BaseMekanismConfig;
import mekanism.common.config.value.CachedIntValue;
import mekanism.common.config.value.CachedLongValue;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fml.config.ModConfig;

public class MMBConfigs extends BaseMekanismConfig {

    private static final String RADIATION_DECONTAMINATION = "radiation_decontamination";
    ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
    private final ForgeConfigSpec configSpec;

    public final CachedIntValue decontaminationFluidPerTank;
    public final CachedLongValue decontaminationGasPerTank;
    public final CachedLongValue decontaminationMaxWastePerTank;

    MMBConfigs() {

        int maxVolume = 18 * 18 * 18;
        builder.push(RADIATION_DECONTAMINATION);
        decontaminationFluidPerTank = CachedIntValue.wrap(this, builder.comment("Amount of Fluid (mB) that the each block of the radiation decontamination contributes to the volume. Max = volume * fluidTank.")
                .defineInRange("fluidPerTank", 100 * FluidType.BUCKET_VOLUME, 10, Integer.MAX_VALUE / maxVolume));

        decontaminationGasPerTank = CachedLongValue.wrap(this, builder.comment("Amount of Gas (mB) that the each block of the radiation decontamination contributes to the volume. Max = volume * fluidTank.")
                .defineInRange("gasPerTank", 64L * FluidType.BUCKET_VOLUME, 1L, Long.MAX_VALUE / maxVolume));

        decontaminationMaxWastePerTank = CachedLongValue.wrap(this, builder.comment("")
                .defineInRange("maxWastePerTank", 8L * FluidType.BUCKET_VOLUME, 1L, Long.MAX_VALUE / 4_096));

        builder.pop();
        configSpec = builder.build();
    }

    @Override
    public String getFileName() {
        return "more-multiblock";
    }

    @Override
    public ForgeConfigSpec getConfigSpec() {
        return configSpec;
    }

    @Override
    public ModConfig.Type getConfigType() {
        return ModConfig.Type.COMMON;
    }

    @Override
    public boolean addToContainer() {
        return false;
    }
}
