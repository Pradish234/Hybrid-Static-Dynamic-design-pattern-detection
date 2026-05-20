package templatemethodpatterns6;

abstract class CookingRecipe {
    public final void cook() {
        prepareIngredients();
        cookMain();
        serve();
    }

    protected abstract void prepareIngredients();
    protected abstract void cookMain();

    protected void serve() {
        System.out.println("Serving the dish.");
    }
}

class PastaRecipe extends CookingRecipe {
    @Override
    protected void prepareIngredients() {
        System.out.println("Preparing pasta, sauce, and vegetables.");
    }

    @Override
    protected void cookMain() {
        System.out.println("Boiling pasta and cooking sauce.");
    }
}

class RiceRecipe extends CookingRecipe {
    @Override
    protected void prepareIngredients() {
        System.out.println("Washing rice and preparing spices.");
    }

    @Override
    protected void cookMain() {
        System.out.println("Cooking rice with spices.");
    }
}

public class TemplateDemo6 {
    public static void main(String[] args) {
        CookingRecipe pasta = new PastaRecipe();
        pasta.cook();

        CookingRecipe rice = new RiceRecipe();
        rice.cook();
    }
}
