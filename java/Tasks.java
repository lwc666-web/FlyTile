package app.flytile.window;
import java.util.regex.*;
import java.io.*;
final class Tasks {
 static final Pattern HEADER=Pattern.compile("^\\s*\\* Task\\{\\S+ #(\\d+) (.*)");
 static final Pattern ACT=Pattern.compile("^\\s*\\* Hist\\s+#\\d+: ActivityRecord\\{\\S+ u0 ([\\w.]+)/\\S+ t(\\d+).*");
 static String select(BufferedReader in) throws IOException {
  boolean display=false;
  String id=null, result=null;
  for(String line;(line=in.readLine())!=null;) {
   if(line.startsWith("Display #")) {display=line.startsWith("Display #0 "); id=null;}
   if(!display) continue;
   Matcher task=HEADER.matcher(line);
   if(task.matches()){
    id=null;
    String v=task.group(2);
    if(!v.contains(" visible=true ") || !v.contains(" mode=fullscreen ")) continue;
    if(v.startsWith("type=home ")||v.startsWith("type=recents "))return null;
    if(!v.startsWith("type=standard ")||!v.contains(" U=0 ")||!v.contains(" visibleRequested=true "))continue;
    id=task.group(1);
   }else if(id!=null){
    Matcher a=ACT.matcher(line);
    if(a.matches()){
     if(!a.group(2).equals(id)||result!=null)return null;
     result=id+":"+a.group(1);
     id=null;
    }
   }
  }
  return result;
 }
 static String read() throws Exception{
  Process p=new ProcessBuilder("/system/bin/dumpsys","-t","2","activity","activities").redirectErrorStream(true).start();
  try(BufferedReader r=new BufferedReader(new InputStreamReader(p.getInputStream()))){
   String val=select(r);
   return val!=null && p.waitFor()==0?val:null;
  }finally{p.destroy();}
 }
}


