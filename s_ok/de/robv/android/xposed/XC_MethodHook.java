package de.robv.android.xposed;
public abstract class XC_MethodHook {
  public static class MethodHookParam { public Object thisObject; public Object[] args; public void setResult(Object r) {} }
  protected void beforeHookedMethod(MethodHookParam p) throws Throwable {}
}
