package org.hsalgorithm;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class HSManager {

    public static AtomicInteger nMessagesSent = new AtomicInteger(0);
    public static AtomicInteger nRoundsHeld = new AtomicInteger(0);

    public static void startElection(List<Integer> processIds) {
        List<HSThread> threads = new ArrayList<>();

        StringBuilder s = new StringBuilder();
        s.append("List of IDs: ");
        for (int id : processIds) {
            s.append(id).append(' ');
        }
        System.out.println(s);

        int n = processIds.size();
        for (int id : processIds) {
            threads.add(new HSThread(id));
        }

        for (int i = 0; i < n; i++) {
            HSThread current = threads.get(i);
            current.leftNeighbor(threads.get((i - 1 + n) % n));
            current.rightNeighbor(threads.get((i + 1) % n));
        }

        System.out.println("Starting Election...");
        for (var thread : threads) {
            thread.start();
        }

        try {
            for (var thread : threads) {
                thread.join();
            }
            System.out.println("\nMessages sent: " + nMessagesSent.get());
            System.out.println("Rounds held: " + nRoundsHeld.get());
        } catch (InterruptedException _) {}
    }

    public static void startElection(int nProcesses) {
        final int multiplier = 100;

        List<Integer> processIds;
        Random random = new Random(43L);

        processIds = random.ints(nProcesses, 1, nProcesses * multiplier).boxed().collect(Collectors.toList());


        startElection(processIds);
    }

    static void main(String[] args) {
        if (args.length > 1) {
            List<Integer> processIds = Arrays.stream(args).map(Integer::parseInt).toList();
            startElection(processIds);
        } else {
            int processAmount = Integer.parseInt(args[0]);
            startElection(processAmount);
        }
    }
}
