import org.json.JSONArray;
import org.json.JSONObject;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.Scanner;

class TelemetryWindow extends JFrame implements ActionListener {

    public JLabel tickLabel = new JLabel("Секунда: 0 / 300");
    public JLabel statsLabel = new JLabel("Всего: 0 | Валидных: 0"
            + " | Невалидных: 0 | Трендов (WAL): 0");
    public JLabel windowLabel = new JLabel("Окно трендов: 0 / 3600");

    public DefaultListModel<String> model = new DefaultListModel<String>();
    public JList<String> list = new JList<String>(model);
    public JButton startButton = new JButton("Старт");

    public Timer timer;
    public Database database;
    public JSONArray ticks;

    public int tick = 0;
    public int total = 0;
    public int valid = 0;
    public int invalid = 0;
    public int trends = 0;

    public TelemetryWindow() {
        setTitle("Сбор телеметрии");
        setSize(1000, 700);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // расставляем все по местам вручную
        tickLabel.setBounds(10, 10, 900, 20);
        statsLabel.setBounds(10, 35, 900, 20);
        windowLabel.setBounds(10, 60, 900, 20);

        list.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane pane = new JScrollPane(list);
        pane.setBounds(10, 90, 965, 515);

        startButton.setBounds(440, 620, 120, 30);

        add(tickLabel);
        add(statsLabel);
        add(windowLabel);
        add(pane);
        add(startButton);

        // таймер каждые 50 мс сам вызывает actionPerformed
        timer = new Timer(50, this);
        startButton.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == startButton) {
            start();
        } else {
            nextTick();
        }
    }

    public void start() {
        try {
            startButton.setEnabled(false);
            tick = 0;
            total = 0;
            valid = 0;
            invalid = 0;
            trends = 0;
            model.clear();

            File file = new File("telemetry.json");
            if (!file.exists()) {
                tickLabel.setText("Генерация telemetry.json...");
                JsonGenerator.generate();
            }

            tickLabel.setText("Загрузка telemetry.json...");

            // читаем файл сканером и склеиваем в одну строку
            Scanner scanner = new Scanner(file);
            StringBuilder sb = new StringBuilder();
            while (scanner.hasNextLine()) {
                sb.append(scanner.nextLine());
            }
            scanner.close();

            JSONObject root = new JSONObject(sb.toString());
            ticks = root.getJSONArray("ticks");

            database = new Database("telemetry.db");
            timer.start();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Ошибка: " + e);
            startButton.setEnabled(true);
        }
    }

    public void nextTick() {
        try {
            if (tick >= 300) {
                finish();
                return;
            }

            long now = System.currentTimeMillis();
            JSONObject tickObject = ticks.getJSONObject(tick);
            JSONObject sources = tickObject.getJSONObject("sources");

            for (int source = 1; source <= 4; source++) {
                JSONArray objects = sources.getJSONArray("" + source);

                for (int i = 0; i < objects.length(); i++) {
                    JSONObject object = objects.getJSONObject(i);

                    Measurement m = new Measurement(
                            source,
                            object.getString("name"),
                            object.getString("type"),
                            object.getString("value"));
                    total++;

                    if (m.isValid()) {
                        valid++;
                        database.saveTelemetry(m, now);

                        if (m.isTrend()) {
                            trends++;
                            database.saveTrendWithWal(m, now);
                            addTrend(m);
                        }
                    } else {
                        invalid++;
                        database.saveInvalid(m, now);
                    }
                }
            }

            database.commit();
            tick++;
            updateLabels();

            // System.out.println("тик " + tick);
        } catch (Exception e) {
            timer.stop();
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Ошибка обработки: " + e);
            startButton.setEnabled(true);
        }
    }

    public void addTrend(Measurement m) {
        String event = "Секунда " + (tick + 1) + " | " + m;
        model.addElement(event);

        // больше 3600 не храним
        if (model.size() > 3600) model.remove(0);
    }

    public void updateLabels() {
        tickLabel.setText("Секунда: " + tick + " / 300");
        statsLabel.setText("Всего: " + total
                + " | Валидных: " + valid
                + " | Невалидных: " + invalid
                + " | Трендов (WAL): " + trends);
        windowLabel.setText("Окно трендов: " + model.size() + " / 3600");
    }

    public void finish() {
        timer.stop();

        try {
            database.close();
        } catch (Exception e) {
            // ничего
        }

        tickLabel.setText("Готово: 300 секунд");
        startButton.setEnabled(false);

        System.out.println("Всего: " + total);
        System.out.println("Валидных: " + valid);
        System.out.println("Невалидных: " + invalid);
        System.out.println("Трендов: " + trends);
        System.out.println("Окно: " + model.size());
    }
}
