package android.content;
public interface SharedPreferences {
  interface Editor { Editor putString(String k, String v); boolean commit(); }
  String getString(String k, String d); Editor edit();
}
