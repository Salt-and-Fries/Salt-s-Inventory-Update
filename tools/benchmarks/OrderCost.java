import com.salts_inventory_update.controlify.model.*;
import java.lang.management.ManagementFactory;
import java.util.*;
public class OrderCost {
    static volatile Object sink;
    static final Thread thread=Thread.currentThread();
    static final com.sun.management.ThreadMXBean bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
    static void run(int n, int loops) {
        var model = new RadialWorkspace<Integer>(0, 1);
        model.open(1);
        for(int i=2;i<n;i++) model.register(i,true);
        var layout=new WorkspacePresentationLayout();
        Map<Integer,WindowSize> sizes = new HashMap<>();
        for(int id:model.windows())sizes.put(id,new WindowSize(176,166));
        for(int i=0;i<loops;i++)sink=layout.compute(model,sizes,854,480,1);
        long[] timings=new long[7],alloc=new long[7];
        for(int sample=0;sample<7;sample++){
            long bytes=bean.getThreadAllocatedBytes(thread.threadId()),start=System.nanoTime();
            for(int i=0;i<loops;i++)sink=layout.compute(model,sizes,854,480,1);
            timings[sample]=(System.nanoTime()-start)/loops;
            alloc[sample]=(bean.getThreadAllocatedBytes(thread.threadId())-bytes)/loops;
        }
        Arrays.sort(timings);Arrays.sort(alloc);
        System.out.printf("%d total windows, %d iterations per batch, 7 batch medians %d ns / %d B%n",n,loops,timings[3],alloc[3]);
    }
    public static void main(String[] args) {run(4,10000);run(24,5000);run(128,1000);}
}
