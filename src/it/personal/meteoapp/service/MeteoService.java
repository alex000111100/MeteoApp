package it.personal.meteoapp.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class MeteoService {

	// 1. EFFICIENZA: Client HTTP statico e riutilizzabile
	private static final HttpClient CLIENT = HttpClient.newHttpClient();

	// 3. CHIAREZZA: Template per gli URL
	private static final String GEO_API_TEMPLATE = "https://geocoding-api.open-meteo.com/v1/search?name=%s&count=1&language=it&format=json";
    // Aggiunto blocco daily per min/max, timezone=auto per date corrette e forecast_days=5
	private static final String WEATHER_API_TEMPLATE = "https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&current_weather=true&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=5";

	/**
	 * Recupera le condizioni meteorologiche attuali (temperatura) per una specifica
	 * città utilizzando le API pubbliche di Open-Meteo.
	 * <p>
	 * Questo metodo esegue un'operazione di rete in due fasi:
	 * <ol>
	 * <li>Interroga l'API di geocodifica per tradurre il nome della città in
	 * coordinate (Lat/Lon).</li>
	 * <li>Utilizza le coordinate per ottenere le condizioni meteo in tempo
	 * reale.</li>
	 * </ol>
	 * </p>
	 *
	 * <p>
	 * <b>Esempio di utilizzo:</b>
	 * </p>
	 * 
	 * <pre>{@code
	 * try {
	 * // Richiede il meteo di Roma usando la localizzazione italiana ("it")
	 * 	String temperatura = WeatherService.getWeatherByCity("Roma", "it");
	 * 	System.out.println("Temperatura attuale: " + temperatura + "°C");
	 * } catch (IllegalArgumentException e) {
	 * 	System.err.println("Input errato o città non trovata: " + e.getMessage());
	 * } catch (IOException | InterruptedException e) {
	 * 	System.err.println("Errore di connessione: " + e.getMessage());
	 * }
	 * }</pre>
	 *
	 * @param cityName Il nome della città da cercare (es. "Milano", "New York").
	 *                 Non deve essere nullo o composto solo da spazi.
	 * @param langCode Il codice lingua ISO 639-1 (es. "it", "en") utilizzato per
	 *                 localizzare i risultati del geocoding.
	 * @return Una {@link String} contenente il valore numerico della temperatura
	 *         (es. "15.5").
	 * @throws IllegalArgumentException Se {@code cityName} è vuoto o nullo, o se
	 *                                  l'API non trova corrispondenze per la città.
	 * @throws IOException              Se si verifica un errore durante la
	 *                                  comunicazione HTTP con i server di
	 *                                  Open-Meteo (es. server down).
	 * @throws InterruptedException     Se il thread in esecuzione viene interrotto
	 *                                  durante l'attesa della risposta di rete.
	 */
	public static String getWeatherByCity(String cityName, String langCode) throws IOException, InterruptedException {
		if (cityName == null || cityName.isBlank()) {
			throw new IllegalArgumentException("Il nome della città è vuoto.");
		}

		// Geocoding: Trasforma il nome in coordinate
		String encodedCity = URLEncoder.encode(cityName, StandardCharsets.UTF_8);
		String geoUrl = String.format(GEO_API_TEMPLATE, encodedCity, langCode);
		String geoResponse = sendRequest(geoUrl);

		// 2. ERRORI: Eccezione specifica al posto di una generica
		if (!geoResponse.contains("\"results\":[")) {
			throw new IllegalArgumentException("Città '" + cityName + "' non trovata.");
		}

		String lat = extractJsonValue(geoResponse, "latitude");
		String lon = extractJsonValue(geoResponse, "longitude");

		// Weather: Recupera il meteo usando le coordinate
		String weatherUrl = String.format(WEATHER_API_TEMPLATE, lat, lon);
		String weatherResponse = sendRequest(weatherUrl);

		return extractTemperature(weatherResponse);
	}

	/**
	 * Recupera i dati meteorologici per una specifica città interrogando le API pubbliche di Open-Meteo.
	 * <p>
	 * Il metodo gestisce l'intero flusso di rete eseguendo due operazioni trasparenti all'utente:
	 * <ol>
	 * <li><b>Geocoding:</b> Converte il nome della città inserito nelle relative coordinate geografiche.</li>
	 * <li><b>Weather Fetch:</b> Recupera i dati meteo effettivi utilizzando le coordinate trovate.</li>
	 * </ol>
	 * A seconda del flag {@code showForecast}, il metodo restituirà un output conciso con la 
	 * temperatura corrente oppure un report dettagliato e impaginato per i prossimi 5 giorni.
	 * </p>
	 * * <p><b>Esempio di utilizzo:</b></p>
	 * <pre>{@code
	 * // Esempio 1: Recupera solo la temperatura di oggi
	 * String meteoOggi = WeatherApp.getWeatherByCityForecast("Roma", false);
	 * System.out.println(meteoOggi);
	 * * // Esempio 2: Recupera le previsioni a 5 giorni
	 * String previsioni = WeatherApp.getWeatherByCityForecast("Milano", true);
	 * System.out.println(previsioni);
	 * }</pre>
	 *
	 * @param cityName     Il nome della città di cui cercare il meteo (es. "Napoli", "New York"). 
	 * Non deve essere nullo, vuoto o composto da soli spazi.
	 * @param showForecast Se {@code true}, restituisce una tabella testuale con le previsioni (min/max) 
	 * a 5 giorni. Se {@code false}, restituisce solo una stringa con la temperatura attuale.
	 * @return Una {@link String} formattata e pronta per essere stampata in console con i risultati richiesti.
	 * @throws IllegalArgumentException Se il parametro {@code cityName} non è valido o se l'API 
	 * di geocodifica non trova nessuna città con quel nome.
	 * @throws IOException              Se si verifica un errore di connessione con i server (es. assenza di rete).
	 * @throws InterruptedException     Se il thread in esecuzione viene interrotto durante l'attesa della risposta HTTP.
	 */
	public static String getWeatherByCityForecast(String cityName, boolean showForecast)
			throws IOException, InterruptedException {
		if (cityName == null || cityName.isBlank()) {
			throw new IllegalArgumentException("Il nome della città non è valido.");
		}

		// Geocoding
		String encodedCity = URLEncoder.encode(cityName, StandardCharsets.UTF_8);
		String geoResponse = sendRequest(GEO_API_TEMPLATE.formatted(encodedCity));

		if (!geoResponse.contains("\"results\":[")) {
			throw new IllegalArgumentException("Città '" + cityName + "' non trovata.");
		}

		String lat = extractJsonValue(geoResponse, "latitude");
		String lon = extractJsonValue(geoResponse, "longitude");
		String realName = extractJsonValue(geoResponse, "name").replace("\"", "");

		// Weather API
		String weatherResponse = sendRequest(WEATHER_API_TEMPLATE.formatted(lat, lon));

		// 2. Costruzione della risposta in base alla scelta dell'utente
		if (showForecast) {
			return buildForecastString(realName, weatherResponse);
		} else {
			String currentTemp = extractTemperature(weatherResponse);
			return String.format(">>> Temperatura attuale a %s: %s°C", realName.toUpperCase(), currentTemp);
		}
	}

	/**
	 * Costruisce la grafica per le previsioni a 5 giorni.
	 */
	private static String buildForecastString(String cityName, String json) {
		// Estrazione degli array dal JSON
		String[] dates = extractJsonArray(json, "time");
		String[] maxTemps = extractJsonArray(json, "temperature_2m_max");
		String[] minTemps = extractJsonArray(json, "temperature_2m_min");

		StringBuilder sb = new StringBuilder();
		sb.append("\n=== Previsioni a 5 giorni per ").append(cityName.toUpperCase()).append(" ===\n");

		// Cicliamo sui 5 giorni
		for (int i = 0; i < 5; i++) {
			sb.append(String.format("📅 %s | Min: %s°C - Max: %s°C%n", dates[i].trim(), minTemps[i].trim(),
					maxTemps[i].trim()));
		}
		sb.append("=========================================");
		return sb.toString();
	}

	// private methods

	// Metodo helper aggiornato per usare il client statico
	private static String sendRequest(String url) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("Accept", "application/json")
				.build();

		HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
		if (response.statusCode() != 200) {
			throw new IOException("Errore HTTP durante la comunicazione con il server: " + response.statusCode());
		}
		return response.body();
	}

	private static String extractJsonValue(String json, String key) {
		String search = "\"" + key + "\":";
		int start = json.indexOf(search) + search.length();
		int end = json.indexOf(",", start);
		if (end == -1)
			end = json.indexOf("}", start);
		return json.substring(start, end).trim();
	}

	private static String extractTemperature(String json) {
		int blockStart = json.indexOf("\"current_weather\":");
		String subJson = json.substring(blockStart);
		String search = "\"temperature\":";
		int start = subJson.indexOf(search) + search.length();
		int end = subJson.indexOf(",", start);
		return subJson.substring(start, end).trim();
	}

	/**
	 * Nuovo helper per estrarre liste (array) dal JSON senza librerie esterne. Es:
	 * Estrae ["2026-04-15", "2026-04-16"] e restituisce un array di stringhe
	 * pulite.
	 */
	private static String[] extractJsonArray(String json, String key) {
		String search = "\"" + key + "\":[";
		int start = json.indexOf(search) + search.length();
		int end = json.indexOf("]", start);
		String arrayContent = json.substring(start, end); // Es: "15.5,16.2,17.0" o "2026-01-01","2026-01-02"
		return arrayContent.replace("\"", "").split(",");
	}

}
