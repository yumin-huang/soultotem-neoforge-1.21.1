package net.yumin.soultotem;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final String T = "soultotem.configuration.";
    private static final List<String> DEFAULT_SEARCH_LOCATIONS = List.of("mainhand", "offhand", "inventory", "curios");
    private static final List<String> DEFAULT_CURIOS_SLOTS = List.of("soul_totem", "charm");
    private static final List<String> DEFAULT_TRAVEL_STATS = List.of("minecraft:walk_one_cm", "minecraft:sprint_one_cm", "minecraft:crouch_one_cm", "minecraft:walk_on_water_one_cm", "minecraft:walk_under_water_one_cm", "minecraft:swim_one_cm", "minecraft:climb_one_cm", "minecraft:fly_one_cm", "minecraft:aviate_one_cm", "minecraft:boat_one_cm", "minecraft:minecart_one_cm", "minecraft:horse_one_cm", "minecraft:pig_one_cm", "minecraft:strider_one_cm");
    private static final List<String> DEFAULT_ETERNAL_KILLS = List.of("zoltraak_cinematic:qual_boss: 1", "minecraft:ender_dragon: 1", "minecraft:wither: 1", "irons_spellbooks:dead_king: 1", "irons_spellbooks:fire_boss: 1", "irons_spellbooks:necromancer|irons_spellbooks:archevoker|irons_spellbooks:cryomancer|irons_spellbooks:pyromancer|irons_spellbooks:priest: 3", "minecraft:zombie: 100", "minecraft:skeleton: 100", "minecraft:creeper: 100", "minecraft:spider: 100");
    public static final ModConfigSpec.BooleanValue RESPECT_KEEP_INVENTORY;
    public static final ModConfigSpec.BooleanValue ETERNAL_FIRST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> SEARCH_LOCATIONS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CURIOS_SLOTS;
    public static final ModConfigSpec.BooleanValue KEEP_CURIOS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DIMENSION_BLACKLIST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DAMAGE_TYPE_BLACKLIST;
    public static final ModConfigSpec.BooleanValue SHOW_MESSAGES;
    public static final ModConfigSpec.BooleanValue PLAY_EFFECTS;
    public static final ModConfigSpec.BooleanValue DEBUG_LOGGING;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> TRAVEL_STATS;
    public static final ModConfigSpec.BooleanValue IGNORE_UNREGISTERED_ENTITIES;
    public static final ModConfigSpec.BooleanValue SHOW_FAILURE_DETAILS;
    public static final Config.TotemSettings SOUL;
    public static final Config.TotemSettings ETERNAL;
    public static final ModConfigSpec.BooleanValue ETERNAL_INDESTRUCTIBLE;
    public static final ModConfigSpec.BooleanValue ETERNAL_VOID_RESCUE;
    public static final ModConfigSpec SPEC;

    private static boolean isString(Object o) {
        return o instanceof String;
    }

    public static List<String> strings(ModConfigSpec.ConfigValue<List<? extends String>> value) {
        List<String> out = new ArrayList();

        for(String s : value.get()) {
            if (s != null && !s.isBlank()) {
                out.add(s.trim());
            }
        }

        return out;
    }

    public static Set<String> lowerSet(ModConfigSpec.ConfigValue<List<? extends String>> value) {
        Set<String> out = new LinkedHashSet();

        for(String s : strings(value)) {
            out.add(s.toLowerCase(Locale.ROOT));
        }

        return out;
    }

    static {
        BUILDER.comment("一般設定").translation("soultotem.configuration.general").push("general");
        RESPECT_KEEP_INVENTORY = BUILDER.comment("當遊戲規則 keepInventory 已開啟時,圖騰不會發動、也不會被消耗(原版本來就會保留物品)。").translation("soultotem.configuration.general.respect_keep_inventory").define("respect_keep_inventory_rule", true);
        ETERNAL_FIRST = BUILDER.comment(new String[]{"同時帶有兩種圖騰時,是否優先檢查不朽保魂圖騰。", "true  = 不朽圖騰審查通過就用不朽圖騰,不消耗保魂圖騰;審查未通過才退回保魂圖騰。", "false = 優先消耗保魂圖騰。"}).translation("soultotem.configuration.general.eternal_first").define("eternal_totem_first", true);
        SEARCH_LOCATIONS = BUILDER.comment(new String[]{"會在哪些位置尋找圖騰。可用值:", "  mainhand  = 主手", "  offhand   = 副手", "  inventory = 整個背包(含快捷列)", "  armor     = 裝備欄", "  curios    = Curios 飾品欄(需安裝 Curios,實際槽位由 curios_slots 決定)"}).translation("soultotem.configuration.general.search_locations").defineListAllowEmpty("search_locations", DEFAULT_SEARCH_LOCATIONS, () -> "inventory", Config::isString);
        CURIOS_SLOTS = BUILDER.comment(new String[]{"要檢查哪些 Curios 槽位(槽位識別碼)。soul_totem 是本模組新增的專用欄位,charm 是 Curios 內建的護符欄。", "填 \"*\" 代表檢查所有 Curios 槽位。例: [\"charm\", \"curio\"]"}).translation("soultotem.configuration.general.curios_slots").defineListAllowEmpty("curios_slots", DEFAULT_CURIOS_SLOTS, () -> "charm", Config::isString);
        KEEP_CURIOS = BUILDER.comment("圖騰發動時,是否一併保留 Curios 飾品欄(含外觀欄)的物品。").translation("soultotem.configuration.general.keep_curios").define("keep_curios_items", true);
        DIMENSION_BLACKLIST = BUILDER.comment("在這些維度死亡時,圖騰不會發動。例: [\"minecraft:the_end\", \"mymod:arena\"]").translation("soultotem.configuration.general.dimension_blacklist").defineListAllowEmpty("dimension_blacklist", List.of(), () -> "minecraft:the_end", Config::isString);
        DAMAGE_TYPE_BLACKLIST = BUILDER.comment("死於這些傷害類型時,圖騰不會發動。例: [\"minecraft:generic_kill\"](排除 /kill 指令)").translation("soultotem.configuration.general.damage_type_blacklist").defineListAllowEmpty("damage_type_blacklist", List.of(), () -> "minecraft:generic_kill", Config::isString);
        SHOW_MESSAGES = BUILDER.comment("是否對玩家顯示圖騰發動 / 審查失敗的聊天訊息。").translation("soultotem.configuration.general.show_messages").define("show_messages", true);
        PLAY_EFFECTS = BUILDER.comment("圖騰發動時是否播放音效與粒子特效。").translation("soultotem.configuration.general.play_effects").define("play_effects", true);
        DEBUG_LOGGING = BUILDER.comment("在日誌中輸出圖騰判斷的詳細過程(除錯用)。").translation("soultotem.configuration.general.debug_logging").define("debug_logging", false);
        BUILDER.pop();
        BUILDER.comment("靈魂資格審查的共通設定").translation("soultotem.configuration.audit").push("audit");
        TRAVEL_STATS = BUILDER.comment(new String[]{"計入『移動距離』的統計項目(單位 cm,加總後除以 100 換算成格)。", "預設包含步行、疾跑、潛行、水上行走、水下行走、游泳、攀爬、飛行、鞘翅、船、礦車、馬、豬、熾足獸。", "預設不含 fall_one_cm(墜落距離)。"}).translation("soultotem.configuration.audit.travel_stats").defineListAllowEmpty("travel_stats", DEFAULT_TRAVEL_STATS, () -> "minecraft:walk_one_cm", Config::isString);
        IGNORE_UNREGISTERED_ENTITIES = BUILDER.comment(new String[]{"擊殺需求中,若某一條裡的生物全部都沒有被註冊(例如沒裝對應模組):", "true  = 直接略過該條需求(沒裝 Iron's Spells 時不會讓玩家永遠無法通過審查)。", "false = 視為未達成。"}).translation("soultotem.configuration.audit.ignore_unregistered_entities").define("ignore_unregistered_entities", true);
        SHOW_FAILURE_DETAILS = BUILDER.comment("審查未通過時,是否逐條列出未達成的項目與目前進度。").translation("soultotem.configuration.audit.show_failure_details").define("show_failure_details", true);
        BUILDER.pop();
        BUILDER.comment("保魂圖騰(消耗型)").translation("soultotem.configuration.soul_totem").push("soul_totem");
        SOUL = new Config.TotemSettings("soul_totem", true, 0.0D, 1, List.of(), 0.0D);
        BUILDER.pop();
        BUILDER.comment("不朽保魂圖騰(永久型)").translation("soultotem.configuration.eternal_soul_totem").push("eternal_soul_totem");
        ETERNAL = new Config.TotemSettings("eternal_soul_totem", true, 20.0D, 0, DEFAULT_ETERNAL_KILLS, 50000.0D);
        ETERNAL_INDESTRUCTIBLE = BUILDER.comment(new String[]{"不朽保魂圖騰變成掉落物時是否不可破壞:免疫火、岩漿、爆炸、仙人掌等一切傷害,且永不消失。", "(原版 /kill 指令屬於直接移除實體,無法被阻擋。)"}).translation("soultotem.configuration.eternal_soul_totem.indestructible").define("indestructible", true);
        ETERNAL_VOID_RESCUE = BUILDER.comment(new String[]{"不朽保魂圖騰掉進虛空時,是否自動救回安全高度(虛空會無視無敵,所以需要額外處理)。", "該位置有地面就降落在地面;沒有地面(如終界外島下方)則懸浮在海平面高度。"}).translation("soultotem.configuration.eternal_soul_totem.void_rescue").define("void_rescue", true);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    public static final class TotemSettings {
        public final ModConfigSpec.BooleanValue enabled;
        public final ModConfigSpec.DoubleValue xpLossPercent;
        public final ModConfigSpec.IntValue consumeCount;
        public final ModConfigSpec.ConfigValue<List<? extends String>> killRequirements;
        public final ModConfigSpec.DoubleValue minTravelBlocks;

        private TotemSettings(String section, boolean enabledDefault, double xpLossDefault, int consumeDefault, List<String> killsDefault, double travelDefault) {
            String k = "soultotem.configuration." + section + ".";
            this.enabled = Config.BUILDER.comment("是否啟用這種圖騰。關閉後,持有它也不會有任何效果。").translation(k + "enabled").define("enabled", enabledDefault);
            this.xpLossPercent = Config.BUILDER.comment(new String[]{"發動時損失的經驗值百分比,範圍 0 ~ 100(可用小數)。", "0 = 完整保留所有經驗;100 = 經驗全部歸零;20 = 保留 80%。", "計算依據是死亡當下的總經驗點數(由等級與進度反推,不是只看等級)。"}).translation(k + "xp_loss_percent").defineInRange("xp_loss_percent", xpLossDefault, 0.0D, 100.0D);
            this.consumeCount = Config.BUILDER.comment(new String[]{"發動時消耗幾個這種圖騰。0 = 不消耗(永久型)。", "身上的圖騰數量不足時,圖騰不會發動。"}).translation(k + "consume_count").defineInRange("consume_count", consumeDefault, 0, 64);
            this.killRequirements = Config.BUILDER.comment(new String[]{"擊殺需求(來自玩家統計 Statistics 的親手擊殺數)。每個項目格式為 \"生物ID: 數量\",全部達成才算通過。留空 [] = 沒有擊殺需求。", "  一般:       \"minecraft:ender_dragon: 1\"", "  多種合計:   用 | 分隔,總和達標即可 → \"irons_spellbooks:necromancer|irons_spellbooks:pyromancer: 3\"", "  實體標籤:   以 # 開頭,標籤內所有生物合計 → \"#minecraft:skeletons: 50\"", "  整個模組:   命名空間加 :* → \"irons_spellbooks:*: 100\"", "  省略數量視為 1;數量 <= 0 的項目會被忽略。分隔符 : 與 = 皆可。"}).translation(k + "kill_requirements").defineListAllowEmpty("kill_requirements", killsDefault, () -> "minecraft:zombie: 100", Config::isString);
            this.minTravelBlocks = Config.BUILDER.comment(new String[]{"最低累計移動距離(單位:格)。0 = 沒有距離需求。", "要加總哪些移動方式由 [audit] travel_stats 決定。"}).translation(k + "min_travel_blocks").defineInRange("min_travel_blocks", travelDefault, 0.0D, 1.0E9D);
        }
    }
}
