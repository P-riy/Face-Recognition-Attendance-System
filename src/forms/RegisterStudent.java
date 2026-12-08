package forms;

// Bytedeco Imports - Inki spelling check karein
import org.bytedeco.javacpp.IntPointer;
import org.bytedeco.javacpp.Loader;
import org.bytedeco.openblas.global.openblas;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.MatVector;
import org.bytedeco.opencv.opencv_face.LBPHFaceRecognizer;
import org.bytedeco.opencv.global.opencv_core;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.global.opencv_imgproc;
import org.bytedeco.opencv.opencv_videoio.VideoCapture;


import utility.BDUtility;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class RegisterStudent extends JFrame {
    // UI Components - Inke naam .form file se match hone chahiye
    private JTextField textName, textEmail, textContact;
    private JButton storebutton, Back, capturebutton, btnTrain;
    private JPanel mainPanel;

    // Camera variables
    private VideoCapture capture;
    private Mat frame = new Mat();

    // 1. Database Save Method
    private void saveToDatabase() {
        String name = textName.getText();
        String email = textEmail.getText();
        String contact = textContact.getText();

        if (name.isEmpty() || email.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog( null, "Fields cannot be empty!" );
            return;
        }

        try {
            Connection con = BDUtility.getCon();
            String query = "INSERT INTO student (name, email, contact) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement( query );
            ps.setString( 1, name );
            ps.setString( 2, email );
            ps.setString( 3, contact );

            ps.executeUpdate();
            JOptionPane.showMessageDialog( null, "Student data saved!" );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog( null, "DB Error: " + ex.getMessage() );
        }
    }

    // 2. Training Method
    public void trainData() {
        try {
            File root = new File( "training_data" );
            if (!root.exists()) root.mkdirs();

            File[] files = root.listFiles( (dir, name) -> name.toLowerCase().endsWith( ".jpg" ) );

            if (files == null || files.length == 0) {
                JOptionPane.showMessageDialog( this, "No photos found in training_data!" );
                return;
            }

            MatVector images = new MatVector( files.length );
            int[] labelsArray = new int[files.length];
            int counter = 0;

            for (File f : files) {
                Mat img = opencv_imgcodecs.imread( f.getAbsolutePath(), opencv_imgcodecs.IMREAD_GRAYSCALE );
                if (img.empty()) continue;

                String idStr = f.getName().split( "\\." )[0];
                int id = Integer.parseInt( idStr );

                images.put( counter, img );
                labelsArray[counter] = id;
                counter++;
            }

            Mat labels = new Mat( new IntPointer( labelsArray ) );
            LBPHFaceRecognizer recognizer = LBPHFaceRecognizer.create();
            recognizer.train( images, labels );
            recognizer.save( "training_data/classifier.yml" );

            JOptionPane.showMessageDialog( this, "Training Complete!" );

        } catch (Exception e) {
            JOptionPane.showMessageDialog( this, "Error: " + e.getMessage() );
        }
    }

    public RegisterStudent() {
        // Essential: Library load karna
        try {
            // Native libraries load karne ka sahi rasta
            Loader.load( opencv_core.class );
            Loader.load( openblas.class );
        } catch (Throwable t) {
            // Ye line error ko console par print karegi
            t.printStackTrace();
        }

        $$$setupUI$$$();
        setContentPane( mainPanel );
        setTitle( "Register Student" );
        setSize( 500, 600 );
        setLocationRelativeTo( null );
        setDefaultCloseOperation( JFrame.DISPOSE_ON_CLOSE );

        capture = new VideoCapture( 0 );

        capturebutton.addActionListener( e -> {
            String id = textContact.getText();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog( null, "Enter Contact first!" );
                return;
            }

            if (capture.read( frame )) {
                Mat gray = new Mat();
                opencv_imgproc.cvtColor( frame, gray, opencv_imgproc.COLOR_BGR2GRAY );
                String fileName = "training_data/" + id + ".1.jpg";
                opencv_imgcodecs.imwrite( fileName, gray );
                JOptionPane.showMessageDialog( null, "Photo Saved!" );
            }
        } );

        btnTrain.addActionListener( e -> trainData() );
        storebutton.addActionListener( e -> saveToDatabase() );
        Back.addActionListener( e -> {
            if (capture != null) capture.release();
            new Dashboard().setVisible( true );
            this.dispose();
        } );
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        mainPanel = new JPanel();
        mainPanel.setLayout( new GridBagLayout() );
        final JLabel label1 = new JLabel();
        label1.setHorizontalAlignment( 2 );
        label1.setText( "Name" );
        GridBagConstraints gbc;
        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets( 10, 10, 10, 10 );
        mainPanel.add( label1, gbc );
        textName = new JTextField();
        textName.setColumns( 20 );
        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets( 10, 10, 10, 10 );
        mainPanel.add( textName, gbc );
        final JLabel label2 = new JLabel();
        label2.setHorizontalAlignment( 2 );
        label2.setText( "Email" );
        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets( 10, 10, 10, 10 );
        mainPanel.add( label2, gbc );
        textEmail = new JTextField();
        textEmail.setColumns( 20 );
        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets( 10, 10, 10, 10 );
        mainPanel.add( textEmail, gbc );
        textContact = new JTextField();
        textContact.setColumns( 20 );
        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets( 10, 10, 10, 10 );
        mainPanel.add( textContact, gbc );
        storebutton = new JButton();
        storebutton.setBackground( new Color( -16738816 ) );
        storebutton.setText( "Store" );
        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets( 10, 10, 10, 10 );
        mainPanel.add( storebutton, gbc );
        Back = new JButton();
        Back.setBackground( new Color( -16738816 ) );
        Back.setText( "Back To Dashboard" );
        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets( 10, 10, 10, 10 );
        mainPanel.add( Back, gbc );
        final JLabel label3 = new JLabel();
        label3.setHorizontalAlignment( 2 );
        label3.setText( "Contact" );
        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets( 10, 10, 10, 10 );
        mainPanel.add( label3, gbc );
        capturebutton = new JButton();
        capturebutton.setText( "Capture" );
        capturebutton.setToolTipText( "Click here to take student photo" );
        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add( capturebutton, gbc );
        btnTrain = new JButton();
        btnTrain.setBackground( new Color( -1755974 ) );
        btnTrain.setText( "Train" );
        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add( btnTrain, gbc );
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return mainPanel;
    }

}