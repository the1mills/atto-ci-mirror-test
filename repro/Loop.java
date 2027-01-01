package dev.oreslang.runtime;
import java.nio.file.*;
public class Loop { static int fails; static long closeMax; static java.util.Map<String,Object[]> cache = new java.util.HashMap<>();
 public static void main(String[] a) throws Exception {
  long end = System.nanoTime() + Long.parseLong(a[0]) * 1000000000L; int n = 0, other = 0;
  var c = CompiledActorUpgradeV1Test.class.getDeclaredConstructor(); c.setAccessible(true);
  var m = CompiledActorUpgradeV1Test.class.getDeclaredMethod(a[1]); m.setAccessible(true);
  var f = CompiledActorUpgradeV1Test.class.getDeclaredField("root"); f.setAccessible(true);
  while (System.nanoTime() < end) { var t = c.newInstance(); f.set(t, Files.createTempDirectory("rep"));
   try { m.invoke(t); } catch (java.lang.reflect.InvocationTargetException e) { other++; System.out.println("OTHER " + e.getCause()); } n++; }
  System.out.println("RUNS " + n + " closeFails " + fails + " other " + other + " slowestGoodCloseMs " + closeMax / 1000000); System.exit(0); } }
