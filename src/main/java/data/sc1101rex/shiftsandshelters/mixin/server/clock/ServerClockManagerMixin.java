package data.sc1101rex.shiftsandshelters.mixin.server.clock;

import data.sc1101rex.shiftsandshelters.math.season.SeasonMath;
import data.sc1101rex.shiftsandshelters.world.season.WorldSeasonManager;
import data.sc1101rex.shiftsandshelters.world.storm.WorldStormManager;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ServerClockManager.class)
public abstract class ServerClockManagerMixin
{
    @Shadow
    private MinecraftServer server;

    @Shadow
    public abstract ServerClockManager.ServerClockInstance getInstance(Holder<WorldClock> definition);

    @Unique
    private Holder<WorldClock> shiftsandshelters$overworldClock;

    @Unique
    private long shiftsandshelters$lastTick = 0L;

    @Inject(method = "tick", at = @At("HEAD"))
    private void tickHeadMixin(CallbackInfo info)
    {
        this.shiftsandshelters$setupOverworldClock();
        this.shiftsandshelters$setupLastTick();
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void tickReturnMixin(CallbackInfo info)
    {
        this.shiftsandshelters$moveYearProgress();
    }

    @Inject(method = "modifyClock", at = @At("HEAD"))
    private void modifyClockHeadMixin(Holder<WorldClock> clock,
                                      Consumer<? super ServerClockManager.ServerClockInstance> action,
                                      CallbackInfo info)
    {
        if (this.shiftsandshelters$isNotOverworldClock(clock))
        {
            // Will modify this in the future to allow seasons in the end
            return;
        }
        
        this.shiftsandshelters$setupOverworldClock();
        this.shiftsandshelters$setupLastTick();
    }

    @Inject(method = "modifyClock", at = @At("RETURN"))
    private void modifyClockReturnMixin(Holder<WorldClock> clock,
                                      Consumer<? super ServerClockManager.ServerClockInstance> action,
                                      CallbackInfo info)
    {
        if (this.shiftsandshelters$isNotOverworldClock(clock))
        {
            // Will modify this in the future to allow seasons in the end
            return;
        }

        this.shiftsandshelters$moveYearProgress();
    }

    @Unique
    private void shiftsandshelters$setupOverworldClock()
    {
        if (this.shiftsandshelters$overworldClock == null)
        {
            this.shiftsandshelters$overworldClock = this.server.registryAccess()
                    .lookupOrThrow(Registries.WORLD_CLOCK)
                    .getOrThrow(WorldClocks.OVERWORLD);
        }
    }

    @Unique
    private void shiftsandshelters$setupLastTick()
    {
        this.shiftsandshelters$lastTick = this.getInstance(this.shiftsandshelters$overworldClock).totalTicks();
    }

    @Unique
    private boolean shiftsandshelters$isNotOverworldClock(Holder<WorldClock> clock)
    {
        return !clock.is(WorldClocks.OVERWORLD);
    }

    @Unique
    private void shiftsandshelters$moveYearProgress()
    {
        long nowTick = this.getInstance(this.shiftsandshelters$overworldClock).totalTicks();
        long delta = this.shiftsandshelters$computeDelta(nowTick);

        if (delta > 0L)
        {
            WorldSeasonManager.moveYearProgress(SeasonMath.normalizeTicksToYear(delta));
            WorldStormManager.updateStormCells(this.server.overworld(), delta);
        }
    }

    @Unique
    private long shiftsandshelters$computeDelta(long nowTick)
    {
        return nowTick - this.shiftsandshelters$lastTick;
    }
}
