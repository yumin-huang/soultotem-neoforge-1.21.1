package net.yumin.soultotem;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public final class SoulAuditHandler {
    private SoulAuditHandler() {
    }

    public static List<Component> audit(ServerPlayer player, TotemType type) {
        Config.TotemSettings settings = type.settings();
        List<Component> failures = new ArrayList();
        ServerStatsCounter stats = player.getStats();

        for(SoulAuditHandler.KillRequirement req : parseKillRequirements(Config.strings(settings.killRequirements))) {
            if (req.types().isEmpty()) {
                if (Config.IGNORE_UNREGISTERED_ENTITIES.get()) {
                    debug("略過無法解析的需求(對應的生物沒有被註冊): {}", req.raw());
                } else {
                    failures.add(killLine(req, 0L));
                }
            } else {
                long kills = 0L;

                for(EntityType<?> entityType : req.types()) {
                    kills += (long)stats.getValue(Stats.ENTITY_KILLED.get(entityType));
                }

                if (kills < (long)req.required()) {
                    failures.add(killLine(req, kills));
                }
            }
        }

        double neededBlocks = settings.minTravelBlocks.get();
        if (neededBlocks > 0.0D) {
            double travelled = travelledBlocks(stats);
            if (travelled < neededBlocks) {
                failures.add(Component.translatable("message.soultotem.audit_failed.travel", new Object[]{formatNumber((long)travelled), formatNumber(neededBlocks)}).withStyle(ChatFormatting.RED));
            }
        }

        return failures;
    }

    public static double travelledBlocks(ServerStatsCounter stats) {
        long centimeters = 0L;

        for(String id : Config.strings(Config.TRAVEL_STATS)) {
            ResourceLocation location = ResourceLocation.tryParse(id);
            if (location == null) {
                SoulTotemMod.LOGGER.warn("[soultotem] travel_stats 中的 '{}' 不是合法的統計 ID,已忽略。", id);
            } else if (!BuiltInRegistries.CUSTOM_STAT.containsKey(location)) {
                SoulTotemMod.LOGGER.warn("[soultotem] travel_stats 中的 '{}' 不是已知的統計項目,已忽略。", id);
            } else {
                ResourceLocation registered = (ResourceLocation)BuiltInRegistries.CUSTOM_STAT.get(location);
                centimeters += (long)stats.getValue(Stats.CUSTOM.get(registered));
            }
        }

        return (double)centimeters / 100.0D;
    }

    private static Component killLine(SoulAuditHandler.KillRequirement req, long current) {
        return Component.translatable("message.soultotem.audit_failed.kill", new Object[]{label(req), formatNumber(current), formatNumber((long)req.required())}).withStyle(ChatFormatting.RED);
    }

    private static Component label(SoulAuditHandler.KillRequirement req) {
        if (req.types().isEmpty()) {
            return Component.literal(req.spec());
        } else {
            MutableComponent out = Component.empty();
            int shown = Math.min(3, req.types().size());

            for(int i = 0; i < shown; ++i) {
                if (i > 0) {
                    out.append(Component.literal(" / "));
                }

                out.append(((EntityType)req.types().get(i)).getDescription());
            }

            if (req.types().size() > shown) {
                out.append(Component.literal(" ... (+" + (req.types().size() - shown) + ")"));
            }

            return out;
        }
    }

    public static List<SoulAuditHandler.KillRequirement> parseKillRequirements(List<String> lines) {
        List<SoulAuditHandler.KillRequirement> result = new ArrayList();

        for(String line : lines) {
            SoulAuditHandler.KillRequirement req = parseOne(line);
            if (req != null) {
                result.add(req);
            }
        }

        return result;
    }

    private static SoulAuditHandler.KillRequirement parseOne(String line) {
        String text = line.trim();
        if (text.isEmpty()) {
            return null;
        } else {
            String spec = text;
            int count = 1;
            int sep = Math.max(text.lastIndexOf(58), text.lastIndexOf(61));
            if (sep > 0) {
                String tail = text.substring(sep + 1).trim();

                try {
                    count = Integer.parseInt(tail);
                    spec = text.substring(0, sep).trim();
                } catch (NumberFormatException var10) {
                }
            }

            if (count <= 0) {
                debug("數量 <= 0,忽略這條擊殺需求: {}", line);
                return null;
            } else if (spec.isEmpty()) {
                SoulTotemMod.LOGGER.warn("[soultotem] 擊殺需求 '{}' 格式錯誤,已忽略。正確格式: \"minecraft:zombie: 100\"", line);
                return null;
            } else {
                Set<EntityType<?>> types = new LinkedHashSet();

                for(String token : spec.split("\\|")) {
                    resolve(token.trim(), types);
                }

                return new SoulAuditHandler.KillRequirement(text, spec, new ArrayList(types), count);
            }
        }
    }

    private static void resolve(String token, Set<EntityType<?>> out) {
        if (!token.isEmpty()) {
            Registry<EntityType<?>> registry = BuiltInRegistries.ENTITY_TYPE;
            if (token.startsWith("#")) {
                ResourceLocation tagId = ResourceLocation.tryParse(token.substring(1));
                if (tagId == null) {
                    SoulTotemMod.LOGGER.warn("[soultotem] 無法解析實體標籤 '{}'。", token);
                } else {
                    TagKey<EntityType<?>> tag = TagKey.create(Registries.ENTITY_TYPE, tagId);
                    registry.getTag(tag).ifPresent((named) -> {
                        for(Holder<EntityType<?>> holder : named) {
                            out.add((EntityType)holder.value());
                        }

                    });
                }
            } else if (token.endsWith(":*")) {
                String namespace = token.substring(0, token.length() - 2);

                for(ResourceLocation key : registry.keySet()) {
                    if (key.getNamespace().equals(namespace)) {
                        out.add((EntityType)registry.get(key));
                    }
                }

            } else {
                ResourceLocation id = ResourceLocation.tryParse(token);
                if (id == null) {
                    SoulTotemMod.LOGGER.warn("[soultotem] '{}' 不是合法的生物 ID,已忽略。", token);
                } else {
                    if (registry.containsKey(id)) {
                        out.add((EntityType)registry.get(id));
                    }

                }
            }
        }
    }

    private static String formatNumber(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    private static String formatNumber(long value) {
        return Long.toString(value);
    }

    private static void debug(String message, Object... args) {
        if (Config.DEBUG_LOGGING.get()) {
            SoulTotemMod.LOGGER.info("[soultotem] " + message, args);
        }

    }

    public static record KillRequirement(String raw, String spec, List<EntityType<?>> types, int required) {
    }
}
