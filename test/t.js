const {CATALOG,TAGS}=require('../assets/songs.js'),C=require('../assets/core.js'),A=require('assert');
console.log('songs',CATALOG.length);CATALOG.forEach(x=>x.g.forEach(g=>A(TAGS.includes(g),g)));
let st=C.fresh();st.on=['民谣','公路'];const n=C.pool(st,CATALOG).length;let seen=new Set();
for(let i=0;i<n;i++){let x=C.pick(st,CATALOG);A(!seen.has(C.key(x)),'repeat '+C.key(x));seen.add(C.key(x));st.hist.push({k:C.key(x),a:x.a,s:x.s});}
console.log('no repeat in full round of',n);A(C.pick(st,CATALOG));
// learning
st=C.fresh();for(let i=0;i<8;i++){C.bump(st,{a:'x',g:['摇滚']},3,0);C.bump(st,{a:'y',g:['流行']},0,2);}
let c={};for(let i=0;i<4000;i++){let x=C.pick(st,CATALOG);x.g.forEach(g=>c[g]=(c[g]||0)+1);}console.log('after liking rock/skipping pop',c);
let c0={};for(let i=0;i<4000;i++){let x=C.pick(C.fresh(),CATALOG);x.g.forEach(g=>c0[g]=(c0[g]||0)+1);}console.log('baseline',c0);
// real search results seen on bilibili
const rs=[['BV1wT7C6uEG9','【平凡之路注定不平凡！高考加油！】朴树《平凡之路》百万豪装录音棚大声听','79.6万','05:04'],['BV1fgS5YKEX5','《平凡之路》非洲鼓教学','268','03:44'],['BV1uG4y1r7dP','朴树《平凡之路》DJ Breakbeat Remix','3283','06:25'],['BV1uj411q7f8','【Hi-Res无损】朴树-平凡之路','83.4万','05:03'],['BV1yg411J73M','2.23秒炸裂！全站最燃吉他版《平凡之路》','20.8万','04:56'],['BV1bo4y1A7S9','【私藏馆】朴树《平凡之路》经典神作！','2714.7万','05:02']].map(r=>({bv:r[0],title:r[1],play:r[2],dur:r[3]}));
A.equal(C.choose(C.fresh(),{a:'朴树',s:'平凡之路',g:[]},rs).bv,'BV1bo4y1A7S9');
console.log(C.parseLines('1. 朴树 - 平凡之路\n许巍《蓝莲花》\nTaylor Swift - Love Story\n痛仰乐队\nTaylor Swift\n陈奕迅-十年\nGuns N\' Roses - Patience'));
let u=C.fresh();u.block=['朴树'];A(!C.pool(u,CATALOG).some(x=>x.a==='朴树'));console.log('ok');
