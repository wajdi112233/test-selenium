package com.zoom.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Lecteur CSV minimal (séparateur virgule, 1re ligne = en-têtes) pour les @DataProvider. */
public final class CsvUtils {

    private CsvUtils() { }

    public static Object[][] read(String resourcePath) {
        List<Object[]> rows = new ArrayList<>();
        try (InputStream in = CsvUtils.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalArgumentException("Fichier de données introuvable : " + resourcePath);
            }
            try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line = br.readLine(); // en-têtes
                while ((line = br.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] cells = line.split(",", -1);
                    Object[] row = new Object[cells.length];
                    for (int i = 0; i < cells.length; i++) {
                        row[i] = cells[i].trim();
                    }
                    rows.add(row);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Erreur de lecture de " + resourcePath, e);
        }
        return rows.toArray(new Object[0][]);
    }
}
