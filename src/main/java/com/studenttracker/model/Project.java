package com.studenttracker.model;

import java.time.LocalDate;

/**
 * A semester project — a long-form Assignment with team support.
 * Extends Assignment — demonstrates polymorphism.
 */
public class Project extends Assignment {

    private static final long serialVersionUID = 1L;

    private String teamMembers; // comma-separated names
    private String githubLink;
    private String status; // e.g. "Planning", "In Progress", "Submitted"

    public Project(String title, String description, LocalDate deadline,
                   double totalMarks, String courseName, String teamMembers, String githubLink) {
        super(title, description, deadline, totalMarks, courseName, Priority.HIGH);
        this.teamMembers = teamMembers;
        this.githubLink = githubLink;
        this.status = "Planning";
    }

    @Override
    public String getType() { return "Project"; }

    @Override
    public String getSummary() {
        return super.getSummary() + " | Status: " + status
                + (teamMembers != null && !teamMembers.isEmpty() ? " | Team: " + teamMembers : "");
    }

    public String getTeamMembers() { return teamMembers; }
    public void setTeamMembers(String teamMembers) { this.teamMembers = teamMembers; }

    public String getGithubLink() { return githubLink; }
    public void setGithubLink(String githubLink) { this.githubLink = githubLink; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
