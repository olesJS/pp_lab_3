package droids;

public class AssaultDroid extends Droid {
    public AssaultDroid(String name) {
        super(name, 240, 50);
        this.type = "1";
    }

    @Override
    public String getStringType() {
        return "Штурмовик";
    }

    public String getTypeName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public void attack(Droid targetDroid) {
        System.out.printf("%s атакує %s. Завдано %d урону\n", this.name, targetDroid.getName(), damage);
        targetDroid.takeDamage(damage);
    }
}
