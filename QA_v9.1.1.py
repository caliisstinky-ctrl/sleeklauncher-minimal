import zipfile,re,pathlib,hashlib
home=pathlib.Path.home()
apk=home/"workspace/your_files/sleeklauncher-v9.1.1.apk"
src=(home/"workspace/sleek-launcher-minimal/src/com/sleeklauncher/minimal/MainActivity.java").read_text()
dex=zipfile.ZipFile(apk).read("classes.dex")
checks=[]
def ck(name,cond):checks.append((name,bool(cond)))
def arr(name):
 m=re.search(name+r'=\{([^}]+)\}',src);return m.group(1).count('"')//2
ck("toast>=20",arr("TOAST_PRESETS")>=20)
ck("presets>=12",arr("LAUNCHER_PRESETS")>=12)
ck("bg>=9",arr("BG_PRESETS")>=9)
ck("battery styles>=7",arr("BATTERY_STYLES")>=7)
ck("wifi styles>=4",arr("WIFI_STYLES")>=4)
ck("clock presets>=8",arr("CLOCK_PRESETS")>=8)
for hs in ["minimalclock","normal","minimal","mango","tiling","facets","list","grid","terminal"]:
 ck("home "+hs,f'hs.equals("{hs}")' in src)
ck("frame fallback","phoneFrame()" in src)
for tab in ["look","home","drawer","themes","scribble","system","root"]:
 ck("tab "+tab,tab in src)
ck("root only conditional","if(rootDetected())tabList.add" in src)
ck("scribble home+drawer","scribble_home" in src and "scribble_drawer" in src)
ck("scribble templates","scribble_templates" in src)
ck("theme slots","themeslot" in src)
ck("status icons","BatteryIconView" in src and "WifiIconView" in src)
ck("root options count",src.count("runRoot(")+src.count("confirmRoot(")>=40)
for needle in [b"Minimal Clock",b"Text List",b"minimalclock",b"clockalign",b"Default Normal 6x6",b"Tiling Glow",b"theme creator",b"toast presets",b"Heads up",b"Stacked Bold",b"reboot recovery",b"fstrim",b"private DNS"]:
 ck("dex "+needle.decode(),needle in dex)
man=(home/"workspace/sleek-launcher-minimal/AndroidManifest.xml").read_text()
ck("no INTERNET","INTERNET" not in man)
ck("version 9.1.1/911",'versionCode="911"' in man and 'versionName="9.1.1"' in man)
ck("label SleekLauncher",'android:label="SleekLauncher"' in man)
ck("fresh default minimal clock",'freshInstall' in src and '"preset","Minimal Clock"' in src)
ck("monet engine","getWallpaperColors" in src and "system_accent1_200" in src and "monetmode" in src)
ck("monet customizable","monetintensity" in src and "monet_glass" in src and "monet_clock" in src and "monet_bg" in src)
ck("presets customizable note","fully customizable" in src and "showThemeCreator" in src)
ck("monet watcher listener","addOnColorsChangedListener" in src and "removeOnColorsChangedListener" in src)
ck("monet wallpaper broadcast fallback","ACTION_WALLPAPER_CHANGED" in src and "RECEIVER_NOT_EXPORTED" in src)
ck("monet dominant counts","getAllColors" in src and "most used" in src and "smart dominant" in src)
ck("monet auto lock notify","monet_auto" in src and "monet_notify" in src and "locked accent" in src)
ck("monet target home lock both","monettarget" in src and "FLAG_LOCK" in src and '"both"' in src)
ck("monet signature share","monet_last_sig" in src and "monet_last_share" in src and "monetReadout" in src)
ck("monet debounce pending","monetScheduleApply" in src and "monetPending" in src and "450" in src)
ck("monet theme snapshot","monetpick" in src and "monet_auto" in src)
for needle in [b"auto-detect wallpaper",b"smart dominant",b"most used",b"monet updated",b"re-scan wallpaper now"]:
 ck("dex "+needle.decode(),needle in dex)
fails=[n for n,ok in checks if not ok]
for n,ok in checks:print(("PASS " if ok else "FAIL ")+n)
print(f"{len(checks)-len(fails)}/{len(checks)} passed")
print("sha256",hashlib.sha256(apk.read_bytes()).hexdigest(),"size",apk.stat().st_size)
print("rows toggle/choice/int/nav",src.count("toggleRow(card"),src.count("choiceRow(card"),src.count("intRow(card"),src.count("navRow(card"))
raise SystemExit(1 if fails else 0)
