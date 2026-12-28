package com.example.sdg.ui.onboarding;

/** A page of the onboarding questionnaire. */
public interface OnboardingStep {
    /** Copy this page's answers into the shared user; return false (and show an error) if invalid. */
    boolean save();
}
