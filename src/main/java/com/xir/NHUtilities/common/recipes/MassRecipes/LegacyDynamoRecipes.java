package com.xir.NHUtilities.common.recipes.MassRecipes;

import static goodgenerator.loader.Loaders.compactFusionCoil;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import com.xir.NHUtilities.common.api.enums.WirelessHatchMore;
import com.xir.NHUtilities.main.NHUtilities;

import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.util.GTOreDictUnificator;
import gtPlusPlus.core.material.MaterialMisc;
import tectech.recipe.TTRecipeAdder;
import tectech.thing.CustomItemList;

// Optional 2.7.4 research route only. WirelessHatchRecipe owns the standard assembler route.
enum LegacyDynamoRecipes {

    ULV(ItemList.Hatch_Dynamo_ULV, WirelessHatchMore.dynamoMulti_ULV_2, Materials.MV, 1L, null),
    LV(ItemList.Hatch_Dynamo_LV, WirelessHatchMore.dynamoMulti_LV_2, Materials.HV, 1L, ULV),
    MV(ItemList.Hatch_Dynamo_MV, WirelessHatchMore.dynamoMulti_MV_2, Materials.EV, 1L, LV),
    HV(ItemList.Hatch_Dynamo_HV, WirelessHatchMore.dynamoMulti_HV_2, Materials.IV, 1L, MV),
    EV(ItemList.Hatch_Dynamo_EV, WirelessHatchMore.dynamoMulti_EV_2, Materials.LuV, 1L, HV),
    IV(ItemList.Hatch_Dynamo_IV, WirelessHatchMore.dynamoMulti_IV_2, Materials.ZPM, 1L, EV),
    LuV(ItemList.Hatch_Dynamo_LuV, WirelessHatchMore.dynamoMulti_LuV_2, Materials.UV, 1L, IV),
    ZPM(ItemList.Hatch_Dynamo_ZPM, WirelessHatchMore.dynamoMulti_ZPM_2, Materials.UHV, 1L, LuV),
    UV(ItemList.Hatch_Dynamo_UV, WirelessHatchMore.dynamoMulti_UV_2, Materials.UEV, 1L, ZPM),
    UHV(ItemList.Hatch_Dynamo_UHV, WirelessHatchMore.dynamoMulti_UHV_2, Materials.UIV, 1L, UV),
    UEV(ItemList.Hatch_Dynamo_UEV, WirelessHatchMore.dynamoMulti_UEV_2, Materials.UMV, 1L, UHV),
    UIV(ItemList.Hatch_Dynamo_UIV, WirelessHatchMore.dynamoMulti_UIV_2, Materials.UXV, 1L, UEV),
    UMV(ItemList.Hatch_Dynamo_UMV, WirelessHatchMore.dynamoMulti_UMV_2, Materials.UXV, 4L, UIV),
    UXV(ItemList.Hatch_Dynamo_UXV, WirelessHatchMore.dynamoMulti_UXV_2, Materials.UXV, 16L, UMV);

    final ItemList input;
    final WirelessHatchMore wireless;
    private final Materials circuit;
    private final long circuitCount;
    private final LegacyDynamoRecipes previous;

    LegacyDynamoRecipes(ItemList input, WirelessHatchMore wireless, Materials circuit, long circuitCount,
        LegacyDynamoRecipes previous) {
        this.input = input;
        this.wireless = wireless;
        this.circuit = circuit;
        this.circuitCount = circuitCount;
        this.previous = previous;
    }

    boolean available() {
        return wireless.hasBeenSet() && input.hasBeenSet();
    }

    static void loadResearch() {
        if (
            !ItemList.EnergisedTesseract.hasBeenSet() || !ItemList.Casing_Coil_Superconductor.hasBeenSet()
                || !CustomItemList.Machine_Multi_Transformer.hasBeenSet()
                || !CustomItemList.eM_Power.hasBeenSet()
                || compactFusionCoil == null
        ) {
            NHUtilities.LOG.warn("Missing components for wireless dynamo research; skipping the chain.");
            return;
        }
        for (LegacyDynamoRecipes pair : values()) {
            if (!pair.available() || !pair.addResearch()) {
                NHUtilities.LOG.warn("Wireless dynamo research unavailable at {}; stopping the chain.", pair);
                return;
            }
        }
    }

    private boolean addResearch() {
        int eu = (int) TierEU.RECIPE_UMV;
        return TTRecipeAdder.addResearchableAssemblylineRecipe(
            previous == null ? ItemList.EnergisedTesseract.get(1) : previous.wireless.get(1),
            500_000,
            2000,
            eu,
            4,
            new Object[] { input.get(1), new ItemStack(compactFusionCoil, 1),
                ItemList.Casing_Coil_Superconductor.get(1), CustomItemList.Machine_Multi_Transformer.get(1),
                CustomItemList.eM_Power.get(2), GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SpaceTime, 2),
                GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Infinity, 1),
                new Object[] { OrePrefixes.circuit.get(circuit), circuitCount }, ItemList.EnergisedTesseract.get(1) },
            new FluidStack[] { MaterialMisc.MUTATED_LIVING_SOLDER.getFluidStack(1296),
                Materials.ExcitedDTEC.getFluid(500) },
            wireless.get(1),
            400,
            eu);
    }
}
