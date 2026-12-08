package com.careerbridge.jobportal;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.transition.TransitionManager;
import android.util.Patterns;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.careerbridge.jobportal.databinding.ActivityMainBinding;
import com.careerbridge.jobportal.model.Applicant;
import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

/**
 * MainActivity hosts the Material Design 3 Job Seeker Registration interface,
 * input validation, event handling, and applicant summary card display.
 */
public class MainActivity extends AppCompatActivity {

    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z .'-]{2,60}$");
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^[0-9]{10}$");
    private static final AtomicInteger APPLICANT_COUNTER = new AtomicInteger(1042);

    private ActivityMainBinding binding;
    private final Set<String> customSkills = new LinkedHashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupToolbar();
        setupQualificationDropdown();
        setupPresetSkillChips();
        setupCustomSkillInput();
        setupExperienceToggleGroup();
        setupRealTimeValidation();
        setupActionButtons();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        binding.toolbar.setTitle(R.string.app_name);
        binding.toolbar.setSubtitle(R.string.toolbar_subtitle);
    }

    private void setupQualificationDropdown() {
        String[] qualifications = getResources().getStringArray(R.array.educational_qualifications);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                qualifications
        );
        binding.actvQualification.setAdapter(adapter);
        binding.actvQualification.setOnItemClickListener((parent, view, position, id) ->
                binding.tilQualification.setError(null)
        );
    }

    private void setupPresetSkillChips() {
        String[] presetSkills = getResources().getStringArray(R.array.preset_technical_skills);
        binding.chipGroupSkills.removeAllViews();

        for (String skill : presetSkills) {
            Chip chip = createFilterSkillChip(skill, false);
            binding.chipGroupSkills.addView(chip);
        }
    }

    private Chip createFilterSkillChip(String label, boolean isCustom) {
        Chip chip = new Chip(this);
        chip.setText(label);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(true);
        chip.setCloseIconVisible(isCustom);
        chip.setEnsureMinTouchTargetSize(true);
        chip.setChecked(isCustom);

        chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked || !getSelectedSkills().isEmpty()) {
                binding.tvSkillsError.setVisibility(View.GONE);
            }
        });

        if (isCustom) {
            chip.setOnCloseIconClickListener(v -> {
                customSkills.remove(label);
                binding.chipGroupSkills.removeView(chip);
                if (getSelectedSkills().isEmpty()) {
                    binding.tvSkillsError.setVisibility(View.VISIBLE);
                }
            });
        }

        return chip;
    }

    private void setupCustomSkillInput() {
        binding.btnAddSkill.setOnClickListener(v -> addCustomSkillFromInput());

        binding.etCustomSkill.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addCustomSkillFromInput();
                return true;
            }
            return false;
        });
    }

    private void addCustomSkillFromInput() {
        String rawSkill = binding.etCustomSkill.getText() != null
                ? binding.etCustomSkill.getText().toString().trim()
                : "";

        if (TextUtils.isEmpty(rawSkill)) {
            binding.tilCustomSkill.setError(getString(R.string.error_empty_custom_skill));
            return;
        }

        // Prevent duplicate skill chips (case-insensitive)
        for (int i = 0; i < binding.chipGroupSkills.getChildCount(); i++) {
            View child = binding.chipGroupSkills.getChildAt(i);
            if (child instanceof Chip existingChip) {
                if (existingChip.getText().toString().equalsIgnoreCase(rawSkill)) {
                    existingChip.setChecked(true);
                    binding.etCustomSkill.setText("");
                    binding.tilCustomSkill.setError(null);
                    binding.tvSkillsError.setVisibility(View.GONE);
                    return;
                }
            }
        }

        customSkills.add(rawSkill);
        Chip customChip = createFilterSkillChip(rawSkill, true);
        binding.chipGroupSkills.addView(customChip);
        binding.etCustomSkill.setText("");
        binding.tilCustomSkill.setError(null);
        binding.tvSkillsError.setVisibility(View.GONE);
    }

    private void setupExperienceToggleGroup() {
        binding.toggleGroupExperience.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                binding.tvExperienceError.setVisibility(View.GONE);
            }
        });
    }

    private void setupRealTimeValidation() {
        binding.etFullName.addTextChangedListener(clearErrorWatcher(binding.tilFullName));
        binding.etEmail.addTextChangedListener(clearErrorWatcher(binding.tilEmail));
        binding.etMobile.addTextChangedListener(clearErrorWatcher(binding.tilMobile));
        binding.etCustomSkill.addTextChangedListener(clearErrorWatcher(binding.tilCustomSkill));
    }

    private TextWatcher clearErrorWatcher(com.google.android.material.textfield.TextInputLayout layout) {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (layout.getError() != null) {
                    layout.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };
    }

    private void setupActionButtons() {
        binding.btnSubmit.setOnClickListener(v -> handleFormSubmission());
        binding.btnReset.setOnClickListener(v -> resetRegistrationForm(true));

        binding.btnEditApplication.setOnClickListener(v -> {
            TransitionManager.beginDelayedTransition(binding.rootContainer);
            binding.summaryCard.setVisibility(View.GONE);
            binding.formContainer.setVisibility(View.VISIBLE);
            binding.nestedScrollView.smoothScrollTo(0, 0);
        });

        binding.btnNewRegistration.setOnClickListener(v -> {
            resetRegistrationForm(false);
            TransitionManager.beginDelayedTransition(binding.rootContainer);
            binding.summaryCard.setVisibility(View.GONE);
            binding.formContainer.setVisibility(View.VISIBLE);
            binding.nestedScrollView.smoothScrollTo(0, 0);
        });
    }

    private void handleFormSubmission() {
        hideKeyboard();

        String fullName = getTrimmedText(binding.etFullName.getText());
        String emailId = getTrimmedText(binding.etEmail.getText());
        String mobileNumber = getTrimmedText(binding.etMobile.getText());
        String qualification = getTrimmedText(binding.actvQualification.getText());
        List<String> selectedSkills = getSelectedSkills();
        String experienceLevel = getSelectedExperienceLevel();

        View firstInvalidView = validateInputs(
                fullName,
                emailId,
                mobileNumber,
                qualification,
                selectedSkills,
                experienceLevel
        );

        if (firstInvalidView != null) {
            firstInvalidView.requestFocus();
            binding.nestedScrollView.smoothScrollTo(0, Math.max(0, firstInvalidView.getTop() - 48));
            Snackbar.make(binding.rootContainer, R.string.snackbar_validation_error, Snackbar.LENGTH_SHORT).show();
            return;
        }

        String applicantId = String.format(Locale.US, "CB-%04d", APPLICANT_COUNTER.getAndIncrement());
        Applicant applicant = new Applicant(
                applicantId,
                fullName,
                emailId,
                mobileNumber,
                qualification,
                selectedSkills,
                experienceLevel,
                System.currentTimeMillis()
        );

        displayApplicantSummary(applicant);
    }

    private View validateInputs(
            String fullName,
            String emailId,
            String mobileNumber,
            String qualification,
            List<String> selectedSkills,
            String experienceLevel
    ) {
        View firstErrorView = null;

        // 1. Validate Full Name
        if (TextUtils.isEmpty(fullName)) {
            binding.tilFullName.setError(getString(R.string.error_name_required));
            firstErrorView = binding.tilFullName;
        } else if (!NAME_PATTERN.matcher(fullName).matches()) {
            binding.tilFullName.setError(getString(R.string.error_name_invalid));
            firstErrorView = binding.tilFullName;
        } else {
            binding.tilFullName.setError(null);
        }

        // 2. Validate Email ID
        if (TextUtils.isEmpty(emailId)) {
            binding.tilEmail.setError(getString(R.string.error_email_required));
            if (firstErrorView == null) firstErrorView = binding.tilEmail;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(emailId).matches()) {
            binding.tilEmail.setError(getString(R.string.error_email_invalid));
            if (firstErrorView == null) firstErrorView = binding.tilEmail;
        } else {
            binding.tilEmail.setError(null);
        }

        // 3. Validate Mobile Number (10 digits)
        if (TextUtils.isEmpty(mobileNumber)) {
            binding.tilMobile.setError(getString(R.string.error_mobile_required));
            if (firstErrorView == null) firstErrorView = binding.tilMobile;
        } else if (!MOBILE_PATTERN.matcher(mobileNumber).matches()) {
            binding.tilMobile.setError(getString(R.string.error_mobile_invalid));
            if (firstErrorView == null) firstErrorView = binding.tilMobile;
        } else {
            binding.tilMobile.setError(null);
        }

        // 4. Validate Educational Qualification
        List<String> validQualifications = Arrays.asList(
                getResources().getStringArray(R.array.educational_qualifications)
        );
        if (TextUtils.isEmpty(qualification) || !validQualifications.contains(qualification)) {
            binding.tilQualification.setError(getString(R.string.error_qualification_required));
            if (firstErrorView == null) firstErrorView = binding.tilQualification;
        } else {
            binding.tilQualification.setError(null);
        }

        // 5. Validate Technical Skills
        if (selectedSkills.isEmpty()) {
            binding.tvSkillsError.setVisibility(View.VISIBLE);
            if (firstErrorView == null) firstErrorView = binding.chipGroupSkills;
        } else {
            binding.tvSkillsError.setVisibility(View.GONE);
        }

        // 6. Validate Experience Level
        if (TextUtils.isEmpty(experienceLevel)) {
            binding.tvExperienceError.setVisibility(View.VISIBLE);
            if (firstErrorView == null) firstErrorView = binding.toggleGroupExperience;
        } else {
            binding.tvExperienceError.setVisibility(View.GONE);
        }

        return firstErrorView;
    }

    private void displayApplicantSummary(@NonNull Applicant applicant) {
        binding.tvApplicantId.setText(getString(R.string.applicant_id_format, applicant.getApplicantId()));
        binding.tvSummaryName.setText(applicant.getFullName());
        binding.tvSummaryEmail.setText(applicant.getEmailId());
        binding.tvSummaryMobile.setText(getString(R.string.mobile_display_format, applicant.getMobileNumber()));
        binding.tvSummaryQualification.setText(applicant.getEducationalQualification());
        binding.tvSummaryExperience.setText(applicant.getExperienceLevel());
        binding.tvSummaryTimestamp.setText(getString(R.string.submitted_at_format, applicant.getFormattedSubmittedAt()));

        binding.chipGroupSummarySkills.removeAllViews();
        for (String skill : applicant.getTechnicalSkills()) {
            Chip chip = new Chip(this);
            chip.setText(skill);
            chip.setClickable(false);
            chip.setCheckable(false);
            binding.chipGroupSummarySkills.addView(chip);
        }

        TransitionManager.beginDelayedTransition(binding.rootContainer);
        binding.formContainer.setVisibility(View.GONE);
        binding.summaryCard.setVisibility(View.VISIBLE);
        binding.nestedScrollView.smoothScrollTo(0, 0);

        Snackbar.make(binding.rootContainer, R.string.snackbar_submit_success, Snackbar.LENGTH_LONG).show();
    }

    private void resetRegistrationForm(boolean showConfirmation) {
        binding.etFullName.setText("");
        binding.etEmail.setText("");
        binding.etMobile.setText("");
        binding.actvQualification.setText("", false);
        binding.etCustomSkill.setText("");

        binding.tilFullName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilMobile.setError(null);
        binding.tilQualification.setError(null);
        binding.tilCustomSkill.setError(null);

        customSkills.clear();
        setupPresetSkillChips();
        binding.tvSkillsError.setVisibility(View.GONE);

        binding.toggleGroupExperience.clearChecked();
        binding.tvExperienceError.setVisibility(View.GONE);

        if (showConfirmation) {
            Snackbar.make(binding.rootContainer, R.string.snackbar_form_cleared, Snackbar.LENGTH_SHORT).show();
        }
    }

    private List<String> getSelectedSkills() {
        List<String> selected = new ArrayList<>();
        for (int i = 0; i < binding.chipGroupSkills.getChildCount(); i++) {
            View child = binding.chipGroupSkills.getChildAt(i);
            if (child instanceof Chip chip && chip.isChecked()) {
                selected.add(chip.getText().toString());
            }
        }
        return selected;
    }

    private String getSelectedExperienceLevel() {
        int checkedId = binding.toggleGroupExperience.getCheckedButtonId();
        if (checkedId == R.id.btnExpFresher) {
            return getString(R.string.exp_fresher);
        } else if (checkedId == R.id.btnExpJunior) {
            return getString(R.string.exp_junior);
        } else if (checkedId == R.id.btnExpMid) {
            return getString(R.string.exp_mid);
        } else if (checkedId == R.id.btnExpSenior) {
            return getString(R.string.exp_senior);
        }
        return "";
    }

    private String getTrimmedText(Editable editable) {
        return editable == null ? "" : editable.toString().trim();
    }

    private void hideKeyboard() {
        View currentFocus = getCurrentFocus();
        if (currentFocus != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
            }
        }
    }
}
