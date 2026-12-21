package com.tozyx.elytraonce;

import com.tozyx.actionlimits.api.craft.AutomationPolicy;
import com.tozyx.actionlimits.api.craft.CountUnit;
import com.tozyx.actionlimits.api.craft.CraftLimitRule;
import com.tozyx.actionlimits.api.craft.CraftLimitsApi;
import com.tozyx.actionlimits.api.craft.matcher.RecipeMatcher;
import net.minecraft.resources.ResourceLocation;

import java.util.Set;

public final class ElytraOnce {
    public static final String MOD_ID = "elytraonce";
    private static final ResourceLocation PROVIDER = ResourceLocation.fromNamespaceAndPath(MOD_ID, "craft_rules");
    private static final ResourceLocation RULE = ResourceLocation.fromNamespaceAndPath(MOD_ID, "elytra_once");
    private static final ResourceLocation RECIPE = ResourceLocation.fromNamespaceAndPath(MOD_ID, "craft_elytra");

    private ElytraOnce() {
    }

    public static void init() {
        CraftLimitsApi.registerRules(PROVIDER, registrar -> registrar.register(
                new CraftLimitRule(RULE, new RecipeMatcher(Set.of(RECIPE)), CountUnit.CRAFTS, 1, AutomationPolicy.DENY)
        ));
    }
}
