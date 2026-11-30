package cn.homekeeper;
import java.util.*;

public class RecipeSuggestionsTest {
 public static void main(String[] args){
  List<RecipeSuggestions.Match> found=RecipeSuggestions.rank(Arrays.asList("西红柿","鸡蛋"));
  if(found.isEmpty()||!found.get(0).recipe.title.equals("番茄炒蛋")||!found.get(0).missing.isEmpty())throw new AssertionError("alias or full match");
  boolean missing=false;for(RecipeSuggestions.Match m:RecipeSuggestions.rank(Collections.singletonList("番茄")))if(m.recipe.title.equals("番茄炒蛋")&&m.missing.contains("鸡蛋"))missing=true;
  if(!missing||!RecipeSuggestions.rank(Collections.singletonList("不相关物品")).isEmpty())throw new AssertionError("missing ingredients");
  System.out.println("Recipe matching: 3 scenarios passed");
 }
}
