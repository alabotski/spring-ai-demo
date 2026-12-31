package by.spring.ai.client.tool;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class WeatherToolsTest {

  private static final String BASE_URL = "https://api.weather.gov";
  private static final String FORECAST_URL = BASE_URL + "/gridpoints/LOX/101,95/forecast";

  private MockRestServiceServer server;
  private WeatherTools tools;

  @BeforeEach
  void setUp() {
    var builder = RestClient.builder();
    server = MockRestServiceServer.bindTo(builder).build();
    tools = new WeatherTools(builder.baseUrl(BASE_URL).build());
  }

  @Test
  void getAlertsFormatsActiveAlerts() {
    server.expect(requestTo(BASE_URL + "/alerts/active/area/CA"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess("""
            {"features": [{"properties": {"event": "High Wind", "areaDesc": "Los Angeles", \
            "severity": "Severe", "description": "Wind warning", "instruction": "Take cover"}}]}
            """, MediaType.APPLICATION_JSON));

    assertThat(tools.getAlerts("CA"))
        .contains("Event: High Wind")
        .contains("Area: Los Angeles")
        .contains("Severity: Severe");
    server.verify();
  }

  @Test
  void getAlertsFailsWithContextOnServerError() {
    server.expect(requestTo(BASE_URL + "/alerts/active/area/CA"))
        .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

    assertThatThrownBy(() -> tools.getAlerts("CA"))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("500")
        .hasMessageContaining(BASE_URL + "/alerts/active/area/CA");
    server.verify();
  }

  @Test
  void getAlertsRejectsUnexpectedResponseShape() {
    server.expect(requestTo(BASE_URL + "/alerts/active/area/CA"))
        .andRespond(withSuccess("{\"unexpected\": true}", MediaType.APPLICATION_JSON));

    assertThatThrownBy(() -> tools.getAlerts("CA"))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("unexpected alerts response");
    server.verify();
  }

  @Test
  void getWeatherForecastByLocationFormatsPeriods() {
    server.expect(requestTo(BASE_URL + "/points/34.0,-118.0"))
        .andRespond(withSuccess("""
            {"properties": {"forecast": "%s"}}
            """.formatted(FORECAST_URL), MediaType.APPLICATION_JSON));
    server.expect(requestTo(FORECAST_URL))
        .andRespond(withSuccess("""
            {"properties": {"periods": [{"name": "Today", "temperature": 75, "temperatureUnit": "F", \
            "windSpeed": "10 mph", "windDirection": "SW", "detailedForecast": "Sunny"}]}}
            """, MediaType.APPLICATION_JSON));

    assertThat(tools.getWeatherForecastByLocation(34.0, -118.0))
        .contains("Today:")
        .contains("Temperature: 75 F")
        .contains("Forecast: Sunny");
    server.verify();
  }

  @Test
  void getWeatherForecastByLocationRejectsMissingForecastUrl() {
    server.expect(requestTo(BASE_URL + "/points/40.0,-74.0"))
        .andRespond(withSuccess("{\"properties\": {}}", MediaType.APPLICATION_JSON));

    assertThatThrownBy(() -> tools.getWeatherForecastByLocation(40.0, -74.0))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("no forecast URL");
    server.verify();
  }

  @Test
  void getWeatherForecastByLocationFailsWithContextOnPointsError() {
    server.expect(requestTo(BASE_URL + "/points/34.0,-118.0"))
        .andRespond(withStatus(HttpStatus.NOT_FOUND));

    assertThatThrownBy(() -> tools.getWeatherForecastByLocation(34.0, -118.0))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("404");
    server.verify();
  }
}