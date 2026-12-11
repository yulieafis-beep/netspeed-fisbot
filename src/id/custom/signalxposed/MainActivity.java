package id.custom.signalxposed;
import android.app.Activity; import android.content.Context; import android.content.SharedPreferences;
import android.graphics.Color; import android.os.Bundle; import android.view.View;
import android.widget.*;
public class MainActivity extends Activity {
  protected void onCreate(Bundle b) {
    super.onCreate(b);
    LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(60,80,60,60); l.setBackgroundColor(Color.parseColor("#121212"));
    TextView t = new TextView(this); t.setText("Pilih Ikon Sinyal (5G - 10G)"); t.setTextSize(20); t.setTextColor(Color.WHITE); t.setPadding(0,0,0,40); l.addView(t);
    SharedPreferences p;
    try { p = getSharedPreferences("config", Context.MODE_WORLD_READABLE); } catch (Exception e) { p = getSharedPreferences("config", Context.MODE_PRIVATE); }
    final SharedPreferences fp = p; String cur = fp.getString("label", "10G");
    final RadioGroup g = new RadioGroup(this);
    String[] opts = {"5G","6G","7G","8G","9G","10G"};
    for (int i=0; i<opts.length; i++) {
      RadioButton rb = new RadioButton(this); rb.setText(opts[i]); rb.setTextSize(18); rb.setTextColor(Color.WHITE); rb.setPadding(20,25,20,25); rb.setTag(opts[i]);
      if (opts[i].equals(cur)) rb.setChecked(true); g.addView(rb);
    }
    l.addView(g);
    Button btn = new Button(this); btn.setText("Simpan & Restart SystemUI");
    btn.setOnClickListener(new View.OnClickListener() {
      public void onClick(View v) {
        int id = g.getCheckedRadioButtonId();
        if (id != -1) {
          RadioButton s = findViewById(id); String val = s.getTag().toString();
          fp.edit().putString("label", val).commit();
          Toast.makeText(MainActivity.this, "Disimpan: " + val, Toast.LENGTH_SHORT).show();
          try { Runtime.getRuntime().exec(new String[]{"su", "-c", "killall com.android.systemui"}); } catch (Exception ignored) {}
        }
      }
    });
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.topMargin = 50;
    l.addView(btn, lp); setContentView(l);
  }
}
