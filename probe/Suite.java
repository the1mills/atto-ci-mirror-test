import java.lang.management.*; import java.nio.file.*; import java.util.*;
import org.junit.platform.launcher.*; import org.junit.platform.launcher.core.*;
import org.junit.platform.launcher.listeners.*; import static org.junit.platform.engine.discovery.DiscoverySelectors.*;
public class Suite {
  static final java.io.PrintStream OUT = new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out), true);
  static String heaps() { var b = new StringBuilder(); for (var p : ManagementFactory.getMemoryPoolMXBeans()) if (p.getName().contains("Code")) b.append(p.getName().replaceAll("CodeHeap '|'| nmethods","")).append('=').append(p.getUsage().getUsed()>>20).append("M ");
    long gc=0; for (var g : ManagementFactory.getGarbageCollectorMXBeans()) gc+=g.getCollectionTime(); var h=ManagementFactory.getMemoryMXBean().getHeapMemoryUsage(); b.append("heap="+(h.getUsed()>>20)+"/"+(h.getMax()>>20)+"M gc="+gc/1000+"s "); return b + "jit=" + ManagementFactory.getCompilationMXBean().getTotalCompilationTime()/1000 + "s thr=" + Thread.activeCount(); }
  public static void main(String[] a) throws Exception {
    var l = LauncherFactory.create(); var os = (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean(); int i = 0;
    var skip = new HashSet<>(List.of(System.getProperty("skip","").split(",")));
    for (String c : Files.readAllLines(Path.of(a[0]))) { i++; if (skip.contains(c)) continue;
      if (c.endsWith("JsonTextObjectGuestTest")) { OUT.println("@@ before " + heaps()); Files.writeString(Path.of("json.start"), "x"); }
      var s = new SummaryGeneratingListener(); long t = System.nanoTime(), cpu = os.getProcessCpuTime();
      try { l.execute(LauncherDiscoveryRequestBuilder.request().selectors(selectClass(c)).build(), s); } catch (Throwable e) { OUT.println("ERR " + c + " " + e); continue; }
      double w = (System.nanoTime()-t)/1e9, u = (os.getProcessCpuTime()-cpu)/1e9; var r = s.getSummary();
      if (i % 50 == 0 || w > 4 || r.getTestsFailedCount() > 0 || c.endsWith("JsonTextObjectGuestTest"))
        OUT.printf("@@ %d %s wall=%.1f cpu=%.1f ok=%d fail=%d %s%n", i, c, w, u, r.getTestsSucceededCount(), r.getTestsFailedCount(), heaps());
      if (c.endsWith("JsonTextObjectGuestTest")) { r.getFailures().forEach(f -> OUT.println("@@ FAIL " + f.getTestIdentifier().getDisplayName() + " " + f.getException())); Files.writeString(Path.of("json.done"), "x"); if (!Boolean.getBoolean("all")) break; } }
    System.exit(0);
  }
}
