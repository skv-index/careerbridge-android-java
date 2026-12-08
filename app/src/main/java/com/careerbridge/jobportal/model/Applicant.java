package com.careerbridge.jobportal.model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Immutable data model representing a registered job seeker applicant.
 */
public class Applicant implements Serializable {

    private final String applicantId;
    private final String fullName;
    private final String emailId;
    private final String mobileNumber;
    private final String educationalQualification;
    private final List<String> technicalSkills;
    private final String experienceLevel;
    private final long submittedTimestampMillis;

    public Applicant(
            String applicantId,
            String fullName,
            String emailId,
            String mobileNumber,
            String educationalQualification,
            List<String> technicalSkills,
            String experienceLevel,
            long submittedTimestampMillis
    ) {
        this.applicantId = applicantId;
        this.fullName = fullName;
        this.emailId = emailId;
        this.mobileNumber = mobileNumber;
        this.educationalQualification = educationalQualification;
        this.technicalSkills = new ArrayList<>(technicalSkills);
        this.experienceLevel = experienceLevel;
        this.submittedTimestampMillis = submittedTimestampMillis;
    }

    public String getApplicantId() {
        return applicantId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmailId() {
        return emailId;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public String getEducationalQualification() {
        return educationalQualification;
    }

    public List<String> getTechnicalSkills() {
        return Collections.unmodifiableList(technicalSkills);
    }

    public String getExperienceLevel() {
        return experienceLevel;
    }

    public String getFormattedSubmittedAt() {
        SimpleDateFormat formatter = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        return formatter.format(new Date(submittedTimestampMillis));
    }

    public String getFormattedSkillsSummary() {
        return String.join(", ", technicalSkills);
    }
}
