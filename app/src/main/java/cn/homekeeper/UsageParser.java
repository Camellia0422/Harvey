package cn.homekeeper;

import java.util.regex.*;

/** Same-name batches must be selected manually rather than guessing a batch. */
final class UsageParser {
 static String quantity(String text,String name,String unit,int duplicates){
  if(duplicates!=1||name==null||name.isEmpty()||unit==null||unit.isEmpty())return "";
  Matcher m=Pattern.compile("(?<![零一二三四五六七八九十\\d.])(\\d+(?:\\.\\d+)?)\\s*"+Pattern.quote(unit)+"\\s*"+Pattern.quote(name)+"(?=$|[\\s，,。；;、和与及])").matcher(text);
  return m.find()?m.group(1):"";
 }
 private UsageParser(){}
}
