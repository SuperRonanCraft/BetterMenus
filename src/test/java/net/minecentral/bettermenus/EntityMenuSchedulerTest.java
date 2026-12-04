package net.minecentral.bettermenus;

import java.util.function.Consumer;
import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.minecentral.bettermenus.platform.EntityMenuScheduler;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class EntityMenuSchedulerTest {
    Plugin plugin; Player player; EntityScheduler entity; ScheduledTask handle;
    EntityMenuScheduler scheduler; Runnable action; Consumer<ScheduledTask> callback; Runnable retired;
    @BeforeEach void setup() {
        plugin = mock(Plugin.class); player = mock(Player.class); entity = mock(EntityScheduler.class);
        handle = mock(ScheduledTask.class); action = mock(Runnable.class);
        when(plugin.isEnabled()).thenReturn(true); when(player.isOnline()).thenReturn(true);
        when(player.getScheduler()).thenReturn(entity);
        when(entity.run(eq(plugin), any(), any())).thenAnswer(i -> {
            callback = i.getArgument(1); retired = i.getArgument(2); return handle;
        });
        // Mirrors Folia's rejection: no code path may consult BukkitScheduler.
        when(plugin.getServer()).thenThrow(new AssertionError("Must not use Bukkit scheduler"));
        scheduler = new EntityMenuScheduler(plugin);
    }
    @Test void startupAndDisableWithNoTasksDoNotUseBukkitScheduler() {
        assertDoesNotThrow(scheduler::cancelAll); assertDoesNotThrow(scheduler::shutdown);
    }
    @Test void runsOnEntityCallbackAndRemovesCompletedHandle() {
        scheduler.nextTick(player, action); verifyNoInteractions(action);
        callback.accept(handle); verify(action).run();
        scheduler.cancelAll(); verify(handle, never()).cancel();
    }
    @Test void cancellationStopsPendingCallbackAndAllowsNewWork() {
        scheduler.nextTick(player, action); scheduler.cancelAll();
        verify(handle).cancel(); callback.accept(handle); verifyNoInteractions(action);
        scheduler.nextTick(player, action); callback.accept(handle); verify(action).run();
    }
    @Test void shutdownCancelsAndRejectsFurtherScheduling() {
        scheduler.nextTick(player, action); scheduler.shutdown(); callback.accept(handle);
        scheduler.nextTick(player, action); verify(entity, times(1)).run(eq(plugin), any(), any());
        verifyNoInteractions(action); verify(handle).cancel();
    }
    @Test void retirementReleasesTaskWithoutRunningAction() {
        scheduler.nextTick(player, action); retired.run(); scheduler.cancelAll();
        verifyNoInteractions(action); verify(handle, never()).cancel();
    }
    @Test void alreadyRetiredEntityReturnsNullSafely() {
        when(entity.run(eq(plugin), any(), any())).thenReturn(null);
        scheduler.nextTick(player, action); assertDoesNotThrow(scheduler::cancelAll); verifyNoInteractions(action);
    }
    @Test void offlinePlayerDoesNotRunAction() {
        scheduler.nextTick(player, action); when(player.isOnline()).thenReturn(false);
        callback.accept(handle); verifyNoInteractions(action);
    }
}
