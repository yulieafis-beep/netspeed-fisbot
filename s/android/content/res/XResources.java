package android.content.res; import android.graphics.drawable.Drawable;
public class XResources {
  public static abstract class DrawableLoader { public abstract Drawable newDrawable(XResources r, int id) throws Throwable; }
  public int getIdentifier(String n, String t, String p) { return 0; }
  public void setReplacement(String p, String t, String n, Object r) {}
}
