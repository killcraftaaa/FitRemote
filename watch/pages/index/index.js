import { P2pClient, Message, Builder } from '../../util/wearengine';
import { PHONE_FINGERPRINT } from '../../util/config';
let link;
export default {
 data: { status:'Connect phone', screen:'media', count:0, seconds:0, running:false },
 onInit(){
  if(!/^[0-9a-fA-F]{64}$/.test(PHONE_FINGERPRINT)){this.status='Set phone fingerprint';return;}
  link=new P2pClient();
  this.setupTimer=setTimeout(()=>{
   link.setPeerPkgName('dev.fitremote.phone');link.setPeerFingerPrint(PHONE_FINGERPRINT);
   link.registerReceiver({onSuccess:()=>{this.status='Ready';this.send('status');},onFailure:()=>{this.status='Receiver failed';},onReceiveMessage:(message)=>{this.status=message.getDescription();}});
  },800);
 },
 onDestroy(){if(this.setupTimer)clearTimeout(this.setupTimer);if(this.tick)clearInterval(this.tick);if(link)link.unregisterReceiver({onSuccess:()=>{},onFailure:()=>{}});link=null;},
 send(cmd){if(!link){this.status='Not configured';return;}const b=new Builder();b.setDescription(cmd);const m=new Message();m.builder=b;link.send(m,{onSuccess:()=>{},onFailure:()=>{this.status='Send failed';},onSendResult:r=>{if(Number(r.code)!==207)this.status='Link result '+r.code;}});},
 toggle(){this.send('toggle');},prev(){this.send('prev');},next(){this.send('next');},up(){this.send('vol_up');},down(){this.send('vol_down');},mute(){this.send('mute');},forward(){this.send('forward');},back(){this.send('back');},refresh(){this.send('status');},spotify(){this.send('target_spotify');},youtube(){this.send('target_youtube');},ytmusic(){this.send('target_ytmusic');},auto(){this.send('target_auto');},battery(){this.send('battery');},
 media(){this.screen='media';},tools(){this.screen='tools';},players(){this.screen='players';},plus(){this.count++;},minus(){if(this.count>0)this.count--;},resetCount(){this.count=0;},
 startStop(){if(this.running){clearInterval(this.tick);this.running=false;return;}this.running=true;this.started=Date.now()-this.seconds*1000;this.tick=setInterval(()=>{this.seconds=Math.floor((Date.now()-this.started)/1000);},250);},resetTimer(){clearInterval(this.tick);this.running=false;this.seconds=0;}
}
