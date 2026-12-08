package forms;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import com.toedter.calendar.JDateChooser;
import utility.BDUtility;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ViewReports extends JFrame {

    private JPanel mainPanel;
    private JTable tableReports;
    private JButton searchButton;
    private JDateChooser JDateChooser1;
    private JButton export;

    private void createUIComponents() {
        JDateChooser1 = new JDateChooser();
        JDateChooser1.setDateFormatString( "yyyy-MM-dd" );
    }

    public ViewReports() {

        $$$setupUI$$$();

        setContentPane( mainPanel );
        setTitle( "Attendance Report" );
        setSize( 1000, 600 );
        setLocationRelativeTo( null );
        setDefaultCloseOperation( JFrame.DISPOSE_ON_CLOSE );

        // SEARCH BUTTON
        searchButton.addActionListener( e -> {

            if (JDateChooser1.getDate() == null) {
                JOptionPane.showMessageDialog(
                        this, "Please select a date!"
                );
                return;
            }

            String date = new SimpleDateFormat( "yyyy-MM-dd" )
                    .format( JDateChooser1.getDate() );

            String query =
                    "SELECT s.id, s.name, a.status " +
                            "FROM student s " +
                            "JOIN attendance a ON s.id = a.user_id " +
                            "WHERE a.date = ?";

            DefaultTableModel model = new DefaultTableModel(
                    new String[]{"ID", "Name", "Status"}, 0
            );

            try (Connection con = BDUtility.getCon()) {

                if (con == null) {
                    JOptionPane.showMessageDialog(
                            this, "Database Connection Failed!"
                    );
                    return;
                }

                try (PreparedStatement pst =
                             con.prepareStatement( query )) {

                    pst.setString( 1, date );

                    try (ResultSet rs = pst.executeQuery()) {

                        while (rs.next()) {

                            model.addRow( new Object[]{
                                    rs.getInt( "id" ),
                                    rs.getString( "name" ),
                                    rs.getString( "status" )
                            } );
                        }
                    }
                }

                tableReports.setModel( model );

                if (model.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(
                            this,
                            "No record found for this date."
                    );
                }

            } catch (Exception ex) {

                ex.printStackTrace();

                JOptionPane.showMessageDialog(
                        this,
                        "Search Error: " + ex.getMessage()
                );
            }
        } );

        // EXPORT PDF BUTTON
        export.addActionListener( e -> {

            if (tableReports.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                        this, "No data available to export!"
                );
                return;
            }

            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle( "Save Attendance Report" );

            if (chooser.showSaveDialog( this )
                    == JFileChooser.APPROVE_OPTION) {

                String path = chooser.getSelectedFile()
                        .getAbsolutePath();

                if (!path.toLowerCase().endsWith( ".pdf" )) {
                    path += ".pdf";
                }

                Document document = new Document();

                try {

                    PdfWriter.getInstance(
                            document,
                            new FileOutputStream( path )
                    );

                    document.open();

                    document.add(
                            new Paragraph( "Attendance Report" )
                    );

                    document.add(
                            new Paragraph(
                                    "Generated on: " +
                                            new SimpleDateFormat( "yyyy-MM-dd" )
                                                    .format( new Date() )
                            )
                    );

                    document.add( new Paragraph( " " ) );

                    int columns = tableReports.getColumnCount();

                    PdfPTable pdfTable = new PdfPTable( columns );

                    // Headers
                    for (int i = 0; i < columns; i++) {
                        pdfTable.addCell(
                                tableReports.getColumnName( i )
                        );
                    }

                    // Table Data
                    for (int i = 0;
                         i < tableReports.getRowCount(); i++) {

                        for (int j = 0; j < columns; j++) {

                            Object value =
                                    tableReports.getValueAt( i, j );

                            pdfTable.addCell(
                                    value == null
                                            ? ""
                                            : value.toString()
                            );
                        }
                    }

                    document.add( pdfTable );
                    document.close();

                    JOptionPane.showMessageDialog(
                            this,
                            "PDF Generated Successfully!\n" + path
                    );

                } catch (Exception ex) {

                    ex.printStackTrace();

                    if (document.isOpen()) {
                        document.close();
                    }

                    JOptionPane.showMessageDialog(
                            this,
                            "Export Error: " + ex.getMessage()
                    );
                }
            }
        } );
    }

    public static void main(String[] args) {

        EventQueue.invokeLater( () ->
                new ViewReports().setVisible( true )
        );
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        createUIComponents();
        mainPanel = new JPanel();
        mainPanel.setLayout( new GridLayoutManager( 6, 1, new Insets( 0, 0, 0, 0 ), -1, -1 ) );
        final JScrollPane scrollPane1 = new JScrollPane();
        scrollPane1.setBackground( new Color( -1 ) );
        mainPanel.add( scrollPane1, new GridConstraints( 0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false ) );
        tableReports = new JTable();
        tableReports.setBackground( new Color( -14645045 ) );
        tableReports.setForeground( new Color( -1 ) );
        tableReports.setGridColor( new Color( -1644826 ) );
        tableReports.setIntercellSpacing( new Dimension( 5, 5 ) );
        tableReports.setShowVerticalLines( true );
        scrollPane1.setViewportView( tableReports );
        final Spacer spacer1 = new Spacer();
        mainPanel.add( spacer1, new GridConstraints( 5, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_VERTICAL, 1, GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false ) );
        mainPanel.add( JDateChooser1, new GridConstraints( 1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false ) );
        final Spacer spacer2 = new Spacer();
        mainPanel.add( spacer2, new GridConstraints( 4, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false ) );
        final JPanel panel1 = new JPanel();
        panel1.setLayout( new FlowLayout( FlowLayout.CENTER, 5, 5 ) );
        mainPanel.add( panel1, new GridConstraints( 2, 0, 2, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false ) );
        searchButton = new JButton();
        searchButton.setHorizontalAlignment( 2 );
        searchButton.setText( "search Attendance" );
        panel1.add( searchButton );
        export = new JButton();
        export.setHorizontalAlignment( 4 );
        export.setText( "Export PDF" );
        panel1.add( export );
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return mainPanel;
    }

}