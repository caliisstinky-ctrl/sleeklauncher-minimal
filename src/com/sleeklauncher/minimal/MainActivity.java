package com.sleeklauncher.minimal;
import android.app.*;import android.content.*;import android.content.pm.LauncherApps;import android.content.pm.ShortcutInfo;import android.content.pm.*;import android.graphics.*;import android.graphics.drawable.*;import android.os.*;import android.text.*;import android.view.*;import android.view.inputmethod.InputMethodManager;import android.widget.*;
import java.util.*;import java.text.SimpleDateFormat;
// SleekLauncher v9.1.1 — original code. Calm structure, refined to Sleek taste: Phantom Violet AMOLED, violet glass
// hairlines, pink micro-dot, serif+mono lowercase, huge clock, phone-frame list.
public class MainActivity extends Activity{
 static class App{String label,pkg,cls;Drawable icon;App(String l,String p,String c,Drawable i){label=l;pkg=p;cls=c;icon=i;}}
 List<App> apps=new ArrayList<>();SharedPreferences sp;String screen="home",tab="look",cat="all",query="";
 long lastMenuAt=0;int settingsScrollY=0;Handler clockH=new Handler(Looper.getMainLooper());
 Runnable clockTick=()->{if(screen.equals("home"))showHome();};
 int W=0xFFFFFFFF,DIM=0xFFCDBFF2,FAINT=0xFF9A8AC7,LINE=0xFF4A3578,CARD=0xFF120A24,VIOLET=0xFFA855F7,DEEP=0xFF6D28D9,PINK=0xFFFF4FA3,GLASS=0x261A0B26;Typeface POP;
 protected void onCreate(Bundle b){super.onCreate(b);sp=getSharedPreferences("sleek2",0);boolean freshInstall=sp.getAll().isEmpty();
  if(!sp.getBoolean("v7nuage",false))sp.edit().putBoolean("v7nuage",true).putBoolean("onboarded",true)
   .putString("mode","nuage").putBoolean("icons",false).putBoolean("frosted",false).putBoolean("showwidgets",false)
   .putBoolean("scribble_enabled",false).putBoolean("homerail",false).putBoolean("dock",false)
   .putInt("clocksize",76).putInt("textsize",17).putInt("rowpad",9).putInt("homecount",8)
   .putInt("framew",52).putInt("frameh",430).putString("font","serif").putInt("accent",W)
   .putBoolean("pureblack",true).putBoolean("widget_applist",true).apply();
  if(!sp.getBoolean("v71sleek",false))sp.edit().putBoolean("v71sleek",true)
   .putString("accentname",sp.getString("accentname","violet"))
   .putInt("accent",sp.getInt("accent",W)==W?VIOLET:sp.getInt("accent",W)).apply();
  if(!sp.getBoolean("v72",false))sp.edit().putBoolean("v72",true)
   .putBoolean("favicons",sp.getBoolean("favicons",false))
   .putString("homestyle",sp.getString("homestyle","frame"))
   .putString("drawerstyle",sp.getString("drawerstyle","list")).apply();
  if(!sp.getBoolean("v80fire",false))sp.edit().putBoolean("v80fire",true).putBoolean("dock",true).putBoolean("glance",true).putBoolean("searchpill",true).apply();
  if(!sp.getBoolean("v90sleek",false)){SharedPreferences.Editor e9=sp.edit();e9.putBoolean("v90sleek",true);
   if(freshInstall)e9.putString("homestyle","minimalclock").putString("preset","Minimal Clock")
     .putInt("gridcols",6).putInt("gridrows",6).putInt("iconsize",54).putBoolean("showlabels",true)
     .putBoolean("dock",true).putBoolean("searchpill",true).putBoolean("glance",false)
     .putBoolean("favicons",true).putBoolean("scribble_home",false).putString("clockalign","center")
     .putString("datefmt","EEE, MMM d").putInt("homecount",4)
     .putInt("clocksize",92).putString("clockstyle","inline").putString("bgpreset","aurora").putInt("bgintensity",55);
   e9.putString("bgpreset",sp.getString("bgpreset","aurora")).putInt("bgintensity",sp.getInt("bgintensity",55))
     .putInt("bgspeed",sp.getInt("bgspeed",100)).putString("toastpreset",sp.getString("toastpreset","sleek slide"))
     .putBoolean("toastanimated",sp.getBoolean("toastanimated",true)).putInt("toastduration",sp.getInt("toastduration",2200))
     .putInt("gridcols",sp.getInt("gridcols",6)).putInt("gridrows",sp.getInt("gridrows",6))
     .putInt("iconsize",sp.getInt("iconsize",46)).putBoolean("showlabels",sp.getBoolean("showlabels",true))
     .putString("clockstyle",sp.getString("clockstyle","inline"))
     .putBoolean("scribble_auto",sp.getBoolean("scribble_auto",true))
     .putInt("scribblewidth",sp.getInt("scribblewidth",5)).apply();}
  try{POP=Typeface.createFromAsset(getAssets(),"fonts/poppins_regular.ttf");}catch(Exception e){POP=Typeface.SANS_SERIF;}
  monetLoadSaved();monetRegisterWatcher();
  if(monetAuto())monetRescan(false,false,"start");
  loadApps();showHome();}
 void loadApps(){apps.clear();PackageManager pm=getPackageManager();Intent in=new Intent(Intent.ACTION_MAIN);in.addCategory(Intent.CATEGORY_LAUNCHER);
  for(ResolveInfo r:pm.queryIntentActivities(in,0)){if(r.activityInfo.packageName.equals(getPackageName()))continue;
   apps.add(new App(r.loadLabel(pm).toString(),r.activityInfo.packageName,r.activityInfo.name,r.loadIcon(pm)));}
  Collections.sort(apps,(a,b)->disp(a).compareToIgnoreCase(disp(b)));}
 String initial(App a){String n=low(a).trim();return n.isEmpty()?"?":n.substring(0,1);}
 String disp(App a){return sp.getString("name_"+a.pkg,a.label);}
 String low(App a){return sp.getBoolean("lowercase",true)?disp(a).toLowerCase(Locale.US):disp(a);}
 boolean fav(App a){return sp.getBoolean("fav_"+a.pkg,false);}
 boolean hidden(App a){return sp.getBoolean("hide_"+a.pkg,false);}
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 int accent(){int base=sp.getInt("accent",VIOLET);
  return monetOn()?blend(base,monetColor(),monetAmt()):base;}
 // ---------- Monet wallpaper coloring (auto-detect + dominant color) ----------
 int monetCache=0,monetDominantRaw=0,monetShare=0;long monetAt=0;boolean monetExactCounts=false;
 boolean monetResumed=false,monetPending=false,monetWatcherOn=false;
 String monetSig="";
 Handler monetH=new Handler(Looper.getMainLooper());
 Runnable monetApplyRun=()->{monetPending=false;monetRescan(false,true,"wallpaper");};
 WallpaperManager.OnColorsChangedListener monetColorsListener=(colors,which)->{
  if(!monetAuto())return;
  String target=sp.getString("monettarget","home");
  if(target.equals("home")&&which==WallpaperManager.FLAG_LOCK)return;
  if(target.equals("lock")&&which==WallpaperManager.FLAG_SYSTEM)return;
  monetScheduleApply();};
 BroadcastReceiver monetWallpaperReceiver=new BroadcastReceiver(){
  public void onReceive(Context c,Intent i){if(monetAuto())monetScheduleApply();}};
 boolean monetOn(){return !sp.getString("monetmode","off").equals("off");}
 boolean monetFull(){return sp.getString("monetmode","off").equals("full");}
 boolean monetAuto(){return sp==null||sp.getBoolean("monet_auto",true);}
 float monetAmt(){return sp.getInt("monetintensity",75)/100f;}
 int blend(int a,int b,float t){t=Math.max(0,Math.min(1,t));
  return Color.rgb((int)(Color.red(a)+(Color.red(b)-Color.red(a))*t),
   (int)(Color.green(a)+(Color.green(b)-Color.green(a))*t),
   (int)(Color.blue(a)+(Color.blue(b)-Color.blue(a))*t));}
 void monetLoadSaved(){
  monetCache=sp.getInt("monet_last_color",0);
  monetDominantRaw=sp.getInt("monet_last_raw",0);
  monetShare=sp.getInt("monet_last_share",0);
  monetExactCounts=sp.getBoolean("monet_last_exact",false);
  monetSig=sp.getString("monet_last_sig","");
  monetAt=sp.getLong("monet_last_at",0);}
 void monetRegisterWatcher(){
  if(monetWatcherOn)return;
  try{WallpaperManager.getInstance(this).addOnColorsChangedListener(monetColorsListener,monetH);}catch(Exception e){}
  try{IntentFilter f=new IntentFilter(Intent.ACTION_WALLPAPER_CHANGED);
   if(Build.VERSION.SDK_INT>=33)registerReceiver(monetWallpaperReceiver,f,Context.RECEIVER_NOT_EXPORTED);
   else registerReceiver(monetWallpaperReceiver,f);}catch(Exception e){}
  monetWatcherOn=true;}
 void monetUnregisterWatcher(){
  if(!monetWatcherOn)return;
  try{WallpaperManager.getInstance(this).removeOnColorsChangedListener(monetColorsListener);}catch(Exception e){}
  try{unregisterReceiver(monetWallpaperReceiver);}catch(Exception e){}
  monetH.removeCallbacks(monetApplyRun);monetWatcherOn=false;}
 void monetScheduleApply(){
  // Wallpaper setters often fire a burst while colors settle; debounce, then rescan fresh.
  monetPending=true;monetH.removeCallbacks(monetApplyRun);
  monetH.postDelayed(monetApplyRun,monetResumed?450:1200);}
 int monetAdjust(int c){
  float[] hsv=new float[3];Color.colorToHSV(c,hsv);
  if(hsv[1]<0.08f){ // truly neutral wallpaper: keep neutral, do not invent a red hue
   hsv[1]=0.03f;hsv[2]=Math.max(0.62f,Math.min(0.88f,hsv[2]+0.35f));}
  else{hsv[1]=Math.max(0.35f,Math.min(0.95f,hsv[1]));
   hsv[2]=Math.max(0.55f,Math.min(1f,hsv[2]));}
  return Color.HSVToColor(hsv);}
 int monetColorDistance(int a,int b){
  int dr=Color.red(a)-Color.red(b),dg=Color.green(a)-Color.green(b),db=Color.blue(a)-Color.blue(b);
  return (int)Math.sqrt(dr*dr+dg*dg+db*db);}
 boolean monetRescan(boolean force,boolean applyUi,String reason){
  if(sp==null)return false;
  if(!force&&!monetAuto()&&monetCache!=0)return false; // auto off = locked accent
  String source=sp.getString("monetsource","wallpaper");
  String target=sp.getString("monettarget","home");
  String pick=sp.getString("monetpick","smart dominant");
  Map<Integer,Integer> counts=new LinkedHashMap<>();
  int primary=0,total=0;monetExactCounts=false;
  try{
   List<Integer> flags=new ArrayList<>();
   if(target.equals("lock"))flags.add(WallpaperManager.FLAG_LOCK);
   else if(target.equals("both")){flags.add(WallpaperManager.FLAG_SYSTEM);flags.add(WallpaperManager.FLAG_LOCK);}
   else flags.add(WallpaperManager.FLAG_SYSTEM);
   for(int flag:flags){
    WallpaperColors wc=WallpaperManager.getInstance(this).getWallpaperColors(flag);
    if(wc==null)continue;
    if(primary==0&&wc.getPrimaryColor()!=null)primary=wc.getPrimaryColor().toArgb();
    boolean merged=false;
    // Android keeps exact color counts inside WallpaperColors but hides the accessor
    // from the public SDK. Try it reflectively; many ROMs block it, so the weighted
    // representative-color fallback below is the normal path, not an error state.
    try{Object allObj=wc.getClass().getMethod("getAllColors").invoke(wc);
     if(allObj instanceof Map){
      Map<?,?> all=(Map<?,?>)allObj;
      for(Map.Entry<?,?> e:all.entrySet()){
       if(e.getKey()==null)continue;
       int argb=e.getKey() instanceof Color?((Color)e.getKey()).toArgb()
         :e.getKey() instanceof Number?((Number)e.getKey()).intValue():0;
       if(argb==0)continue;
       int n=e.getValue() instanceof Number?Math.max(1,((Number)e.getValue()).intValue()):1;
       counts.put(argb,counts.getOrDefault(argb,0)+n);total+=n;merged=true;}}}catch(Exception e){}
    if(merged)monetExactCounts=true;
    if(!merged){ // no exact counts exposed: Android's dominant representative colors, weighted
     if(wc.getPrimaryColor()!=null){int c=wc.getPrimaryColor().toArgb();counts.put(c,counts.getOrDefault(c,0)+100);total+=100;}
     if(wc.getSecondaryColor()!=null){int c=wc.getSecondaryColor().toArgb();counts.put(c,counts.getOrDefault(c,0)+60);total+=60;}
     if(wc.getTertiaryColor()!=null){int c=wc.getTertiaryColor().toArgb();counts.put(c,counts.getOrDefault(c,0)+35);total+=35;}}}
  }catch(Exception e){}
  int chosen=0,chosenCount=0;
  if(!counts.isEmpty()){
   if(pick.equals("primary")&&primary!=0){chosen=primary;chosenCount=counts.getOrDefault(primary,0);}
   else{
    double best=-1;
    for(Map.Entry<Integer,Integer> e:counts.entrySet()){
     int c=e.getKey(),n=e.getValue();double score=n;
     float[] hsv=new float[3];Color.colorToHSV(c,hsv);
     if(pick.equals("vibrant"))score=n*hsv[1]*hsv[1]*(0.35+0.65*hsv[2]);
     else if(pick.equals("smart dominant")){
      double valueFit=Math.max(0.25,Math.min(1,1-Math.abs(hsv[2]-0.55f)*0.9));
      double colorFit=hsv[1]<0.08f?0.08:(0.15+0.85*hsv[1]);
      score=n*colorFit*valueFit;}
     // "most used" stays literal: score = count
     if(score>best){best=score;chosen=c;chosenCount=n;}}}}
  int raw=chosen,share=monetExactCounts&&total>0?Math.round(chosenCount*100f/total):0;
  if(source.equals("system")&&Build.VERSION.SDK_INT>=31){
   try{int sys=getColor(android.R.color.system_accent1_200);if(sys!=0){raw=sys;share=0;}}catch(Exception e){}}
  if(raw==0&&Build.VERSION.SDK_INT>=31){
   try{raw=getColor(android.R.color.system_accent1_200);}catch(Exception e){}}
  if(raw==0)raw=VIOLET;
  int adjusted=monetAdjust(raw);
  // Signature from the actual dominant-color distribution, so a wallpaper change is
  // detected even if the final adjusted accent happens to land on a similar hue.
  List<Map.Entry<Integer,Integer>> sorted=new ArrayList<>(counts.entrySet());
  Collections.sort(sorted,(a,b)->Integer.compare(b.getValue(),a.getValue()));
  StringBuilder sig=new StringBuilder(source).append('|').append(target).append('|').append(pick)
   .append('|').append(raw).append('|').append(total);
  for(int i=0;i<Math.min(24,sorted.size());i++)
   sig.append('|').append(sorted.get(i).getKey()).append(':').append(sorted.get(i).getValue());
  String newSig=sig.toString();
  boolean sigChanged=!newSig.equals(monetSig);
  boolean colorChanged=monetCache==0||monetColorDistance(monetCache,adjusted)>=10;
  monetCache=adjusted;monetDominantRaw=raw;monetShare=share;monetSig=newSig;
  monetAt=System.currentTimeMillis();
  sp.edit().putInt("monet_last_color",monetCache).putInt("monet_last_raw",monetDominantRaw)
   .putInt("monet_last_share",monetShare).putString("monet_last_sig",monetSig)
   .putLong("monet_last_at",monetAt).putBoolean("monet_last_exact",monetExactCounts).apply();
  if(applyUi&&(sigChanged||colorChanged))monetApplyToScreen(colorChanged,reason);
  return sigChanged||colorChanged;}
 void monetApplyToScreen(boolean colorChanged,String reason){
  if(!monetResumed){monetPending=true;return;}
  String cur=screen;
  if(cur.equals("home"))showHome();
  else if(cur.equals("settings"))showSettings(tab);
  else if(cur.equals("themecreator"))showThemeCreator();
  else if(cur.equals("wallpapers"))showWallpapers();
  else if(cur.equals("drawer"))showDrawer();
  else if(cur.equals("presets"))showPresets();
  else if(cur.equals("toastpresets"))showToastPresets();
  else if(cur.equals("clockpresets"))showClockPresets();
  else if(cur.equals("edit"))showEdit();
  else if(cur.equals("widgets"))showWidgets();
  else monetPending=true; // do not yank scribble/forms; applies on next safe screen/resume
  if(colorChanged&&monetOn()&&sp.getBoolean("monet_notify",true)
      &&(reason.equals("wallpaper")||reason.equals("resume")))
   sleekToast("monet updated · "+monetRawHex()+(monetShare>0?" · "+monetShare+"%":"")+" → "+monetHex());}
 int monetRaw(){
  if(monetCache==0)monetRescan(true,false,"read");
  return monetCache==0?VIOLET:monetCache;}
 int monetColor(){return monetRaw();}
 String monetHex(){return String.format("#%06X",0xFFFFFF&monetRaw());}
 String monetRawHex(){
  int raw=monetDominantRaw;if(raw==0){monetRaw();raw=monetDominantRaw;}
  return String.format("#%06X",0xFFFFFF&(raw==0?monetRaw():raw));}
 String monetReadout(){
  return monetHex()+" · "+(monetExactCounts?"most used ":"dominant ")+monetRawHex()+(monetShare>0?" ("+monetShare+"%)":"")
   +" · "+(monetAuto()?"auto":"locked");}
 void monetRefresh(){monetRescan(true,false,"refresh");}
 int monetTint(int base,String part){ // full mode only, per-part toggle
  if(!monetFull()||!sp.getBoolean("monet_"+part,true))return base;
  return blend(base,monetColor(),monetAmt()*0.85f);}
 int elI(String id,String k,int def){return sp.getInt("el_"+id+"_"+k,def);}
 String elS(String id,String k,String def){return sp.getString("el_"+id+"_"+k,def);}
 int elColor(String id,int def){return sp.getInt("el_"+id+"_color",def);}
 Typeface elFont(String id,String def){String f=elS(id,"font",def);
  return POP!=null?POP:Typeface.SANS_SERIF;}
 void applyEl(TextView t,String id,int baseSize,int defColor,String defFont){
  t.setTextSize(Math.max(8,baseSize+elI(id,"size",0)));t.setTextColor(elColor(id,defColor));
  t.setTypeface(elFont(id,defFont));t.setAlpha(elI(id,"opacity",100)/100f);}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 TextView serif(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
  t.setTypeface(POP);t.setIncludeFontPadding(false);return t;}
 TextView mono(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
  t.setTypeface(POP);t.setIncludeFontPadding(false);return t;}
 TextView sans(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setTypeface(POP);t.setIncludeFontPadding(false);return t;}
 View hair(int color){View v=new View(this);v.setBackgroundColor(color);v.setLayoutParams(new LinearLayout.LayoutParams(-1,Math.max(1,dp(1))));return v;}
 GradientDrawable outline(int fill,int stroke,int radius){GradientDrawable g=new GradientDrawable();g.setColor(fill);g.setCornerRadius(dp(radius));g.setStroke(Math.max(1,dp(1)),stroke);return g;}
 GradientDrawable glass(int radius){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xE61A0B26,0xE60D0618});g.setCornerRadius(dp(radius));g.setStroke(Math.max(1,dp(1)),monetTint(LINE,"glass"));return g;}
 GradientDrawable gradPill(){int a=monetOn()?blend(PINK,monetColor(),monetAmt()):PINK;
  int b=monetOn()?blend(VIOLET,monetColor(),monetAmt()):VIOLET;
  int c=monetOn()?blend(DEEP,monetColor(),monetAmt()*0.8f):DEEP;
  GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{a,b,c});g.setCornerRadius(dp(28));return g;}
 void setRoot(View v){FrameLayout root=new FrameLayout(this);rootView=root;
  GradientDrawable gbg=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
   new int[]{Color.BLACK,Color.BLACK,0xFF120826});root.setBackground(gbg);root.addView(v,new FrameLayout.LayoutParams(-1,-1));
  if(sp.getBoolean("retro",false))root.addView(new DitherView(this),new FrameLayout.LayoutParams(-1,-1));
  setContentView(root);
  if(sp.getBoolean("animations",true)&&!sp.getBoolean("eink",false)){v.setAlpha(0f);v.animate().alpha(1f).setDuration(180).start();}}
 int bg(){return sp.getBoolean("pureblack",true)?Color.BLACK:0xFF0A0514;}
 class DitherView extends View{DitherView(Context c){super(c);setClickable(false);}
  protected void onDraw(Canvas cv){Paint p=new Paint();p.setColor(0x14FFFFFF);int s=dp(6);
   for(int y=0;y<getHeight();y+=s)for(int x=((y/s)%2)*s/2;x<getWidth();x+=s)cv.drawRect(x,y,x+1,y+1,p);}}
 class GridView2 extends View{GridView2(Context c){super(c);setClickable(false);}
  protected void onDraw(Canvas cv){Paint p=new Paint();p.setColor(0xFF2A1B4A);p.setStrokeWidth(1);int s=dp(56);
   for(int x=0;x<=getWidth();x+=s)cv.drawLine(x,0,x,getHeight(),p);
   for(int y=0;y<=getHeight();y+=s)cv.drawLine(0,y,getWidth(),y,p);}}
 void launch(App a){if(sp.getBoolean("haptics",true))try{((Vibrator)getSystemService(VIBRATOR_SERVICE)).vibrate(10);}catch(Exception e){}
  if(sp.getBoolean("focusdelay",false)&&category(a).equals("social")&&!sp.getBoolean("focusok_"+a.pkg,false)){
   new AlertDialog.Builder(this).setTitle("pause").setMessage("open "+low(a)+"?").setNegativeButton("not now",null)
   .setPositiveButton("open in 3s",(d,w)->new Handler(Looper.getMainLooper()).postDelayed(()->{
     sp.edit().putBoolean("focusok_"+a.pkg,true).apply();launch(a);sp.edit().putBoolean("focusok_"+a.pkg,false).apply();},3000)).show();return;}
  sp.edit().putInt("count_"+a.pkg,sp.getInt("count_"+a.pkg,0)+1).putLong("last_"+a.pkg,System.currentTimeMillis()).apply();
  try{Intent i=new Intent();i.setClassName(a.pkg,a.cls);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);}
  catch(Exception e){sleekToast("can't open "+low(a));}}
 List<App> favs(){List<App> f=new ArrayList<>();String ord=sp.getString("favorder","");
  if(!ord.isEmpty())for(String pkg:ord.split(","))for(App a:apps)if(a.pkg.equals(pkg)&&fav(a)&&!hidden(a)&&!f.contains(a))f.add(a);
  for(App a:apps)if(fav(a)&&!hidden(a)&&!f.contains(a))f.add(a);
  if(f.isEmpty()){String[] want={"dialer","phone","messages","message","edge","chrome","browser","camera","photos","gallery","calendar","spotify","music","settings"};
   for(String w:want)for(App a:apps)if(!hidden(a)&&!f.contains(a)&&(disp(a).toLowerCase().contains(w)||a.pkg.contains(w))){f.add(a);break;}
   for(App a:apps){if(f.size()>=8)break;if(!hidden(a)&&!f.contains(a))f.add(a);}}
  return f;}
 String category(App a){String s=(a.label+" "+a.pkg).toLowerCase();
  if(s.matches(".*(chat|mail|message|discord|whatsapp|telegram|signal|instagram|facebook|twitter|social).*"))return"social";
  if(s.matches(".*(music|spotify|video|youtube|photo|camera|gallery|movie).*"))return"media";
  if(s.matches(".*(game|play|pokemon|runescape|minecraft).*"))return"games";
  if(s.matches(".*(bank|pay|wallet|finance|crypto).*"))return"finance";
  if(s.matches(".*(browser|chrome|web|edge).*"))return"internet";
  if(s.matches(".*(map|shop|store|drive|doc|calendar|clock|settings|files).*"))return"tools";return"other";}
 int batteryPct(){try{Intent i=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
  int lvl=i.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),sc=i.getIntExtra(BatteryManager.EXTRA_SCALE,100);
  return lvl<0?0:lvl*100/sc;}catch(Exception e){return 0;}}
 // ---------- home ----------
 void showHome(){screen="home";clockH.removeCallbacks(clockTick);clockH.postDelayed(clockTick,60000-(System.currentTimeMillis()%60000)+250);
  if(sp.getBoolean("wallpaper_visible",false))getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
  else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
  if(sp.getBoolean("hidestatus",false))getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
  else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
  FrameLayout wrap=new FrameLayout(this);
  if(sp.getBoolean("wallpaper_visible",false)){}
  else if(sp.getString("bgpreset","aurora").equals("off"))wrap.setBackgroundColor(bg());
  else wrap.addView(new AnimatedBgView(this),new FrameLayout.LayoutParams(-1,-1));
  LinearLayout l=col();l.setPadding(dp(28+elI("clock","x",0)),dp(sp.getBoolean("statusicons",true)?34:64),dp(28),dp(18));
  if(sp.getBoolean("statusicons",true))l.addView(statusIconsRow());
  String time=new SimpleDateFormat(sp.getBoolean("clock24",false)?"HH:mm":"h:mm",Locale.US).format(new Date());
  if(sp.getBoolean("showclock",true)&&sp.getString("clockstyle","inline").equals("stacked")){
   String hh=new SimpleDateFormat(sp.getBoolean("clock24",false)?"HH":"h",Locale.US).format(new Date());
   String mm=new SimpleDateFormat("mm",Locale.US).format(new Date());
   TextView c1=serif(hh,sp.getInt("clocksize",88),monetTint(W,"clock"));alignClock(c1);
   c1.setOnLongClickListener(v->{showHomeMenu();return true;});l.addView(c1);
   TextView c2=serif(mm,sp.getInt("clocksize",88),monetTint(W,"clock"));alignClock(c2);
   c2.setOnLongClickListener(v->{showHomeMenu();return true;});l.addView(c2);
   LinearLayout hr=row();hr.setPadding(0,dp(14),0,dp(12));View line=hair(elColor("hairline",VIOLET));
   int lw=(int)(getResources().getDisplayMetrics().widthPixels*sp.getInt("linew",62)/100f);
   LinearLayout.LayoutParams hlp=new LinearLayout.LayoutParams(lw,Math.max(1,dp(1)));
   if(sp.getString("clockalign","left").equals("center"))hlp.gravity=Gravity.CENTER_HORIZONTAL;
   hr.addView(line,hlp);l.addView(hr);}
  else if(sp.getBoolean("showclock",true)){TextView clock=serif(elS("clock","label","").isEmpty()?time:elS("clock","label",""),sp.getInt("clocksize",76),monetTint(W,"clock"));
   applyEl(clock,"clock",sp.getInt("clocksize",76),monetTint(W,"clock"),"serif");
   alignClock(clock);clock.setOnLongClickListener(v->{showHomeMenu();return true;});l.addView(clock);
   LinearLayout hr=row();hr.setPadding(0,dp(14),0,dp(12));View line=hair(elColor("hairline",VIOLET));line.setAlpha(elI("hairline","opacity",100)/100f);
   int lw=(int)(getResources().getDisplayMetrics().widthPixels*sp.getInt("linew",62)/100f);
   LinearLayout.LayoutParams hlp2=new LinearLayout.LayoutParams(lw,Math.max(1,dp(1)));
   if(sp.getString("clockalign","left").equals("center"))hlp2.gravity=Gravity.CENTER_HORIZONTAL;
   hr.addView(line,hlp2);l.addView(hr);}
  if(sp.getBoolean("showdate",true)){String df=sp.getString("datefmt","EEEE  MMM  d");
   TextView d=mono((elS("date","label","").isEmpty()?new SimpleDateFormat(df,Locale.US).format(new Date()):elS("date","label",""))
     +(sp.getBoolean("showbattery",false)?"   ·   "+batteryPct()+"%":""),15,DIM);
   applyEl(d,"date",15,DIM,"mono");
   boolean ctr=sp.getString("clockalign","left").equals("center");
   d.setPadding(dp((ctr?0:64)+elI("date","x",0)),dp(elI("date","y",0)),0,0);d.setLetterSpacing(0.04f);
   LinearLayout drow=row();if(ctr)drow.setGravity(Gravity.CENTER);drow.addView(d);
   TextView dot=sans(" ●",8,monetOn()?monetColor():PINK);dot.setAlpha(elI("dot","opacity",100)/100f);
   if(sp.getBoolean("pinkdot",true))drow.addView(dot);l.addView(drow);}
  // placed widgets (compact hairline cards in the empty field)
  for(String w:new String[]{"clockdate","specs","screentime","weather","notes"})
   if(sp.getBoolean("widget_"+w,false))l.addView(widgetCard(w,true));
  Space spc=new Space(this);l.addView(spc,new LinearLayout.LayoutParams(-1,0,1f));
  String hs=sp.getString("homestyle","frame");
  if(hs.equals("terminal"))l.addView(terminalHome());
  else if(hs.equals("grid"))l.addView(gridHome());
  else if(hs.equals("list"))l.addView(listHome());
  else if(hs.equals("normal"))l.addView(normalHome());
  else if(hs.equals("minimalclock"))l.addView(minimalClockHome());
  else if(hs.equals("minimal"))l.addView(minimalHome());
  else if(hs.equals("mango"))l.addView(mangoHome());
  else if(hs.equals("tiling"))l.addView(tilingHome());
  else if(hs.equals("facets"))l.addView(facetsHome());
  else if(sp.getBoolean("widget_applist",true))l.addView(phoneFrame());
  else{TextView all=mono("all apps  ›",15,DIM);all.setGravity(Gravity.CENTER);all.setPadding(0,dp(16),0,dp(16));
   all.setOnClickListener(v->showDrawer());l.addView(all);}
  if(sp.getBoolean("scribble_home",false))l.addView(scribbleZone(110,"home"));
  if(sp.getBoolean("glance",true)){LinearLayout g=row();g.setBackground(glass(24));g.setPadding(dp(18),dp(14),dp(18),dp(14));
   LinearLayout.LayoutParams gl=new LinearLayout.LayoutParams(-1,-2);gl.topMargin=dp(14);g.setLayoutParams(gl);
   TextView gt=sans("✦  "+batteryPct()+"%  ·  "+apps.size()+" apps",13,DIM);g.addView(gt,new LinearLayout.LayoutParams(0,-2,1f));
   TextView gs=sans("sleek",13,PINK);g.addView(gs);g.setOnClickListener(v->showDrawer());l.addView(g);}
  if(sp.getBoolean("searchpill",true)){TextView pill=sans("⌕   Search apps",14,DIM);pill.setBackground(glass(28));pill.setPadding(dp(20),dp(14),dp(20),dp(14));
   LinearLayout.LayoutParams pl=new LinearLayout.LayoutParams(-1,-2);pl.topMargin=dp(12);pill.setLayoutParams(pl);
   pill.setOnClickListener(v->showDrawer());l.addView(pill);}
  if(sp.getBoolean("dock",true)){LinearLayout dock=row();dock.setGravity(Gravity.CENTER);dock.setBackground(glass(32));dock.setPadding(dp(10),dp(10),dp(10),dp(10));
   LinearLayout.LayoutParams dl=new LinearLayout.LayoutParams(-1,-2);dl.topMargin=dp(14);dock.setLayoutParams(dl);
   String[][] di={{"⌂","home"},{"▦","apps"},{"⌕","search"},{"⚙","settings"}};
   for(String[] d:di){TextView b=sans(d[0],20,d[1].equals("apps")?PINK:W);b.setGravity(Gravity.CENTER);b.setPadding(0,dp(6),0,dp(6));
    if(d[1].equals("apps"))b.setBackground(gradPill());
    b.setOnClickListener(v->{if(d[1].equals("settings"))showSettings("look");else if(d[1].equals("home"))showHome();else showDrawer();});
    dock.addView(b,new LinearLayout.LayoutParams(0,-2,1f));}
   l.addView(dock);}
  wrap.addView(l,new FrameLayout.LayoutParams(-1,-1));
  Swipe swipe=new Swipe();wrap.setOnTouchListener(swipe);l.setOnTouchListener(swipe);
  wrap.setLongClickable(true);l.setLongClickable(true);
  wrap.setOnLongClickListener(v->{showHomeMenu();return true;});
  l.setOnLongClickListener(v->{showHomeMenu();return true;});
  setRoot(wrap);}
 View phoneFrame(){LinearLayout frame=col();
  frame.setBackground(outline(elI("frame","opacity",18)<<24|0x8B5CF6,elColor("frame",0xFF7C5CBF),elI("frame","shape",sp.getInt("frameradius",22))));frame.setAlpha(1f);
  View top=hair(elColor("hairline",0xFF5B4396));LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,Math.max(1,dp(1)));
  tp.topMargin=dp(18);frame.addView(top,tp);
  LinearLayout list=col();list.setPadding(dp(46),dp(26),dp(16),dp(10));
  List<App> fl=favs();int shown=Math.min(sp.getInt("homecount",8),fl.size());
  for(int i=0;i<shown;i++){App a=fl.get(i);
   String ic=sp.getString("icon_"+a.pkg,"none");
   String lbl=(ic.equals("dot")?"●  ":ic.equals("star")?"★  ":ic.equals("violet")?"◆  ":"")+low(a);
   TextView t=mono(lbl,sp.getInt("textsize",17)+sp.getInt("size_"+a.pkg,0)+elI("list","size",0),
    sp.getInt("color_"+a.pkg,elColor("list",W)));
   t.setTypeface(elFont("list",sp.getString("font_"+a.pkg,"mono")));
   if(!sp.getString("font_"+a.pkg,"").isEmpty())t.setTypeface(elFont(a.pkg,"mono"));
   t.setPadding(dp(sp.getInt("x_"+a.pkg,0)+elI("list","x",0)),dp(sp.getInt("rowpad",9)+sp.getInt("y_"+a.pkg,0)),0,dp(sp.getInt("rowpad",9)));
   t.setAlpha(Math.min(sp.getInt("opacity_"+a.pkg,100),elI("list","opacity",100))/100f);
   if(sp.getBoolean("favicons",false)){LinearLayout rr=row();rr.setPadding(dp(elI("list","x",0)),0,0,0);
    ImageView iv=new ImageView(this);iv.setImageDrawable(a.icon);
    LinearLayout.LayoutParams il=new LinearLayout.LayoutParams(dp(24),dp(24));il.rightMargin=dp(12);rr.addView(iv,il);
    rr.addView(t);rr.setOnClickListener(v->launch(a));
    rr.setOnLongClickListener(v->{customize(a);return true;});list.addView(rr);}
   else{t.setOnClickListener(v->launch(a));t.setOnLongClickListener(v->{customize(a);return true;});list.addView(t);}}
  if(sp.getBoolean("suggestions",false)){List<App> sug=new ArrayList<>();
   for(App a:apps)if(!fl.contains(a)&&!hidden(a)&&sp.getInt("count_"+a.pkg,0)>0)sug.add(a);
   Collections.sort(sug,(x,y)->sp.getInt("count_"+y.pkg,0)-sp.getInt("count_"+x.pkg,0));
   for(int i=0;i<Math.min(2,sug.size());i++){App a=sug.get(i);TextView t=mono(low(a),sp.getInt("textsize",17),DIM);
    t.setPadding(0,dp(sp.getInt("rowpad",9)),0,dp(sp.getInt("rowpad",9)));
    t.setOnClickListener(v->launch(a));list.addView(t);}}
  frame.addView(list,new LinearLayout.LayoutParams(-1,0,1f));
  View bot=hair(elColor("hairline",0xFF5B4396));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,Math.max(1,dp(1)));
  bp.bottomMargin=dp(16);frame.addView(bot,bp);
  int fw=(int)(getResources().getDisplayMetrics().widthPixels*sp.getInt("framew",52)/100f);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(fw,dp(sp.getInt("frameh",430)));
  lp.gravity=Gravity.CENTER_HORIZONTAL;frame.setLayoutParams(lp);
  LinearLayout holder=col();
  String fp=elS("frame","pos","center");
  holder.setGravity(fp.equals("left")?Gravity.LEFT:fp.equals("right")?Gravity.RIGHT:Gravity.CENTER_HORIZONTAL);
  holder.setPadding(dp(elI("frame","x",0)),dp(elI("frame","y",0)),0,0);holder.addView(frame);
  frame.setLongClickable(true);
  frame.setOnLongClickListener(v->{showHomeMenu();return true;});return holder;}

 View favRow(App a,int size,int color){LinearLayout rr=row();rr.setPadding(0,dp(sp.getInt("rowpad",9)),0,dp(sp.getInt("rowpad",9)));
  if(sp.getBoolean("favicons",false)){ImageView iv=new ImageView(this);iv.setImageDrawable(a.icon);
   LinearLayout.LayoutParams il=new LinearLayout.LayoutParams(dp(24),dp(24));il.rightMargin=dp(12);rr.addView(iv,il);}
  rr.addView(mono(low(a),size,color));rr.setOnClickListener(v->launch(a));
  rr.setOnLongClickListener(v->{customize(a);return true;});return rr;}
 View listHome(){LinearLayout c=col();c.setPadding(dp(8),dp(10),dp(8),0);
  c.addView(mono("favorites",11,DIM));
  List<App> fl=favs();for(int i=0;i<Math.min(sp.getInt("homecount",8),fl.size());i++)c.addView(favRow(fl.get(i),19,W));
  TextView all=mono("all apps  ›",13,VIOLET);all.setPadding(0,dp(14),0,dp(10));
  all.setOnClickListener(v->showDrawer());c.addView(all);return c;}
 View gridHome(){LinearLayout c=col();c.addView(mono("favorites",11,DIM));
  List<App> fl=favs();int n=Math.min(8,fl.size());
  for(int i=0;i<n;i+=4){LinearLayout r=row();r.setPadding(0,dp(10),0,0);
   for(int j=i;j<Math.min(i+4,n);j++){App a=fl.get(j);LinearLayout tile=col();tile.setGravity(Gravity.CENTER);
    tile.setBackground(glass(24));tile.setPadding(dp(6),dp(14),dp(6),dp(12));
    if(sp.getBoolean("favicons",true)){ImageView iv=new ImageView(this);iv.setImageDrawable(a.icon);
     tile.addView(iv,new LinearLayout.LayoutParams(dp(34),dp(34)));}
    else tile.addView(serif(initial(a),26,W));
    TextView lb=mono(low(a),10,DIM);lb.setMaxLines(1);lb.setEllipsize(TextUtils.TruncateAt.END);lb.setGravity(Gravity.CENTER);lb.setPadding(0,dp(8),0,0);tile.addView(lb);
    LinearLayout.LayoutParams tl=new LinearLayout.LayoutParams(0,-2,1f);tl.setMargins(dp(4),0,dp(4),0);
    tile.setLayoutParams(tl);tile.setOnClickListener(v->launch(a));
    tile.setOnLongClickListener(v->{customize(a);return true;});r.addView(tile);}
   c.addView(r);}
  TextView all=mono("swipe up  ·  all apps",11,FAINT);all.setGravity(Gravity.CENTER);all.setPadding(0,dp(16),0,dp(8));
  all.setOnClickListener(v->showDrawer());c.addView(all);return c;}
 View terminalHome(){LinearLayout c=col();c.setBackground(outline(0xFF07030F,LINE,22));
  c.setPadding(dp(18),dp(16),dp(18),dp(16));
  LinearLayout head=row();head.addView(sans("● ",12,PINK));head.addView(sans("● ",12,VIOLET));head.addView(sans("●",12,0xFF34D399));
  TextView ttl=mono("   sleek — zsh",11,DIM);head.addView(ttl);c.addView(head);
  c.addView(mono("cali@sleek:~$ whoami",13,VIOLET));
  TextView who=mono("cali · pixel 6 · oriole",13,W);who.setPadding(0,dp(6),0,dp(12));c.addView(who);
  c.addView(mono("cali@sleek:~$ ls ~/apps",13,VIOLET));
  List<App> fl=favs();for(int i=0;i<Math.min(8,fl.size());i+=2){LinearLayout r=row();r.setPadding(0,dp(10),0,0);
   for(int j=i;j<Math.min(i+2,fl.size());j++){App a=fl.get(j);
    LinearLayout cell=row();if(sp.getBoolean("favicons",false)){ImageView iv=new ImageView(this);iv.setImageDrawable(a.icon);
     LinearLayout.LayoutParams il=new LinearLayout.LayoutParams(dp(20),dp(20));il.rightMargin=dp(8);cell.addView(iv,il);}
    cell.addView(mono(low(a),14,W));cell.setOnClickListener(v->launch(a));
    cell.setOnLongClickListener(v->{customize(a);return true;});
    r.addView(cell,new LinearLayout.LayoutParams(0,-2,1f));}
   c.addView(r);}
  TextView cur=mono("cali@sleek:~$ █",13,PINK);cur.setPadding(0,dp(16),0,dp(4));c.addView(cur);
  TextView hint=mono("type to launch · swipe ↑ drawer",11,FAINT);hint.setOnClickListener(v->showDrawer());c.addView(hint);
  return c;}
 View widgetCard(String w,boolean compact){LinearLayout c=col();c.setBackground(glass(24));
  c.setPadding(dp(16),dp(12),dp(16),dp(12));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);c.setLayoutParams(lp);
  if(w.equals("clockdate")){c.addView(serif(new SimpleDateFormat("h:mm",Locale.US).format(new Date()),34,W));
   c.addView(mono(new SimpleDateFormat("EEEE  MMM  d",Locale.US).format(new Date()),12,DIM));}
  else if(w.equals("specs")){c.addView(mono("device specs",12,DIM));
   ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();
   ((ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mi);
   c.addView(mono(Build.MODEL.toLowerCase(Locale.US)+"  ·  "+Build.SUPPORTED_ABIS[0],14,W));
   c.addView(mono("ram "+(mi.availMem/1048576)+" / "+(mi.totalMem/1048576)+" mb free  ·  battery "+batteryPct()+"%",13,DIM));}
  else if(w.equals("screentime")){int opens=0;for(App a:apps)opens+=sp.getInt("count_"+a.pkg,0);
   c.addView(mono("screen time",12,DIM));c.addView(serif(opens+" opens",28,W));
   c.addView(mono("counted by sleek, on-device only",11,FAINT));}
  else if(w.equals("weather")){c.addView(mono("weather",12,DIM));
   c.addView(serif(sp.getString("weathertemp","—°"),30,W));
   c.addView(mono(sp.getString("weatherlabel","tap to set · opens weather app on long-press"),11,FAINT));
   c.setOnClickListener(v->editText("temperature","e.g. 53°",sp.getString("weathertemp",""),s->{sp.edit().putString("weathertemp",s).apply();showHome();}));
   c.setOnLongClickListener(v->{for(App a:apps)if(disp(a).toLowerCase().contains("weather")){launch(a);break;}return true;});}
  else if(w.equals("notes")){c.addView(mono("notes & memos",12,DIM));
   c.addView(sans(sp.getString("notes","tap to write"),15,W));
   c.setOnClickListener(v->editText("notes","write…",sp.getString("notes",""),s->{sp.edit().putString("notes",s).apply();showHome();}));}
  else if(w.equals("applist")){c.addView(mono("app list",12,DIM));
   List<App> fl=favs();for(int i=0;i<Math.min(5,fl.size());i++)c.addView(mono(low(fl.get(i)),14,W));}
  return c;}

 void glassDialog(View card){AlertDialog dlg=new AlertDialog.Builder(this).setView(card).create();
  dlg.show();if(dlg.getWindow()!=null){dlg.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
   dlg.getWindow().setLayout((int)(getResources().getDisplayMetrics().widthPixels*0.88f),-2);}}
 LinearLayout dialogCard(String title){LinearLayout card=col();
  card.setBackground(glass(28));card.setPadding(dp(20),dp(18),dp(20),dp(14));
  TextView head=mono("sleek",11,DIM);head.setLetterSpacing(0.14f);card.addView(head);
  TextView ttl=serif(title.toLowerCase(Locale.US),26,W);ttl.setPadding(0,dp(4),0,dp(10));card.addView(ttl);
  card.addView(hair(LINE));return card;}
 void menuDialog(String title,String[] opts,java.util.function.IntConsumer cb){
  LinearLayout card=dialogCard(title);ScrollView sv=new ScrollView(this);LinearLayout list=col();sv.addView(list);
  AlertDialog dlg=new AlertDialog.Builder(this).setView(card).create();
  for(int i=0;i<opts.length;i++){final int idx=i;LinearLayout r=row();r.setPadding(dp(2),dp(13),dp(2),dp(13));
   r.addView(mono(opts[i],15,W),new LinearLayout.LayoutParams(0,-2,1f));r.addView(mono("›",14,VIOLET));
   r.setOnClickListener(v->{dlg.dismiss();cb.accept(idx);});list.addView(r);list.addView(hair(LINE));}
  card.addView(sv,new LinearLayout.LayoutParams(-1,Math.min(dp(430),dp(52*opts.length+10))));
  dlg.show();if(dlg.getWindow()!=null){dlg.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
   dlg.getWindow().setLayout((int)(getResources().getDisplayMetrics().widthPixels*0.88f),-2);}}
 void editText(String title,String hint,String cur,java.util.function.Consumer<String> cb){
  LinearLayout card=dialogCard(title);
  EditText et=new EditText(this);et.setHint(hint);et.setText(cur);et.setTextColor(W);et.setHintTextColor(FAINT);
  et.setTypeface(POP);et.setBackground(outline(GLASS,LINE,14));et.setPadding(dp(14),dp(12),dp(14),dp(12));
  LinearLayout.LayoutParams el=new LinearLayout.LayoutParams(-1,-2);el.topMargin=dp(12);card.addView(et,el);
  AlertDialog dlg=new AlertDialog.Builder(this).setView(card).create();
  LinearLayout nav=row();nav.setPadding(0,dp(16),0,dp(4));
  TextView cancel=pill("cancel",false);cancel.setOnClickListener(v->dlg.dismiss());nav.addView(cancel);
  TextView save=pill("✓  save",true);save.setOnClickListener(v->{dlg.dismiss();cb.accept(et.getText().toString());});
  LinearLayout.LayoutParams sl2=new LinearLayout.LayoutParams(-2,-2);sl2.leftMargin=dp(10);nav.addView(save,sl2);
  card.addView(nav);dlg.show();
  if(dlg.getWindow()!=null){dlg.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
   dlg.getWindow().setLayout((int)(getResources().getDisplayMetrics().widthPixels*0.88f),-2);}}
 // ---------- edit mode ----------
 TextView pill(String s,boolean filled){TextView t=mono(s,14,W);t.setGravity(Gravity.CENTER);
  t.setPadding(dp(18),dp(9),dp(18),dp(9));
  t.setBackground(outline(filled?DEEP:GLASS,filled?VIOLET:LINE,elI("pills","shape",22)));
  t.setAlpha(elI("pills","opacity",100)/100f);return t;}
 void showEdit(){screen="edit";FrameLayout wrap=new FrameLayout(this);wrap.setBackgroundColor(bg());
  wrap.addView(new GridView2(this),new FrameLayout.LayoutParams(-1,-1));
  LinearLayout l=col();l.setPadding(dp(18),dp(56),dp(18),dp(18));
  LinearLayout top=row();TextView menu=pill("⌃  menu",false);menu.setOnClickListener(v->showEditMenu(l));
  top.addView(menu);Space s=new Space(this);top.addView(s,new LinearLayout.LayoutParams(0,-2,1f));
  TextView done=pill("✓  done",true);done.setOnClickListener(v->showHome());top.addView(done);l.addView(top);
  showEditMenu(l);
  Space spc=new Space(this);l.addView(spc,new LinearLayout.LayoutParams(-1,0,1f));
  // dimmed phone frame ghost
  LinearLayout ghost=col();ghost.setBackground(outline(Color.TRANSPARENT,0xFF666666,18));ghost.setAlpha(0.55f);
  LinearLayout gl=col();gl.setPadding(dp(46),dp(40),dp(16),dp(10));
  List<App> fl=favs();for(int i=0;i<Math.min(sp.getInt("homecount",8),fl.size());i++){
   TextView t=mono(low(fl.get(i)),16,DIM);t.setPadding(0,dp(9),0,dp(9));gl.addView(t);}
  ghost.addView(gl);
  int fw=(int)(getResources().getDisplayMetrics().widthPixels*sp.getInt("framew",52)/100f);
  LinearLayout holder=col();holder.setGravity(Gravity.CENTER_HORIZONTAL);
  holder.addView(ghost,new LinearLayout.LayoutParams(fw,dp(sp.getInt("frameh",430))));l.addView(holder);
  wrap.addView(l,new FrameLayout.LayoutParams(-1,-1));setRoot(wrap);}
 void showEditMenu(LinearLayout l){if(l.getChildCount()>1&&"editmenu".equals(l.getChildAt(1).getTag()))return;
  LinearLayout card=col();card.setTag("editmenu");card.setBackground(outline(CARD,VIOLET,18));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(280),-2);lp.topMargin=dp(12);card.setLayoutParams(lp);
  TextView head=mono("home screen",12,DIM);head.setPadding(dp(18),dp(14),dp(18),dp(12));head.setLetterSpacing(0.08f);
  card.addView(head);card.addView(hair(LINE));
  String[][] items={{"✦","customize"},{"▦","widgets"},{"▣","wallpaper"},{"◎","settings"},{"★","shortcuts"},{"✎","gestures"}};
  for(String[] it:items){LinearLayout r=row();r.setPadding(dp(18),dp(16),dp(18),dp(16));
   TextView ic=sans(it[0],17,W);ic.setPadding(0,0,dp(16),0);r.addView(ic);
   TextView tx=serif(it[1],21,W);r.addView(tx,new LinearLayout.LayoutParams(0,-2,1f));
   r.addView(mono("›",16,DIM));
   r.setOnClickListener(v->{if(it[1].equals("widgets"))showWidgets();
     else if(it[1].equals("wallpaper"))showWallpapers();
     else if(it[1].equals("customize"))showElements();
     else if(it[1].equals("shortcuts"))showShortcuts();
     else if(it[1].equals("gestures"))showSettings("home");
     else showSettings("look");});
   card.addView(r);}
  card.addView(hair(LINE));
  TextView foot=mono("sleeklauncher  v9.1.1",11,FAINT);foot.setPadding(dp(18),dp(12),dp(18),dp(14));foot.setLetterSpacing(0.08f);
  card.addView(foot);l.addView(card,1);}
 // ---------- widgets picker ----------
 void showWidgets(){screen="widgets";FrameLayout wrap=new FrameLayout(this);wrap.setBackgroundColor(bg());
  wrap.addView(new GridView2(this),new FrameLayout.LayoutParams(-1,-1));
  ScrollView sv=new ScrollView(this);LinearLayout l=col();l.setPadding(dp(20),dp(56),dp(20),dp(28));sv.addView(l);
  LinearLayout top=row();TextView back=pill("←",false);back.setOnClickListener(v->showEdit());top.addView(back);
  TextView title=serif("  widgets",30,W);top.addView(title,new LinearLayout.LayoutParams(0,-2,1f));l.addView(top);
  TextView sub=mono("hold to place  ·  tap + to add  ·  tap again to remove",11,DIM);
  sub.setPadding(0,dp(10),0,dp(4));l.addView(sub);
  LinearLayout tabs=row();tabs.setPadding(0,dp(10),0,dp(6));
  TextView t1=pill("sleek",true);tabs.addView(t1);
  TextView t2=pill("mail",false);t2.setOnClickListener(v->sleekToast("no mail widgets — sleek set only"));
  LinearLayout.LayoutParams tlp=new LinearLayout.LayoutParams(-2,-2);tlp.leftMargin=dp(8);tabs.addView(t2,tlp);l.addView(tabs);
  String[][] defs={{"applist","app list","5 × 6"},{"clockdate","clock / date","5 × 3"},
   {"specs","device specs","5 × 4"},{"screentime","screen time","8 × 5"},
   {"weather","weather","7 × 4"},{"notes","notes & memos","5 × 5"}};
  for(String[] d:defs){LinearLayout card=col();card.setBackground(glass(24));
   card.setPadding(dp(16),dp(14),dp(16),dp(14));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);card.setLayoutParams(lp);
   LinearLayout head=row();head.addView(serif(d[1],20,W),new LinearLayout.LayoutParams(0,-2,1f));
   head.addView(mono(d[2],12,DIM));
   boolean on=sp.getBoolean("widget_"+d[0],d[0].equals("applist"));
   TextView plus=mono(on?"✓":"+",20,on?W:DIM);plus.setPadding(dp(16),0,dp(4),0);head.addView(plus);
   card.addView(head);card.addView(hair(LINE));
   View preview=widgetCard(d[0],true);preview.setClickable(false);card.addView(preview);
   Runnable toggle=()->{sp.edit().putBoolean("widget_"+d[0],!sp.getBoolean("widget_"+d[0],d[0].equals("applist"))).apply();
     Toast.makeText(this,(sp.getBoolean("widget_"+d[0],false)?"placed: ":"removed: ")+d[1],0).show();showWidgets();};
   plus.setOnClickListener(v->toggle.run());
   card.setOnLongClickListener(v->{toggle.run();return true;});
   l.addView(card);}
  TextView done=pill("✓  done",true);done.setOnClickListener(v->showHome());
  LinearLayout.LayoutParams dl=new LinearLayout.LayoutParams(-2,-2);dl.topMargin=dp(20);dl.gravity=Gravity.RIGHT;
  done.setLayoutParams(dl);l.addView(done);
  wrap.addView(sv,new FrameLayout.LayoutParams(-1,-1));setRoot(wrap);}
 // ---------- drawer ----------
 List<App> drawerList=new ArrayList<>();ListView drawerLv;GridView drawerGv;TextView drawerLetter;
 void showDrawer(){screen="drawer";LinearLayout l=col();l.setPadding(dp(22),dp(52),dp(10),dp(14));l.setBackgroundColor(bg());
  LinearLayout head=row();head.setPadding(0,0,dp(12),0);
  head.addView(serif("all apps",30,W),new LinearLayout.LayoutParams(0,-2,1f));
  head.addView(mono(apps.size()+" apps",11,DIM));l.addView(head);
  LinearLayout searchBox=row();searchBox.setBackground(outline(GLASS,elColor("search",LINE),elI("search","shape",24)));
  searchBox.setPadding(dp(16),dp(2),dp(16),dp(2));
  LinearLayout.LayoutParams sbp=new LinearLayout.LayoutParams(-1,-2);sbp.topMargin=dp(12);sbp.rightMargin=dp(12);searchBox.setLayoutParams(sbp);
  searchBox.addView(mono("⌕  ",14,DIM));
  EditText search=new EditText(this);search.setHint("search apps");search.setTextSize(15);
  search.setTypeface(POP);search.setTextColor(W);search.setHintTextColor(FAINT);
  search.setBackground(null);search.setSingleLine(true);
  searchBox.addView(search,new LinearLayout.LayoutParams(0,-2,1f));l.addView(searchBox);
  HorizontalScrollView hsv=new HorizontalScrollView(this);hsv.setHorizontalScrollBarEnabled(false);
  LinearLayout chips=row();chips.setPadding(0,dp(12),dp(12),dp(8));
  for(String c:new String[]{"all","recent","work","leisure","social","media","tools","folders"}){
   TextView ch=pill(c,cat.equals(c));ch.setTextSize(12);ch.setPadding(dp(14),dp(6),dp(14),dp(6));
   ch.setOnClickListener(v->{cat=c;query="";showDrawer();});
   LinearLayout.LayoutParams cl=new LinearLayout.LayoutParams(-2,-2);cl.rightMargin=dp(8);chips.addView(ch,cl);}
  TextView plus=pill("+",false);plus.setOnClickListener(v->editFavorites());chips.addView(plus);
  hsv.addView(chips);l.addView(hsv);
  drawerList=filter();
  FrameLayout body=new FrameLayout(this);
  if(sp.getString("drawerstyle","list").equals("grid")){
   drawerGv=new GridView(this);drawerGv.setNumColumns(4);drawerGv.setHorizontalSpacing(dp(10));
   drawerGv.setVerticalSpacing(dp(10));drawerGv.setPadding(0,dp(6),dp(44),dp(10));
   drawerGv.setSelector(new ColorDrawable(Color.TRANSPARENT));
   drawerGv.setAdapter(new GridAdapter(drawerList));
   drawerGv.setOnItemClickListener((pp,v,i,id)->launch(drawerList.get(i)));
   drawerGv.setOnItemLongClickListener((pp,v,i,id)->{customize(drawerList.get(i));return true;});
   body.addView(drawerGv,new FrameLayout.LayoutParams(-1,-1));drawerLv=null;
   addRail(body);
  }else{
   drawerLv=new ListView(this);drawerLv.setDivider(new ColorDrawable(LINE));drawerLv.setDividerHeight(Math.max(1,dp(1)));
   drawerLv.setSelector(new ColorDrawable(0xFF1B0F33));drawerLv.setVerticalScrollBarEnabled(false);
   drawerLv.setPadding(0,0,dp(40),0);drawerLv.setClipToPadding(false);
   drawerLv.setAdapter(new DrawerAdapter(drawerList));
   drawerLv.setOnItemClickListener((pp,v,i,id)->launch(drawerList.get(i)));
   drawerLv.setOnItemLongClickListener((pp,v,i,id)->{customize(drawerList.get(i));return true;});
   body.addView(drawerLv,new FrameLayout.LayoutParams(-1,-1));drawerGv=null;
   addRail(body);
  }
  if(drawerList.isEmpty()){TextView em=mono(query.isEmpty()?"nothing here yet":"no match for \""+query+"\" — try initials",13,DIM);
   em.setGravity(Gravity.CENTER);body.addView(em,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER));}
  l.addView(body,new LinearLayout.LayoutParams(-1,0,1f));
  if(sp.getBoolean("scribble_drawer",false))l.addView(scribbleZone(90,"drawer"));
  LinearLayout foot=row();foot.setPadding(0,dp(8),dp(12),0);
  TextView home=mono("← home",13,DIM);home.setOnClickListener(v->showHome());foot.addView(home);
  Space sp2=new Space(this);foot.addView(sp2,new LinearLayout.LayoutParams(0,-2,1f));
  foot.addView(mono(sp.getString("drawerstyle","list").equals("grid")?"grid glass":"drag a–z to jump",11,FAINT));
  Space sp3=new Space(this);foot.addView(sp3,new LinearLayout.LayoutParams(0,-2,1f));
  TextView set=mono("settings ›",13,DIM);set.setOnClickListener(v->showSettings("drawer"));foot.addView(set);
  l.addView(foot);
  search.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){query=s.toString();drawerList=filter();
     if(drawerLv!=null)drawerLv.setAdapter(new DrawerAdapter(drawerList));
     if(drawerGv!=null)drawerGv.setAdapter(new GridAdapter(drawerList));
     if(sp.getBoolean("autoopen",false)&&drawerList.size()==1)launch(drawerList.get(0));}
   public void afterTextChanged(Editable s){}});
  setRoot(l);
  if(sp.getBoolean("keyboardauto",false)){search.requestFocus();
   ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(search,0);}}
 void addRail(FrameLayout body){RailView rail=new RailView(this);
  FrameLayout.LayoutParams rp=new FrameLayout.LayoutParams(dp(40),-1);rp.gravity=Gravity.RIGHT;
  body.addView(rail,rp);
  drawerLetter=serif("",54,W);drawerLetter.setGravity(Gravity.CENTER);
  drawerLetter.setBackground(outline(0xE62A1450,VIOLET,20));drawerLetter.setVisibility(View.GONE);
  FrameLayout.LayoutParams lp2=new FrameLayout.LayoutParams(dp(84),dp(84));lp2.gravity=Gravity.CENTER;
  body.addView(drawerLetter,lp2);}
 class RailView extends View{float touchY=-1;int active=-1;
  RailView(Context c){super(c);}
  protected void onDraw(Canvas cv){Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG);pt.setTypeface(POP);
   float step=getHeight()/26f;
   for(int i=0;i<26;i++){float cy=step*i+step/2;float scale=1f,shift=0f;int col=FAINT;
    if(active>=0){float d=Math.abs(i-active); // wave only during scrub
     scale=1f+Math.max(0f,1.15f-d*0.32f);shift=-dp(10)*Math.max(0f,1f-d*0.28f);
     col=d<0.5f?W:d<2.5f?DIM:FAINT;}
    pt.setTextSize(dp(11)*scale);pt.setColor(col);pt.setTextAlign(Paint.Align.CENTER);
    cv.drawText(String.valueOf((char)('A'+i)),getWidth()/2f+shift,cy+dp(4)*scale,pt);}}
  public boolean onTouchEvent(MotionEvent e){
   if(e.getAction()==MotionEvent.ACTION_DOWN||e.getAction()==MotionEvent.ACTION_MOVE){
    touchY=e.getY();int idx=Math.max(0,Math.min(25,(int)(touchY/getHeight()*26)));
    if(idx!=active){active=idx;char letter=(char)('A'+idx);
     if(drawerLetter!=null){drawerLetter.setText(String.valueOf(letter));drawerLetter.setVisibility(View.VISIBLE);}
     int best=-1;for(int i=0;i<drawerList.size();i++){String n=disp(drawerList.get(i)).toUpperCase(Locale.US);
       if(n.startsWith(String.valueOf(letter))){best=i;break;}
       if(best<0&&!n.isEmpty()&&n.charAt(0)>letter)best=i;}
     if(best>=0){if(drawerLv!=null)drawerLv.setSelection(best);
       if(drawerGv!=null)drawerGv.setSelection(best);}
     if(sp.getBoolean("haptics",true))try{((Vibrator)getSystemService(VIBRATOR_SERVICE)).vibrate(4);}catch(Exception ex){}}
    invalidate();return true;}
   if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){
    active=-1;touchY=-1;if(drawerLetter!=null)drawerLetter.setVisibility(View.GONE);invalidate();return true;}
   return true;}}
 class GridAdapter extends BaseAdapter{List<App> list;GridAdapter(List<App> l){list=l;}
  public int getCount(){return list.size();}public Object getItem(int i){return list.get(i);}public long getItemId(int i){return i;}
  public View getView(int i,View v,ViewGroup p){App a=list.get(i);LinearLayout tile=col();tile.setGravity(Gravity.CENTER);
   tile.setBackground(glass(24));tile.setPadding(dp(4),dp(14),dp(4),dp(11));
   String glyph=sp.getString("glyphs","monograms");
   if(glyph.equals("icons")){ImageView iv=new ImageView(MainActivity.this);iv.setImageDrawable(a.icon);
    tile.addView(iv,new LinearLayout.LayoutParams(dp(36),dp(36)));}
   else{TextView m=serif(initial(a),24,W);m.setGravity(Gravity.CENTER);
    m.setBackground(gradPill());m.setPadding(0,dp(6),0,dp(6));
    tile.addView(m,new LinearLayout.LayoutParams(dp(40),dp(40)));}
   TextView lb=mono(low(a),10,DIM);lb.setMaxLines(1);lb.setGravity(Gravity.CENTER);lb.setPadding(0,dp(8),0,0);
   tile.addView(lb);return tile;}}
 List<App> filter(){List<App> f=new ArrayList<>();Set<String> seen=new HashSet<>();
  for(App a:apps){if(hidden(a))continue;
   if(sp.getBoolean("hidedup",true)&&!seen.add(disp(a).toLowerCase()))continue;
   if(cat.equals("recent")&&sp.getLong("last_"+a.pkg,0)==0)continue;
   if(cat.equals("work")&&!category(a).equals("tools")&&!category(a).equals("finance")&&!category(a).equals("internet"))continue;
   if(cat.equals("leisure")&&!category(a).equals("media")&&!category(a).equals("games")&&!category(a).equals("social"))continue;
   if(!cat.equals("all")&&!cat.equals("recent")&&!cat.equals("work")&&!cat.equals("leisure")&&!cat.equals("folders")
     &&!category(a).equals(cat))continue;
   if(cat.equals("folders")&&sp.getString("folder_"+a.pkg,"").isEmpty())continue;
   if(!query.isEmpty()){String q=query.toLowerCase(Locale.US).trim();
     String ini="";for(String w:disp(a).toLowerCase(Locale.US).split("[^a-z0-9]+"))if(!w.isEmpty())ini+=w.charAt(0);
     if(!disp(a).toLowerCase(Locale.US).contains(q)&&!a.label.toLowerCase(Locale.US).contains(q)
       &&!a.pkg.toLowerCase(Locale.US).contains(q)&&!ini.startsWith(q.replace(" ","")))continue;}f.add(a);}
  if(cat.equals("recent"))Collections.sort(f,(x,y)->Long.compare(sp.getLong("last_"+y.pkg,0),sp.getLong("last_"+x.pkg,0)));
  if(sp.getString("drawersort","alpha").equals("frequent")&&cat.equals("all"))
   Collections.sort(f,(x,y)->sp.getInt("count_"+y.pkg,0)-sp.getInt("count_"+x.pkg,0));
  return f;}
 class DrawerAdapter extends BaseAdapter{List<App> list;DrawerAdapter(List<App> l){list=l;}
  public int getCount(){return list.size();}public Object getItem(int i){return list.get(i);}public long getItemId(int i){return i;}
  public View getView(int i,View v,ViewGroup p){App a=list.get(i);LinearLayout r=row();
   r.setPadding(dp(4),dp(13),dp(4),dp(13));
   String glyph=sp.getString("glyphs","monograms");
   if(glyph.equals("monograms")){String n=disp(a).toLowerCase(Locale.US).replaceAll("[^a-z0-9 ]","");
    String mono2=n.length()>=2?n.substring(0,2):n;
    TextView g=mono(mono2,13,DIM);g.setPadding(0,0,dp(22),0);r.addView(g);}
   else if(glyph.equals("icons")){ImageView iv=new ImageView(MainActivity.this);iv.setImageDrawable(a.icon);
    LinearLayout.LayoutParams il=new LinearLayout.LayoutParams(dp(26),dp(26));il.rightMargin=dp(16);r.addView(iv,il);}
   LinearLayout c=col();TextView name=mono(low(a),15,sp.getInt("color_"+a.pkg,W));name.setMaxLines(1);c.addView(name);
   if(sp.getBoolean("drawersub",false)){String folder=sp.getString("folder_"+a.pkg,"");
    c.addView(mono(category(a)+(folder.isEmpty()?"":"  ·  "+folder)+(fav(a)?"  ·  ★":""),10,FAINT));}
   r.addView(c,new LinearLayout.LayoutParams(0,-2,1f));
   if(fav(a))r.addView(mono("★",11,DIM));return r;}}
 void customize(App a){if(System.currentTimeMillis()-lastMenuAt<350)return;lastMenuAt=System.currentTimeMillis();
  String[] opts={"open","app shortcuts",fav(a)?"unfavorite ★":"favorite ★","add to folder…","rename / label",
   "customize this app…",hidden(a)?"unhide":"hide","split screen","app info","force stop (root)","uninstall"};
  menuDialog(low(a),opts,w->{
   if(w==0)launch(a);
   else if(w==1)appShortcuts(a);
   else if(w==2){sp.edit().putBoolean("fav_"+a.pkg,!fav(a)).apply();refreshScreen();}
   else if(w==3)editText("folder","folder name",sp.getString("folder_"+a.pkg,""),
     v->{sp.edit().putString("folder_"+a.pkg,v).apply();refreshScreen();});
   else if(w==4)editText("rename / label","name",disp(a),v->{sp.edit().putString("name_"+a.pkg,v).apply();loadApps();refreshScreen();});
   else if(w==5)showAppElement(a);
   else if(w==6){sp.edit().putBoolean("hide_"+a.pkg,!hidden(a)).apply();loadApps();refreshScreen();}
   else if(w==7)splitScreen(a);
   else if(w==8)startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
     android.net.Uri.parse("package:"+a.pkg)));
   else if(w==9)forceStop(a);
   else if(w==10){boolean sys=false;try{sys=(getPackageManager().getApplicationInfo(a.pkg,0).flags
      &ApplicationInfo.FLAG_SYSTEM)!=0;}catch(Exception ex){}
     if(sys){sleekToast("system app — disable it in app info");
      startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
       android.net.Uri.parse("package:"+a.pkg)));}
     else try{startActivity(new Intent(Intent.ACTION_DELETE,android.net.Uri.parse("package:"+a.pkg)));}
      catch(Exception ex){sleekToast("uninstall unavailable");}}});}
 void refreshScreen(){if(screen.equals("drawer"))showDrawer();else if(screen.equals("editfav"))editFavorites();else showHome();}
 void splitScreen(App a){try{Intent i=new Intent();i.setClassName(a.pkg,a.cls);
    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT|Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
    ActivityOptions o=ActivityOptions.makeBasic();
    int h=getResources().getDisplayMetrics().heightPixels,w2=getResources().getDisplayMetrics().widthPixels;
    o.setLaunchBounds(new Rect(0,h/2,w2,h));startActivity(i,o.toBundle());
    sleekToast("split: "+low(a)+" (bottom half if supported)");}
   catch(Exception ex){sleekToast("split not supported for "+low(a));launch(a);}}
 void forceStop(App a){new Thread(()->{boolean ok=false;
   try{java.lang.Process pr=Runtime.getRuntime().exec(new String[]{"su","-c","am force-stop "+a.pkg});
     ok=pr.waitFor()==0;}catch(Exception ex){}
   boolean f=ok;runOnUiThread(()->{if(f)sleekToast("force-stopped "+low(a));
     else{sleekToast("root unavailable — opening app info to force stop");
      startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        android.net.Uri.parse("package:"+a.pkg)));}});}).start();}
 void appShortcuts(App a){try{LauncherApps la=(LauncherApps)getSystemService(LAUNCHER_APPS_SERVICE);
    LauncherApps.ShortcutQuery q=new LauncherApps.ShortcutQuery();q.setPackage(a.pkg);
    q.setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC|LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST|LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED);
    List<ShortcutInfo> list=la.getShortcuts(q,android.os.Process.myUserHandle());
    if(list==null||list.isEmpty()){sleekToast("no shortcuts for "+low(a));return;}
    String[] names=new String[list.size()];
    for(int i=0;i<list.size();i++)names[i]=String.valueOf(list.get(i).getShortLabel());
    menuDialog(low(a)+" shortcuts",names,w->{
      try{la.startShortcut(list.get(w),null,null);}catch(Exception ex){sleekToast("shortcut failed");}});}
   catch(Exception ex){sleekToast("shortcuts unavailable: "+ex.getClass().getSimpleName());}}
 // ---------- singular customization ----------
 void showElements(){screen="elements";ScrollView sv=new ScrollView(this);
  LinearLayout l=col();l.setPadding(dp(22),dp(56),dp(22),dp(24));l.setBackgroundColor(bg());sv.addView(l);
  l.addView(serif("customize",32,W));
  TextView sub=mono("every element · size position color font opacity shape label icon",11,DIM);
  sub.setPadding(0,dp(8),0,dp(14));l.addView(sub);
  String[][] els={{"clock","clock","huge Poppins"},{"date","date","mono + pink dot"},{"hairline","hairline","violet rule"},
   {"frame","phone frame","glass outline"},{"list","app list","lowercase mono rows"},{"dot","pink dot","micro accent"},
   {"pills","pills / buttons","menu · done · chips"},{"search","drawer search","glass pill"},
   {"chips","drawer chips","categories"},{"card","settings card","violet glass"},{"widgets","widget cards","picker + home"}};
  for(String[] e:els){LinearLayout r=row();r.setPadding(0,dp(15),0,dp(15));
   LinearLayout c=col();c.addView(serif(e[1],21,W));c.addView(mono(e[2],11,FAINT));
   r.addView(c,new LinearLayout.LayoutParams(0,-2,1f));r.addView(mono("›",16,VIOLET));
   r.setOnClickListener(v->showElement(e[0],e[1]));l.addView(r);l.addView(hair(LINE));}
  TextView back=pill("←  home",false);back.setOnClickListener(v->showHome());
  LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-2,-2);bl.topMargin=dp(18);back.setLayoutParams(bl);l.addView(back);
  setRoot(sv);}
 void elRow(LinearLayout card,String title,String cur,Runnable act){
  LinearLayout r=row();r.setPadding(0,dp(14),0,dp(14));
  r.addView(serif(title,20,W),new LinearLayout.LayoutParams(0,-2,1f));
  r.addView(mono(cur+"  ›",13,DIM));r.setOnClickListener(v->act.run());
  card.addView(r);card.addView(hair(LINE));}
 void pickVal(String title,String[] opts,java.util.function.Consumer<String> cb){
  menuDialog(title,opts,w->cb.accept(opts[w]));}
 void showElement(String id,String title){screen="element";ScrollView sv=new ScrollView(this);
  LinearLayout l=col();l.setPadding(dp(22),dp(56),dp(22),dp(24));l.setBackgroundColor(bg());sv.addView(l);
  l.addView(serif(title,32,W));
  TextView sub=mono("singular customization · applies immediately",11,DIM);
  sub.setPadding(0,dp(8),0,dp(14));l.addView(sub);
  LinearLayout card=col();card.setBackground(glass(24));card.setPadding(dp(18),dp(6),dp(18),dp(10));l.addView(card);
  elRow(card,"size",String.valueOf(elI(id,"size",0)),()->pickVal("size offset",
    new String[]{"-8","-4","-2","0","+2","+4","+8","+12"},v->{sp.edit().putInt("el_"+id+"_size",Integer.parseInt(v)).apply();showElement(id,title);}));
  elRow(card,"position x",String.valueOf(elI(id,"x",0)),()->pickVal("position x dp",
    new String[]{"-24","-12","0","+12","+24","+48"},v->{sp.edit().putInt("el_"+id+"_x",Integer.parseInt(v)).apply();showElement(id,title);}));
  elRow(card,"position y",String.valueOf(elI(id,"y",0)),()->pickVal("position y dp",
    new String[]{"-24","-12","0","+12","+24","+48"},v->{sp.edit().putInt("el_"+id+"_y",Integer.parseInt(v)).apply();showElement(id,title);}));
  if(id.equals("frame"))elRow(card,"position",elS(id,"pos","center"),()->pickVal("frame position",
    new String[]{"left","center","right"},v->{sp.edit().putString("el_"+id+"_pos",v).apply();showElement(id,title);}));
  elRow(card,"color",colorName(elColor(id,0)),()->pickVal("color",
    new String[]{"white","violet","deep violet","pink","lavender","dim"},v->{
      int c=v.equals("violet")?VIOLET:v.equals("deep violet")?DEEP:v.equals("pink")?PINK:v.equals("lavender")?DIM:v.equals("dim")?FAINT:W;
      sp.edit().putInt("el_"+id+"_color",c).apply();showElement(id,title);}));
  elRow(card,"font",elS(id,"font","default"),()->pickVal("font",
    new String[]{"serif","mono","sans"},v->{sp.edit().putString("el_"+id+"_font",v).apply();showElement(id,title);}));
  elRow(card,"opacity",elI(id,"opacity",100)+"%",()->pickVal("opacity",
    new String[]{"30","50","70","85","100"},v->{sp.edit().putInt("el_"+id+"_opacity",Integer.parseInt(v)).apply();showElement(id,title);}));
  elRow(card,"shape / radius",String.valueOf(elI(id,"shape",22)),()->pickVal("corner radius dp",
    new String[]{"0","8","14","22","30"},v->{sp.edit().putInt("el_"+id+"_shape",Integer.parseInt(v)).apply();showElement(id,title);}));
  elRow(card,"label",elS(id,"label","").isEmpty()?"(auto)":elS(id,"label",""),()->
    editText("label","blank = auto",elS(id,"label",""),v->{sp.edit().putString("el_"+id+"_label",v).apply();showElement(id,title);}));
  elRow(card,"icon",elS(id,"icon","none"),()->pickVal("icon",
    new String[]{"none","dot","star","violet","monogram"},v->{sp.edit().putString("el_"+id+"_icon",v).apply();showElement(id,title);}));
  elRow(card,"reset this element","defaults",()->{SharedPreferences.Editor e=sp.edit();
    for(String k:new String[]{"size","x","y","pos","color","font","opacity","shape","label","icon"})e.remove("el_"+id+"_"+k);
    e.apply();showElement(id,title);});
  LinearLayout nav=row();nav.setPadding(0,dp(18),0,0);
  TextView back=pill("←  elements",false);back.setOnClickListener(v->showElements());nav.addView(back);
  TextView home=pill("✓  home",true);home.setOnClickListener(v->showHome());
  LinearLayout.LayoutParams hl=new LinearLayout.LayoutParams(-2,-2);hl.leftMargin=dp(10);nav.addView(home,hl);
  l.addView(nav);setRoot(sv);}
 String colorName(int c){return c==VIOLET?"violet":c==DEEP?"deep violet":c==PINK?"pink":c==DIM?"lavender":c==FAINT?"dim":c==0?"default":"white";}
 void showAppElement(App a){screen="appelement";ScrollView sv=new ScrollView(this);
  LinearLayout l=col();l.setPadding(dp(22),dp(56),dp(22),dp(24));l.setBackgroundColor(bg());sv.addView(l);
  l.addView(serif(low(a),32,W));
  TextView sub=mono("this app only · size position color font opacity shape label icon",11,DIM);
  sub.setPadding(0,dp(8),0,dp(14));l.addView(sub);
  LinearLayout card=col();card.setBackground(glass(24));card.setPadding(dp(18),dp(6),dp(18),dp(10));l.addView(card);
  elRow(card,"size",String.valueOf(sp.getInt("size_"+a.pkg,0)),()->pickVal("size offset",
    new String[]{"-4","-2","0","+2","+4","+8"},v->{sp.edit().putInt("size_"+a.pkg,Integer.parseInt(v)).apply();showAppElement(a);}));
  elRow(card,"position x",String.valueOf(sp.getInt("x_"+a.pkg,0)),()->pickVal("position x dp",
    new String[]{"-12","0","+12","+24"},v->{sp.edit().putInt("x_"+a.pkg,Integer.parseInt(v)).apply();showAppElement(a);}));
  elRow(card,"position y",String.valueOf(sp.getInt("y_"+a.pkg,0)),()->pickVal("position y dp",
    new String[]{"-6","0","+6","+12"},v->{sp.edit().putInt("y_"+a.pkg,Integer.parseInt(v)).apply();showAppElement(a);}));
  elRow(card,"color",colorName(sp.getInt("color_"+a.pkg,0)),()->pickVal("color",
    new String[]{"white","violet","pink","lavender"},v->{int c=v.equals("violet")?VIOLET:v.equals("pink")?PINK:v.equals("lavender")?DIM:W;
      sp.edit().putInt("color_"+a.pkg,c).apply();showAppElement(a);}));
  elRow(card,"font",sp.getString("font_"+a.pkg,"mono"),()->pickVal("font",
    new String[]{"serif","mono","sans"},v->{sp.edit().putString("font_"+a.pkg,v).putString("el_"+a.pkg+"_font",v).apply();showAppElement(a);}));
  elRow(card,"opacity",sp.getInt("opacity_"+a.pkg,100)+"%",()->pickVal("opacity",
    new String[]{"40","60","80","100"},v->{sp.edit().putInt("opacity_"+a.pkg,Integer.parseInt(v)).apply();showAppElement(a);}));
  elRow(card,"shape",sp.getString("shape_"+a.pkg,"text"),()->pickVal("shape",
    new String[]{"text","pill","glass"},v->{sp.edit().putString("shape_"+a.pkg,v).apply();showAppElement(a);}));
  elRow(card,"label",disp(a),()->editText("label","name",disp(a),
    v->{sp.edit().putString("name_"+a.pkg,v).apply();loadApps();showAppElement(a);}));
  elRow(card,"icon",sp.getString("icon_"+a.pkg,"none"),()->pickVal("icon",
    new String[]{"none","dot","star","violet"},v->{sp.edit().putString("icon_"+a.pkg,v).apply();showAppElement(a);}));
  TextView home=pill("✓  home",true);home.setOnClickListener(v->showHome());
  LinearLayout.LayoutParams hl=new LinearLayout.LayoutParams(-2,-2);hl.topMargin=dp(18);home.setLayoutParams(hl);l.addView(home);
  setRoot(sv);}
 // ---------- home long-press menu ----------
 void showHomeMenu(){if(System.currentTimeMillis()-lastMenuAt<700)return;lastMenuAt=System.currentTimeMillis();
  if(sp.getBoolean("lockhome",false)){sleekToast("home locked");return;}
  LinearLayout card=col();card.setBackground(outline(CARD,VIOLET,24));card.setPadding(dp(20),dp(18),dp(20),dp(14));
  TextView head=mono("home screen",12,DIM);head.setLetterSpacing(0.1f);card.addView(head);
  TextView ttl=serif("sleek",28,W);ttl.setPadding(0,dp(4),0,dp(12));card.addView(ttl);
  String[][] tiles={{"✦","customize"},{"◈","presets"},{"🎨","theme creator"},{"▦","widgets"},{"▣","wallpaper"},{"◎","settings"},{"★","shortcuts"},{"✎","scribble"},{"💬","toast"},{"⌂","layout"},{"⚙","gestures"},{"▤","facets"}};
  AlertDialog dlg=new AlertDialog.Builder(this).setView(card).create();
  for(int i=0;i<tiles.length;i+=2){LinearLayout r=row();
   for(int j=i;j<Math.min(i+2,tiles.length);j++){String[] t=tiles[j];
    LinearLayout tile=col();tile.setBackground(glass(20));tile.setPadding(dp(16),dp(16),dp(16),dp(16));
    tile.addView(sans(t[0],20,VIOLET));tile.addView(serif(t[1],20,W));
    LinearLayout.LayoutParams tl=new LinearLayout.LayoutParams(0,-2,1f);
    tl.setMargins(dp(4),dp(4),dp(4),dp(4));tile.setLayoutParams(tl);
    tile.setOnClickListener(v->{dlg.dismiss();
      if(t[1].equals("customize"))showElements();else if(t[1].equals("widgets"))showWidgets();
      else if(t[1].equals("wallpaper"))showWallpapers();else if(t[1].equals("settings"))showSettings("look");
      else if(t[1].equals("presets"))showPresets();else if(t[1].equals("theme creator"))showThemeCreator();
      else if(t[1].equals("scribble"))showScribbleSetup();else if(t[1].equals("toast"))showToastPresets();
      else if(t[1].equals("layout"))showSettings("home");
      else if(t[1].equals("facets")){sp.edit().putString("homestyle","facets").apply();showHome();}
      else if(t[1].equals("shortcuts"))showShortcuts();else showSettings("home");});
    r.addView(tile);}
   card.addView(r);}
  LinearLayout chips=row();chips.setPadding(0,dp(10),0,0);
  for(String hs:new String[]{"minimalclock","normal","minimal","tiling"}){TextView ch=pill(hs,hs.equals(sp.getString("homestyle","frame")));
   ch.setTextSize(12);ch.setPadding(dp(12),dp(6),dp(12),dp(6));
   ch.setOnClickListener(v->{sp.edit().putString("homestyle",hs).apply();dlg.dismiss();showHome();});
   LinearLayout.LayoutParams cl2=new LinearLayout.LayoutParams(-2,-2);cl2.rightMargin=dp(6);chips.addView(ch,cl2);}
  card.addView(chips);
  LinearLayout chips2=row();chips2.setPadding(0,dp(8),0,0);
  for(String ds:new String[]{"list a–z","grid glass"}){boolean on=ds.startsWith(sp.getString("drawerstyle","list"));
   TextView ch=pill(ds,on);ch.setTextSize(12);ch.setPadding(dp(12),dp(6),dp(12),dp(6));
   ch.setOnClickListener(v->{sp.edit().putString("drawerstyle",ds.startsWith("grid")?"grid":"list").apply();dlg.dismiss();showDrawer();});
   LinearLayout.LayoutParams cl3=new LinearLayout.LayoutParams(-2,-2);cl3.rightMargin=dp(6);chips2.addView(ch,cl3);}
  card.addView(chips2);
  TextView foot=mono("sleeklauncher  v9.1.1  ·  hold empty home = this menu",11,FAINT);
  foot.setPadding(0,dp(12),0,dp(4));card.addView(foot);
  dlg.show();
  if(dlg.getWindow()!=null){dlg.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
   dlg.getWindow().setLayout((int)(getResources().getDisplayMetrics().widthPixels*0.88f),-2);}}
 // ---------- settings ----------
 void showSettings(String t){tab=t;screen="settings";ScrollView sv=new ScrollView(this);sv.post(()->sv.scrollTo(0,settingsScrollY));
  sv.getViewTreeObserver().addOnScrollChangedListener(()->settingsScrollY=sv.getScrollY());
  LinearLayout l=col();l.setPadding(dp(20),dp(52),dp(20),dp(32));l.setBackgroundColor(bg());sv.addView(l);
  LinearLayout head=row();TextView back=pill("←",false);back.setOnClickListener(v->showHome());head.addView(back);
  head.addView(serif("  settings",34,W),new LinearLayout.LayoutParams(0,-2,1f));
  TextView search=pill("⌕ jump",false);search.setOnClickListener(v->menuDialog("jump to",new String[]{"look","home + gestures","drawer","themes + presets","scribble","system","customize elements","favorites","shortcuts","widgets","wallpaper","toast presets","theme creator"},w->{String[] d={"look","home","drawer","themes","scribble","system"};if(w<6)showSettings(d[w]);else if(w==6)showElements();else if(w==7)editFavorites();else if(w==8)showShortcuts();else if(w==9)showWidgets();else if(w==10)showWallpapers();else if(w==11)showToastPresets();else showThemeCreator();}));head.addView(search);l.addView(head);
  // segmented look/home/drawer/system
  LinearLayout seg=row();seg.setBackground(outline(GLASS,LINE,26));seg.setPadding(dp(4),dp(4),dp(4),dp(4));
  LinearLayout.LayoutParams sl=new LinearLayout.LayoutParams(-1,-2);sl.topMargin=dp(18);seg.setLayoutParams(sl);
  java.util.List<String> tabList=new ArrayList<>(java.util.Arrays.asList("look","home","drawer","themes","scribble","system"));
  if(rootDetected())tabList.add("root");
  for(String tb:tabList){
   String tabIcon=tb.equals("look")?"◐":tb.equals("home")?"⌂":tb.equals("drawer")?"▦":
     tb.equals("themes")?"🎨":tb.equals("scribble")?"✎":tb.equals("root")?"♛":"⚙";
   TextView c=mono(tabIcon+"\n"+tb,11,W);c.setGravity(Gravity.CENTER);c.setPadding(0,dp(8),0,dp(8));
   if(tb.equals(tab))c.setBackground(gradPill());
   c.setOnClickListener(v->{settingsScrollY=0;showSettings(tb);});
   seg.addView(c,new LinearLayout.LayoutParams(0,-2,1f));}
  l.addView(seg);
  LinearLayout card=col();card.setBackground(glass(24));card.setPadding(dp(18),dp(6),dp(18),dp(10));
  LinearLayout.LayoutParams cl=new LinearLayout.LayoutParams(-1,-2);cl.topMargin=dp(16);card.setLayoutParams(cl);
  if(tab.equals("look")){
   choiceRow(card,"theme","pure black · serif · mono","pureblack",new String[]{"pure black","soft black"},
     v->sp.edit().putBoolean("pureblack",v.equals("pure black")).apply());
   choiceRow(card,"clock font","huge serif, left","clockfont",new String[]{"serif","sans","monospace"},
     v->sp.edit().putString("clockfont",v).apply());
   intRow(card,"clock size","points","clocksize",new int[]{56,66,76,88,100});
   intRow(card,"hairline width","percent of screen","linew",new int[]{45,62,75,90});
   choiceRow(card,"date format","mono, spaced","datefmt",new String[]{"EEEE  MMM  d","EEE, MMM d","yyyy-MM-dd"},
     v->sp.edit().putString("datefmt",v).apply());
   toggleRow(card,"lowercase labels","dialer · messages · camera","lowercase",true);
   toggleRow(card,"e-ink mode","no animation, hard contrast","eink",false);
   toggleRow(card,"retro mode","dither overlay","retro",false);
   toggleRow(card,"animations","fade between screens","animations",true);
   intRow(card,"animation speed","8 / 8 is full","animspeed",new int[]{2,4,6,8});
   choiceRow(card,"accent","tiny only — white is default","accentname",new String[]{"white","violet","pink"},
     v->sp.edit().putString("accentname",v).putInt("accent",
       v.equals("violet")?0xFF8B5CF6:v.equals("pink")?0xFFFF4FA3:W).apply());
   sectionIn(card,"monet wallpaper coloring");
   choiceRow(card,"monet mode","off · accent only · full (glass/clock/bg)","monetmode",
     new String[]{"off","accent","full"},v->{sp.edit().putString("monetmode",v).apply();monetRescan(true,false,"settings");});
   choiceRow(card,"monet source","wallpaper colors · system dynamic","monetsource",
     new String[]{"wallpaper","system"},v->{sp.edit().putString("monetsource",v).apply();monetRescan(true,false,"settings");});
   toggleRow(card,"auto-detect wallpaper","watch for changes, rescan + apply live","monet_auto",true,
     ()->{if(monetAuto())monetRescan(true,false,"settings");});
   choiceRow(card,"monet color pick","smart dominant · literal most used · primary · vibrant","monetpick",
     new String[]{"smart dominant","most used","primary","vibrant"},
     v->{sp.edit().putString("monetpick",v).apply();monetRescan(true,false,"settings");});
   choiceRow(card,"monet wallpaper","home · lock · both wallpapers","monettarget",
     new String[]{"home","lock","both"},
     v->{sp.edit().putString("monettarget",v).apply();monetRescan(true,false,"settings");});
   toggleRow(card,"notify on monet update","toast when wallpaper color changes","monet_notify",true);
   intRow(card,"monet intensity","percent blend toward wallpaper color","monetintensity",new int[]{25,50,75,100});
   toggleRow(card,"monet tints glass","card borders + dock (full mode)","monet_glass",true);
   toggleRow(card,"monet tints clock","clock text (full mode)","monet_clock",true);
   toggleRow(card,"monet tints background","animated bg colors (full mode)","monet_bg",true);
   navRow(card,"re-scan wallpaper now","detected "+monetReadout()+" · tap to rescan most-used color",()->{
     monetRescan(true,false,"manual");
     sleekToast("monet · "+monetReadout());showSettings("look");});
   toggleRow(card,"wallpaper visible","show system wallpaper behind home","wallpaper_visible",false);
   navRow(card,"wallpaper","black, gradients, system picker",()->showWallpapers());
   toggleRow(card,"floating dock","glass dock on home","dock",true);
   toggleRow(card,"glance card","battery + app count glass card","glance",true);
   toggleRow(card,"search pill","glass search pill on home","searchpill",true);
   toggleRow(card,"pink micro-dot","tiny, next to date","pinkdot",true);
   sectionIn(card,"status icons + clock");
   toggleRow(card,"custom status icons","battery + wifi on home, hold to edit","statusicons",true);
   choiceRow(card,"battery icon","pill · ring · bar · segmented…","batterystyle",BATTERY_STYLES,
     v->sp.edit().putString("batterystyle",v).apply());
   choiceRow(card,"wifi icon","arcs · bars · dot · text","wifistyle",WIFI_STYLES,
     v->sp.edit().putString("wifistyle",v).apply());
   choiceRow(card,"status position","left · right","statuspos",new String[]{"right","left"},
     v->sp.edit().putString("statuspos",v).apply());
   toggleRow(card,"clock in status row","small time next to icons","statusclock",false);
   navRow(card,"clock + date presets",CLOCK_PRESETS.length+" presets · stacked · mono · huge…",()->showClockPresets());
   sectionIn(card,"animated background + toast");
   choiceRow(card,"animated background","aurora · wireframe · starfield…","bgpreset",BG_PRESETS,
     v->sp.edit().putString("bgpreset",v).apply());
   intRow(card,"background intensity","percent","bgintensity",new int[]{20,40,55,75,100});
   intRow(card,"background speed","percent","bgspeed",new int[]{40,70,100,140,200});
   navRow(card,"toast presets",TOAST_PRESETS.length+" animated + calm, tap to preview",()->showToastPresets());
   toggleRow(card,"toast animation","off = calm fade only","toastanimated",true);
   intRow(card,"toast duration","ms","toastduration",new int[]{1400,2200,3200,4500});
   navRow(card,"presets",LAUNCHER_PRESETS.length+" full layouts",()->showPresets());
   navRow(card,"theme creator","live preview + 3 slots",()->showThemeCreator());
   navRow(card,"customize each element","size · position · color · font · opacity · shape · label · icon",()->showElements());
  }else if(tab.equals("home")){
   choiceRow(card,"home style","minimal clock default · normal 6×6 · text · tiling · facets…","homestyle",
     new String[]{"minimalclock","normal","minimal","mango","tiling","facets","frame","list","grid","terminal"},v->sp.edit().putString("homestyle",v).apply());
   choiceRow(card,"clock alignment","left · center · right, any preset","clockalign",
     new String[]{"left","center","right"},v->sp.edit().putString("clockalign",v).apply());
   navRow(card,"presets",LAUNCHER_PRESETS.length+" full layouts, never locked",()->showPresets());
   intRow(card,"grid columns","normal layout","gridcols",new int[]{4,5,6,7});
   intRow(card,"grid rows","normal layout","gridrows",new int[]{4,5,6,7,8});
   intRow(card,"icon size","dp","iconsize",new int[]{34,40,46,54,62});
   toggleRow(card,"icon labels","under grid icons","showlabels",true);
   choiceRow(card,"clock style","inline · stacked 12/50 · mono","clockstyle",
     new String[]{"inline","stacked","mono"},v->sp.edit().putString("clockstyle",v).apply());
   toggleRow(card,"icons next to favorites","real app icons on home list","favicons",false);
   toggleRow(card,"show clock","huge Poppins","showclock",true);
   toggleRow(card,"show date","Poppins under hairline","showdate",true);
   toggleRow(card,"battery in date","percent after date","showbattery",false);
   toggleRow(card,"24-hour clock","13:35 instead of 1:35","clock24",false);
   intRow(card,"apps in frame","lowercase mono list","homecount",new int[]{5,6,7,8,9,10});
   intRow(card,"frame width","percent of screen","framew",new int[]{44,52,60,72,88});
   intRow(card,"frame height","dp","frameh",new int[]{340,400,430,480,540});
   intRow(card,"frame corners","radius dp","frameradius",new int[]{0,10,18,26});
   intRow(card,"list text size","mono points","textsize",new int[]{14,16,17,19,21});
   intRow(card,"list spacing","row padding dp","rowpad",new int[]{5,7,9,12,15});
   navRow(card,"customize each element","clock · date · frame · list · drawer · pills…",()->showElements());
   navRow(card,"edit favorites","tap to toggle ★",()->editFavorites());
   navRow(card,"shortcuts","add · remove · reorder",()->showShortcuts());
   navRow(card,"widgets","hold to place cards",()->showWidgets());
   toggleRow(card,"suggested apps","frequent, dimmed, in frame","suggestions",false);
   toggleRow(card,"lock home","long-press does nothing","lockhome",false);
   toggleRow(card,"hide status bar","fullscreen home","hidestatus",false);
   sectionIn(card,"gestures");
   for(String dir:new String[]{"up","down","left","right"})
    choiceRow(card,"swipe "+dir,"on empty home","swipe_"+dir,
      new String[]{"drawer","search","notifications","edit","widgets","settings","scribble","none"},
      v->sp.edit().putString("swipe_"+dir,v).apply());
   choiceRow(card,"double-tap","on empty home","doubletap",
     new String[]{"drawer","search","notifications","edit","widgets","settings","scribble","none"},
     v->sp.edit().putString("doubletap",v).apply());
   toggleRow(card,"gesture drawing","draw a letter to open","scribble_enabled",false);
   navRow(card,"scribble canvas","draw letter A–Z",()->showScribble());
   toggleRow(card,"mindful pause","3s before social apps","focusdelay",false);
   toggleRow(card,"haptics","tiny buzz on launch","haptics",true);
  }else if(tab.equals("drawer")){
   choiceRow(card,"layout","list a–z wave rail · grid glass tiles","drawerstyle",new String[]{"list","grid"},
     v->sp.edit().putString("drawerstyle",v).apply());
   choiceRow(card,"display style","names only, or with sub","drawerdisplay",new String[]{"names","names + sub"},
     v->sp.edit().putBoolean("drawersub",v.contains("sub")).putString("drawerdisplay",v).apply());
   choiceRow(card,"glyphs","two-letter monograms","glyphs",new String[]{"monograms","icons","none"},
     v->sp.edit().putString("glyphs",v).apply());
   choiceRow(card,"shape","search + chips","drawershape",new String[]{"rounded","square"},
     v->sp.edit().putString("drawershape",v).apply());
   choiceRow(card,"folders","long-press app to folder","folderstyle",new String[]{"pill","list"},
     v->sp.edit().putString("folderstyle",v).apply());
   choiceRow(card,"sort","a–z or frequent first","drawersort",new String[]{"alpha","frequent"},
     v->sp.edit().putString("drawersort",v).apply());
   toggleRow(card,"hide duplicate apps","same name twice","hidedup",true);
   toggleRow(card,"hide \"recent\" page","chip still shows, empty","hiderecent",false);
   toggleRow(card,"open keyboard automatically","in drawer search","keyboardauto",false);
   toggleRow(card,"auto-open single result","search narrows to one","autoopen",false);
   navRow(card,"open drawer","see it",()->showDrawer());
   navRow(card,"unhide all apps","bring everything back",()->{
     SharedPreferences.Editor e=sp.edit();for(App a:apps)e.remove("hide_"+a.pkg);e.apply();
     sleekToast("unhidden");});
  }else if(tab.equals("themes")){
   navRow(card,"presets",LAUNCHER_PRESETS.length+" full layouts · Minimal Clock default · Tiling Glow · Text List…",()->showPresets());
   navRow(card,"theme creator","live preview · accent · background · grid · toast · 3 slots",()->showThemeCreator());
   navRow(card,"toast presets",TOAST_PRESETS.length+" presets, animated + calm",()->showToastPresets());
   choiceRow(card,"animated background","behind home, smooth loop","bgpreset",BG_PRESETS,
     v->sp.edit().putString("bgpreset",v).apply());
   intRow(card,"background intensity","percent","bgintensity",new int[]{20,40,55,75,100});
   intRow(card,"background speed","percent","bgspeed",new int[]{40,70,100,140,200});
   sectionIn(card,"simple themes (recolor only)");
   choiceRow(card,"accent","one accent, never a flood","accentname",
     new String[]{"violet","pink","cyan","teal","lime","coral","white"},v->{
       int c=v.equals("pink")?PINK:v.equals("cyan")?0xFF22D3EE:v.equals("teal")?0xFF2DD4BF
         :v.equals("lime")?0xFFA3E635:v.equals("coral")?0xFFFF7A59:v.equals("white")?W:VIOLET;
       sp.edit().putString("accentname",v).putInt("accent",c).apply();});
   toggleRow(card,"pure black","AMOLED","pureblack",true);
   toggleRow(card,"pink micro-dot","tiny, next to date","pinkdot",true);
   navRow(card,"customize each element","size · position · color · font · opacity · shape",()->showElements());
   navRow(card,"wallpaper","gradients + system picker",()->showWallpapers());
  }else if(tab.equals("scribble")){
   navRow(card,"scribble setup","shortcuts · zones · heads-up",()->showScribbleSetup());
   toggleRow(card,"show on home","drawing zone at bottom of home","scribble_home",false);
   toggleRow(card,"show on app drawer","drawing zone at bottom of drawer","scribble_drawer",false);
   toggleRow(card,"auto-open on lift","recognize when finger lifts","scribble_auto",true);
   toggleRow(card,"gesture drawing","swipes can open scribble","scribble_enabled",false);
   intRow(card,"stroke width","dp","scribblewidth",new int[]{3,5,7,10});
   choiceRow(card,"stroke color","ink","scribblecolorname",new String[]{"sky","pink","violet","lime","white"},
     v->sp.edit().putString("scribblecolorname",v).putInt("scribblecolor",
       v.equals("pink")?PINK:v.equals("violet")?VIOLET:v.equals("lime")?0xFFA3E635:v.equals("white")?W:0xFF93C5FD).apply());
   navRow(card,"draw now","full-screen canvas",()->showScribble());
   navRow(card,"add shortcut","draw symbol → app/action",()->showScribbleAdd());
  }else if(tab.equals("root")){
   sectionIn(card,"root · resurrection remix / custom rom");
   navRow(card,"root status","su -c id · tap to test",()->runRoot("root","id"));
   navRow(card,"open SleekGisk / Magisk","root manager",()->{
     try{getPackageManager().getPackageInfo("com.sleekmagisk.app",0);openPkg("com.sleekmagisk.app","SleekGisk");}
     catch(Exception e){openPkg("com.topjohnwu.magisk","Magisk");}});
   navRow(card,"RR / Lineage parts","custom rom settings",()->{
     String[] cands={"org.lineageos.lineageparts","com.resurrection.remix","org.resurrectionremix.settings"};
     boolean opened=false;
     for(String pk:cands){Intent i=getPackageManager().getLaunchIntentForPackage(pk);
       if(i!=null){startActivity(i);opened=true;break;}}
     if(!opened)try{startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));}
       catch(Exception e){sleekToast("rom settings not found");}});
   sectionIn(card,"power");
   navRow(card,"reboot","normal reboot",()->confirmRoot("reboot","Reboot now?","reboot"));
   navRow(card,"reboot recovery","OrangeFox / TWRP / stock",()->confirmRoot("recovery","Reboot to recovery?","reboot recovery"));
   navRow(card,"reboot bootloader","fastboot",()->confirmRoot("bootloader","Reboot to bootloader?","reboot bootloader"));
   navRow(card,"soft reboot","restart system server only",()->confirmRoot("soft reboot","Soft reboot?","setprop ctl.restart zygote"));
   sectionIn(card,"system tweaks");
   choiceRow(card,"animation scale","window/transition/animator","animscale",new String[]{"0.5","1","1.5","off"},
     v->{String val=v.equals("off")?"0":v;
       runRoot("animation scale","settings put global window_animation_scale "+val+
         "; settings put global transition_animation_scale "+val+
         "; settings put global animator_duration_scale "+val);});
   choiceRow(card,"immersive mode","hide status/nav bars","immersive",new String[]{"off","status","nav","both"},
     v->{String val=v.equals("off")?"null":v.equals("status")?"immersive.status=*":
         v.equals("nav")?"immersive.navigation=*":"immersive.full=*";
       runRoot("immersive","settings put global policy_control "+val);});
   navRow(card,"trim caches","pm trim-caches 999G",()->runRoot("trim caches","pm trim-caches 999999999999"));
   navRow(card,"screenshot to Download","screencap via root",()->runRoot("screenshot",
     "screencap -p /sdcard/Download/sleek-shot-$(date +%s).png"));
   navRow(card,"dump logcat","Download/sleek-logcat.txt",()->runRoot("logcat",
     "logcat -d > /sdcard/Download/sleek-logcat.txt"));
   navRow(card,"backup launcher prefs","Download/sleek-launcher-prefs.xml",()->runRoot("backup",
     "cp /data/data/com.sleeklauncher.minimal/shared_prefs/sleek2.xml /sdcard/Download/sleek-launcher-prefs.xml"));
   sectionIn(card,"kernel / selinux");
   navRow(card,"cpu governor info","current governor",()->runRoot("governor",
     "cat /sys/devices/system/cpu/cpu0/cpufreq/scaling_governor"));
   choiceRow(card,"set cpu governor","all cores · confirm first","governor",
     new String[]{"schedutil","performance","powersave","ondemand"},
     v->confirmRoot("governor","Set CPU governor to "+v+" on all cores?",
       "for f in /sys/devices/system/cpu/cpu*/cpufreq/scaling_governor; do echo "+v+" > $f; done"));
   navRow(card,"selinux status","getenforce",()->runRoot("selinux","getenforce"));
   choiceRow(card,"selinux mode","permissive is less safe","selinuxmode",new String[]{"enforcing","permissive"},
     v->confirmRoot("selinux","Set SELinux "+v+"?","setenforce "+(v.equals("permissive")?"0":"1")));

   sectionIn(card,"display (root)");
   choiceRow(card,"peak refresh rate","force 60 / 90 / 120Hz","peakrefresh",new String[]{"60","90","120","auto"},
     v->runRoot("refresh rate",v.equals("auto")
       ?"settings delete system peak_refresh_rate; settings delete system min_refresh_rate"
       :"settings put system peak_refresh_rate "+v+".0; settings put system min_refresh_rate "+v+".0"));
   toggleRow(card,"disable HW overlays","fix compositor glitches · resets on reboot","hwoverlays",false);
   navRow(card,"apply HW overlay setting","service call SurfaceFlinger 1008",()->runRoot("HW overlays",
     "service call SurfaceFlinger 1008 i32 "+(sp.getBoolean("hwoverlays",false)?"1":"0")));
   choiceRow(card,"font scale","system-wide","fontscale",new String[]{"0.85","1.0","1.15","1.3"},
     v->runRoot("font scale","settings put system font_scale "+v));
   choiceRow(card,"screen timeout","ms","screentimeout",new String[]{"30000","60000","120000","600000","2147483647"},
     v->runRoot("screen timeout","settings put system screen_off_timeout "+v));
   toggleRow(card,"stay awake plugged in","developer option","stayawake",false);
   navRow(card,"apply stay awake","settings put global stay_on_while_plugged_in",()->runRoot("stay awake",
     "settings put global stay_on_while_plugged_in "+(sp.getBoolean("stayawake",false)?"3":"0")));
   choiceRow(card,"density (dpi)","wm density · reset = stock","density",new String[]{"reset","360","400","440","480"},
     v->confirmRoot("density","Set density "+v+"? UI will resize.","wm density "+v));
   navRow(card,"reset display size+density","wm size/density reset",()->runRoot("display reset","wm size reset; wm density reset"));
   sectionIn(card,"network (root)");
   navRow(card,"wifi on/off","svc wifi",()->menuDialog("wifi",new String[]{"enable","disable"},
     w->runRoot("wifi","svc wifi "+(w==0?"enable":"disable"))));
   navRow(card,"mobile data on/off","svc data",()->menuDialog("mobile data",new String[]{"enable","disable"},
     w->runRoot("data","svc data "+(w==0?"enable":"disable"))));
   navRow(card,"airplane mode","settings + broadcast",()->menuDialog("airplane",new String[]{"on","off"},
     w->runRoot("airplane","settings put global airplane_mode_on "+(w==0?"1":"0")+
       "; am broadcast -a android.intent.action.AIRPLANE_MODE --ez state "+(w==0?"true":"false"))));
   choiceRow(card,"private DNS","off · auto · cloudflare · google","privatedns",
     new String[]{"off","auto","cloudflare","google"},v->runRoot("private DNS",
       v.equals("off")?"settings put global private_dns_mode off":
       v.equals("auto")?"settings put global private_dns_mode opportunistic":
       "settings put global private_dns_mode hostname; settings put global private_dns_specifier "+
         (v.equals("cloudflare")?"one.one.one.one":"dns.google")));
   navRow(card,"captive portal off","no connectivity checks",()->runRoot("captive portal",
     "settings put global captive_portal_mode 0"));
   navRow(card,"flush DNS / restart netd","ndc resolver flushdefaultif",()->runRoot("dns flush",
     "ndc resolver flushdefaultif || cmd connectivity flush-dns-cache || true"));
   sectionIn(card,"performance (root)");
   navRow(card,"drop caches","sync + drop_caches",()->runRoot("drop caches","sync; echo 3 > /proc/sys/vm/drop_caches"));
   navRow(card,"fstrim data+cache","trim flash storage",()->runRoot("fstrim","fstrim -v /data; fstrim -v /cache || true"));
   navRow(card,"dexopt all apps","cmd package compile -a · slow",()->confirmRoot("dexopt",
     "Compile all apps? Can take minutes, phone may lag.","cmd package compile -a -m speed-profile -f"));
   navRow(card,"clear all app caches","pm trim-caches",()->runRoot("clear caches","pm trim-caches 999999999999"));
   choiceRow(card,"GPU renderer","skiagl / skiavk · reboot to apply","gpurenderer",new String[]{"skiagl","skiavk"},
     v->runRoot("gpu renderer","setprop debug.hwui.renderer "+v));
   navRow(card,"thermal status","dumpsys thermalservice",()->runRoot("thermal","dumpsys thermalservice | head -20"));
   navRow(card,"cpu freq info","scaling cur/min/max",()->runRoot("cpu freq",
     "cat /sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq; cat /sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq"));
   navRow(card,"io scheduler info","block scheduler",()->runRoot("io scheduler","cat /sys/block/sda/queue/scheduler || cat /sys/block/mmcblk0/queue/scheduler"));
   sectionIn(card,"battery (root)");
   navRow(card,"battery dump","level · health · temp",()->runRoot("battery","dumpsys battery | head -25"));
   navRow(card,"reset battery stats","dumpsys batterystats --reset",()->runRoot("battery stats","dumpsys batterystats --reset"));
   navRow(card,"fake battery level","testing · reset after",()->menuDialog("battery level",
     new String[]{"15","50","85","100","reset"},w->{String[] lv={"15","50","85","100","reset"};
       runRoot("battery level",lv[w].equals("reset")?"dumpsys battery reset":"dumpsys battery set level "+lv[w]);}));
   sectionIn(card,"apps (root)");
   navRow(card,"freeze app…","pm disable-user",()->pickApp(a->confirmRoot("freeze",
     "Freeze "+low(a)+"? It disappears until unfrozen.","pm disable-user --user 0 "+a.pkg)));
   navRow(card,"unfreeze app…","pm enable",()->pickApp(a->runRoot("unfreeze","pm enable "+a.pkg)));
   navRow(card,"force stop app…","am force-stop",()->pickApp(a->runRoot("force stop","am force-stop "+a.pkg)));
   navRow(card,"clear app data…","pm clear · destructive",()->pickApp(a->confirmRoot("clear data",
     "Clear ALL data for "+low(a)+"?","pm clear "+a.pkg)));
   navRow(card,"grant all permissions…","pm grant -g (best effort)",()->pickApp(a->runRoot("grant",
     "pm grant -g "+a.pkg+" 2>/dev/null; appops set "+a.pkg+" MANAGE_EXTERNAL_STORAGE allow 2>/dev/null; true")));
   sectionIn(card,"rr / rom extras (root)");
   navRow(card,"QS tiles editor","quick settings tiles",()->{try{
       startActivity(new Intent("android.settings.QS_TILE_PREFERENCES"));}
     catch(Exception e){try{startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));}
       catch(Exception e2){sleekToast("QS editor not found");}}});
   navRow(card,"developer options","android settings",()->{try{
       startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));}
     catch(Exception e){sleekToast("dev options not found");}});
   toggleRow(card,"show touches","pointer dot on screen","showtouches",false);
   navRow(card,"apply show touches","settings put system show_touches",()->runRoot("show touches",
     "settings put system show_touches "+(sp.getBoolean("showtouches",false)?"1":"0")));
   toggleRow(card,"pointer location","coords overlay","pointerloc",false);
   navRow(card,"apply pointer location","settings put system pointer_location",()->runRoot("pointer location",
     "settings put system pointer_location "+(sp.getBoolean("pointerloc",false)?"1":"0")));
   navRow(card,"navbar on/off (prop)","qemu.hw.mainkeys · reboot",()->menuDialog("navbar",
     new String[]{"show","hide"},w->confirmRoot("navbar","Set navbar "+(w==0?"shown":"hidden")+"? Reboot to apply.",
       "setprop qemu.hw.mainkeys "+(w==0?"0":"1"))));
   navRow(card,"hosts adblock on","backup + blocklist hosts",()->confirmRoot("hosts",
     "Replace /system/etc/hosts with a small adblock list? Original backed up to Download.",
     "cp /system/etc/hosts /sdcard/Download/hosts.bak; mount -o remount,rw /system 2>/dev/null; "+
     "printf '127.0.0.1 localhost\\n0.0.0.0 ads.doubleclick.net\\n0.0.0.0 pagead2.googlesyndication.com\\n0.0.0.0 adservice.google.com\\n' > /system/etc/hosts; chmod 644 /system/etc/hosts"));
   navRow(card,"hosts restore","from Download/hosts.bak",()->runRoot("hosts restore",
     "mount -o remount,rw /system 2>/dev/null; cp /sdcard/Download/hosts.bak /system/etc/hosts; chmod 644 /system/etc/hosts"));
   sectionIn(card,"backup / debug (root)");
   navRow(card,"list magisk modules","/data/adb/modules",()->runRoot("modules","ls /data/adb/modules"));
   navRow(card,"backup boot image","dd boot_a/b to Download",()->confirmRoot("backup boot",
     "Copy current slot boot image to Download? ~64MB.",
     "SLOT=$(getprop ro.boot.slot_suffix); dd if=/dev/block/by-name/boot$SLOT of=/sdcard/Download/boot-backup$SLOT.img bs=4M; ls -l /sdcard/Download/boot-backup$SLOT.img"));
   navRow(card,"backup vendor_boot","dd to Download",()->confirmRoot("backup vendor_boot",
     "Copy current slot vendor_boot to Download?",
     "SLOT=$(getprop ro.boot.slot_suffix); dd if=/dev/block/by-name/vendor_boot$SLOT of=/sdcard/Download/vendor_boot-backup$SLOT.img bs=4M; ls -l /sdcard/Download/vendor_boot-backup$SLOT.img"));
   navRow(card,"dmesg to Download","kernel log",()->runRoot("dmesg","dmesg > /sdcard/Download/sleek-dmesg.txt"));
   navRow(card,"bugreport to Download","slow · full report",()->confirmRoot("bugreport",
     "Generate full bugreport? Takes a while.","bugreportz -p /sdcard/Download/sleek-bugreport.zip || bugreport > /sdcard/Download/sleek-bugreport.txt"));
   navRow(card,"adb over wifi on","port 5555",()->runRoot("adb wifi","setprop service.adb.tcp.port 5555; stop adbd; start adbd"));
   navRow(card,"adb over wifi off","usb only",()->runRoot("adb wifi off","setprop service.adb.tcp.port -1; stop adbd; start adbd"));
   navRow(card,"reboot safe mode","modules off next boot",()->confirmRoot("safe mode",
     "Reboot into safe mode?","setprop persist.sys.safemode 1; reboot"));
   toggleRow(card,"always show root tab","even if root not detected","root_forceshow",false);
  }else{
   navRow(card,"default home app","android settings ›",()->{
     try{startActivity(new Intent(android.provider.Settings.ACTION_HOME_SETTINGS));}
     catch(Exception e){sleekToast("open android settings › apps › default apps");}});
   toggleRow(card,"show root tab","RR/custom ROM root tools","root_forceshow",false);
   navRow(card,"language","follows android",()->
     sleekToast("language follows android settings"));
   navRow(card,"replay setup","calm defaults again",()->{applyCalm();showHome();});
   navRow(card,"export settings","copy to clipboard",()->{
     StringBuilder sb=new StringBuilder();
     for(Map.Entry<String,?> e:sp.getAll().entrySet())sb.append(e.getKey()).append("=").append(e.getValue()).append("\n");
     ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("sleek",sb.toString()));
     sleekToast("copied");});
   navRow(card,"import settings","from clipboard",()->{
     try{String txt=((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).getPrimaryClip().getItemAt(0).getText().toString();
      SharedPreferences.Editor e=sp.edit();
      for(String line:txt.split("\n")){int i=line.indexOf("=");if(i<1)continue;
       String k=line.substring(0,i),val=line.substring(i+1);
       if(val.equals("true")||val.equals("false"))e.putBoolean(k,Boolean.parseBoolean(val));
       else try{e.putInt(k,Integer.parseInt(val));}catch(Exception ex){e.putString(k,val);}}
      e.apply();sleekToast("imported");showHome();
     }catch(Exception e){sleekToast("import failed");}});
   navRow(card,"report a bug","copies a report stub",()->{
     ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(
       ClipData.newPlainText("sleek","Cali's Muse Bug Report: sleeklauncher v9.1.1 — "));
     sleekToast("stub copied — paste it to muse");});
   navRow(card,"privacy","no internet · no trackers · on-device",()->
     sleekToast("no internet permission, nothing leaves the phone"));
   navRow(card,"start over","wipe sleek settings",()->
     new AlertDialog.Builder(this).setTitle("start over?").setMessage("wipe all sleek settings?")
      .setPositiveButton("wipe",(d,w)->{sp.edit().clear().apply();applyCalm();showHome();})
      .setNegativeButton("cancel",null).show());
   TextView ver=mono("sleeklauncher  v9.1.1",11,FAINT);ver.setPadding(0,dp(16),0,dp(6));card.addView(ver);
  }
  l.addView(card);setRoot(sv);}
 void applyCalm(){sp.edit().putBoolean("v7nuage",true).putBoolean("onboarded",true).putString("mode","nuage")
   .putInt("clocksize",76).putInt("textsize",17).putInt("rowpad",9).putInt("homecount",8)
   .putInt("framew",52).putInt("frameh",430).putBoolean("pureblack",true)
   .putBoolean("widget_applist",true).putInt("accent",VIOLET).putString("accentname","violet").apply();}
 void sectionIn(LinearLayout card,String s){TextView t=mono(s,11,FAINT);t.setLetterSpacing(0.14f);
  t.setPadding(0,dp(20),0,dp(2));card.addView(t);}
 LinearLayout settingRow(LinearLayout card,String title,String sub){
  LinearLayout r=row();r.setPadding(0,dp(15),0,dp(15));
  LinearLayout c=col();c.addView(serif(title,20,W));
  if(sub!=null&&!sub.isEmpty()){TextView st=mono(sub,11,FAINT);st.setPadding(0,dp(3),0,0);c.addView(st);}
  r.addView(c,new LinearLayout.LayoutParams(0,-2,1f));card.addView(r);card.addView(hair(LINE));return r;}
 void navRow(LinearLayout card,String title,String sub,Runnable act){
  LinearLayout r=settingRow(card,title,sub);r.addView(mono("›",16,DIM));r.setOnClickListener(v->act.run());}
 void toggleRow(LinearLayout card,String title,String sub,String key,boolean def){
  LinearLayout r=settingRow(card,title,sub);boolean on=sp.getBoolean(key,def);
  // switch: outlined track, white knob side = on
  LinearLayout track=row();track.setBackground(outline(GLASS,on?VIOLET:LINE,16));
  track.setPadding(dp(3),dp(3),dp(3),dp(3));
  TextView knob=sans("●",13,on?VIOLET:FAINT);knob.setGravity(Gravity.CENTER);
  if(on){Space s=new Space(this);track.addView(s,new LinearLayout.LayoutParams(dp(16),-2));track.addView(knob);}
  else{track.addView(knob);Space s=new Space(this);track.addView(s,new LinearLayout.LayoutParams(dp(16),-2));}
  r.addView(track);
  r.setOnClickListener(v->{sp.edit().putBoolean(key,!sp.getBoolean(key,def)).apply();refreshSettingsLike();});}
 void toggleRow(LinearLayout card,String title,String sub,String key,boolean def,Runnable after){
  LinearLayout r=settingRow(card,title,sub);boolean on=sp.getBoolean(key,def);
  LinearLayout track=row();track.setBackground(outline(GLASS,on?VIOLET:LINE,16));
  track.setPadding(dp(3),dp(3),dp(3),dp(3));
  TextView knob=sans("●",13,on?VIOLET:FAINT);knob.setGravity(Gravity.CENTER);
  if(on){Space s=new Space(this);track.addView(s,new LinearLayout.LayoutParams(dp(16),-2));track.addView(knob);}
  else{track.addView(knob);Space s=new Space(this);track.addView(s,new LinearLayout.LayoutParams(dp(16),-2));}
  r.addView(track);
  r.setOnClickListener(v->{sp.edit().putBoolean(key,!sp.getBoolean(key,def)).apply();
   if(after!=null)after.run();refreshSettingsLike();});}
 void choiceRow(LinearLayout card,String title,String sub,String key,String[] opts,java.util.function.Consumer<String> cb){
  LinearLayout r=settingRow(card,title,sub);
  String cur=key.equals("pureblack")?(sp.getBoolean("pureblack",true)?"pure black":"soft black"):sp.getString(key,opts[0]);
  r.addView(mono(cur+"  ›",13,DIM));
  r.setOnClickListener(v->menuDialog(title,opts,w->{cb.accept(opts[w]);refreshSettingsLike();}));}
 void intRow(LinearLayout card,String title,String sub,String key,int[] vals){
  LinearLayout r=settingRow(card,title,sub);int cur=sp.getInt(key,vals[0]);
  r.addView(mono(cur+"  ›",13,DIM));
  String[] opts=new String[vals.length];for(int i=0;i<vals.length;i++)opts[i]=String.valueOf(vals[i]);
  r.setOnClickListener(v->menuDialog(title,opts,w->{
    sp.edit().putInt(key,vals[w]).apply();refreshSettingsLike();}));}
 void refreshSettingsLike(){if(screen.equals("scribblesetup"))showScribbleSetup();
  else if(screen.equals("themecreator"))showThemeCreator();else showSettings(tab);}
 // ---------- favorites / shortcuts / wallpaper / scribble ----------
 void editFavorites(){screen="editfav";LinearLayout l=col();l.setPadding(dp(22),dp(56),dp(22),dp(16));l.setBackgroundColor(bg());
  l.addView(serif("favorites",30,W));TextView sub=mono("tap to toggle ★  ·  frame shows these, lowercase",11,DIM);
  sub.setPadding(0,dp(8),0,dp(10));l.addView(sub);
  ListView lv=new ListView(this);lv.setDivider(new ColorDrawable(LINE));lv.setDividerHeight(Math.max(1,dp(1)));
  lv.setAdapter(new DrawerAdapter(apps));
  lv.setOnItemClickListener((p,v,i,id)->{App a=apps.get(i);
    sp.edit().putBoolean("fav_"+a.pkg,!fav(a)).apply();editFavorites();});
  l.addView(lv,new LinearLayout.LayoutParams(-1,0,1f));
  TextView done=pill("✓  done",true);done.setOnClickListener(v->showHome());
  LinearLayout.LayoutParams dl=new LinearLayout.LayoutParams(-2,-2);dl.topMargin=dp(14);dl.gravity=Gravity.RIGHT;
  done.setLayoutParams(dl);l.addView(done);setRoot(l);}
 void saveOrder(List<App> f){StringBuilder b=new StringBuilder();
  for(App a:f){if(b.length()>0)b.append(",");b.append(a.pkg);}sp.edit().putString("favorder",b.toString()).apply();}
 void showShortcuts(){screen="shortcuts";ScrollView sv=new ScrollView(this);
  LinearLayout l=col();l.setPadding(dp(22),dp(56),dp(22),dp(24));l.setBackgroundColor(bg());sv.addView(l);
  l.addView(serif("shortcuts",30,W));
  TextView sub=mono("add · remove · reorder ↑↓",11,DIM);sub.setPadding(0,dp(8),0,dp(12));l.addView(sub);
  TextView add=pill("+  add shortcut",false);
  add.setOnClickListener(v->pickApp(a->{sp.edit().putBoolean("fav_"+a.pkg,true).apply();saveOrder(favs());showShortcuts();}));
  l.addView(add);
  List<App> f=favs();
  for(int i=0;i<f.size();i++){App a=f.get(i);final int idx=i;LinearLayout r=row();r.setPadding(0,dp(13),0,dp(13));
   r.addView(mono(low(a),16,W),new LinearLayout.LayoutParams(0,-2,1f));
   TextView up=mono(" ↑ ",16,DIM);up.setOnClickListener(v->{if(idx>0){List<App> x=favs();Collections.swap(x,idx,idx-1);saveOrder(x);}showShortcuts();});r.addView(up);
   TextView dn=mono(" ↓ ",16,DIM);dn.setOnClickListener(v->{List<App> x=favs();if(idx<x.size()-1){Collections.swap(x,idx,idx+1);saveOrder(x);}showShortcuts();});r.addView(dn);
   TextView rm=mono(" ✕ ",16,DIM);rm.setOnClickListener(v->{sp.edit().putBoolean("fav_"+a.pkg,false).apply();showShortcuts();});r.addView(rm);
   l.addView(r);l.addView(hair(LINE));}
  TextView back=pill("←  back",false);back.setOnClickListener(v->showSettings("home"));
  LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-2,-2);bl.topMargin=dp(18);back.setLayoutParams(bl);l.addView(back);
  setRoot(sv);}
 void pickApp(java.util.function.Consumer<App> cb){String[] names=new String[apps.size()];
  for(int i=0;i<apps.size();i++)names[i]=low(apps.get(i));
  menuDialog("choose app",names,w->cb.accept(apps.get(w)));}
 void showWallpapers(){screen="wallpapers";LinearLayout l=col();l.setPadding(dp(22),dp(56),dp(22),dp(24));l.setBackgroundColor(bg());
  l.addView(serif("wallpaper",30,W));
  TextView sub=mono("home stays pure black unless you pick otherwise",11,DIM);sub.setPadding(0,dp(8),0,dp(12));l.addView(sub);
  String[] names={"pure black","phantom violet","deep pink","cyan night"};
  int[][] cols={{0xFF000000,0xFF000000},{0xFF1A052E,0xFF8B5CF6},{0xFF2E051A,0xFFFF4FA3},{0xFF021A2E,0xFF22D3EE}};
  for(int i=0;i<names.length;i++){final int idx=i;LinearLayout r=row();r.setPadding(0,dp(15),0,dp(15));
   r.addView(serif(names[i],20,W),new LinearLayout.LayoutParams(0,-2,1f));r.addView(mono("›",16,DIM));
   r.setOnClickListener(v->{try{Bitmap bm=Bitmap.createBitmap(720,1280,Bitmap.Config.ARGB_8888);
     Canvas cv=new Canvas(bm);Paint pt=new Paint();
     pt.setShader(new LinearGradient(0,0,0,1280,cols[idx][0],cols[idx][1],Shader.TileMode.CLAMP));
     cv.drawRect(0,0,720,1280,pt);WallpaperManager.getInstance(this).setBitmap(bm);
     sp.edit().putBoolean("wallpaper_visible",idx!=0).apply();monetScheduleApply();sleekToast(idx==0?"pure black":"wallpaper set + visible on home");showHome();}catch(Exception e){sleekToast("wallpaper failed");}});
   l.addView(r);l.addView(hair(LINE));}
  LinearLayout sys=row();sys.setPadding(0,dp(15),0,dp(15));
  sys.addView(serif("system picker",20,W),new LinearLayout.LayoutParams(0,-2,1f));sys.addView(mono("›",16,DIM));
  sys.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_SET_WALLPAPER));}
    catch(Exception e){sleekToast("no picker");}});
  l.addView(sys);l.addView(hair(LINE));
  LinearLayout mon=row();mon.setPadding(0,dp(15),0,dp(15));
  mon.addView(serif("monet coloring",20,W),new LinearLayout.LayoutParams(0,-2,1f));
  mon.addView(mono(sp.getString("monetmode","off")+" · "+monetReadout()+"  ›",12,DIM));
  mon.setOnClickListener(v->showSettings("look"));l.addView(mon);l.addView(hair(LINE));
  TextView back=pill("←  back",false);back.setOnClickListener(v->showEdit());
  LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-2,-2);bl.topMargin=dp(18);back.setLayoutParams(bl);l.addView(back);
  setRoot(l);}
 class ScribbleView extends View{Path path=new Path();Paint paint=new Paint();List<float[]> pts=new ArrayList<>();
  ScribbleView(Context c){super(c);paint.setColor(W);paint.setStrokeWidth(dp(5));paint.setStyle(Paint.Style.STROKE);
   paint.setStrokeCap(Paint.Cap.ROUND);setBackground(outline(Color.TRANSPARENT,LINE,16));}
  void clear(){path.reset();pts.clear();invalidate();}
  protected void onDraw(Canvas cv){super.onDraw(cv);cv.drawPath(path,paint);}
  public boolean onTouchEvent(MotionEvent e){pts.add(new float[]{e.getX(),e.getY()});
   if(e.getAction()==MotionEvent.ACTION_DOWN)path.moveTo(e.getX(),e.getY());
   else if(e.getAction()==MotionEvent.ACTION_MOVE)path.lineTo(e.getX(),e.getY());invalidate();return true;}}
 void showScribble(){screen="scribble";LinearLayout l=col();l.setPadding(dp(22),dp(56),dp(22),dp(24));l.setBackgroundColor(bg());
  l.addView(serif("scribble",30,W));
  TextView sub=mono("draw a symbol or letter — your shortcuts win, letters fall back",11,DIM);sub.setPadding(0,dp(8),0,dp(14));l.addView(sub);
  ScribbleView svv=new ScribbleView(this);svv.paint.setColor(sp.getInt("scribblecolor",0xFF93C5FD));
  svv.paint.setStrokeWidth(dp(sp.getInt("scribblewidth",5)));
  l.addView(svv,new LinearLayout.LayoutParams(-1,dp(380)));
  LinearLayout r=row();r.setPadding(0,dp(16),0,0);
  TextView clear=pill("clear",false);clear.setOnClickListener(v->svv.clear());r.addView(clear);
  TextView go=pill("open  ›",true);go.setOnClickListener(v->runScribbleResult(recognizeScribble(svv.pts)));
  LinearLayout.LayoutParams gl=new LinearLayout.LayoutParams(-2,-2);gl.leftMargin=dp(10);r.addView(go,gl);
  TextView back=pill("← home",false);back.setOnClickListener(v->showHome());
  LinearLayout.LayoutParams bl2=new LinearLayout.LayoutParams(-2,-2);bl2.leftMargin=dp(10);r.addView(back,bl2);
  l.addView(r);setRoot(l);}
 void doAction(String a){if(a.equals("drawer")||a.equals("search"))showDrawer();
  else if(a.equals("notifications")){try{Object sb=getSystemService("statusbar");
    sb.getClass().getMethod("expandNotificationsPanel").invoke(sb);}
   catch(Exception e){sleekToast("notifications gesture blocked by android — swipe from top");}}
  else if(a.equals("edit"))showEdit();else if(a.equals("widgets"))showWidgets();
  else if(a.equals("settings"))showSettings("look");else if(a.equals("scribble"))showScribble();}
 class Swipe implements View.OnTouchListener{float x,y;long t0,lastTap=0;boolean fired=false;
  Handler h=new Handler(Looper.getMainLooper());Runnable lp=()->{fired=true;showHomeMenu();};
  public boolean onTouch(View v,MotionEvent e){
   if(e.getAction()==MotionEvent.ACTION_DOWN){x=e.getX();y=e.getY();t0=System.currentTimeMillis();fired=false;
    h.removeCallbacks(lp);h.postDelayed(lp,520);}
   else if(e.getAction()==MotionEvent.ACTION_MOVE){
    if(Math.abs(e.getX()-x)>36||Math.abs(e.getY()-y)>36)h.removeCallbacks(lp);}
   else if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){
    h.removeCallbacks(lp);if(fired)return true;
    float dx=e.getX()-x,dy=e.getY()-y;
    if(Math.abs(dx)<30&&Math.abs(dy)<30&&System.currentTimeMillis()-lastTap<350)doAction(sp.getString("doubletap","none"));
    else if(Math.abs(dx)<30&&Math.abs(dy)<30)lastTap=System.currentTimeMillis();
    else if(Math.abs(dy)>Math.abs(dx)&&dy<-120)doAction(sp.getString("swipe_up","drawer"));
    else if(Math.abs(dy)>Math.abs(dx)&&dy>120)doAction(sp.getString("swipe_down","notifications"));
    else if(dx<-120)doAction(sp.getString("swipe_left","none"));
    else if(dx>120)doAction(sp.getString("swipe_right","none"));}
   return true;}}
 public void onBackPressed(){if(!screen.equals("home"))showHome();}
 protected void onPause(){super.onPause();monetResumed=false;clockH.removeCallbacks(clockTick);}
 protected void onResume(){super.onResume();monetResumed=true;
  boolean wasPending=monetPending;monetPending=false;
  boolean changed=(monetAuto()||wasPending)&&monetRescan(false,false,"resume");
  loadApps();
  if(screen.equals("home"))showHome();
  else if(changed)monetApplyToScreen(true,"resume");}
 protected void onDestroy(){monetUnregisterWatcher();super.onDestroy();}
 // ---------- v9: animated backgrounds ----------
 FrameLayout rootView;TextView toastView;Handler toastH=new Handler(Looper.getMainLooper());
 static final String[] BG_PRESETS={"aurora","wireframe","starfield","neon grid","waves","bubbles","matrix","sakura","scanline","off"};
 static final String[] TOAST_PRESETS={"sleek slide","fade","pop","bounce","drop","rise","zoom","flip","swing","glow pulse","shake","typewriter","marquee","neon outline","glass pill","minimal mono","gradient bar","corner chip","center stamp","bottom sheet","top banner","sparkle","elastic","plain"};
 static final String[] LAUNCHER_PRESETS={"Minimal Clock","Tiling Glow","Text List","Default Normal 6x6","Minimal Text","Sleek Glass","Mango Facets","Niagara Rail","Olauncher Text","Terminal","Neon Outline","Clean Teal","Aurora Clock","Phantom Violet","Frame Classic","Grid Glass"};
 class AnimatedBgView extends View{Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);long t0=System.currentTimeMillis();
  AnimatedBgView(Context c){super(c);setClickable(false);}
  protected void onAttachedToWindow(){super.onAttachedToWindow();postInvalidateDelayed(33);}
  protected void onDraw(Canvas cv){String mode=sp.getString("bgpreset","aurora");if(mode.equals("off"))return;
   float speed=sp.getInt("bgspeed",100)/100f;float inten=sp.getInt("bgintensity",55)/100f;
   double t=(System.currentTimeMillis()-t0)/1000.0*speed;int w=getWidth(),h=getHeight();if(w==0)return;
   p.setStyle(Paint.Style.FILL);
   if(mode.equals("aurora")){int[] cols={0xFF6D28D9,0xFFFF4FA3,0xFF22D3EE,0xFFA855F7};
    if(monetFull()&&sp.getBoolean("monet_bg",true))
     for(int i=0;i<cols.length;i++)cols[i]=blend(cols[i],monetColor(),monetAmt()*(i%2==0?0.9f:0.55f));
    for(int i=0;i<4;i++){float x=(float)(w*(0.5+0.42*Math.sin(t*0.23+i*1.7)));
     float y=(float)(h*(0.22+0.16*Math.cos(t*0.19+i*2.1)));
     RadialGradient rg=new RadialGradient(x,y,w*0.55f,
       Color.argb((int)(70*inten),Color.red(cols[i]),Color.green(cols[i]),Color.blue(cols[i])),Color.TRANSPARENT,Shader.TileMode.CLAMP);
     p.setShader(rg);cv.drawRect(0,0,w,h,p);}p.setShader(null);}
   else if(mode.equals("wireframe")){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));
    float cx=w/2f,cy=h*0.30f,r=w*0.30f;int n=8;float[] xs=new float[n],ys=new float[n];
    for(int i=0;i<n;i++){double a=t*0.5+i*Math.PI*2/n;double b=Math.sin(t*0.7+i)*0.45;
     xs[i]=cx+(float)(Math.cos(a)*r);ys[i]=cy+(float)(Math.sin(a)*r*0.62+b*r*0.35);}
    for(int i=0;i<n;i++)for(int j=i+1;j<n;j++){p.setColor(Color.argb((int)(90*inten),168,85,247));
     cv.drawLine(xs[i],ys[i],xs[j],ys[j],p);}
    p.setColor(Color.argb((int)(70*inten),255,79,163));
    for(int i=0;i<9;i++){float y=h*0.62f+i*h*0.045f;cv.drawLine(0,y,w,y,p);}
    for(int i=-6;i<=6;i++)cv.drawLine(cx+i*w*0.05f,h*0.62f,cx+i*w*0.16f,h,p);}
   else if(mode.equals("starfield")){for(int i=0;i<130;i++){double seed=i*127.1;
     float x=(float)(((seed*7)%w+w)%w);float y=(float)((seed*13+t*(18+i%40))%h);
     int a=(int)((60+120*Math.abs(Math.sin(t*2+i)))*inten);
     p.setColor(Color.argb(a,255,255,255));cv.drawCircle(x,y,i%5==0?dp(2):dp(1),p);}}
   else if(mode.equals("neon grid")){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));
    float off=(float)((t*40)%dp(56));
    for(int x=0;x<=w;x+=dp(56)){p.setColor(Color.argb((int)(55*inten),34,211,238));cv.drawLine(x,0,x,h,p);}
    for(int y=-dp(56);y<=h;y+=dp(56)){p.setColor(Color.argb((int)(55*inten),255,79,163));cv.drawLine(0,y+off,w,y+off,p);}}
   else if(mode.equals("waves")){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));
    for(int k=0;k<5;k++){Path pa=new Path();p.setColor(Color.argb((int)(80*inten),k%2==0?168:255,k%2==0?85:79,247));
     for(int x=0;x<=w;x+=dp(8)){float y=h*(0.25f+k*0.13f)+(float)Math.sin(x*0.012+t*1.4+k)*dp(18);
      if(x==0)pa.moveTo(x,y);else pa.lineTo(x,y);}cv.drawPath(pa,p);}}
   else if(mode.equals("bubbles")){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));
    for(int i=0;i<36;i++){float x=(float)(((i*97)%w)+Math.sin(t+i)*dp(10));
     float y=(float)(h-((i*61+t*(24+i%30))%h));float r=dp(4+i%18);
     p.setColor(Color.argb((int)(90*inten),147,197,253));cv.drawCircle(x,y,r,p);}}
   else if(mode.equals("matrix")){p.setTypeface(Typeface.MONOSPACE);p.setTextSize(dp(13));
    String chars="01<>/\\|=+*sleek";int cols=Math.max(8,w/dp(22));
    for(int i=0;i<cols;i++){float x=i*dp(22)+dp(6);
     for(int j=0;j<14;j++){float y=(float)(((j*dp(26)+t*(60+i%50))%(h+dp(200)))-dp(100));
      p.setColor(Color.argb((int)((40+j*12)*inten),74,222,128));
      cv.drawText(String.valueOf(chars.charAt((i+j+(int)t)%chars.length())),x,y,p);}}}
   else if(mode.equals("sakura")){for(int i=0;i<42;i++){float x=(float)(((i*83+t*22)%(w+dp(40)))-dp(20));
     float y=(float)((i*47+t*(16+i%26))%h);p.setColor(Color.argb((int)(110*inten),249,168,212));
     cv.save();cv.translate(x,y);cv.rotate((float)(t*40+i*30));
     cv.drawOval(-dp(6),-dp(3),dp(6),dp(3),p);cv.restore();}}
   else if(mode.equals("scanline")){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));
    for(int y=0;y<h;y+=dp(5)){p.setColor(Color.argb((int)(26*inten),255,255,255));cv.drawLine(0,y,w,y,p);}
    float y=(float)((t*120)%h);p.setColor(Color.argb((int)(150*inten),163,230,53));p.setStrokeWidth(dp(2));
    cv.drawLine(0,y,w,y,p);}
   if(sp.getBoolean("animations",true)&&!sp.getBoolean("eink",false))postInvalidateDelayed(33);}}
 // ---------- v9: sleek toast (24 presets) ----------
 void sleekToast(String msg){String preset=sp.getString("toastpreset","sleek slide");
  if(rootView==null||preset.equals("plain")){Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();return;}
  toastH.removeCallbacksAndMessages(null);
  if(toastView!=null&&toastView.getParent()!=null)((ViewGroup)toastView.getParent()).removeView(toastView);
  TextView tv=sans(msg,14,W);toastView=tv;tv.setGravity(Gravity.CENTER);
  tv.setPadding(dp(18),dp(12),dp(18),dp(12));tv.setMaxLines(3);tv.setEllipsize(TextUtils.TruncateAt.END);
  boolean top=preset.equals("top banner")||preset.equals("drop");
  boolean center=preset.equals("center stamp")||preset.equals("pop")||preset.equals("zoom")||preset.equals("flip");
  boolean corner=preset.equals("corner chip");
  if(preset.equals("neon outline"))tv.setBackground(outline(0xE6070312,0xFF22D3EE,18));
  else if(preset.equals("gradient bar")){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{PINK,VIOLET,DEEP});g.setCornerRadius(dp(18));tv.setBackground(g);}
  else if(preset.equals("minimal mono")){tv.setTypeface(Typeface.MONOSPACE);tv.setBackground(outline(0xE6000000,0xFFA3E635,6));tv.setTextColor(0xFFA3E635);}
  else if(preset.equals("center stamp")){tv.setBackground(outline(0xE6120826,0xFFA3E635,8));tv.setRotation(-4f);}
  else tv.setBackground(glass(preset.equals("bottom sheet")?24:28));
  FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2);
  lp.gravity=center?Gravity.CENTER:corner?(Gravity.BOTTOM|Gravity.RIGHT):top?(Gravity.TOP|Gravity.CENTER_HORIZONTAL):(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
  lp.setMargins(dp(24),dp(top?54:24),dp(24),dp(center||top?24:110));
  rootView.addView(tv,lp);
  int dur=sp.getInt("toastduration",2200);
  boolean animated=sp.getBoolean("toastanimated",true)&&sp.getBoolean("animations",true)&&!sp.getBoolean("eink",false)
    &&!preset.equals("plain")&&!preset.equals("minimal mono");
  if(animated){tv.setAlpha(0f);
   if(preset.equals("sleek slide")||preset.equals("corner chip"))tv.setTranslationX(dp(60));
   else if(preset.equals("drop")||preset.equals("top banner"))tv.setTranslationY(-dp(60));
   else if(preset.equals("rise")||preset.equals("bottom sheet"))tv.setTranslationY(dp(60));
   else if(preset.equals("pop")||preset.equals("zoom")||preset.equals("elastic")){tv.setScaleX(0.6f);tv.setScaleY(0.6f);}
   else if(preset.equals("flip"))tv.setRotationX(80f);
   else if(preset.equals("swing"))tv.setRotation(-8f);
   ViewPropertyAnimator an=tv.animate().alpha(1f).translationX(0).translationY(0).scaleX(1f).scaleY(1f)
     .rotationX(0).rotation(preset.equals("center stamp")?-4f:0).setDuration(320);
   if(preset.equals("bounce")||preset.equals("elastic"))an.setInterpolator(new android.view.animation.BounceInterpolator());
   else if(preset.equals("shake")){tv.setAlpha(1f);tv.animate().translationX(dp(8)).setDuration(60)
     .withEndAction(()->tv.animate().translationX(-dp(8)).setDuration(60)
     .withEndAction(()->tv.animate().translationX(0).setDuration(60).start()).start());}
   else an.start();
   if(preset.equals("glow pulse")||preset.equals("sparkle"))
     tv.animate().scaleX(1.06f).scaleY(1.06f).setDuration(450)
       .withEndAction(()->tv.animate().scaleX(1f).scaleY(1f).setDuration(450).start()).start();
   if(preset.equals("typewriter")){final String full=msg;tv.setText("");
    for(int i=1;i<=full.length();i++){final int n=i;
     toastH.postDelayed(()->{if(toastView==tv)tv.setText(full.substring(0,n));},i*28L);}}
   if(preset.equals("marquee")){tv.setSingleLine(true);tv.setEllipsize(TextUtils.TruncateAt.MARQUEE);
    tv.setMarqueeRepeatLimit(-1);tv.setSelected(true);}}
  toastH.postDelayed(()->{if(toastView!=tv)return;
    if(animated)tv.animate().alpha(0f).translationY(top?-dp(30):dp(30)).setDuration(260)
      .withEndAction(()->{if(tv.getParent()!=null)((ViewGroup)tv.getParent()).removeView(tv);}).start();
    else if(tv.getParent()!=null)((ViewGroup)tv.getParent()).removeView(tv);},dur);}
 void showToastPresets(){screen="toastpresets";ScrollView sv=new ScrollView(this);
  LinearLayout l=col();l.setPadding(dp(22),dp(56),dp(22),dp(28));l.setBackgroundColor(bg());sv.addView(l);
  l.addView(serif("toast presets",30,W));
  TextView sub=mono(TOAST_PRESETS.length+" presets · tap to preview + use · animated + calm",11,DIM);
  sub.setPadding(0,dp(8),0,dp(12));l.addView(sub);
  for(String p:TOAST_PRESETS){LinearLayout r=row();r.setPadding(0,dp(13),0,dp(13));
   boolean on=p.equals(sp.getString("toastpreset","sleek slide"));
   r.addView(mono(on?"●  ":"○  ",13,on?PINK:FAINT));
   r.addView(serif(p,19,W),new LinearLayout.LayoutParams(0,-2,1f));
   r.addView(mono("preview ›",11,DIM));
   r.setOnClickListener(v->{sp.edit().putString("toastpreset",p).apply();sleekToast("sleek · "+p);showToastPresets();});
   l.addView(r);l.addView(hair(LINE));}
  TextView back=pill("←  settings",false);back.setOnClickListener(v->showSettings("themes"));
  LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-2,-2);bl.topMargin=dp(18);back.setLayoutParams(bl);l.addView(back);
  setRoot(sv);}
 // ---------- v9: presets + theme creator ----------
 void applyPreset(String name){SharedPreferences.Editor e=sp.edit();e.putString("preset",name);
  // sensible shared defaults; each preset overrides what defines it
  e.putBoolean("showclock",true).putBoolean("showdate",true).putBoolean("animations",true)
   .putBoolean("eink",false).putBoolean("retro",false);
  if(name.equals("Minimal Clock"))e.putString("homestyle","minimalclock").putBoolean("dock",true)
    .putBoolean("searchpill",true).putBoolean("glance",false).putBoolean("favicons",true)
    .putBoolean("showlabels",true).putBoolean("scribble_home",false).putInt("iconsize",54)
    .putInt("homecount",4).putString("clockalign","center").putString("datefmt","EEE, MMM d")
    .putString("clockstyle","inline").putInt("clocksize",92).putString("bgpreset","aurora").putInt("bgintensity",55)
    .putInt("accent",VIOLET).putString("accentname","violet");
  else if(name.equals("Text List"))e.putString("homestyle","minimal").putBoolean("dock",false)
    .putBoolean("searchpill",false).putBoolean("glance",false).putBoolean("favicons",false)
    .putBoolean("scribble_home",true).putInt("homecount",6).putString("clockalign","left")
    .putString("datefmt","EEE, MMM d").putString("clockstyle","inline").putInt("clocksize",56)
    .putString("drawerstyle","list").putString("bgpreset","aurora").putInt("bgintensity",35);
  else if(name.equals("Default Normal 6x6"))e.putString("homestyle","normal").putInt("gridcols",6).putInt("gridrows",6)
    .putBoolean("dock",true).putBoolean("searchpill",true).putBoolean("glance",false)
    .putBoolean("favicons",true).putBoolean("showlabels",true).putInt("iconsize",46)
    .putString("clockstyle","inline").putInt("clocksize",56).putString("bgpreset","aurora").putInt("bgintensity",40);
  else if(name.equals("Minimal Text"))e.putString("homestyle","minimal").putBoolean("dock",false)
    .putBoolean("searchpill",false).putBoolean("glance",false).putBoolean("favicons",false)
    .putInt("clocksize",76).putString("clockstyle","inline").putString("bgpreset","off");
  else if(name.equals("Sleek Glass"))e.putString("homestyle","grid").putBoolean("dock",true)
    .putBoolean("searchpill",true).putBoolean("glance",true).putBoolean("favicons",true)
    .putString("bgpreset","wireframe").putInt("bgintensity",55).putString("drawerstyle","grid");
  else if(name.equals("Tiling Glow"))e.putString("homestyle","tiling").putBoolean("dock",false)
    .putBoolean("searchpill",false).putBoolean("glance",false).putString("bgpreset","starfield")
    .putInt("bgintensity",65).putInt("accent",0xFF22D3EE).putString("accentname","cyan");
  else if(name.equals("Mango Facets"))e.putString("homestyle","mango").putBoolean("dock",true)
    .putBoolean("searchpill",true).putBoolean("glance",false).putBoolean("scribble_home",true)
    .putString("clockstyle","stacked").putInt("clocksize",88).putString("bgpreset","aurora");
  else if(name.equals("Niagara Rail"))e.putString("homestyle","list").putBoolean("dock",false)
    .putBoolean("searchpill",false).putBoolean("glance",false).putBoolean("favicons",true)
    .putString("drawerstyle","list").putString("bgpreset","off");
  else if(name.equals("Olauncher Text"))e.putString("homestyle","minimal").putBoolean("dock",false)
    .putBoolean("searchpill",false).putBoolean("glance",false).putBoolean("lowercase",true)
    .putString("bgpreset","off").putInt("clocksize",44);
  else if(name.equals("Terminal"))e.putString("homestyle","terminal").putBoolean("dock",false)
    .putBoolean("searchpill",false).putBoolean("glance",false).putString("bgpreset","matrix").putInt("bgintensity",35);
  else if(name.equals("Neon Outline"))e.putString("homestyle","grid").putBoolean("dock",true)
    .putString("bgpreset","neon grid").putInt("bgintensity",60).putString("drawerstyle","grid");
  else if(name.equals("Clean Teal"))e.putString("homestyle","normal").putInt("gridcols",5).putInt("gridrows",5)
    .putBoolean("dock",true).putBoolean("searchpill",true).putString("bgpreset","bubbles")
    .putInt("accent",0xFF2DD4BF).putString("accentname","teal");
  else if(name.equals("Aurora Clock"))e.putString("homestyle","mango").putString("clockstyle","stacked")
    .putInt("clocksize",96).putString("bgpreset","aurora").putInt("bgintensity",80).putBoolean("dock",true);
  else if(name.equals("Phantom Violet"))e.putString("homestyle","frame").putBoolean("pureblack",true)
    .putBoolean("dock",true).putBoolean("glance",true).putString("bgpreset","wireframe").putInt("bgintensity",35);
  else if(name.equals("Frame Classic"))e.putString("homestyle","frame").putBoolean("dock",false)
    .putBoolean("searchpill",false).putBoolean("glance",false).putString("bgpreset","off");
  else if(name.equals("Grid Glass"))e.putString("homestyle","grid").putBoolean("dock",true)
    .putBoolean("glance",true).putString("drawerstyle","grid").putString("bgpreset","waves");
  e.apply();sleekToast("preset · "+name.toLowerCase(Locale.US));}
 void showPresets(){screen="presets";ScrollView sv=new ScrollView(this);
  LinearLayout l=col();l.setPadding(dp(22),dp(56),dp(22),dp(28));l.setBackgroundColor(bg());sv.addView(l);
  l.addView(serif("presets",32,W));
  TextView sub=mono("full layouts, never locked · every preset fully customizable after · hold a preset to open theme creator",11,DIM);
  sub.setPadding(0,dp(8),0,dp(12));l.addView(sub);
  String[] descs={"DEFAULT · huge clock, aurora, favorites, search, dock","Hyprland windows + waybar stats",
   "text favorites, scribble note, A–Z rail","clock + 6×6 icons, normal home","text favorites, calm",
   "violet glass tiles + dock","big clock, smart search, scribble","list + A–Z wave rail",
   "text only, no clutter","zsh window, matrix rain","neon outline grid","teal clean 5×5",
   "stacked clock, aurora sky","AMOLED violet frame","original phone frame","glass grid + waves"};
  for(int i=0;i<LAUNCHER_PRESETS.length;i++){String name=LAUNCHER_PRESETS[i];
   LinearLayout card=col();card.setBackground(glass(24));card.setPadding(dp(18),dp(15),dp(18),dp(15));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(10);card.setLayoutParams(lp);
   LinearLayout r=row();boolean on=name.equals(sp.getString("preset",""));
   r.addView(serif(name,20,on?PINK:W),new LinearLayout.LayoutParams(0,-2,1f));
   r.addView(mono(on?"active":"apply ›",11,on?PINK:DIM));card.addView(r);
   card.addView(mono(descs[i],11,FAINT));
   card.setOnClickListener(v->{applyPreset(name);showHome();});
   card.setOnLongClickListener(v->{applyPreset(name);showThemeCreator();return true;});l.addView(card);}
  TextView back=pill("←  home",false);back.setOnClickListener(v->showHome());
  LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-2,-2);bl.topMargin=dp(18);back.setLayoutParams(bl);l.addView(back);
  setRoot(sv);}
 void creatorRow(LinearLayout card,String title,String cur,String[] opts,java.util.function.Consumer<String> cb){
  LinearLayout r=row();r.setPadding(0,dp(13),0,dp(13));
  r.addView(serif(title,19,W),new LinearLayout.LayoutParams(0,-2,1f));
  r.addView(mono(cur+"  ›",12,DIM));
  r.setOnClickListener(v->menuDialog(title,opts,w->{cb.accept(opts[w]);showThemeCreator();}));
  card.addView(r);card.addView(hair(LINE));}
 String themeSnapshot(){StringBuilder sb=new StringBuilder();
  String[] keys={"homestyle","drawerstyle","bgpreset","toastpreset","clockstyle","clockalign","datefmt","accentname","preset","monetmode","monetsource","monetpick","monettarget"};
  for(String k:keys)sb.append(k).append("=").append(sp.getString(k,"")).append("\n");
  String[] ik={"gridcols","gridrows","iconsize","clocksize","textsize","rowpad","bgintensity","bgspeed","accent","frameradius","homecount","monetintensity"};
  for(String k:ik)sb.append(k).append("=").append(sp.getInt(k,0)).append("\n");
  String[] bk={"dock","searchpill","glance","favicons","showlabels","pureblack","pinkdot","scribble_home","animations","lowercase","monet_glass","monet_clock","monet_bg","monet_auto","monet_notify"};
  for(String k:bk)sb.append(k).append("=").append(sp.getBoolean(k,false)).append("\n");
  return sb.toString();}
 void applyThemeSnapshot(String txt){SharedPreferences.Editor e=sp.edit();
  for(String line:txt.split("\n")){int i=line.indexOf("=");if(i<1)continue;
   String k=line.substring(0,i),v=line.substring(i+1);
   if(v.equals("true")||v.equals("false"))e.putBoolean(k,Boolean.parseBoolean(v));
   else try{e.putInt(k,Integer.parseInt(v));}catch(Exception ex){e.putString(k,v);}}
  e.apply();monetRescan(true,false,"theme");}
 void showThemeCreator(){screen="themecreator";ScrollView sv=new ScrollView(this);
  LinearLayout l=col();l.setPadding(dp(22),dp(52),dp(22),dp(28));l.setBackgroundColor(bg());sv.addView(l);
  l.addView(serif("theme creator",30,W));
  TextView sub=mono("live preview · every change applies now",11,DIM);
  sub.setPadding(0,dp(8),0,dp(12));l.addView(sub);
  // live preview mini-home
  FrameLayout prev=new FrameLayout(this);prev.setBackground(outline(0xFF070312,LINE,26));
  prev.addView(new AnimatedBgView(this),new FrameLayout.LayoutParams(-1,-1));
  LinearLayout pl=col();pl.setPadding(dp(18),dp(16),dp(18),dp(16));
  pl.addView(serif(new SimpleDateFormat(sp.getString("clockstyle","inline").equals("stacked")?"h":"h:mm",Locale.US).format(new Date()),
    Math.max(28,sp.getInt("clocksize",56)/2),W));
  if(sp.getString("clockstyle","inline").equals("stacked"))
   pl.addView(serif(new SimpleDateFormat("mm",Locale.US).format(new Date()),Math.max(28,sp.getInt("clocksize",56)/2),W));
  pl.addView(mono(new SimpleDateFormat("EEE, MMM d",Locale.US).format(new Date())+"  ·  "+sp.getString("homestyle","normal"),11,DIM));
  LinearLayout prow=row();prow.setPadding(0,dp(14),0,0);
  List<App> fl=favs();for(int i=0;i<Math.min(4,fl.size());i++){App a=fl.get(i);
   LinearLayout tile=col();tile.setGravity(Gravity.CENTER);tile.setBackground(glass(18));
   tile.setPadding(dp(4),dp(10),dp(4),dp(8));
   ImageView iv=new ImageView(this);iv.setImageDrawable(a.icon);
   int isz=Math.max(22,sp.getInt("iconsize",46)*2/3);
   tile.addView(iv,new LinearLayout.LayoutParams(dp(isz),dp(isz)));
   if(sp.getBoolean("showlabels",true)){TextView lb=mono(low(a),9,DIM);lb.setMaxLines(1);tile.addView(lb);}
   LinearLayout.LayoutParams tl=new LinearLayout.LayoutParams(0,-2,1f);tl.setMargins(dp(3),0,dp(3),0);
   tile.setLayoutParams(tl);prow.addView(tile);}
  pl.addView(prow);
  if(sp.getBoolean("searchpill",true)){TextView pill2=sans("⌕   Search apps",12,DIM);
   pill2.setBackground(glass(24));pill2.setPadding(dp(16),dp(10),dp(16),dp(10));
   LinearLayout.LayoutParams ppl=new LinearLayout.LayoutParams(-1,-2);ppl.topMargin=dp(12);pill2.setLayoutParams(ppl);pl.addView(pill2);}
  prev.addView(pl,new FrameLayout.LayoutParams(-1,-2));
  l.addView(prev,new LinearLayout.LayoutParams(-1,dp(270)));
  LinearLayout card=col();card.setBackground(glass(24));card.setPadding(dp(18),dp(6),dp(18),dp(10));
  LinearLayout.LayoutParams cl=new LinearLayout.LayoutParams(-1,-2);cl.topMargin=dp(16);card.setLayoutParams(cl);
  creatorRow(card,"home layout",sp.getString("homestyle","normal"),
    new String[]{"minimalclock","normal","minimal","mango","tiling","facets","frame","list","grid","terminal"},
    v->sp.edit().putString("homestyle",v).apply());
  creatorRow(card,"clock alignment",sp.getString("clockalign","left"),new String[]{"left","center","right"},
    v->sp.edit().putString("clockalign",v).apply());
  creatorRow(card,"monet mode ("+monetHex()+")",sp.getString("monetmode","off"),new String[]{"off","accent","full"},
    v->{sp.edit().putString("monetmode",v).apply();monetRescan(true,false,"settings");});
  creatorRow(card,"monet source",sp.getString("monetsource","wallpaper"),new String[]{"wallpaper","system"},
    v->{sp.edit().putString("monetsource",v).apply();monetRescan(true,false,"settings");});
  creatorRow(card,"monet auto-detect",monetAuto()?"on":"locked",new String[]{"on","locked"},
    v->{sp.edit().putBoolean("monet_auto",v.equals("on")).apply();
      if(v.equals("on"))monetRescan(true,false,"settings");});
  creatorRow(card,"monet color pick",sp.getString("monetpick","smart dominant"),
    new String[]{"smart dominant","most used","primary","vibrant"},
    v->{sp.edit().putString("monetpick",v).apply();monetRescan(true,false,"settings");});
  creatorRow(card,"monet wallpaper",sp.getString("monettarget","home"),new String[]{"home","lock","both"},
    v->{sp.edit().putString("monettarget",v).apply();monetRescan(true,false,"settings");});
  creatorRow(card,"monet intensity",sp.getInt("monetintensity",75)+"%",new String[]{"25","50","75","100"},
    v->sp.edit().putInt("monetintensity",Integer.parseInt(v)).apply());
  creatorRow(card,"animated background",sp.getString("bgpreset","aurora"),BG_PRESETS,
    v->sp.edit().putString("bgpreset",v).apply());
  creatorRow(card,"background intensity",sp.getInt("bgintensity",55)+"%",new String[]{"20","40","55","75","100"},
    v->sp.edit().putInt("bgintensity",Integer.parseInt(v)).apply());
  creatorRow(card,"background speed",sp.getInt("bgspeed",100)+"%",new String[]{"40","70","100","140","200"},
    v->sp.edit().putInt("bgspeed",Integer.parseInt(v)).apply());
  creatorRow(card,"accent",sp.getString("accentname","violet"),
    new String[]{"violet","pink","cyan","teal","lime","coral","white"},v->{
      int c=v.equals("pink")?PINK:v.equals("cyan")?0xFF22D3EE:v.equals("teal")?0xFF2DD4BF
        :v.equals("lime")?0xFFA3E635:v.equals("coral")?0xFFFF7A59:v.equals("white")?W:VIOLET;
      sp.edit().putString("accentname",v).putInt("accent",c).apply();});
  creatorRow(card,"clock style",sp.getString("clockstyle","inline"),new String[]{"inline","stacked","mono"},
    v->sp.edit().putString("clockstyle",v).apply());
  creatorRow(card,"clock size",String.valueOf(sp.getInt("clocksize",56)),new String[]{"40","56","66","76","88","100"},
    v->sp.edit().putInt("clocksize",Integer.parseInt(v)).apply());
  creatorRow(card,"grid columns",String.valueOf(sp.getInt("gridcols",6)),new String[]{"4","5","6","7"},
    v->sp.edit().putInt("gridcols",Integer.parseInt(v)).apply());
  creatorRow(card,"grid rows",String.valueOf(sp.getInt("gridrows",6)),new String[]{"4","5","6","7","8"},
    v->sp.edit().putInt("gridrows",Integer.parseInt(v)).apply());
  creatorRow(card,"icon size",String.valueOf(sp.getInt("iconsize",46)),new String[]{"34","40","46","54","62"},
    v->sp.edit().putInt("iconsize",Integer.parseInt(v)).apply());
  creatorRow(card,"labels",sp.getBoolean("showlabels",true)?"shown":"hidden",new String[]{"shown","hidden"},
    v->sp.edit().putBoolean("showlabels",v.equals("shown")).apply());
  creatorRow(card,"dock",sp.getBoolean("dock",true)?"on":"off",new String[]{"on","off"},
    v->sp.edit().putBoolean("dock",v.equals("on")).apply());
  creatorRow(card,"search pill",sp.getBoolean("searchpill",true)?"on":"off",new String[]{"on","off"},
    v->sp.edit().putBoolean("searchpill",v.equals("on")).apply());
  creatorRow(card,"glance card",sp.getBoolean("glance",false)?"on":"off",new String[]{"on","off"},
    v->sp.edit().putBoolean("glance",v.equals("on")).apply());
  creatorRow(card,"scribble zone",sp.getBoolean("scribble_home",false)?"on":"off",new String[]{"on","off"},
    v->sp.edit().putBoolean("scribble_home",v.equals("on")).apply());
  creatorRow(card,"toast preset",sp.getString("toastpreset","sleek slide"),TOAST_PRESETS,
    v->{sp.edit().putString("toastpreset",v).apply();sleekToast("sleek · "+v);});
  creatorRow(card,"corner radius",String.valueOf(sp.getInt("frameradius",22)),new String[]{"0","10","18","22","30"},
    v->sp.edit().putInt("frameradius",Integer.parseInt(v)).apply());
  l.addView(card);
  // save slots
  LinearLayout slots=row();slots.setPadding(0,dp(16),0,0);
  for(int i=1;i<=3;i++){final int n=i;
   TextView b=pill("save "+n,false);b.setTextSize(12);
   b.setOnClickListener(v->{sp.edit().putString("themeslot"+n,themeSnapshot()).apply();sleekToast("theme saved · slot "+n);});
   LinearLayout.LayoutParams bl2=new LinearLayout.LayoutParams(0,-2,1f);bl2.setMargins(dp(3),0,dp(3),0);
   b.setLayoutParams(bl2);slots.addView(b);}
  l.addView(slots);
  LinearLayout slots2=row();slots2.setPadding(0,dp(8),0,0);
  for(int i=1;i<=3;i++){final int n=i;boolean has=!sp.getString("themeslot"+n,"").isEmpty();
   TextView b=pill(has?"load "+n:"slot "+n+" empty",has);b.setTextSize(12);
   b.setOnClickListener(v->{String s=sp.getString("themeslot"+n,"");
     if(s.isEmpty())sleekToast("slot "+n+" is empty");else{applyThemeSnapshot(s);sleekToast("theme loaded · slot "+n);showThemeCreator();}});
   LinearLayout.LayoutParams bl2=new LinearLayout.LayoutParams(0,-2,1f);bl2.setMargins(dp(3),0,dp(3),0);
   b.setLayoutParams(bl2);slots2.addView(b);}
  l.addView(slots2);
  LinearLayout nav=row();nav.setPadding(0,dp(18),0,0);
  TextView exp=pill("export",false);exp.setOnClickListener(v->{
    ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE))
      .setPrimaryClip(ClipData.newPlainText("sleek theme",themeSnapshot()));sleekToast("theme copied");});
  nav.addView(exp);
  TextView imp=pill("import",false);imp.setOnClickListener(v->{try{
      String txt=((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE))
        .getPrimaryClip().getItemAt(0).getText().toString();
      applyThemeSnapshot(txt);sleekToast("theme imported");showThemeCreator();}
    catch(Exception ex){sleekToast("import failed — copy a theme first");}});
  LinearLayout.LayoutParams il=new LinearLayout.LayoutParams(-2,-2);il.leftMargin=dp(8);nav.addView(imp,il);
  TextView home=pill("✓  home",true);home.setOnClickListener(v->showHome());
  LinearLayout.LayoutParams hl=new LinearLayout.LayoutParams(-2,-2);hl.leftMargin=dp(8);nav.addView(home,hl);
  l.addView(nav);setRoot(sv);}
 // ---------- v9: home layouts ----------
 View normalHome(){LinearLayout c=col();
  int cols=Math.max(3,Math.min(7,sp.getInt("gridcols",6)));
  int rows=Math.max(3,Math.min(8,sp.getInt("gridrows",6)));
  List<App> list=new ArrayList<>();for(App a:favs())if(!list.contains(a))list.add(a);
  for(App a:apps)if(!hidden(a)&&!list.contains(a))list.add(a);
  int n=Math.min(cols*rows,list.size());
  for(int i=0;i<n;i+=cols){LinearLayout r=row();r.setPadding(0,dp(8),0,0);
   for(int j=i;j<Math.min(i+cols,n);j++){App a=list.get(j);
    LinearLayout tile=col();tile.setGravity(Gravity.CENTER);tile.setPadding(dp(2),dp(6),dp(2),dp(6));
    ImageView iv=new ImageView(this);iv.setImageDrawable(a.icon);
    int isz=sp.getInt("iconsize",46);
    tile.addView(iv,new LinearLayout.LayoutParams(dp(isz),dp(isz)));
    if(sp.getBoolean("showlabels",true)){TextView lb=mono(low(a),10,DIM);lb.setMaxLines(1);
     lb.setEllipsize(TextUtils.TruncateAt.END);lb.setGravity(Gravity.CENTER);lb.setPadding(0,dp(5),0,0);tile.addView(lb);}
    tile.setOnClickListener(v->launch(a));
    tile.setOnLongClickListener(v->{customize(a);return true;});
    r.addView(tile,new LinearLayout.LayoutParams(0,-2,1f));}
   for(int j=n-i;j<cols;j++)r.addView(new Space(this),new LinearLayout.LayoutParams(0,-2,1f));
   c.addView(r);}
  TextView all=mono("swipe up  ·  all apps",11,FAINT);all.setGravity(Gravity.CENTER);
  all.setPadding(0,dp(12),0,dp(4));all.setOnClickListener(v->showDrawer());c.addView(all);
  return c;}
 void alignClock(TextView t){String a=sp.getString("clockalign","left");
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
  if(a.equals("center")){lp.gravity=Gravity.CENTER_HORIZONTAL;t.setGravity(Gravity.CENTER);t.setPadding(0,0,0,0);}
  else if(a.equals("right")){lp.gravity=Gravity.RIGHT;t.setGravity(Gravity.RIGHT);t.setPadding(0,0,dp(28),0);}
  else t.setPadding(dp(28),0,0,0);
  t.setLayoutParams(lp);}
 View minimalClockHome(){LinearLayout c=col();c.setPadding(dp(6),dp(26),dp(6),0);
  List<App> fl=favs();int n=Math.min(Math.max(3,Math.min(6,sp.getInt("homecount",4))),fl.size());
  LinearLayout r=row();r.setGravity(Gravity.CENTER);
  for(int i=0;i<n;i++){App a=fl.get(i);LinearLayout tile=col();tile.setGravity(Gravity.CENTER);
   tile.setPadding(dp(2),dp(8),dp(2),dp(8));
   ImageView iv=new ImageView(this);iv.setImageDrawable(a.icon);
   int isz=sp.getInt("iconsize",54);
   tile.addView(iv,new LinearLayout.LayoutParams(dp(isz),dp(isz)));
   if(sp.getBoolean("showlabels",true)){TextView lb=mono(low(a),10,DIM);lb.setMaxLines(1);
    lb.setEllipsize(TextUtils.TruncateAt.END);lb.setGravity(Gravity.CENTER);lb.setPadding(0,dp(6),0,0);tile.addView(lb);}
   tile.setOnClickListener(v->launch(a));
   tile.setOnLongClickListener(v->{customize(a);return true;});
   r.addView(tile,new LinearLayout.LayoutParams(0,-2,1f));}
  c.addView(r);
  TextView all=mono("swipe up  ·  all apps",11,FAINT);all.setGravity(Gravity.CENTER);
  all.setPadding(0,dp(16),0,dp(4));all.setOnClickListener(v->showDrawer());c.addView(all);
  return c;}
 View minimalHome(){LinearLayout c=col();c.setPadding(dp(10),dp(18),dp(10),0);
  List<App> fl=favs();
  for(int i=0;i<Math.min(sp.getInt("homecount",8),fl.size());i++){App a=fl.get(i);
   LinearLayout r=row();r.setPadding(0,dp(11),0,dp(11));
   r.addView(mono("●  ",10,i%3==0?PINK:i%3==1?VIOLET:0xFF22D3EE));
   r.addView(serif(low(a),24,W));
   r.setOnClickListener(v->launch(a));
   r.setOnLongClickListener(v->{customize(a);return true;});c.addView(r);}
  TextView all=mono("all apps  ›",13,DIM);all.setPadding(0,dp(18),0,dp(8));
  all.setOnClickListener(v->showDrawer());c.addView(all);return c;}
 View mangoHome(){LinearLayout c=col();
  TextView sub=mono("favorites · tap scribble zone to draw",11,FAINT);c.addView(sub);
  List<App> fl=favs();LinearLayout r=row();r.setPadding(0,dp(14),0,dp(6));
  for(int i=0;i<Math.min(5,fl.size());i++){App a=fl.get(i);
   LinearLayout tile=col();tile.setGravity(Gravity.CENTER);
   ImageView iv=new ImageView(this);iv.setImageDrawable(a.icon);iv.setBackground(glass(30));
   iv.setPadding(dp(10),dp(10),dp(10),dp(10));
   tile.addView(iv,new LinearLayout.LayoutParams(dp(56),dp(56)));
   TextView lb=mono(low(a),9,DIM);lb.setMaxLines(1);lb.setPadding(0,dp(5),0,0);tile.addView(lb);
   tile.setOnClickListener(v->launch(a));
   tile.setOnLongClickListener(v->{customize(a);return true;});
   r.addView(tile,new LinearLayout.LayoutParams(0,-2,1f));}
  c.addView(r);
  TextView facet=pill("facets · change layout",false);
  facet.setOnClickListener(v->{sp.edit().putString("homestyle","facets").apply();showHome();});
  LinearLayout.LayoutParams fl2=new LinearLayout.LayoutParams(-2,-2);fl2.topMargin=dp(10);facet.setLayoutParams(fl2);
  c.addView(facet);return c;}
 View facetsHome(){LinearLayout c=col();c.addView(serif("choose a layout",26,W));
  c.addView(mono("this is how home will look · change anytime",11,DIM));
  String[][] layouts={{"minimalclock","Minimal Clock","DEFAULT · huge clock + favorites"},{"normal","Normal 6×6","clock + icons"},
   {"minimal","Text List","text favorites + scribble"},{"tiling","Tiling Glow","windows + stats"},
   {"mango","Mango","big clock + scribble"},
   {"frame","Frame","phone-frame list"},{"grid","Grid Glass","glass tiles"},
   {"list","List","favorites list"},{"terminal","Terminal","zsh window"}};
  for(int i=0;i<layouts.length;i+=2){LinearLayout r=row();r.setPadding(0,dp(10),0,0);
   for(int j=i;j<Math.min(i+2,layouts.length);j++){String[] lay=layouts[j];
    LinearLayout card=col();card.setBackground(glass(22));card.setPadding(dp(16),dp(16),dp(16),dp(16));
    boolean on=lay[0].equals(sp.getString("prevhomestyle","normal"));
    card.addView(serif(lay[1],19,on?PINK:W));card.addView(mono(lay[2],10,FAINT));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1f);lp.setMargins(dp(4),0,dp(4),0);
    card.setLayoutParams(lp);
    card.setOnClickListener(v->{sp.edit().putString("homestyle",lay[0]).putString("prevhomestyle",lay[0]).apply();
      sleekToast("layout · "+lay[1].toLowerCase(Locale.US));showHome();});
    r.addView(card);}
   c.addView(r);}
  return c;}
 View tilingHome(){LinearLayout c=col();
  LinearLayout bar=row();bar.setBackground(outline(0xCC0B0620,0xFF22D3EE,16));
  bar.setPadding(dp(12),dp(8),dp(12),dp(8));
  for(int i=1;i<=5;i++){TextView n=mono(" "+i+" ",12,i==1?W:FAINT);
   if(i==1)n.setBackground(gradPill());bar.addView(n);}
  bar.addView(mono("  "+new SimpleDateFormat("h:mm",Locale.US).format(new Date()),12,W),
    new LinearLayout.LayoutParams(0,-2,1f));
  bar.addView(mono(batteryPct()+"%",12,0xFFA3E635));c.addView(bar);
  ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();
  ((ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mi);
  int ramPct=mi.totalMem>0?(int)(100-(mi.availMem*100/mi.totalMem)):0;
  int opens=0;for(App a:apps)opens+=sp.getInt("count_"+a.pkg,0);
  c.addView(tileWindow("system","ram "+ramPct+"%  ·  battery "+batteryPct()+"%  ·  "+apps.size()+" apps  ·  "+opens+" opens",ramPct,0xFF22D3EE));
  List<App> fl=favs();
  for(int i=0;i<Math.min(6,fl.size());i+=2){LinearLayout r=row();r.setPadding(0,dp(10),0,0);
   for(int j=i;j<Math.min(i+2,fl.size());j++){App a=fl.get(j);
    LinearLayout win=col();win.setBackground(outline(0xCC0B0620,j%2==0?VIOLET:PINK,18));
    win.setPadding(dp(14),dp(12),dp(14),dp(12));
    LinearLayout hr=row();ImageView iv=new ImageView(this);iv.setImageDrawable(a.icon);
    hr.addView(iv,new LinearLayout.LayoutParams(dp(26),dp(26)));
    TextView nm=serif("  "+low(a),17,W);nm.setMaxLines(1);hr.addView(nm);win.addView(hr);
    win.addView(mono(category(a),10,FAINT));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1f);lp.setMargins(dp(4),0,dp(4),0);
    win.setLayoutParams(lp);win.setOnClickListener(v->launch(a));
    win.setOnLongClickListener(v->{customize(a);return true;});r.addView(win);}
   c.addView(r);}
  TextView all=mono("swipe up  ·  all apps",11,FAINT);all.setGravity(Gravity.CENTER);
  all.setPadding(0,dp(14),0,dp(4));all.setOnClickListener(v->showDrawer());c.addView(all);
  return c;}
 View tileWindow(String title,String body,int pct,int color){LinearLayout win=col();
  win.setBackground(outline(0xCC0B0620,color,18));win.setPadding(dp(16),dp(13),dp(16),dp(13));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);win.setLayoutParams(lp);
  win.addView(mono(title,11,color));win.addView(sans(body,13,W));
  LinearLayout track=row();track.setBackground(outline(0xFF1B0F33,LINE,8));
  LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,dp(8));tp.topMargin=dp(10);track.setLayoutParams(tp);
  View fill=new View(this);fill.setBackgroundColor(color);
  track.addView(fill,new LinearLayout.LayoutParams(0,-1,Math.max(1,Math.min(100,pct))));
  track.addView(new Space(this),new LinearLayout.LayoutParams(0,-1,Math.max(1,100-Math.min(100,pct))));
  win.addView(track);return win;}
 // ---------- v9: scribble (Mango-style, full) ----------
 List<float[]> normalizePts(List<float[]> pts,int n){List<float[]> out=new ArrayList<>();
  if(pts.isEmpty())return out;
  float minx=1e9f,maxx=-1e9f,miny=1e9f,maxy=-1e9f;
  for(float[] q:pts){minx=Math.min(minx,q[0]);maxx=Math.max(maxx,q[0]);miny=Math.min(miny,q[1]);maxy=Math.max(maxy,q[1]);}
  float w=Math.max(1,maxx-minx),h=Math.max(1,maxy-miny),s=Math.max(w,h);
  for(int i=0;i<n;i++){int idx=(int)((long)i*(pts.size()-1)/Math.max(1,n-1));
   float[] q=pts.get(idx);out.add(new float[]{(q[0]-minx)/s,(q[1]-miny)/s});}
  return out;}
 String encodePts(List<float[]> pts){StringBuilder sb=new StringBuilder();
  for(float[] q:normalizePts(pts,32)){if(sb.length()>0)sb.append(" ");
   sb.append(Math.round(q[0]*1000)).append(",").append(Math.round(q[1]*1000));}
  return sb.toString();}
 double ptsDistance(List<float[]> a,String encoded){List<float[]> na=normalizePts(a,32);
  String[] parts=encoded.trim().split(" ");if(parts.length<8||na.isEmpty())return 9;
  double sum=0;int n=Math.min(32,parts.length);
  for(int i=0;i<n;i++){String[] xy=parts[i].split(",");if(xy.length<2)continue;
   double dx=na.get(i)[0]-Integer.parseInt(xy[0])/1000.0;
   double dy=na.get(i)[1]-Integer.parseInt(xy[1])/1000.0;sum+=Math.sqrt(dx*dx+dy*dy);}
  return sum/n;}
 // returns pkg or action:xxx or null
 String recognizeScribble(List<float[]> pts){if(pts.size()<3)return null;
  String store=sp.getString("scribble_templates","");
  String best=null;double bestD=9;
  if(!store.isEmpty())for(String entry:store.split(";")){String[] f=entry.split("\\|",3);
   if(f.length<3)continue;double d=ptsDistance(pts,f[2]);
   if(d<bestD){bestD=d;best=f[1];}}
  if(best!=null&&bestD<0.22)return best;
  // letter fallback: shape heuristic
  float minx=1e9f,maxx=-1e9f,miny=1e9f,maxy=-1e9f;
  for(float[] q:pts){minx=Math.min(minx,q[0]);maxx=Math.max(maxx,q[0]);miny=Math.min(miny,q[1]);maxy=Math.max(maxy,q[1]);}
  float w=maxx-minx,h=maxy-miny;char guess=w<h*0.35f?'I':(h<w*0.35f?'T':'O');
  for(App a:apps)if(disp(a).toUpperCase(Locale.US).startsWith(String.valueOf(guess))&&!hidden(a))return a.pkg;
  return null;}
 void runScribbleResult(String result){if(result==null){sleekToast("no match — set up a scribble shortcut");return;}
  if(result.startsWith("action:")){doAction(result.substring(7));return;}
  for(App a:apps)if(a.pkg.equals(result)){launch(a);return;}
  sleekToast("that app is gone");}
 View scribbleZone(int heightDp,String where){LinearLayout c=col();
  c.setBackground(outline(0x99120A24,LINE,20));c.setPadding(dp(14),dp(10),dp(14),dp(10));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);c.setLayoutParams(lp);
  LinearLayout head=row();head.addView(mono("✎ scribble · draw a symbol or letter",11,DIM),
    new LinearLayout.LayoutParams(0,-2,1f));
  TextView setup=mono("setup ›",11,PINK);setup.setOnClickListener(v->showScribbleSetup());head.addView(setup);
  c.addView(head);
  ScribbleView svv=new ScribbleView(this);
  svv.paint.setColor(sp.getInt("scribblecolor",0xFF93C5FD));
  svv.paint.setStrokeWidth(dp(sp.getInt("scribblewidth",5)));
  c.addView(svv,new LinearLayout.LayoutParams(-1,dp(heightDp)));
  LinearLayout r=row();r.setPadding(0,dp(8),0,0);
  TextView clear=pill("clear",false);clear.setTextSize(12);clear.setOnClickListener(v->svv.clear());r.addView(clear);
  TextView go=pill("open  ›",true);go.setTextSize(12);
  go.setOnClickListener(v->runScribbleResult(recognizeScribble(svv.pts)));
  LinearLayout.LayoutParams gl=new LinearLayout.LayoutParams(-2,-2);gl.leftMargin=dp(8);r.addView(go,gl);
  c.addView(r);
  svv.setOnTouchListener((v,e)->{boolean handled=svv.onTouchEvent(e);
   if(e.getAction()==MotionEvent.ACTION_UP&&sp.getBoolean("scribble_auto",true)&&svv.pts.size()>8)
     new Handler(Looper.getMainLooper()).postDelayed(()->runScribbleResult(recognizeScribble(svv.pts)),350);
   return handled;});
  return c;}
 void showScribbleSetup(){screen="scribblesetup";ScrollView sv=new ScrollView(this);
  LinearLayout l=col();l.setPadding(dp(22),dp(52),dp(22),dp(28));l.setBackgroundColor(bg());sv.addView(l);
  l.addView(serif("scribble",32,W));
  TextView sub=mono("draw a symbol or type letters to open apps, websites or actions",11,DIM);
  sub.setPadding(0,dp(8),0,dp(10));l.addView(sub);
  LinearLayout heads=col();heads.setBackground(outline(0xFF3A2A12,0xFFB45309,18));
  heads.setPadding(dp(16),dp(13),dp(16),dp(13));l.addView(heads);
  heads.addView(sans("Heads up",14,0xFFFBBF24));
  heads.addView(sans("Any gesture drawn inside the drawing zone is captured by it and won't scroll, swipe, or perform the normal action. The rest of the screen keeps its normal gestures.",12,0xFFFDE68A));
  LinearLayout card=col();card.setBackground(glass(24));card.setPadding(dp(18),dp(6),dp(18),dp(10));
  LinearLayout.LayoutParams cl=new LinearLayout.LayoutParams(-1,-2);cl.topMargin=dp(14);card.setLayoutParams(cl);
  toggleRow(card,"show on home","drawing zone at bottom of home","scribble_home",false);
  toggleRow(card,"show on app drawer","drawing zone at bottom of drawer","scribble_drawer",false);
  toggleRow(card,"auto-open on lift","recognize when you lift your finger","scribble_auto",true);
  toggleRow(card,"gesture drawing","swipe actions can open scribble","scribble_enabled",false);
  intRow(card,"stroke width","dp","scribblewidth",new int[]{3,5,7,10});
  choiceRow(card,"stroke color","ink","scribblecolorname",new String[]{"sky","pink","violet","lime","white"},
    v->sp.edit().putString("scribblecolorname",v).putInt("scribblecolor",
      v.equals("pink")?PINK:v.equals("violet")?VIOLET:v.equals("lime")?0xFFA3E635:v.equals("white")?W:0xFF93C5FD).apply());
  navRow(card,"draw now","full-screen canvas",()->showScribble());
  l.addView(card);
  TextView sh=serif("shortcuts",24,W);sh.setPadding(0,dp(20),0,dp(6));l.addView(sh);
  String store=sp.getString("scribble_templates","");
  if(store.isEmpty())l.addView(mono("none yet — add one below",12,FAINT));
  else for(String entry:store.split(";")){String[] f=entry.split("\\|",3);if(f.length<3)continue;
   LinearLayout r=row();r.setPadding(0,dp(12),0,dp(12));
   r.addView(serif(f[0],19,W),new LinearLayout.LayoutParams(0,-2,1f));
   r.addView(mono(f[1].startsWith("action:")?f[1].substring(7):f[1],10,FAINT));
   TextView rm=mono("  ✕",15,DIM);rm.setOnClickListener(v->{
     List<String> keep=new ArrayList<>();
     for(String e2:sp.getString("scribble_templates","").split(";"))if(!e2.equals(entry)&&!e2.isEmpty())keep.add(e2);
     sp.edit().putString("scribble_templates",String.join(";",keep)).apply();
     sleekToast("scribble removed");showScribbleSetup();});
   r.addView(rm);l.addView(r);l.addView(hair(LINE));}
  TextView add=pill("+  add scribble shortcut",true);
  add.setOnClickListener(v->showScribbleAdd());
  LinearLayout.LayoutParams al=new LinearLayout.LayoutParams(-2,-2);al.topMargin=dp(16);add.setLayoutParams(al);l.addView(add);
  TextView back=pill("←  home",false);back.setOnClickListener(v->showHome());
  LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-2,-2);bl.topMargin=dp(12);back.setLayoutParams(bl);l.addView(back);
  setRoot(sv);}
 void showScribbleAdd(){screen="scribbleadd";LinearLayout l=col();
  l.setPadding(dp(22),dp(52),dp(22),dp(24));l.setBackgroundColor(bg());
  l.addView(serif("new scribble",28,W));
  l.addView(mono("1 · draw it   2 · name it   3 · pick what it opens",11,DIM));
  ScribbleView svv=new ScribbleView(this);
  svv.paint.setColor(sp.getInt("scribblecolor",0xFF93C5FD));
  svv.paint.setStrokeWidth(dp(sp.getInt("scribblewidth",5)));
  LinearLayout.LayoutParams sl=new LinearLayout.LayoutParams(-1,dp(300));sl.topMargin=dp(14);
  l.addView(svv,sl);
  EditText name=new EditText(this);name.setHint("name · e.g. heart, S, zigzag");
  name.setTextColor(W);name.setHintTextColor(FAINT);name.setTypeface(POP);
  name.setBackground(outline(GLASS,LINE,14));name.setPadding(dp(14),dp(12),dp(14),dp(12));
  LinearLayout.LayoutParams nl=new LinearLayout.LayoutParams(-1,-2);nl.topMargin=dp(12);l.addView(name,nl);
  LinearLayout r=row();r.setPadding(0,dp(14),0,0);
  TextView clear=pill("clear",false);clear.setOnClickListener(v->svv.clear());r.addView(clear);
  TextView pick=pill("pick app  ›",true);pick.setOnClickListener(v->{
    if(svv.pts.size()<5){sleekToast("draw your symbol first");return;}
    String nm=name.getText().toString().trim();if(nm.isEmpty())nm="scribble";
    final String fnm=nm.replace("|","").replace(";","");
    pickApp(a->{String entry=fnm+"|"+a.pkg+"|"+encodePts(svv.pts);
      String cur=sp.getString("scribble_templates","");
      sp.edit().putString("scribble_templates",cur.isEmpty()?entry:cur+";"+entry).apply();
      sleekToast("scribble saved · "+fnm+" → "+low(a));showScribbleSetup();});});
  LinearLayout.LayoutParams pl=new LinearLayout.LayoutParams(-2,-2);pl.leftMargin=dp(8);r.addView(pick,pl);
  TextView act=pill("pick action",false);act.setOnClickListener(v->{
    if(svv.pts.size()<5){sleekToast("draw your symbol first");return;}
    String nm=name.getText().toString().trim();if(nm.isEmpty())nm="scribble";
    final String fnm=nm.replace("|","").replace(";","");
    menuDialog("action",new String[]{"drawer","search","notifications","edit","widgets","settings","scribble"},
      w->{String[] acts={"drawer","search","notifications","edit","widgets","settings","scribble"};
        String entry=fnm+"|action:"+acts[w]+"|"+encodePts(svv.pts);
        String cur=sp.getString("scribble_templates","");
        sp.edit().putString("scribble_templates",cur.isEmpty()?entry:cur+";"+entry).apply();
        sleekToast("scribble saved · "+fnm);showScribbleSetup();});});
  LinearLayout.LayoutParams al2=new LinearLayout.LayoutParams(-2,-2);al2.leftMargin=dp(8);r.addView(act,al2);
  l.addView(r);
  TextView back=pill("←  back",false);back.setOnClickListener(v->showScribbleSetup());
  LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-2,-2);bl.topMargin=dp(14);back.setLayoutParams(bl);l.addView(back);
  setRoot(l);}

 // ---------- v9.1: custom status icons ----------
 static final String[] BATTERY_STYLES={"pill","ring","bar","segmented","percent","bolt","dot","off"};
 static final String[] WIFI_STYLES={"arcs","bars","dot","text","off"};
 static final String[] CLOCK_PRESETS={"Stacked Bold","Inline Sleek","Mono Terminal","Minimal Small","Huge Aurora","Date First","Battery + Date","24h Clean","No Clock"};
 boolean batteryCharging(){try{Intent i=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
   int st=i.getIntExtra(BatteryManager.EXTRA_STATUS,-1);
   return st==BatteryManager.BATTERY_STATUS_CHARGING||st==BatteryManager.BATTERY_STATUS_FULL;}
  catch(Exception e){return false;}}
 int wifiLevel(){try{android.net.wifi.WifiManager wm=(android.net.wifi.WifiManager)
    getApplicationContext().getSystemService(WIFI_SERVICE);
   if(wm==null||!wm.isWifiEnabled())return -1;
   int rssi=wm.getConnectionInfo().getRssi();
   return android.net.wifi.WifiManager.calculateSignalLevel(rssi,5);}
  catch(Exception e){return -1;}}
 class BatteryIconView extends View{Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  BatteryIconView(Context c){super(c);}
  protected void onMeasure(int w,int h){setMeasuredDimension(dp(46),dp(22));}
  protected void onDraw(Canvas cv){String style=sp.getString("batterystyle","pill");
   int pct=batteryPct();boolean ch=batteryCharging();
   int col=pct<=15?0xFFF87171:pct<=35?0xFFFBBF24:accent();
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(DIM);
   if(style.equals("ring")){p.setColor(0xFF3A2A5E);cv.drawCircle(dp(11),dp(11),dp(8),p);
    p.setColor(col);cv.drawArc(dp(3),dp(3),dp(19),dp(19),-90,pct*3.6f,false,p);
    p.setStyle(Paint.Style.FILL);p.setColor(W);p.setTextSize(dp(10));p.setTypeface(POP);
    cv.drawText(pct+(ch?"⚡":"%"),dp(24),dp(15),p);}
   else if(style.equals("bar")||style.equals("segmented")){p.setColor(0xFF3A2A5E);
    cv.drawRoundRect(dp(1),dp(6),dp(34),dp(16),dp(4),dp(4),p);
    p.setStyle(Paint.Style.FILL);p.setColor(col);
    if(style.equals("bar"))cv.drawRoundRect(dp(3),dp(8),dp(3+30*pct/100),dp(14),dp(3),dp(3),p);
    else for(int i=0;i<5;i++){if(pct>i*20)cv.drawRect(dp(4+i*6),dp(8),dp(8+i*6),dp(14),p);}
    p.setColor(W);p.setTextSize(dp(10));p.setTypeface(POP);cv.drawText(ch?"⚡":pct+"",dp(37),dp(15),p);}
   else if(style.equals("percent")){p.setStyle(Paint.Style.FILL);p.setColor(col);
    p.setTextSize(dp(13));p.setTypeface(POP);cv.drawText(pct+"%"+(ch?" ⚡":""),0,dp(16),p);}
   else if(style.equals("bolt")){p.setStyle(Paint.Style.FILL);p.setColor(ch?0xFFFBBF24:col);
    p.setTextSize(dp(16));p.setTypeface(POP);cv.drawText("⚡"+pct,0,dp(17),p);}
   else if(style.equals("dot")){p.setStyle(Paint.Style.FILL);p.setColor(col);
    cv.drawCircle(dp(8),dp(11),dp(4+Math.max(1,pct/25)),p);
    p.setColor(W);p.setTextSize(dp(10));p.setTypeface(POP);cv.drawText(pct+"",dp(18),dp(15),p);}
   else{p.setColor(DIM);cv.drawRoundRect(dp(1),dp(5),dp(30),dp(17),dp(5),dp(5),p);
    p.setStyle(Paint.Style.FILL);p.setColor(col);
    cv.drawRoundRect(dp(3),dp(7),dp(3+26*pct/100),dp(15),dp(3),dp(3),p);
    p.setColor(DIM);cv.drawRect(dp(31),dp(9),dp(34),dp(13),p);
    p.setColor(W);p.setTextSize(dp(10));p.setTypeface(POP);cv.drawText(ch?"⚡":pct+"",dp(37),dp(15),p);}}}
 class WifiIconView extends View{Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  WifiIconView(Context c){super(c);}
  protected void onMeasure(int w,int h){setMeasuredDimension(dp(34),dp(22));}
  protected void onDraw(Canvas cv){String style=sp.getString("wifistyle","arcs");
   int lvl=wifiLevel();int col=lvl<0?FAINT:accent();
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setStrokeCap(Paint.Cap.ROUND);
   if(style.equals("bars")){p.setStyle(Paint.Style.FILL);
    for(int i=0;i<4;i++){p.setColor(lvl>i?col:0xFF3A2A5E);
     cv.drawRoundRect(dp(2+i*7),dp(18-(i+1)*4),dp(6+i*7),dp(19),dp(2),dp(2),p);}}
   else if(style.equals("dot")){p.setStyle(Paint.Style.FILL);p.setColor(col);
    cv.drawCircle(dp(8),dp(11),dp(3+Math.max(0,lvl)),p);
    p.setColor(W);p.setTextSize(dp(10));p.setTypeface(POP);
    cv.drawText(lvl<0?"off":"wifi",dp(16),dp(15),p);}
   else if(style.equals("text")){p.setStyle(Paint.Style.FILL);p.setColor(col);
    p.setTextSize(dp(11));p.setTypeface(POP);cv.drawText(lvl<0?"wifi off":"wifi "+lvl+"/4",0,dp(15),p);}
   else{for(int i=0;i<3;i++){p.setColor(lvl>i?col:0xFF3A2A5E);
     float r=dp(5+i*5);cv.drawArc(dp(15)-r,dp(19)-r,dp(15)+r,dp(19)+r,-135,90,false,p);}
    p.setStyle(Paint.Style.FILL);p.setColor(lvl>0?col:FAINT);
    cv.drawCircle(dp(15),dp(19),dp(2),p);}}}
 View statusIconsRow(){LinearLayout r=row();
  String pos=sp.getString("statuspos","right");
  if(pos.equals("right"))r.addView(new Space(this),new LinearLayout.LayoutParams(0,-2,1f));
  if(sp.getBoolean("statusclock",false))
   r.addView(mono(new SimpleDateFormat(sp.getBoolean("clock24",false)?"HH:mm":"h:mm",Locale.US).format(new Date())+"  ",12,DIM));
  if(!sp.getString("wifistyle","arcs").equals("off"))r.addView(new WifiIconView(this));
  if(!sp.getString("batterystyle","pill").equals("off")){
   LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-2,-2);bl.leftMargin=dp(8);
   r.addView(new BatteryIconView(this),bl);}
  if(pos.equals("left"))r.addView(new Space(this),new LinearLayout.LayoutParams(0,-2,1f));
  r.setOnLongClickListener(v->{showSettings("look");return true;});
  return r;}
 // ---------- clock/date presets ----------
 void applyClockPreset(String name){SharedPreferences.Editor e=sp.edit();
  e.putString("clockpreset",name).putBoolean("showclock",true).putBoolean("showdate",true);
  if(name.equals("Stacked Bold"))e.putString("clockstyle","stacked").putInt("clocksize",92)
    .putString("datefmt","EEEE  MMM  d").putBoolean("showbattery",false);
  else if(name.equals("Inline Sleek"))e.putString("clockstyle","inline").putInt("clocksize",64)
    .putString("datefmt","EEEE  MMM  d");
  else if(name.equals("Mono Terminal"))e.putString("clockstyle","mono").putInt("clocksize",48)
    .putString("datefmt","yyyy-MM-dd").putBoolean("clock24",true);
  else if(name.equals("Minimal Small"))e.putString("clockstyle","inline").putInt("clocksize",36)
    .putString("datefmt","EEE, MMM d");
  else if(name.equals("Huge Aurora"))e.putString("clockstyle","stacked").putInt("clocksize",104)
    .putString("bgpreset","aurora").putInt("bgintensity",75);
  else if(name.equals("Date First"))e.putString("clockstyle","inline").putInt("clocksize",44)
    .putString("datefmt","EEEE, MMMM d");
  else if(name.equals("Battery + Date"))e.putString("clockstyle","inline").putInt("clocksize",60)
    .putBoolean("showbattery",true);
  else if(name.equals("24h Clean"))e.putString("clockstyle","inline").putInt("clocksize",60)
    .putBoolean("clock24",true).putString("datefmt","EEE, MMM d");
  else if(name.equals("No Clock"))e.putBoolean("showclock",false);
  e.apply();sleekToast("clock · "+name.toLowerCase(Locale.US));}
 void showClockPresets(){screen="clockpresets";ScrollView sv=new ScrollView(this);
  LinearLayout l=col();l.setPadding(dp(22),dp(52),dp(22),dp(28));l.setBackgroundColor(bg());sv.addView(l);
  l.addView(serif("clock + date",30,W));
  TextView sub=mono("presets · tap to apply, tweak after",11,DIM);
  sub.setPadding(0,dp(8),0,dp(12));l.addView(sub);
  for(String name:CLOCK_PRESETS){LinearLayout card=col();card.setBackground(glass(24));
   card.setPadding(dp(18),dp(14),dp(18),dp(14));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(10);card.setLayoutParams(lp);
   boolean on=name.equals(sp.getString("clockpreset",""));
   card.addView(serif(name.equals("Stacked Bold")||name.equals("Huge Aurora")
     ?new SimpleDateFormat("h",Locale.US).format(new Date())+"\n"+new SimpleDateFormat("mm",Locale.US).format(new Date())
     :name.equals("No Clock")?"—":new SimpleDateFormat("h:mm",Locale.US).format(new Date()),
     name.equals("Minimal Small")?26:40,on?PINK:W));
   card.addView(mono(name+"  ·  "+new SimpleDateFormat("EEEE, MMM d",Locale.US).format(new Date()),11,FAINT));
   card.setOnClickListener(v->{applyClockPreset(name);showHome();});l.addView(card);}
  TextView back=pill("←  settings",false);back.setOnClickListener(v->showSettings("look"));
  LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-2,-2);bl.topMargin=dp(18);back.setLayoutParams(bl);l.addView(back);
  setRoot(sv);}
 // ---------- root / RR tab ----------
 boolean rootDetected(){String[] pkgs={"com.topjohnwu.magisk","com.sleekmagisk.app",
    "me.weishu.kernelsu","me.bmax.apatch"};
  for(String pk:pkgs)try{getPackageManager().getPackageInfo(pk,0);return true;}catch(Exception e){}
  String[] paths={"/system/bin/su","/system/xbin/su","/sbin/su","/data/adb/magisk","/data/adb/ksu"};
  for(String pa:paths)if(new java.io.File(pa).exists())return true;
  return sp.getBoolean("root_forceshow",false);}
 void runRoot(String label,String cmd){new Thread(()->{String out="";boolean ok=false;
   try{java.lang.Process pr=Runtime.getRuntime().exec(new String[]{"su","-c",cmd});
     java.io.BufferedReader br=new java.io.BufferedReader(new java.io.InputStreamReader(pr.getInputStream()));
     String line;StringBuilder sb=new StringBuilder();
     while((line=br.readLine())!=null&&sb.length()<600)sb.append(line).append("\n");
     ok=pr.waitFor()==0;out=sb.toString().trim();}
   catch(Exception ex){out=ex.getClass().getSimpleName();}
   final boolean fok=ok;final String fout=out;
   runOnUiThread(()->sleekToast(label+(fok?" ✓":" ✗")+(fout.isEmpty()?"":" · "+fout.replace("\n"," "))));
  }).start();}
 void confirmRoot(String title,String msg,String cmd){
  new AlertDialog.Builder(this).setTitle(title).setMessage(msg)
   .setNegativeButton("cancel",null)
   .setPositiveButton("do it",(d,w)->runRoot(title,cmd)).show();}
 void openPkg(String pk,String label){try{Intent i=getPackageManager().getLaunchIntentForPackage(pk);
    if(i==null)throw new Exception("no");startActivity(i);}
   catch(Exception e){sleekToast(label+" not found");}}

}
