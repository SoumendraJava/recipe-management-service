package org.abnamro.recipemanagementservice.service;

import lombok.AllArgsConstructor;
import org.abnamro.recipemanagementservice.dto.RecipeFilter;
import org.abnamro.recipemanagementservice.dto.RecipeRequest;
import org.abnamro.recipemanagementservice.dto.RecipeResponse;
import org.abnamro.recipemanagementservice.expection.RecipeNotFoundException;
import org.abnamro.recipemanagementservice.mapper.RecipeMapper;
import org.abnamro.recipemanagementservice.model.Recipe;
import org.abnamro.recipemanagementservice.repository.RecipeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class RecipeServiceImpl implements RecipeService {
    private final RecipeRepository recipeRepository;
    private final RecipeMapper recipeMapper;

    @Override
    public RecipeResponse createRecipe(RecipeRequest recipeRequest) {
        return recipeMapper.mapToRecipeResponse(recipeRepository.save(recipeMapper.mapToRecipe(recipeRequest)));
    }

    @Override
    public List<RecipeResponse> getRecipeByName(String name) {
        List<Recipe> recipes = recipeRepository.findByNameIgnoreCase(name);
        if (recipes == null || recipes.isEmpty()) {
            throw new RecipeNotFoundException("No recipes found on the name of " + name);
        }
        return recipeMapper.mapToRecipeResponses(recipes);
    }

    @Override
    public List<RecipeResponse> searchRecipes(String includeIngredients, String excludeIngredients, Boolean vegetarian, Integer numberOfServing, String instructions) {
        RecipeFilter recipeFilter = recipeMapper.mapToRecipeFilter(vegetarian, numberOfServing, instructions, includeIngredients, excludeIngredients);
        List<Recipe> recipes = recipeRepository.searchRecipe(recipeFilter);
        if (recipes == null || recipes.isEmpty()) {
            throw new RecipeNotFoundException("No recipes found with the given criteria");
        }
        return recipeMapper.mapToRecipeResponses(recipes);
    }

    @Override
    public RecipeResponse getRecipe(String id) {

        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new RecipeNotFoundException("Recipe not found for id " + id));
        return recipeMapper.mapToRecipeResponse(recipe);
    }

    @Override
    public void deleteRecipe(String id) {
        if (!recipeRepository.existsById(id)) {
            throw new RecipeNotFoundException("Recipe cannot be deleted as id " + id + " is not available");
        }
        recipeRepository.deleteById(id);
    }
}