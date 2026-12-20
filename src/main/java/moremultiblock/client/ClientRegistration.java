package moremultiblock.client;

import mekanism.client.ClientRegistrationUtil;
import moremultiblock.MoreMultiblock;
import moremultiblock.client.gui.GuiRadioactiveWasteVault;
import moremultiblock.client.render.tileentity.RenderRadioactiveWasteVault;
import moremultiblock.common.registries.MMBContainerTypes;
import moremultiblock.common.registries.MMBTileEntityTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = MoreMultiblock.MODID, value = Dist.CLIENT)
public class ClientRegistration {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ClientRegistrationUtil.bindTileEntityRenderer(event, RenderRadioactiveWasteVault::new, MMBTileEntityTypes.RADIOACTIVE_WASTE_VAULT, MMBTileEntityTypes.RADIOACTIVE_WASTE_VALVE);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        ClientRegistrationUtil.registerScreen(event, MMBContainerTypes.RADIOACTIVE_WASTE_VAULT, GuiRadioactiveWasteVault::new);
    }
}
