package dev.oreslang.runtime;
import java.nio.file.*;
public class Loop { static int fails; static long closeMax; static java.util.Map<String,Object[]> cache = new java.util.HashMap<>();
 static Object get(Object o, String n) throws Exception { var f = o.getClass().getDeclaredField(n); f.setAccessible(true); return f.get(o); }
 static void state(ActorRuntime r, StringBuilder sb) { try {
  var cells = new java.util.ArrayList<Object>(((java.util.Map<?,?>) get(r, "actors")).values()); cells.addAll((java.util.Collection<?>) get(r, "retiringActors"));
  for (Object c : cells) { sb.append("CELL\n"); for (var f : c.getClass().getDeclaredFields()) { if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue; f.setAccessible(true); Object v = f.get(c);
    if (v instanceof Boolean || v instanceof Number || v instanceof java.util.concurrent.atomic.AtomicBoolean || v instanceof Enum || v == null || f.getName().matches("scheduledDispatchToken|sourceScheduler|carrierOwnerThread|children|pendingOperations")) sb.append("  F " + f.getName() + " = " + v + "\n"); } 
   Object ref = get(c, "ref"); sb.append("  cause " + get(ref, "terminationCause") + "\n"); }
 } catch (Exception e) { sb.append("STATE-ERR " + e); } }
 public static void main(String[] a) throws Exception {
  long end = System.nanoTime() + Long.parseLong(a[0]) * 1000000000L; int n = 0, other = 0;
  var c = CompiledActorUpgradeV1Test.class.getDeclaredConstructor(); c.setAccessible(true);
  var m = CompiledActorUpgradeV1Test.class.getDeclaredMethod(a[1]); m.setAccessible(true);
  var f = CompiledActorUpgradeV1Test.class.getDeclaredField("root"); f.setAccessible(true);
  while (System.nanoTime() < end) { var t = c.newInstance(); f.set(t, Files.createTempDirectory("rep"));
   try { m.invoke(t); } catch (java.lang.reflect.InvocationTargetException e) { other++; System.out.println("OTHER " + e.getCause()); } n++; }
  System.out.println("RUNS " + n + " closeFails " + fails + " other " + other + " slowestGoodCloseMs " + closeMax / 1000000); System.exit(0); } }
