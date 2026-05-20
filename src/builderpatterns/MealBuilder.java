package builderpatterns;

public interface MealBuilder {
    void buildBurger();
    void buildDrink();
    Meal getMeal();
}
