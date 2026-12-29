package com.xz.manzou;
/** 从 mp3 / flac 文件里读出内嵌的滚动歌词。 */
public class Tags{
  static int u(byte[] b,int i){return b[i]&255;}
  static int be(byte[] b,int i){return u(b,i)<<24|u(b,i+1)<<16|u(b,i+2)<<8|u(b,i+3);}
  static int le(byte[] b,int i){return u(b,i+3)<<24|u(b,i+2)<<16|u(b,i+1)<<8|u(b,i);}
  static int ss(byte[] b,int i){return u(b,i)<<21|u(b,i+1)<<14|u(b,i+2)<<7|u(b,i+3);}
  static boolean timed(String s){return s!=null&&java.util.regex.Pattern.compile("\\[\\d{1,3}:\\d{2}").matcher(s).find();}
  static String text(byte[] b){ // 先按 UTF-8，不合法再按国标
    int o=b.length>2&&u(b,0)==0xEF&&u(b,1)==0xBB?3:0;
    try{if(b.length>1&&(u(b,0)==0xFF&&u(b,1)==0xFE||u(b,0)==0xFE&&u(b,1)==0xFF))return new String(b,"UTF-16");
      return java.nio.charset.Charset.forName("UTF-8").newDecoder().decode(java.nio.ByteBuffer.wrap(b,o,b.length-o)).toString();}
    catch(java.nio.charset.CharacterCodingException e){try{return new String(b,"GB18030");}catch(Exception x){return "";}}catch(Exception e){return "";}}
  static String lyric(byte[] b){try{
    int n=b.length;
    if(n>10&&b[0]=='I'&&b[1]=='D'&&b[2]=='3'){int ver=u(b,3),end=Math.min(n,10+ss(b,6)),p=10;if(ver<3)return null;if((u(b,5)&64)!=0)p+=ver==4?ss(b,10):be(b,10)+4;
      while(p+10<end&&b[p]!=0){String id=new String(b,p,4,"ISO-8859-1");int z=ver==4?ss(b,p+4):be(b,p+4);p+=10;if(z<=0||p+z>end)break;
        if(id.equals("USLT")&&z>5){int e=u(b,p),q=p+4,stop=p+z;boolean wide=e==1||e==2;
          if(wide){while(q+1<stop&&!(b[q]==0&&b[q+1]==0))q+=2;q+=2;}else{while(q<stop&&b[q]!=0)q++;q++;}
          if(q<stop){byte[] r=java.util.Arrays.copyOfRange(b,q,stop);String s=e==1?new String(r,"UTF-16"):e==2?new String(r,"UTF-16BE"):text(r);if(timed(s))return s;}}
        p+=z;}}
    else if(n>4&&b[0]=='f'&&b[1]=='L'&&b[2]=='a'&&b[3]=='C'){int p=4;boolean last=false;
      while(!last&&p+4<n){last=(u(b,p)&128)!=0;int t=u(b,p)&127,z=be(b,p)&0xFFFFFF;p+=4;if(p+z>n)break;
        if(t==4){int q=p+4+le(b,p),c=le(b,q);q+=4;for(int i=0;i<c&&q+4<=p+z;i++){int k=le(b,q);q+=4;if(k<0||q+k>p+z)break;String s=new String(b,q,k,"UTF-8");q+=k;int x=s.indexOf('=');if(x>0&&s.substring(0,x).toUpperCase().contains("LYRICS")&&timed(s))return s.substring(x+1);}}
        p+=z;}}
  }catch(Exception e){}return null;}
}
