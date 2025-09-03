package net.lunarini.lunarinispread.api;

import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class JsonHelper {
    public static JsonElement loadJson(ResourceManager resourceManager, ResourceLocation location) {
        try {
            ResourceLocation resourcePath = ResourceLocation.fromNamespaceAndPath(
                    location.getNamespace(),
                    location.getPath()
            );
            System.out.println("🔍 尝试加载 JSON 文件: " + resourcePath);

            Resource resource = resourceManager.getResource(resourcePath).orElse(null);
            if (resource == null) return null;

            try (InputStreamReader reader = new InputStreamReader(resource.open(), StandardCharsets.UTF_8)) {
                return com.google.gson.JsonParser.parseReader(reader);
            }
        } catch (Exception e) {
            return null;
        }
    }
}
