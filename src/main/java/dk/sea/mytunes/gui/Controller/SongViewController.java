package dk.sea.mytunes.gui.Controller;

import dk.sea.mytunes.be.Song;
import dk.sea.mytunes.bll.util.FileSaver;
import dk.sea.mytunes.gui.ErrorDisplay;
import dk.sea.mytunes.gui.Model.SongModel;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

public class SongViewController {
    @FXML private Label lblHeading;
    @FXML private TextField txtTitle;
    @FXML private TextField txtArtist;
    @FXML private TextField txtCategory;
    @FXML private TextField txtTime;
    @FXML private TextField txtFilePath;

    private boolean isAddMode;
    private Song selectedSong;
    private SongModel songModel;
    private long songDurationInMilliseconds;
    private File pendingAudioFile;

    public void onChooseClick(ActionEvent actionEvent) {
        File selectedFile = chooseAudioFile(actionEvent);

        if (selectedFile == null) {
            return;
        }

        pendingAudioFile = selectedFile;
        txtFilePath.setText("data/" + selectedFile.getName());

        loadAudioDuration(selectedFile);
    }

    private File chooseAudioFile(ActionEvent actionEvent) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Audio File");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Audio Files", "*.wav", "*.mp3"
                )
        );
        File dataDir = new File("data");

        if (dataDir.exists()) {
            fileChooser.setInitialDirectory(dataDir);
        }
        Window window = ((Node) actionEvent.getSource())
                .getScene().getWindow();

        return fileChooser.showOpenDialog(window);
    }

    private void loadAudioDuration(File file) {
        txtTime.setText("Loading...");
        FileSaver.getDurationInMilliseconds(file, milliseconds -> {
            songDurationInMilliseconds = milliseconds;
            txtTime.setText(formatMilliseconds(milliseconds));
        });
    }

    public void onCancelClick(ActionEvent actionEvent) {
        closeWindow(actionEvent);
    }

    public void onSaveClick(ActionEvent actionEvent) {
        if (!validateFields()) {
            ErrorDisplay.displayError(
                    new IllegalArgumentException("Please fill in all song fields.")
            );
            return;
        }

        try {
            String filePath = getFilePath();

            if (isAddMode && !createSong(filePath)) {
                return;
            }
            if (!isAddMode) {
                updateSong(filePath);
            }

            closeWindow(actionEvent);

        } catch (SQLException | IOException e) {
            ErrorDisplay.displayError(e);
        }
    }

    private String getFilePath() throws IOException {
        if (pendingAudioFile != null) {
            return FileSaver.copyFileToDataDir(pendingAudioFile);
        }

        if (!isAddMode) {
            return selectedSong.getFilePath();
        }

        return "";
    }

    private boolean createSong(String filePath) throws SQLException, IOException {
        Song song = new Song(
                txtTitle.getText().trim(),
                txtArtist.getText().trim(),
                txtCategory.getText().trim(),
                songDurationInMilliseconds,
                filePath
        );

        return songModel.createSong(song) != null;
    }

    private void updateSong(String filePath) throws SQLException, IOException {
        selectedSong.setTitle(txtTitle.getText().trim());
        selectedSong.setArtist(txtArtist.getText().trim());
        selectedSong.setCategory(txtCategory.getText().trim());
        selectedSong.setDuration(songDurationInMilliseconds);
        selectedSong.setFilePath(filePath);

        songModel.updateSong(selectedSong);
    }

    private boolean validateFields() {
        return !txtTitle.getText().isBlank() &&
                !txtArtist.getText().isBlank() &&
                !txtCategory.getText().isBlank() &&
                !txtTime.getText().isBlank() &&
                !txtFilePath.getText().isBlank();
    }

    private void closeWindow(ActionEvent actionEvent) {
        Node node = (Node) actionEvent.getSource();
        Stage stage = (Stage) node.getScene().getWindow();
        stage.close();
    }

    /**
     * Configures the dialog for either creating or editing a song and initializes the UI fields.
     *
     * @param isAddMode {@code true} to create a new song, {@code false} to edit an existing one
     * @param selectedSong the playlist to edit, or {@code null} when creating a new playlist
     * @param songModel the model used to persist playlist changes.
     */
    public void setContext(boolean isAddMode, Song selectedSong, SongModel songModel) {
        this.isAddMode = isAddMode;
        this.selectedSong = selectedSong;
        this.songModel = songModel;

        if (isAddMode) {
            lblHeading.setText("New Song");
        } else {
            lblHeading.setText("Edit Song");
            txtTitle.setText(selectedSong.getTitle());
            txtArtist.setText(selectedSong.getArtist());
            txtCategory.setText(selectedSong.getCategory());
            txtFilePath.setText(selectedSong.getFilePath());
            this.songDurationInMilliseconds = selectedSong.getDuration();
            txtTime.setText(formatMilliseconds(songDurationInMilliseconds));
        }
    }
    private String formatMilliseconds(long milliseconds) {
        long minutes = milliseconds / 60000;
        long seconds = (milliseconds % 60000) / 1000;
        long millis = milliseconds % 1000;

        return String.format("%d:%02d.%03d", minutes, seconds, millis);
    }
}