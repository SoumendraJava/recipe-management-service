package org.abnamro.recipemanagementservice.controller;

import org.abnamro.recipemanagementservice.dto.RecipeRequest;
import org.abnamro.recipemanagementservice.dto.RecipeResponse;
import org.abnamro.recipemanagementservice.expection.RecipeNotFoundException;
import org.abnamro.recipemanagementservice.service.RecipeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecipeController.class)
public class RecipeControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private RecipeService recipeService;

    @Autowired
    private ObjectMapper objectMapper;

    private RecipeRequest recipeRequest;
    private RecipeResponse recipeResponse;

    @BeforeEach
    void init() {
        recipeRequest = new RecipeRequest(
                "Pasta",
                true,
                4,
                "Pasta recipe cooked in pan",
                List.of("Pasta", "Cheese", "Pepper"));

        recipeResponse = new RecipeResponse(
                "1",
                "Pasta",
                true,
                4,
                List.of("Pasta", "Cheese", "Pepper"),
                "Pasta recipe cooked in pan");

    }

    @Test
    void createRecipe() throws Exception {

        when(recipeService.createRecipe(any(RecipeRequest.class))).thenReturn(recipeResponse);

        mockMvc.perform(post("/v1/api/recipes/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recipeRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.name").value("Pasta"));
    }

    @Test
    void createRecipeBadRequest() throws Exception {
        RecipeRequest recipeRequest = new RecipeRequest(
                "",
                null,
                null,
                "Pasta recipe cooked in pan",
                List.of("Pasta", "Cheese", "Pepper"));
        mockMvc.perform(post("/v1/api/recipes/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recipeRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getRecipeById_valid() throws Exception {
        when(recipeService.getRecipe("1")).thenReturn(recipeResponse);
        mockMvc.perform(get("/v1/api/recipes/byRecipeId/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.name").value("Pasta"));
    }

    @Test
    void getRecipeById_invalid() throws Exception {
        when(recipeService.getRecipe("notFound")).thenThrow(new RecipeNotFoundException("Recipe not found"));
        mockMvc.perform(get("/v1/api/recipes/byRecipeId/notFound"))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_recipe_valid() throws Exception {
        mockMvc.perform(delete("/v1/api/recipes/delete/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_recipe_invalid() throws Exception {
        doThrow(new RecipeNotFoundException("No_ID"))
                .when(recipeService).deleteRecipe(eq("No_ID"));

        mockMvc.perform(delete("/v1/api/recipes/delete/No_ID"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getRecipeByName_valid() throws Exception {

        when(recipeService.getRecipeByName("Pasta")).thenReturn(List.of(recipeResponse));
        mockMvc.perform(get("/v1/api/recipes/byRecipeName/Pasta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Pasta"));
    }

    @Test
    void getRecipeByName_InValid() throws Exception {

        when(recipeService.getRecipeByName("abc")).thenThrow(new RecipeNotFoundException("Recipe not found"));
        mockMvc.perform(get("/v1/api/recipes/byRecipeName/abc"))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchRecipes_vegetarian_valid() throws Exception {
        when(recipeService.searchRecipes("Pasta", "Oil", true, 4, "Pasta recipe cooked in pan")).thenReturn(List.of(recipeResponse));
        mockMvc.perform(get("/v1/api/recipes/searchRecipes").param("vegetarian", "true")
                        .param("numberOfServing", "4")
                        .param("includeIngredients", "Pasta")
                        .param("excludeIngredients", "Oil")
                        .param("instructions", "Pasta recipe cooked in pan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Pasta"));
    }

    @Test
    void searchRecipes_non_vegetarian_valid() throws Exception {

        RecipeResponse nonVegRecipeResponse = new RecipeResponse(
                "2",
                "Chicken Curry",
                false,
                4,
                List.of("Chicken", "Spices", "Oil"),
                "Chicken curry cooked in pan");

        when(recipeService.searchRecipes("Chicken", "Pasta", false, 4, "Chicken curry cooked in pan")).thenReturn(List.of(nonVegRecipeResponse));
        mockMvc.perform(get("/v1/api/recipes/searchRecipes").param("vegetarian", "false")
                        .param("numberOfServing", "4")
                        .param("includeIngredients", "Chicken")
                        .param("excludeIngredients", "Pasta")
                        .param("instructions", "Chicken curry cooked in pan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vegetarian").value(false));
    }

    @Test
    void searchRecipes_inValid() throws Exception {

        when(recipeService.searchRecipes("abc", "xyz", true, 4, "abc")).thenThrow(new RecipeNotFoundException("Recipe not found"));
        mockMvc.perform(get("/v1/api/recipes/searchRecipes").param("vegetarian", "true")
                        .param("numberOfServing", "4")
                        .param("includeIngredients", "abc")
                        .param("excludeIngredients", "xyz")
                        .param("instructions", "abc"))
                .andExpect(status().isNotFound());
    }
}