import bot.*;
import java.util.*;
import java.lang.reflect.*;
public class Test {
  public static void main(String[] a) throws Exception {
    Object o = Json.parse("{\"a\":[1,2.5,\"x\\u00e9\\n\",true,null],\"b\":{\"c\":-3}}");
    System.out.println(Json.write(o));
    System.out.println(Rcon.command("127.0.0.1", 25598, "secret", "list"));
    try { Rcon.command("127.0.0.1", 25598, "wrong", "list"); } catch (Exception e) { System.out.println("bad pw -> " + e.getMessage()); }
    Map<String,Object> c = Json.obj(Json.parse("{\"id\":\"t\",\"name\":\"Test\",\"directory\":\"/tmp/bottest\",\"startCommand\":[\"python3\",\"fake_mc.py\"],\"gamePort\":25599,\"rconPort\":25598,\"rconPassword\":\"secret\",\"stopCommands\":[\"stop\"],\"idleMinutes\":0}"));
    Constructor<?> k = Class.forName("bot.GameServer").getDeclaredConstructor(Map.class); k.setAccessible(true);
    Object gs = k.newInstance(c);
    Method poll = gs.getClass().getDeclaredMethod("poll"); poll.setAccessible(true);
    Method start = gs.getClass().getDeclaredMethod("start", java.io.File.class); start.setAccessible(true);
    Method stop = gs.getClass().getDeclaredMethod("stop"); stop.setAccessible(true);
    Field st = gs.getClass().getDeclaredField("state"); st.setAccessible(true);
    System.out.println("poll (running already) -> " + poll.invoke(gs) + " state " + st.get(gs));
    stop.invoke(gs); System.out.println("after stop " + st.get(gs));
    Thread.sleep(2500);
    System.out.println("poll -> " + poll.invoke(gs) + " state " + st.get(gs));
    start.invoke(gs, new java.io.File("/tmp/bottest")); System.out.println("after start " + st.get(gs));
    for (int i=0;i<10;i++){ Thread.sleep(500); Object e = poll.invoke(gs); if (!e.toString().equals("NONE")) { System.out.println("poll -> " + e + " state " + st.get(gs)); break; } }
    stop.invoke(gs); Thread.sleep(2500); System.out.println("final poll -> " + poll.invoke(gs) + " " + st.get(gs));
  }
}
