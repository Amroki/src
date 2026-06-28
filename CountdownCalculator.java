import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.*;
import java.time.format.DateTimeFormatter;
// this class implements a countdown calculator that computes the time remaining until a specified target date and time. It uses Java Swing for the user interface and Java Time API for date and time calculations.
public class CountdownCalculator {
    private JFrame frame;
    private JSpinner dateSpinner;
    private JLabel resultLabel;
    private Timer timer;

    public CountdownCalculator() {
        frame = new JFrame("Countdown Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(480, 200);
        frame.setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        // Spinner for date/time selection
        SpinnerDateModel model = new SpinnerDateModel();
        dateSpinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd HH:mm:ss");
        dateSpinner.setEditor(editor);
        dateSpinner.setValue(java.util.Date.from(ZonedDateTime.now().plusDays(1).toInstant()));

        top.add(new JLabel("Target (yyyy-MM-dd HH:mm:ss):"));
        top.add(dateSpinner);

        JButton startBtn = new JButton("Start");
        JButton stopBtn = new JButton("Stop");
        top.add(startBtn);
        top.add(stopBtn);

        frame.add(top, BorderLayout.NORTH);

        resultLabel = new JLabel("Set a target date and press Start", SwingConstants.CENTER);
        resultLabel.setFont(resultLabel.getFont().deriveFont(14f));
        frame.add(resultLabel, BorderLayout.CENTER);

        startBtn.addActionListener(e -> start());
        stopBtn.addActionListener(e -> stop());

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void start() {
        if (timer != null && timer.isRunning()) return;
        timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateLabel();
            }
        });
        timer.setInitialDelay(0);
        timer.start();
    }

    private void stop() {
        if (timer != null) timer.stop();
    }

    private void updateLabel() {
        java.util.Date selected = (java.util.Date) dateSpinner.getValue();
        ZonedDateTime target = ZonedDateTime.ofInstant(selected.toInstant(), ZoneId.systemDefault());
        ZonedDateTime now = ZonedDateTime.now();

        if (target.isBefore(now)) {
            resultLabel.setText("Target date/time is in the past");
            return;
        }

        // Compute date part (years, months, days)
        LocalDate nowDate = now.toLocalDate();
        LocalDate targetDate = target.toLocalDate();
        Period datePeriod = Period.between(nowDate, targetDate);

        // Compute time part (hours, minutes, seconds)
        LocalTime nowTime = now.toLocalTime();
        LocalTime targetTime = target.toLocalTime();
        Duration timeDuration = Duration.between(nowTime, targetTime);

        if (timeDuration.isNegative()) {
            datePeriod = datePeriod.minusDays(1);
            timeDuration = timeDuration.plusDays(1);
        }

        long hours = timeDuration.toHours();
        long minutes = timeDuration.minusHours(hours).toMinutes();
        long seconds = timeDuration.minusHours(hours).minusMinutes(minutes).getSeconds();

        long years = datePeriod.getYears();
        long months = datePeriod.getMonths();
        long days = datePeriod.getDays();

        String text = String.format("%d years, %d months, %d days, %02d:%02d:%02d",
                years, months, days, hours, minutes, seconds);

        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String tgt = target.format(f);
        resultLabel.setText("Target: " + tgt + "  —  " + text);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CountdownCalculator::new);
    }
}
