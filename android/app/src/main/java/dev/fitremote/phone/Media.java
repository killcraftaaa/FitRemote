package dev.fitremote.phone;
import android.content.*;
import android.media.*;
import android.media.session.*;
import android.os.BatteryManager;
import java.util.*;
final class Media {
 static final String[] PKGS={"com.spotify.music","com.google.android.youtube","com.google.android.apps.youtube.music"};
 static String target="auto";
 static MediaController select(Context c){
  MediaSessionManager m=c.getSystemService(MediaSessionManager.class);
  try { List<MediaController> list=m.getActiveSessions(new ComponentName(c,MediaAccess.class)); MediaController first=null;
   for(MediaController x:list){ if(!Arrays.asList(PKGS).contains(x.getPackageName()))continue;
    if(!target.equals("auto")){if(x.getPackageName().equals(target))return x; continue;}
    if(first==null)first=x; PlaybackState s=x.getPlaybackState(); if(s!=null&&s.getState()==PlaybackState.STATE_PLAYING)return x;
   } return first;
  } catch(SecurityException e){return null;}
 }
 static String command(Context c,String cmd){
  AudioManager a=c.getSystemService(AudioManager.class);
  if(cmd.equals("vol_up")||cmd.equals("vol_down")||cmd.equals("mute")){a.adjustStreamVolume(AudioManager.STREAM_MUSIC,cmd.equals("vol_up")?AudioManager.ADJUST_RAISE:cmd.equals("vol_down")?AudioManager.ADJUST_LOWER:AudioManager.ADJUST_TOGGLE_MUTE,0);return status(c);}
  if(cmd.equals("battery"))return "Phone battery: "+c.getSystemService(BatteryManager.class).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)+"%";
  if(cmd.startsWith("target_")){switch(cmd){case "target_auto":target="auto";break;case "target_spotify":target=PKGS[0];break;case "target_youtube":target=PKGS[1];break;case "target_ytmusic":target=PKGS[2];break;default:return "Unknown target";}return status(c);}
  if(cmd.equals("status"))return status(c);
  MediaController x=select(c); if(x==null)return "No matching media session. Open player and allow media access.";
  PlaybackState s=x.getPlaybackState(); if(s==null)return "Player has no playback state";
  MediaController.TransportControls t=x.getTransportControls(); long actions=s.getActions();
  switch(cmd){
   case "toggle": boolean playing=s.getState()==PlaybackState.STATE_PLAYING; long needed=playing?PlaybackState.ACTION_PAUSE:PlaybackState.ACTION_PLAY; if((actions&needed)!=0){if(playing)t.pause();else t.play();}else if((actions&PlaybackState.ACTION_PLAY_PAUSE)!=0){x.dispatchMediaButtonEvent(new android.view.KeyEvent(0,85));x.dispatchMediaButtonEvent(new android.view.KeyEvent(1,85));}else return "Play/pause unavailable";break;
   case "next":if((actions&PlaybackState.ACTION_SKIP_TO_NEXT)==0)return "Next unavailable";t.skipToNext();break;
   case "prev":if((actions&PlaybackState.ACTION_SKIP_TO_PREVIOUS)==0)return "Previous unavailable";t.skipToPrevious();break;
   case "forward":case "back":if((actions&PlaybackState.ACTION_SEEK_TO)==0||s.getPosition()<0)return "Seeking unavailable";long pos=s.getPosition();if(s.getState()==PlaybackState.STATE_PLAYING&&s.getLastPositionUpdateTime()>0)pos+=(long)((android.os.SystemClock.elapsedRealtime()-s.getLastPositionUpdateTime())*s.getPlaybackSpeed());pos=Math.max(0,pos+(cmd.equals("forward")?10000:-10000));MediaMetadata md=x.getMetadata();if(md!=null&&md.getLong(MediaMetadata.METADATA_KEY_DURATION)>0)pos=Math.min(pos,md.getLong(MediaMetadata.METADATA_KEY_DURATION));t.seekTo(pos);break;
   default:return "Unknown command";
  } return "Command sent";
 }
 static String status(Context c){ MediaController x=select(c); AudioManager a=c.getSystemService(AudioManager.class);String vol=" | Vol "+a.getStreamVolume(AudioManager.STREAM_MUSIC)+"/"+a.getStreamMaxVolume(AudioManager.STREAM_MUSIC);if(x==null)return "No active player"+vol; MediaMetadata m=x.getMetadata();String title=m==null?null:m.getString(MediaMetadata.METADATA_KEY_TITLE);String artist=m==null?null:m.getString(MediaMetadata.METADATA_KEY_ARTIST);String app=x.getPackageName().equals(PKGS[0])?"Spotify":x.getPackageName().equals(PKGS[1])?"YouTube":"YT Music";return app+": "+(title==null?"Unknown title":title)+(artist==null?"":" - "+artist)+vol; }
}