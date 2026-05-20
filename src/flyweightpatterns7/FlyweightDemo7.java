package flyweightpatterns7;

import java.util.HashMap;
import java.util.Map;

interface ParticleType {
    void draw(int x, int y);
}

class SmokeParticle implements ParticleType {
    @Override
    public void draw(int x, int y) {
        System.out.println("Smoke particle at (" + x + ", " + y + ")");
    }
}

class FireParticle implements ParticleType {
    @Override
    public void draw(int x, int y) {
        System.out.println("Fire particle at (" + x + ", " + y + ")");
    }
}

class ParticleFactory {
    private final Map<String, ParticleType> cache = new HashMap<>();

    public ParticleType getParticle(String kind) {
        ParticleType p = cache.get(kind);
        if (p == null) {
            if ("smoke".equals(kind)) {
                p = new SmokeParticle();
            } else {
                p = new FireParticle();
            }
            cache.put(kind, p);
            System.out.println("Created ParticleType: " + kind);
        }
        return p;
    }
}

public class FlyweightDemo7 {
    public static void main(String[] args) {
        ParticleFactory factory = new ParticleFactory();

        ParticleType smoke1 = factory.getParticle("smoke");
        ParticleType smoke2 = factory.getParticle("smoke");
        ParticleType fire1 = factory.getParticle("fire");

        smoke1.draw(1, 1);
        smoke2.draw(2, 2);
        fire1.draw(3, 3);
    }
}
