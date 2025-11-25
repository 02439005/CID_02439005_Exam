package Wardsensor;

import Feeds.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Main {

    public static EnvironmentalSystem s;
    public static TemperatureFeed tf;
    public static HumidityFeed hf;
    public static PollutionFeed pf;


    private static int[] idealTemps = {
            23, 22, 20
    };
    private static String[] wardNames = {
            "North Ward", "Central Ward", "South Ward"
    };

    private static int seconds = 0;

    private static JFrame frame;
    private static JPanel[] tempPanels = new JPanel[3];
    private static JLabel[] tempLabels = new JLabel[3];
    private static JPanel humidityPanel;
    private static JPanel pollutionPanel;
    private static JLabel humidityLabel;
    private static JLabel pollutionLabel;

    public static void main(String[] args) {
        s = new EnvironmentalSystem();
        tf = s.getTemperatureFeed();
        hf = s.getHumidityFeed();
        pf = s.getPollutionFeed();

        frame = new JFrame("Ward System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 900);
        frame.setLayout(new GridLayout(4, 1));
        //t
        for (int i=0; i<3; i++) {
            JPanel panel =new JPanel();
            panel.setBackground(Color.WHITE);
            JLabel label =new JLabel();
            panel.add(label);
            tempPanels[i]=panel;
            tempLabels[i]=label;
            frame.add(panel);
        }
        //h
        humidityPanel =new JPanel();
        humidityPanel.setBackground(Color.WHITE);
        humidityLabel =new JLabel();
        humidityPanel.add(humidityLabel);
        frame.add(humidityPanel);

        //p
        pollutionPanel =new JPanel();
        pollutionPanel.setBackground(Color.WHITE);
        pollutionLabel =new JLabel();
        pollutionPanel.add(pollutionLabel);
        frame.add(pollutionPanel);

        //basic
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        updateReadings();

        //timer
        Timer timer = new Timer(500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.repaint();
            }
        });
        timer.start();
    }


    //t
    //h
    //p
    //status output


    private static void updateReadings() {
        for (int wardId=0; wardId<3; wardId++) {
            int t =tf.getTemperature(wardId);
            if (t <idealTemps[wardId]- 0.5) {
                s.turnHeatingOn(wardId,true);
            } else if (t>idealTemps[wardId]+0.5) {
                s.turnHeatingOn(wardId,false);
            }

            boolean heating = s.isHeatingOn(wardId);
            String Line0 = "<html>Ward: "+wardNames[wardId]+"<br>"
                    +"Current Temperature:"+t+"<br>"
                    +"Ideal Temperature: "+idealTemps[wardId]+"<br>"
                    +"Heating: "+heating+"<br>";
            System.out.print(Line0);

            if (t<idealTemps[wardId]-0.5 || t>idealTemps[wardId] + 0.5) {
                tempPanels[wardId].setBackground(Color.RED);
            } else {
                tempPanels[wardId].setBackground(Color.WHITE);
            }
        }


        int insideH= hf.getInsideHumidity();
        int outsideH= hf.getOutsideHumidity();
        if (insideH > outsideH * 1.1) {
            s.turnDehumudifierOn(true);
        } else {
            s.turnDehumudifierOn(false);
        }
        int diff= insideH-outsideH;
        boolean dehumOn =s.isDehumudifierOn();
        String Line ="<html>Humidity<br>"
                +"Inside: "+insideH+" %<br>"+"Outside:"+outsideH+ "%<br>"
                +"Difference: "+diff+" %<br>"
                +"Dehumidifier: "+dehumOn+" %<br>";
        System.out.print(Line);

        if (insideH >outsideH *1.1) {
            humidityPanel.setBackground(Color.RED);
        } else {
            humidityPanel.setBackground(Color.WHITE);
        }



        int pollution =pf.getPollution();
        if (pollution>5){
            s.turnAirPurifierOn(true);
        } else {
            s.turnAirPurifierOn(false);
        }
        boolean purifierOn =s.isAirPurifierOn();
        String Line1 = "<html>Air Pollution<br>"+pollution
                + "Airpurifier："+purifierOn+" %<br>";
        System.out.print(Line1);

        if (pollution>5){
            pollutionPanel.setBackground(Color.RED);
        } else {
            pollutionPanel.setBackground(Color.WHITE);
        }
    }

    private static void status() {
        boolean dehumOn =s.isDehumudifierOn();
        int insideH =hf.getInsideHumidity();
        int outsideH = hf.getOutsideHumidity();
        int diff =insideH- outsideH;
        int pollution= pf.getPollution();
        boolean purifierOn= s.isAirPurifierOn();


        System.out.println("=== Status ===");
        for (int wardId=0; wardId<3 ; wardId++) {
            int t =tf.getTemperature(wardId);
            boolean heating =s.isHeatingOn(wardId);
            System.out.println(wardNames[wardId] +"Temp:" + t
                    +" (Ideal:"+idealTemps[wardId]
                    +"Heating:" +heating +" %<br>"
            );
        }
        System.out.println("Insidehumidity: " +insideH
                +"% Outsidehumidity: " + outsideH
                +"% Difference: " +diff
                +"% Dehumidifier: " +dehumOn+ " %<br>"
        );
        System.out.println("Pollution" +pollution
                +" Purifier: "+ purifierOn +" %<br>"
        );


        String ctStatus= s.getCTScannerStatus();
        String usStatus= s.getUltrasoundScannerStatus();
        System.out.println("CT Scanner:" + ctStatus
                +"Ultrasound Scanner: "+usStatus
        );
    }
}






