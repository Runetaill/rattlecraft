import de.legoshi.parkourcalc.core.route.model.*;
public class Four {
  static BlockKind STONE = BlockKind.of("minecraft:stone",0,0.6F,new double[]{0,0,0,1,1,1});
  static String d(double v){return Long.toUnsignedString(Double.doubleToRawLongBits(v));}
  public static void main(String[] a){
    FastWorld w=new FastWorld(-12,-3,-4,12,8,4);
    for(int x=-6;x<=-1;x++) w.set(x,0,0,STONE);
    for(int x=4;x<=5;x++) w.set(x,0,0,STONE);
    for(int run=1;run<25;run++) for(int s=0;s<40;s++){
      Movement189 m=new Movement189(w); FastPlayer p=new FastPlayer();
      m.setPosition(p,-5.5+s*0.125,1.0,0.5); p.motionY=-0.0784000015258789; p.onGround=true;
      String start=d(p.minX)+" "+d(p.minY)+" "+d(p.minZ)+" "+d(p.maxX)+" "+d(p.maxY)+" "+d(p.maxZ);
      double from=p.minX;
      for(int t=0;t<run+12;t++){
        p.yaw=-90f; m.tick(p,1|64|(t==run?16:0));
        if(p.minY<0.9) break;
        if(t>run&&p.onGround&&p.maxX>=4){ System.out.println("run "+run+" from "+(from+0.3)+" ticks "+(t+1)+" x "+(p.minX+p.maxX)/2+" start "+start); return; }
      }
    }
    System.out.println("none");
  }
}
