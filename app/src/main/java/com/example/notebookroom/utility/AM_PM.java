package com.example.notebookroom.utility;

public class AM_PM {
    private String AMPM = "";
    private String AMPMHour = "";
    public AM_PM(int time) {
        /*int time = Integer.parseInt(dateTime.toString().substring(11, 13));*/
        String timeString = String.valueOf(time);
        //System.out.println("\n\nAMPM " + time);
        try{
            if (time >= 12 && time <= 23) {
                setAMPM("PM");
                setAMPMHour(timeString);
                if (time == 13) setAMPMHour("1");
                else if (time == 14) setAMPMHour("2");
                else if (time == 15) setAMPMHour("3");
                else if (time == 16) setAMPMHour("4");
                else if (time == 17) setAMPMHour("5");
                else if (time == 18) setAMPMHour("6");
                else if (time == 19) setAMPMHour("7");
                else if (time == 20) setAMPMHour("8");
                else if (time == 21) setAMPMHour("9");
                else if (time == 22) setAMPMHour("10");
                else if (time == 23) setAMPMHour("11");
            }
            else if (time >= 0 && time < 12){
                setAMPM("AM");
                setAMPMHour(timeString);
                if (time == 0) setAMPMHour("12");
            }
        } catch (Exception e){
            System.out.println("\nEXCEPTION in AM_PM:    " + e);
        }
    }

    public String getAMPM() {
        return AMPM;
    }

    private void setAMPM(String AMPM) {
        this.AMPM = AMPM;
    }

    public String getAMPMHour() {
        return AMPMHour;
    }

    private void setAMPMHour(String AMPMHour) {
        this.AMPMHour = AMPMHour;
    }
}
