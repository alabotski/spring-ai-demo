package by.spring.ai.client.tool;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class WeatherTools {

  private static final String BASE_URL = "https://api.weather.gov";
  private static final String USER_AGENT = "spring-ai-demo (https://github.com/alabotski/spring-ai-demo)";
  private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
  private static final Duration READ_TIMEOUT = Duration.ofSeconds(10);

  private final RestClient restClient;

  public WeatherTools() {
    var requestFactory = new SimpleClientHttpRequestFactory();
    requestFactory.setConnectTimeout(CONNECT_TIMEOUT);
    requestFactory.setReadTimeout(READ_TIMEOUT);
    this.restClient = RestClient.builder()
        .baseUrl(BASE_URL)
        .defaultHeader("Accept", "application/geo+json")
        .defaultHeader("User-Agent", USER_AGENT)
        .requestFactory(requestFactory)
        .build();
  }

  WeatherTools(RestClient restClient) {
    this.restClient = restClient;
  }

  /**
   * Get alerts for a specific area
   *
   * @param state Area code. Two-letter US state code (e.g. CA, NY)
   * @return Human-readable alert information
   * @throws IllegalStateException if the NWS API returns an error response or an unexpected shape
   */
  @Tool(description = "Get weather alerts for a US state. Input is Two-letter US state code (e.g. CA, NY)")
  public String getAlerts(@ToolParam(description = "Two-letter US state code (e.g. CA, NY") String state) {
    var alert = restClient.get().uri("/alerts/active/area/{state}", state)
        .retrieve()
        .onStatus(HttpStatusCode::isError, WeatherTools::describeNwsError)
        .body(Alert.class);
    if (alert == null || alert.features() == null) {
      throw new IllegalStateException("NWS API returned an unexpected alerts response for state " + state);
    }
    return alert.features()
        .stream()
        .map(f -> String.format("""
                Event: %s
                Area: %s
                Severity: %s
                Description: %s
                Instructions: %s
                """, f.properties().event(), f.properties().areaDesc(), f.properties().severity(), f.properties().description(),
            f.properties().instruction()))
        .collect(Collectors.joining("\n"));
  }

  /**
   * Get forecast for a specific latitude/longitude
   *
   * @param latitude  Latitude
   * @param longitude Longitude
   * @return The forecast for the given location
   * @throws IllegalStateException if the NWS API returns an error response or an unexpected shape
   */
  @Tool(description = "Get weather forecast for a specific latitude/longitude")
  public String getWeatherForecastByLocation(@ToolParam(description = "latitude") double latitude,
                                             @ToolParam(description = "longitude") double longitude) {
    var points = restClient.get()
        .uri("/points/{latitude},{longitude}", latitude, longitude)
        .retrieve()
        .onStatus(HttpStatusCode::isError, WeatherTools::describeNwsError)
        .body(Points.class);
    if (points == null || points.properties() == null || points.properties().forecast() == null) {
      throw new IllegalStateException("NWS API returned no forecast URL for (" + latitude + ", " + longitude + ")");
    }
    var forecast = restClient.get()
        .uri(points.properties().forecast())
        .retrieve()
        .onStatus(HttpStatusCode::isError, WeatherTools::describeNwsError)
        .body(Forecast.class);
    if (forecast == null || forecast.properties() == null || forecast.properties().periods() == null) {
      throw new IllegalStateException("NWS API returned no forecast periods for (" + latitude + ", " + longitude + ")");
    }

    return forecast.properties()
        .periods()
        .stream()
        .map(p -> String.format("""
            %s:
            Temperature: %s %s
            Wind: %s %s
            Forecast: %s
            """, p.name(), p.temperature(), p.temperatureUnit(), p.windSpeed(), p.windDirection(), p.detailedForecast()))
        .collect(Collectors.joining());
  }

  private static void describeNwsError(HttpRequest request, ClientHttpResponse response) throws IOException {
    throw new IllegalStateException(
        "NWS API request to " + request.getURI() + " failed with status " + response.getStatusCode());
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Points(@JsonProperty("properties") Props properties) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Props(@JsonProperty("forecast") String forecast) {

    }
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Alert(@JsonProperty("features") List<Feature> features) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Feature(@JsonProperty("properties") Properties properties) {

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Properties(@JsonProperty("event") String event, @JsonProperty("areaDesc") String areaDesc,
                             @JsonProperty("severity") String severity, @JsonProperty("description") String description,
                             @JsonProperty("instruction") String instruction) {

    }
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Forecast(@JsonProperty("properties") Props properties) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Props(@JsonProperty("periods") List<Period> periods) {

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Period(@JsonProperty("number") Integer number, @JsonProperty("name") String name,
                         @JsonProperty("startTime") String startTime, @JsonProperty("endTime") String endTime,
                         @JsonProperty("isDaytime") Boolean isDayTime, @JsonProperty("temperature") Integer temperature,
                         @JsonProperty("temperatureUnit") String temperatureUnit,
                         @JsonProperty("temperatureTrend") String temperatureTrend,
                         @JsonProperty("probabilityOfPrecipitation") Map<String, String> probabilityOfPrecipitation,
                         @JsonProperty("windSpeed") String windSpeed, @JsonProperty("windDirection") String windDirection,
                         @JsonProperty("icon") String icon, @JsonProperty("shortForecast") String shortForecast,
                         @JsonProperty("detailedForecast") String detailedForecast) {

    }
  }
}
