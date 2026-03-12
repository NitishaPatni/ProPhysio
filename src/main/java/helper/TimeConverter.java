package helper;

public class TimeConverter
{
    public static String toUiFormat(String jsonTime) {
        if (jsonTime == null) return "";

        // Add space before AM/PM
        return jsonTime
                .replace("AM", " AM")
                .replace("PM", " PM")
                .replace("  ", " "); // clean double spaces
    }
}
