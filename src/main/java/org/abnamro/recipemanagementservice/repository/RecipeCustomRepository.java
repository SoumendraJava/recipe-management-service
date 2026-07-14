package org.abnamro.recipemanagementservice.repository;

import org.abnamro.recipemanagementservice.dto.RecipeFilter;
import org.abnamro.recipemanagementservice.model.Recipe;

import java.util.List;

public interface RecipeCustomRepository {
    List<Recipe> searchRecipe(RecipeFilter recipeFilter);

    List<Recipe> findByNameIgnoreCase(String recipeName);
}