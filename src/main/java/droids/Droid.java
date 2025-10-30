package droids;

public abstract class Droid {
    protected String name;
    protected int health;
    protected int damage;
    protected int maxHealth;
    protected String type;

    public Droid(String name, int health, int damage) {
        this.name = name;
        this.health = health;
        this.maxHealth = health;
        this.damage = damage;
    }

    public String getName() {
        return this.name;
    }

    public int getHealth() {
        return this.health;
    }

    public int getMaxHealth() {
        return this.maxHealth;
    }

    public int getDamage() {
        return this.damage;
    }

    public String getType() {
        return this.type;
    }

    public abstract String getTypeName();

    public abstract String getStringType();

    public void setDamage(int newDamage) {
        this.damage = newDamage;
    }

    public void takeDamage(int incomeDamage) {
        this.health -= incomeDamage;

        if (this.health < 0) {
            this.health = 0;
        }
    }

    public abstract void attack(Droid targetDroid);

    public boolean isAlive() {
        return this.health > 0;
    }

    public void resetHP() {
        this.health = this.maxHealth;
    }

    @Override
    public String toString() {
        return String.format("%s - %d HP", this.name, this.health);
    }
}
