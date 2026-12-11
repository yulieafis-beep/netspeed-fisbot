package de.robv.android.xposed;
public abstract class XC_MethodHook {
  public static class MethodHookParam { public Object thisObject; public Object[] args; }
  protected void afterHookedMethod(MethodHookParam p) throws Throwable {}
}
