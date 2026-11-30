import cn.homekeeper.PackagingText;
public class PackagingTextTest {
 static void eq(String expected,String actual){if(!expected.equals(actual))throw new AssertionError("expected="+expected+" actual="+actual);}
 public static void main(String[] args){
  eq("纯牛奶",PackagingText.name("品名：纯牛奶\n保质期：12个月"));
  eq("2027-02-28",PackagingText.expiry("生产日期：2026-02-28\n保质期：12个月"));
  eq("2027-01-03",PackagingText.expiry("有效期至：2027年1月3日"));
  eq("",PackagingText.expiry("生产日期：2026-02-28"));
  eq("",PackagingText.expiry("生产日期：2026-02-28\n保质期：12个月\n到期日期：看包装"));
  eq("",PackagingText.expiry("有效期至：2027-01-03\n有效期至：2028-01-03"));
  eq("",PackagingText.name("纯牛奶"));
  System.out.println("7 packaging extraction checks passed");
 }
}
