import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

abstract class Applicant {
    protected int id;
    protected String name;
    protected String category;
    protected double score10, score12, entranceScore;
    protected double totalScore;

    public Applicant(int id, String name, String category,
                     double score10, double score12, double entranceScore) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.score10 = score10;
        this.score12 = score12;
        this.entranceScore = entranceScore;
    }

    public String getCategory() { return category; }
    public double getScore10() { return score10; }
    public double getScore12() { return score12; }
    public double getEntranceScore() { return entranceScore; }
    public double getTotalScore() { return totalScore; }

    public void setTotalScore(double totalScore) {
        this.totalScore = totalScore;
    }

    public String toCSV() {
        return id + "," + name + "," + category + "," + totalScore;
    }
}

// ------------------ Concrete Applicant ------------------
class GeneralApplicant extends Applicant {
    public GeneralApplicant(int id, String name, String category,
                            double s10, double s12, double ent) {
        super(id, name, category, s10, s12, ent);
    }
}

interface ScoringPolicy {
    double computeScore(Applicant a);
}

class GeneralPolicy implements ScoringPolicy {
    private Map<String, Double> weights;

    public GeneralPolicy(Map<String, Double> weights) {
        this.weights = weights;
    }

    @Override
    public double computeScore(Applicant a) {
        return a.getScore10() * weights.get("w10") +
               a.getScore12() * weights.get("w12") +
               a.getEntranceScore() * weights.get("went");
    }
}

public class AdmissionsEngine {

    private List<Applicant> applicants = new ArrayList<>();
    private Map<String, Double> weights = new HashMap<>();
    private Map<String, Integer> quotas = new HashMap<>();

    public void loadApplicants(String path) throws Exception {
        List<String> lines = Files.readAllLines(Paths.get(path));

        for (String line : lines.subList(1, lines.size())) {
            String[] p = line.split(",");

            applicants.add(new GeneralApplicant(
                    Integer.parseInt(p[0]), p[1], p[2],
                    Double.parseDouble(p[3]),
                    Double.parseDouble(p[4]),
                    Double.parseDouble(p[5])
            ));
        }
    }

    public void loadWeights(String path) throws Exception {
        for (String line : Files.readAllLines(Paths.get(path))) {
            String[] parts = line.split("=");
            weights.put(parts[0], Double.parseDouble(parts[1]));
        }
    }

    public void loadQuotas(String path) throws Exception {
        quotas.clear();
        for (String line : Files.readAllLines(Paths.get(path))) {
            String[] parts = line.split("=");
            quotas.put(parts[0], Integer.parseInt(parts[1]));
        }
        System.out.println("Loaded quotas: " + quotas);
    }

    public void computeScores() {
        ScoringPolicy policy = new GeneralPolicy(weights);

        for (Applicant a : applicants) {
            a.setTotalScore(policy.computeScore(a));
        }

        applicants.sort((a, b) -> Double.compare(b.getTotalScore(), a.getTotalScore()));
    }

    public void exportResults(String meritFile, String waitFile) throws Exception {

        List<String> merit = new ArrayList<>();
        List<String> waitlist = new ArrayList<>();

        Map<String, List<Applicant>> grouped =
                applicants.stream().collect(Collectors.groupingBy(Applicant::getCategory));

        for (String category : quotas.keySet()) {

            List<Applicant> groupList =
                    grouped.getOrDefault(category, new ArrayList<>());

            int requiredSeats = quotas.get(category);

            if (groupList.size() <= requiredSeats) {
                merit.addAll(groupList.stream()
                        .map(Applicant::toCSV)
                        .collect(Collectors.toList()));
            } else {
                merit.addAll(groupList.subList(0, requiredSeats)
                        .stream()
                        .map(Applicant::toCSV)
                        .collect(Collectors.toList()));
            }
        }

        List<String> meritRows = new ArrayList<>(merit);

        List<Applicant> remainingPool = applicants.stream()
                .filter(a -> !meritRows.contains(a.toCSV()))
                .collect(Collectors.toList());

        remainingPool.sort((a, b) -> Double.compare(b.getTotalScore(), a.getTotalScore()));

        waitlist.addAll(
                remainingPool.stream()
                        .map(Applicant::toCSV)
                        .collect(Collectors.toList())
        );

        // Write to files
        Files.write(Paths.get(meritFile), merit);
        Files.write(Paths.get(waitFile), waitlist);

        // ✅ PRINT OUTPUT IN TERMINAL
        System.out.println("\n===== MERIT LIST =====");
        merit.forEach(System.out::println);

        System.out.println("\n===== WAITLIST =====");
        waitlist.forEach(System.out::println);
    }

    public static void main(String[] args) throws Exception {
        AdmissionsEngine engine = new AdmissionsEngine();

        engine.loadApplicants("applicants.txt");
        engine.loadWeights("weights.txt");
        engine.loadQuotas("quotas.txt");

        engine.computeScores();
        engine.exportResults("meritlist.csv", "waitlist.csv");

        System.out.println("\nProcessing completed. Results are Online");
    }
}
