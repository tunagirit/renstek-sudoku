// Sayfa görüntülerini çeker: node yeni/sudoku/gorsel.js <emulator adı, ör. emulator-5556>
// Kural (tüm oyunlarda aynı): İngilizce, varsayılan görünüm, saat 10:00. ana-ekran, oyun, ozellik, koyu, tablet
const {execFileSync:x}=require('child_process'),fs=require('fs'),os=require('os'),path=require('path');
const adb=path.join(os.homedir(),'Android/Sdk/platform-tools/adb'),D='/data/data/com.renstek.sudoku',P='com.renstek.sudoku',dev=process.argv[2];
const a=(...c)=>x(adb,['-s',dev,...c],{maxBuffer:1e8,stdio:['ignore','pipe','ignore']}),sh=c=>a('shell',c),wait=ms=>Atomics.wait(new Int32Array(new SharedArrayBuffer(4)),0,0,ms);
const docs=path.join(__dirname,'sayfa/docs'),t=path.join(os.tmpdir(),'gorsel.txt');fs.mkdirSync(docs,{recursive:true});
const file=(s,to)=>{fs.writeFileSync(t,s);a('push',t,'/data/local/tmp/g.txt');sh(`mkdir -p $(dirname ${to}); cat /data/local/tmp/g.txt > ${to}; chown -R $(stat -c %u:%g ${D}) $(dirname ${to}); restorecon -R ${D}`)};
const open=(kind,level,left,prefs)=>{sh('am force-stop '+P);
 file(`<?xml version='1.0' encoding='utf-8' standalone='yes' ?><map><int name="coins" value="450" />${prefs}</map>`,D+'/shared_prefs/sudoku.xml');
 file(x(path.join(os.homedir(),'Android/jdk17/bin/java'),['-cp',path.join(__dirname,'../../dist/yeni/test'),'com.renstek.sudoku.Kayit',''+kind,''+level,''+left],{encoding:'utf8'}),D+'/files/oyun.txt');
 sh(`am start -W -n ${P}/.MainActivity`);wait(1200)};
const tap=(px,py)=>{sh(`input tap ${px} ${py}`);wait(900)};
const shot=(n,w)=>{const f=path.join(os.tmpdir(),n+'.png');fs.writeFileSync(f,a('exec-out','screencap','-p'));x('ffmpeg',['-v','error','-y','-i',f,'-vf',`scale=${w}:-1:flags=lanczos`,path.join(docs,n+'.png')])};
const demo=c=>sh('am broadcast -a com.android.systemui.demo '+c);
a('root');wait(1500);sh('settings put global sysui_demo_allowed 1');sh('cmd locale set-app-locales '+P+' --locales en');
const bar=()=>{for(const c of ['-e command enter','-e command clock -e hhmm 1000','-e command battery -e level 100 -e plugged false','-e command network -e wifi show -e level 4 -e fully true','-e command network -e mobile hide','-e command notifications -e visible false'])demo(c);wait(500)};
try{
 bar();open(0,1,26,'');shot('ana-ekran',540);tap(540,1928);tap(540,1000);shot('oyun',540);
 open(1,2,38,'');tap(540,1928);tap(813,2266);shot('ozellik',540);
 open(0,1,26,'<int name="mode" value="2" />');tap(540,1928);tap(540,1000);shot('koyu',540);
 sh('wm size 2560x1600');sh('wm density 320');wait(2500);bar();open(0,1,26,'');tap(1920,742);tap(660,820);shot('tablet',1280);
}finally{sh('wm size reset');sh('wm density reset');demo('-e command exit')}
