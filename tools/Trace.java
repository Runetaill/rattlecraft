import de.legoshi.parkourcalc.core.route.model.*;
import java.util.*;
public class Trace {
  static BlockKind STONE = BlockKind.of("minecraft:stone",0,0.6F,new double[]{0,0,0,1,1,1});
  static String d(double v){return Long.toUnsignedString(Double.doubleToRawLongBits(v));}
  static String f(float v){return Integer.toUnsignedString(Float.floatToRawIntBits(v));}
  static String z(int v){return v>=0?"pos "+v:"negsuc "+(-v-1);}
  static String b(boolean v){return v?"true":"false";}
  static String[] line(FastPlayer p){return new String[]{d(p.minX),d(p.minY),d(p.minZ),d(p.maxX),d(p.maxY),d(p.maxZ),d(p.motionX),d(p.motionY),d(p.motionZ),
    ""+((p.onGround?1:0)+(p.collidedHorizontally?2:0)+(p.sprinting?4:0)+16*p.jumpTicks+256*p.sprintToggleTimer+4096*p.sprintingTicksLeft), f(p.jumpMovementFactor)};}
  public static void main(String[] a) throws Exception{
    int cases=Integer.parseInt(a[0]), ticks=Integer.parseInt(a[1]); long seed=Long.parseLong(a[2]);
    StringBuilder o=new StringBuilder(); int[] seen=new int[8];
    for(int c=0;c<cases;c++){
      Random r=new Random(seed+c);
      FastWorld w=new FastWorld(-8,-3,-8,8,8,8);
      List<int[]> bl=new ArrayList<>();
      double dens=0.35+0.4*r.nextDouble();
      for(int x=-4;x<=4;x++)for(int zz=-4;zz<=4;zz++)for(int y=0;y<=(c%2==0?0:3);y++){
        double q = y==0?dens:(y==3?0.05:0.07);
        boolean spawn = x>=-1&&x<=0&&zz>=-1&&zz<=0;
        if(spawn? y==0 : r.nextDouble()<q){ bl.add(new int[]{x,y,zz}); w.set(x,y,zz,STONE);} }
      Movement189 m=new Movement189(w);
      FastPlayer p=new FastPlayer();
      m.setPosition(p, r.nextDouble()-0.5, 1.0, r.nextDouble()-0.5);
      p.motionY=-0.0784000015258789; p.onGround=true;
      StringBuilder ws=new StringBuilder(), is=new StringBuilder();
      ws.append("");
      o.append("CASE\n"); for(int[] q:bl) o.append("B "+q[0]+" "+q[1]+" "+q[2]+"\n");
      o.append("S "+String.join(" ",line(p))+"\n");
      int keys=1|64; float yaw=(float)(r.nextDouble()*360-180);
      if(c%5==4) yaw=(float)(r.nextDouble()*1e9);
      for(int t=0;t<ticks;t++){
        if(r.nextInt(5)==0) keys^=1; if(r.nextInt(12)==0) keys^=2; if(r.nextInt(6)==0) keys^=4; if(r.nextInt(6)==0) keys^=8;
        if(c%3==2 ? (keys&16)!=0 || r.nextInt(25)==0 : r.nextInt(3)==0) keys^=16; if(r.nextInt(10)==0) keys^=32; if(r.nextInt(6)==0) keys^=64;
        if(r.nextInt(3)==0) yaw+=(float)(r.nextGaussian()*40);
        p.yaw=yaw; boolean wasG=p.onGround; double y0=p.minY; m.tick(p,keys);
        if(p.collidedHorizontally) seen[0]++; if(p.onGround&&!wasG) seen[1]++; if(wasG&&p.onGround&&p.collidedHorizontally&&p.minY==y0&&(keys&16)==0) seen[2]++; if(p.sprinting) seen[3]++; if(p.onGround&&(keys&32)!=0) seen[4]++; seen[5]++;
        o.append("T "+keys+" "+f(yaw)+" "+String.join(" ",line(p))+"\n");
        if(p.minY<-3) break;
      }
    }
    System.out.print(o); System.err.println("wall "+seen[0]+" land "+seen[1]+" step "+seen[2]+" sprint "+seen[3]+" sneakground "+seen[4]+" ticks "+seen[5]);
  }
}
