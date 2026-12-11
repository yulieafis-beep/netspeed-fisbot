package android.view;
public class View {
  public interface OnClickListener { void onClick(View v); }
  public void setOnClickListener(OnClickListener l) {}
  public void setPadding(int l, int t, int r, int b) {}
  public void setBackgroundColor(int c) {}
  public void setTag(Object t) {} public Object getTag() { return null; }
}
