package moremultiblock.common.content.vault;

import com.mojang.datafixers.util.Either;
import mekanism.api.Action;
import mekanism.api.IContentsListener;
import mekanism.api.MekanismAPITags;
import mekanism.api.SerializationConstants;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.inventory.IInventorySlot;
import mekanism.common.capabilities.chemical.VariableCapacityChemicalTank;
import mekanism.common.config.MekanismConfig;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.integration.computer.annotation.SyntheticComputerMethod;
import mekanism.common.integration.computer.annotation.WrappingComputerMethod;
import mekanism.common.inventory.container.slot.ContainerSlotType;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.inventory.slot.chemical.ChemicalInventorySlot;
import mekanism.common.lib.multiblock.IValveHandler;
import mekanism.common.lib.multiblock.MultiblockData;
import mekanism.common.registries.MekanismChemicals;
import mekanism.common.tile.interfaces.IFluidContainerManager.ContainerEditMode;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.NBTUtils;
import moremultiblock.common.tile.multiblock.TileEntityRadioactiveWasteVault;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

public class VaultMultiblockData extends MultiblockData implements IValveHandler {

    private long lastProcessTick;
    private int processTicks;

    @ContainerSync
    @SyntheticComputerMethod(getter = "getContainerEditMode")
    public ContainerEditMode editMode = ContainerEditMode.BOTH;

    @ContainerSync
    public final IChemicalTank wasteTank;

    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getInputItem", docPlaceholder = "input slot")
    ChemicalInventorySlot inputSlot;

    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getOutputItem", docPlaceholder = "output slot")
    ChemicalInventorySlot outputSlot;

    private long wasteTankCapacity;
    public float prevScale;

    public VaultMultiblockData(TileEntityRadioactiveWasteVault tile) {
        super(tile);

        IContentsListener saveAndComparator = createSaveAndComparator();

        wasteTank = VariableCapacityChemicalTank.create(
                this::getWasteTankCapacity,
                this.formedBiPred(),
                this.formedBiPred(),
                chemical -> chemical.is(MekanismChemicals.NUCLEAR_WASTE) || chemical.is(MekanismChemicals.SPENT_NUCLEAR_WASTE),
                ChemicalAttributeValidator.ALWAYS_ALLOW,
                saveAndComparator
        );

        chemicalTanks.add(wasteTank);
        inventorySlots.addAll(createBaseInventorySlots());
    }

    private List<IInventorySlot> createBaseInventorySlots() {
        List<IInventorySlot> inventorySlots = new ArrayList<>();
        inventorySlots.add(inputSlot = ChemicalInventorySlot.drain(wasteTank, this, 146, 25));
        inventorySlots.add(outputSlot = ChemicalInventorySlot.fill(wasteTank, this, 146, 55));
        inputSlot.setSlotType(ContainerSlotType.INPUT);
        outputSlot.setSlotType(ContainerSlotType.OUTPUT);
        return inventorySlots;
    }

    @Override
    public boolean tick(Level world) {
        boolean needsPacket = super.tick(world);

        if (world.getGameTime() > lastProcessTick) {
            lastProcessTick = world.getGameTime();

            if (MekanismConfig.general.radioactiveWasteBarrelDecayAmount.get() > 0
                    && !wasteTank.isEmpty()
                    && !wasteTank.getStack().is(MekanismAPITags.Chemicals.WASTE_BARREL_DECAY_BLACKLIST)
                    && ++processTicks >= MekanismConfig.general.radioactiveWasteBarrelProcessTicks.get()) {
                processTicks = 0;
                wasteTank.shrinkStack(MekanismConfig.general.radioactiveWasteBarrelDecayAmount.get() * getVolume(), Action.EXECUTE);
            }
        }

        inputSlot.drainTank();
        outputSlot.fillTank();

        float scale = getScale();
        if (scale != prevScale) {
            prevScale = scale;
            needsPacket = true;
        }

        return needsPacket;
    }

    @Override
    public void readUpdateTag(CompoundTag tag, HolderLookup.Provider provider) {
        super.readUpdateTag(tag, provider);
        NBTUtils.setFloatIfPresent(tag, SerializationConstants.SCALE, scale -> prevScale = scale);
        NBTUtils.setChemicalStackIfPresent(provider, tag, SerializationConstants.CHEMICAL, wasteTank::setStack);
        readValves(tag);
    }

    @Override
    public void writeUpdateTag(CompoundTag tag, HolderLookup.Provider provider) {
        super.writeUpdateTag(tag, provider);
        tag.putFloat(SerializationConstants.SCALE, prevScale);
        tag.put(SerializationConstants.CHEMICAL, wasteTank.getStack().saveOptional(provider));
        writeValves(tag);
    }

    private float getScale() {
        return MekanismUtils.getScale(prevScale, wasteTank);
    }

    @ComputerMethod
    public long getWasteTankCapacity() {
        return wasteTankCapacity;
    }

    @Override
    public void setVolume(int volume) {
        if (getVolume() != volume) {
            super.setVolume(volume);
            wasteTankCapacity = volume * MekanismConfig.general.radioactiveWasteBarrelMaxChemical.get();
        }
    }

    @Override
    protected int getMultiblockRedstoneLevel() {
        long capacity = getWasteTankCapacity();
        return MekanismUtils.redstoneLevelFromContents(getStoredAmount(), capacity);
    }

    private long getStoredAmount() {
        return wasteTank.getStored();
    }

    public IChemicalTank getWasteTank() {
        return wasteTank;
    }

    @ComputerMethod
    public void setContainerEditMode(ContainerEditMode mode) {
        if (editMode != mode) {
            editMode = mode;
            markDirty();
        }
    }

    public boolean isEmpty() {
        return wasteTank.isEmpty();
    }

    // Computer related methods

    @ComputerMethod
    void incrementContainerEditMode() {
        setContainerEditMode(editMode.getNext());
    }

    @ComputerMethod
    void decrementContainerEditMode() {
        setContainerEditMode(editMode.getPrevious());
    }

    @ComputerMethod
    Either<ChemicalStack, FluidStack> getStored() {
        return Either.left(getWasteTank().getStack());
    }

    @ComputerMethod
    double getFilledPercentage() {
        long capacity = getWasteTankCapacity();
        return getStoredAmount() / (double) capacity;
    }

    // End computer related methods
}
