package edu.hitsz.achievement;

/**
 * 成就模型
 */
public class Achievement {
    private long id;
    private String name;
    private String description;
    private boolean unlocked;
    private String unlockTime;

    public Achievement() {
        this(0, "", "", false, "");
    }

    public Achievement(String name, String description) {
        this(0, name, description, false, "");
    }

    public Achievement(long id, String name, String description, boolean unlocked, String unlockTime) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.unlocked = unlocked;
        this.unlockTime = unlockTime;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
    }

    public String getUnlockTime() {
        return unlockTime;
    }

    public void setUnlockTime(String unlockTime) {
        this.unlockTime = unlockTime;
    }
}
