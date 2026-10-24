package models;

import java.util.List;
import java.util.Random;

public class RandomClassifier implements Classifier {
    private final Random random;

    public RandomClassifier() {
        this(new Random());
    }

    /** Pour les tests forcée une seed */
    public RandomClassifier(Random random) {
        this.random = random;
    }

    /** 
     * @param point
     * @param dataframe
     * @return Category
     */
    @Override
    public Category classify(RawPoint point, Dataframe dataframe) {
        List<Category> categories = dataframe.getCategories();
        if (categories.isEmpty()) {
            throw new IllegalStateException("Aucune catégorie disponible pour classifier");
        }
        return categories.get(random.nextInt(categories.size()));
    }
}