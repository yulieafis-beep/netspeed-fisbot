package de.robv.android.xposed; import java.util.Set;
public class XposedBridge {
  public static void log(Throwable t) {} public static void log(String s) {}
  public static Set<Object> hookAllMethods(Class<?> c, String m, XC_MethodHook h) { return null; }
}
