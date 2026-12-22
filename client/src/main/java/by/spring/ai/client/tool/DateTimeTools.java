package by.spring.ai.client.tool;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

@Component
public class DateTimeTools {

  private static final DateTimeFormatter FULL_DATE_FMT = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH);

  @Tool(description = "Get the current date and time in the user's timezone")
  public String getCurrentDateTime() {
    return LocalDateTime.now()
        .atZone(LocaleContextHolder.getTimeZone().toZoneId())
        .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
  }

  @Tool(description = "Get the current date")
  public String getCurrentDate() {
    return LocalDate.now()
        .format(DateTimeFormatter.ISO_LOCAL_DATE);
  }

  @Tool(description = "Get the tomorrow date")
  public String getTomorrowDate() {
    return LocalDate.now()
        .plusDays(1)
        .format(DateTimeFormatter.ISO_LOCAL_DATE);
  }

  @Tool(description = "Get the yesterday date ")
  public String getYesterdayDate() {
    return LocalDate.now()
        .minusDays(1)
        .format(DateTimeFormatter.ISO_LOCAL_DATE);
  }

  // ============================================================
  // 1. CURRENT day / month / year — as text
  // ============================================================

  @Tool(description = "Get the current day by text")
  public String currentDayText() {
    return dayOfWeekText(LocalDate.now());
  }

  @Tool(description = "Get the current month by text")
  public String currentMonthText() {
    return monthText(LocalDate.now());
  }

  @Tool(description = "Get the current year by text")
  public String currentYearText() {
    return String.valueOf(LocalDate.now().getYear());
  }

  // ============================================================
  // 2. NEXT day / month / year — as text
  // ============================================================

  @Tool(description = "Get the next day by text")
  public String nextDayText() {
    return dayOfWeekText(LocalDate.now().plusDays(1));
  }

  @Tool(description = "Get the next month by text")
  public String nextMonthText() {
    return monthText(LocalDate.now().plusMonths(1));
  }

  @Tool(description = "Get the next year by text")
  public String nextYearText() {
    return String.valueOf(LocalDate.now().plusYears(1).getYear());
  }

  // ============================================================
  // 3. PREVIOUS day / month / year — as text
  // ============================================================

  @Tool(description = "Get the previous day by text")
  public String previousDayText() {
    return dayOfWeekText(LocalDate.now().minusDays(1));
  }

  @Tool(description = "Get the previous month by text")
  public String previousMonthText() {
    return monthText(LocalDate.now().minusMonths(1));
  }

  @Tool(description = "Get the previous year by text")
  public String previousYearText() {
    return String.valueOf(LocalDate.now().minusYears(1).getYear());
  }

  // ============================================================
  // 4. DIFFERENCE BETWEEN DATES — as text
  // ============================================================

  private static String pluralize(long number, String word) {
    return word + (number == 1 ? "" : "s");
  }

  @Tool(description = "Get the difference between dates in days by text")
  public String daysBetweenText(@ToolParam(description = "Start date") LocalDate start,
                                @ToolParam(description = "Finish date") LocalDate end) {
    long days = Math.abs(ChronoUnit.DAYS.between(start, end));
    return days + " " + pluralize(days, "day");
  }

  @Tool(description = "Get the difference between dates in months by text")
  public String monthsBetweenText(@ToolParam(description = "Start date") LocalDate start,
                                  @ToolParam(description = "Finish date") LocalDate end) {
    long months = Math.abs(ChronoUnit.MONTHS.between(start, end));
    return months + " " + pluralize(months, "month");
  }

  @Tool(description = "Get the difference between dates in years by text")
  public String yearsBetweenText(@ToolParam(description = "Start date") LocalDate start,
                                 @ToolParam(description = "Finish date") LocalDate end) {
    long years = Math.abs(ChronoUnit.YEARS.between(start, end));
    return years + " " + pluralize(years, "year");
  }

  // ============================================================
  // 5. ADDITIONAL FUNCTIONALITY
  // ============================================================

  @Tool(description = "The complete difference is in the form of text: \"X year Y month Z days\"."
      + " Always returns a positive result (modulo)")
  public String fullDifferenceText(@ToolParam(description = "Start date") LocalDate start,
                                   @ToolParam(description = "Finish date") LocalDate end) {
    var from = start.isAfter(end) ? end : start;
    var to = start.isAfter(end) ? start : end;
    var p = Period.between(from, to);
    var sb = new StringBuilder();

    if (p.getYears() > 0) {
      sb.append(p.getYears()).append(' ')
          .append(pluralize(p.getYears(), "year")).append(' ');
    }
    if (p.getMonths() > 0) {
      sb.append(p.getMonths()).append(' ')
          .append(pluralize(p.getMonths(), "month")).append(' ');
    }
    if (p.getDays() > 0 || sb.isEmpty()) {
      sb.append(p.getDays()).append(' ')
          .append(pluralize(p.getDays(), "day"));
    }

    return sb.toString().trim();
  }

  @Tool(description = "Day of the week date text: \"Friday\"")
  public String dayOfWeekText(@ToolParam(description = "Date") LocalDate date) {
    return date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
  }

  @Tool(description = "Full date text: \"Friday, December 17, 2026\"")
  public String fullDateText(@ToolParam(description = "Date") LocalDate date) {
    return date.format(FULL_DATE_FMT);
  }

  @Tool(description = "Age in text: \"36 years old\"")
  public String ageText(@ToolParam(description = "Date of Birth") LocalDate birthDate) {
    return yearsBetweenText(birthDate, LocalDate.now());
  }

  @Tool(description = "Age in text for a specific date")
  public String ageAtText(@ToolParam(description = "Date of Birth") LocalDate birthDate,
                          @ToolParam(description = "Date") LocalDate onDate) {
    return yearsBetweenText(birthDate, onDate);
  }

  @Tool(description = "Is it a day off (Saturday/Sunday)")
  public boolean isWeekend(@ToolParam(description = "Date") LocalDate date) {
    DayOfWeek dow = date.getDayOfWeek();
    return dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY;
  }

  @Tool(description = "Date month with text: \"December\"")
  public String monthText(@ToolParam(description = "Date") LocalDate date) {
    return date.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
  }

  @Tool(description = "Day type with text: \"weekend\" / \"working day\"")
  public String dayTypeText(@ToolParam(description = "Date") LocalDate date) {
    return isWeekend(date) ? "weekend" : "working day";
  }

  @Tool(description = "Time of day text by datetime")
  public String timeOfDayText(@ToolParam(description = "DateTime") LocalDateTime dateTime) {
    int hour = dateTime.getHour();
    if (hour >= 5 && hour < 12) {
      return "morning";
    }
    if (hour >= 12 && hour < 17) {
      return "day";
    }
    if (hour >= 17 && hour < 22) {
      return "evening";
    }
    return "night";
  }
}
