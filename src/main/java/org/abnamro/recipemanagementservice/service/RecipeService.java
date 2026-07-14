package org.abnamro.recipemanagementservice.service;

import org.abnamro.recipemanagementservice.dto.RecipeRequest;
import org.abnamro.recipemanagementservice.dto.RecipeResponse;

import java.util.List;

public interface RecipeService {
    RecipeResponse createRecipe(RecipeRequest recipeRequest);

    List<RecipeResponse> searchRecipes(String includeIngredients, String excludeIngredients, Boolean vegetarian, Integer numberOfServing, String instructions);

    RecipeResponse getRecipe(String id);

    List<RecipeResponse> getRecipeByName(String name);

    void deleteRecipe(String id);
}