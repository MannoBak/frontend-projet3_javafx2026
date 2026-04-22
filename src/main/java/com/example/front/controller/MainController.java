package com.example.front.controller;

import com.example.front.dto.CourseDto;
import com.example.front.dto.EnrollmentDto;
import com.example.front.dto.StudentDto;
import com.example.front.service.CourseService;
import com.example.front.service.EnrollmentService;
import com.example.front.service.StudentService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class MainController {

    // =========================
    // Students UI
    // =========================
    @FXML private TextField tfFirstName;
    @FXML private TextField tfLastName;
    @FXML private TextField tfEmail;

    @FXML private TableView<StudentDto> tblStudents;
    @FXML private TableColumn<StudentDto, Long> colStudentId;
    @FXML private TableColumn<StudentDto, String> colFirstName;
    @FXML private TableColumn<StudentDto, String> colLastName;
    @FXML private TableColumn<StudentDto, String> colEmail;

    @FXML private Label lblStatus;

    // =========================
    // Courses UI
    // =========================
    @FXML private TextField tfCourseTitle;
    @FXML private TextField tfCourseDesc;
    @FXML private TextField tfCourseCredits;

    @FXML private TableView<CourseDto> tblCourses;
    @FXML private TableColumn<CourseDto, Long> colCourseId;
    @FXML private TableColumn<CourseDto, String> colCourseTitle;
    @FXML private TableColumn<CourseDto, Integer> colCourseCredits;

    // =========================
    // Enrollment UI
    // =========================
    @FXML private ComboBox<StudentDto> cbStudents;
    @FXML private ComboBox<CourseDto> cbCourses;
    @FXML private Label lblEnrollStatus;

    @FXML private TableView<EnrollmentDto> tblEnrollments;
    @FXML private TableColumn<EnrollmentDto, Long> colEnrollId;
    @FXML private TableColumn<EnrollmentDto, String> colEnrollStudent;
    @FXML private TableColumn<EnrollmentDto, String> colEnrollCourse;

    // =========================
    // Services
    // =========================
    private final StudentService studentService = new StudentService();
    private final CourseService courseService = new CourseService();
    private final EnrollmentService enrollmentService = new EnrollmentService();

    // =========================
    // Init
    // =========================
    @FXML
    public void initialize() {

        // Students table mapping
        colStudentId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        // Courses table mapping
        colCourseId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCourseTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colCourseCredits.setCellValueFactory(new PropertyValueFactory<>("credits"));

        // Enrollments table mapping
        if (colEnrollId != null) { // si tu n'as pas encore mis la table dans le FXML, ça évite crash
            colEnrollId.setCellValueFactory(new PropertyValueFactory<>("id"));
            colEnrollStudent.setCellValueFactory(new PropertyValueFactory<>("studentName"));
            colEnrollCourse.setCellValueFactory(new PropertyValueFactory<>("courseTitle"));
        }

        refreshStudents();
        refreshCourses();

        tblStudents.getSelectionModel().selectedItemProperty().addListener((obs, oldV, s) -> {
            if (s != null) {
                tfFirstName.setText(s.getFirstName());
                tfLastName.setText(s.getLastName());
                tfEmail.setText(s.getEmail());
            }
        });

        tblCourses.getSelectionModel().selectedItemProperty().addListener((obs, oldV, c) -> {
            if (c != null) {
                tfCourseTitle.setText(c.getTitle());
                tfCourseDesc.setText(c.getDescription());
                tfCourseCredits.setText(c.getCredits() == null ? "" : String.valueOf(c.getCredits()));
            }
        });
        // optionnel: charger toutes les inscriptions au démarrage
        // onLoadAllEnrollments();
    }

    // =========================
    // Students Actions
    // =========================
    @FXML
    public void onAddStudent() {
        String fn = tfFirstName.getText().trim();
        String ln = tfLastName.getText().trim();
        String em = tfEmail.getText().trim();

        if (fn.isEmpty() || ln.isEmpty() || em.isEmpty()) {
            lblStatus.setText("Tous les champs étudiant sont obligatoires.");
            return;
        }

        runAsync(() -> {
            studentService.create(new StudentDto(fn, ln, em));
            Platform.runLater(() -> {
                tfFirstName.clear();
                tfLastName.clear();
                tfEmail.clear();
                lblStatus.setText("Étudiant ajouté");
            });
            refreshStudents();
        }, lblStatus);
    }

    @FXML
    public void onUpdateStudent() {
        StudentDto selected = tblStudents.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setText("Sélectionne un étudiant à modifier.");
            return;
        }

        String fn = tfFirstName.getText().trim();
        String ln = tfLastName.getText().trim();
        String em = tfEmail.getText().trim();

        if (fn.isEmpty() || ln.isEmpty() || em.isEmpty()) {
            lblStatus.setText("Tous les champs étudiant sont obligatoires.");
            return;
        }
        if (!confirm("Confirmation",
                "Modifier cet étudiant ?")) {
            return;
        }

        runAsync(() -> {
            studentService.update(selected.getId(), new StudentDto(fn, ln, em));
            Platform.runLater(() -> lblStatus.setText("Étudiant modifié"));
            refreshStudents();
        }, lblStatus);
    }

    @FXML
    public void onDeleteStudent() {
        StudentDto s = tblStudents.getSelectionModel().getSelectedItem();
        if (s == null) {
            error("Sélectionne un étudiant.");
            return;
        }

        if (!confirm("Confirmation",
                "Supprimer l'étudiant " + s.getFirstName() + " " + s.getLastName() + " ?")) {
            return;
        }

        runAsync(() -> {
            studentService.delete(s.getId());
            Platform.runLater(() -> success("Étudiant supprimé avec succès"));
            refreshStudents();
        }, lblStatus);
    }

    @FXML
    public void onRefreshStudents() {
        refreshStudents();
    }

    private void refreshStudents() {
        runAsync(() -> {
            List<StudentDto> list = studentService.getAll();
            Platform.runLater(() -> {
                tblStudents.setItems(FXCollections.observableArrayList(list));
                cbStudents.setItems(FXCollections.observableArrayList(list));
                lblStatus.setText("Étudiants chargés: " + list.size());
            });
        }, lblStatus);
    }

    // =========================
    // Courses Actions
    // =========================
    @FXML
    public void onAddCourse() {
        String title = tfCourseTitle.getText().trim();
        String desc = tfCourseDesc.getText().trim();
        String creditsStr = tfCourseCredits.getText().trim();

        if (title.isEmpty() || creditsStr.isEmpty()) {
            lblStatus.setText("Titre + crédits obligatoires.");
            return;
        }

        int credits;
        try {
            credits = Integer.parseInt(creditsStr);
        } catch (Exception e) {
            lblStatus.setText("Crédits invalide.");
            return;
        }

        runAsync(() -> {
            courseService.create(new CourseDto(title, desc, credits));
            Platform.runLater(() -> {
                tfCourseTitle.clear();
                tfCourseDesc.clear();
                tfCourseCredits.clear();
                lblStatus.setText("Cours créé ✅");
            });
            refreshCourses();
        }, lblStatus);
    }

    @FXML
    public void onRefreshCourses() {
        refreshCourses();
    }

    private void refreshCourses() {
        runAsync(() -> {
            List<CourseDto> list = courseService.getAll();
            Platform.runLater(() -> {
                tblCourses.setItems(FXCollections.observableArrayList(list));
                cbCourses.setItems(FXCollections.observableArrayList(list));
            });
        }, lblStatus);
    }

    @FXML
    public void onUpdateCourse() {
        CourseDto selected = tblCourses.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblStatus.setText("Sélectionne un cours à modifier.");
            return;
        }

        String title = tfCourseTitle.getText().trim();
        String desc = tfCourseDesc.getText().trim();
        String creditsStr = tfCourseCredits.getText().trim();

        if (title.isEmpty() || creditsStr.isEmpty()) {
            lblStatus.setText("Titre + crédits obligatoires.");
            return;
        }
        if (!confirm("Confirmation",
                "Modifier ce cours ?")) {
            return;
        }

        int credits;
        try { credits = Integer.parseInt(creditsStr); }
        catch (Exception e) { lblStatus.setText("Crédits invalide."); return; }

        runAsync(() -> {
            courseService.update(selected.getId(), new CourseDto(title, desc, credits));
            Platform.runLater(() -> lblStatus.setText("Cours modifié ✅"));
            refreshCourses();
        }, lblStatus);
    }

    @FXML
    public void onDeleteCourse() {
        CourseDto c = tblCourses.getSelectionModel().getSelectedItem();
        if (c == null) {
            error("Sélectionne un cours.");
            return;
        }

        if (!confirm("Confirmation",
                "Supprimer le cours " + c.getTitle() + " ?")) {
            return;
        }

        runAsync(() -> {
            courseService.delete(c.getId());
            Platform.runLater(() -> success("Cours supprimé avec succès ✅"));
            refreshCourses();
        }, lblStatus);
    }

    // =========================
    // Enrollment Actions
    // =========================
    @FXML
    public void onEnroll() {
        StudentDto s = cbStudents.getValue();
        CourseDto c = cbCourses.getValue();

        if (s == null || c == null) {
            lblEnrollStatus.setText("Choisis un étudiant et un cours.");
            return;
        }
        if (!confirm("Confirmation",
                "Inscrire " + s.getFirstName() + " au cours " + c.getTitle() + " ?")) {
            return;
        }

        runAsync(() -> {
            enrollmentService.enroll(s.getId(), c.getId());
            Platform.runLater(() -> lblEnrollStatus.setText("Inscription OK ✅"));
            // optionnel: refresh liste après inscription
            onLoadStudentEnrollments();
        }, lblEnrollStatus);
    }

    @FXML
    public void onLoadAllEnrollments() {
        if (tblEnrollments == null) {
            lblEnrollStatus.setText("Table des inscriptions non définie dans le FXML.");
            return;
        }

        runAsync(() -> {
            List<EnrollmentDto> list = enrollmentService.getAll();
            Platform.runLater(() -> {
                tblEnrollments.setItems(FXCollections.observableArrayList(list));
                lblEnrollStatus.setText("Inscriptions: " + list.size());
            });
        }, lblEnrollStatus);
    }

    @FXML
    public void onLoadStudentEnrollments() {
        if (tblEnrollments == null) {
            lblEnrollStatus.setText("Table des inscriptions non définie dans le FXML.");
            return;
        }

        StudentDto s = cbStudents.getValue();
        if (s == null) {
            lblEnrollStatus.setText("Choisis un étudiant.");
            return;
        }

        runAsync(() -> {
            List<EnrollmentDto> all = enrollmentService.getAll();
            List<EnrollmentDto> filtered = all.stream()
                    .filter(e -> e.getStudent() != null
                            && e.getStudent().getId() != null
                            && e.getStudent().getId().equals(s.getId()))
                    .toList();

            Platform.runLater(() -> {
                tblEnrollments.setItems(FXCollections.observableArrayList(filtered));
                lblEnrollStatus.setText("Inscriptions de " + s + " : " + filtered.size());
            });
        }, lblEnrollStatus);
    }

    @FXML
    public void onDeleteEnrollment() {
        if (tblEnrollments == null) {
            lblEnrollStatus.setText("Table des inscriptions non définie dans le FXML.");
            return;
        }

        EnrollmentDto selected = tblEnrollments.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblEnrollStatus.setText("Sélectionne une inscription.");
            return;
        }

        runAsync(() -> {
            enrollmentService.delete(selected.getId());
            Platform.runLater(() -> lblEnrollStatus.setText("Inscription annulée ✅"));
            onLoadAllEnrollments();
        }, lblEnrollStatus);
    }

    // =========================
    // Async helper
    // =========================
    private void runAsync(ThrowingRunnable task, Label label) {
        new Thread(() -> {
            try {
                task.run();
            } catch (Exception e) {
                if (label != null) {
                    Platform.runLater(() -> label.setText(
                            "Erreur: " + e.getClass().getSimpleName() + " - " + String.valueOf(e.getMessage())
                    ));
                }
                e.printStackTrace();
            }
        }).start();
    }

    private boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        ButtonType yes = new ButtonType("Oui", ButtonBar.ButtonData.YES);
        ButtonType no = new ButtonType("Non", ButtonBar.ButtonData.NO);

        alert.getButtonTypes().setAll(yes, no);

        return alert.showAndWait().orElse(no) == yes;
    }

    private void success(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void error(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FunctionalInterface
    interface ThrowingRunnable {
        void run() throws Exception;
    }
}