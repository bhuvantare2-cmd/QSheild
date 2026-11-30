package com.qshield.controller;

import com.qshield.model.MigrationPlan;
import com.qshield.model.MigrationPriority;
import com.qshield.model.MigrationStatus;
import com.qshield.service.AppContext;
import com.qshield.service.MigrationPlannerService.MigrationProgressSummary;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.util.List;

/**
 * Controller for Module 8: Migration Planner (priority, status, deadlines, notes, and progress).
 */
public class MigrationPlannerController implements RefreshableView {

    @FXML private Label progressPercentLabel;
    @FXML private ProgressBar overallProgressBar;
    @FXML private Label completedCountLabel;
    @FXML private Label testingCountLabel;
    @FXML private Label inProgressCountLabel;
    @FXML private Label plannedCountLabel;
    @FXML private Label notStartedCountLabel;
    @FXML private ComboBox<MigrationStatus> statusFilterCombo;

    @FXML private TableView<MigrationPlan> planTable;
    @FXML private TableColumn<MigrationPlan, String> planCodeCol;
    @FXML private TableColumn<MigrationPlan, String> planNameCol;
    @FXML private TableColumn<MigrationPlan, String> planCurrentAlgCol;
    @FXML private TableColumn<MigrationPlan, String> planRiskCol;
    @FXML private TableColumn<MigrationPlan, String> planPriorityCol;
    @FXML private TableColumn<MigrationPlan, String> planStatusCol;
    @FXML private TableColumn<MigrationPlan, String> planTargetCol;
    @FXML private TableColumn<MigrationPlan, String> planDeadlineCol;

    @FXML private Label editorHeaderLabel;
    @FXML private ComboBox<MigrationPriority> priorityCombo;
    @FXML private ComboBox<MigrationStatus> statusCombo;
    @FXML private TextField targetAlgField;
    @FXML private DatePicker deadlinePicker;
    @FXML private TextArea notesArea;
    @FXML private Button savePlanBtn;
    @FXML private Label saveFeedbackLabel;

    private final ObservableList<MigrationPlan> displayedPlans = FXCollections.observableArrayList();
    private List<MigrationPlan> allPlans = List.of();
    private MigrationPlan selectedPlan;

    @FXML
    public void initialize() {
        planCodeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAssetCode()));
        planNameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAssetName()));
        planCurrentAlgCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCurrentAlgorithm()));
        planRiskCol.setCellValueFactory(c -> {
            Integer score = c.getValue().getRiskScore();
            var level = c.getValue().getRiskLevel();
            return new SimpleStringProperty(score != null && level != null
                    ? score + " (" + level.getDisplayName() + ")" : "Unassessed");
        });
        planPriorityCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPriority().getDisplayName()));
        planStatusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getDisplayName()));
        planTargetCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTargetAlgorithm()));
        planDeadlineCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDeadline() != null ? c.getValue().getDeadline().toString() : "-"));

        planTable.setItems(displayedPlans);
        planTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> populateEditor(n));

        priorityCombo.getItems().setAll(MigrationPriority.values());
        statusCombo.getItems().setAll(MigrationStatus.values());

        statusFilterCombo.getItems().add(null);
        statusFilterCombo.getItems().addAll(MigrationStatus.values());
        statusFilterCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(MigrationStatus s) {
                return s == null ? "All Statuses" : s.getDisplayName();
            }

            @Override
            public MigrationStatus fromString(String s) {
                return null;
            }
        });
        statusFilterCombo.setValue(null);
        statusFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilter());

        onViewActivated();
    }

    @Override
    public void onViewActivated() {
        AppContext.getInstance().getMigrationPlannerService().syncMissingPlansFromInventory();
        refreshPlans();
    }

    @FXML
    private void handleSyncPlans() {
        int created = AppContext.getInstance().getMigrationPlannerService().syncMissingPlansFromInventory();
        refreshPlans();
        saveFeedbackLabel.setText(created > 0
                ? "Added " + created + " plan(s) from inventory."
                : "All inventory assets already have plans.");
    }

    @FXML
    private void handleSavePlan() {
        if (selectedPlan == null) {
            return;
        }
        try {
            selectedPlan.setPriority(priorityCombo.getValue());
            selectedPlan.setStatus(statusCombo.getValue());
            selectedPlan.setTargetAlgorithm(targetAlgField.getText().trim());
            selectedPlan.setDeadline(deadlinePicker.getValue());
            selectedPlan.setImplementationNotes(notesArea.getText().trim());

            AppContext.getInstance().getMigrationPlannerService().savePlan(selectedPlan, selectedPlan.getAssetName());
            long savedAssetId = selectedPlan.getAssetId();
            refreshPlans();
            planTable.getItems().stream()
                    .filter(p -> p.getAssetId() == savedAssetId)
                    .findFirst()
                    .ifPresent(p -> planTable.getSelectionModel().select(p));
            saveFeedbackLabel.setText("Saved to SQLite.");
        } catch (RuntimeException ex) {
            saveFeedbackLabel.setText(ex.getMessage());
        }
    }

    private void refreshPlans() {
        var planner = AppContext.getInstance().getMigrationPlannerService();
        allPlans = planner.getAllPlans();
        MigrationProgressSummary progress = planner.calculateProgress();

        overallProgressBar.setProgress(progress.progressRatio());
        progressPercentLabel.setText(String.format("%.0f%% Weighted Progress", progress.progressRatio() * 100.0));
        completedCountLabel.setText("Completed: " + progress.completedCount());
        testingCountLabel.setText("Testing: " + progress.testingCount());
        inProgressCountLabel.setText("In Progress: " + progress.inProgressCount());
        plannedCountLabel.setText("Planned: " + progress.plannedCount());
        notStartedCountLabel.setText("Not Started: " + progress.notStartedCount());

        applyFilter();
    }

    private void applyFilter() {
        MigrationStatus filter = statusFilterCombo.getValue();
        List<MigrationPlan> filtered = allPlans.stream()
                .filter(p -> filter == null || p.getStatus() == filter)
                .toList();
        displayedPlans.setAll(filtered);
        if (!filtered.isEmpty() && planTable.getSelectionModel().getSelectedItem() == null) {
            planTable.getSelectionModel().selectFirst();
        } else if (filtered.isEmpty()) {
            populateEditor(null);
        }
    }

    private void populateEditor(MigrationPlan plan) {
        this.selectedPlan = plan;
        saveFeedbackLabel.setText("");
        if (plan == null) {
            editorHeaderLabel.setText("Select a Migration Plan");
            savePlanBtn.setDisable(true);
            targetAlgField.clear();
            deadlinePicker.setValue(null);
            notesArea.clear();
            return;
        }

        editorHeaderLabel.setText(plan.getAssetCode() + " — " + plan.getAssetName());
        priorityCombo.setValue(plan.getPriority());
        statusCombo.setValue(plan.getStatus());
        targetAlgField.setText(plan.getTargetAlgorithm());
        deadlinePicker.setValue(plan.getDeadline());
        notesArea.setText(plan.getImplementationNotes());
        savePlanBtn.setDisable(false);
    }
}
