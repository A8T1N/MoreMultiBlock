package moremultiblock.common.registries;

import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.registration.impl.ContainerTypeDeferredRegister;
import mekanism.common.registration.impl.ContainerTypeRegistryObject;
import moremultiblock.MoreMultiblock;
import moremultiblock.common.tile.multiblock.TileEntityRadioactiveWasteVault;

public class MMBContainerTypes {
    private MMBContainerTypes() {
    }

    public static final ContainerTypeDeferredRegister CONTAINER_TYPES = new ContainerTypeDeferredRegister(MoreMultiblock.MODID);

    // TODO armorSideBarを設定できるカスタムレジスターの作成
    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityRadioactiveWasteVault>> RADIOACTIVE_WASTE_VAULT =
            CONTAINER_TYPES.custom(MMBBlocks.RADIOACTIVE_WASTE_VAULT, TileEntityRadioactiveWasteVault.class)
                    .offset(0, 4)
                    .armorSideBar()
                    .build();
}
