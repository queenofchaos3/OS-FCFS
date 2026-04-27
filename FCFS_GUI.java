import java.awt.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class Call {
    int id, arrivalTime, duration, startTime, completionTime, waitingTime;

    Call(int id, int arrivalTime, int duration) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.duration = duration;
    }
}

public class FCFS_GUI extends JFrame {

    private JTextField arrivalField, durationField;
    private DefaultTableModel model;
    private java.util.List<Call> calls = new ArrayList<>();
    private int callCounter = 1;

    public FCFS_GUI() {
        setTitle("FCFS Scheduling Simulator");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 🔹 Top Panel (Input)
        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("Arrival Time:"));
        arrivalField = new JTextField(5);
        inputPanel.add(arrivalField);

        inputPanel.add(new JLabel("Duration:"));
        durationField = new JTextField(5);
        inputPanel.add(durationField);

        JButton addButton = new JButton("Add Call");
        inputPanel.add(addButton);

        JButton runButton = new JButton("Run FCFS");
        inputPanel.add(runButton);

        add(inputPanel, BorderLayout.NORTH);

        // 🔹 Table
        String[] columns = {"ID", "AT", "BT", "ST", "CT", "WT"};
        model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 🔹 Bottom Panel (Average)
        JLabel avgLabel = new JLabel("Average Waiting Time: ");
        avgLabel.setFont(new Font("Arial", Font.BOLD, 14));
        add(avgLabel, BorderLayout.SOUTH);

        // 🔹 Add Call Button Logic
        addButton.addActionListener(e -> {
            try {
                int at = Integer.parseInt(arrivalField.getText());
                int bt = Integer.parseInt(durationField.getText());

                Call c = new Call(callCounter++, at, bt);
                calls.add(c);

                model.addRow(new Object[]{c.id, at, bt, "-", "-", "-"});

                arrivalField.setText("");
                durationField.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Input!");
            }
        });

        // 🔹 Run FCFS Logic
        runButton.addActionListener(e -> {
            if (calls.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No calls to process!");
                return;
            }

            // Sort by arrival time
            calls.sort(Comparator.comparingInt(c -> c.arrivalTime));

            int currentTime = 0;
            int totalWT = 0;

            // Clear table
            model.setRowCount(0);

            for (Call c : calls) {
                if (currentTime < c.arrivalTime) {
                    currentTime = c.arrivalTime;
                }

                c.startTime = currentTime;
                c.waitingTime = c.startTime - c.arrivalTime;
                c.completionTime = c.startTime + c.duration;

                currentTime = c.completionTime;
                totalWT += c.waitingTime;

                model.addRow(new Object[]{
                        c.id,
                        c.arrivalTime,
                        c.duration,
                        c.startTime,
                        c.completionTime,
                        c.waitingTime
                });
            }

            double avgWT = (double) totalWT / calls.size();
            avgLabel.setText("Average Waiting Time: " + String.format("%.2f", avgWT));
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        new FCFS_GUI();
    }
}