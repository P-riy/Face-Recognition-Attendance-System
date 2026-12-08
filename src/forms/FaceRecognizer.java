package forms;

import org.bytedeco.opencv.opencv_core.Point;
import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.global.opencv_imgproc;
import org.bytedeco.opencv.opencv_face.LBPHFaceRecognizer;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;
import org.bytedeco.opencv.opencv_videoio.VideoCapture;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.bytedeco.javacv.OpenCVFrameConverter;
import org.bytedeco.javacv.Frame;
import java.sql.*;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import utility.BDUtility;
import java.util.HashSet;
import java.util.Set;


public class FaceRecognizer extends JFrame {
    private Dashboard dashboard;
    private LBPHFaceRecognizer recognizer;
    private JLabel cameraScreen;
    private VideoCapture capture;
    private boolean attendanceMarked = false;
    private CascadeClassifier faceDetector;
    private Mat frame;
    private volatile boolean running = true;
    private Set<Integer> markedIds = new HashSet<>(); // Un IDs ko yaad rakhne ke liye jinki attendance lag gayi

    public FaceRecognizer(Dashboard db) {
        this.dashboard = db;

        // 1. Model Load Karein
        try {
            recognizer = LBPHFaceRecognizer.create();
            // Path confirm karein (Aapke project folder ka sahi path)
            recognizer.read("C:\\MyProjects\\AttendanceSystem\\trained_model.yml");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: Trained model nahi mila! Pehle Training karein.");
        }

        // 2. Face Detector (HaarCascade) Load Karein
        faceDetector = new CascadeClassifier("C:\\MyProjects\\haarcascade_frontalface_default.xml");
        if (faceDetector.empty()) {
            JOptionPane.showMessageDialog(null, "Error: HaarCascade file load nahi hui!");
        }

        // 3. UI Setup
        setTitle("Face Recognition Attendance System");
        setSize(800, 650);
        setLayout(new BorderLayout());

        cameraScreen = new JLabel();
        cameraScreen.setHorizontalAlignment(JLabel.CENTER);
        add(cameraScreen, BorderLayout.CENTER);

        JButton btnClose = new JButton("Close Camera");
        btnClose.setFont(new Font("Tahoma", Font.BOLD, 14));
        btnClose.addActionListener(e -> closeCamera());
        add(btnClose, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                closeCamera();
            }
        });

        setVisible(true);
        startCamera();
    }

    private void startCamera() {
        new Thread(() -> {
            capture = new VideoCapture(0);
            frame = new Mat();

            if (!capture.isOpened()) {
                JOptionPane.showMessageDialog(this, "Webcam start nahi ho raha!");
                return;
            }

            OpenCVFrameConverter.ToMat converterToMat = new OpenCVFrameConverter.ToMat();
            Java2DFrameConverter converterToImage = new Java2DFrameConverter();

            while (running && capture.read(frame)) {
                if (frame.empty()) continue;

                Mat grayFrame = new Mat();
                opencv_imgproc.cvtColor(frame, grayFrame, opencv_imgproc.COLOR_BGR2GRAY);
                opencv_imgproc.equalizeHist(grayFrame, grayFrame);

                RectVector faces = new RectVector();
                faceDetector.detectMultiScale(grayFrame, faces, 1.1, 7, 0, new Size(100, 100), new Size(500, 500));

                for (long i = 0; i < faces.size(); i++) {
                    Rect rect = faces.get(i);
                    Mat faceMat = new Mat(grayFrame, rect);

                    int[] label = new int[1];
                    double[] confidence = new double[1];
                    recognizer.predict(faceMat, label, confidence);

                    String displayName = "Unknown";
                    Scalar color = new Scalar(0, 0, 255, 0); // Default Red

                    if (confidence[0] < 110) {
                        int id = label[0];
                        String studentName = handleAttendanceLogic(id);

                        if (!studentName.equals("Unknown")) {
                            displayName = studentName + " (" + (int)confidence[0] + ")";
                            color = new Scalar(0, 255, 0, 0); // Green
                        }
                    }

                    // Rectangle aur Text draw karein
                    opencv_imgproc.rectangle(frame, rect, color, 2, 0, 0);
                    opencv_imgproc.putText(frame, displayName, new Point(rect.x(), rect.y() - 10),
                            opencv_imgproc.FONT_HERSHEY_PLAIN, 1.5, color, 2, 0, false);
                }

                Frame convertedFrame = converterToMat.convert(frame);
                BufferedImage bim = converterToImage.convert(convertedFrame);
                if (bim != null) {
                    cameraScreen.setIcon(new ImageIcon(bim));
                }

                try { Thread.sleep(30); } catch (InterruptedException ex) {}
            }
            capture.release();
        }).start();
    }

    private String handleAttendanceLogic(int id) {
        String studentName = "Unknown";
        try (Connection con = BDUtility.getCon()) {
            String sql = "SELECT name FROM student WHERE id = ?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                studentName = rs.getString( "name" );

                // Agar is ID ki attendance abhi tak nahi lagi hai
                if (!markedIds.contains( id )) {
                    markAttendanceInDatabase( id, studentName );
                    markedIds.add( id ); // ID ko set mein daal dein
                    final String name = studentName;
                    SwingUtilities.invokeLater( () -> {

                        // User ko batane ke liye ek popup (Optional)
                        JOptionPane.showMessageDialog( null, "Attendance Marked for: " + name );
                    } );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return studentName;
    }

    private void markAttendanceInDatabase(int studentId, String name) {
        try (Connection con = BDUtility.getCon()) {
            String query = "INSERT INTO attendance (user_id, user_name , date, time , status)"+ " VALUES (?, ?, CURDATE(),CURTIME(), 'Present') " +
                    "ON DUPLICATE KEY UPDATE status='Present'";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, studentId);
            ps.setString( 2, name );
            ps.executeUpdate();

            System.out.println("Attendance Marked: " + name);
        } catch (Exception e) {
            System.out.println("DB Error: " + e.getMessage());
        }
    }

    private void closeCamera() {
        running = false;
        this.dispose();
    }
}