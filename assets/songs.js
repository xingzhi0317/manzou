// 歌手|歌名,歌名|标签
var RAW = `朴树|平凡之路,那些花儿,生如夏花,白桦林,New Boy,在木星|民谣,公路
许巍|蓝莲花,曾经的你,故乡,旅行,完美生活,像风一样自由|摇滚,公路
赵雷|成都,少年锦时,理想,我们的时光,南方姑娘,画|民谣
宋冬野|董小姐,安和桥,斑马斑马,莉莉安|民谣
马頔|南山南,傲寒|民谣
陈鸿宇|理想三旬,途中|民谣,公路
李健|贝加尔湖畔,传奇,风吹麦浪,向往|民谣
陈粒|奇妙能力歌,小半,走马|民谣
好妹妹|一个人的北京,你飞到城市另一边|民谣
房东的猫|云烟成雨|民谣
程璧|我想和你虚度时光|民谣
老狼|同桌的你,恋恋风尘|民谣
痛仰乐队|公路之歌,西湖,再见杰克|摇滚,公路
逃跑计划|夜空中最亮的星,一万次悲伤|摇滚
万能青年旅店|杀死那个石家庄人,秦皇岛,揪心的玩笑与漫长的白日梦|摇滚
新裤子|你要跳舞吗,没有理想的人不伤心,生活因你而火热|摇滚
刺猬|火车驶向云外，梦安魂于九霄|摇滚
草东没有派对|山海,大风吹|摇滚
告五人|爱人错过,唯一,披星戴月的想你|摇滚,流行
Beyond|海阔天空,光辉岁月,真的爱你,喜欢你,不再犹豫|摇滚,粤语
崔健|一无所有,假行僧,花房姑娘|摇滚
黑豹乐队|无地自容,Don't Break My Heart|摇滚
汪峰|春天里,北京北京,存在|摇滚
五月天|倔强,突然好想你,知足,温柔,拥抱,干杯|摇滚,流行
苏打绿|小情歌,无与伦比的美丽,我好想你|流行
周杰伦|晴天,七里香,稻香,夜曲,一路向北,蒲公英的约定,安静,花海|流行
林俊杰|江南,修炼爱情,不为谁而作的歌,曹操|流行
陈奕迅|十年,好久不见,孤勇者,稳稳的幸福|流行
陈奕迅|富士山下,浮夸,单车,岁月如歌,红玫瑰|粤语
孙燕姿|遇见,天黑黑,开始懂了,绿光|流行
王菲|红豆,匆匆那年,人间,如愿|流行
张国荣|春夏秋冬,沉默是金,风继续吹,倩女幽魂|粤语
张学友|吻别,一路上有你,她来听我的演唱会|流行
李宗盛|山丘,鬼迷心窍,凡人歌|流行
罗大佑|童年,光阴的故事,恋曲1990|流行,民谣
毛不易|消愁,像我这样的人,平凡的一天|民谣,流行
薛之谦|演员,丑八怪,认真的雪|流行
邓紫棋|泡沫,光年之外,句号|流行
李荣浩|李白,年少有为,麻雀|流行
张震岳|再见,爱我别走,思念是一种病|流行,公路
陈绮贞|旅行的意义,鱼,太聪明|民谣,公路
张悬|宝贝,玫瑰色的你|民谣
郭顶|水星记,凄美地|流行
方大同|特别的人,爱爱爱|流行
陶喆|爱很简单,找自己,普通朋友|流行
刀郎|西海情歌,2002年的第一场雪|流行
凤凰传奇|最炫民族风,奢香夫人,海底|流行
Eason Chan|无条件|粤语
林忆莲|至少还有你|流行
谢安琪|囍帖街|粤语
卫兰|就算世界无童话|粤语
李克勤|红日,月半小夜曲|粤语
许冠杰|浪子心声,沧海一声笑|粤语
GAI|沧海一声笑,空城计|说唱
马思唯|黑马|说唱
法老|百变酒精,会魔法的老人|说唱
热狗MC HotDog|差不多先生,我爱台妹|说唱
顽童MJ116|辣台妹,幹大事|说唱
蛋堡|关于小熊,过程|说唱
John Denver|Take Me Home Country Roads,Leaving on a Jet Plane,Annie's Song|英文,公路
Eagles|Hotel California,Take It Easy,Desperado|英文,公路
Bob Dylan|Blowin' in the Wind,Knockin' on Heaven's Door,Like a Rolling Stone|英文,民谣
The Brothers Four|Five Hundred Miles,Green Fields|英文,民谣,公路
Simon & Garfunkel|The Sound of Silence,Scarborough Fair,The Boxer|英文,民谣
Coldplay|Yellow,Viva La Vida,Fix You,A Sky Full of Stars,The Scientist|英文,摇滚
Oasis|Wonderwall,Don't Look Back in Anger|英文,摇滚
The Beatles|Hey Jude,Let It Be,Yesterday,Here Comes the Sun|英文
Queen|Bohemian Rhapsody,Don't Stop Me Now|英文,摇滚
Guns N' Roses|Sweet Child O' Mine,Knockin' on Heaven's Door|英文,摇滚
Green Day|Boulevard of Broken Dreams,Wake Me Up When September Ends|英文,摇滚
Linkin Park|In the End,Numb,What I've Done|英文,摇滚
Imagine Dragons|Radioactive,Believer,Demons,Whatever It Takes|英文,摇滚
OneRepublic|Counting Stars,I Lived,Apologize|英文
Passenger|Let Her Go|英文,民谣
Eddie Vedder|Society,Hard Sun,Guaranteed|英文,民谣,公路
Tracy Chapman|Fast Car|英文,民谣,公路
Lana Del Rey|Ride,Summertime Sadness,Young and Beautiful|英文
Ed Sheeran|Photograph,Castle on the Hill,Perfect|英文
Adele|Someone Like You,Rolling in the Deep|英文
Avicii|Wake Me Up,The Nights,Waiting for Love,Hey Brother|英文,电子,公路
Alan Walker|Faded,Alone|英文,电子
M83|Midnight City,Wait|英文,电子
Daft Punk|Get Lucky,Instant Crush|英文,电子
The Chainsmokers|Closer,Something Just Like This|英文,电子
Eminem|Lose Yourself,Not Afraid|英文,说唱
久石让|Summer,天空之城,人生的旋转木马,One Summer's Day|纯音乐
坂本龙一|Merry Christmas Mr. Lawrence,Aqua|纯音乐
班得瑞|寂静之声,初雪|纯音乐
神秘园|Song from a Secret Garden,Nocturne|纯音乐
Hans Zimmer|Time,Cornfield Chase,Interstellar|纯音乐
Ludovico Einaudi|Una Mattina,Experience,Nuvole Bianche|纯音乐
Yiruma|River Flows in You,Kiss the Rain|纯音乐
喜多郎|丝绸之路|纯音乐
押尾光太郎|风之诗,黄昏|纯音乐
米津玄师|Lemon,打上花火,春雷|日语
RADWIMPS|なんでもないや,前前前世|日语,摇滚
Aimer|カタオモイ,Ref:rain|日语
宇多田光|First Love|日语
中岛美嘉|雪の華,曾经我也想过一了百了|日语
YOASOBI|夜に駆ける,アイドル|日语
周深|大鱼,达拉崩吧|国风
霍尊|卷珠帘|国风
银临|棠梨煎雪|国风
萨顶顶|万物生|国风
杭盖乐队|轮回,杭盖|民族,摇滚
九宝乐队|特斯河之赞|民族,摇滚
布仁巴雅尔|天边,吉祥三宝|民族
腾格尔|天堂|民族
降央卓玛|走天涯,西海情歌|民族
韩红|天路,青藏高原|民族`;
var CATALOG=[];
RAW.split('\n').forEach(function(l){var p=l.split('|');p[1].split(',').forEach(function(s){CATALOG.push({a:p[0],s:s,g:p[2].split(',')});});});
CATALOG=CATALOG.filter(function(x){return x.a!=='Eason Chan'&&!(x.a==='中岛美嘉'&&x.s.indexOf('曾经')===0)&&!(x.a==='坂本龙一'&&x.s==='Aqua'&&0);});
var TAGS=['民谣','摇滚','公路','流行','粤语','英文','纯音乐','电子','说唱','国风','民族','日语'];
if(typeof module!=='undefined')module.exports={CATALOG:CATALOG,TAGS:TAGS};
