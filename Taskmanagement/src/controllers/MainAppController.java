/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import models.Task;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class MainAppController {

    @FXML private TextField titleField;
    @FXML private ComboBox<String> statusBox;
    @FXML private TextField addedByField;
    @FXML private DatePicker datePicker;

    @FXML private TableView<Task> taskTable;
    @FXML private TableColumn<Task, Integer> colId;
    @FXML private TableColumn<Task, String> colTitle;
    @FXML private TableColumn<Task, String> colStatus;
    @FXML private TableColumn<Task, String> colUser;
    @FXML private TableColumn<Task, String> colDate;

    @FXML private Label totalLabel;
    @FXML private Label openLabel;
    @FXML private Label closedLabel;

    @FXML private TextField userSearchField;

    private List<Task> tasks = new ArrayList<>();
    private int idCounter = 1;

    @FXML
    public void initialize() {

        // ComboBox
        statusBox.getItems().addAll("open", "closed");

        // Table Columns
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colUser.setCellValueFactory(new PropertyValueFactory<>("addedBy"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        // Load data
        loadFromCSV();
        taskTable.getItems().addAll(tasks);

        updateStats();
    }

    //  ADD TASK
    @FXML
    public void addTask() {

        String title = titleField.getText().trim();
        String status = statusBox.getValue();
        String user = addedByField.getText().trim();
        String date = (datePicker.getValue() != null)
                ? datePicker.getValue().toString()
                : "";

        if (title.isEmpty() || status == null || user.isEmpty() || date.isEmpty()) {
            showAlert("Please fill all fields!");
            return;
        }

        Task task = new Task(idCounter++, title, status, user, date);

        tasks.add(task);
        taskTable.getItems().add(task);

        saveToCSV(task);
        updateStats();
        clearFields();
    }

    //  UPDATE STATS
    private void updateStats() {

        totalLabel.setText(String.valueOf(tasks.size()));

        long open = tasks.stream()
                .filter(t -> t.getStatus().equalsIgnoreCase("open"))
                .count();

        long closed = tasks.stream()
                .filter(t -> t.getStatus().equalsIgnoreCase("closed"))
                .count();

        openLabel.setText(String.valueOf(open));
        closedLabel.setText(String.valueOf(closed));
    }

    // LOAD CSV
    private void loadFromCSV() {

        try (BufferedReader br = new BufferedReader(
                new FileReader("src/data/taskData.csv"))) {

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                Task t = new Task(
                        Integer.parseInt(data[0]),
                        data[1],
                        data[2],
                        data[3],
                        data[4]
                );

                tasks.add(t);

                idCounter = Math.max(idCounter, t.getId() + 1);
            }

        } catch (Exception e) {
            System.out.println("No CSV file found.");
        }
    }

    // SAVE CSV
    private void saveToCSV(Task t) {

        try (PrintWriter pw = new PrintWriter(
                new FileWriter("src/data/taskData.csv", true))) {

            pw.println(
                    t.getId() + "," +
                    t.getTitle() + "," +
                    t.getStatus() + "," +
                    t.getAddedBy() + "," +
                    t.getDate()
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // TOP USER
    @FXML
    public void showTopUser() {

        if (tasks.isEmpty()) {
            showAlert("No tasks available!");
            return;
        }

        Map<String, Integer> map = new HashMap<>();

        for (Task t : tasks) {
            map.put(t.getAddedBy(),
                    map.getOrDefault(t.getAddedBy(), 0) + 1);
        }

        String topUser = Collections.max(
                map.entrySet(),
                Map.Entry.comparingByValue()
        ).getKey();

        showAlert("Top User: " + topUser);
    }

    // EARLIEST 4
    @FXML
    public void showEarliest() {

        List<Task> list = tasks.stream()
                .sorted(Comparator.comparing(Task::getDate))
                .limit(4)
                .collect(Collectors.toList());

        taskTable.getItems().setAll(list);
    }

    // FILTER (a + 7 letters)
    @FXML
    public void filterTasks() {

        List<Task> list = tasks.stream()
                .filter(t -> t.getTitle().toLowerCase().startsWith("a")
                        && t.getTitle().length() == 7)
                .collect(Collectors.toList());

        taskTable.getItems().setAll(list);
    }

    //  COUNT USER TASKS
    @FXML
    public void countUserTasks() {

        String user = userSearchField.getText().trim();

        if (user.isEmpty()) {
            showAlert("Enter username!");
            return;
        }

        long count = tasks.stream()
                .filter(t -> t.getAddedBy().equalsIgnoreCase(user))
                .count();

        showAlert("Tasks by " + user + ": " + count);
    }

    //  MENU
    @FXML
    public void exitApp() {
        System.exit(0);
    }

    @FXML
    public void showAbout() {
        showAlert("Task Management System\nJavaFX Project");
    }

    private void clearFields() {
        titleField.clear();
        addedByField.clear();
        statusBox.setValue(null);
        datePicker.setValue(null);
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.show();
    }
}