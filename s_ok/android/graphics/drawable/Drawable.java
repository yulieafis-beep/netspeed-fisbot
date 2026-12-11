package android.graphics.drawable; import android.graphics.*;
public abstract class Drawable {
  public abstract void draw(Canvas c); public abstract void setAlpha(int a); public abstract void setColorFilter(ColorFilter f); public abstract int getOpacity();
  public int getIntrinsicWidth() { return -1; } public int getIntrinsicHeight() { return -1; } public final Rect getBounds() { return new Rect(); }
}
