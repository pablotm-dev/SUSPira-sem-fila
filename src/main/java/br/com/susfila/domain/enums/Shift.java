package br.com.susfila.domain.enums;

/**
 * Represents the shift of the day for appointment slots
 */
public enum Shift {
    MORNING,
    AFTERNOON,
    EVENING;
    
    /**
     * Determines the shift based on the hour of the day
     * 
     * @param hour Hour of the day (0-23)
     * @return The corresponding shift
     */
    public static Shift fromHour(int hour) {
        if (hour >= 5 && hour < 12) {
            return MORNING;
        } else if (hour >= 12 && hour < 18) {
            return AFTERNOON;
        } else {
            return EVENING;
        }
    }
}