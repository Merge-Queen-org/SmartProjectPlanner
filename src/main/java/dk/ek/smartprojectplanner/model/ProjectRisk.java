package dk.ek.smartprojectplanner.model;

public enum  ProjectRisk {
    ON_TRACK("On track"),
    AT_RISK("At risk");

    private final String label;

    ProjectRisk(String label){
        this.label =label;
    }
    public String getLabel(){return label;}
}
