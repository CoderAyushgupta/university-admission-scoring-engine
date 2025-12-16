/*
 * Decompiled with CFR 0.152.
 */
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AdmissionsEngine {
    private List<Applicant> applicants = new ArrayList<Applicant>();
    private Map<String, Double> weights = new HashMap<String, Double>();
    private Map<String, Integer> quotas = new HashMap<String, Integer>();

    public void loadApplicants(String string) throws Exception {
        List<String> list = Files.readAllLines(Paths.get(string, new String[0]));
        for (String string2 : list.subList(1, list.size())) {
            String[] stringArray = string2.split(",");
            this.applicants.add(new GeneralApplicant(Integer.parseInt(stringArray[0]), stringArray[1], stringArray[2], Double.parseDouble(stringArray[3]), Double.parseDouble(stringArray[4]), Double.parseDouble(stringArray[5])));
        }
    }

    public void loadWeights(String string) throws Exception {
        List<String> list = Files.readAllLines(Paths.get(string, new String[0]));
        for (String string2 : list) {
            String[] stringArray = string2.split("=");
            this.weights.put(stringArray[0], Double.parseDouble(stringArray[1]));
        }
    }

    public void loadQuotas(String string) throws Exception {
        this.quotas.clear();
        List<String> list = Files.readAllLines(Paths.get(string, new String[0]));
        for (String string2 : list) {
            String[] stringArray = string2.split("=");
            this.quotas.put(stringArray[0], Integer.parseInt(stringArray[1]));
        }
        System.out.println("Loaded quotas: " + String.valueOf(this.quotas));
    }

    public void computeScores() {
        GeneralPolicy generalPolicy = new GeneralPolicy(this.weights);
        for (Applicant applicant3 : this.applicants) {
            double d = generalPolicy.computeScore(applicant3);
            applicant3.setTotalScore(d);
        }
        this.applicants.sort((applicant, applicant2) -> Double.compare(applicant2.getTotalScore(), applicant.getTotalScore()));
    }

    public void exportResults(String string, String string2) throws Exception {
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        Map<String, List<Applicant>> map = this.applicants.stream().collect(Collectors.groupingBy(Applicant::getCategory));
        for (String string3 : this.quotas.keySet()) {
            List list = map.getOrDefault(string3, new ArrayList());
            int n = this.quotas.get(string3);
            if (list.size() <= n) {
                arrayList.addAll(list.stream().map(Applicant::toCSV).collect(Collectors.toList()));
                continue;
            }
            List list2 = list.subList(0, n);
            arrayList.addAll(list2.stream().map(Applicant::toCSV).collect(Collectors.toList()));
        }
        ArrayList arrayList3 = new ArrayList(arrayList);
        ArrayList arrayList4 = new ArrayList(this.applicants.stream().filter(applicant -> !arrayList3.contains(applicant.toCSV())).collect(Collectors.toList()));
        arrayList4.sort((applicant, applicant2) -> Double.compare(applicant2.getTotalScore(), applicant.getTotalScore()));
        arrayList2.addAll(arrayList4.stream().map(Applicant::toCSV).collect(Collectors.toList()));
        Files.write(Paths.get(string, new String[0]), arrayList, new OpenOption[0]);
        Files.write(Paths.get(string2, new String[0]), arrayList2, new OpenOption[0]);
    }

    public static void main(String[] stringArray) throws Exception {
        AdmissionsEngine admissionsEngine = new AdmissionsEngine();
        admissionsEngine.loadApplicants("applicants.txt");
        admissionsEngine.loadWeights("weights.txt");
        admissionsEngine.loadQuotas("quotas.txt");
        admissionsEngine.computeScores();
        admissionsEngine.exportResults("meritlist.csv", "waitlist.csv");
        System.out.println("Processing completed.Results are Online");
    }
}
