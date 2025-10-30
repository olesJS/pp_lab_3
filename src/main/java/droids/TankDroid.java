package droids;

public class TankDroid extends Droid {
    private int armor = 30;

    public TankDroid(String name) {
        super(name, 300, 30);
        this.type = "2";
    }

    @Override
    public String getStringType() {
        return "Танк";
    }

    public String getTypeName() {
        return this.getClass().getSimpleName();
    }

    public void setArmor(int newArmor) {
        this.armor = newArmor;
    }

    @Override
    public void attack(Droid targetDroid) {
        System.out.printf("%s стріляє в %s. Завдано %d урону\n", this.name, targetDroid.getName(), damage);
        targetDroid.takeDamage(damage);
    }

    @Override
    public void takeDamage(int incomeDamage) {
        int reducedDamage = incomeDamage * (100 - armor) / 100;
        System.out.printf("%s зазнав %d урону\n", this.name, reducedDamage);
        super.takeDamage(reducedDamage);
    }
}
