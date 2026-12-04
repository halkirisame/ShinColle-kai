package com.lulan.shincolle.crafting;

import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.GenericShipSpawnEgg;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.shipdata.ShipChoice;
import com.lulan.shincolle.shipdata.ShipDefinition;
import com.lulan.shincolle.shipdata.ShipDefinitionRegistry;
import com.lulan.shincolle.utility.CalcHelper;
import com.lulan.shincolle.utility.LogHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Ship roll calculator for shipyard construction.
 * <p>
 * Roll system:
 * 1. rollShipType() - determines ship class via normal distribution
 * 2. getBuildResultShip() - creates spawn egg ItemStack with material NBT
 */
public class ShipCalc {

    /**
     * Roll tables: {shipClassId, materialMean, modifiedMaterialType}
     */
    private static final List<int[]> SHIP_SMALL = new ArrayList<>();
    private static final List<int[]> SHIP_LARGE = new ArrayList<>();
    private static final AtomicBoolean REPORTED_WEIGHT_CAP = new AtomicBoolean();

    static {
        // [PORT] 1.10.2 -> 1.20.1: keep legacy build tables (abyss-first construction)
        // Small build (from small shipyard spawn eggs)
        SHIP_SMALL.add(new int[]{ID.ShipClass.DDI, 80, 0});
        SHIP_SMALL.add(new int[]{ID.ShipClass.DDRO, 90, 0});
        SHIP_SMALL.add(new int[]{ID.ShipClass.DDHA, 100, 0});
        SHIP_SMALL.add(new int[]{ID.ShipClass.DDNI, 110, 0});
        SHIP_SMALL.add(new int[]{ID.ShipClass.APWA, 120, 1});
        SHIP_SMALL.add(new int[]{ID.ShipClass.SSKA, 140, 2});
        SHIP_SMALL.add(new int[]{ID.ShipClass.SSYO, 160, 2});
        SHIP_SMALL.add(new int[]{ID.ShipClass.SSSO, 180, 2});
        SHIP_SMALL.add(new int[]{ID.ShipClass.CARI, 200, 2});
        SHIP_SMALL.add(new int[]{ID.ShipClass.CANE, 256, 2});

        // Large build (from large shipyard spawn eggs)
        SHIP_LARGE.add(new int[]{ID.ShipClass.DDHime, 500, 0});
        SHIP_LARGE.add(new int[]{ID.ShipClass.CVWO, 650, 3});
        SHIP_LARGE.add(new int[]{ID.ShipClass.BBTA, 800, 2});
        SHIP_LARGE.add(new int[]{ID.ShipClass.BBRU, 800, 2});
        SHIP_LARGE.add(new int[]{ID.ShipClass.CAHime, 2000, 2});
        SHIP_LARGE.add(new int[]{ID.ShipClass.NorthernHime, 2600, 1});
        SHIP_LARGE.add(new int[]{ID.ShipClass.SSNH, 2600, 2});
        SHIP_LARGE.add(new int[]{ID.ShipClass.IsolatedHime, 2700, 1});
        SHIP_LARGE.add(new int[]{ID.ShipClass.HarbourHime, 2800, 1});
        SHIP_LARGE.add(new int[]{ID.ShipClass.AirfieldHime, 3000, 1});
        SHIP_LARGE.add(new int[]{ID.ShipClass.CVHime, 3000, 3});
        SHIP_LARGE.add(new int[]{ID.ShipClass.SSHime, 3500, 2});
        SHIP_LARGE.add(new int[]{ID.ShipClass.BBRE, 3800, 2});
        SHIP_LARGE.add(new int[]{ID.ShipClass.BBHime, 4600, 2});
        SHIP_LARGE.add(new int[]{ID.ShipClass.MidwayHime, 4800, 1});
        SHIP_LARGE.add(new int[]{ID.ShipClass.CVWD, 5000, 3});
    }

    /**
     * Roll ship type by material amounts.
     *
     * @param buildType 0=small, 1=large
     * @param matAmount material amounts {grudge, abyssium, ammo, polymetal}
     * @return built-in class or data-defined identity
     */
    public static ShipChoice rollShipType(int buildType, int[] matAmount, RandomSource random) {
        List<ShipDefinition> definitions = ShipDefinitionRegistry.server().all().values().stream()
                .filter(d -> d.construction().enabled() && d.construction().weight() > 0 && d.construction().matches(buildType))
                .sorted(java.util.Comparator.comparing(d -> d.id().toString())).toList();
        List<ShipDefinition> weighted = definitions.stream()
                .filter(d -> d.construction().mode() == ShipDefinition.ConstructionMode.WEIGHTED).toList();
        double weight = weighted.stream().mapToDouble(d -> d.construction().weight()).sum();
        if (weight > 5000 && REPORTED_WEIGHT_CAP.compareAndSet(false, true)) {
            LogHelper.warn("Weighted ship construction exceeds 50%; scaling the weighted pool proportionally to 50%.");
        }
        if (weight > 0 && random.nextDouble() < Math.min(weight / 10000, 0.5)) {
            double roll = random.nextDouble() * weight;
            for (ShipDefinition definition : weighted) {
                roll -= definition.construction().weight();
                if (roll < 0) return new ShipChoice.Defined(definition.id());
            }
            return new ShipChoice.Defined(weighted.get(weighted.size() - 1).id());
        }
        Map<ShipChoice, Float> probList = materialTable(buildType, matAmount, definitions);
        float totalProb = 0F;
        for (float p : probList.values()) totalProb += p;
        if (totalProb <= 0F) return new ShipChoice.BuiltIn(ID.ShipClass.DDI);

        float roll = random.nextFloat() * totalProb;
        float sumProb = 0.0125F;
        for (Map.Entry<ShipChoice, Float> entry : probList.entrySet()) {
            sumProb += entry.getValue();
            if (sumProb > roll) return entry.getKey();
        }
        return new ShipChoice.BuiltIn(ID.ShipClass.DDI);
    }

    private static Map<ShipChoice, Float> materialTable(int buildType, int[] matAmount, List<ShipDefinition> definitions) {
        List<int[]> shipList = buildType == 0 ? SHIP_SMALL : SHIP_LARGE;
        int totalMats = matAmount[0] + matAmount[1] + matAmount[2] + matAmount[3];

        Map<Integer, Float> probList = new HashMap<>();

        for (int[] entry : shipList) {
            int meanNew;
            if (entry[2] >= 0 && entry[2] <= 3) {
                meanNew = entry[1] - matAmount[entry[2]];
            } else {
                meanNew = entry[1];
            }

            int meanDist = Mth.abs(totalMats - meanNew);

            // Scale small build to large resolution
            if (buildType == 0) {
                meanDist = (int) (meanDist * 15.625F);
            }

            float prob = CalcHelper.getNormDist(meanDist);
            probList.put(entry[0], prob);
            LogHelper.debug("DEBUG: roll ship type: ID " + entry[0] +
                    " MEAN(ORG) " + entry[1] + " MEAN(NEW) " + meanNew +
                    " MD " + meanDist + " PR " + prob);
        }

        // Keep the inherited float guard within the built-in pool, not on a low-weight addon tail.
        Map<ShipChoice, Float> result = new LinkedHashMap<>();
        List<Map.Entry<Integer, Float>> builtIns = new ArrayList<>(probList.entrySet());
        for (int i = 0; i < builtIns.size() - 1; i++) {
            Map.Entry<Integer, Float> entry = builtIns.get(i);
            result.put(new ShipChoice.BuiltIn(entry.getKey()), entry.getValue());
        }
        for (ShipDefinition definition : definitions) {
            ShipDefinition.Construction settings = definition.construction();
            if (settings.mode() != ShipDefinition.ConstructionMode.MATERIAL) continue;
            long mean = settings.materialMean().orElseThrow();
            if (settings.materialBias().isPresent()) mean -= matAmount[settings.materialBias().get().index()];
            long distance = Math.abs((long) totalMats - mean);
            if (buildType == 0) distance = (long) (distance * 15.625F);
            float probability = CalcHelper.getNormDist((int) Math.min(distance, Integer.MAX_VALUE));
            result.put(new ShipChoice.Defined(definition.id()), probability * (settings.weight() / 100F));
        }
        Map.Entry<Integer, Float> last = builtIns.get(builtIns.size() - 1);
        result.put(new ShipChoice.BuiltIn(last.getKey()), last.getValue());
        return result;
    }

    /**
     * Roll a complete ship result: determine type and create spawn egg.
     *
     * @param matAmount material amounts {grudge, abyssium, ammo, polymetal}
     * @param buildType 0=small, 1=large
     * @param random    random source
     * @return spawn egg with rolled ship class in NBT
     */
    public static ItemStack rollShip(int[] matAmount, int buildType, RandomSource random) {
        ShipChoice choice = rollShipType(buildType, matAmount, random);

        ItemStack egg;
        if (choice instanceof ShipChoice.Defined defined) {
            egg = GenericShipSpawnEgg.create(defined.id(), false);
        } else {
            egg = new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
            egg.getOrCreateTag().putInt("ShipClass", ((ShipChoice.BuiltIn) choice).shipClass());
        }
        CompoundTag tag = egg.getOrCreateTag();
        tag.putByte("BuildType", (byte) buildType);
        tag.putInt("Grudge", matAmount[0]);
        tag.putInt("Abyssium", matAmount[1]);
        tag.putInt("Ammo", matAmount[2]);
        tag.putInt("Polymetal", matAmount[3]);
        egg.setTag(tag);
        return egg;
    }

    /**
     * Get kaitai (disassembly) items for a ship class.
     * Returns 4 ItemStacks of resources based on ship type.
     */
    public static ItemStack[] getKaitaiItems(int recycleId, RandomSource random) {
        ItemStack[] amount = new ItemStack[4];
        int base = 12;
        int spread = 8;
        boolean compressed = false;
        switch (recycleId) {
            case -2 -> base = 10;
            case -1 -> base = 90;
            case ID.ShipClass.CVWO, ID.ShipClass.BBRU, ID.ShipClass.BBTA, ID.ShipClass.BBRE,
                 ID.ShipClass.CVHime, ID.ShipClass.AirfieldHime, ID.ShipClass.ArmoredCVHime,
                 ID.ShipClass.AnchorageHime, ID.ShipClass.HarbourWD, ID.ShipClass.AnchorageWD,
                 ID.ShipClass.BBHime, ID.ShipClass.DDHime, ID.ShipClass.HarbourHime,
                 ID.ShipClass.IsolatedHime, ID.ShipClass.MidwayHime, ID.ShipClass.NorthernHime,
                 ID.ShipClass.SouthernHime, ID.ShipClass.CVWD, ID.ShipClass.CLDemon,
                 ID.ShipClass.BBWD, ID.ShipClass.STHime, ID.ShipClass.AirdefenseHime,
                 ID.ShipClass.PTImp, ID.ShipClass.CLHime, ID.ShipClass.SSHime, ID.ShipClass.DDWD,
                 ID.ShipClass.CAHime, ID.ShipClass.SupplyDepotHime, ID.ShipClass.SSNH -> {
                compressed = true;
                base = ConfigHandler.easyMode() ? 1 : 10;
                spread = ConfigHandler.easyMode() ? 0 : 3;
            }
            case ID.ShipClass.SSU511, ID.ShipClass.SSRo500, ID.ShipClass.DDAkatsuki,
                 ID.ShipClass.DDHibiki, ID.ShipClass.DDIkazuchi, ID.ShipClass.DDInazuma,
                 ID.ShipClass.DDShimakaze, ID.ShipClass.Raiden -> {
                base = ConfigHandler.recycleSmall();
                spread = (int) (base * 0.25F) + 1;
            }
            case ID.ShipClass.CAAtago, ID.ShipClass.CATakao,
                 ID.ShipClass.CLTenryuu, ID.ShipClass.CLTatsuta -> {
                compressed = true;
                base = ConfigHandler.recycleLarge();
                spread = (int) (base * 0.25F) + 1;
            }
            case ID.ShipClass.BBKongou, ID.ShipClass.BBHiei, ID.ShipClass.BBHaruna,
                 ID.ShipClass.BBKirishima, ID.ShipClass.BBNagato, ID.ShipClass.BBYamato,
                 ID.ShipClass.CVKaga, ID.ShipClass.CVAkagi -> {
                compressed = true;
                base = ConfigHandler.recycleLarge();
                spread = base + 1;
            }
            default -> {
            }
        }
        var items = compressed
                ? new Item[]{ModItems.GRUDGE_BLOCK_ITEM.get(),
                    ModItems.ABYSSIUM_BLOCK_ITEM.get(), ModItems.AMMO_1.get(), ModItems.POLYMETAL_BLOCK_ITEM.get()}
                : new Item[]{ModItems.GRUDGE.get(),
                    ModItems.ABYSS_METAL.get(), ModItems.AMMO.get(), ModItems.POLYMETAL_NODULE.get()};
        for (int i = 0; i < amount.length; i++) {
            int count = base + (spread == 0 ? 0 : random.nextInt(spread));
            amount[i] = count == 0 ? ItemStack.EMPTY : new ItemStack(items[i], count);
        }
        return amount;
    }
}
