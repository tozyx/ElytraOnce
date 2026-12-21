package com.tozyx.elytraonce;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.tozyx.actionlimits.internal.data.CraftLimitService;
import com.tozyx.actionlimits.internal.data.PlayerCraftUsage;
import com.tozyx.actionlimits.internal.rule.RuleRegistrationRegistry;
import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ElytraOnceTest {
    @Test
    void recipeAndQuota() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var id = ResourceLocation.parse("elytraonce:craft_elytra");
        var path = "/data/" + id.getNamespace() + "/recipe/" + id.getPath() + ".json";
        ShapedRecipe recipe;
        try (var reader = new InputStreamReader(getClass().getResourceAsStream(path), StandardCharsets.UTF_8)) {
            recipe = assertInstanceOf(ShapedRecipe.class,
                    Recipe.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow());
        }
        var membrane = new ItemStack(Items.PHANTOM_MEMBRANE);
        var feather = new ItemStack(Items.FEATHER);
        var input = CraftingInput.of(3, 3, List.of(
                membrane, ItemStack.EMPTY, membrane,
                feather, new ItemStack(Items.TOTEM_OF_UNDYING), feather,
                membrane, ItemStack.EMPTY, membrane));
        assertTrue(recipe.matches(input, null));
        var output = recipe.assemble(input, null);
        assertTrue(output.is(Items.ELYTRA));
        assertEquals(1, output.getCount());

        ElytraOnce.init();
        var manager = RuleRegistrationRegistry.global().createManager();
        var service = new CraftLimitService(manager, new PlayerCraftUsage());
        var player = UUID.randomUUID();
        assertFalse(service.canAutomatedCraft(id, output));
        assertTrue(service.canCraft(player, id, output));
        service.recordSuccessfulCraft(player, id, output);
        assertFalse(service.canCraft(player, id, output));
        assertTrue(service.canCraft(UUID.randomUUID(), id, output));
        assertTrue(service.canCraft(player, ResourceLocation.parse("other:elytra"), output));
    }
}
