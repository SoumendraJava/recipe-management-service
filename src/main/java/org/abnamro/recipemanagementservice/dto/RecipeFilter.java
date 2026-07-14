package org.abnamro.recipemanagementservice.dto;


public record RecipeFilter(
        Boolean vegetarian,
        Integer numberOfServings,
        String instructions,
        String includedIngredients,
        String excludeIngredients
) {
}
