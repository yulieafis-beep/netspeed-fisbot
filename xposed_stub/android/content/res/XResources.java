package android.content.res;
import android.graphics.drawable.Drawable;
public class XResources extends Resources {
    public XResources() { super(null, null, null); }
    public static abstract class DrawableLoader {
        public abstract Drawable newDrawable(XResources res, int id) throws Throwable;
    }
    public void setReplacement(String pkg, String type, String name, Object replacement) {}
}
