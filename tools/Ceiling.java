import de.legoshi.parkourcalc.core.route.model.*;
public class Ceiling {
  static BlockKind STONE = BlockKind.of("minecraft:stone",0,0.6F,new double[]{0,0,0,1,1,1});
  static String d(double v){return Long.toUnsignedString(Double.doubleToRawLongBits(v));}
  public static void main(String[] a){
    for(int c=1;c<=2;c++){
    FastWorld w=new FastWorld(-16,-3,-4,12,9,4);
    for(int x=-6;x<=-1;x++) w.set(x,0,0,STONE);
    for(int x=5;x<=6;x++) w.set(x,0,0,STONE);
    for(int x=-6;x<=-c;x++) w.set(x,3,0,STONE);
    for(int jumps=3;jumps<=9;jumps++){ double far=0; String keep="";
     for(int s=0;s<400;s++){
      Movement189 m=new Movement189(w); FastPlayer p=new FastPlayer();
      m.setPosition(p,-5.5+s*0.015625,1.0,0.5); p.motionY=-0.0784000015258789; p.onGround=true;
      String start=d(p.minX)+" "+d(p.minY)+" "+d(p.minZ)+" "+d(p.maxX)+" "+d(p.maxY)+" "+d(p.maxZ);
      int left=jumps; String keys=""; double from=(p.minX+p.maxX)/2;
      for(int t=0;t<80;t++){
        boolean jump=p.onGround&&left>0, air=!p.onGround;
        p.yaw=air?-45f:-90f; if(jump)left--;
        m.tick(p,1|64|(air?4:0)|(jump?16:0)); keys+=jump?"J":air?"A":"W";
        if(p.minY<0.9||(p.onGround&&left==0&&p.maxX<5)) break;
        if(p.onGround&&p.maxX>=5&&p.minX>0.7){ if(p.maxX>far){far=p.maxX; keep="from "+from+" ticks "+(t+1)+" "+keys+" start "+start+" z "+p.minZ;} break; }
      }
     }
     System.out.println("roof to -"+c+" jumps "+jumps+" maxX "+far+" "+keep);
    }}
  }
}
