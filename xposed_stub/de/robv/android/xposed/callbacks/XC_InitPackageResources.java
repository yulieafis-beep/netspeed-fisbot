package de.robv.android.xposed.callbacks;
import android.content.res.XResources;
public class XC_InitPackageResources {
    public static class InitPackageResourcesParam {
        public String packageName;
        public XResources res;
    }
}
