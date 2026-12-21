package com.salts_inventory_update.client;

import com.salts_inventory_update.internal.desktop.PhysicalSlotKey;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class SnapshotProbe {
    static volatile int consume;
    static long count;
    static List<PhysicalSlotKey> old(List<PhysicalSlotKey> input) {
        var result = new ArrayList<PhysicalSlotKey>();
        outer: for (var slot : input) {
            for (var candidate : result) {
                count++;
                if (candidate.owner() == slot.owner() && candidate.index() == slot.index()) continue outer;
            }
            result.add(slot);
        }
        return result;
    }
    static List<PhysicalSlotKey> indexed(List<PhysicalSlotKey> input) {
        var result = new ArrayList<PhysicalSlotKey>();
        var seen = new HashSet<PhysicalSlotKey>();
        for (var slot : input) if (seen.add(new PhysicalSlotKey(slot.owner(),slot.index()))) result.add(slot);
        return result;
    }
    public static void main(String[] args) {
        var scans = new AtomicInteger();
        var validations = new AtomicInteger();
        var nativeMenus = new ArrayList<String>();
        for (int i=0; i<800; i++) nativeMenus.add("test:" + i);
        var cache = new MenuAdvertisement(list -> {
            validations.incrementAndGet();
            return list;
        }, () -> {
            scans.incrementAndGet();
            return nativeMenus;
        });
        var forced = new ArrayList<>(List.of("test:0"));
        var initial = cache.sample(forced,false);
        for (int tick=1; tick<=6000; tick++) {
            consume += cache.sample(forced,tick%100==0).supported().size();
        }
        if(scans.get()!=61 || validations.get()!=1) throw new AssertionError();
        System.out.printf("6000 stable ticks + hello, 800 supplied IDs, registry supplier calls %d, forced validation calls %d%n",scans.get(),validations.get());
        forced.clear();
        if (!cache.sample(forced,false).forced().isEmpty() || initial.forced().size()!=1) throw new AssertionError();
        nativeMenus.clear();
        if (!cache.sample(forced,true).supported().isEmpty() || initial.supported().size()!=800) throw new AssertionError();
        for (int size: new int[]{45,512,4096}) {
            var input = new ArrayList<PhysicalSlotKey>();
            Object owner = new Object();
            for(int i=0;i<size;i++) input.add(new PhysicalSlotKey(owner,i));
            if(!old(input).equals(indexed(input))) throw new AssertionError();
            for (int i=0;i<10;i++) { consume += old(input).size(); consume += indexed(input).size(); }
            long[] oldTimes=new long[21],newTimes=new long[21];
            for(int j=0;j<oldTimes.length;j++) {
                count=0;
                long start=System.nanoTime(); consume+=old(input).size(); long middle=System.nanoTime();
                consume+=indexed(input).size(); long end=System.nanoTime();
                oldTimes[j]=middle-start;
                newTimes[j]=end-middle;
            }
            Arrays.sort(oldTimes); Arrays.sort(newTimes);
            System.out.printf("Synthetic unique slots %d, old pair checks %d, new set adds %d, median microseconds %.1f -> %.1f%n",size,count,size,oldTimes[10]/1000.0,newTimes[10]/1000.0);
        }
    }
}
