package com.sleeklauncher.minimal;
import android.app.*;import android.content.*;import android.content.pm.LauncherApps;import android.content.pm.ShortcutInfo;import android.content.pm.*;import android.graphics.*;import android.graphics.drawable.*;import android.os.*;import android.text.*;import android.view.*;import android.view.inputmethod.InputMethodManager;import android.widget.*;
import java.util.*;import java.text.SimpleDateFormat;
// Sleek Launcher Minimal v8.0.0 — original code. Calm structure Cali
// pointed at, refined to Sleek taste: Phantom Violet AMOLED, violet glass
// hairlines, pink micro-dot, serif+mono lowercase, huge clock, phone-frame list.
public class MainActivity extends Activity{
 static class App{String label,pkg,cls;Drawable icon;App(String l,String p,String c,Drawable i){label=l;pkg=p;cls=c;icon=i;}}
 List<App> apps=new ArrayList<>();SharedPreferences sp;String screen="home",tab="look",cat="all",query="";
 long lastMenuAt=0;int settingsScrollY=0;Handler clockH=new Handler(Looper.getMainLooper());
 Runnable clockTick=()->{if(screen.equals("home"))showHome();};
 int W=0xFFFFFFFF,DIM=0xFFCDBFF2,FAINT=0xFF9A8AC7,LINE=0xFF4A3578,CARD=0xFF120A24,VIOLET=0xFFA855F7,DEEP=0xFF6D28D9,PINK=0xFFFF4FA3,GLASS=0x261A0B26;Typeface POP;
 protected void onCreate(Bundle b){super.onCreate(b);sp=getSharedPreferences("sleek2",0);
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
  try{POP=Typeface.createFromAsset(getAssets(),"fonts/poppins_regular.ttf");}catch(Exception e){POP=Typeface.SANS_SERIF;}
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
 int accent(){return sp.getInt("accent",VIOLET);}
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
 GradientDrawable glass(int radius){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xE61A0B26,0xE60D0618});g.setCornerRadius(dp(radius));g.setStroke(Math.max(1,dp(1)),LINE);return g;}
 GradientDrawable gradPill(){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{PINK,VIOLET,DEEP});g.setCornerRadius(dp(28));return g;}
 void setRoot(View v){FrameLayout root=new FrameLayout(this);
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
  catch(Exception e){Toast.makeText(this,"can't open "+low(a),0).show();}}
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
  FrameLayout wrap=new FrameLayout(this);if(!sp.getBoolean("wallpaper_visible",false))wrap.setBackgroundColor(bg());
  LinearLayout l=col();l.setPadding(dp(28+elI("clock","x",0)),dp(64+elI("clock","y",0)),dp(28),dp(18));
  String time=new SimpleDateFormat(sp.getBoolean("clock24",false)?"HH:mm":"h:mm",Locale.US).format(new Date());
  if(sp.getBoolean("showclock",true)){TextView clock=serif(elS("clock","label","").isEmpty()?time:elS("clock","label",""),sp.getInt("clocksize",76),W);
   applyEl(clock,"clock",sp.getInt("clocksize",76),W,"serif");
   clock.setPadding(dp(28),0,0,0);clock.setOnLongClickListener(v->{showHomeMenu();return true;});l.addView(clock);
   LinearLayout hr=row();hr.setPadding(0,dp(14),0,dp(12));View line=hair(elColor("hairline",VIOLET));line.setAlpha(elI("hairline","opacity",100)/100f);
   int lw=(int)(getResources().getDisplayMetrics().widthPixels*sp.getInt("linew",62)/100f);
   hr.addView(line,new LinearLayout.LayoutParams(lw,Math.max(1,dp(1))));l.addView(hr);}
  if(sp.getBoolean("showdate",true)){String df=sp.getString("datefmt","EEEE  MMM  d");
   TextView d=mono((elS("date","label","").isEmpty()?new SimpleDateFormat(df,Locale.US).format(new Date()):elS("date","label",""))
     +(sp.getBoolean("showbattery",false)?"   ·   "+batteryPct()+"%":""),15,DIM);
   applyEl(d,"date",15,DIM,"mono");
   d.setPadding(dp(64+elI("date","x",0)),dp(elI("date","y",0)),0,0);d.setLetterSpacing(0.04f);
   LinearLayout drow=row();drow.addView(d);
   TextView dot=sans(" ●",8,PINK);dot.setAlpha(elI("dot","opacity",100)/100f);
   if(sp.getBoolean("pinkdot",true))drow.addView(dot);l.addView(drow);}
  // placed widgets (compact hairline cards in the empty field)
  for(String w:new String[]{"clockdate","specs","screentime","weather","notes"})
   if(sp.getBoolean("widget_"+w,false))l.addView(widgetCard(w,true));
  Space spc=new Space(this);l.addView(spc,new LinearLayout.LayoutParams(-1,0,1f));
  String hs=sp.getString("homestyle","frame");
  if(hs.equals("terminal"))l.addView(terminalHome());
  else if(hs.equals("grid"))l.addView(gridHome());
  else if(hs.equals("list"))l.addView(listHome());
  else if(sp.getBoolean("widget_applist",true))l.addView(phoneFrame());
  else{TextView all=mono("all apps  ›",15,DIM);all.setGravity(Gravity.CENTER);all.setPadding(0,dp(16),0,dp(16));
   all.setOnClickListener(v->showDrawer());l.addView(all);}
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
  TextView foot=mono("sleek  v8.0.0",11,FAINT);foot.setPadding(dp(18),dp(12),dp(18),dp(14));foot.setLetterSpacing(0.08f);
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
  TextView t2=pill("mail",false);t2.setOnClickListener(v->Toast.makeText(this,"no mail widgets — sleek set only",0).show());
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
     if(sys){Toast.makeText(this,"system app — disable it in app info",1).show();
      startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
       android.net.Uri.parse("package:"+a.pkg)));}
     else try{startActivity(new Intent(Intent.ACTION_DELETE,android.net.Uri.parse("package:"+a.pkg)));}
      catch(Exception ex){Toast.makeText(this,"uninstall unavailable",0).show();}}});}
 void refreshScreen(){if(screen.equals("drawer"))showDrawer();else if(screen.equals("editfav"))editFavorites();else showHome();}
 void splitScreen(App a){try{Intent i=new Intent();i.setClassName(a.pkg,a.cls);
    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT|Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
    ActivityOptions o=ActivityOptions.makeBasic();
    int h=getResources().getDisplayMetrics().heightPixels,w2=getResources().getDisplayMetrics().widthPixels;
    o.setLaunchBounds(new Rect(0,h/2,w2,h));startActivity(i,o.toBundle());
    Toast.makeText(this,"split: "+low(a)+" (bottom half if supported)",0).show();}
   catch(Exception ex){Toast.makeText(this,"split not supported for "+low(a),0).show();launch(a);}}
 void forceStop(App a){new Thread(()->{boolean ok=false;
   try{java.lang.Process pr=Runtime.getRuntime().exec(new String[]{"su","-c","am force-stop "+a.pkg});
     ok=pr.waitFor()==0;}catch(Exception ex){}
   boolean f=ok;runOnUiThread(()->{if(f)Toast.makeText(this,"force-stopped "+low(a),0).show();
     else{Toast.makeText(this,"root unavailable — opening app info to force stop",1).show();
      startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        android.net.Uri.parse("package:"+a.pkg)));}});}).start();}
 void appShortcuts(App a){try{LauncherApps la=(LauncherApps)getSystemService(LAUNCHER_APPS_SERVICE);
    LauncherApps.ShortcutQuery q=new LauncherApps.ShortcutQuery();q.setPackage(a.pkg);
    q.setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC|LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST|LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED);
    List<ShortcutInfo> list=la.getShortcuts(q,android.os.Process.myUserHandle());
    if(list==null||list.isEmpty()){Toast.makeText(this,"no shortcuts for "+low(a),0).show();return;}
    String[] names=new String[list.size()];
    for(int i=0;i<list.size();i++)names[i]=String.valueOf(list.get(i).getShortLabel());
    menuDialog(low(a)+" shortcuts",names,w->{
      try{la.startShortcut(list.get(w),null,null);}catch(Exception ex){Toast.makeText(this,"shortcut failed",0).show();}});}
   catch(Exception ex){Toast.makeText(this,"shortcuts unavailable: "+ex.getClass().getSimpleName(),0).show();}}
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
  if(sp.getBoolean("lockhome",false)){Toast.makeText(this,"home locked",0).show();return;}
  LinearLayout card=col();card.setBackground(outline(CARD,VIOLET,24));card.setPadding(dp(20),dp(18),dp(20),dp(14));
  TextView head=mono("home screen",12,DIM);head.setLetterSpacing(0.1f);card.addView(head);
  TextView ttl=serif("sleek",28,W);ttl.setPadding(0,dp(4),0,dp(12));card.addView(ttl);
  String[][] tiles={{"✦","customize"},{"▦","widgets"},{"▣","wallpaper"},{"◎","settings"},{"★","shortcuts"},{"✎","gestures"}};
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
      else if(t[1].equals("shortcuts"))showShortcuts();else showSettings("home");});
    r.addView(tile);}
   card.addView(r);}
  LinearLayout chips=row();chips.setPadding(0,dp(10),0,0);
  for(String hs:new String[]{"frame","list","grid","terminal"}){TextView ch=pill(hs,hs.equals(sp.getString("homestyle","frame")));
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
  TextView foot=mono("sleek  v8.0.0  ·  hold empty home = this menu",11,FAINT);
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
  TextView search=pill("⌕ jump",false);search.setOnClickListener(v->menuDialog("jump to",new String[]{"look","home + gestures","drawer","system","customize elements","favorites","shortcuts","widgets","wallpaper"},w->{String[] d={"look","home","drawer","system"};if(w<4)showSettings(d[w]);else if(w==4)showElements();else if(w==5)editFavorites();else if(w==6)showShortcuts();else if(w==7)showWidgets();else showWallpapers();}));head.addView(search);l.addView(head);
  // segmented look/home/drawer/system
  LinearLayout seg=row();seg.setBackground(outline(GLASS,LINE,26));seg.setPadding(dp(4),dp(4),dp(4),dp(4));
  LinearLayout.LayoutParams sl=new LinearLayout.LayoutParams(-1,-2);sl.topMargin=dp(18);seg.setLayoutParams(sl);
  for(String tb:new String[]{"look","home","drawer","system"}){
   TextView c=mono(tb,14,W);c.setGravity(Gravity.CENTER);c.setPadding(0,dp(10),0,dp(10));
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
   toggleRow(card,"wallpaper visible","show system wallpaper behind home","wallpaper_visible",false);
   navRow(card,"wallpaper","black, gradients, system picker",()->showWallpapers());
   toggleRow(card,"floating dock","glass dock on home","dock",true);
   toggleRow(card,"glance card","battery + app count glass card","glance",true);
   toggleRow(card,"search pill","glass search pill on home","searchpill",true);
   toggleRow(card,"pink micro-dot","tiny, next to date","pinkdot",true);
   navRow(card,"customize each element","size · position · color · font · opacity · shape · label · icon",()->showElements());
  }else if(tab.equals("home")){
   choiceRow(card,"home style","frame · list a–z · grid glass · terminal","homestyle",
     new String[]{"frame","list","grid","terminal"},v->sp.edit().putString("homestyle",v).apply());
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
     Toast.makeText(this,"unhidden",0).show();});
  }else{
   navRow(card,"default home app","android settings ›",()->{
     try{startActivity(new Intent(android.provider.Settings.ACTION_HOME_SETTINGS));}
     catch(Exception e){Toast.makeText(this,"open android settings › apps › default apps",1).show();}});
   navRow(card,"language","follows android",()->
     Toast.makeText(this,"language follows android settings",0).show());
   navRow(card,"replay setup","calm defaults again",()->{applyCalm();showHome();});
   navRow(card,"export settings","copy to clipboard",()->{
     StringBuilder sb=new StringBuilder();
     for(Map.Entry<String,?> e:sp.getAll().entrySet())sb.append(e.getKey()).append("=").append(e.getValue()).append("\n");
     ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("sleek",sb.toString()));
     Toast.makeText(this,"copied",0).show();});
   navRow(card,"import settings","from clipboard",()->{
     try{String txt=((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).getPrimaryClip().getItemAt(0).getText().toString();
      SharedPreferences.Editor e=sp.edit();
      for(String line:txt.split("\n")){int i=line.indexOf("=");if(i<1)continue;
       String k=line.substring(0,i),val=line.substring(i+1);
       if(val.equals("true")||val.equals("false"))e.putBoolean(k,Boolean.parseBoolean(val));
       else try{e.putInt(k,Integer.parseInt(val));}catch(Exception ex){e.putString(k,val);}}
      e.apply();Toast.makeText(this,"imported",0).show();showHome();
     }catch(Exception e){Toast.makeText(this,"import failed",0).show();}});
   navRow(card,"report a bug","copies a report stub",()->{
     ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(
       ClipData.newPlainText("sleek","Cali's Muse Bug Report: sleek launcher v8.0.0 — "));
     Toast.makeText(this,"stub copied — paste it to muse",0).show();});
   navRow(card,"privacy","no internet · no trackers · on-device",()->
     Toast.makeText(this,"no internet permission, nothing leaves the phone",1).show());
   navRow(card,"start over","wipe sleek settings",()->
     new AlertDialog.Builder(this).setTitle("start over?").setMessage("wipe all sleek settings?")
      .setPositiveButton("wipe",(d,w)->{sp.edit().clear().apply();applyCalm();showHome();})
      .setNegativeButton("cancel",null).show());
   TextView ver=mono("sleek launcher minimal  v8.0.0",11,FAINT);ver.setPadding(0,dp(16),0,dp(6));card.addView(ver);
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
  r.setOnClickListener(v->{sp.edit().putBoolean(key,!sp.getBoolean(key,def)).apply();showSettings(tab);});}
 void choiceRow(LinearLayout card,String title,String sub,String key,String[] opts,java.util.function.Consumer<String> cb){
  LinearLayout r=settingRow(card,title,sub);
  String cur=key.equals("pureblack")?(sp.getBoolean("pureblack",true)?"pure black":"soft black"):sp.getString(key,opts[0]);
  r.addView(mono(cur+"  ›",13,DIM));
  r.setOnClickListener(v->menuDialog(title,opts,w->{cb.accept(opts[w]);showSettings(tab);}));}
 void intRow(LinearLayout card,String title,String sub,String key,int[] vals){
  LinearLayout r=settingRow(card,title,sub);int cur=sp.getInt(key,vals[0]);
  r.addView(mono(cur+"  ›",13,DIM));
  String[] opts=new String[vals.length];for(int i=0;i<vals.length;i++)opts[i]=String.valueOf(vals[i]);
  r.setOnClickListener(v->menuDialog(title,opts,w->{
    sp.edit().putInt(key,vals[w]).apply();showSettings(tab);}));}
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
     sp.edit().putBoolean("wallpaper_visible",idx!=0).apply();Toast.makeText(this,idx==0?"pure black":"wallpaper set + visible on home",0).show();showHome();}catch(Exception e){Toast.makeText(this,"wallpaper failed",0).show();}});
   l.addView(r);l.addView(hair(LINE));}
  LinearLayout sys=row();sys.setPadding(0,dp(15),0,dp(15));
  sys.addView(serif("system picker",20,W),new LinearLayout.LayoutParams(0,-2,1f));sys.addView(mono("›",16,DIM));
  sys.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_SET_WALLPAPER));}
    catch(Exception e){Toast.makeText(this,"no picker",0).show();}});
  l.addView(sys);l.addView(hair(LINE));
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
  TextView sub=mono("draw a letter — first app with that letter opens",11,DIM);sub.setPadding(0,dp(8),0,dp(14));l.addView(sub);
  ScribbleView svv=new ScribbleView(this);l.addView(svv,new LinearLayout.LayoutParams(-1,dp(380)));
  LinearLayout r=row();r.setPadding(0,dp(16),0,0);
  TextView clear=pill("clear",false);clear.setOnClickListener(v->svv.clear());r.addView(clear);
  TextView go=pill("open  ›",true);go.setOnClickListener(v->{
    if(svv.pts.size()<3){Toast.makeText(this,"draw first",0).show();return;}
    float minx=1e9f,maxx=-1e9f,miny=1e9f,maxy=-1e9f;
    for(float[] q:svv.pts){minx=Math.min(minx,q[0]);maxx=Math.max(maxx,q[0]);miny=Math.min(miny,q[1]);maxy=Math.max(maxy,q[1]);}
    float w=maxx-minx,h=maxy-miny;char guess=w<h*0.35f?'I':(h<w*0.35f?'T':'O');
    for(App a:apps)if(disp(a).toUpperCase().startsWith(String.valueOf(guess))&&!hidden(a)){launch(a);return;}
    Toast.makeText(this,"no match",0).show();});
  LinearLayout.LayoutParams gl=new LinearLayout.LayoutParams(-2,-2);gl.leftMargin=dp(10);r.addView(go,gl);
  TextView back=pill("← home",false);back.setOnClickListener(v->showHome());
  LinearLayout.LayoutParams bl2=new LinearLayout.LayoutParams(-2,-2);bl2.leftMargin=dp(10);r.addView(back,bl2);
  l.addView(r);setRoot(l);}
 void doAction(String a){if(a.equals("drawer")||a.equals("search"))showDrawer();
  else if(a.equals("notifications")){try{Object sb=getSystemService("statusbar");
    sb.getClass().getMethod("expandNotificationsPanel").invoke(sb);}
   catch(Exception e){Toast.makeText(this,"notifications gesture blocked by android — swipe from top",1).show();}}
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
 protected void onPause(){super.onPause();clockH.removeCallbacks(clockTick);}
 protected void onResume(){super.onResume();loadApps();if(screen.equals("home"))showHome();}
}
