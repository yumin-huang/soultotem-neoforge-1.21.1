package net.yumin.soultotem;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.yumin.soultotem.compat.CuriosCompat;
import net.yumin.soultotem.compat.ModCompat;

public final class DeathEventHandler {
    private DeathEventHandler() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(EventPriority.LOWEST, DeathEventHandler::onLivingDeath);
        gameBus.addListener(EventPriority.LOWEST, DeathEventHandler::onExperienceDrop);
        gameBus.addListener(DeathEventHandler::onPlayerClone);
        gameBus.addListener(DeathEventHandler::onPlayerRespawn);
        gameBus.addListener(DeathEventHandler::onPlayerLoggedIn);
        gameBus.addListener(DeathEventHandler::onItemExpire);
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof ServerPlayer player) {
            if (!player.isSpectator() && !hasActiveStash(player)) {
                ServerLevel level = player.serverLevel();
                if (Config.RESPECT_KEEP_INVENTORY.get() && level.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
                    debug("keepInventory 已開啟,圖騰不發動。");
                } else if (!isBlacklisted(player, event.getSource())) {
                    TotemType[] order = Config.ETERNAL_FIRST.get() ? new TotemType[]{TotemType.ETERNAL, TotemType.SOUL} : new TotemType[]{TotemType.SOUL, TotemType.ETERNAL};

                    for(TotemType type : order) {
                        Config.TotemSettings settings = type.settings();
                        if (settings.enabled.get()) {
                            List<TotemLocator.Slot> slots = TotemLocator.find(player, type.item());
                            int consume = settings.consumeCount.get();
                            if (TotemLocator.count(slots) >= Math.max(1, consume)) {
                                List<Component> failures;
                                try {
                                    failures = SoulAuditHandler.audit(player, type);
                                } catch (RuntimeException var13) {
                                    SoulTotemMod.LOGGER.error("[soultotem] 審查 {} 時發生錯誤,視為未通過。", type.id(), var13);
                                    failures = List.of(Component.literal("audit error, see log"));
                                }

                                if (failures.isEmpty()) {
                                    TotemLocator.consume(slots, consume);
                                    activate(player, type, settings, consume > 0);
                                    return;
                                }

                                debug("{} 審查未通過,共 {} 項未達成。", type.id(), failures.size());
                                sendFailure(player, type, failures);
                            }
                        }
                    }

                }
            }
        }
    }

    private static void activate(ServerPlayer player, TotemType type, Config.TotemSettings settings, boolean consumed) {
        double lossPercent = settings.xpLossPercent.get();
        int totalXp = XpHelper.getTotalPoints(player);
        int keptXp = XpHelper.applyLoss(totalXp, lossPercent);
        SoulStash stash = new SoulStash();
        stash.setXp(keptXp);
        stash.setInventory(player.getInventory().save(new ListTag()));
        player.getInventory().clearContent();
        if (Config.KEEP_CURIOS.get() && ModCompat.curiosLoaded()) {
            stash.setCurios(CuriosCompat.saveAndClear(player));
        }

        stash.setActive(true);
        player.setData(ModAttachments.SOUL_STASH, stash);
        debug("{} 發動:經驗 {} → {}(損失 {}%)", type.id(), totalXp, keptXp, lossPercent);
        if (Config.PLAY_EFFECTS.get()) {
            ServerLevel level = player.serverLevel();
            level.playSound((Player)null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY(0.5D), player.getZ(), 40, 0.4D, 0.6D, 0.4D, 0.3D);
        }

        if (Config.SHOW_MESSAGES.get()) {
            String key = type == TotemType.SOUL ? (consumed ? "message.soultotem.soul_totem.consumed" : "message.soultotem.soul_totem.kept") : "message.soultotem.eternal_soul_totem.success";
            MutableComponent message = Component.translatable(key);
            if (lossPercent > 0.0D) {
                message.append(Component.translatable("message.soultotem.xp_cost", new Object[]{formatPercent(lossPercent)}));
            }

            player.sendSystemMessage(message);
        }

        if (type == TotemType.ETERNAL) {
            grantEternalAdvancement(player);
        }

    }

    private static void grantEternalAdvancement(ServerPlayer player) {
        AdvancementHolder holder = player.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("soultotem", "eternal_soul"));
        if (holder == null) {
            SoulTotemMod.LOGGER.warn("[soultotem] 找不到成就 soultotem:eternal_soul,略過頒發。");
        } else {
            player.getAdvancements().award(holder, "eternal_totem_activated");
        }
    }

    private static void sendFailure(ServerPlayer player, TotemType type, List<Component> failures) {
        if (Config.SHOW_MESSAGES.get()) {
            Component totemName = (new ItemStack(type.item())).getHoverName();
            player.sendSystemMessage(Component.translatable("message.soultotem.audit_failed.header", new Object[]{totemName}).withStyle(ChatFormatting.RED));
            if (Config.SHOW_FAILURE_DETAILS.get()) {
                for(Component line : failures) {
                    player.sendSystemMessage(line);
                }
            }

        }
    }

    private static boolean isBlacklisted(ServerPlayer player, DamageSource source) {
        String dimension = player.level().dimension().location().toString().toLowerCase(Locale.ROOT);
        Set<String> dimensions = Config.lowerSet(Config.DIMENSION_BLACKLIST);
        if (dimensions.contains(dimension)) {
            debug("維度 {} 在黑名單中,圖騰不發動。", dimension);
            return true;
        } else {
            String damageType = (String)source.typeHolder().unwrapKey().map((key) -> key.location().toString().toLowerCase(Locale.ROOT)).orElse("");
            if (!damageType.isEmpty() && Config.lowerSet(Config.DAMAGE_TYPE_BLACKLIST).contains(damageType)) {
                debug("傷害類型 {} 在黑名單中,圖騰不發動。", damageType);
                return true;
            } else {
                return false;
            }
        }
    }

    private static void onExperienceDrop(LivingExperienceDropEvent event) {
        LivingEntity var2 = event.getEntity();
        if (var2 instanceof ServerPlayer player) {
            if (hasActiveStash(player)) {
                event.setDroppedExperience(0);
            }
        }

    }

    private static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            Player original = event.getEntity();
            if (original instanceof ServerPlayer) {
                ServerPlayer newPlayer = (ServerPlayer)original;
                original = event.getOriginal();
                if (!hasActiveStash(original)) {
                    return;
                }

                SoulStash stash = (SoulStash)original.getData(ModAttachments.SOUL_STASH);
                newPlayer.setData(ModAttachments.SOUL_STASH, stash);
                XpHelper.setTotalPoints(newPlayer, stash.getXp());
                return;
            }
        }

    }

    private static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!event.isEndConquered()) {
            Player var2 = event.getEntity();
            if (var2 instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer)var2;
                restoreIfPending(player);
                return;
            }
        }

    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        Player var2 = event.getEntity();
        if (var2 instanceof ServerPlayer player) {
            if (player.isAlive() && hasActiveStash(player)) {
                restoreIfPending(player);
            }
        }

    }

    private static void restoreIfPending(ServerPlayer player) {
        if (player.hasData(ModAttachments.SOUL_STASH)) {
            SoulStash stash = (SoulStash)player.getData(ModAttachments.SOUL_STASH);
            if (stash.isActive()) {
                player.getInventory().load(stash.getInventory());
                if (!stash.getCurios().isEmpty() && ModCompat.curiosLoaded()) {
                    CuriosCompat.load(player, stash.getCurios());
                }

                player.inventoryMenu.broadcastFullState();
                debug("已把 {} 的物品還給新的身體。", player.getGameProfile().getName());
            }

            player.removeData(ModAttachments.SOUL_STASH);
        }
    }

    private static void onItemExpire(ItemExpireEvent event) {
        if (Config.ETERNAL_INDESTRUCTIBLE.get() && event.getEntity().getItem().is((Item)ModItems.ETERNAL_SOUL_TOTEM.get())) {
            event.setExtraLife(6000);
        }

    }

    private static boolean hasActiveStash(Player player) {
        return player.hasData(ModAttachments.SOUL_STASH) && ((SoulStash)player.getData(ModAttachments.SOUL_STASH)).isActive();
    }

    private static String formatPercent(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    private static void debug(String message, Object... args) {
        if (Config.DEBUG_LOGGING.get()) {
            SoulTotemMod.LOGGER.info("[soultotem] " + message, args);
        }

    }
}
