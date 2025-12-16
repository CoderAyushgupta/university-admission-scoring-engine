/*
 * Decompiled with CFR 0.152.
 */
abstract class Applicant {
    protected int id;
    protected String name;
    protected String category;
    protected double score10;
    protected double score12;
    protected double entranceScore;
    protected double totalScore;

    public Applicant(int n, String string, String string2, double d, double d2, double d3) {
        this.id = n;
        this.name = string;
        this.category = string2;
        this.score10 = d;
        this.score12 = d2;
        this.entranceScore = d3;
    }

    public String getCategory() {
        return this.category;
    }

    public double getScore10() {
        return this.score10;
    }

    public double getScore12() {
        return this.score12;
    }

    public double getEntranceScore() {
        return this.entranceScore;
    }

    public double getTotalScore() {
        return this.totalScore;
    }

    public void setTotalScore(double d) {
        this.totalScore = d;
    }

    public String toCSV() {
        return this.id + "," + this.name + "," + this.category + "," + this.totalScore;
    }
}
