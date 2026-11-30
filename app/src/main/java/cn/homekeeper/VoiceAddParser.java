package cn.homekeeper;

import java.util.*;
import java.util.regex.*;

/** Conservative grammar: only count + unit + name are suggested. */
final class VoiceAddParser {
 static final class Entry {final String name,unit;final double quantity;Entry(String n,String u,double q){name=n;unit=u;quantity=q;}}
 static List<Entry> parse(String input){
  String s=input==null?"":input.replace("西红柿","番茄").replace("两","二");
  String[] chinese={"零","一","二","三","四","五","六","七","八","九","十"};
  for(int i=0;i<chinese.length;i++)s=s.replaceAll("(?<![零一二三四五六七八九十\\d])"+chinese[i]+"(?=\\s*(个|袋|盒|片|瓶|包|支|克|千克|把|份|根|杯|卷))",String.valueOf(i));
  ArrayList<Entry> result=new ArrayList<>();
  for(String part:s.split("[，,、。；;和与及]+")){
   Matcher m=Pattern.compile("(?<![零一二三四五六七八九十\\d.])(\\d+(?:\\.\\d+)?)\\s*(千克|个|袋|盒|片|瓶|包|支|克|把|份|根|杯|卷)\\s*([\\p{IsHan}A-Za-z0-9]+)").matcher(part);
   if(m.find()){double qty=Double.parseDouble(m.group(1));String name=m.group(3).trim();if(qty>0&&Double.isFinite(qty)&&!name.isEmpty())result.add(new Entry(name,m.group(2),qty));}
  }
  return result;
 }
 private VoiceAddParser(){}
}
