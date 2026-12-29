package com.xz.manzou;
import android.app.Activity;import android.content.*;import android.graphics.*;import android.media.*;import android.media.session.*;
import android.net.*;import android.net.wifi.WifiManager;import android.os.*;import android.view.*;import android.webkit.*;import android.widget.*;
import org.json.*;
public class Main extends Activity {
  static Main me;
  volatile boolean want=false; String title="漫走",artist=""; MediaSession session;
  private Web ui,player,search;
  /** 提前缓冲好的歌，切歌时直接换上来。 */
  static class Slot{Web w;String bv="";long at;int sec;boolean ready;}
  private final Slot[] slots={new Slot(),new Slot(),new Slot(),new Slot(),new Slot()};private volatile int ahead=2;private String page="";private int pageSec=0;private String[] plan={};private int[] from={};private double playAt=0,lastT=-1;
  private FrameLayout col,card;  private int cardH; private FrameLayout root; private Button close;
  private final Handler h=new Handler(Looper.getMainLooper());
  private String bv=""; private boolean started=false;volatile boolean front=true; private int searchId=0;  private volatile int inset=28; private long searchAt=0,pushes=0,pushAt=0;
  private MediaPlayer mp; private boolean ready=false,done=false,bad=false,resume=false; private volatile boolean local=false; private volatile String boot="";
  private PowerManager.WakeLock wl; private WifiManager.WifiLock wifi; private AudioManager am;

  /** 锁屏时不告诉网页“看不见了”，声音才不会停。 */
  static class Web extends WebView{boolean keep=true;Web(Context c){super(c);}
    protected void onWindowVisibilityChanged(int v){super.onWindowVisibilityChanged(keep?View.VISIBLE:v);}}

  static final String PROBE="(function(w){var o={b:location.search,v:0};var v=document.querySelector('video')||document.querySelector('bwp-video');"
    +"if(!v)return JSON.stringify(o);try{if(v.muted)v.muted=false;if(v.volume<1)v.volume=1;}catch(e){}"
    +"if(w===1&&v.paused&&!v.ended){var p=v.play();if(p&&p.catch)p.catch(function(){});}if(w===2&&!v.paused)v.pause();"
    +"o.v=1;o.t=v.currentTime||0;o.d=isFinite(v.duration)?v.duration:0;o.p=!!v.paused;o.e=!!v.ended;return JSON.stringify(o);})";
  /** 备用播放器：静音加载，出画面就停在开头，等着被切上来。 */
  static final String PARK="(function(S){var v=document.querySelector('video')||document.querySelector('bwp-video');if(!v)return 0;v.muted=true;if(!v.paused&&v.readyState>=3&&v.currentTime>0){v.pause();v.currentTime=S;return 0;}if(!v.paused||v.seeking||v.readyState<3)return 0;if(Math.abs(v.currentTime-S)>0.3){v.currentTime=S;return 0;}return 1;})";
  static final String HUSH="(function(){var v=document.querySelector('video')||document.querySelector('bwp-video');if(v){v.muted=true;v.pause();}})()";
  static final String SCRAPE="(function(){var m={},out=[];document.querySelectorAll('a[href*=\"/video/BV\"]').forEach(function(a){"
    +"var k=/BV[0-9A-Za-z]{10}/.exec(a.getAttribute('href'));if(!k)return;k=k[0];var o=m[k];if(!o){o=m[k]={bv:k,title:'',play:'',dur:'',c:''};out.push(o);}"
    +"var h=a.querySelector('h3');if(h)o.title=h.getAttribute('title')||h.textContent;"
    +"var g=a.querySelector('img');if(g&&!o.c){var c=g.getAttribute('src')||g.getAttribute('data-src')||'';if(c.indexOf('hdslb.com')>0)o.c=c.replace(/^(https?:)?\\/\\//,'https://');}"
    +"var w=document.createTreeWalker(a,4),n;while(n=w.nextNode()){var s=n.nodeValue.trim();if(/^\\d+:\\d\\d(:\\d\\d)?$/.test(s))o.dur=s;else if(!o.play&&/^[\\d.]+[万亿]?$/.test(s))o.play=s;}});"
    +"out=out.filter(function(o){return o.title&&o.dur;});return JSON.stringify(out.slice(0,40));})()";

  @SuppressWarnings("deprecation")
  private Web web(boolean desk){
    final Web w=new Web(this);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setMediaPlaybackRequiresUserGesture(false);
    s.setAllowFileAccess(!desk);s.setAllowContentAccess(false);s.setGeolocationEnabled(false);
    if(desk){s.setUserAgentString(s.getUserAgentString().replaceFirst("\\(Linux; Android[^)]*\\)","(X11; Linux x86_64)").replace("Version/4.0 ","").replace(" Mobile",""));
      s.setUseWideViewPort(true);s.setLoadWithOverviewMode(true);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);
      w.setWebViewClient(new WebViewClient(){
        public boolean shouldOverrideUrlLoading(WebView v,String u){Uri x=Uri.parse(u);String host=x.getHost();
          return !("https".equals(x.getScheme())&&host!=null&&(host.equals("bilibili.com")||host.endsWith(".bilibili.com")));}});
    }else w.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,String u){return true;}});
    w.setWebChromeClient(new WebChromeClient());return w;}

  protected void onCreate(Bundle b){
    super.onCreate(b);me=this;am=(AudioManager)getSystemService(AUDIO_SERVICE);setVolumeControlStream(AudioManager.STREAM_MUSIC);
    // 先出声，再搭界面：上次挑好的本地歌在这里立刻开始放
    try{String j=getSharedPreferences("s",0).getString("boot","");if(j.length()>0){JSONObject o=new JSONObject(j);boot=j;startLocal(o.getString("id"),o.getString("uri"),o.optString("t"),o.optString("a"),o.optInt("at",0));}}catch(Exception e){boot="";}
    final int bg=Color.rgb(16,26,31);final float dp=getResources().getDisplayMetrics().density;
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);getWindow().setStatusBarColor(Color.TRANSPARENT);getWindow().setNavigationBarColor(bg);
    android.app.ActivityManager.MemoryInfo mi=new android.app.ActivityManager.MemoryInfo();((android.app.ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mi);ahead=mi.totalMem>6500000000L?4:2;
    ui=web(false);ui.setBackgroundColor(bg);ui.setOverScrollMode(View.OVER_SCROLL_NEVER);ui.setVerticalScrollBarEnabled(false);
    ui.addJavascriptInterface(new Bridge(),"App");
    final int w=getResources().getDisplayMetrics().widthPixels,m=Math.round(20*dp);cardH=(w-2*m)*9/16;
    root=new FrameLayout(this);root.setBackgroundColor(bg);root.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    col=new FrameLayout(this);col.setBackgroundColor(bg);    card=new FrameLayout(this);card.setBackgroundColor(Color.BLACK);
    card.setOutlineProvider(new ViewOutlineProvider(){public void getOutline(View v,Outline o){o.setRoundRect(0,0,v.getWidth(),v.getHeight(),18*dp);}});card.setClipToOutline(true);
    final FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(w-2*m,cardH);cp.leftMargin=m;cp.topMargin=Math.round(84*dp)+(w-2*m-cardH)/2;col.addView(card,cp);col.addView(ui,new FrameLayout.LayoutParams(-1,-1));
    root.addView(col,new FrameLayout.LayoutParams(-1,-1));
    root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener(){public WindowInsets onApplyWindowInsets(View v,WindowInsets i){
      inset=Math.round(i.getSystemWindowInsetTop()/dp);cp.topMargin=Math.round((inset+56)*dp)+(cp.width-cardH)/2;card.setLayoutParams(cp);v.setPadding(0,0,0,i.getSystemWindowInsetBottom());
      ui.evaluateJavascript("window.inset&&inset("+inset+")",null);return i.consumeSystemWindowInsets();}});
    close=new Button(this);close.setText("回到漫走");close.setVisibility(View.GONE);
    root.addView(close,new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM));
    close.setOnClickListener(new View.OnClickListener(){public void onClick(View v){browse(false);}});
    setContentView(root);
    PowerManager pm=(PowerManager)getSystemService(POWER_SERVICE);wl=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"manzou:play");wl.setReferenceCounted(false);
    wifi=((WifiManager)getApplicationContext().getSystemService(WIFI_SERVICE)).createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF,"manzou");wifi.setReferenceCounted(false);
    session=new MediaSession(this,"manzou");session.setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS|MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS);
    session.setCallback(new MediaSession.Callback(){public void onPlay(){cmd("play");}public void onPause(){cmd("pause");}public void onSkipToNext(){cmd("next");}public void onSkipToPrevious(){cmd("prev");}});
    registerReceiver(noisy,new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY));
    ui.loadUrl("file:///android_asset/index.html");if(local)hold();h.postDelayed(tick,300);}

  // 网页播放器和搜索页很重，用到时才建，不拖慢打开
  private void needPlayer(){if(player==null){player=web(true);player.getSettings().setBlockNetworkImage(true);player.setBackgroundColor(Color.BLACK);card.addView(player,new FrameLayout.LayoutParams(-1,-1));}}
  private Slot slot(String id){for(Slot x:slots)if(id.length()>0&&id.equals(x.bv))return x;return null;}
  private boolean planned(String id){for(String x:plan)if(x.equals(id))return true;return false;}
  private int busy(){long n=SystemClock.elapsedRealtime();int c=0;for(Slot x:slots)if(x.bv.length()>0&&!x.ready&&n-x.at<12000)c++;return c;}
  private boolean loading(){return busy()>0;}
  /** 正在放的那首出声前，只备一首，免得抢网；出声后两首一起备。 */
  private void pump(){int max=started||bv.length()==0?2:1;
    for(int k=0;k<plan.length&&busy()<max;k++){String id=plan[k];if(id.equals(bv)||id.equals(page)||slot(id)!=null)continue;
      Slot x=null;for(Slot y:slots)if(y.w!=null&&(y.bv.length()==0||!planned(y.bv))){x=y;break;}
      if(x==null){int n=0;for(Slot y:slots)if(y.w!=null)n++;if(n>ahead)return;for(Slot y:slots)if(y.w==null){x=y;break;}}
      if(x==null)return;
      if(x.w==null){x.w=web(true);x.w.getSettings().setBlockNetworkImage(true);x.w.setBackgroundColor(Color.BLACK);card.addView(x.w,0,new FrameLayout.LayoutParams(-1,-1));}
      if(x.bv.length()>0)ui.evaluateJavascript("onGone('"+x.bv+"')",null);
      x.bv=id;x.sec=from[k];x.ready=false;x.at=SystemClock.elapsedRealtime();x.w.loadUrl(url(id,false,x.sec));}}
  /** 手机内存紧张时少备几首。 */
  public void onTrimMemory(int level){super.onTrimMemory(level);if(level!=15&&level!=80)return;ahead=2;int n=0;for(Slot x:slots)if(x.w!=null&&++n>3){if(x.bv.length()>0)ui.evaluateJavascript("onGone('"+x.bv+"')",null);x.bv="";x.ready=false;card.removeView(x.w);x.w.destroy();x.w=null;}}
  private void park(){for(final Slot x:slots)if(x.bv.length()>0&&!x.ready){final String id=x.bv;x.w.evaluateJavascript(PARK+"("+x.sec+")",new ValueCallback<String>(){public void onReceiveValue(String r){
      if("1".equals(r)&&id.equals(x.bv)&&!x.ready){x.ready=true;ui.evaluateJavascript("onReady('"+id+"')",null);pump();}}});}pump();}
  private void needSearch(){if(search==null){search=web(true);search.getSettings().setBlockNetworkImage(true);root.addView(search,0,new FrameLayout.LayoutParams(-1,-1));}}

  private final AudioManager.OnAudioFocusChangeListener focus=new AudioManager.OnAudioFocusChangeListener(){public void onAudioFocusChange(int f){
    if(!local||mp==null)return;
    if(f==AudioManager.AUDIOFOCUS_LOSS){resume=false;if(want)cmd("pause");}
    else if(f==AudioManager.AUDIOFOCUS_LOSS_TRANSIENT){if(want){resume=true;cmd("pause");}}
    else if(f==AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK)mp.setVolume(0.25f,0.25f);
    else if(f==AudioManager.AUDIOFOCUS_GAIN){mp.setVolume(1,1);if(resume){resume=false;cmd("play");}}}};
  @SuppressWarnings("deprecation") private boolean grab(){return am.requestAudioFocus(focus,AudioManager.STREAM_MUSIC,AudioManager.AUDIOFOCUS_GAIN)==AudioManager.AUDIOFOCUS_REQUEST_GRANTED;}
  @SuppressWarnings("deprecation") private void endLocal(){local=false;if(mp!=null){try{mp.release();}catch(Exception e){}mp=null;am.abandonAudioFocus(focus);}}
  @SuppressWarnings("deprecation") private void startLocal(String id,String uri,String t,String a,final int at){
    if(mp!=null)try{mp.release();}catch(Exception e){}
    bv=id;title=t;artist=a;want=true;started=false;ready=false;done=false;bad=false;resume=false;local=true;
    final MediaPlayer m=new MediaPlayer();mp=m;m.setAudioStreamType(AudioManager.STREAM_MUSIC);m.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);
    m.setOnPreparedListener(new MediaPlayer.OnPreparedListener(){public void onPrepared(MediaPlayer x){if(x!=mp)return;ready=true;if(at>0)x.seekTo(at*1000);if(want&&grab())x.start();}});
    m.setOnCompletionListener(new MediaPlayer.OnCompletionListener(){public void onCompletion(MediaPlayer x){if(x==mp&&ready&&!bad){done=true;h.removeCallbacks(tick);h.post(tick);}}});
    m.setOnErrorListener(new MediaPlayer.OnErrorListener(){public boolean onError(MediaPlayer x,int w,int e){if(x==mp){bad=true;h.removeCallbacks(tick);h.post(tick);}return true;}});
    try{m.setDataSource(this,Uri.parse(uri));m.prepareAsync();}catch(Exception e){bad=true;}}
  private String localState(){JSONObject o=new JSONObject();try{o.put("b","?"+bv).put("v",ready?1:0);if(bad)o.put("f",1);
    if(ready&&mp!=null)o.put("t",mp.getCurrentPosition()/1000.0).put("d",mp.getDuration()/1000.0).put("p",!mp.isPlaying()&&!done).put("e",done);}catch(Exception e){}return o.toString();}

  private void scan(){new Thread(new Runnable(){public void run(){JSONArray a=new JSONArray();
    try{android.database.Cursor c=getContentResolver().query(android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,new String[]{"_id","title","artist","duration","_data"},"duration>=60000",null,"title");
      if(c!=null){while(c.moveToNext()&&a.length()<3000){String p=c.getString(4);if(p==null)p="";if(p.matches("(?i).*(/recordings?/|/sounds/|/call|录音|/ringtones/).*"))continue;
        a.put(new JSONObject().put("id","L"+c.getLong(0)).put("uri",ContentUris.withAppendedId(android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,c.getLong(0)).toString()).put("t",c.getString(1)).put("a",c.getString(2)).put("d",c.getLong(3)/1000).put("p",p));}c.close();}}catch(Exception e){android.util.Log.w("manzou",e);}
    js("onLocal("+JSONObject.quote(a.toString())+",true)");}}).start();}
  private void js(final String s){h.post(new Runnable(){public void run(){if(me!=null)ui.evaluateJavascript(s,null);}});}
  public void onRequestPermissionsResult(int r,String[] p,int[] g){if(g.length>0&&g[0]==0)scan();else js("onLocal('[]',true,true)");}
  protected void onActivityResult(int r,int ok,final Intent d){if(r!=9||ok!=RESULT_OK||d==null)return;new Thread(new Runnable(){public void run(){JSONArray a=new JSONArray();
    int n=d.getClipData()!=null?d.getClipData().getItemCount():1;for(int i=0;i<n;i++)try{Uri u=d.getClipData()!=null?d.getClipData().getItemAt(i).getUri():d.getData();getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);
      MediaMetadataRetriever m=new MediaMetadataRetriever();m.setDataSource(Main.this,u);String t=m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE),s=m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST),l=m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);m.release();
      if(t==null||t.length()==0){android.database.Cursor c=getContentResolver().query(u,new String[]{"_display_name"},null,null,null);if(c!=null){if(c.moveToFirst())t=c.getString(0);c.close();}if(t!=null)t=t.replaceFirst("\\.[A-Za-z0-9]{2,5}$","");}
      a.put(new JSONObject().put("id","F"+Integer.toHexString(u.toString().hashCode())).put("uri",u.toString()).put("t",t).put("a",s).put("d",l==null?0:Long.parseLong(l)/1000).put("p",""));}catch(Exception e){android.util.Log.w("manzou",e);}
    js("onLocal("+JSONObject.quote(a.toString())+",false)");}}).start();}

  private static byte[] read(java.io.InputStream i,int max)throws Exception{java.io.ByteArrayOutputStream r=new java.io.ByteArrayOutputStream();byte[] b=new byte[16384];int k;try{while(r.size()<max&&(k=i.read(b))>0)r.write(b,0,k);}finally{i.close();}return r.toByteArray();}
  private java.io.File lrc(String key)throws Exception{java.io.File d=new java.io.File(getFilesDir(),"lrc");d.mkdirs();StringBuilder s=new StringBuilder();for(byte x:java.security.MessageDigest.getInstance("SHA-1").digest(key.getBytes("UTF-8")))s.append(String.format("%02x",x));return new java.io.File(d,s.toString());}
  /** 歌词来源依次是：存过的、同名 .lrc、文件内嵌、公开歌词库。 */
  private String lyric(String key,String a,String s,String uri,String path,boolean fresh){JSONArray r=new JSONArray();
    if(!fresh)try{java.io.File f=lrc(key);if(f.exists())return new String(read(new java.io.FileInputStream(f),400000),"UTF-8");}catch(Exception e){}
    if(path.lastIndexOf('.')>0)try{java.io.File f=new java.io.File(path.substring(0,path.lastIndexOf('.'))+".lrc");if(f.exists()){String t=Tags.text(read(new java.io.FileInputStream(f),400000));if(Tags.timed(t))r.put(new JSONObject().put("y",t).put("src","file"));}}catch(Exception e){}
    if(uri.length()>0)try{String t=Tags.lyric(read(getContentResolver().openInputStream(Uri.parse(uri)),4000000));if(t!=null)r.put(new JSONObject().put("y",t).put("src","tag"));}catch(Exception e){}
    if(r.length()==0||fresh)try{java.net.HttpURLConnection n=(java.net.HttpURLConnection)new java.net.URL("https://lrclib.net/api/search?track_name="+Uri.encode(s)+"&artist_name="+Uri.encode(a)).openConnection();
      n.setConnectTimeout(12000);n.setReadTimeout(20000);n.setRequestProperty("User-Agent","Manzou/4.0 (personal player)");
      if(n.getResponseCode()==200){JSONArray q=new JSONArray(new String(read(n.getInputStream(),6000000),"UTF-8"));for(int i=0;i<q.length()&&i<20;i++){JSONObject o=q.getJSONObject(i);if(!o.isNull("syncedLyrics"))r.put(new JSONObject().put("d",o.optDouble("duration",0)).put("y",o.getString("syncedLyrics")).put("src","net"));}}n.disconnect();}catch(Exception e){if(r.length()==0)return "ERR";}
    return r.toString();}

  private final BroadcastReceiver noisy=new BroadcastReceiver(){public void onReceive(Context c,Intent i){if(want)cmd("pause");}};

  void cmd(final String c){h.post(new Runnable(){public void run(){ui.evaluateJavascript("cmd('"+c+"')",null);}});}

  private final Runnable tick=new Runnable(){public void run(){
    if(local){String z=localState();if(ready&&mp!=null&&mp.isPlaying())started=true;ui.evaluateJavascript("window.onState&&onState("+JSONObject.quote(z)+")",null);}
    else if(bv.length()>0&&player!=null){
      // 还没开始放时要主动点播放；放起来以后，只有锁屏/后台被网页自己停掉才接着放。打电话、别的 App 出声时不抢。
      boolean force=want&&(!started||!front)&&am.getMode()==AudioManager.MODE_NORMAL;
      if(started&&force){long now=SystemClock.elapsedRealtime();if(now-pushAt>60000){pushAt=now;pushes=0;}if(am.isMusicActive()||pushes>=20)force=false;else pushes++;}
      int w=want?(force?1:0):2;
      player.evaluateJavascript(PROBE+"("+w+")",new ValueCallback<String>(){public void onReceiveValue(String r){
        if(r==null||r.equals("null"))return;
        try{JSONObject o=new JSONObject(new JSONTokener(r).nextValue().toString());
          double t=o.optDouble("t",0);if(o.optString("b").contains(bv)&&o.optInt("v")==1){if(!o.optBoolean("p")&&(t>playAt+0.5||lastT>=0&&t>lastT+0.02))started=true;lastT=t;}}catch(Exception e){return;}
        ui.evaluateJavascript("onState("+r+")",null);}});}
    park();
    h.postDelayed(this,bv.length()>0&&want&&!started?80:loading()?250:1000);}};

  private void poll(final int id){h.postDelayed(new Runnable(){public void run(){
    if(id!=searchId)return;
    search.evaluateJavascript(SCRAPE,new ValueCallback<String>(){public void onReceiveValue(String r){
      if(id!=searchId)return;String j="[]";try{j=new JSONTokener(r).nextValue().toString();}catch(Exception e){}
      int n=0;try{n=new JSONArray(j).length();}catch(Exception e){j="[]";}
      if(n>=3||SystemClock.elapsedRealtime()-searchAt>15000){searchId=0;ui.evaluateJavascript("onResults("+id+","+JSONObject.quote(j)+")",null);}
      else poll(id);}});}},250);}

  private void hold(){
    if(want){wl.acquire(3*3600*1000L);wifi.acquire();}else{if(wl.isHeld())wl.release();if(wifi.isHeld())wifi.release();}
    session.setMetadata(new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,title).putString(MediaMetadata.METADATA_KEY_ARTIST,artist).build());
    session.setPlaybackState(new PlaybackState.Builder().setActions(PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_SKIP_TO_NEXT|PlaybackState.ACTION_SKIP_TO_PREVIOUS)
      .setState(want?PlaybackState.STATE_PLAYING:PlaybackState.STATE_PAUSED,PlaybackState.PLAYBACK_POSITION_UNKNOWN,1f).build());
    session.setActive(true);Keep.show(this);}

  private void browse(boolean on){needSearch();search.getSettings().setBlockNetworkImage(!on);col.setVisibility(on?View.INVISIBLE:View.VISIBLE);close.setVisibility(on?View.VISIBLE:View.GONE);
    if(on&&(search.getUrl()==null||search.getUrl().equals("about:blank")))search.loadUrl("https://www.bilibili.com/");}

  /** 把问题发给用户自己填的 AI 接口。钥匙只存在这台手机里，不会交回给网页。 */
  private String ask(String who,String model,String sys,String user)throws Exception{
    String key=getSharedPreferences("k",0).getString(who,"");boolean c=who.equals("claude");
    java.net.HttpURLConnection n=(java.net.HttpURLConnection)new java.net.URL(c?"https://api.anthropic.com/v1/messages":"https://api.deepseek.com/chat/completions").openConnection();
    n.setInstanceFollowRedirects(false);n.setConnectTimeout(15000);n.setReadTimeout(90000);n.setRequestMethod("POST");n.setDoOutput(true);n.setRequestProperty("content-type","application/json");
    JSONObject b=new JSONObject().put("model",model).put("max_tokens",6000);JSONObject um=new JSONObject().put("role","user").put("content",user);
    if(c){n.setRequestProperty("x-api-key",key);n.setRequestProperty("anthropic-version","2023-06-01");b.put("system",sys).put("messages",new JSONArray().put(um));}
    else{n.setRequestProperty("Authorization","Bearer "+key);b.put("messages",new JSONArray().put(new JSONObject().put("role","system").put("content",sys)).put(um)).put("response_format",new JSONObject().put("type","json_object")).put("thinking",new JSONObject().put("type","disabled"));}
    try{java.io.OutputStream o=n.getOutputStream();o.write(b.toString().getBytes("UTF-8"));o.close();int code=n.getResponseCode();
      java.io.InputStream i=code<400?n.getInputStream():n.getErrorStream();java.io.ByteArrayOutputStream r=new java.io.ByteArrayOutputStream();byte[] buf=new byte[8192];int k;if(i!=null)while((k=i.read(buf))>0&&r.size()<2000000)r.write(buf,0,k);
      String t=r.toString("UTF-8");
      if(code!=200){String m="";try{m=new JSONObject(t).getJSONObject("error").optString("message");}catch(Exception e){}throw new java.io.IOException("HTTP "+code+" "+(m.length()>160?m.substring(0,160):m));}
      JSONObject j=new JSONObject(t);if(!c)return j.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
      StringBuilder q=new StringBuilder();JSONArray a=j.getJSONArray("content");for(int x=0;x<a.length();x++)if("text".equals(a.getJSONObject(x).optString("type")))q.append(a.getJSONObject(x).getString("text"));return q.toString();
    }finally{n.disconnect();}}

  static String url(String id,boolean sound,int sec){return "https://player.bilibili.com/player.html?bvid="+id+"&autoplay=1&danmaku=0&muted="+(sound?0:1)+(sec>0?"&t="+sec:"");}

  class Bridge{
    @JavascriptInterface public String load(){return getSharedPreferences("s",0).getString("st","");}
    @JavascriptInterface public void save(String s){getSharedPreferences("s",0).edit().putString("st",s).apply();}
    @JavascriptInterface public void search(final int id,final String q){h.post(new Runnable(){public void run(){needSearch();searchId=id;searchAt=SystemClock.elapsedRealtime();
      search.stopLoading();
      search.evaluateJavascript("document.body&&(document.body.innerHTML='')",null);
      search.loadUrl("https://search.bilibili.com/all?keyword="+Uri.encode(q)+"&duration=1&tids=3");poll(id);}});}
    @JavascriptInterface public void play(final String id,final String t,final String a,final int at){h.post(new Runnable(){public void run(){
      if(!id.matches("BV[0-9A-Za-z]{10}"))return;endLocal();playAt=at;lastT=-1;bv=id;title=t;artist=a;want=true;started=false;
      final Slot x=slot(id);if(player!=null)player.evaluateJavascript(HUSH,null);
      if(x!=null){Web old=player;player=x.w;x.w=old;x.bv="";x.ready=false;player.evaluateJavascript(PROBE+"(1)",null);player.bringToFront();
        // 刚放完的那首不清掉，停在开头，下滑回来能马上接着放
        if(old!=null&&page.length()>0){x.bv=page;x.sec=pageSec;x.at=SystemClock.elapsedRealtime();}}
      else if(player!=null&&id.equals(page))player.evaluateJavascript("(function(){var v=document.querySelector('video')||document.querySelector('bwp-video');if(v){v.currentTime="+at+";v.muted=false;v.play();}})()",null);
      else{needPlayer();player.loadUrl(url(id,true,at));}
      page=id;pageSec=at;
      hold();h.removeCallbacks(tick);h.post(tick);}});}
    @JavascriptInterface public void preload(final String ids){h.post(new Runnable(){public void run(){
      java.util.ArrayList<String> l=new java.util.ArrayList<String>();from=new int[slots.length];
      for(String z:ids.split(","))if(z.matches("BV[0-9A-Za-z]{10}:\\d{1,3}")&&l.size()<slots.length){String id=z.substring(0,12);int n=Integer.parseInt(z.substring(13));from[l.size()]=n;l.add(id);
        Slot x=slot(id);if(x!=null&&x.sec!=n){x.sec=n;x.ready=false;x.at=SystemClock.elapsedRealtime();}}
      plan=l.toArray(new String[0]);if(local&&page.length()>0&&planned(page))ui.evaluateJavascript("onReady('"+page+"')",null);
      for(Slot x:slots)if(x.ready&&planned(x.bv))ui.evaluateJavascript("onReady('"+x.bv+"')",null);pump();h.removeCallbacks(tick);h.post(tick);}});}
    @JavascriptInterface public void seek(final int sec){h.post(new Runnable(){public void run(){if(local){if(ready&&mp!=null)mp.seekTo(sec*1000);return;}if(player!=null)player.evaluateJavascript("(function(){var v=document.querySelector('video')||document.querySelector('bwp-video');if(v)v.currentTime="+sec+";})()",null);}});}
    @JavascriptInterface public void video(final boolean on){h.post(new Runnable(){public void run(){if(on&&!local)card.bringToFront();else ui.bringToFront();}});}
    @JavascriptInterface public void setKey(String who,String k){SharedPreferences.Editor e=getSharedPreferences("k",0).edit();if(k.trim().length()==0)e.remove(who);else e.putString(who,k.trim());e.apply();}
    @JavascriptInterface public boolean hasKey(String who){return getSharedPreferences("k",0).getString(who,"").length()>0;}
    @JavascriptInterface public void ai(final int id,final String who,final String model,final String sys,final String user){new Thread(new Runnable(){public void run(){
      boolean ok=true;String r;try{r=ask(who,model,sys,user);}catch(Exception e){ok=false;r=e instanceof java.io.IOException&&e.getMessage()!=null&&e.getMessage().startsWith("HTTP")?e.getMessage():"NET";}
      final String js="onAi("+id+","+ok+","+JSONObject.quote(r)+")";h.post(new Runnable(){public void run(){if(me!=null)ui.evaluateJavascript(js,null);}});}}).start();}
    @JavascriptInterface public void playLocal(final String id,final String uri,final String t,final String a,final int at){h.post(new Runnable(){public void run(){
      if(player!=null)player.evaluateJavascript(HUSH,null);startLocal(id,uri,t,a,at);hold();h.removeCallbacks(tick);h.post(tick);}});}
    @JavascriptInterface public String booted(){String b=boot;boot="";return b;}
    @JavascriptInterface public void setBoot(String j){getSharedPreferences("s",0).edit().putString("boot",j).apply();}
    @JavascriptInterface public void scan(){h.post(new Runnable(){public void run(){if(checkSelfPermission("android.permission.READ_EXTERNAL_STORAGE")==0)Main.this.scan();else requestPermissions(new String[]{"android.permission.READ_EXTERNAL_STORAGE"},8);}});}
    @JavascriptInterface public void pickFiles(){h.post(new Runnable(){public void run(){try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("audio/*").putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION),9);}catch(Exception e){}}});}
    @JavascriptInterface public void cover(final String id,final String uri){new Thread(new Runnable(){public void run(){String r="";try{MediaMetadataRetriever m=new MediaMetadataRetriever();m.setDataSource(Main.this,Uri.parse(uri));byte[] b=m.getEmbeddedPicture();m.release();
      if(b!=null){BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(b,0,b.length,o);int k=1;while(Math.min(o.outWidth,o.outHeight)/k>1200)k*=2;o=new BitmapFactory.Options();o.inSampleSize=k;Bitmap p=BitmapFactory.decodeByteArray(b,0,b.length,o);java.io.ByteArrayOutputStream z=new java.io.ByteArrayOutputStream();p.compress(Bitmap.CompressFormat.JPEG,84,z);r="data:image/jpeg;base64,"+android.util.Base64.encodeToString(z.toByteArray(),android.util.Base64.NO_WRAP);}}catch(Exception e){}
      js("onCover("+JSONObject.quote(id)+","+JSONObject.quote(r)+")");}}).start();}
    @JavascriptInterface public void lyric(final int id,final String key,final String a,final String s,final String uri,final String path,final boolean fresh){new Thread(new Runnable(){public void run(){js("onLyric("+id+","+JSONObject.quote(Main.this.lyric(key,a,s,uri,path,fresh))+")");}}).start();}
    @JavascriptInterface public void keepLyric(String key,String j){try{java.io.FileOutputStream o=new java.io.FileOutputStream(lrc(key));o.write(j.getBytes("UTF-8"));o.close();}catch(Exception e){}}
    @JavascriptInterface public int ahead(){return ahead;}
    @JavascriptInterface public void hush(){h.post(new Runnable(){public void run(){bv="";endLocal();if(player!=null)player.evaluateJavascript(HUSH,null);}});}
    @JavascriptInterface public int top(){return inset;}
    @JavascriptInterface public void want(final boolean on){h.post(new Runnable(){public void run(){want=on;
      if(local){if(ready&&mp!=null)try{if(on){if(grab())mp.start();}else mp.pause();}catch(Exception e){}}else if(player!=null)player.evaluateJavascript(PROBE+"("+(on?1:2)+")",null);hold();}});}
    @JavascriptInterface public void user(final boolean on){h.post(new Runnable(){public void run(){if(want!=on){want=on;hold();}}});}
    @JavascriptInterface public boolean front(){return front;}
    @JavascriptInterface public void stopped(){h.post(new Runnable(){public void run(){want=false;bv="";page="";endLocal();if(player!=null)player.loadUrl("about:blank");hold();}});}
    @JavascriptInterface public void browse(){h.post(new Runnable(){public void run(){Main.this.browse(true);}});}
  }
  protected void onResume(){super.onResume();front=true;}
  protected void onStop(){super.onStop();front=false;}
  public void onBackPressed(){if(close.getVisibility()==View.VISIBLE){if(search.canGoBack())search.goBack();else browse(false);}else ui.evaluateJavascript("back()",new ValueCallback<String>(){public void onReceiveValue(String r){if(!"true".equals(r))moveTaskToBack(true);}});}
  protected void onDestroy(){h.removeCallbacksAndMessages(null);unregisterReceiver(noisy);want=false;if(wl.isHeld())wl.release();if(wifi.isHeld())wifi.release();session.release();
    me=null;endLocal();stopService(new Intent(this,Keep.class));root.removeAllViews();col.removeAllViews();card.removeAllViews();ui.destroy();if(player!=null)player.destroy();for(Slot x:slots)if(x.w!=null)x.w.destroy();if(search!=null)search.destroy();super.onDestroy();}
}
