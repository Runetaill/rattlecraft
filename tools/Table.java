public class Table{public static void main(String[] a){StringBuilder o=new StringBuilder();
for(int i=0;i<65536;i++)o.append(Integer.toUnsignedString(Float.floatToRawIntBits((float)Math.sin(i*Math.PI*2.0/65536)))).append("\n");System.out.print(o);}}
