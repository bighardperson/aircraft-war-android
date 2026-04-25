package edu.hitsz.basic;

import android.graphics.Bitmap;

import edu.hitsz.ObserverPattern.ExplosionObserver;
import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.application.ImageManager;
import edu.hitsz.application.Main;

public abstract class AbstractFlyingObject implements ExplosionObserver {
    protected int locationX;
    protected int locationY;
    protected int speedX;
    protected int speedY;
    protected Bitmap image;
    protected int width = -1;
    protected int height = -1;
    protected boolean isValid = true;

    public AbstractFlyingObject() {
    }

    public AbstractFlyingObject(int locationX, int locationY, int speedX, int speedY) {
        this.locationX = locationX;
        this.locationY = locationY;
        this.speedX = speedX;
        this.speedY = speedY;
    }

    public void forward() {
        locationX += speedX;
        locationY += speedY;
        if (locationX <= 0 || locationX >= Main.WINDOW_WIDTH) {
            speedX = -speedX;
        }
    }

    public boolean crash(AbstractFlyingObject flyingObject) {
        int factor = this instanceof AbstractAircraft ? 2 : 1;
        int otherFactor = flyingObject instanceof AbstractAircraft ? 2 : 1;
        int x = flyingObject.getLocationX();
        int y = flyingObject.getLocationY();
        int otherWidth = flyingObject.getWidth();
        int otherHeight = flyingObject.getHeight();
        return x + (otherWidth + getWidth()) / 2 > locationX
                && x - (otherWidth + getWidth()) / 2 < locationX
                && y + (otherHeight / otherFactor + getHeight() / factor) / 2 > locationY
                && y - (otherHeight / otherFactor + getHeight() / factor) / 2 < locationY;
    }

    public int getLocationX() {
        return locationX;
    }

    public int getLocationY() {
        return locationY;
    }

    public void setLocation(double locationX, double locationY) {
        this.locationX = (int) locationX;
        this.locationY = (int) locationY;
    }

    public int getSpeedY() {
        return speedY;
    }

    public Bitmap getImage() {
        if (image == null) {
            image = ImageManager.get(this);
        }
        return image;
    }

    public int getWidth() {
        if (width == -1) {
            Bitmap bitmap = getImage();
            width = bitmap == null ? 0 : bitmap.getWidth();
        }
        return width;
    }

    public int getHeight() {
        if (height == -1) {
            Bitmap bitmap = getImage();
            height = bitmap == null ? 0 : bitmap.getHeight();
        }
        return height;
    }

    public void vanish() {
        isValid = false;
    }

    public boolean isValid() {
        return isValid;
    }

    public boolean notValid() {
        return !isValid;
    }

    @Override
    public void onExplosion() {
    }
}
