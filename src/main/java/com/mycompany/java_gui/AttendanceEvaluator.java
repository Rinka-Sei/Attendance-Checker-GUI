package com.mycompany.java_gui;

class AttendanceEvaluator {
    private int absences;

    public AttendanceEvaluator(int absences) {
        this.absences = absences;
    }

    public String getStatus() {
        if (this.absences > 5) {
            return "At Risk";
        } else {
            return "Good Standing";
        }
    }
}