package it.personal.meteoapp;

import java.net.http.HttpClient;
import java.util.Scanner;

import it.personal.meteoapp.service.MeteoService;

public class MeteoApp {

	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in);
		boolean running = true;

		System.out.println("=== Meteo System (Attuale & Previsioni) ===");
		System.out.println("-> Digita il nome di una città (es. 'Roma').");
		System.out.println("-> Aggiungi '-p' alla fine per le previsioni a 5 giorni (es. 'Roma -p').");
		System.out.println("-> Digita 'close' per uscire.");

		while (running) {
			System.out.print("\nInserisci città: ");
			String input = scanner.nextLine().trim();

			if (input.isBlank())
				continue;

			if (input.equalsIgnoreCase("close")) {
				running = false;
				System.out.println("Arrivederci!");
				continue;
			}

			// 1. Logica di intercettazione del parametro "-p"
			boolean showForecast = false;
			if (input.endsWith("-p")) {
				showForecast = true;
				// Rimuove "-p" dalla fine e toglie gli spazi extra
				input = input.substring(0, input.length() - 2).trim();
			}

			try {
				// Chiamata alla funzione principale
				String risultato = MeteoService.getWeatherByCityForecast(input, showForecast);
				System.out.println(risultato);
			} catch (Exception e) {
				System.err.println("Errore: " + e.getMessage());
			}
		}
		scanner.close();
	}

}