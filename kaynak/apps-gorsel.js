// Renstek Apps sayfa görüntüleri ve afişi: node kaynak/apps-gorsel.js <emulator adı> <renstek-apps repo klasörü>
// Önce oyunlar emülatörde kurulu olmalı ("Play" görünsün). Kurallar oyun sayfalarındakiyle aynı: İngilizce, saat 10:00
const {execFileSync:x}=require('child_process'),fs=require('fs'),os=require('os'),path=require('path'),{pathToFileURL}=require('url');
const adb=path.join(os.homedir(),'Android/Sdk/platform-tools/adb'),P='com.renstek.gamelauncher',[dev,repo]=process.argv.slice(2),docs=path.join(repo,'docs');
const a=(...c)=>x(adb,['-s',dev,...c],{maxBuffer:1e8,stdio:['ignore','pipe','ignore']}),sh=c=>a('shell',c),wait=ms=>Atomics.wait(new Int32Array(new SharedArrayBuffer(4)),0,0,ms);
const tap=(px,py,ms=900)=>{sh(`input tap ${px} ${py}`);wait(ms)},demo=c=>sh('am broadcast -a com.android.systemui.demo '+c);
const shot=(n,w)=>{const f=path.join(os.tmpdir(),n+'.png');fs.writeFileSync(f,a('exec-out','screencap','-p'));x('ffmpeg',['-v','error','-y','-i',f,'-vf',`scale=${w}:-1:flags=lanczos`,path.join(docs,n+'.png')])};
const bar=()=>{for(const c of ['enter','clock -e hhmm 1000','battery -e level 100 -e plugged false','network -e wifi show -e level 4 -e fully true','network -e mobile hide','notifications -e visible false'])demo('-e command '+c);wait(500)};
const start=ms=>{sh(`am force-stop ${P}`);sh(`am start -W -n ${P}/.MainActivity`);wait(ms)};
a('root');wait(1500);sh('settings put global sysui_demo_allowed 1');sh('cmd notification set_dnd off');sh('pm clear '+P);sh(`cmd locale set-app-locales ${P} --locales en`);
try{
 sh('wm size 1080x2400');sh('wm density 420');wait(1500);bar();
 start(6000);shot('oyunlar',540);tap(400,530,7000);shot('ayrinti',540);tap(85,2260);tap(1000,2260);shot('ayarlar',540);
 sh('cmd uimode night yes');wait(1500);bar();start(3000);shot('koyu',540);sh('cmd uimode night no');
 sh('wm size 2560x1600');sh('wm density 320');wait(2500);bar();start(3000);tap(400,480,5000);shot('tablet',1280);
}finally{sh('cmd uimode night no');sh('wm size reset');sh('wm density reset');demo('-e command exit')}
const u=f=>pathToFileURL(path.resolve(f)).href,tmp=fs.mkdtempSync(path.join(os.tmpdir(),'afis-')),F=path.join(__dirname,'cekirdek/assets');
fs.writeFileSync(path.join(tmp,'afis.html'),`<!DOCTYPE html><meta charset=utf-8><style>
@font-face{font-family:ad;src:url(${u(F+'/ad.ttf')})}@font-face{font-family:yazi;src:url(${u(F+'/yazi.ttf')})}
body{margin:0;width:1280px;height:640px;overflow:hidden;position:relative;background:radial-gradient(760px 560px at 76% 45%,#2b1509 0,#1a100a 55%,#111214 100%);color:#f4f2ef}
.l{position:absolute;left:80px;top:0;height:640px;width:570px;display:flex;flex-direction:column;justify-content:center}.l img{width:132px}
h1{font:700 66px/1.05 ad;letter-spacing:0;margin:46px 0 26px;white-space:nowrap}p{font:27px/1.4 yazi;color:#b9b4ae;margin:0}
.p{position:absolute;width:264px;border:9px solid #2b2b2e;border-radius:42px;overflow:hidden;box-shadow:0 24px 60px #0009}.p img{width:100%;display:block}</style>
<div class=l><img src="${u(path.join(repo,'branding/renstek-apps.svg'))}"><h1>Renstek Apps</h1><p>All Renstek games and apps<br>in one place, on Android.</p></div>
<div class=p style="left:690px;top:20px"><img src="${u(docs+'/ayrinti.png')}"></div><div class=p style="left:966px;top:44px"><img src="${u(docs+'/koyu.png')}"></div>`);
const chrome=['C:/Program Files/Google/Chrome/Application/chrome.exe','C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe'].find(f=>fs.existsSync(f));
x(chrome,['--headless=new','--disable-gpu','--user-data-dir='+path.join(tmp,'p'),'--allow-file-access-from-files','--hide-scrollbars','--force-device-scale-factor=1.5','--window-size=1280,640','--screenshot='+path.join(docs,'afis.png'),u(path.join(tmp,'afis.html'))],{stdio:'ignore',timeout:60000});
