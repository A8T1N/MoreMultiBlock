package moremultiblock;

import mekanism.common.command.builders.BuildCommand;
import mekanism.common.lib.multiblock.MultiblockManager;
import moremultiblock.common.MMBLang;
import moremultiblock.common.command.builders.MoreMultiBlockBuilders;
import moremultiblock.common.content.vault.VaultCache;
import moremultiblock.common.content.vault.VaultMultiblockData;
import moremultiblock.common.content.vault.VaultValidator;
import moremultiblock.common.registries.MMBBlocks;
import moremultiblock.common.registries.MMBContainerTypes;
import moremultiblock.common.registries.MMBCreativeTabs;
import moremultiblock.common.registries.MMBTileEntityTypes;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@Mod(MoreMultiblock.MODID)
public class MoreMultiblock {

    public static final String MODID = "moremultiblock";
    public static boolean JustEnoughMekanismMultiblocksLoaded = false;
    public static final MultiblockManager<VaultMultiblockData> vaultManager = new MultiblockManager<>("radioactiveWasteVault", VaultCache::new, VaultValidator::new);

    public static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public MoreMultiblock(IEventBus modEventBus, ModContainer modContainer) {
        MMBBlocks.BLOCKS.register(modEventBus);
        MMBTileEntityTypes.TILE_ENTITY_TYPES.register(modEventBus);
        MMBContainerTypes.CONTAINER_TYPES.register(modEventBus);
        MMBCreativeTabs.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, this::registerCommands);
        modEventBus.addListener(MoreMultiblock::onCommonSetup);
    }

    public static void onCommonSetup(FMLCommonSetupEvent event) {
        ModList modList = ModList.get();
        JustEnoughMekanismMultiblocksLoaded = modList.isLoaded("jei_mekanism_multiblocks");
    }

    private void registerCommands(RegisterCommandsEvent event) {
        BuildCommand.register("vault", MMBLang.RADIOACTIVE_WASTE_VAULT, new MoreMultiBlockBuilders.RadioactiveWasteVaultBuilder());
    }
}
