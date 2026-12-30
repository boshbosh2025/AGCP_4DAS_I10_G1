
package com.agcp.analytics_service.dto;

public class MemberInfoDTO {

    private String studentId;
    private String role;

    public MemberInfoDTO() {
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
