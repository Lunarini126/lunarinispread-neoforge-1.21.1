package net.lunarini.lunarinispread.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.lunarini.lunarinispread.LunariniSpread;
import net.lunarini.lunarinispread.effect.EffectModifier;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class EffectModifierManager {
    private static final Map<ResourceLocation, List<EffectModifier>> CACHE = new HashMap<>();
    private static final Logger LOGGER = LogManager.getLogger();

    /**
     * 从 JSON 加载属性修饰符并应用到药水效果
     */
    public static void loadModifiers(MinecraftServer server, MobEffect effect, String effectName) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(LunariniSpread.MOD_ID, "effects/" + effectName + ".json");
        LOGGER.info("🔧 正在加载效果修饰符: {}", effectName);

        Level level = server.overworld();
        JsonElement json = JsonHelper.loadJson(server.getResourceManager(), id);
        System.out.println(json);

        if (json == null || !json.isJsonObject()) {
            LOGGER.error("❌ 未找到或无法解析 JSON: {}", id);
            return;
        }

        JsonObject jsonObject = json.getAsJsonObject();
        JsonArray modifiersArray = jsonObject.getAsJsonArray("modifiers");
        if (modifiersArray == null || modifiersArray.isEmpty()) {
            LOGGER.warn("🟡 修饰符列表为空: {}", id);
            return;
        }

        RegistryAccess registryAccess = level.registryAccess();
        if (registryAccess == null) {
            LOGGER.error("❌ RegistryAccess 为 null！");
            return;
        }

        LOGGER.info("✅ 开始注册 {} 个修饰符", modifiersArray.size());

        modifiersArray.asList().stream()
                .map(elem -> EffectModifier.CODEC.parse(JsonOps.INSTANCE, elem).result().orElse(null))
                .filter(Objects::nonNull)
                .forEach(modifier -> registerModifier(effect, modifier, registryAccess));
    }

    /**
     * 将 EffectModifier 注册为 MobEffect 的属性加成
     */
    private static void registerModifier(MobEffect effect, EffectModifier modifier, RegistryAccess registryAccess) {
        try {
            // 获取 Attribute 的 ResourceKey
            ResourceLocation attributeLoc = modifier.attribute();
            ResourceKey<Attribute> attributeKey = ResourceKey.create(Registries.ATTRIBUTE, attributeLoc);

            // 使用 RegistryAccess 获取 Holder<Attribute>
            Holder<Attribute> attributeHolder = registryAccess.lookupOrThrow(Registries.ATTRIBUTE).getOrThrow(attributeKey);

            // 转换操作类型
            AttributeModifier.Operation operation = toVanillaOp(modifier.operation());

            // 添加属性修饰符（level -> amount，固定值）
            effect.addAttributeModifier(
                    attributeHolder,
                    modifier.id(),           // 修饰符唯一 ID
                    operation,
                    level -> modifier.amount()  // 可改为 level -> modifier.amount() * (level + 1)
            );

            LOGGER.debug("成功注册属性加成: {} -> {} ({})", attributeLoc, modifier.amount(), operation);

        } catch (Exception e) {
            LOGGER.error("❌ 注册属性修饰符失败: effect={}, attribute={}", effect, modifier.attribute(), e);
        }
    }

    /**
     * 转换自定义 Operation 为 Vanilla AttributeModifier.Operation
     */
    private static AttributeModifier.Operation toVanillaOp(EffectModifier.Operation op) {
        return switch (op) {
            case ADDITION -> AttributeModifier.Operation.ADD_VALUE;
            case MULTIPLY_BASE -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            case MULTIPLY_TOTAL -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        };
    }

    /**
     * 获取当前服务端的 Level（仅用于初始化）
     * 注意：应在服务端启动后调用
     */
    private static Level getServerLevel() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server != null ? server.overworld() : null;
    }
}