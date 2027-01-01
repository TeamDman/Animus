package com.breakinblocks.animusnv.compat.thaumaturge;

import com.breakinblocks.neovitae.api.recipe.AraVitaeRecipe;
import com.breakinblocks.neovitae.common.recipe.alchemyarray.AlchemyArrayRecipe;
import com.breakinblocks.neovitae.common.recipe.forge.ForgeRecipe;
import com.breakinblocks.neovitae.common.recipe.tabulavitae.TabulaVitaeRecipe;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.IAspectIndex;
import com.leclowndu93150.thaumaturge.api.aspect.IAspectRecipeContributor;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class VitaeAspectContributor implements IAspectRecipeContributor {

    private static final double KEPT = 0.75;
    private static final int MAX_BONUS = 20;

    private Map<Item, List<Candidate>> candidates = Map.of();

    private record Candidate(List<Ingredient> inputs, int count, int victus, int spiritus, int praecantatio) {
    }

    @Override
    public void beginBuild(RecipeManager recipes, HolderLookup.Provider registries) {
        Map<Item, List<Candidate>> found = new HashMap<>();
        for (RecipeHolder<?> holder : recipes.getRecipes()) {
            Recipe<?> recipe = holder.value();
            if (recipe instanceof AraVitaeRecipe altar) {
                collect(found, altar.getResult(), List.of(altar.getInput()), bonus(altar.getTotalBlood() / 100.0), 0, 1);
            } else if (recipe instanceof ForgeRecipe forge) {
                collect(found, forge.getOutput(), forge.getCraftingIngredients(), 0, bonus(forge.getDrain()), 1);
            } else if (recipe instanceof AlchemyArrayRecipe array) {
                collect(found, array.getOutput(), List.of(array.getBaseInput(), array.getAddedInput()), 1, 0, 3);
            } else if (recipe instanceof TabulaVitaeRecipe tabula) {
                collect(found, tabula.getOutput(), tabula.getInput(), bonus(tabula.getSyphon() / 100.0), 0, 1);
            }
        }
        candidates = found;
    }

    private static int bonus(double amount) {
        return Mth.clamp((int) Math.round(Math.sqrt(Math.max(0, amount))), 1, MAX_BONUS);
    }

    private static void collect(Map<Item, List<Candidate>> found, ItemStack output, List<Ingredient> inputs,
                                int victus, int spiritus, int praecantatio) {
        if (output.isEmpty() || inputs.stream().anyMatch(input -> input.test(output))) {
            return;
        }
        List<Ingredient> used = inputs.stream().filter(input -> !input.isEmpty()).toList();
        if (!used.isEmpty()) {
            found.computeIfAbsent(output.getItem(), item -> new ArrayList<>())
                .add(new Candidate(used, output.getCount(), victus, spiritus, praecantatio));
        }
    }

    @Override
    public Optional<AspectList> derive(Item item, RecipeManager recipes, HolderLookup.Provider registries, IAspectIndex partial) {
        for (Candidate candidate : candidates.getOrDefault(item, List.of())) {
            AspectList sum = sumInputs(candidate.inputs(), partial);
            if (sum == null) {
                continue;
            }
            AspectList result = AspectList.EMPTY;
            for (AspectInstance entry : sum.entries()) {
                int amount = (int) (entry.amount() * KEPT / candidate.count());
                if (amount > 0) {
                    result = result.add(entry.aspect(), amount);
                }
            }
            result = add(result, registries, TTAspects.VICTUS, candidate.victus() / candidate.count());
            result = add(result, registries, TTAspects.SPIRITUS, candidate.spiritus() / candidate.count());
            result = add(result, registries, TTAspects.PRAECANTATIO, candidate.praecantatio() / candidate.count());
            if (!result.isEmpty()) {
                return Optional.of(result);
            }
        }
        return Optional.empty();
    }

    private static AspectList sumInputs(List<Ingredient> inputs, IAspectIndex partial) {
        AspectList sum = AspectList.EMPTY;
        for (Ingredient input : inputs) {
            AspectList cheapest = null;
            for (Holder<Item> option : input.items().toList()) {
                AspectList aspects = partial.of(option.value());
                if (!aspects.isEmpty() && (cheapest == null || aspects.totalAmount() < cheapest.totalAmount())) {
                    cheapest = aspects;
                }
            }
            if (cheapest == null) {
                return null;
            }
            sum = sum.add(cheapest);
        }
        return sum;
    }

    private static AspectList add(AspectList list, HolderLookup.Provider registries, ResourceKey<IAspect> aspect, int amount) {
        return amount <= 0 ? list : list.add(registries.lookupOrThrow(IAspect.REGISTRY_KEY).getOrThrow(aspect), amount);
    }
}
