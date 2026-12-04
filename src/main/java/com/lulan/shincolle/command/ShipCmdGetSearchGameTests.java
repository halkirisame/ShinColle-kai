package com.lulan.shincolle.command;

import com.lulan.shincolle.gametest.GameTestEntities;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.ServerDataManager;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShipCmdGetSearchGameTests {
    private ShipCmdGetSearchGameTests() { }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void shipGetFindsLoadedShipWithNoCacheEntry(GameTestHelper helper) throws CommandSyntaxException {
        var level = helper.getLevel();
        var admin = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "ship_search_admin"));
        admin.setPos(helper.absoluteVec(new Vec3(5.5, 2, 2.5)));
        int uid = 6_291_873;
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            var ship = entities.add(ModEntities.DESTROYER_HIBIKI.get().create(level));
            ship.setShipUID(uid);
            ship.moveTo(helper.absoluteVec(new Vec3(2.5, 2, 2.5)));
            helper.assertTrue(level.addFreshEntity(ship), "Ship fixture must spawn");
            helper.assertTrue(ServerDataManager.getShipByUID(uid) == null, "Fallback must start with a cache miss");
            var dispatcher = level.getServer().getCommands().getDispatcher();
            var source = admin.createCommandSourceStack().withPermission(2);
            try {
                helper.assertTrue(dispatcher.execute("ship get " + uid, source) == 1 && ship.position().equals(admin.position()),
                        "Fallback must find and move a loaded ship even without a cache entry");
            } finally {
                ship.setShipUID(0);
            }
        }
        helper.succeed();
    }
}
