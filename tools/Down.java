import de.legoshi.parkourcalc.core.route.model.*;
public class Down {
  static BlockKind STONE = BlockKind.of("minecraft:stone",0,0.6F,new double[]{0,0,0,1,1,1});
  static String d(double v){return Long.toUnsignedString(Double.doubleToRawLongBits(v));}
  public static void main(String[] a){
    FastWorld w=new FastWorld(-16,-3,-4,12,8,4);
    for(int x=-10;x<=-1;x++) w.set(x,0,0,STONE);
    for(int x=5;x<=6;x++) w.set(x,-1,0,STONE);
    for(int walk=0;walk<3;walk++) for(int s=0;s<160;s++){
      Movement189 m=new Movement189(w); FastPlayer p=new FastPlayer();
      m.setPosition(p,-9.5+s*0.0625,1.0,0.5); p.motionY=-0.0784000015258789; p.onGround=true;
      String start=d(p.minX)+" "+d(p.minY)+" "+d(p.minZ)+" "+d(p.maxX)+" "+d(p.maxY)+" "+d(p.maxZ);
      int left=2; String keys=""; double from=p.minX+0.3, off=0;
      for(int t=0;t<60;t++){
        boolean jump=t>=walk&&p.onGround&&left>0, air=!p.onGround;
        p.yaw=air?-45f:-90f; if(jump){left--; off=p.minX;}
        m.tick(p,1|64|(air?4:0)|(jump?16:0)); keys+=jump?"J":air?"A":"W";
        if(p.minY<-0.1||(p.onGround&&left==0&&p.minY>0.5)) break;
        if(p.onGround&&p.minY==0&&p.maxX>=5){ System.out.println("walk "+walk+" from "+from+" last jump minX "+off+" ticks "+(t+1)+" maxX "+p.maxX+" z "+p.minZ+" "+keys+" start "+start); break; }
      }
    }
  }
}
