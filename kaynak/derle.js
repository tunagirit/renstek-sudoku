// İki APK üretir: node kaynak/derle.js <oyun>. Gradle yok: aapt2 → javac → d8 → zipalign → apksigner
const fs=require('fs'),path=require('path'),os=require('os');
const game=process.argv[2],root=__dirname,g=path.join(root,game),out=path.join(root,'../dist/yeni',game);
const sdk=process.env.ANDROID_HOME||path.join(os.homedir(),'Android/Sdk'),jdk=process.env.JAVA_HOME||path.join(os.homedir(),'Android/jdk17');
const newest=d=>path.join(d,fs.readdirSync(d).sort((a,b)=>parseFloat(a.replace(/\D*/,''))-parseFloat(b.replace(/\D*/,''))).pop());
const bt=newest(path.join(sdk,'build-tools')),plat=newest(path.join(sdk,'platforms')),jar=path.join(plat,'android.jar'),java=path.join(jdk,'bin/java'),javac=path.join(jdk,'bin/javac');
const run=(c,a,o={})=>{const r=require('child_process').spawnSync(c,a,{maxBuffer:1e9,encoding:'utf8',...o});if(r.status!==0){console.error(path.basename(c)+' hata verdi\n'+(r.stderr||r.error)+r.stdout.slice(0,3000));process.exit(1)}return r.stdout};
const walk=(d,e)=>fs.readdirSync(d,{withFileTypes:true}).flatMap(f=>f.isDirectory()?walk(path.join(d,f.name),e):f.name.endsWith(e)?[path.join(d,f.name)]:[]);
const version=fs.readFileSync(path.join(g,'surum.txt'),'utf8').trim(),[a,b,c]=version.split('.').map(Number);
// Eski Rust sürümlerinin (0.2.2 → 2002) üstüne kurulabilsin diye bir milyondan başlar
const code=1e6+a*1e5+b*1e3+c;
if(!walk(path.join(g,'src'),'.java').some(f=>fs.readFileSync(f,'utf8').includes(`VERSION = "${version}"`)))throw 'App.VERSION ile surum.txt farklı';
try{require('./diller.js')(game)}catch(e){console.error(e);process.exit(1)}
fs.rmSync(out,{recursive:true,force:true});fs.mkdirSync(path.join(out,'gen'),{recursive:true});
// Simgenin altındaki ad telefonun diline göre değişir: assets/<kod>.txt içindeki "name" her dilin kaynağına yazılır
const PLACE={id:['in'],he:['iw'],nb:['nb','no'],fil:['fil','tl'],'pt-BR':['pt-rBR'],'zh-Hans':['zh'],'zh-Hant':['zh-rTW','zh-rHK','zh-rMO','b+zh+Hant']},rdir=path.join(out,'res');fs.cpSync(path.join(g,'res'),rdir,{recursive:true});
for(const f of fs.readdirSync(path.join(g,'assets'))){const m=/^([a-z]{2,3}(-\w+)?)\.txt$/.exec(f);if(!m)continue;const ad=/^name=(.+)$/m.exec(fs.readFileSync(path.join(g,'assets',f),'utf8'))[1].trim().replace(/&/g,'&amp;').replace(/'/g,"\\'");
 for(const q of PLACE[m[1]]||[m[1]]){const d=path.join(rdir,'values-'+q);fs.mkdirSync(d,{recursive:true});fs.writeFileSync(path.join(d,'ad.xml'),`<resources><string name="app_name">${ad}</string></resources>`)}}
const res=path.join(out,'res.zip');run(path.join(bt,'aapt2'),['compile','--dir',rdir,'-o',res]);
const KINDS=[['modern',21,37,null,code+5e6],['legacy',2,19,20,code]];
const link=([name,min,target,max,vc])=>{const m=path.join(out,name+'.xml'),apk=path.join(out,name+'.ham.apk');
 let x=fs.readFileSync(path.join(root,'AndroidManifest.xml'),'utf8').replace('@ID@','com.renstek.'+game);
 if(max)x=x.replace('<uses-sdk />',`<uses-sdk android:maxSdkVersion="${max}" />`);else x=x.replace('<uses-sdk />','');
 fs.writeFileSync(m,x);
 run(path.join(bt,'aapt2'),['link','-o',apk,'-I',jar,'--manifest',m,'-A',path.join(g,'assets'),'-A',path.join(root,'cekirdek/assets'),'--java',path.join(out,'gen'),'--min-sdk-version',''+min,'--target-sdk-version',''+target,'--version-name',version,'--version-code',''+vc,res]);return apk};
const raws=KINDS.map(link);
const src=[path.join(g,'src'),path.join(root,'cekirdek/src'),path.join(out,'gen')].flatMap(d=>walk(d,'.java')),cls=path.join(out,'sinif');
run(javac,['-nowarn','-Xlint:none','-source','8','-target','8','-encoding','UTF-8','-bootclasspath',jar,'-d',cls,...src]);
denetle();
const own=path.join(os.homedir(),'Renstek-imza'),pass=fs.readFileSync(path.join(own,'sifre.txt'),'utf8').trim();
KINDS.forEach(([name,min],i)=>{const d=path.join(out,name);fs.mkdirSync(d);
 run(java,['-cp',path.join(bt,'lib/d8.jar'),'com.android.tools.r8.D8','--release','--min-api',''+min,'--lib',jar,'--output',d,...walk(cls,'.class')]);
 run(path.join(jdk,'bin/jar'),['--update','--no-manifest','--file',raws[i],'-C',d,'.']);
 const al=path.join(out,name+'.hizali.apk'),apk=path.join(root,'../dist',`renstek-${game}-${version}${name==='legacy'?'-legacy':''}.apk`);
 run(path.join(bt,'zipalign'),['-f','4',raws[i],al]);
 // Eski sürümler yalnızca v1 imzasını ve SHA-1 özetini tanır; apksigner bunu en düşük sürüme bakarak seçer
 run(java,['-jar',path.join(bt,'lib/apksigner.jar'),'sign','--min-sdk-version',''+min,'--v1-signing-enabled','true','--v4-signing-enabled','false','--ks-pass','env:SIFRE','--ks-key-alias','renstek','--ks',path.join(own,'renstek-oyunlar.keystore'),'--out',apk,al],{env:{...process.env,SIFRE:pass}});
 console.log(path.basename(apk),Math.round(fs.statSync(apk).size/1024)+' KB');});

// Modern.java dışında Android 1.1'den (API 2) yeni hiçbir sınıf, yöntem ya da alan kullanılamaz
function denetle(){
 const api=new Map();let cur;
 for(const l of fs.readFileSync(path.join(plat,'data/api-versions.xml'),'utf8').split('\n')){
  let m=l.match(/<class name="([^"]+)"(?:.*? since="([\d.]+)")?/);if(m){cur={since:+(m[2]||1),up:[],mem:new Map()};api.set(m[1].replace(/\$/g,'$'),cur);continue}
  m=l.match(/<(extends|implements) name="([^"]+)"/);if(m){cur.up.push(m[2]);continue}
  m=l.match(/<(method|field) name="([^"]+)"(?:.*? since="([\d.]+)")?/);if(m)cur.mem.set(m[2].replace(/&lt;/g,'<').replace(/&gt;/g,'>').replace(/\).*/,')'),+(m[3]||0))}
 const find=(c,n)=>{const k=api.get(c);if(!k)return null;if(k.mem.has(n))return Math.max(k.mem.get(n),k.since);let best=null;for(const u of k.up){const r=find(u,n);if(r!=null&&(best==null||r<best))best=r}return best};
 const bad=new Set();
 for(const f of walk(cls,'.class')){if(/Modern(\$\d+)?\.class$/.test(f))continue;
  for(const l of run(path.join(jdk,'bin/javap'),['-c','-p','-cp',cls,f]).split('\n')){
   const m=l.match(/\/\/ (?:Interface)?(Method|Field) ([\w\/$]+)\.("?<?[\w$]+>?"?):(\([^)]*\))?/),k=l.match(/\/\/ class ([\w\/$]+)$/);
   if(k&&api.has(k[1])&&api.get(k[1]).since>2)bad.add(k[1]);
   if(!m||!api.has(m[2]))continue;const n=m[3].replace(/"/g,'')+(m[4]||''),s=find(m[2],n);
   if(s==null||s>2)bad.add(`${m[2]}.${n} (${s}) ${path.basename(f)}`)}}
 if(bad.size)throw 'Android 1.1 dışında kalanlar:\n'+[...bad].join('\n');console.log('Android 1.1 denetimi temiz');}
