package cn.homekeeper;

import java.util.*;

/** Small offline idea catalogue; stock matching does not judge food safety. */
final class RecipeSuggestions {
 static final class Recipe {
  final String title,method;final String[] ingredients;
  Recipe(String t,String m,String... i){title=t;method=m;ingredients=i;}
 }
 static final class Match {
  final Recipe recipe;final List<String> have,missing;
  Match(Recipe r,List<String> h,List<String> m){recipe=r;have=h;missing=m;}
 }
 static final Recipe[] BOOK={
  new Recipe("番茄炒蛋","番茄切块，与炒好的鸡蛋一同翻炒。","番茄","鸡蛋"),
  new Recipe("西兰花鸡胸肉","鸡胸肉切块，与西兰花分别处理后炒熟。","鸡胸肉","西兰花"),
  new Recipe("菠菜炒蛋","菠菜清洗后与炒熟的鸡蛋搭配。","菠菜","鸡蛋"),
  new Recipe("番茄鸡肉汤","番茄与鸡胸肉煮成热汤。","番茄","鸡胸肉"),
  new Recipe("黄瓜炒鸡蛋","黄瓜切片，与鸡蛋翻炒。","黄瓜","鸡蛋"),
  new Recipe("清炒西兰花","西兰花洗净切小朵，炒熟后调味。","西兰花"),
  new Recipe("清炒菠菜","菠菜清洗后炒熟调味。","菠菜"),
  new Recipe("水煮玉米","玉米洗净，煮熟后食用。","玉米")
 };
 static List<Match> rank(Collection<String> inventory){
  HashSet<String> available=new HashSet<>();for(String name:inventory){if(name==null)continue;available.add(name.equals("西红柿")?"番茄":name);}
  ArrayList<Match> result=new ArrayList<>();for(Recipe r:BOOK){ArrayList<String> have=new ArrayList<>(),missing=new ArrayList<>();for(String ingredient:r.ingredients)(available.contains(ingredient)?have:missing).add(ingredient);if(!have.isEmpty())result.add(new Match(r,have,missing));}
  Collections.sort(result,(a,b)->{int fully=Boolean.compare(!a.missing.isEmpty(),!b.missing.isEmpty());if(fully!=0)return fully;int score=Integer.compare(b.have.size(),a.have.size());if(score!=0)return score;return Integer.compare(a.missing.size(),b.missing.size());});return result;
 }
 private RecipeSuggestions(){}
}
