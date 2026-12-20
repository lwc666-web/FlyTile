package app.flytile.window;

import java.io.*;

public class Regression {
    static String task(int id, String pkg, String mode, boolean visible) {
        return "  * Task{abc #" + id + " type=standard U=0 visible=" + visible
            + " visibleRequested=" + visible + " mode=" + mode + " sz=1}\n"
            + "    * Hist  #0: ActivityRecord{123 u0 " + pkg + "/.Main t" + id + "}\n";
    }
    static void check(String expected, String data) throws Exception {
        String actual = Tasks.select(new BufferedReader(new StringReader(
            "Display #0 (activities from top to bottom):\n" + data)));
        if (!java.util.Objects.equals(expected,actual)) throw new AssertionError(data);
    }
    public static void main(String[] args) throws Exception {
        String game = task(1,"example.game","fullscreen",true);
        String closed = task(2,"example.chat","fullscreen",false);
        String mini = task(2,"example.chat","flyme-mini-window",true);
        String other = task(3,"example.other","fullscreen",true);
        check("1:example.game",game);
        check("1:example.game",closed+game);
        check("1:example.game",mini+game);
        check("1:example.game",game+"Display #1 (activities from top to bottom):\n"+other);
        check(null,closed);
        check(null,mini);
        check(null,game+other);
        check(null,game.replace("type=standard","type=home"));
        check(null,game.replace("type=standard","type=recents"));
        check(null,game.replace(" U=0 "," U=10 "));
        check(null,game.replace("t1}","t7}"));
        check(null,game.replace("fullscreen","multi-window"));
        check(null,"Permission Denial");
        System.out.println("13/13 passed");
    }
}
