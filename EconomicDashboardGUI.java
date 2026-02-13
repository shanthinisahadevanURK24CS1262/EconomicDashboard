import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/* =====================================
   MAIN FRAME CLASS
   ===================================== */
public class EconomicDashboardGUI extends JFrame {

    private List<EconomicData> dataList;
    private JTextField yearField;
    private JTextArea resultArea;

    public EconomicDashboardGUI() {
        setTitle("Economic Dashboard");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Sample Data (2018 - 2025)
        dataList = new ArrayList<>();
        dataList.add(new EconomicData(2018, 6.8, 3.5, 5.2));
        dataList.add(new EconomicData(2019, 7.0, 4.0, 5.0));
        dataList.add(new EconomicData(2020, -2.0, 6.2, 8.5));
        dataList.add(new EconomicData(2021, 8.5, 5.5, 6.0));
        dataList.add(new EconomicData(2022, 7.2, 4.8, 5.3));
        dataList.add(new EconomicData(2023, 6.9, 5.2, 5.8));
        dataList.add(new EconomicData(2024, 7.5, 4.6, 5.1));
        dataList.add(new EconomicData(2025, 7.8, 4.3, 4.9));

        // Top Panel (Input Section)
        JPanel topPanel = new JPanel();
        topPanel.setBorder(BorderFactory.createTitledBorder("Search Economic Data"));

        yearField = new JTextField(10);
        JButton searchBtn = new JButton("Search");

        topPanel.add(new JLabel("Enter Year: "));
        topPanel.add(yearField);
        topPanel.add(searchBtn);

        add(topPanel, BorderLayout.NORTH);

        // Graph Panel
        add(new GraphPanel(dataList), BorderLayout.CENTER);

        // Result Area
        resultArea = new JTextArea(5, 30);
        resultArea.setEditable(false);
        resultArea.setBorder(BorderFactory.createTitledBorder("Year Information"));
        add(resultArea, BorderLayout.SOUTH);

        // Button Action
        searchBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchYear();
            }
        });
    }

    // Search Logic
    private void searchYear() {
        try {
            int year = Integer.parseInt(yearField.getText());
            boolean found = false;

            for (EconomicData data : dataList) {
                if (data.year == year) {
                    resultArea.setText(
                            "Year: " + data.year + "\n" +
                            "GDP Growth: " + data.gdp + "%\n" +
                            "Inflation: " + data.inflation + "%\n" +
                            "Unemployment: " + data.unemployment + "%"
                    );
                    found = true;
                    break;
                }
            }

            if (!found) {
                resultArea.setText("No data available for year " + year);
            }

        } catch (NumberFormatException ex) {
            resultArea.setText("Please enter a valid year.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new EconomicDashboardGUI().setVisible(true);
        });
    }
}


/* =====================================
   DATA CLASS
   ===================================== */
class EconomicData implements Serializable {

    int year;
    double gdp;
    double inflation;
    double unemployment;

    public EconomicData(int year, double gdp, double inflation, double unemployment) {
        this.year = year;
        this.gdp = gdp;
        this.inflation = inflation;
        this.unemployment = unemployment;
    }
}


/* =====================================
   GRAPH PANEL CLASS
   ===================================== */
class GraphPanel extends JPanel {

    private List<EconomicData> dataList;
    private int padding = 60;

    public GraphPanel(List<EconomicData> dataList) {
        this.dataList = dataList;
        setBackground(Color.WHITE);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        int width = getWidth();
        int height = getHeight();

        double minGDP = Double.MAX_VALUE;
        double maxGDP = Double.MIN_VALUE;

        for (EconomicData data : dataList) {
            minGDP = Math.min(minGDP, data.gdp);
            maxGDP = Math.max(maxGDP, data.gdp);
        }

        double yScale = (height - 2 * padding) / (maxGDP - minGDP);
        double xScale = (width - 2 * padding) / (dataList.size() - 1);

        // Draw axes
        g2.setColor(Color.BLACK);
        g2.drawLine(padding, height - padding, width - padding, height - padding);
        g2.drawLine(padding, padding, padding, height - padding);

        // Draw GDP line
        g2.setColor(Color.BLUE);

        for (int i = 0; i < dataList.size() - 1; i++) {
            int x1 = (int)(padding + i * xScale);
            int y1 = (int)(height - padding - (dataList.get(i).gdp - minGDP) * yScale);

            int x2 = (int)(padding + (i + 1) * xScale);
            int y2 = (int)(height - padding - (dataList.get(i + 1).gdp - minGDP) * yScale);

            g2.drawLine(x1, y1, x2, y2);
        }

        // Year labels
        g2.setColor(Color.BLACK);
        for (int i = 0; i < dataList.size(); i++) {
            int x = (int)(padding + i * xScale);
            g2.drawString(String.valueOf(dataList.get(i).year),
                    x - 10, height - padding + 20);
        }
    }
}
