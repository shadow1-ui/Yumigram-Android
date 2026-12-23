package org.telegram.ui;
import android.content.SharedPreferences;
import java.util.*;
public class TestDrafts {
 static class Pref implements SharedPreferences, SharedPreferences.Editor {
  HashMap<String,String> values=new HashMap<>();
  public String getString(String k,String d){return values.getOrDefault(k,d);}
  public Editor edit(){return this;} public Editor putString(String k,String v){values.put(k,v);return this;} public void apply(){}
 }
 static void check(boolean c){if(!c)throw new AssertionError();}
 public static void main(String[]args)throws Exception{
  Pref p=new Pref(); YumigramDraftsStore store=new YumigramDraftsStore(p,42);
  check(store.load().isEmpty()); var a=new ArrayList<YumigramDraftsStore.Entry>(); a.add(YumigramDraftsStore.Entry.create("Hello","Hello\nworld")); store.save(a);
  check(store.load().get(0).text.equals("Hello\nworld")); YumigramDraftsStore stale = new YumigramDraftsStore(p,42); stale.load(); String original=p.values.get(YumigramDraftsStore.KEY);
  try {new YumigramDraftsStore(p,43).load();throw new AssertionError();}catch(IllegalStateException ok){}
  a.add(a.get(0)); try {store.save(a);throw new AssertionError();}catch(IllegalArgumentException ok){} check(original.equals(p.values.get(YumigramDraftsStore.KEY)));
  store.save(new ArrayList<>()); try {stale.save(new ArrayList<>()); throw new AssertionError();} catch(IllegalStateException ok){} p.values.put(YumigramDraftsStore.KEY,original); store.load();
  a.clear(); a.add(YumigramDraftsStore.Entry.create(" ","text")); try {store.save(a);throw new AssertionError();}catch(IllegalArgumentException ok){} check(original.equals(p.values.get(YumigramDraftsStore.KEY)));
  a.clear(); a.add(YumigramDraftsStore.Entry.create("ok", "x".repeat(YumigramDraftsStore.MAX_TEXT + 1)));
  try {store.save(a);throw new AssertionError();}catch(IllegalArgumentException ok){} check(original.equals(p.values.get(YumigramDraftsStore.KEY)));
  a.clear(); for(int i=0;i<=YumigramDraftsStore.MAX_ENTRIES;i++) a.add(YumigramDraftsStore.Entry.create("t", "v"));
  try {store.save(a);throw new AssertionError();}catch(IllegalArgumentException ok){} check(original.equals(p.values.get(YumigramDraftsStore.KEY)));
  p.values.put(YumigramDraftsStore.KEY,"{\"owner\":42,\"items\":[{\"id\":1,\"title\":\"t\",\"text\":\"v\"}]}");
  try {store.load();throw new AssertionError();}catch(IllegalArgumentException ok){}
  p.values.put(YumigramDraftsStore.KEY,"garbage"); try {store.load();throw new AssertionError();}catch(org.json.JSONException ok){} check(p.values.get(YumigramDraftsStore.KEY).equals("garbage"));
  System.out.println("Draft storage checks passed");
 }
}
