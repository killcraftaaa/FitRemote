package dev.fitremote.phone;
import android.service.notification.NotificationListenerService;
public final class MediaAccess extends NotificationListenerService {
 @Override public void onListenerConnected(){ super.onListenerConnected(); WearLink.restore(this); }
 @Override public void onListenerDisconnected(){ WearLink.stop(); super.onListenerDisconnected(); }
}