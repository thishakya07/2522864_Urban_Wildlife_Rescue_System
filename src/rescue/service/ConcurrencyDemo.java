package rescue.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import rescue.enums.AnimalCategory;
import rescue.enums.TeamStatus;
import rescue.exceptions.WildlifeRescueException;
import rescue.model.Equipment;
import rescue.model.RescueIncident;
import rescue.model.RescueTeam;
import rescue.validation.ReportRequest;

/**
 * Demonstrates the three concurrent operations of the system.
 * Concurrency demo runs on its own temporary IncidentManager with sample data,
 * so the real incidents and teams are never changed.

 * 1. Concurrent incident processing   (many reports handled by a thread pool)
 * 2. Concurrent priority recalculation (all incidents re-scored in parallel)
 * 3. Concurrent team search            (pending incidents matched to teams in parallel)
 * 4. Extra: a race for one team with limited capacity, showing there is no overbooking
 */
public class ConcurrencyDemo {
    private static final int THREADS = 4;

    public void run() {
        IncidentManager demo = new IncidentManager();
        try {
            addTeam(demo, "Rapid Response", EnumSet.allOf(AnimalCategory.class), "nets", 2);
            example1Reports(demo);
            example2Recalculate(demo);
            example3TeamSearch(demo);
            example4Race(demo);
        } catch (WildlifeRescueException e) {
            System.out.println("Demo stopped: " + e.getMessage());
        }
        System.out.println("\nDemo finished. No real data was changed.");
    }

    private void example1Reports(IncidentManager demo) {
        System.out.println("\n=== 1. Concurrent incident processing (" + THREADS + " threads) ===");
        List<ReportRequest> requests = new ArrayList<>();
        String[] animals = {"bird", "mammal", "reptile", "other"};
        String[] conditions = {"injured", "trapped", "abandoned", "displaced"};
        String[] places = {"Galle Road", "School garden", "Rooftop", "Backyard", "Canal bank", "Market"};
        for (int i = 0; i < 12; i++) {
            // every 4th request needs a ladder, which no team has yet -> pending later
            String need = (i % 4 == 3) ? "ladder" : "";
            requests.add(new ReportRequest(animals[i % 4], conditions[i % 4], places[i % 6],
                    String.valueOf(1 + i % 5), i % 3 == 0 ? "yes" : "no", need,
                    "Demo Reporter", "0771234567", "demo@example.com"));
        }
        // two deliberately invalid reports to show errors are handled per task
        requests.add(new ReportRequest("dragon", "injured", "Park", "1", "no", "",
                "Demo Reporter", "0771234567", "demo@example.com"));
        requests.add(new ReportRequest("bird", "injured", "", "1", "no", "",
                "Demo Reporter", "0771234567", "demo@example.com"));

        BatchResult result = demo.processReportsConcurrently(requests, THREADS);
        System.out.println("Submitted " + requests.size() + " reports: " + result.getCreated().size()
                + " created, " + result.getErrors().size() + " rejected.");
        for (String line : result.getThreadLog()) System.out.println("  " + line);
        for (String err : result.getErrors()) System.out.println("  Rejected: " + err);
        System.out.println("Every incident has a unique ID, even though threads ran at the same time.");
    }

    private void example2Recalculate(IncidentManager demo) {
        System.out.println("\n=== 2. Concurrent priority recalculation (" + THREADS + " threads) ===");
        int done = demo.recalculatePrioritiesConcurrently(THREADS);
        System.out.println(done + " incidents re-scored in parallel.");
        for (RescueIncident i : demo.getAllIncidents()) {
            System.out.println("  " + i.getIncidentId() + "  " + i.getPriority() + "  score " + i.getPriorityScore());
        }
    }

    private void example3TeamSearch(IncidentManager demo) throws WildlifeRescueException {
        System.out.println("\n=== 3. Concurrent team search for pending incidents ===");
        System.out.println("Incidents waiting for a team: " + demo.getPendingIncidents().size());
        addTeam(demo, "Height Rescue", EnumSet.allOf(AnimalCategory.class), "ladder", 3);
        System.out.println("Registered a new team that owns a ladder. Searching in parallel...");
        Map<String, List<TeamMatch>> found = demo.searchTeamsForPendingConcurrently(THREADS);
        for (Map.Entry<String, List<TeamMatch>> e : found.entrySet()) {
            System.out.println("  " + e.getKey() + " -> " + (e.getValue().isEmpty()
                    ? "no suitable team" : "suitable teams found: " + e.getValue().size()));
        }
    }

    private void example4Race(IncidentManager demo) {
        System.out.println("\n=== 4. Race for one team with capacity 2 (no overbooking) ===");
        List<RescueIncident> candidates = new ArrayList<>();
        for (RescueIncident i : demo.getAllIncidents()) {
            if (i.getRequiredEquipment().isEmpty()) candidates.add(i);
        }
        RescueTeam team = null;
        for (RescueTeam t : demo.getTeams()) if (t.getName().equals("Rapid Response")) team = t;
        if (team == null || candidates.size() < 2) {
            System.out.println("Not enough sample data for the race.");
            return;
        }
        final String teamId = team.getId();
        AtomicInteger ok = new AtomicInteger();
        AtomicInteger refused = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(candidates.size());
        CountDownLatch start = new CountDownLatch(1);
        for (RescueIncident i : candidates) {
            pool.submit(() -> {
                try {
                    start.await();
                    demo.assignTeam(i.getIncidentId(), teamId);
                    ok.incrementAndGet();
                } catch (WildlifeRescueException e) {
                    refused.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        start.countDown();
        pool.shutdown();
        try { pool.awaitTermination(10, TimeUnit.SECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        System.out.println(candidates.size() + " threads tried to assign " + team.getName() + " (limit "
                + team.getMaxSimultaneousIncidents() + ") at the same moment.");
        System.out.println("  Accepted: " + ok.get() + ", refused: " + refused.get()
                + ", team workload now: " + team.getCurrentLoad());
    }

    private void addTeam(IncidentManager m, String name, Set<AnimalCategory> cats,
                         String equipment, int max) throws WildlifeRescueException {
        Set<String> skills = new TreeSet<>(Arrays.asList("first-aid", "bird-handling", "mammal-handling",
                "reptile-handling", "other-animal-handling"));
        m.registerNewTeam(name, Arrays.asList("Alex Perera", "Sam Silva"), cats,
                skills, Equipment.parseList(equipment), TeamStatus.AVAILABLE, max);
    }
}