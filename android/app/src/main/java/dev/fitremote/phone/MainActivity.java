package dev.fitremote.phone;
import android.app.*;import android.os.*;import android.content.*;import android.provider.Settings;import android.widget.*;
public final class MainActivity extends Activity {
 LinearLayout root; TextView status; Handler h=new Handler(Looper.getMainLooper()); EditText fp;
 final Runnable refresh=new Runnable(){public void run(){status.setText(WearLink.state+"\n"+Media.status(MainActivity.this));h.postDelayed(this,1000);}};
 void button(String label,Runnable action){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setOnClickListener(v->action.run());root.addView(b);}
 void command(String label,String cmd){button(label,()->Toast.makeText(this,Media.command(this,cmd),Toast.LENGTH_SHORT).show());}
 @Override public void onCreate(Bundle b){super.onCreate(b);ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(32,64,32,32);sc.setClipToPadding(false);sc.addView(root);setContentView(sc);TextView title=new TextView(this);title.setText("Fit Remote");title.setTextSize(30);root.addView(title);status=new TextView(this);root.addView(status);button("Enable Android media access",()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
 if(WearLink.AVAILABLE){fp=new EditText(this);fp.setHint("Watch app certificate fingerprint");fp.setText(getSharedPreferences("link",0).getString("fp",""));root.addView(fp);button("Authorize and connect watch",()->WearLink.authorize(this,fp.getText().toString().trim()));button("Reconnect",()->WearLink.restore(this));}
 command("Play / pause","toggle");command("Previous","prev");command("Next","next");command("Volume +","vol_up");command("Volume -","vol_down");command("Mute / unmute","mute");command("Seek +10 seconds","forward");command("Seek -10 seconds","back");command("Auto player","target_auto");command("Spotify","target_spotify");command("YouTube","target_youtube");command("YouTube Music","target_ytmusic");command("Phone battery","battery");if(WearLink.AVAILABLE)button("Disconnect watch",WearLink::stop);}
 @Override protected void onResume(){super.onResume();h.post(refresh);}
 @Override protected void onPause(){h.removeCallbacks(refresh);super.onPause();}
}