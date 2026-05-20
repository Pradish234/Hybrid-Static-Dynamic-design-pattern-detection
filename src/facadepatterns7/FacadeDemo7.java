package facadepatterns7;

class LightSystem {
    public void on() {
        System.out.println("Lights: ON");
    }

    public void off() {
        System.out.println("Lights: OFF");
    }
}

class ClimateSystem {
    public void setTemperature(int temp) {
        System.out.println("Climate: temperature set to " + temp);
    }
}

class SecuritySystem {
    public void arm() {
        System.out.println("Security: system armed");
    }

    public void disarm() {
        System.out.println("Security: system disarmed");
    }
}

class SmartHomeFacade {
    private final LightSystem lights;
    private final ClimateSystem climate;
    private final SecuritySystem security;

    public SmartHomeFacade(LightSystem lights,
                           ClimateSystem climate,
                           SecuritySystem security) {
        this.lights = lights;
        this.climate = climate;
        this.security = security;
    }

    public void arriveHome() {
        System.out.println("=== Arriving home ===");
        security.disarm();
        lights.on();
        climate.setTemperature(24);
    }

    public void leaveHome() {
        System.out.println("=== Leaving home ===");
        lights.off();
        security.arm();
    }
}

public class FacadeDemo7 {
    public static void main(String[] args) {
        LightSystem lights = new LightSystem();
        ClimateSystem climate = new ClimateSystem();
        SecuritySystem security = new SecuritySystem();

        SmartHomeFacade home = new SmartHomeFacade(lights, climate, security);
        home.arriveHome();
        home.leaveHome();
    }
}
