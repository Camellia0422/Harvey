package cn.homekeeper;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Refrigerator guidance; days are the conservative lower end of the published ranges. */
public final class FoodStorage {
 public static final String SOURCE="https://www.foodsafety.gov/food-safety-charts/cold-food-storage-charts";
 public static final String PRODUCE_SOURCE="https://food.unl.edu/free-resource/food-storage/";
 public static String source(int index){return index>=10?PRODUCE_SOURCE:SOURCE;}
 public static final String CONDITION="全程冷藏于 4°C 或以下；尽快冷藏，储存史不明时不适用。";
 public static final String[] LABELS={"生鸡肉或火鸡肉（整只或切块）","生肉末或绞肉（含禽肉）","生猪、牛、羊的整块肉或排","生鱼（有鳍鱼类）","生虾或小龙虾","熟肉或熟禽肉剩菜","汤或炖菜（已煮熟）","水煮熟鸡蛋（带壳或去壳）","已开封午餐肉或熟食肉片","鸡蛋、鸡肉、火腿或金枪鱼沙拉","成熟番茄（冷藏）","西兰花（冷藏）","菠菜或叶生菜（冷藏）","黄瓜（冷藏）","玉米棒（冷藏）","菜花（冷藏）","草莓（冷藏）","袋装叶菜（已开封，冷藏）"};
 public static final int[] MIN_DAYS={1,1,3,1,3,3,3,7,3,3,1,3,3,4,1,3,2,2};
 public static final String[] RANGES={"1–2 天","1–2 天","3–5 天","1–3 天","3–5 天","3–4 天","3–4 天","1 周","3–5 天","3–4 天","1–2 天","3–5 天","3–7 天","4–6 天","1–2 天","3–5 天","2–3 天","2 天"};
 private FoodStorage(){}
 public static String suggest(String start,int index){
  if(index<0||index>=MIN_DAYS.length||start==null||!start.matches("\\d{4}-\\d{2}-\\d{2}"))throw new IllegalArgumentException("invalid input");
  SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd",Locale.US);f.setLenient(false);ParsePosition p=new ParsePosition(0);Date d=f.parse(start,p);if(d==null||p.getIndex()!=start.length())throw new IllegalArgumentException("invalid date");
  Calendar c=Calendar.getInstance();c.setTime(d);c.add(Calendar.DATE,MIN_DAYS[index]);return f.format(c.getTime());
 }
}
