// 推荐与挑视频的逻辑，不碰界面，方便测试
(function(root){
var BAD=/教学|教程|翻唱|cover|伴奏|吉他谱|reaction|反应|非洲鼓|手鼓|架子鼓|remix|dj|尤克里里|ukulele|指弹|口琴|古筝|笛子|二胡|片段|串烧|合集|盘点|倍速|慢速|加速|舞蹈|跳舞|编舞|曲谱|谱面|解说|解析|讲解|铃声|ai唱|ai翻|ai cover|鬼畜|卡拉ok|ktv|练习|弹唱|试听|搞笑|钢琴版|八音盒|1小时|一小时|循环|空耳|改编|车载|音响/i;
function norm(s){return String(s||'').toLowerCase().replace(/[\s'’‘"“”《》【】\[\]()（）,，.。!！?？:：·\-—_&]/g,'');}
function key(x){return norm(x.a)+'|'+norm(x.s);}
function num(s){var m=/^([\d.]+)([万亿]?)$/.exec(String(s||'').trim());return m?parseFloat(m[1])*(m[2]==='万'?1e4:m[2]==='亿'?1e8:1):0;}
function sec(s){var p=String(s||'').split(':').map(Number);return p.some(isNaN)?0:p.reduce(function(a,b){return a*60+b;},0);}
function fresh(){return{v:1,tags:{},artists:{},on:[],custom:[],follow:[],block:[],hist:[],likes:[],seenBv:[],miss:{},ready:false};}
function bump(st,x,up,dn){function f(o,k){var r=o[k]||(o[k]=[0,0]);r[0]=Math.min(60,r[0]+up);r[1]=Math.min(60,r[1]+dn);}
 (x.g||[]).forEach(function(t){f(st.tags,t);});f(st.artists,x.a);}
function mean(r,a,b){r=r||[0,0];return(r[0]+a)/(r[0]+r[1]+a+b);}
function pool(st,cat){
 var on=st.on,loc=st.local||[],all=st.only?loc:loc.concat(st.custom,cat),seen={},out=[];
 all.forEach(function(x){var k=key(x);if(seen[k])return;seen[k]=1;
  if(st.block.indexOf(x.a)>=0)return;
  if(!x.u&&on.length&&!x.g.some(function(t){return on.indexOf(t)>=0;}))return;
  if((st.miss[k]||0)>=2)return;out.push(x);});
 return out;}
// 先放没放过的；全放过一轮，才轮到最久没放的
function pick(st,cat,rnd,skipKeys,ahead){
 rnd=rnd||Math.random;skipKeys=skipKeys||[];ahead=ahead||[];
 var follow=st.follow.filter(function(a){return st.block.indexOf(a)<0;});
 var recentA=st.hist.slice(-6).map(function(h){return h.a;}).concat(ahead.map(function(x){return x.a;}));var ak=ahead.map(key);
 var fa=follow.filter(function(a){return recentA.indexOf(a)<0;});
 if(fa.length&&!st.only&&rnd()<0.25&&skipKeys.length===0){return{a:fa[Math.floor(rnd()*fa.length)],s:'',g:[],x:1};}
 var last={};st.hist.forEach(function(h,i){last[h.k]=i;});
 var p=pool(st,cat).filter(function(x){return skipKeys.indexOf(key(x))<0&&ak.indexOf(key(x))<0;});
 if(!p.length)return null;
 var un=p.filter(function(x){return last[key(x)]===undefined;});
 if(!un.length){p.sort(function(x,y){return last[key(x)]-last[key(y)];});un=p.slice(0,Math.max(1,Math.ceil(p.length/2)));}
 var sp=un.filter(function(x){return recentA.indexOf(x.a)<0;});if(sp.length)un=sp;
 var w=un.map(function(x){
  var t=x.g.length?x.g.reduce(function(s,g){return s+mean(st.tags[g],2,2);},0)/x.g.length:0.6;
  var m=t*0.5+mean(st.artists[x.a],1.5,1.5)*0.5;
  return Math.pow(m,3)*(x.u?2.5:1);});
 var sum=w.reduce(function(a,b){return a+b;},0),r=rnd()*sum;
 for(var i=0;i<un.length;i++){r-=w[i];if(r<=0)return un[i];}
 return un[un.length-1];}
function query(x){return x.x?x.a+' 歌曲':x.a+' '+x.s;}
function choose(st,x,rs){
 var ns=norm(x.s),na=norm(x.a),best=null,bs=-1;
 var played=st.hist.filter(function(h){return h.a===x.a&&h.s;}).map(function(h){return norm(h.s);});
 (rs||[]).forEach(function(r){
  var t=norm(r.title),d=sec(r.dur);
  if(!/^BV[0-9A-Za-z]{10}$/.test(r.bv)||d<90||d>540)return;
  var hasA=t.indexOf(na)>=0,left=String(r.title).split(x.s||'\u0000').join(' ').split(x.a).join(' ');
  if(BAD.test(left))return;
  if(x.x){if(!hasA||st.seenBv.indexOf(r.bv)>=0)return;if(played.some(function(p){return p&&t.indexOf(p)>=0;}))return;}
  else if(t.indexOf(ns)<0)return;
  var sc=Math.log(1+num(r.play))/Math.LN10+(hasA?2.5:0)+(/无损|hi-?res|音质|原唱|flac/i.test(r.title)?0.8:0)-(/mv|m\/v|music video/i.test(r.title)?0.6:0)+(/歌词|lyric|字幕/i.test(r.title)?0.5:0)-(/live|现场|演唱会|音乐节/i.test(r.title)?0.7:0);
  if(sc>bs){bs=sc;best=r;}});
 return best;}
function parseLines(txt){
 return String(txt||'').split(/[\n;；]+/).map(function(l){return l.replace(/^\s*\d+\s*[.、)）]\s*/,'').replace(/[《》]/g,' ').trim();}).filter(Boolean).map(function(l){
  var m=/^(.+?)\s*[-—–|｜]+\s+(.+)$/.exec(l)||/^(.+?)\s+[-—–|｜]+\s*(.+)$/.exec(l)||/^([^\s\-—–]+)[-—–]([^\-—–]+)$/.exec(l);
  if(!m&&/[\u4e00-\u9fff]/.test(l))m=/^(\S+)\s+(.+)$/.exec(l);
  return m?{a:m[1].trim(),s:m[2].trim()}:{a:l,s:''};});}
root.Core={norm:norm,key:key,num:num,sec:sec,fresh:fresh,bump:bump,pick:pick,pool:pool,query:query,choose:choose,parseLines:parseLines};
if(typeof module!=='undefined')module.exports=root.Core;
})(typeof window!=='undefined'?window:globalThis);
