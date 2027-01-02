// Dil dosyalarını denetler: node kaynak/diller.js <oyun> [yaz]. derle.js de çağırır; "yaz" Text.LANGS işaretlerini fontlara göre günceller
const fs=require('fs'),path=require('path'),root=__dirname,T=path.join(root,'cekirdek/src/renstek/core/Text.java');
const RTL=1,SYSTEM=2,TALL=4;
const chars=f=>{const b=fs.readFileSync(path.join(root,'cekirdek/assets',f)),s=new Set;for(let i=0,k=b.readUInt16BE(4);i<k;i++){const o=12+i*16;if(b.toString('latin1',o,o+4)!='cmap')continue;const c=b.readUInt32BE(o+8);
 for(let j=0;j<b.readUInt16BE(c+2);j++){const t=c+b.readUInt32BE(c+4+j*8+4);if(b.readUInt16BE(t)!=4)continue;const n=b.readUInt16BE(t+6);for(let q=0;q<n;q+=2){const e=b.readUInt16BE(t+14+q),a=b.readUInt16BE(t+16+n+q);for(let x=a;x<=e&&x<0xFFFF;x++)s.add(x)}}}return s};
const SCRIPT={el:'Greek',hy:'Armenian',ka:'Georgian',he:'Hebrew',ar:'Arabic',fa:'Arabic',ur:'Arabic',hi:'Devanagari',mr:'Devanagari',ne:'Devanagari',bn:'Bengali',pa:'Gurmukhi',gu:'Gujarati',or:'Oriya',ta:'Tamil',te:'Telugu',kn:'Kannada',ml:'Malayalam',si:'Sinhala',th:'Thai',lo:'Lao',km:'Khmer',my:'Myanmar',am:'Ethiopic',ja:'Han Hiragana Katakana',ko:'Hangul','zh-Hans':'Han','zh-Hant':'Han'};
for(const c of'be bg kk ky mk mn ru sr tg uk'.split(' '))SCRIPT[c]='Cyrillic';
const tall='hi mr ne bn pa gu or ta te kn ml si th lo km my'.split(' ');
// Her dilde aynı kalan, yalnızca İngilizce dosyada duran metinler
const SAME=/^(kind[12347]|sub[05]|dark1|coins|var[1-5])$/;
module.exports=(game,write)=>{
 const dir=path.join(root,game,'assets'),read=c=>new Map(fs.readFileSync(path.join(dir,c+'.txt'),'utf8').split('\n').filter(Boolean).map(l=>{const e=l.indexOf('=');return[l.slice(0,e),l.slice(e+1)]}));
 let src=fs.readFileSync(T,'utf8');const langs=[...src.matchAll(/^ {12}\{"([\w-]+)", "([^"]+)", "(\d)"\},?$/gm)].map(m=>m.slice(1)),en=read('en'),font=['yazi.ttf','yazi-kalin.ttf'].map(chars),title=chars('ad.ttf'),bad=[];
 const hole=s=>[...new Set(s.match(/\{\d\}/g)||[])].sort().join('');
 const files=fs.readdirSync(dir).filter(f=>f.endsWith('.txt')).map(f=>f.slice(0,-4));for(const f of files)if(!langs.some(l=>l[0]==f))bad.push(f+' Text.LANGS içinde yok');
 for(const[c,name,old]of langs){const m=read(c),allow=new RegExp(`^(\\p{Script=Latin}|\\p{Script=Common}|\\p{Script=Inherited}${(SCRIPT[c]||'').split(' ').filter(Boolean).map(s=>`|\\p{Script=${s}}`).join('')})$`,'u');
  for(const[k,v]of en){if(!m.has(k)){if(!SAME.test(k))bad.push(`${c}.${k} yok`);continue}if(hole(m.get(k))!=hole(v))bad.push(`${c}.${k} yer tutucu: ${m.get(k)}`);if((m.get(k).match(/\\n/g)||[]).length!=(v.match(/\\n/g)||[]).length)bad.push(`${c}.${k} satır sonu`)}
  for(const k of m.keys())if(!en.has(k))bad.push(`${c}.${k} fazla`);
  // Latin harfli oyun adı Space Grotesk ile yazılır (Ui.named)
  const own=[...(m.get('name')||'')];if(own.every(x=>x<'\u0250'||x>='\u1e00'&&x<='\u1eff'||x=='\u2018'))for(const x of own)if(!title.has(x.codePointAt(0)))bad.push(`${c}.name ad.ttf içinde ${x} yok`);
  const all=name+[...m.values()].join('').replace(/\\n/g,'');for(const x of new Set(all))if(!allow.test(x)||x=='\ufffd')bad.push(`${c} yabancı harf ${x} U+${x.codePointAt(0).toString(16)}`);
  const f=(/^(ar|fa|he|ur)$/.test(c)?RTL:0)|([...all].some(x=>!/[\u200b-\u200f]/.test(x)&&font.some(s=>!s.has(x.codePointAt(0))))?SYSTEM:0)|(tall.includes(c)?TALL:0);
  if(f!=old){if(write)src=src.replace(`{"${c}", "${name}", "${old}"}`,`{"${c}", "${name}", "${f}"}`);else bad.push(`${c} işareti ${old}, olması gereken ${f}`)}}
 if(write)fs.writeFileSync(T,src);if(bad.length)throw 'Dil dosyaları:\n'+bad.slice(0,60).join('\n');console.log(langs.length+' dil denetimi temiz')};
if(require.main===module)try{module.exports(process.argv[2],process.argv[3]=='yaz')}catch(e){console.error(e);process.exit(1)}
