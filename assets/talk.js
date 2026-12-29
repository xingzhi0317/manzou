// 听懂一句话：先在手机里直接处理简单的，复杂的交给 AI
(function(root){
var C=root.Core||(typeof require!=='undefined'?require('./core.js'):null);
var SYN={民谣:/民谣|吉他|木吉他/,摇滚:/摇滚|乐队|燃|嗨|带劲|提神/,公路:/公路|开车|骑车|骑行|徒步|爬山|走路|在路上|旅行/,流行:/流行|热门|大众/,粤语:/粤语|广东话|港乐|香港/,英文:/英文|英语|欧美|外国/,纯音乐:/纯音乐|没有?人声|不要人声|轻音乐|钢琴|安静|睡觉|助眠|放松/,电子:/电子|电音|舞曲|蹦迪/,说唱:/说唱|rap|嘻哈|hip ?hop/i,国风:/国风|古风|中国风/,民族:/民族|草原|蒙古|西藏|藏/,日语:/日语|日文|日本|二次元|动漫/};
var NEG=/不要|别放|别再放|不想听|不喜欢|不爱听|少放|少来|去掉|删掉|听腻|太吵|讨厌/;
function local(txt,st,cat){
 txt=String(txt||'').trim();if(!txt)return null;
 var out={on:null,off:[],block:[],follow:[],songs:[],now:false,say:''};
 var artists=[],seen={};cat.concat(st.custom).forEach(function(x){if(!seen[x.a]){seen[x.a]=1;artists.push(x.a);}});artists.sort(function(a,b){return b.length-a.length;});
 var parts=txt.split(/[，,。；;！!？?]|但是|不过|然后/).filter(function(p){return p.trim();}),add=[],hit=false;
 parts.forEach(function(p){
  var neg=NEG.test(p),low=p.toLowerCase();
  artists.forEach(function(a){if(low.indexOf(a.toLowerCase())<0)return;hit=true;
   var s=cat.filter(function(x){return x.a===a&&low.indexOf(x.s.toLowerCase())>=0;})[0];
   if(neg)out.block.push(a);else if(s){out.songs.push({a:a,s:s.s,g:s.g});out.now=true;}else out.follow.push(a);low=low.split(a.toLowerCase()).join(' ');});
  if(!neg)cat.forEach(function(x){if(x.s.length>=3&&low.indexOf(x.s.toLowerCase())>=0&&!out.songs.some(function(y){return C.key(y)===C.key(x);})&&out.songs.length<3){out.songs.push({a:x.a,s:x.s,g:x.g});out.now=true;hit=true;low=low.replace(x.s.toLowerCase(),' ');}});
  for(var t in SYN)if(SYN[t].test(low)){hit=true;if(neg&&!(t==='纯音乐'&&/人声|太吵/.test(p)))out.off.push(t);else add.push(t);}
  if(/太吵/.test(p)){hit=true;out.off.push('摇滚','电子','说唱');add.push('民谣','纯音乐');}
  if(/中文|国语|华语/.test(p)){hit=true;if(neg)add.push('英文');else add.push('民谣','流行','国风');}
  if(/随便|什么都|都行|恢复/.test(p)&&!neg){hit=true;out.on=[];}});
 if(!hit)return null;
 var uniq=function(a){return a.filter(function(x,i){return a.indexOf(x)===i;});};add=uniq(add);out.off=uniq(out.off);
 if(add.length)out.on=add.filter(function(t){return out.off.indexOf(t)<0||/太吵/.test(txt)&&(t==='民谣'||t==='纯音乐');});
 var s=[];if(out.songs.length)s.push('马上放《'+out.songs[0].s+'》');if(out.on)s.push(out.on.length?'换成'+out.on.join('、'):'什么都放');if(out.off.length)s.push('不放'+out.off.join('、'));if(out.block.length)s.push('以后不放'+out.block.join('、'));if(out.follow.length)s.push('多放'+out.follow.join('、'));
 out.say=s.join('，')+'。';return out;}
var SYS='你是一个私人音乐电台的选歌人。用户会用口语说想听什么，可能有语音识别错字，按意思理解。你要给出真实存在、能在B站搜到的知名歌曲，歌名和歌手必须准确，拿不准的不要写。不要重复最近放过的，同一歌手最多两首，风格要贴合用户说的，也参考他喜欢和跳过的歌。\n只输出一个JSON对象，不要任何别的文字：{"say":"一句简短中文回复，不超过30字","mood":"给这组歌起的短名字，不超过8字","songs":[{"a":"歌手","s":"歌名"}],"block":["以后不想听的歌手"],"unblock":[],"follow":["以后想多听的歌手"],"now":true}\nsongs给20首；用户只是点名要听某首时，把那首放第一个。now表示要不要立刻切歌：用户嫌弃当前的歌或要换口味时为true，只说以后怎样时为false。block和follow只在用户明确说了才填。';
function ask(txt,st,cur,more){
 var f=function(a,n){return a.slice(-n).map(function(h){return h.a+'-'+h.s;}).join('；')||'无';};
 return (more?'继续按这个口味再给20首，不要重复：'+(st.mood&&st.mood.req||''):'用户说：'+txt)+'\n\n正在放：'+(cur?cur:'无')+'\n已选风格：'+(st.on.join('、')||'不限')+'\n喜欢的：'+(st.likes.slice(0,25).map(function(l){return l.a+'-'+l.s;}).join('；')||'无')+'\n最近跳过的：'+f(st.skips||[],15)+'\n最近放过的：'+f(st.hist,40)+'\n不听的歌手：'+(st.block.join('、')||'无');}
function parse(s){
 s=String(s||'');var i=s.indexOf('{'),j=s.lastIndexOf('}');if(i<0||j<i)return null;var o;try{o=JSON.parse(s.slice(i,j+1));}catch(e){return null;}
 var str=function(x,n){return typeof x==='string'?x.trim().slice(0,n):'';},arr=function(a){return Array.isArray(a)?a.map(function(x){return str(x,40);}).filter(Boolean).slice(0,20):[];},seen={};
 return{say:str(o.say,80),mood:str(o.mood,12),now:o.now!==false,block:arr(o.block),unblock:arr(o.unblock),follow:arr(o.follow),
  songs:(Array.isArray(o.songs)?o.songs:[]).map(function(x){return x&&{a:str(x.a,40),s:str(x.s,60),g:[]};}).filter(function(x){if(!x||!x.a||!x.s)return false;var k=C.key(x);if(seen[k])return false;seen[k]=1;return true;}).slice(0,30)};}
root.Talk={local:local,SYS:SYS,ask:ask,parse:parse};if(typeof module!=='undefined')module.exports=root.Talk;
})(typeof window!=='undefined'?window:globalThis);
