package com.agcp.group_service.model;

// Un membre d'un groupe. Il est STOCKE DANS le document Group (document imbrique MongoDB).
public class GroupMember {

    private String studentId; // id de l'etudiant (reference vers MS2 Profiling)
    private String role;      // ex : LEADER, MEMBER

    public GroupMember() {
    }

    public GroupMember(String studentId, String role) {
        this.studentId = studentId;
        this.role = role;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}