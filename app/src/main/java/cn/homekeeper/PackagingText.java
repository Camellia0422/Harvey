package cn.homekeeper;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Conservative candidate extraction; every result must be confirmed by the user. */
public final class PackagingText {
 private static final String DATE = "(20\\d{2})[年./-](\\d{1,2})[月./-](\\d{1,2})日?";
 private static Date parse(Matcher m) {
  try {
   String value=String.format(Locale.US,"%s-%02d-%02d",m.group(1),Integer.parseInt(m.group(2)),Integer.parseInt(m.group(3)));
   SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd",Locale.US); f.setLenient(false); ParsePosition p=new ParsePosition(0); Date d=f.parse(value,p);
   return d!=null&&p.getIndex()==value.length()?d:null;
  } catch(Exception e){return null;}
 }
 private static Date uniqueDate(String text,String labels) {
  Matcher m=Pattern.compile("(?:"+labels+")\\s*[:：]?\\s*"+DATE).matcher(text);Date result=null;int count=0;
  while(m.find()){count++;Date found=parse(m);if(found==null)return null;result=found;}
  return count==1?result:null;
 }
 public static String name(String text) {
  Matcher m=Pattern.compile("(?:产品名称|商品名称|品名|名称)\\s*[:：]\\s*([^\\n\\r]{2,30})").matcher(text);String result=null;int count=0;
  while(m.find()){count++;result=m.group(1).trim();}return count==1?result:"";
 }
 public static String expiry(String text) {
  Date direct=uniqueDate(text,"有效期至|失效日期|到期日期|截止日期|食用期限至");
  if(direct!=null)return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(direct);
  // A labelled but malformed or ambiguous expiry must never fall back to a calculation.
  if(Pattern.compile("有效期至|失效日期|到期日期|截止日期|食用期限至").matcher(text).find())return "";
  Date made=uniqueDate(text,"生产日期|生产日");
  Matcher shelf=Pattern.compile("保质期\\s*[:：]?\\s*(\\d{1,4})\\s*(天|日|个月|月|年)").matcher(text);
  if(made==null||!shelf.find())return "";int length=Integer.parseInt(shelf.group(1));String unit=shelf.group(2);if(length<1||shelf.find())return "";
  Calendar c=Calendar.getInstance();c.setTime(made);c.add(unit.equals("年")?Calendar.YEAR:unit.equals("月")||unit.equals("个月")?Calendar.MONTH:Calendar.DATE,length);
  return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(c.getTime());
 }
}
