package com.xz.manzou;
import android.app.*;import android.content.*;import android.os.*;
/** 前台服务：锁屏后让声音继续，并在通知栏放三个按钮。 */
public class Keep extends Service {
  static final String CH="play";
  public IBinder onBind(Intent i){return null;}
  static void show(Context c){Intent i=new Intent(c,Keep.class);
    try{if(Build.VERSION.SDK_INT>=26)Context.class.getMethod("startForegroundService",Intent.class).invoke(c,i);else c.startService(i);}catch(Exception e){android.util.Log.w("manzou",e);}}
  private PendingIntent pi(String cmd,int n){return PendingIntent.getService(this,n,new Intent(this,Keep.class).setAction(cmd),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
  @SuppressWarnings("deprecation")
  public int onStartCommand(Intent in,int f,int id){
    Main m=Main.me;
    if(in!=null&&in.getAction()!=null&&m!=null)m.cmd(in.getAction());
    Notification.Builder b=null;
    if(Build.VERSION.SDK_INT>=26)try{
      Class<?> k=Class.forName("android.app.NotificationChannel");
      Object ch=k.getConstructor(String.class,CharSequence.class,int.class).newInstance(CH,"正在播放",2);
      NotificationManager.class.getMethod("createNotificationChannel",k).invoke(getSystemService(NOTIFICATION_SERVICE),ch);
      b=Notification.Builder.class.getConstructor(Context.class,String.class).newInstance(this,CH);
    }catch(Exception e){android.util.Log.w("manzou",e);}
    if(b==null)b=new Notification.Builder(this);
    boolean on=m!=null&&m.want;
    PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,Main.class).setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE);
    Notification.MediaStyle ms=new Notification.MediaStyle().setShowActionsInCompactView(0,1,2);
    if(m!=null&&m.session!=null)ms.setMediaSession(m.session.getSessionToken());
    b.setSmallIcon(android.R.drawable.ic_media_play).setContentTitle(m==null?"漫走":m.title).setContentText(m==null?"":m.artist)
     .setContentIntent(open).setOngoing(on).setVisibility(Notification.VISIBILITY_PUBLIC).setStyle(ms)
     .addAction(android.R.drawable.btn_star,"喜欢",pi("like",1))
     .addAction(on?android.R.drawable.ic_media_pause:android.R.drawable.ic_media_play,on?"暂停":"继续",pi("toggle",2))
     .addAction(android.R.drawable.ic_media_next,"下一首",pi("next",3));
    startForeground(7,b.build());
    if(m==null){stopForeground(true);stopSelf();}
    return START_NOT_STICKY;}
  public void onTaskRemoved(Intent i){stopForeground(true);stopSelf();}
}
