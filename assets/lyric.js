// 解析和挑选滚动歌词
(function(root){
function parse(txt){
 var out=[],off=0,m=/\[offset:\s*([+-]?\d+)\]/i.exec(txt||'');if(m)off=parseInt(m[1],10)/1000;
 String(txt||'').split(/\r?\n/).forEach(function(l){var re=/\[(\d{1,3}):(\d{1,2})(?:[.:](\d{1,3}))?\]/g,t=[],k,end=0;
  while((k=re.exec(l))){t.push(+k[1]*60+ +k[2]+(k[3]?+('0.'+k[3]):0)-off);end=re.lastIndex;}
  if(!t.length)return;var s=l.slice(end).replace(/<\d+:\d+(?:\.\d+)?>/g,'').trim();t.forEach(function(x){out.push({t:Math.max(0,x),s:s});});});
 out.sort(function(a,b){return a.t-b.t;});
 var r=[];out.forEach(function(o){var p=r[r.length-1];if(p&&Math.abs(p.t-o.t)<0.05){if(o.s&&o.s!==p.s)p.s=p.s?p.s+'\n'+o.s:o.s;}else r.push({t:o.t,s:o.s});});
 return r.filter(function(o){return o.s;});}
var TR=/[們這來說過還會裡嗎麼為個時愛聽夢無與對樣從開關見遠]/g;
function rank(list,d){ // 时长越接近越好；同样接近时简体优先
 return (list||[]).filter(function(c){return c&&c.y;}).map(function(c,i){var df=c.src==='net'&&d&&c.d?Math.abs(c.d-d):0;return{c:c,df:df,k:(c.src==='net'?1000:0)+Math.round(df)*10+Math.min(9,(c.y.match(TR)||[]).length/3)+i*0.01};})
  .filter(function(o){return o.df<=20;}).sort(function(a,b){return a.k-b.k;}).map(function(o){return o.c;}).filter(function(c,i,a){return a.findIndex(function(x){return x.y===c.y;})===i;});}
function at(lines,t){var lo=0,hi=lines.length-1,r=-1;while(lo<=hi){var m=(lo+hi)>>1;if(lines[m].t<=t){r=m;lo=m+1;}else hi=m-1;}return r;}
// 第一句真正开唱的时间，跳过“作词：某某”和“歌名 - 歌手”这类
function real(lines){return lines.filter(function(o,i){var x=o.s;return !(/[:：]/.test(x)||(i<3&&/\s[-–—]\s/.test(x))||/^[\s♪♫.…·]*$/.test(x)||/版权|未经.*许可|制作人|出品/.test(x));});}
// 开唱：后面 8 秒内有下一句才算，免得停在开头哼的一声上
function first(lines){var r=real(lines);for(var i=0;i<r.length-1;i++)if(r[i+1].t-r[i].t<8)return r[i].t;return r.length?r[0].t:0;}
// 副歌：第一段后面还会再唱一遍的词，连着两句都重复才算
function hook(lines){var r=real(lines),m={};function k(o){return o.s.toLowerCase().replace(/[\s,，.。!！?？'’~～]/g,'');}
 r.forEach(function(o){var x=k(o);(m[x]=m[x]||[]).push(o.t);});
 function re(o){var x=k(o);return x.length>=4&&m[x][m[x].length-1]-o.t>20;}
 for(var i=0;i<r.length-1;i++)if(re(r[i])&&re(r[i+1])&&r[i].t>=first(lines))return r[i].t;return first(lines);}
// 视频比歌长几秒，多半是片头，往后挪
function start(lines,d,ld,off,chorus){if(!real(lines).length)return -1;var s=d&&ld&&d-ld>2?Math.min(15,d-ld):0,lim=d?d*0.6:150,h=hook(lines)+s+(off||0),f=first(lines)+s+(off||0);
 var t=chorus&&h<lim?h:f;return t<lim?Math.max(0,t<2?0:Math.floor(t)):-1;}
root.Lyric={first:first,hook:hook,start:start,parse:parse,rank:rank,at:at};if(typeof module!=='undefined')module.exports=root.Lyric;
})(typeof window!=='undefined'?window:globalThis);
