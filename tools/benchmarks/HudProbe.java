import com.salts_inventory_update.api.client.desktop.*;
import java.lang.management.ManagementFactory;
class HudProbe {
    static volatile DesktopHudLayout output;
    public static void main(String[] args) {
        var context = new DesktopHudContext(960, 540, 2);
        var counter = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        for (int providers = 0; providers <= 1; providers++) {
            if (providers == 1) DesktopHudApi.register("test:move", 0, (c, l) -> l.translated(0, -2));
            for (int pass=0; pass<5; pass++) {
                long before = counter.getCurrentThreadAllocatedBytes();
                long time = System.nanoTime();
                for(int i=0; i<200000; i++) output = DesktopHudApi.resolve(context, DesktopHudLayout.standard(960,540,4));
                long elapsed = System.nanoTime() - time;
                long bytes = counter.getCurrentThreadAllocatedBytes()-before;
                System.out.printf("providers %d: %.0f B, %.1f ns/operation%n", providers, bytes / 200000., elapsed / 200000.);
            }
        }
    }
}
