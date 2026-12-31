// Google Fonts'tan TTF indirir: node kaynak/fontlar.js. "text" verilen dosyada yalnızca o harfler bulunur.
const fs=require('fs'),out=__dirname+'/cekirdek/assets/',N='0123456789',L='ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 !.-';
const F=[['yazi','Manrope:wght@500'],['yazi-kalin','Manrope:wght@700'],['ad','Space Grotesk:wght@700',L],
['r1','Manrope:wght@800',N],['r2','DM Serif Display',N],['r3','Special Elite',N],['r4','Space Grotesk:wght@500',N],['r5','Orbitron:wght@600',N],['r6','Caveat:wght@700',N],['r7','Fredoka:wght@500',N],['r8','Press Start 2P',N],['r9','Poiret One',N],['r10','Bangers',N],['r11','Black Ops One',N]];
(async()=>{let sum=0;await Promise.all(F.map(async([n,f,t])=>{
 const css=await(await fetch('https://fonts.googleapis.com/css2?family='+encodeURIComponent(f).replace(/%20/g,'+').replace(/%3A/g,':').replace(/%40/g,'@')+(t?'&text='+encodeURIComponent(t):''),{headers:{'User-Agent':'curl/8'}})).text();
 const u=[...css.matchAll(/url\((https:\/\/fonts\.gstatic\.com\/[^)]+)\) format\('truetype'\)/g)];if(u.length!==1)throw n+' beklenmeyen yanıt: '+css.slice(0,300);
 const b=Buffer.from(await(await fetch(u[0][1])).arrayBuffer());if(b.readUInt32BE(0)!==0x10000)throw n+' TTF değil';
 // Hangi harfler var: cmap biçim 4
 const T={};for(let i=0,k=b.readUInt16BE(4);i<k;i++){const o=12+i*16;T[b.toString('latin1',o,o+4)]=b.readUInt32BE(o+8)}
 const c=T['cmap'];let has=()=>false;for(let i=0;i<b.readUInt16BE(c+2);i++){const s=c+b.readUInt32BE(c+4+i*8+4);if(b.readUInt16BE(s)===4){const n2=b.readUInt16BE(s+6);has=ch=>{for(let k=0;k<n2;k+=2){const e=b.readUInt16BE(s+14+k),st=b.readUInt16BE(s+16+n2+k);if(ch<=e)return ch>=st&&ch!==0xFFFF}return false}}}
 const say=x=>[...x].filter(q=>!has(q.codePointAt(0))).join('');
 fs.writeFileSync(out+n+'.ttf',b);sum+=b.length;console.log(n.padEnd(11),f.padEnd(26),b.length,'eksik:',say(t||'ğüşıöçĞİŞŁżőřÆßñЖщїәқΩώạểđ—“”')||'yok')}));console.log('toplam',Math.round(sum/1024)+' KB')})().catch(e=>{console.error(e);process.exit(1)});
