import cn.homekeeper.FoodStorage;
public class FoodStorageTest {
 static void eq(String expected,String actual){if(!expected.equals(actual))throw new AssertionError(expected+" != "+actual);}
 public static void main(String[] args){
  eq("2024-02-29",FoodStorage.suggest("2024-02-28",0));
  eq("2025-01-02",FoodStorage.suggest("2024-12-30",2));
  eq("2026-12-01",FoodStorage.suggest("2026-11-24",7));
  eq("2026-11-27",FoodStorage.suggest("2026-11-24",11));
  if(FoodStorage.LABELS.length!=FoodStorage.RANGES.length||FoodStorage.LABELS.length!=FoodStorage.MIN_DAYS.length)throw new AssertionError("catalog length mismatch");
  for(int i=0;i<FoodStorage.LABELS.length;i++){FoodStorage.suggest("2026-11-24",i);if(FoodStorage.source(i).isEmpty())throw new AssertionError("missing source");}
  try{FoodStorage.suggest("2026-02-30",0);throw new AssertionError("invalid date accepted");}catch(IllegalArgumentException expected){}
  try{FoodStorage.suggest("2026-01-01",-1);throw new AssertionError("invalid item accepted");}catch(IllegalArgumentException expected){}
  System.out.println("food storage checks passed for all 18 entries");
 }
}
