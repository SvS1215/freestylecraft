package com.svs.freestylecraft;

import com.svs.freestylecraft.client.ClientEvents;
import com.svs.freestylecraft.command.RapCommands;
import com.svs.freestylecraft.core.BattleManager;
import com.svs.freestylecraft.network.NetworkHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(FreestyleCraft.MOD_ID)
public class FreestyleCraft {
    public static final String MOD_ID = "freestylecraft";

    public FreestyleCraft() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(ClientEvents::registerOverlays);
            modEventBus.addListener(ClientEvents::registerKeyMappings);
            MinecraftForge.EVENT_BUS.register(ClientEvents.ForgeEvents.class);
        }

        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(NetworkHandler::register);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        RapCommands.register(event.getDispatcher());
    }

    /**
     * Автоматичний старт баттлу при ударі:
     * 1) Гравець вдарив моба
     * 2) Моб вдарив гравця
     */
    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide()) return;

        // Гравець б'є моба
        if (event.getSource().getEntity() instanceof ServerPlayer player
                && event.getEntity() instanceof LivingEntity target
                && !(target instanceof Player)) {
            if (!BattleManager.hasActiveBattle(player.getUUID())) {
                String mobId = target.getType().toShortString();
                BattleManager.startBattle(player, mobId);
            }
            return;
        }

        // Моб б'є гравця
        if (event.getEntity() instanceof ServerPlayer player
                && event.getSource().getEntity() instanceof LivingEntity attacker
                && !(attacker instanceof Player)) {
            if (!BattleManager.hasActiveBattle(player.getUUID())) {
                String mobId = attacker.getType().toShortString();
                BattleManager.startBattle(player, mobId);
            }
        }
    }
}
