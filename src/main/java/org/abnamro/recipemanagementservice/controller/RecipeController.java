package org.abnamro.recipemanagementservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.abnamro.recipemanagementservice.dto.RecipeRequest;
import org.abnamro.recipemanagementservice.dto.RecipeResponse;
import org.abnamro.recipemanagementservice.service.RecipeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/v1/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;

    @PostMapping("/create")
    @Operation(summary = "Create a new recipe")
    @ApiResponse(responseCode = "201", description = "New recipe created")
    @ApiResponse(responseCode = "400", description = "Invalid recipe payload")
    public ResponseEntity<RecipeResponse> createRecipe(@Valid @RequestBody RecipeRequest recipeRequest,
                                                       UriComponentsBuilder uriBuilder) {
        RecipeResponse recipeResponse = recipeService.createRecipe(recipeRequest);
        URI location = uriBuilder.path("/v1/api/recipes/byRecipeId/{id}")
                .buildAndExpand(recipeResponse.id())
                .toUri();
        return ResponseEntity.created(location).body(recipeResponse);
    }

    @GetMapping("/byRecipeId/{id}")
    @Operation(summary = "Fetch a recipe by id")
    @ApiResponse(responseCode = "200", description = "Recipe found")
    @ApiResponse(responseCode = "404", description = "Invalid recipe payload")
    public ResponseEntity<RecipeResponse> getRecipe(@PathVariable String id) {
        return ResponseEntity.ok(recipeService.getRecipe(id));
    }

    @GetMapping("/byRecipeName/{name}")
    @Operation(summary = "Fetch a recipe by recipe name")
    @ApiResponse(responseCode = "200", description = "Recipe found")
    @ApiResponse(responseCode = "404", description = "Invalid recipe payload")
    public ResponseEntity<List<RecipeResponse>> getRecipeByName(@PathVariable String name) {
        return ResponseEntity.ok(recipeService.getRecipeByName(name));
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "Delete a recipe by id")
    @ApiResponse(responseCode = "204", description = "Recipe deleted")
    @ApiResponse(responseCode = "404", description = "Recipe not found")
    public ResponseEntity<Void> deleteRecipe(@PathVariable String id) {
        recipeService.deleteRecipe(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/searchRecipes")
    @Operation(summary = "Fetch recipes based on the given filter")
    public ResponseEntity<List<RecipeResponse>> searchRecipes(
            @RequestParam(required = false) Boolean vegetarian,
            @RequestParam(required = false) Integer numberOfServing,
            @RequestParam(required = false) String includeIngredients,
            @RequestParam(required = false) String excludeIngredients,
            @RequestParam(required = false) String instructions
    ) {
        return ResponseEntity.ok(recipeService.searchRecipes(includeIngredients, excludeIngredients,
                vegetarian, numberOfServing, instructions));
    }
}