package org.abnamro.recipemanagementservice.repository;

import lombok.RequiredArgsConstructor;
import org.abnamro.recipemanagementservice.dto.RecipeFilter;
import org.abnamro.recipemanagementservice.model.Recipe;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class RecipeRepositoryImpl implements RecipeCustomRepository {

    private final MongoTemplate mongoTemplate;

    @Override
    public List<Recipe> searchRecipe(RecipeFilter recipeFilter) {
        List<Criteria> criteria = new ArrayList<>();
        if (recipeFilter.vegetarian() != null) {
            criteria.add(Criteria.where("vegetarian").is(recipeFilter.vegetarian()));
        }
        if (recipeFilter.numberOfServings() != null) {
            criteria.add(Criteria.where("numberOfServings").is(recipeFilter.numberOfServings()));
        }
        if (recipeFilter.instructions() != null && !recipeFilter.instructions().isBlank()) {
            criteria.add(Criteria.where("instructions").regex(recipeFilter.instructions(), "i"));
        }
        if (recipeFilter.excludeIngredients() != null && !recipeFilter.excludeIngredients().isBlank()) {
            criteria.add(Criteria.where("ingredients")
                    .not().regex(recipeFilter.excludeIngredients(), "i"));
        }
        if (recipeFilter.includedIngredients() != null && !recipeFilter.includedIngredients().isBlank()) {
            criteria.add(Criteria.where("ingredients")
                    .regex(recipeFilter.includedIngredients(), "i"));
        }
        Query query = new Query();
        if (!criteria.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(criteria));
        }
        return mongoTemplate.find(query, Recipe.class);

    }

    @Override
    public List<Recipe> findByNameIgnoreCase(String recipeName) {
        Query query = new Query();
        query.addCriteria(Criteria.where("name").regex(recipeName, "i"));
        return mongoTemplate.find(query, Recipe.class);
    }
}