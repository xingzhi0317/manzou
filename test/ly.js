const L=require('../assets/lyric.js'),A=require('assert');
let x=L.parse('[ti:a]\n[offset:500]\n[00:10.50]第一句\n[00:10.50]line one\n[00:20.00][00:40.00]副歌\n[00:30.123] <00:30.1>字\n[01:00]');console.log(JSON.stringify(x));A.equal(x.length,4);A.equal(L.at(x,5),-1);A.equal(L.at(x,25),1);
const r=L.rank([{d:301,y:'[00:01]我們說',src:'net'},{d:302,y:'[00:01]我们说',src:'net'},{d:400,y:'[00:01]x',src:'net'}],302);A.equal(r.length,2);A.equal(r[0].d,302);console.log('lyric ok');
const P=t=>L.parse(t);
A.equal(L.start(P('[00:00]歌 - 人\n[00:03]作词：某\n[00:12]哦\n[00:27.4]一\n[00:31]二\n[00:35]三'),240,240),27);
const H=P('[00:20]主歌第一\n[00:24]主歌第二\n[00:50]副歌第一句\n[00:54]副歌第二句\n[01:20]主歌第三\n[01:50]副歌第一句\n[01:54]副歌第二句');
A.equal(L.start(H,240,240),20);A.equal(L.start(H,240,240,0,1),50);A.equal(L.start(H,250,240,0,1),60);A.equal(L.start([],240,240),-1);A.equal(L.start(P('[00:01]马上唱\n[00:04]二'),240,240),0);console.log('start ok');
