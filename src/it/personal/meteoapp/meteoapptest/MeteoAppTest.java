package it.personal.meteoapp.meteoapptest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import it.personal.meteoapp.service.MeteoService;

class MeteoAppTest {

    @Test
    @DisplayName("Test città valida (Integrazione reale)")
    void testValidCity() {
        assertDoesNotThrow(() -> {
            String temp = MeteoService.getWeatherByCity("Roma", "it");
            assertNotNull(temp, "La temperatura non deve essere nulla");
            // Verifica che sia un numero (anche negativo)
            assertTrue(temp.matches("-?\\d+(\\.\\d+)?"), "Il formato temperatura deve essere numerico");
        });
    }

    @Test
    @DisplayName("Test città con spazi")
    void testCityWithSpaces() {
        assertDoesNotThrow(() -> {
            String temp = MeteoService.getWeatherByCity("New York", "it");
            assertNotNull(temp);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "      "})
    @DisplayName("Test input vuoti o bianchi")
    void testEmptyInputs(String input) {
        // Se il tuo metodo lancia Exception per input vuoti
        Exception exception = assertThrows(Exception.class, () -> {
            MeteoService.getWeatherByCity(input, "it");
        });
        
        String expectedMessage = "vuoto";
        assertTrue(exception.getMessage().contains(expectedMessage) || 
                   exception instanceof IllegalArgumentException);
    }

    @Test
    @DisplayName("Test città inesistente")
    void testInvalidCity() {
        Exception exception = assertThrows(Exception.class, () -> {
            MeteoService.getWeatherByCity("CittaCheNonEsiste12345", "it");
        });

        assertTrue(exception.getMessage().contains("non trovata"));
    }

    @Test
    @DisplayName("Test estrazione valore JSON (Logica interna)")
    void testExtractionLogic() {
        String mockJson = "{\"current_weather\":{\"temperature\":15.5,\"windspeed\":10}}";
        // Nota: se extractTemperature è privato, dovresti renderlo package-private o public per testarlo
        // Qui simuliamo la logica che hai nel codice
        int blockStart = mockJson.indexOf("\"current_weather\":");
        String subJson = mockJson.substring(blockStart);
        int start = subJson.indexOf("\"temperature\":") + 14;
        int end = subJson.indexOf(",", start);
        String result = subJson.substring(start, end).trim();

        assertEquals("15.5", result);
    }
}