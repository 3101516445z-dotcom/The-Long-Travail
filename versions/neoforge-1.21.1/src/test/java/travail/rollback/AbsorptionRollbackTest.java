package travail.rollback;

import com.mojang.authlib.GameProfile;
import com.thelongtravail.farreach.WitnessAbsorption;
import com.thelongtravail.runtime.effects.EffectInsertion;
import com.thelongtravail.runtime.effects.OverflowHealing;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

import java.util.UUID;

// 隔离服务端启动后调用。失败用例故意在完成回调抛出异常，检查回滚及随后回收的结果。
public final class AbsorptionRollbackTest {
    public static void run(MinecraftServer server) {
        verify(server, 6, 2, false, false);
        verify(server, 6, 0, false, false);
        verify(server, 0, 2, false, false);
        verify(server, 6, 8, false, false);
        verify(server, 6, 2, false, true);
        verify(server, 6, 2, true, false);
        verify(server, 6, 14, false, false);
    }

    private static void verify(
            MinecraftServer server, float owned, float interim, boolean rebound, boolean success) {
        var player = FakePlayerFactory.get(
                server.overworld(), new GameProfile(UUID.randomUUID(), "RollbackTest"));
        OverflowHealing.addAbsorption(player, 10);
        if (owned > 0) player.getPersistentData().putFloat("LongTravailFarReachAbsorption", owned);
        // 只有回调实际执行过，失败后的初始状态才说明回滚生效。
        int[] calls = {0};
        var result = EffectInsertion.addOrGet(
                player, new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80), player, active -> {
                    calls[0]++;
                    if (interim > 10) OverflowHealing.addAbsorption(player, interim - 10);
                    else player.setAbsorptionAmount(interim);
                    if (WitnessAbsorption.balance(player) != Math.min(interim, owned))
                        throw new AssertionError("Unexpected intermediate balance");
                    if (rebound) player.setAbsorptionAmount(10);
                    if (!success) throw new IllegalStateException("Deliberate rollback test");
                });
        float total = success ? interim : 10;
        float balance = success ? Math.min(owned, interim) : owned;
        if (calls[0] != 1
                || (result != null) != success
                || player.hasEffect(MobEffects.MOVEMENT_SPEED) != success
                || player.getAbsorptionAmount() != total
                || player.getAttributeValue(Attributes.MAX_ABSORPTION) != total
                || WitnessAbsorption.balance(player) != balance)
            throw new AssertionError("Unexpected effect or absorption after callback at " + interim);
        WitnessAbsorption.reclaim(player);
        if (player.getAbsorptionAmount() != total - balance || WitnessAbsorption.balance(player) != 0)
            throw new AssertionError("Incorrect reclaim after callback at " + interim);
        player.removeEffect(MobEffects.MOVEMENT_SPEED);
        player.setAbsorptionAmount(0);
    }

    private AbsorptionRollbackTest() {}
}
