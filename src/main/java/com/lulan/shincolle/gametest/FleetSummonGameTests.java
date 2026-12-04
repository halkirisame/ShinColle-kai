package com.lulan.shincolle.gametest;

import com.lulan.shincolle.client.gui.inventory.ContainerFormation;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.network.C2SGUIInputPacket;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.ServerDataManager;
import io.netty.buffer.Unpooled;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FleetSummonGameTests {
    private FleetSummonGameTests() { }

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void summonPacketRequiresPointerAndFormationAndUsesAllSixUnselectedMembers(GameTestHelper helper) {
        var owner = ShipSummonGameTests.owner(helper);
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            var capa = ServerDataManager.getTeitokuCapability(owner);
            capa.setSelectTeam(0);
            List<BasicEntityShip> ships = new ArrayList<>();
            for (int slot = 0; slot < 6; slot++) {
                BasicEntityShip ship = ShipSummonGameTests.ship(helper, entities, owner, 894_000 + slot);
                ships.add(ship);
                capa.setTeamMember(4, slot, ship.getShipUID());
                capa.setShipSelected(4, slot, false);
            }
            C2SGUIInputPacket summon = packet(helper, new int[]{C2SGUIInputPacket.SummonTeam, 4});
            invoke(summon, owner);
            helper.assertTrue(ships.stream().allMatch(ship -> ship.distanceToSqr(owner) > 9D),
                    "Missing pointer and container did not reject summon");
            owner.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.POINTER.get()));
            invoke(summon, owner);
            helper.assertTrue(ships.stream().allMatch(ship -> ship.distanceToSqr(owner) > 9D),
                    "Pointer without formation container authorized summon");
            owner.containerMenu = new ContainerFormation(1, owner.getInventory());
            owner.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            invoke(summon, owner);
            helper.assertTrue(ships.stream().allMatch(ship -> ship.distanceToSqr(owner) > 9D),
                    "Formation without pointer authorized summon");
            owner.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.POINTER.get()));
            for (int[] values : new int[][]{{}, {C2SGUIInputPacket.SummonTeam},
                    {C2SGUIInputPacket.SummonTeam, -1}, {C2SGUIInputPacket.SummonTeam, 9},
                    {C2SGUIInputPacket.SummonTeam, 3}}) {
                invoke(packet(helper, values), owner);
            }
            helper.assertTrue(owner.messages.isEmpty() && ships.stream().allMatch(ship -> ship.distanceToSqr(owner) > 9D),
                    "Invalid or empty team was not ignored");
            invoke(summon, owner);
            helper.assertTrue(ships.stream().allMatch(ship -> ship.distanceToSqr(owner) <= 9D && !ship.isOrderedToSit()),
                    "Summon did not include all six unselected members");
            helper.assertTrue(owner.containerMenu instanceof ContainerFormation && capa.getSelectTeam() == 0,
                    "Summon closed formation or changed selected team");
            for (int slot = 0; slot < 6; slot++) {
                helper.assertTrue(capa.getTeamSID(4, slot) == ships.get(slot).getId(), "Fleet SID was not refreshed");
            }
            helper.succeed();
        } finally {
            owner.containerMenu = owner.inventoryMenu;
            for (int uid = 894_000; uid < 894_006; uid++) ServerDataManager.removeShipData(uid);
        }
    }

    private static C2SGUIInputPacket packet(GameTestHelper helper, int[] values) {
        FriendlyByteBuf wire = new FriendlyByteBuf(Unpooled.buffer());
        try {
            new C2SGUIInputPacket(C2SGUIInputPacket.SummonTeam, values).encode(wire);
            C2SGUIInputPacket decoded = new C2SGUIInputPacket(wire);
            helper.assertTrue(!wire.isReadable(), "Summon packet decoder left trailing data");
            return decoded;
        } finally {
            wire.release();
        }
    }

    private static void invoke(C2SGUIInputPacket packet, net.minecraft.server.level.ServerPlayer owner) {
        PointerSingleModeGameTests.invokePacketHandler(packet, "handleSummonTeam", owner);
    }
}
