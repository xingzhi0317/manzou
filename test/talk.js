const {CATALOG,TAGS}=require('../assets/songs.js');globalThis.Core=require('../assets/core.js');const T=require('../assets/talk.js'),st=Core.fresh();
for(const q of ['太吵了，来点安静的','多来点公路','换成英文歌','不要说唱','别放薛之谦了，多放许巍','我想听朴树的平凡之路','听腻了流行，来点粤语','什么都放','我今天有点难过'])console.log(q,'=>',(T.local(q,st,CATALOG)||{}).say);
console.log(T.parse('好的 ```json\n{"say":"好","mood":"夜路","songs":[{"a":"许巍","s":"故乡"},{"a":"许巍","s":"故乡"},{"a":1}],"now":true}\n```'),T.parse('oops'));console.log(T.ask('来点安静的',st,'许巍-故乡').length+T.SYS.length,'chars per request');
