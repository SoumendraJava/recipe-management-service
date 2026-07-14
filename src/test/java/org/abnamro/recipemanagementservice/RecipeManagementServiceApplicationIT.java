package org.abnamro.recipemanagementservice;

import org.abnamro.recipemanagementservice.dto.RecipeRequest;
import org.abnamro.recipemanagementservice.dto.RecipeResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class RecipeManagementServiceApplicationIT {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    private String recipeId;

    @BeforeEach
    void init() {
        RecipeRequest recipeRequest = new RecipeRequest(
                "Gobi peas",
                true,
                2,
                "Cook the gobi peas in a pan",
                List.of("Gobi", "peas", "oil"));

        ResponseEntity<RecipeResponse> createResponse =
                restTemplate.postForEntity(url("/v1/api/recipes/create"), recipeRequest, RecipeResponse.class);
        recipeId = createResponse.getBody().id();

    }

    @Test
    void createRecipe() {

        RecipeRequest createRequest = new RecipeRequest(
                "Fried Salmon",
                false,
                2,
                "Fry the salmon in a pan",
                List.of("salmon", "lemon", "salt"));

        ResponseEntity<RecipeResponse> createResponse =
                restTemplate.postForEntity(url("/v1/api/recipes/create"), createRequest, RecipeResponse.class);

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        RecipeResponse created = createResponse.getBody();
        assertThat(created).isNotNull();
        assertThat(created.id()).isNotBlank();
        assertThat(created.name()).isEqualTo("Fried Salmon");
        assertThat(created.instructions()).isEqualTo("Fry the salmon in a pan");
        assertThat(created.vegetarian()).isFalse();
        assertThat(created.numberOfServings()).isEqualTo(2);
        assertThat(created.ingredients()).containsExactlyInAnyOrder("salmon", "salt", "lemon");

    }

    @Test
    void deleteRecipe() {

        restTemplate.delete(url("/v1/api/recipes/delete/" + recipeId));
        ResponseEntity<RecipeResponse> afterDeleteResponse =
                restTemplate.getForEntity(url("/v1/api/recipes/byRecipeId/" + recipeId), RecipeResponse.class);

        assertThat(afterDeleteResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void searchRecipeByFilter() {
        ResponseEntity<RecipeResponse[]> filterResponse = restTemplate.getForEntity(
                url("/v1/api/recipes/searchRecipes?vegetarian=true&numberOfServing=2"),
                RecipeResponse[].class);

        assertThat(filterResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(filterResponse.getBody()).extracting(RecipeResponse::name)
                .contains("Gobi peas");
    }

    @Test
    void searchRecipeByName() {
        ResponseEntity<RecipeResponse[]> searchByNameResponse =
                restTemplate.getForEntity(url("/v1/api/recipes/byRecipeName/gobi"), RecipeResponse[].class);

        assertThat(searchByNameResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(searchByNameResponse.getBody()).extracting(RecipeResponse::name)
                .contains("Gobi peas");

    }

    @Test
    void searchRecipeById() {
        ResponseEntity<RecipeResponse> getResponse =
                restTemplate.getForEntity(url("/v1/api/recipes/byRecipeId/" + recipeId), RecipeResponse.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody().name()).isEqualTo("Gobi peas");
    }
}