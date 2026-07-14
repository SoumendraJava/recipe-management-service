package org.abnamro.recipemanagementservice.mapper;

import org.abnamro.recipemanagementservice.dto.RecipeFilter;
import org.abnamro.recipemanagementservice.dto.RecipeRequest;
import org.abnamro.recipemanagementservice.dto.RecipeResponse;
import org.abnamro.recipemanagementservice.model.Recipe;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Mapper(componentModel = "spring")
public interface RecipeMapper {
    @Mapping(target = "id", ignore = true)
    Recipe mapToRecipe(RecipeRequest recipeRequest);

    RecipeResponse mapToRecipeResponse(Recipe recipe);

    List<RecipeResponse> mapToRecipeResponses(List<Recipe> recipes);

    RecipeFilter mapToRecipeFilter(Boolean vegetarian,
                                   Integer numberOfServings,
                                   String instructions,
                                   String includedIngredients,
                                   String excludeIngredients);
}