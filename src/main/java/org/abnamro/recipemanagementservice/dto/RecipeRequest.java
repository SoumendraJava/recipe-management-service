package org.abnamro.recipemanagementservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record RecipeRequest(
        @NotBlank(message = "Recipe name is mandatory")
        String name,
        @NotNull(message = "Vegetarian field is mandatory")
        Boolean vegetarian,
        @NotNull(message = "Number of servings is mandatory")
        Integer numberOfServings,
        @NotBlank(message = "Instructions field is mandatory")
        String instructions,
        @NotEmpty(message = "Ingredients can not be empty")
        List<String> ingredients
) {
}
