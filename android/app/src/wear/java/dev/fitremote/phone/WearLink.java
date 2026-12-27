package dev.fitremote.phone;
import android.content.*;
import android.os.Handler;
import android.os.Looper;
import com.huawei.wearengine.HiWear;
import com.huawei.wearengine.auth.*;
import com.huawei.wearengine.device.Device;
import com.huawei.wearengine.p2p.*;
import java.nio.charset.StandardCharsets;
final class WearLink {
 static final boolean AVAILABLE=true;
 static final String PEER="dev.fitremote.watch";
 static final Handler MAIN=new Handler(Looper.getMainLooper());
 static P2pClient client; static Receiver receiver; static int generation=0; static volatile String state="Not connected";
 static int authRun=0;
 static String error(Exception e){
  String code="";
  try{Object n=e.getClass().getMethod("getStatusCode").invoke(e);code=" code "+n;}catch(Exception ignored){}
  return e.getClass().getSimpleName()+code+": "+String.valueOf(e.getMessage());
 }
 static void failAuth(int run,String message){MAIN.post(()->{if(run==authRun){authRun++;state=message;}});}
 static void proceedAuth(int run,Context c){MAIN.post(()->{if(run==authRun){authRun++;connect(c.getApplicationContext());}});}
 static void authorize(Context c,String fp){
  c.getSharedPreferences("link",0).edit().putString("fp",fp).apply();
  stop(); int run=++authRun;
  state="Checking Huawei permissions...";
  MAIN.postDelayed(()->{if(run==authRun){authRun++;state="Huawei authorization timed out. Check HMS Core and Huawei Health background pop-up permission."; }},25000);
  try {
   AuthClient auth=HiWear.getAuthClient(c);
   auth.checkPermission(Permission.DEVICE_MANAGER).addOnSuccessListener(granted->MAIN.post(()->{
    if(run!=authRun)return;
    if(Boolean.TRUE.equals(granted)){proceedAuth(run,c);return;}
    state="Requesting Huawei authorization...";
    try{
     auth.requestPermission(new AuthCallback(){
      public void onOk(Permission[] p){proceedAuth(run,c);}
      public void onCancel(){failAuth(run,"Authorization cancelled");}
     },Permission.DEVICE_MANAGER).addOnSuccessListener(v->MAIN.post(()->{if(run==authRun)state="Request accepted; waiting for Huawei approval...";})).addOnFailureListener(e->failAuth(run,"Authorization failed: "+error(e)));
    }catch(Exception e){failAuth(run,"Authorization failed: "+error(e));}
   })).addOnFailureListener(e->failAuth(run,"Permission check failed: "+error(e)));
  }catch(Exception e){failAuth(run,"Authorization failed: "+error(e));}
 }
 static void restore(Context c){MAIN.post(()->connect(c.getApplicationContext()));}
 static void connect(Context c){
  String fp=c.getSharedPreferences("link",0).getString("fp","").trim().replace(":",""); stop(); int run=generation;state="Finding watch"; MAIN.postDelayed(()->{if(run==generation&&state.equals("Finding watch"))state="Watch discovery timed out";},20000);
  try{HiWear.getDeviceClient(c).getBondedDevices().addOnSuccessListener(list->{MAIN.post(()->{if(run!=generation)return;Device chosen=null;StringBuilder found=new StringBuilder();for(Device d:list){found.append(d.getName()).append(d.isConnected()?" (connected); ":" (offline); ");if(d.isConnected()&&d.getName()!=null&&d.getName().toLowerCase(java.util.Locale.ROOT).contains("fit 4"))chosen=d;}if(chosen==null){state="No connected Fit 4. Paired: "+found;return;}if(!fp.matches("[0-9a-fA-F]{64}")){state="Found "+chosen.getName()+"; watch app certificate needed";return;}register(c,chosen,fp,run);});}).addOnFailureListener(e->{if(run==generation)state="Discovery: "+error(e);});}catch(Exception e){state="Discovery: "+error(e);}
 }
 static void register(Context c,Device d,String fp,int run){
  try{client=HiWear.getP2pClient(c);client.setPeerPkgName(PEER);client.setPeerFingerPrint(fp);receiver=new Receiver(){public void onReceiveMessage(Message m){if(m==null||m.getData()==null)return;byte[] raw=m.getData();if(raw.length>96)return;String cmd=new String(raw,StandardCharsets.UTF_8);MAIN.post(()->{if(run!=generation)return;String reply;try{reply=Media.command(c,cmd);}catch(Exception e){reply="Control failed";}send(d,reply);if(!cmd.equals("status")&&!cmd.equals("battery"))MAIN.postDelayed(()->{if(run==generation)send(d,Media.status(c));},400);});}};
  client.registerReceiver(d,receiver).addOnSuccessListener(v->{if(run==generation)state="Receiver ready: "+d.getName();}).addOnFailureListener(e->{if(run==generation)state="Register: "+e.getMessage();});}catch(Exception e){state="Register: "+e.getMessage();}
 }
 static void send(Device d,String text){try{if(text.length()>220)text=text.substring(0,220);Message.Builder b=new Message.Builder();b.setPayload(text.getBytes(StandardCharsets.UTF_8));client.send(d,b.build(),new SendCallback(){public void onSendProgress(long p){}public void onSendResult(int code){if(code!=207)state="Send result "+code;}}).addOnFailureListener(e->state="Send: "+e.getMessage());}catch(Exception e){state="Send: "+e.getMessage();}}
 static void stop(){generation++;if(client!=null&&receiver!=null)try{client.unregisterReceiver(receiver);}catch(Exception ignored){}receiver=null;client=null;state="Not connected";}
}