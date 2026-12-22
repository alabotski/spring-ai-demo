package by.spring.ai.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class DateTimeToolsTest {

  private final DateTimeTools tools = new DateTimeTools();

  @Test
  void dayOfWeekTextReturnsEnglishName() {
    assertThat(tools.dayOfWeekText(LocalDate.of(2024, 1, 1))).isEqualTo("Monday");
    assertThat(tools.dayOfWeekText(LocalDate.of(2024, 1, 6))).isEqualTo("Saturday");
  }

  @Test
  void monthTextReturnsEnglishName() {
    assertThat(tools.monthText(LocalDate.of(2024, 1, 15))).isEqualTo("January");
    assertThat(tools.monthText(LocalDate.of(2024, 12, 15))).isEqualTo("December");
  }

  @Test
  void fullDateTextReturnsEnglishName() {
    assertThat(tools.fullDateText(LocalDate.of(2024, 1, 1))).isEqualTo("Monday, 1 January 2024");
  }

  @Test
  void daysBetweenTextUsesEnglishPluralization() {
    assertThat(tools.daysBetweenText(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31))).isEqualTo("30 days");
    assertThat(tools.daysBetweenText(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2))).isEqualTo("1 day");
    assertThat(tools.daysBetweenText(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 1))).isEqualTo("0 days");
  }

  @Test
  void monthsBetweenTextUsesEnglishPluralization() {
    assertThat(tools.monthsBetweenText(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 3, 1))).isEqualTo("2 months");
    assertThat(tools.monthsBetweenText(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 2, 1))).isEqualTo("1 month");
  }

  @Test
  void yearsBetweenTextUsesEnglishPluralization() {
    assertThat(tools.yearsBetweenText(LocalDate.of(2020, 1, 1), LocalDate.of(2023, 1, 1))).isEqualTo("3 years");
    assertThat(tools.yearsBetweenText(LocalDate.of(2020, 1, 1), LocalDate.of(2021, 1, 1))).isEqualTo("1 year");
  }

  @Test
  void fullDifferenceTextCombinesYearsMonthsAndDays() {
    assertThat(tools.fullDifferenceText(LocalDate.of(2021, 1, 1), LocalDate.of(2022, 3, 15)))
        .isEqualTo("1 year 2 months 14 days");
  }

  @Test
  void fullDifferenceTextOmitsZeroComponents() {
    assertThat(tools.fullDifferenceText(LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1)))
        .isEqualTo("1 year");
    assertThat(tools.fullDifferenceText(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 2, 1)))
        .isEqualTo("1 month");
    assertThat(tools.fullDifferenceText(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 1)))
        .isEqualTo("0 days");
  }

  @Test
  void dayTypeTextDistinguishesWeekendFromWeekday() {
    assertThat(tools.dayTypeText(LocalDate.of(2024, 1, 6))).isEqualTo("weekend");
    assertThat(tools.dayTypeText(LocalDate.of(2024, 1, 1))).isEqualTo("working day");
  }

  @Test
  void timeOfDayTextSplitsDayIntoPeriods() {
    assertThat(tools.timeOfDayText(LocalDateTime.of(2024, 1, 1, 9, 0))).isEqualTo("morning");
    assertThat(tools.timeOfDayText(LocalDateTime.of(2024, 1, 1, 14, 0))).isEqualTo("day");
    assertThat(tools.timeOfDayText(LocalDateTime.of(2024, 1, 1, 19, 0))).isEqualTo("evening");
    assertThat(tools.timeOfDayText(LocalDateTime.of(2024, 1, 1, 23, 0))).isEqualTo("night");
  }

  @Test
  void isWeekendRecognizesSaturdayAndSunday() {
    assertThat(tools.isWeekend(LocalDate.of(2024, 1, 6))).isTrue();
    assertThat(tools.isWeekend(LocalDate.of(2024, 1, 7))).isTrue();
    assertThat(tools.isWeekend(LocalDate.of(2024, 1, 1))).isFalse();
  }

  @Test
  void currentDateTextReturnsNonEmptyString() {
    assertThat(tools.currentDayText()).isNotBlank();
    assertThat(tools.currentMonthText()).isNotBlank();
    assertThat(tools.currentYearText()).isNotBlank();
  }
}