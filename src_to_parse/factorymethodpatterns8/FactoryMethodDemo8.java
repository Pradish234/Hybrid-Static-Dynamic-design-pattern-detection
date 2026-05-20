package factorymethodpatterns8;

interface Animal {
    void speak();
}

class Dog implements Animal {
    @Override
    public void speak() {
        System.out.println("Dog: woof!");
    }
}

class Cat implements Animal {
    @Override
    public void speak() {
        System.out.println("Cat: meow!");
    }
}

abstract class AnimalShelter {
    public abstract Animal createAnimal();

    public void introduceAnimal() {
        Animal a = createAnimal();
        a.speak();
    }
}

class DogShelter extends AnimalShelter {
    @Override
    public Animal createAnimal() {
        Animal a = new Dog();
        a.speak();
        return a;
    }
}

class CatShelter extends AnimalShelter {
    @Override
    public Animal createAnimal() {
        Animal a = new Cat();
        a.speak();
        return a;
    }
}

public class FactoryMethodDemo8 {
    public static void main(String[] args) {
        AnimalShelter dogShelter = new DogShelter();
        AnimalShelter catShelter = new CatShelter();

        dogShelter.introduceAnimal();
        catShelter.introduceAnimal();
    }
}
