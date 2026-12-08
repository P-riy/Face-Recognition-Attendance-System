package forms;

import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.global.opencv_imgproc;
import org.bytedeco.opencv.opencv_face.LBPHFaceRecognizer;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;
import org.bytedeco.opencv.opencv_videoio.VideoCapture;
import javax.swing.*;
import java.io.File;
import java.nio.IntBuffer;
import static org.bytedeco.opencv.global.opencv_core.*;

public class TrainSystem extends JFrame {
    private String folderPath = "C:\\MyProjects\\AttendanceSystem\\training_data\\";

    public TrainSystem() {
        // Folder check karein
        File directory = new File(folderPath);
        if (!directory.exists()) directory.mkdirs();

        JButton btnCapture = new JButton("Capture & Train Student Face");
        btnCapture.addActionListener(e -> {
            String studentID = JOptionPane.showInputDialog("Enter Student ID (Numbers only):");
            if (studentID != null && !studentID.isEmpty()) {
                startCapture(studentID);
            }
        });

        add(btnCapture);
        setSize(300, 200);
        setLocationRelativeTo(null);
    }

    // 1. Photos Capture Karne ka Logic
    private void startCapture(String id) {
        VideoCapture capture = new VideoCapture(0);
        Mat frame = new Mat();
        CascadeClassifier faceDetector = new CascadeClassifier("haarcascade_frontalface_default.xml");
        int count = 0;

        while (count < 50) { // 50 photos kaafi hain
            if (capture.read(frame)) {
                RectVector faces = new RectVector();
                faceDetector.detectMultiScale(frame, faces);

                for (long i = 0; i < faces.size(); i++) {
                    count++;
                    Rect rect = faces.get(i);
                    Mat face = new Mat(frame, rect);
                    opencv_imgproc.cvtColor(face, face, opencv_imgproc.COLOR_BGR2GRAY);

                    // Photo save karein: Example "1.1.jpg", "1.2.jpg"
                    String fileName = folderPath + id + "." + count + ".jpg";
                    opencv_imgcodecs.imwrite(fileName, face);
                    System.out.println("Captured: " + count);
                }
            }
        }
        capture.release();
        JOptionPane.showMessageDialog(this, "Capture Done! Now Training...");
        generateModel();
    }

    // 2. Model Generate Karne ka Logic
    private void generateModel() {
        File root = new File(folderPath);
        File[] files = root.listFiles();

        MatVector images = new MatVector(files.length);
        Mat labels = new Mat(files.length, 1, CV_32SC1);
        IntBuffer labelsBuf = labels.createBuffer();

        int counter = 0;
        for (File f : files) {
            Mat img = opencv_imgcodecs.imread(f.getAbsolutePath(), opencv_imgcodecs.IMREAD_GRAYSCALE);
            // File name se ID nikalna (e.g., "1.1.jpg" se 1 nikalna)
            int id = Integer.parseInt(f.getName().split("\\.")[0]);

            images.put(counter, img);
            labelsBuf.put(counter, id);
            counter++;
        }

        LBPHFaceRecognizer recognizer = LBPHFaceRecognizer.create();
        recognizer.train(images, labels);
        recognizer.save("C:\\MyProjects\\AttendanceSystem\\trained_model.yml");

        JOptionPane.showMessageDialog(this, "Training Complete! Model Saved.");
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TrainSystem().setVisible(true);
        });
    }
}
