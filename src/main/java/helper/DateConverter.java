package helper;

public class DateConverter
{
    public static String toUiFormat(String jsonDate) throws Exception {
        if (jsonDate == null || jsonDate.isEmpty()) {
            throw new IllegalArgumentException("JSON date is empty!");
        }

        // Split input: dd/MM/yyyy
        String[] parts = jsonDate.split("/");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid date format: " + jsonDate);
        }

        // Day - remove leading zero
        String day = String.valueOf(Integer.parseInt(parts[0]));

        // Month number to 3-letter abbreviation
        String monthAbbr = switch (parts[1]) {
            case "01" -> "Jan";
            case "02" -> "Feb";
            case "03" -> "Mar";
            case "04" -> "Apr";
            case "05" -> "May";
            case "06" -> "Jun";
            case "07" -> "Jul";
            case "08" -> "Aug";
            case "09" -> "Sep";
            case "10" -> "Oct";
            case "11" -> "Nov";
            case "12" -> "Dec";
            default -> throw new IllegalArgumentException("Invalid month: " + parts[1]);
        };

        return day + "\n" + monthAbbr;   // EXACT match for content-desc
    }
}
