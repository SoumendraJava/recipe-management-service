package org.abnamro.recipemanagementservice.service;

import org.abnamro.recipemanagementservice.dto.RecipeFilter;
import org.abnamro.recipemanagementservice.dto.RecipeRequest;
import org.abnamro.recipemanagementservice.dto.RecipeResponse;
import org.abnamro.recipemanagementservice.expection.RecipeNotFoundException;
import org.abnamro.recipemanagementservice.mapper.RecipeMapper;
import org.abnamro.recipemanagementservice.model.Recipe;
import org.abnamro.recipemanagementservice.repository.RecipeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RecipeServiceImplTest {
    @Mock
    private RecipeRepository recipeRepository;
    private RecipeMapper recipeMapper;
    private RecipeServiceImpl recipeService;

    private RecipeRequest recipeRequest;
    private RecipeResponse recipeResponse;


    @BeforeEach
    void setUp() {

        recipeMapper = Mappers.getMapper(RecipeMapper.class);
        recipeService = new RecipeServiceImpl(recipeRepository, recipeMapper);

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
    void createRecipe_valid() {

        Recipe createdRecipe = recipeMapper.mapToRecipe(recipeRequest);
        when(recipeRepository.save(any(Recipe.class))).thenReturn(createdRecipe);
        RecipeResponse response = recipeService.createRecipe(recipeRequest);
        assertThat(response.name()).isEqualTo("Pasta");
    }

    @Test
    void getRecipeByName_valid() {
        Recipe recipe = recipeMapper.mapToRecipe(recipeRequest);
        when(recipeRepository.findByNameIgnoreCase("Pasta")).thenReturn(List.of(recipe));
        RecipeResponse response = recipeService.getRecipeByName("Pasta").get(0);
        assertThat(response.name()).isEqualTo("Pasta");
    }

    @Test
    void getRecipeByName_inValid() {
        when(recipeRepository.findByNameIgnoreCase("Pasta")).thenReturn(List.of());
        assertThatThrownBy(() -> recipeService.getRecipeByName("Pasta"))
                .isInstanceOf(RecipeNotFoundException.class)
                .hasMessageContaining("No recipes found on the name of Pasta");
    }

    @Test
    void searchRecipes_valid() {
        Recipe recipe = recipeMapper.mapToRecipe(recipeRequest);
        when(recipeRepository.searchRecipe(any(RecipeFilter.class))).thenReturn(List.of(recipe));
        List<RecipeResponse> recipeResponses = recipeService.searchRecipes("pasta", "chicken",
                true, 4, "pan");
        assertThat(recipeResponses.isEmpty()).isFalse();
        assertThat(recipeResponses.get(0).name()).isEqualTo("Pasta");
    }

    @Test
    void searchRecipes_inValid() throws Exception {
        when(recipeRepository.searchRecipe(any(RecipeFilter.class))).thenThrow(new RecipeNotFoundException("No recipes found with the given criteria"));
        assertThatThrownBy(() -> recipeService.searchRecipes("pasta", "chicken",
                true, 4, "pan"))
                .isInstanceOf(RecipeNotFoundException.class)
                .hasMessageContaining("No recipes found with the given criteria");
    }

    @Test
    void getRecipeById_valid() {
        Recipe recipe = recipeMapper.mapToRecipe(recipeRequest);
        when(recipeRepository.findById("1")).thenReturn(Optional.of(recipe));
        RecipeResponse response = recipeService.getRecipe("1");
        assertThat(response.name()).isEqualTo("Pasta");
    }

    @Test
    void getRecipeById_inValid() throws Exception {
        when(recipeRepository.findById("1")).thenThrow(new RecipeNotFoundException("Recipe not found"));
        assertThatThrownBy(() -> recipeService.getRecipe("1"))
                .isInstanceOf(RecipeNotFoundException.class)
                .hasMessageContaining("Recipe not found");
    }

    @Test
    void deleteRecipe_valid() {
        when(recipeRepository.existsById("1")).thenReturn(true);
        recipeService.deleteRecipe("1");
        verify(recipeRepository, times(1)).deleteById("1");
    }

    @Test
    void deleteRecipe_inValid() {
        when(recipeRepository.existsById("1")).thenReturn(false);
        assertThatThrownBy(() -> recipeService.deleteRecipe("1"))
                .isInstanceOf(RecipeNotFoundException.class);
        verify(recipeRepository, never()).deleteById("1");
    }
}
