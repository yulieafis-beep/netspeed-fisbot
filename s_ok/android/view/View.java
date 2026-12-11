package android.view;
import android.content.Context;
public class View {
  public interface OnClickListener { void onClick(View v); }
  public Context getContext() { return null; }
  public void setOnClickListener(OnClickListener l) {}
  public void setPadding(int l, int t, int r, int b) {}
  public void setBackgroundColor(int c) {}
  public void setTag(Object t) {} public Object getTag() { return null; }
}
