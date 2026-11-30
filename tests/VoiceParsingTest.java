package cn.homekeeper;
import java.util.*;

public class VoiceParsingTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  List<VoiceAddParser.Entry> list=VoiceAddParser.parse("买了两个西红柿和一盒牛奶");
  check(list.size()==2&&list.get(0).name.equals("番茄")&&list.get(0).quantity==2&&list.get(1).name.equals("牛奶")&&list.get(1).unit.equals("盒"));
  check(VoiceAddParser.parse("买了番茄").isEmpty());
  check(VoiceAddParser.parse("买了十一片药").isEmpty());
  check(UsageParser.quantity("用了2个番茄和1盒牛奶","番茄","个",1).equals("2"));
  check(UsageParser.quantity("用了2个番茄","番茄","个",2).isEmpty());
  check(UsageParser.quantity("用了2袋番茄","番茄","个",1).isEmpty());
  check(UsageParser.quantity("用了1片阿司匹林","阿司匹林","片",1).equals("1"));
  check(UsageParser.quantity("用了2个番茄酱","番茄","个",1).isEmpty());
  check(UsageParser.quantity("用了十1片阿司匹林","阿司匹林","片",1).isEmpty());
  System.out.println("Voice parsing: 9 scenarios passed");
 }
}
