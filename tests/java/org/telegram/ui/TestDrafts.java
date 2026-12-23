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
  YumigramDraftsStore tags = new YumigramDraftsStore(p,42,YumigramDraftsStore.TAGS_KEY);
  check(tags.load().isEmpty());
  var tagEntries = new ArrayList<YumigramDraftsStore.Entry>(); tagEntries.add(YumigramDraftsStore.Entry.create("label", "@example")); tags.save(tagEntries);
  check(tags.load().get(0).text.equals("@example")); check(p.values.get(YumigramDraftsStore.KEY).equals("garbage"));
  try {new YumigramDraftsStore(p,43,YumigramDraftsStore.TAGS_KEY).load();throw new AssertionError();}catch(IllegalStateException ok){}
  try {new YumigramDraftsStore(p,42,"unrelated");throw new AssertionError();}catch(IllegalArgumentException ok){}
  Pref p2 = new Pref(); YumigramDraftsStore drafts2 = new YumigramDraftsStore(p2,42); YumigramDraftsStore tags2 = new YumigramDraftsStore(p2,42,YumigramDraftsStore.TAGS_KEY);
  check(drafts2.load().isEmpty()); check(tags2.load().isEmpty());
  tags2.save(tagEntries); drafts2.save(tagEntries); check(drafts2.load().size() == 1 && tags2.load().size() == 1);
  var reorder = drafts2.load(); reorder.add(YumigramDraftsStore.Entry.create("second", "two")); drafts2.save(reorder);
  Collections.swap(reorder, 0, 1); drafts2.save(reorder);
  var loadedOrder = new YumigramDraftsStore(p2,42).load(); check(loadedOrder.get(0).title.equals("second") && loadedOrder.get(1).title.equals("label"));
  check(tags2.load().size() == 1);
  YumigramDraftsStore staleTags = new YumigramDraftsStore(p2,42,YumigramDraftsStore.TAGS_KEY); staleTags.load();
  tags2.save(new ArrayList<>()); try {staleTags.save(tagEntries);throw new AssertionError();}catch(IllegalStateException ok){}
  check(YumigramDraftsStore.isWebLink("https://example.org/a?q=b"));
  check(YumigramDraftsStore.isWebLink("HTTP://example.org"));
  for (String invalid : new String[]{"javascript:alert(1)", "https://", "https://user:pass@example.org", "https://example.org/a b", " https://example.org", "https://example.org/\u202esafe", "https://example.org/\u200bsafe"}) check(!YumigramDraftsStore.isWebLink(invalid));
  System.out.println("Draft storage checks passed");
 }
}
