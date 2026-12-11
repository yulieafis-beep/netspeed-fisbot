package id.custom.signalxposed;
import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class HookInit implements IXposedHookLoadPackage {
  public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
    try {
      if (!"com.android.systemui".equals(lpparam.packageName)) return;
      XposedBridge.log("CustomSignalXposed: Hooked SystemUI sukses!");
      Class<?> modernCls = XposedHelpers.findClassIfExists("com.android.systemui.statusbar.pipeline.mobile.ui.binder.MobileIconBinder", lpparam.classLoader);
      Class<?> legacyCls = XposedHelpers.findClassIfExists("com.android.systemui.statusbar.StatusBarMobileView", lpparam.classLoader);
      XposedBridge.log("CustomSignalXposed: Modern=" + modernCls + " | Legacy=" + legacyCls);
    } catch (Throwable t) {
      XposedBridge.log(t);
    }
  }
}
