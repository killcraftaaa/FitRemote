package dev.fitremote.youtube;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.app.KeyguardManager;
import android.content.*;
import android.graphics.Path;
import android.graphics.Rect;
import android.media.MediaMetadata;
import android.media.session.*;
import android.os.*;
import android.view.KeyEvent;
import android.view.accessibility.*;
import java.util.*;
public final class RemoteAccess extends AccessibilityService {
 public static final String YT="com.google.android.youtube";
 static RemoteAccess instance;
 boolean armed=false, shorts=true; String report="Remote stopped"; long last=0; int count=0; MediaSession proxy; Handler h=new Handler(Looper.getMainLooper());
 final Runnable poll=new Runnable(){public void run(){sync();h.postDelayed(this,700);}};
 @Override public void onServiceConnected(){super.onServiceConnected();instance=this;proxy=new MediaSession(this,"FitRemoteYouTube");proxy.setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS|MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS);proxy.setCallback(new MediaSession.Callback(){
 @Override public void onSkipToNext(){command("next");}
 @Override public void onSkipToPrevious(){command("prev");}
 @Override public void onPlay(){command("play");}
 @Override public void onPause(){command("pause");}
 @Override public void onFastForward(){command("forward");}
 @Override public void onRewind(){command("back");}
 @Override public boolean onMediaButtonEvent(Intent i){KeyEvent e=i.getParcelableExtra(Intent.EXTRA_KEY_EVENT);if(e==null)return false;if(e.getAction()!=KeyEvent.ACTION_DOWN||e.getRepeatCount()!=0)return true;switch(e.getKeyCode()){case KeyEvent.KEYCODE_MEDIA_NEXT:command("next");break;case KeyEvent.KEYCODE_MEDIA_PREVIOUS:command("prev");break;case KeyEvent.KEYCODE_MEDIA_PLAY:command("play");break;case KeyEvent.KEYCODE_MEDIA_PAUSE:command("pause");break;case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:command("toggle");break;case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD:command("forward");break;case KeyEvent.KEYCODE_MEDIA_REWIND:command("back");break;default:return false;}return true;}
 },h);h.post(poll);}
 void arm(boolean s){shorts=s;armed=true;count=0;report="Armed: "+(s?"Shorts":"Videos")+"; open YouTube";sync();}
 void disarm(){armed=false;if(proxy!=null)proxy.setActive(false);report="Remote stopped";}
 void testLater(){final boolean mode=shorts;h.postDelayed(()->{if(armed&&shorts==mode)command("next");},5000);}
 AccessibilityNodeInfo youtubeRoot(){if(!armed||getSystemService(KeyguardManager.class).isKeyguardLocked())return null;AccessibilityNodeInfo root=getRootInActiveWindow();return root!=null&&YT.contentEquals(root.getPackageName()==null?"":root.getPackageName())?root:null;}
 MediaController actual(){try{for(MediaController c:getSystemService(MediaSessionManager.class).getActiveSessions(new ComponentName(this,MediaAccess.class)))if(YT.equals(c.getPackageName()))return c;}catch(SecurityException ignored){}return null;}
 void sync(){if(proxy==null)return;boolean active=youtubeRoot()!=null;if(!active){if(proxy.isActive())proxy.setActive(false);return;}MediaController c=actual();PlaybackState real=c==null?null:c.getPlaybackState();int state=real!=null&&real.getState()==PlaybackState.STATE_PAUSED?PlaybackState.STATE_PAUSED:PlaybackState.STATE_PLAYING;long actions=PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_SKIP_TO_NEXT|PlaybackState.ACTION_SKIP_TO_PREVIOUS|PlaybackState.ACTION_FAST_FORWARD|PlaybackState.ACTION_REWIND;
 if(!proxy.isActive()){proxy.setMetadata(new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,shorts?"YouTube Shorts Remote":"YouTube Video Remote").putString(MediaMetadata.METADATA_KEY_ARTIST,"Fit Remote").build());proxy.setActive(true);}
 proxy.setPlaybackState(new PlaybackState.Builder().setActions(actions).setState(state,PlaybackState.PLAYBACK_POSITION_UNKNOWN,state==PlaybackState.STATE_PLAYING?1:0).build());}
 void command(String cmd){AccessibilityNodeInfo root=youtubeRoot();if(root==null){report="Ignored: YouTube not in foreground or remote stopped";return;}long now=SystemClock.elapsedRealtime();if(now-last<300)return;last=now;count++;boolean ok=false;
 if(shorts&&(cmd.equals("next")||cmd.equals("prev"))){Rect b=new Rect();root.getBoundsInScreen(b);if(b.width()>100&&b.height()>200){float x=b.left+b.width()*.46f,y1=b.top+b.height()*(cmd.equals("next")?.76f:.25f),y2=b.top+b.height()*(cmd.equals("next")?.25f:.76f);Path p=new Path();p.moveTo(x,y1);p.lineTo(x,y2);ok=dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p,0,220)).build(),new GestureResultCallback(){@Override public void onCancelled(GestureDescription g){report="Swipe cancelled";}},h);}}
 else{MediaController c=actual();PlaybackState s=c==null?null:c.getPlaybackState();long a=s==null?0:s.getActions();
 if(c!=null&&s!=null){MediaController.TransportControls t=c.getTransportControls();switch(cmd){case "next":if((a&PlaybackState.ACTION_SKIP_TO_NEXT)!=0){t.skipToNext();ok=true;}break;case "prev":if((a&PlaybackState.ACTION_SKIP_TO_PREVIOUS)!=0){t.skipToPrevious();ok=true;}break;case "toggle":case "play":case "pause":boolean pause=cmd.equals("pause")||(cmd.equals("toggle")&&s.getState()==PlaybackState.STATE_PLAYING);if(pause&&(a&PlaybackState.ACTION_PAUSE)!=0){t.pause();ok=true;}else if(!pause&&(a&PlaybackState.ACTION_PLAY)!=0){t.play();ok=true;}else if((a&PlaybackState.ACTION_PLAY_PAUSE)!=0&&cmd.equals("toggle")){c.dispatchMediaButtonEvent(new KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));c.dispatchMediaButtonEvent(new KeyEvent(KeyEvent.ACTION_UP,KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));ok=true;}break;case "forward":case "back":if((a&PlaybackState.ACTION_SEEK_TO)!=0&&s.getPosition()>=0){long pos=s.getPosition();if(s.getState()==PlaybackState.STATE_PLAYING&&s.getLastPositionUpdateTime()>0)pos+=(long)((now-s.getLastPositionUpdateTime())*s.getPlaybackSpeed());pos=Math.max(0,pos+(cmd.equals("forward")?10000:-10000));MediaMetadata m=c.getMetadata();if(m!=null&&m.getLong(MediaMetadata.METADATA_KEY_DURATION)>0)pos=Math.min(pos,m.getLong(MediaMetadata.METADATA_KEY_DURATION));t.seekTo(pos);ok=true;}break;}}
 if(!ok){String[] labels=cmd.equals("next")?new String[]{"next video","next"}:cmd.equals("prev")?new String[]{"previous video","previous"}:cmd.equals("pause")?new String[]{"pause video","pause"}:cmd.equals("play")?new String[]{"play video","play"}:cmd.equals("toggle")?new String[]{"pause video","pause","play video","play"}:new String[0];ok=click(root,labels,0);}}
 report="#"+count+" "+cmd+": "+(ok?"sent":"not exposed by YouTube");sync();
 }
 boolean click(AccessibilityNodeInfo node,String[] labels,int depth){if(node==null||depth>35||labels.length==0)return false;CharSequence desc=node.getContentDescription();String d=desc==null?"":desc.toString().trim().toLowerCase(Locale.ROOT);for(String label:labels)if(label.equals(d)&&node.isVisibleToUser()){if(node.isClickable()&&node.performAction(AccessibilityNodeInfo.ACTION_CLICK))return true;AccessibilityNodeInfo p=node.getParent();if(p!=null&&p.isClickable()&&p.performAction(AccessibilityNodeInfo.ACTION_CLICK))return true;}for(int i=0;i<node.getChildCount();i++)if(click(node.getChild(i),labels,depth+1))return true;return false;}
 @Override public void onAccessibilityEvent(AccessibilityEvent event){sync();}
 @Override public void onInterrupt(){disarm();}
 @Override public void onDestroy(){disarm();h.removeCallbacksAndMessages(null);if(proxy!=null)proxy.release();instance=null;super.onDestroy();}
}
