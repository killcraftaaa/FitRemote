package dev.fitremote.youtube;
import android.app.Activity;import android.os.*;import android.content.*;import android.provider.Settings;import android.widget.*;import android.net.Uri;
public final class MainActivity extends Activity {
 LinearLayout root; TextView status; Handler h=new Handler(Looper.getMainLooper());
 void button(String name,Runnable r){Button b=new Button(this);b.setText(name);b.setAllCaps(false);b.setOnClickListener(v->r.run());root.addView(b);}
 void line(String t){TextView v=new TextView(this);v.setText(t);v.setTextSize(16);root.addView(v);}
 void launch(boolean shorts){Intent i=shorts?new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.youtube.com/shorts/")):getPackageManager().getLaunchIntentForPackage(RemoteAccess.YT);if(i!=null){i.setPackage(RemoteAccess.YT);try{startActivity(i);}catch(Exception e){Toast.makeText(this,"Open YouTube manually",Toast.LENGTH_SHORT).show();}}}
 void arm(boolean shorts){if(RemoteAccess.instance==null){Toast.makeText(this,"Enable accessibility first",Toast.LENGTH_LONG).show();return;}RemoteAccess.instance.arm(shorts);launch(shorts);}
 @Override public void onCreate(Bundle b){super.onCreate(b);ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(32,64,32,32);sc.setClipToPadding(false);sc.addView(root);setContentView(sc);TextView title=new TextView(this);title.setText("YouTube Remote");title.setTextSize(30);root.addView(title);
 line("For Huawei Watch Fit 4 Pro + Gadgetbridge. Watch Next / Previous control YouTube while the remote is armed and YouTube is open. No Huawei account or new pairing.");
 status=new TextView(this);root.addView(status);
 button("1. Enable accessibility",()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
 button("2. Enable media access",()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
 button("3. Start Shorts remote",()->arm(true));
 button("Start regular video remote",()->arm(false));
 button("Stop remote",()->{if(RemoteAccess.instance!=null)RemoteAccess.instance.disarm();});
 button("Test next in 5 seconds",()->{if(RemoteAccess.instance==null||!RemoteAccess.instance.armed){Toast.makeText(this,"Arm a mode first",Toast.LENGTH_SHORT).show();return;}RemoteAccess r=RemoteAccess.instance;r.testLater();launch(r.shorts);});
 line("Shorts: next = swipe up; previous = swipe down. Videos: next / previous, play / pause and seek when YouTube exposes the controls. The test button verifies phone gestures independently of your watch.");
 line("If Android blocks accessibility for a sideloaded app, open Settings > Apps > Fit Remote YouTube > menu > Allow restricted settings, if shown. Only enable access if you trust this app. No internet permission.");
 }
 final Runnable refresh=new Runnable(){public void run(){status.setText(RemoteAccess.instance==null?"Accessibility is off":RemoteAccess.instance.report);h.postDelayed(this,500);}};
 @Override public void onResume(){super.onResume();h.post(refresh);}
 @Override public void onPause(){h.removeCallbacks(refresh);super.onPause();}
}