package com.converter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Path;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;


public class Main {


    static class TasasResponse {
        String result;
        String base_code;
        Map<String, Double> rates;
    }

    interface ApiService {
        @GET("v6/latest/{moneda}")
        Call<TasasResponse> getTasas(@Path("moneda") String moneda);
    }

   
    private static final Scanner scanner = new Scanner(System.in);
    private static final List<String> historial = new ArrayList<>();
    private static ApiService api;


    public static void main(String[] args) {
        api = crearApi();

        System.out.println("=== CONVERSOR DE MONEDAS ===");
        boolean salir = false;

        while (!salir) {
            System.out.println("\n1. Ver tasas de cambio");
            System.out.println("2. Convertir monedas");
            System.out.println("3. Ver historial");
            System.out.println("4. Salir");
            System.out.print("Elige una opcion: ");

            String opcion = scanner.nextLine().trim();
            switch (opcion) {
                case "1": verTasas(); break;
                case "2": convertir(); break;
                case "3": verHistorial(); break;
                case "4": salir = true; break;
                default: System.out.println("Opcion invalida.");
            }
        }
        System.out.println("Hasta luego!");
    }


    private static ApiService crearApi() {
        Gson gson = new GsonBuilder().setLenient().create();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://open.er-api.com/")   
                .client(new OkHttpClient())             
                .addConverterFactory(GsonConverterFactory.create(gson)) 
                .build();

        return retrofit.create(ApiService.class);
    }


    private static void verTasas() {
        System.out.print("Moneda base (ej. USD): ");
        String base = scanner.nextLine().trim().toUpperCase();

        TasasResponse respuesta = consultar(base);
        if (respuesta == null) return;

        System.out.println("\nTasas para 1 " + respuesta.base_code + ":");
        Map<String, Double> ordenado = new TreeMap<>(respuesta.rates); // orden alfabetico
        for (Map.Entry<String, Double> e : ordenado.entrySet()) {
            System.out.printf(Locale.US, "  %-5s = %.4f%n", e.getKey(), e.getValue());
        }
    }

   
    private static void convertir() {
        System.out.print("Moneda de origen (ej. USD): ");
        String from = scanner.nextLine().trim().toUpperCase();

        System.out.print("Moneda destino (ej. EUR): ");
        String to = scanner.nextLine().trim().toUpperCase();

        System.out.print("Monto: ");
        double monto;
        try {
            monto = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
        } catch (NumberFormatException e) {
            System.out.println("Monto invalido.");
            return;
        }

        TasasResponse respuesta = consultar(from);
        if (respuesta == null) return;

        Double tasa = respuesta.rates.get(to);
        if (tasa == null) {
            System.out.println("No se encontro la moneda destino: " + to);
            return;
        }

        double resultado = monto * tasa;
        String linea = String.format(Locale.US,
                "%.2f %s = %.2f %s (tasa %.4f)", monto, from, resultado, to, tasa);

        System.out.println(linea);
        historial.add(linea);
    }


    private static void verHistorial() {
        if (historial.isEmpty()) {
            System.out.println("Aun no hay conversiones en esta sesion.");
            return;
        }
        for (int i = 0; i < historial.size(); i++) {
            System.out.println((i + 1) + ". " + historial.get(i));
        }
    }


    private static TasasResponse consultar(String moneda) {
        try {
            Response<TasasResponse> response = api.getTasas(moneda).execute();
            if (!response.isSuccessful() || response.body() == null) {
                System.out.println("Error al consultar la API (codigo " + response.code() + ").");
                return null;
            }
            return response.body();
        } catch (IOException e) {
            System.out.println("Error de conexion: " + e.getMessage());
            return null;
        }
    }
}
