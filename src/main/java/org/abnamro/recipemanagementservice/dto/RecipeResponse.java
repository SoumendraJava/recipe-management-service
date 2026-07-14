package org.abnamro.recipemanagementservice.dto;

import java.util.List;

public record RecipeResponse(String id,
                             String name,
                             Boolean vegetarian,
                             Integer numberOfServings,
                             List<String> ingredients,
                             String instructions
) {
}